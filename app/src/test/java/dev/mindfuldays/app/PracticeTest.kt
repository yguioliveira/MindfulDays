package dev.mindfuldays.app

import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.*

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun cleanup() = Dispatchers.resetMain()

    @Test fun allAttitudesAndYearBoundaries() {
        val repo = AttitudeRepository
        assertEquals((1..9).toList(),repo.attitudes.map { it.id })
        assertEquals(listOf(1,9,1,5,6),listOf(1,9,10,365,366).map { repo.today(it).id })
        assertTrue(repo.attitudes.all { it.name != 0 && it.description != 0 && it.first != it.second })
    }
    @Test fun localDemoAlternatesWithoutNetwork() {
        val vm = PracticeViewModel(null)
        vm.reflect("en")
        assertTrue(vm.reading.value.alternate)
        assertNull(vm.reading.value.text)
        vm.reflect("en")
        assertFalse(vm.reading.value.alternate)
    }
    @Test fun reflectionPublishesLoadingAndSuccess() = runTest(dispatcher) {
        val vm = PracticeViewModel { id, lang -> "$id/$lang" }
        vm.refresh(3,"es")
        vm.reflect("es")
        assertTrue(vm.reading.value.busy)
        runCurrent()
        assertEquals("3/es",vm.reading.value.text)
        assertFalse(vm.reading.value.busy)
    }
    @Test fun connectionFailureOffersLocalReading() = runTest(dispatcher) {
        val vm = PracticeViewModel { _,_ -> throw IOException() }
        vm.reflect("pt")
        runCurrent()
        assertTrue(vm.reading.value.failed)
        assertFalse(vm.reading.value.busy)
        assertNull(vm.reading.value.text)
    }
    @Test fun rolloverCancelsOldReflection() = runTest(dispatcher) {
        val vm = PracticeViewModel { _,_ -> delay(500); "old" }
        vm.refresh(1,"en"); vm.reflect("en"); runCurrent()
        vm.refresh(2,"en"); advanceUntilIdle()
        assertEquals(2,vm.reading.value.attitude.id)
        assertNull(vm.reading.value.text)
    }
    @Test fun timerPauseResumeResetAndSingleBell() = runTest(dispatcher) {
        var bells = 0
        val vm = TimerViewModel(Countdown({testScheduler.currentTime}, 2_000)) { bells++ }
        vm.toggle(); advanceTimeBy(1100); vm.toggle()
        val paused=vm.state.value
        advanceTimeBy(3000)
        assertEquals(paused,vm.state.value)
        vm.toggle(); advanceUntilIdle()
        assertEquals(0,vm.state.value.seconds)
        assertEquals(1,bells)
        vm.reset(); assertEquals(2,vm.state.value.seconds)
    }
}
