package com.novacall.app.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography

/**
 * Settings screen - application settings
 */
@Composable
fun SettingsScreen(
    navController: androidx.navigation.NavController
) {
    var darkMode by remember { mutableStateOf(isSystemInDarkMode()) }
    var notifications by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(true) }
    var dataUsage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // App title
        Text(
            text = "Settings",
            style = NovaCallTypography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Dark mode toggle
        SettingsToggleItem(
            title = "Dark mode",
            subtitle = "Use system theme",
            isOn = darkMode,
            onToggle = { darkMode = it },
            icon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.DarkMode,
                    contentDescription = "Dark mode",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        Divider(modifier = Modifier.fillMaxWidth().padding(8.dp))

        // Notifications toggle
        SettingsToggleItem(
            title = "Notifications",
            subtitle = "Receive call notifications",
            isOn = notifications,
            onToggle = { notifications = it },
            icon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        Divider(modifier = Modifier.fillMaxWidth().padding(8.dp))

        // Vibration toggle
        SettingsToggleItem(
            title = "Vibration",
            subtitle = "Haptic feedback for calls",
            isOn = vibration,
            onToggle = { vibration = it },
            icon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Vibration,
                    contentDescription = "Vibration",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        Divider(modifier = Modifier.fillMaxWidth().padding(8.dp))

        // Data usage
        SettingsToggleItem(
            title = "Data usage",
            subtitle = "Monitor mobile data for calls",
            isOn = dataUsage,
            onToggle = { dataUsage = it },
            icon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.TrendingUp,
                    contentDescription = "Data usage",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )

        Spacer(Modifier.weight(1f))

        // About section
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = 2.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "About Nova Call",
                    style = NovaCallTypography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Version 1.0.0",
                    style = NovaCallTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        // TODO: Show about dialog
                    },
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        Text("Terms of Service", style = NovaCallTypography.labelLarge)
                    }
                )
                OutlinedButton(
                    onClick = {
                        // TODO: Show privacy policy
                    },
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        Text("Privacy Policy", style = NovaCallTypography.labelLarge)
                    }
                )
            }
        }
    }
}

/**
 * Settings toggle item composable
 */
@Composable
fun SettingsToggleItem(
    title: String,
    subtitle: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Start,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = NovaCallTypography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = NovaCallTypography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        // Toggle switch
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(32.dp)
                .background(
                    if (isOn) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(16.dp)
                )
        ) {
            IconButton(onClick = { onToggle(!isOn) }) {
                Icon(
                    imageVector = if (isOn) {
                        androidx.compose.material.icons.Filled.Check
                    } else {
                        androidx.compose.material.icons.Filled.Outline
                    },
                    contentDescription = if (isOn) "Enabled" else "Disabled",
                    tint = Color.White
                )
            }
        }
    }
}