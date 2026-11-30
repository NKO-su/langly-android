package com.langly.langly_android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.langly.langly_android.app.LanglyApp
import com.langly.langly_android.auth.data.AuthSession
import com.langly.langly_android.core.theme.LanglyTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) handleRedirect(intent)

        setContent {
            LanglyTheme {
                LanglyApp(onLogout = { AuthSession.logout() })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleRedirect(intent)
    }

    private fun handleRedirect(intent: Intent?) {
        lifecycleScope.launch { AuthSession.handleRedirect(intent) }
    }
}