package dev.mindfuldays.app

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.Locale

class ReflectionUiTest {
    @get:Rule val ui=createComposeRule()
    private fun show(state: Reading) {
        ui.setContent { PracticeTheme {
            androidx.compose.material3.Surface(color=androidx.compose.material3.MaterialTheme.colorScheme.background) {
                HomeScreen(state,System.currentTimeMillis(),Locale.getDefault(),true,{},{},{})
            }
        } }
    }
    private fun capture(name: String) {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        File(ctx.filesDir,"$name.png").outputStream().use {
            ui.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)
        }
    }
    @Test fun loadingDisablesDuplicateRequest() {
        show(Reading(busy=true))
        ui.onNodeWithTag("reflect").assertIsNotEnabled()
        capture("loading")
    }
    @Test fun unavailableKeepsLocalReflectionAndRetry() {
        show(Reading(failed=true))
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        ui.onNodeWithText(ctx.getString(R.string.offline)).assertIsDisplayed()
        ui.onNodeWithTag("reflect").assertIsEnabled()
        capture("unavailable")
    }
}
