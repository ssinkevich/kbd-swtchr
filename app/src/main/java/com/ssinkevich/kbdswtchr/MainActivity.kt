package com.ssinkevich.kbdswtchr

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ssinkevich.kbdswtchr.platform.IncomingTexts
import com.ssinkevich.kbdswtchr.ui.SwitcherRoute
import com.ssinkevich.kbdswtchr.ui.SwitcherViewModel
import com.ssinkevich.kbdswtchr.ui.theme.KbdSwtchrTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SwitcherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // On recreation the ViewModel/saved state already holds the text (possibly edited).
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            KbdSwtchrTheme {
                SwitcherRoute(viewModel = viewModel, onReplace = ::replaceSelection)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        IncomingTexts.from(intent)?.let(viewModel::onIncomingText)
    }

    /** Returns the converted text to the app whose selection launched us (ACTION_PROCESS_TEXT). */
    private fun replaceSelection(text: String) {
        setResult(RESULT_OK, Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, text))
        finish()
    }
}
