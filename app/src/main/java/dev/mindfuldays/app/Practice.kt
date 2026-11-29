package dev.mindfuldays.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.Calendar

data class Attitude(val id: Int, val name: Int, val description: Int, val first: Int, val second: Int)

object AttitudeRepository {
    val attitudes = listOf(
        Attitude(1, R.string.n0, R.string.d0, R.string.r0, R.string.s0),
        Attitude(2, R.string.n1, R.string.d1, R.string.r1, R.string.s1),
        Attitude(3, R.string.n2, R.string.d2, R.string.r2, R.string.s2),
        Attitude(4, R.string.n3, R.string.d3, R.string.r3, R.string.s3),
        Attitude(5, R.string.n4, R.string.d4, R.string.r4, R.string.s4),
        Attitude(6, R.string.n5, R.string.d5, R.string.r5, R.string.s5),
        Attitude(7, R.string.n6, R.string.d6, R.string.r6, R.string.s6),
        Attitude(8, R.string.n7, R.string.d7, R.string.r7, R.string.s7),
        Attitude(9, R.string.n8, R.string.d8, R.string.r8, R.string.s8)
    )
    fun today(day: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)) = attitudes[(day - 1).mod(9)]
}

fun interface ReflectionSource { suspend fun fetch(id: Int, language: String): String }
data class Reading(val attitude: Attitude = AttitudeRepository.today(), val alternate: Boolean = false,
                   val text: String? = null, val busy: Boolean = false, val failed: Boolean = false)

class PracticeViewModel(private val source: ReflectionSource?) : ViewModel() {
    private val current = MutableStateFlow(Reading())
    val reading = current.asStateFlow()
    private var request: Job? = null
    private var locale = ""
    fun refresh(day: Int, language: String) {
        val attitude = AttitudeRepository.today(day)
        if (current.value.attitude != attitude || locale != language) {
            request?.cancel()
            locale = language
            current.value = Reading(attitude)
        }
    }
    fun reflect(language: String) {
        val previous = current.value
        if (previous.busy) return
        if (source == null) {
            current.value = previous.copy(alternate = !previous.alternate)
            return
        }
        current.value = previous.copy(busy = true, failed = false)
        request = viewModelScope.launch {
            current.value = try {
                previous.copy(text = source.fetch(previous.attitude.id, language), failed = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: java.io.IOException) {
                previous.copy(text = null, alternate = !previous.alternate, failed = true)
            }
        }
    }
}

class Countdown(private val now: () -> Long, private val duration: Long = 600_000L) {
    private var deadline: Long? = null
    private var left = duration
    val running get() = deadline != null
    val remaining get() = deadline?.let { (it - now()).coerceAtLeast(0) } ?: left
    fun toggle() {
        if (running) { left = remaining; deadline = null }
        else { if (left == 0L) left = duration; deadline = now() + left }
    }
    fun reset() { deadline = null; left = duration }
    fun complete(): Boolean {
        if (!running || remaining > 0) return false
        left = 0; deadline = null
        return true
    }
}
data class TimerState(val seconds: Int = 600, val running: Boolean = false)
class TimerViewModel(private val timer: Countdown, private val ring: () -> Unit) : ViewModel() {
    private val current = MutableStateFlow(TimerState())
    val state = current.asStateFlow()
    private var ticker: Job? = null
    private fun publish() { current.value = TimerState(((timer.remaining + 999) / 1000).toInt(), timer.running) }
    fun toggle() {
        ticker?.cancel()
        timer.toggle()
        publish()
        if (timer.running) ticker = viewModelScope.launch {
            while (timer.running) {
                delay(150)
                if (timer.complete()) ring()
                publish()
            }
        }
    }
    fun reset() { ticker?.cancel(); timer.reset(); publish() }
}
