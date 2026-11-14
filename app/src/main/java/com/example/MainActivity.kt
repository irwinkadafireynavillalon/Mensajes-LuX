package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.util.KdfNotificationHelper.createNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: MessagingViewModel = viewModel()
            val isDark by viewModel.isDarkMode.collectAsState()
            val metallicTheme by viewModel.metallicTheme.collectAsState()

            MyApplicationTheme(
                darkTheme = isDark,
                metallicTheme = metallicTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MainAppNavigation(
    viewModel: MessagingViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    when (val screen = currentScreen) {
        is Screen.Dashboard -> {
            DashboardScreen(viewModel = viewModel)
        }
        is Screen.Chat -> {
            ChatScreen(
                conversationId = screen.conversationId,
                viewModel = viewModel
            )
        }
        is Screen.SettingsMenu -> {
            SettingsMenuScreen(viewModel = viewModel)
        }
        is Screen.SettingsNetwork -> {
            SettingsNetworkScreen(viewModel = viewModel)
        }
        is Screen.SettingsNotifications -> {
            SettingsNotificationsScreen(viewModel = viewModel)
        }
        is Screen.SettingsSecurity -> {
            SettingsSecurityScreen(viewModel = viewModel)
        }
        is Screen.SettingsStorage -> {
            SettingsStorageScreen(viewModel = viewModel)
        }
        is Screen.SettingsAppearance -> {
            SettingsAppearanceScreen(viewModel = viewModel)
        }
        is Screen.SettingsScheduledMessages -> {
            ScheduledMessagesScreen(viewModel = viewModel)
        }
        is Screen.SecurityAudit -> {
            SecurityAuditScreen(viewModel = viewModel)
        }
        is Screen.Permissions -> {
            PermissionsScreen(viewModel = viewModel)
        }
    }
}
