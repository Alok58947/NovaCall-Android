package com.novacall.app.telecom

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.novacall.app.R
import com.novacall.app.core.designsystem.CallStateIndicator
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.domain.model.CallRecord

/**
 * Incoming call screen - handles incoming calls via Android Telecom
 */
class IncomingCallActivity : AppCompatActivity() {

    private var navController: androidx.navigation.NavController? = null
    private var callState: String = "IDLE"
    private var incomingNumber: String = ""
    private var incomingName: String = ""

    // Permission launcher for phone calls
    private val phoneCallLauncher: ActivityResultLauncher<String[]> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Handle permission result
        }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState)

        // Check permissions
        checkCallPermissions()

        setContent {
            IncomingCallScreen(
                onAnswer = { answerCall() },
                onReject = { rejectCall() },
                navController = findNavController(R.id.nav_host_fragment)
            )
        }
    }

    /**
     * Check and request necessary permissions
     */
    private fun checkCallPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_PHONE_STATE)
            }
            if (checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ANSWER_PHONE_CALLS)
            }
            if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.CALL_PHONE)
            }
        }

        if (permissions.isNotEmpty()) {
            // Request permissions
            phoneCallLauncher.launch(permissions.toArray(
##
            ))
        }
    }

    /**
     * Answer incoming call
     */
    private fun answerCall() {
        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager

        // Get the current incoming call
        val call = telecomManager.getActiveCalls()?.firstOrNull()

        if (call != null) {
            call.answer()
            // Navigate to active call screen
            // this@IncomingCallActivity.navigateToActiveCall()
        }
    }

    /**
     * Reject incoming call
     */
    private fun rejectCall() {
        val telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager

        // Get the current incoming call
        val call = telecomManager.getActiveCalls()?.firstOrNull()

        if (call != null) {
            call.reject()
            // Finish this activity
            finish()
        }
    }
}

/**
 * Incoming call screen composable
 */
@Composable
fun IncomingCallScreen(
    onAnswer: () -> Unit,
    onReject: () -> Unit,
    navController: androidx.navigation.NavController?,
    modifier: Modifier = Modifier
) {
    // Get intent extras
    val intent = LocalContext.current.intent
    val number = intent.getStringExtra("phone_number") ?: "Unknown"
    val name = intent.getStringExtra("contact_name") ?: ""

    var callDuration by remember { mutableStateOf(0L) }
    var callStartTime by remember { mutableStateOf(System.currentTimeMillis()) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Caller info
        Card(
            modifier = Modifier
                .width(280.dp)
                .height(120.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp)),
            elevation = 8.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                // Contact avatar
                ContactAvatar(
                    contactName = if (name.isNotEmpty()) name else "📞",
                    contentDescription = "Incoming call",
                    size = 64.dp
                )

                Spacer(Modifier.height(16.dp))

                // Caller name/number
                Text(
                    text = if (name.isNotEmpty()) name else "Incoming Call",
                    style = NovaCallTypography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                // Caller number
                Text(
                    text = number,
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                // Call duration (counting up)
                callDuration = System.currentTimeMillis() - callStartTime
                Text(
                    text = formatCallDuration(callDuration),
                    style = NovaCallTypography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Answer button
            Button(
                onClick = onAnswer,
                modifier = Modifier
                    .width(80.dp)
                    .height(48.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)),
                enabled = callState != "ANSWERING"
            ) {
                Text(
                    text = "Answer",
                    style = NovaCallTypography.titleLarge.copy(
                        color = MaterialTheme.colorScheme.onPrimary
                    ),
                    textAlign = TextAlign.Center
                )
            }

            // Reject button
            Button(
                onClick = onReject,
                modifier = Modifier
                    .width(80.dp)
                    .height(48.dp)
                    .background(NovaCallColorScheme.DarkError, RoundedCornerShape(24.dp)),
                enabled = callState != "ANSWERING"
            ) {
                Text(
                    text = "Reject",
                    style = NovaCallTypography.titleLarge.copy(
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Format call duration into mm:ss format
 */
private fun formatCallDuration(millis: Long): String {
    val minutes = (millis / 60000).toInt()
    val seconds = ((millis % 60000) / 1000).toInt()
    return String.format("%02d:%02d", minutes, seconds)
}