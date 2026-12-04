package com.novacall.app.core.permissions

import android.Manifest
import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import pub.devrel.easypermissions.EasyPermissions

/**
 * Permission result code
 */
enum class PermissionResult {
    GRANTED,
    DENIED,
    NEVER_ASK_AGAIN
}

/**
 * Required permissions for the app
 */
object AppPermissions {
    const val READ_CONTACTS = Manifest.permission.READ_CONTACTS
    const val WRITE_CONTACTS = Manifest.permission.WRITE_CONTACTS
    const val CALL_PHONE = Manifest.permission.CALL_PHONE
    const val RECORD_AUDIO = Manifest.permission.RECORD_AUDIO
    const val CAMERA = Manifest.permission.CAMERA
    const val READ_CALL_LOG = Manifest.permission.READ_CALL_LOG
    const val WRITE_CALL_LOG = Manifest.permission.WRITE_CALL_LOG
    const val ANSWER_PHONE_CALLS = Manifest.permission.ANSWER_PHONE_CALLS
    const val READ_PHONE_STATE = Manifest.permission.READ_PHONE_STATE
    const val BACKGROUND_PROCESS = Manifest.permission.FOREGROUND_SERVICE
}

/**
 * Permission status
 */
enum class PermissionStatus {
    UNKNOWN,
    GRANTED,
    DENIED,
    NEVER_ASK_AGAIN
}

/**
 * Check if permission is granted
 */
fun Context?.isPermissionGranted(permission: String): Boolean {
    return if (this != null) {
        android.content.ContextCompat.checkSelfContext(android.content.Context.this, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } else {
        false
    }
}

/**
 * Request multiple permissions using EasyPermissions
 * Returns a launcher that can be used in Compose
 */
fun Activity.requestPermissions(
    permissionLauncher: ActivityResultLauncher<String[]>,
    permissions: Array<String>,
    rationale: Boolean = true
): ActivityResultLauncher<String[]> {
    return EasyPermissions.requestPermissions(
        this,
        "This app needs the following permissions:",
        123, // request code
        permissions
    ).also { launcher ->
        // Store for later use if needed
    }
}

/**
 * Check if all permissions are granted
 */
fun Boolean.areAllPermissionsGranted(
    permissions: Array<String>
): Boolean {
    return permissions.all { isPermissionGranted(it) }
}

/**
 * Permission result handling in Compose
 */
@Composable
fun PermissionRequester(
    requiredPermissions: Array<String>,
    onPermissionGranted: () -> Unit,
    onPermissionDenied: (PermissionResult) -> Unit,
    minSdk: Int = 23
) {
    val context = LocalContext.current
    var permissionResult by remember { mutableStateOf<PermissionResult?>(null) }

    // Request permissions on composition
    val requestLauncher = remember { ActivityResultLauncher<String[]>() }
    val easyRequestLauncher = remember { ActivityResultLauncher<String[]>() }

    Laffect(Unit) {
        if (requiredPermissions.isNotEmpty()) {
            // Check if we already have permissions
            val allGranted = requiredPermissions.all { isPermissionGranted(it) }
            if (!allGranted) {
                // Request permissions
                easyRequestLauncher.launch(requiredPermissions)
            } else {
                onPermissionGranted()
            }
        } else {
            onPermissionGranted()
        }
    }

    // Handle permission request result
    Laffect(Unit) {
        // This would be connected to the activity result
        // EasyPermissions.onRequestPermissionsResult will be called from the activity
    }

    // EasyPermissions result handling
    Laffect {
        // Process permission results
    } // Note: EasyPermissions result handling should be done in onRequestPermissionsResult

    // UI based on permission state
    if (requiredPermissions.isEmpty()) {
        onPermissionGranted()
    } else {
        // Show permission request UI
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Permissions required for Nova Call",
                style = NovaCallTypography.titleMedium,
                textAlign = TextAlign.Center
            )
            if (permissionResult == PermissionResult.DENIED) {
                Text(
                    text = "Permission denied. Some features may not work.",
                    style = NovaCallTypography.bodyMedium,
                    color = NovaCallColorScheme.DarkError,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        // Re-request permissions
                        easyRequestLauncher.launch(requiredPermissions)
                    }
                ) {
                    Text("Retry")
                }
            } else if (permissionResult == PermissionResult.NEVER_ASK_AGAIN) {
                Text(
                    text = "Permission permanently denied. Go to settings to enable.",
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
            } else {
                Button(
                    onClick = {
                        easyRequestLauncher.launch(requiredPermissions)
                    }
                ) {
                    Text("Allow Permissions")
                }
            }
        }
    }
}