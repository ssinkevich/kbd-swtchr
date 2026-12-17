package com.ssinkevich.kbdswtchr.ui

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertCountEquals
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ssinkevich.kbdswtchr.MainActivity
import com.ssinkevich.kbdswtchr.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SwitcherScreenTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun text(id: Int): String = context.getString(id)

    private fun intent(action: String) = Intent(context, MainActivity::class.java)
        .setAction(action)
        .setType("text/plain")

    @Test
    fun typingConvertsText() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNode(hasSetTextAction()).performTextInput("ghbdtn")
            compose.onNodeWithText("привет").assertIsDisplayed()
            compose.onNodeWithText(text(R.string.auto_detect)).assertIsSelected()
        }
    }

    @Test
    fun swapOverridesDetectedDirection() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNode(hasSetTextAction()).performTextInput("ghbdtn")
            compose.onNodeWithContentDescription(text(R.string.action_swap_direction)).performClick()

            compose.onAllNodesWithText("ghbdtn").assertCountEquals(2)
            compose.onNodeWithText(text(R.string.auto_detect)).assertIsNotSelected()

            compose.onNodeWithText(text(R.string.auto_detect)).performClick()
            compose.onNodeWithText("привет").assertIsDisplayed()
        }
    }

    @Test
    fun copyPutsSensitiveResultOnClipboard() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNode(hasSetTextAction()).performTextInput("ghbdtn")
            compose.onNodeWithText(text(R.string.action_copy)).performClick()

            val clip = context.getSystemService(ClipboardManager::class.java).primaryClip!!
            assertEquals("привет", clip.getItemAt(0).text.toString())
            assertTrue(clip.description.extras.getBoolean("android.content.extra.IS_SENSITIVE"))
            compose.onNodeWithText(text(R.string.action_copied)).assertIsDisplayed()
        }
    }

    @Test
    fun editableProcessTextReturnsConvertedSelection() {
        val launch = intent(Intent.ACTION_PROCESS_TEXT)
            .putExtra(Intent.EXTRA_PROCESS_TEXT, "Ghbdtn? rfr ltkf&")
        ActivityScenario.launchActivityForResult<MainActivity>(launch).use { scenario ->
            compose.onNodeWithText("Привет, как дела?").assertIsDisplayed()
            compose.onNodeWithText(text(R.string.action_replace)).performClick()

            assertEquals(Activity.RESULT_OK, scenario.result.resultCode)
            assertEquals(
                "Привет, как дела?",
                scenario.result.resultData.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT).toString(),
            )
        }
    }

    @Test
    fun readOnlyProcessTextOffersNoReplace() {
        val launch = intent(Intent.ACTION_PROCESS_TEXT)
            .putExtra(Intent.EXTRA_PROCESS_TEXT, "ghbdtn")
            .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
        ActivityScenario.launch<MainActivity>(launch).use {
            compose.onNodeWithText("привет").assertIsDisplayed()
            compose.onNodeWithText(text(R.string.action_replace)).assertDoesNotExist()
        }
    }

    @Test
    fun sharedTextIsConverted() {
        val launch = intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, "руддщ")
        ActivityScenario.launch<MainActivity>(launch).use {
            compose.onNodeWithText("hello").assertIsDisplayed()
        }
    }

    @Test
    fun textSurvivesRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNode(hasSetTextAction()).performTextInput("ghbdtn")
            scenario.recreate()
            compose.onNodeWithText("привет").assertIsDisplayed()
        }
    }
}
