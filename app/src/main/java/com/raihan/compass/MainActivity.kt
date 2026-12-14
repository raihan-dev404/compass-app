package com.raihan.compass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppRoot() }
    }
}

private enum class Page { Home, Settings }

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val settings = remember { AppSettings(context) }

    CompassTheme(settings) {
        var page by rememberSaveable { mutableStateOf(Page.Home) }
        BackHandler(enabled = page == Page.Settings) { page = Page.Home }

        // ---- Update popup on app start (once per launch) ----
        var checkedOnce by rememberSaveable { mutableStateOf(false) }
        var update by remember { mutableStateOf<UpdateResult?>(null) }
        LaunchedEffect(Unit) {
            if (!checkedOnce) {
                checkedOnce = true
                val result = UpdateChecker.check(context)
                if (result.status == UpdateStatus.AVAILABLE) update = result
            }
        }

        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            AnimatedContent(
                targetState = page,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "page",
            ) { p ->
                when (p) {
                    Page.Home -> CompassScreen(settings, onOpenSettings = { page = Page.Settings })
                    Page.Settings -> SettingsScreen(settings, onBack = { page = Page.Home })
                }
            }
        }

        update?.let { UpdateDialog(it) { update = null } }
    }
}
