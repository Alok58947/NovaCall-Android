package com.novacall.app.about

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography

/**
 * About screen - shows app information
 */
@Composable
fun AboutScreen(
    navController: androidx.navigation.NavController? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // App title
        Text(
            text = "About Nova Call",
            style = NovaCallTypography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(Modifier.height(32.dp))

        // App description
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            elevation = 2.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "A privacy-focused, Material Design 3 inspired calling application.",
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Version 1.0.0",
                    style = NovaCallTypography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "© 2026 Nova Call. All rights reserved.",
                    style = NovaCallTypography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Navigate back
        OutlinedButton(
            onClick = {
                if (navController != null) {
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            content = {
                Text("Close", style = NovaCallTypography.labelLarge)
            }
        )
    }
}