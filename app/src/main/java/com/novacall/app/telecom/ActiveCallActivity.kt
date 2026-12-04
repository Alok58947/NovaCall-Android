package com.novacall.app.telecom

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.Call
import android.telecom.IncallService
import android.telecom.TelecomManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.novacall.app.R
import com.novacall.app.core.designsystem.CallStateIndicator
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.domain.model.CallRecord
import kotlinx.coroutines.*

/**
 * Active call screen - handles ongoing calls
 */
class ActiveCallActivity : AppCompatActivity() {

    private var navController: androidx.navigation.NavController? = null
    private var callState: String = "IDLE"
    private var callDuration: Long = 0
    private var muteEnabled: Boolean = false
    private var speakerEnabled: Boolean = false
    private var currentCall: Call? = null

    // Permission launcher
    private val permissionLauncher: ActivityResultLauncher<String[]> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            // Handle permissions
        }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState)

        // Check permissions
        checkTelephonyPermissions()

        setContent {
            ActiveCallScreen(
                onEndCall = { endCall() },
                onMuteToggle = { toggleMute(it) },
                onSpeakerToggle = { toggleSpeaker(it) },
                callDuration = { callDuration },
                navController = findNavController(R.id.nav_host_fragment)
            )
        }
    }

    /**
     * Check telephony permissions
     */
    private fun checkTelephonyPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.MODIFY_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.MODIFY_PHONE_STATE)
            }
            if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_PHONE_STATE)
            }
            if (checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ANSWER_PHONE_CALLS)
            }
        }

        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toArray())
        }
    }

    /**
     * Toggle mute state
     */
    private fun toggleMute(enabled: Boolean) {
        muteEnabled = enabled
        // Send mute command
        // if (currentCall != null) {
        //     currentCall?.setMute(enabled)
        // }
    }

    /**
     * Toggle speakerphone
     */
    private fun toggleSpeaker(enabled: Boolean) {
        speakerEnabled = enabled
        // Send speaker command
        // if (currentCall != null) {
        //     currentCall?.setSpeakerphoneEnabled(enabled)
        // }
    }

    /**
     * End active call
     */
    private fun endCall() {
        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager

        // Get the active call
        val call = telecomManager.getActiveCalls()?.firstOrNull()

        if (call != null) {
            call.hangup()
            finish()
        }
    }
}

/**
 * Active call screen composable
 */
@Composable
fun ActiveCallScreen(
    onEndCall: () -> Unit,
    onMuteToggle: (Boolean) -> Unit,
    onSpeakerToggle: (Boolean) -> Unit,
    callDuration: Long,
    navController: androidx.navigation.NavController?,
    modifier: Modifier = Modifier
) {
    // Get call details from intent
    val intent = LocalContext.current.intent
    val contactName = intent.getStringExtra("contact_name") ?: "Contact"
    val phoneNumber = intent.getStringExtra("phone_number") ?: "Unknown number"

    var localMute by remember { mutableStateOf(false) }
    var localSpeaker by remember { mutableStateOf(false) }

    // Update call duration
    // val duration by LaunchedEffect(Unit) {
    //     // TODO: Observe actual call duration
    // }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Header with contact info and call controls
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Contact info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = contactName,
                    style = NovaCallTypography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = phoneNumber,
                    style = NovaCallTypography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Call controls
            Spacer(Modifier.width(8.dp))
            // Mute button
            Button(
                onClick = { onMuteToggle(localMute) },
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (localMute) NovaCallColorScheme.DarkError else MaterialTheme.colorScheme.surface,
                    contentColor = if (localMute) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = if (localMute) {
                        androidx.compose.material.icons.Filled.MicOff
                    } else {
                        androidx.compose.material.icons.Filled.Mic
                    },
                    contentDescription = if (localMute) "Unmute" else "Mute",
                    tint = if (localMute) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }

            // Speaker button
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { onSpeakerToggle(localSpeaker) },
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (localSpeaker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (localSpeaker) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = if (localSpeaker) {
                        androidx.compose.material.icons.Filled.SpeakerGroup
                    } else {
                        androidx.compose.material.icons.Filled.Speaker
                    },
                    contentDescription = if (localSpeaker) "Speaker off" else "Speaker on",
                    tint = if (localSpeaker) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Call state indicator
        CallStateIndicator(callState = "ACTIVE")

        Spacer(Modifier.height(16.dp))

        // Call duration
        Text(
            text = "Duration: ${formatDuration(callDuration)}",
            style = NovaCallTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(32.dp))

        // End call button
        Button(
            onClick = onEndCall,
            modifier = Modifier
                .width(120.dp)
                .height(48.dp)
                .background(NovaCallColorScheme.DarkError, RoundedCornerShape(24.dp)),
            enabled = callState != "ENDED"
        ) {
            Text(
                text = "End Call",
                style = NovaCallTypography.titleLarge.copy(
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Format duration to mm:ss
 */
private fun formatDuration(millis: Long): String {
    val minutes = (millis / 60000).toInt()
    val seconds = (((millis % 60000) / 1000) % 60).toInt()
    return "$minutes:${seconds.joinToString("0")}"
}