package dev.mindfuldays.app

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.util.Calendar
import androidx.compose.ui.semantics.*

@Composable fun SettingsScreen(back: () -> Unit) {
    val context = LocalContext.current
    val repo = remember(context) { Preferences(context) }
    val entries = remember { mutableStateListOf(repo.read(0),repo.read(1)) }
    var pending by rememberSaveable { mutableIntStateOf(-1) }
    var denied by rememberSaveable { mutableStateOf(false) }
    fun save(kind: Int, value: Reminder) {
        repo.save(kind,value)
        entries[kind]=value
        Reminders.schedule(context,kind)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && pending in 0..1) save(pending,entries[pending].copy(enabled=true))
        denied = !granted
        pending = -1
    }
    Column {
        Header(R.string.settings,back)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.reminders),color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.titleSmall)
            Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
                entries.forEachIndexed { kind,value ->
                    if(kind>0) HorizontalDivider(Modifier.padding(horizontal=16.dp))
                    Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                        val label=stringResource(if(kind==0) R.string.att_rem else R.string.med_rem)
                        Column(Modifier.weight(1f)) {
                            Text(label)
                            if (value.enabled) TextButton(onClick={
                                TimePickerDialog(context,{ _,h,m -> save(kind,value.copy(minute=h*60+m)) },
                                    value.minute/60,value.minute%60, DateFormat.is24HourFormat(context)).show()
                            }) {
                                val time=Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY,value.minute/60);set(Calendar.MINUTE,value.minute%60) }
                                Text(DateFormat.getTimeFormat(context).format(time.time))
                            }
                        }
                        Switch(value.enabled,onCheckedChange={ enabled ->
                            denied=false
                            if (!enabled || Reminders.allowed(context)) save(kind,value.copy(enabled=enabled))
                            else if(Build.VERSION.SDK_INT>=33){pending=kind;permission.launch(Manifest.permission.POST_NOTIFICATIONS)}
                            else denied=true
                        },modifier=Modifier.testTag("reminder$kind").semantics { contentDescription=label })
                    }
                }
            }
            if(denied) Text(stringResource(R.string.permission),color=MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.about),color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.titleSmall)
            Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.app_name),style=MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.version),color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
