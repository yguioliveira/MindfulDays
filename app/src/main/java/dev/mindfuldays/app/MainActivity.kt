package dev.mindfuldays.app

import android.os.Bundle
import android.os.SystemClock
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val practice by viewModels<PracticeViewModel> { viewModelFactory {
        initializer { PracticeViewModel(BuildConfig.ENDPOINT.takeIf { it.isNotBlank() }?.let(::ReflectionClient)) }
    } }
    private val timer by viewModels<TimerViewModel> { viewModelFactory {
        initializer { TimerViewModel(Countdown(SystemClock::elapsedRealtime)) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 50)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 400)
                Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 500)
            }
        } }
    } }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticeTheme {
                var page by rememberSaveable { mutableStateOf(if (intent.getBooleanExtra("timer", false)) "timer" else "home") }
                val reading by practice.reading.collectAsStateWithLifecycle()
                val clock by timer.state.collectAsStateWithLifecycle()
                val locale = LocalConfiguration.current.locales[0]
                val language = locale.language.takeIf { it in listOf("pt","es") } ?: "en"
                var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
                fun update() {
                    date = System.currentTimeMillis()
                    practice.refresh(Calendar.getInstance().get(Calendar.DAY_OF_YEAR), language)
                }
                LifecycleResumeEffect(language) { update(); onPauseOrDispose {} }
                LaunchedEffect(language) { while (true) { update(); delay(30_000) } }
                BackHandler(page != "home") { page = "home" }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                        Box(Modifier.widthIn(max=600.dp).fillMaxSize()) {
                            when (page) {
                                "home" -> HomeScreen(reading, date, locale, BuildConfig.ENDPOINT.isNotEmpty(),
                                    { practice.reflect(language) }, { page = "timer" }, { page = "settings" })
                                "timer" -> TimerScreen(clock, timer::toggle, timer::reset) { page = "home" }
                                else -> SettingsScreen { page = "home" }
                            }
                        }
                    }
                }
            }
        }
    }
}
