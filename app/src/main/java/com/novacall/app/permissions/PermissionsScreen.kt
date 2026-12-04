package com.novacall.app.permissions

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography
import pub.devrel.easypermissions.EasyPermissions

/**
 * Permissions screen - requests and shows permission status
 */
@Composable
fun PermissionsScreen(
    onAllPermissionsGranted: () -> Unit,
    navController: androidx.navigation.NavController? = null
) {
    val context = LocalContext.current
    var permissionResult by remember { mutableStateOf<PermissionResult?>(null) }

    // Required permissions
    val requiredPermissions = arrayOf(
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.RECORD_AUDIO",
        "android.permission.CAMERA",
        "android.permission.READ_CALL_LOG",
        "android.permission.CALL_PHONE"
    )

    // Request launcher
    val requestPermissionLauncher = remember { ActivityResultLauncher<String[]>() }

    // EasyPermissions setup
    val easyRequestLauncher = remember { ActivityResultLauncher<String[]>() }

    // Request permissions on composition
    Laffect(Unit) {
        // Check if we already have all permissions
        val allGranted = requiredPermissions.all { isPermissionGranted(it, context) }
        if (!allGranted) {
            // Show permission request
            requestPermissions(onAllPermissionsGranted, requiredPermissions)
        } else {
            onAllPermissionsGranted()
        }
    }

    // Permission result handling
    Laffect {
        // This would be connected to activity result via easyPermissions
    }

    // UI
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nova Call Permissions",
            style = NovaCallTypography.displayLarge,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        // Permission status
        if (permissionResult == null || permissionResult == PermissionResult.UNKNOWN) {
            Text(
                text = "This app requires certain permissions to function properly.",
                style = NovaCallTypography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        } else when (permissionResult) {
            PermissionResult.GRANTED -> {
                Text(
                    text = "All permissions granted ✓",
                    style = NovaCallTypography.bodyMedium,
                    color = Color.Green,
                    textAlign = TextAlign.Center
                )
            }
            PermissionResult.DENIED -> {
                Text(
                    text = "Some permissions were denied.",
                    style = NovaCallTypography.bodyMedium,
                    color = NovaCallColorScheme.DarkError,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        requestPermissionLauncher.launch(requiredPermissions)
                    }
                ) {
                    Text("Re-request")
                }
            }
            PermissionResult.NEVER_ASK_AGAIN -> {
                Text(
                    text = "Permissions permanently denied. Go to settings to enable them.",
                    style = NovaCallTypography.bodyMedium,
                    color = NovaCallColorScheme.DarkError,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        // Open app settings
                    }
                ) {
                    Text("Open Settings")
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // Permission details
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Required permissions:",
                style = NovaCallTypography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                permissionItem("Read contacts", "android.permission.READ_CONTACTS")
                permissionItem("Write contacts", "android.permission.WRITE_CONTACTS")
                permissionItem("Record audio", "android.permission.RECORD_AUDIO")
                permissionItem("Camera", "android.permission.CAMERA")
                permissionItem("Read call log", "android.permission.READ_CALL_LOG")
                permissionItem("Phone calls", "android.permission.CALL_PHONE")
            }
        }

        Spacer(Modifier.weight(1f))

        // Continue button
        Button(
            onClick = {
                requestPermissionLauncher.launch(requiredPermissions)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = permissionResult != PermissionResult.NEVER_ASK_AGAIN
        ) {
            Text(
                text = if (permissionResult == PermissionResult.GRANTED) "Continue" : "Request Permissions",
                style = NovaCallTypography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Permission item display
 */
@Composable
fun permissionItem(
    label: String,
    permission: String,
    modifier: Modifier = Modifier
) {
    var isGranted by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = NovaCallTypography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(8.dp))
        var isGrantedState = isGranted
        OutlinedButton(
            onClick = {
                // Check permission status
                isGrantedState = !isGrantedState
            },
            modifier = Modifier.width(80.dp).height(24.dp),
            content = {
                Text(
                    text = if (isGrantedState) "Granted" : "Denied",
                    style = NovaCallTypography.labelSmall
                )
            }
        )
    }
}

/***
 * Enum for permission result states
 */
enum class PermissionResult {
    UNKNOWN,
    GRANTED,
    DENIED,
    NEVER_ASK_AGAIN
}