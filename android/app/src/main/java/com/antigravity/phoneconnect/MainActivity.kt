package com.antigravity.phoneconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import android.content.Intent
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.antigravity.phoneconnect.ui.navigation.AntigravityNavGraph
import com.antigravity.phoneconnect.ui.theme.AntigravityTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

/**
 * Main activity for Antigravity Phone Connect.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var navController: NavController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            AntigravityTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val controller = rememberNavController()
                    navController = controller
                    AntigravityNavGraph(controller)
                }
            }
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleIntent(it) }
    }

    private fun handleIntent(intent: Intent) {
        when {
            intent.action == Intent.ACTION_SEND && intent.type == "text/plain" -> {
                intent.getStringExtra(Intent.EXTRA_TEXT)?.let { sharedText ->
                    navController?.navigate("chat?initialMessage=$sharedText")
                }
            }
            intent.action == Intent.ACTION_VIEW -> {
                intent.data?.let { data ->
                    if (data.scheme == "antigravity" && data.host == "login") {
                        val token = data.getQueryParameter("token")
                        val server = data.getQueryParameter("server")
                        if (token != null && server != null) {
                            // Navigate to chat with auto-auth parameters
                            // Note: In Phase 6, we'll refine this to handle actual cookie injection
                            navController?.navigate("chat?server=$server&token=$token")
                        }
                    }
                }
            }
        }
    }
}
