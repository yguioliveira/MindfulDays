package dev.mindfuldays.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource as str
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.text.DateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun Header(title: Int, back: () -> Unit) {
    TopAppBar(title = { Text(str(title), style=MaterialTheme.typography.titleLarge) }, navigationIcon = {
        IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, str(R.string.back)) }
    }, colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.background))
}

@Composable fun HomeScreen(reading: Reading, date: Long, locale: Locale, online: Boolean,
                           reflect: () -> Unit, timer: () -> Unit, settings: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val a = reading.attitude
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min=maxHeight).padding(24.dp),
            verticalArrangement=Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(str(R.string.app_name).uppercase(locale), style=MaterialTheme.typography.labelMedium,
                        letterSpacing=2.sp, color=colors.primary, fontWeight=FontWeight.Bold)
                    Text(str(R.string.counter,a.id), style=MaterialTheme.typography.titleMedium)
                    Text(DateFormat.getDateInstance(DateFormat.LONG,locale).format(Date(date)),
                        style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant)
                }
                IconButton(settings, Modifier.testTag("settings")) { Icon(Icons.Default.Settings,str(R.string.settings)) }
            }
            Spacer(Modifier.height(24.dp))
            ElevatedCard(colors=CardDefaults.elevatedCardColors(containerColor=colors.surface)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Text(str(a.name), style=MaterialTheme.typography.headlineLarge, fontWeight=FontWeight.Bold)
                    Text(str(a.description),style=MaterialTheme.typography.bodyLarge)
                    HorizontalDivider(color=colors.outlineVariant)
                    Column(Modifier.semantics { liveRegion=LiveRegionMode.Polite },verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(str(if(reading.text != null) R.string.ai else R.string.demo),color=colors.primary,
                            style=MaterialTheme.typography.labelMedium)
                        Text(reading.text ?: str(if(reading.alternate) a.second else a.first),
                            style=MaterialTheme.typography.bodyLarge,fontStyle=FontStyle.Italic)
                        if(reading.failed) Text(str(R.string.offline),color=colors.error,style=MaterialTheme.typography.bodySmall)
                    }
                    Button(reflect,Modifier.fillMaxWidth().testTag("reflect"),enabled=!reading.busy) {
                        if (reading.busy) CircularProgressIndicator(Modifier.size(16.dp),strokeWidth=2.dp)
                        Text(str(if(reading.busy) R.string.waiting else if(online) R.string.generate else R.string.another))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(timer,Modifier.fillMaxWidth().testTag("timer")) {
                Icon(Icons.Default.PlayArrow,null,Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(str(R.string.open_timer))
            }
        }
    }
}

@Composable fun TimerScreen(state: TimerState,toggle: () -> Unit,reset: () -> Unit,back: () -> Unit) {
    Column {
        Header(R.string.timer,back)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min=maxHeight).fillMaxWidth().padding(24.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween) {
                Text(str(R.string.breath),color=MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                Box(contentAlignment=Alignment.Center) {
                    CircularProgressIndicator(progress={state.seconds/600f}, modifier=Modifier.size(minOf(this@BoxWithConstraints.maxWidth-48.dp,248.dp)),
                        strokeWidth=6.dp, trackColor=MaterialTheme.colorScheme.outlineVariant,strokeCap=StrokeCap.Round)
                    Column(horizontalAlignment=Alignment.CenterHorizontally) {
                        Text("%02d:%02d".format(Locale.ROOT,state.seconds/60,state.seconds%60),fontSize=44.sp,fontWeight=FontWeight.Medium)
                        Text(str(if(state.running) R.string.running else if(state.seconds==0) R.string.finished else R.string.paused),
                            color=MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(16.dp),verticalAlignment=Alignment.CenterVertically) {
                    OutlinedIconButton(reset,Modifier.size(52.dp).testTag("reset")) { Icon(Icons.Default.Refresh,str(R.string.reset)) }
                    FilledIconButton(toggle,Modifier.size(64.dp).testTag("play")) {
                        if(state.running) {
                            val pauseLabel=str(R.string.pause)
                            Row(Modifier.semantics { contentDescription=pauseLabel },horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                repeat(2) { Surface(Modifier.size(4.dp,18.dp),color=MaterialTheme.colorScheme.onPrimary) {} }
                            }
                        } else Icon(Icons.Default.PlayArrow,str(R.string.play),Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}

