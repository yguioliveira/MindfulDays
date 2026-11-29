package dev.mindfuldays.app

import android.content.res.Configuration
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.*
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class PracticeRobot(private val rule: ComposeContentTestRule) {
    fun tap(tag: String) = apply { rule.onNodeWithTag(tag).performScrollTo().performClick() }
    fun sees(text: String) = apply { rule.onNodeWithText(text).assertIsDisplayed() }
    fun back(label: String) = apply { rule.onNodeWithContentDescription(label).performClick() }
}
class PracticeUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    @Test fun homeTimerAndSettings() {
        val context=ui.activity
        val a=AttitudeRepository.today()
        val robot=PracticeRobot(ui)
        robot.sees(context.getString(a.name)).tap("reflect").sees(context.getString(a.second))
            .tap("timer").sees("10:00").tap("play").sees(context.getString(R.string.running))
            .tap("play").sees(context.getString(R.string.paused)).tap("reset").sees("10:00")
            .back(context.getString(R.string.back)).tap("settings").sees(context.getString(R.string.version))
        ui.activityRule.scenario.recreate()
        robot.sees(context.getString(R.string.version))
    }
    @Test fun persistedRemindersRoundTrip() {
        val context=ui.activity
        val prefs=Preferences(context)
        val original=prefs.read(1)
        try {
            prefs.save(1,Reminder(true,625))
            assertEquals(Reminder(true,625),Preferences(context).read(1))
            Reminders.schedule(context,1)
        } finally { prefs.save(1,original); Reminders.schedule(context,1) }
    }
    @Test fun localizedAttitudesAndControls() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        for ((code,title) in mapOf("pt" to "Aceitação","en" to "Acceptance","es" to "Aceptación")) {
            val config=Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(code)) }
            val resources=context.createConfigurationContext(config).resources
            assertEquals(title,resources.getString(AttitudeRepository.today(3).name))
            AttitudeRepository.attitudes.forEach { assertTrue(resources.getString(it.description).isNotBlank()) }
        }
    }
}
