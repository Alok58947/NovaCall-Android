package com.novacall.app.internetcalling

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.webrtc.signaling.SignalingViewModel
import com.novacall.app.webrtc.PeerConnectionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Internet Calling screen - handles WebRTC voice/video calls
 */
class InternetCallActivity : AppCompatActivity() {

    private var navController: androidx.navigation.NavController? = null
    private var signaling: SignalingViewModel? = null
    private var peerConnection: PeerConnectionManager? = null

    // Permission launcher
    private val permissionLauncher: ActivityResultLauncher<String[]> =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            // Handle permissions
        }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState)

        // Check permissions
        checkWebRtcPermissions()

        setContent {
            InternetCallScreen(
                onHangup = { finish() },
                onMuteToggle = { toggleMute(it) },
                onCameraToggle = { toggleCamera(it) },
                onSwitchCamera = { switchCamera() },
                signalingViewModel = signaling ?: initializeSignaling(),
                peerConnectionManager = peerConnection ?: initializePeerConnection(),
                navController = findNavController(R.id.nav_host_fragment)
            )
        }
    }

    /**
     * Check WebRTC permissions
     */
    private fun checkWebRtcPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.RECORD_AUDIO)
            }
            if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.CAMERA)
            }
        }

        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toArray(
                ))
        }
    }

    /**
     * Initialize signaling component
     */
    private fun initializeSignaling(): SignalingViewModel {
        signaling = SignalingViewModel()
        return signaling!!
    }

    /**
     * Initialize peer connection
     */
    private fun initializePeerConnection(): PeerConnectionManager {
        peerConnection = PeerConnectionManager()
        return peerConnection!!
    }

    /**
     * Toggle mute
     */
    private fun toggleMute(enabled: Boolean) {
        // TODO: Toggle microphone mute
    }

    /**
     * Toggle camera
     */
    private fun toggleCamera(enabled: Boolean) {
        // TODO: Toggle camera on/off
    }

    /**
     * Switch camera (front/rear)
     */
    private fun switchCamera() {
        // TODO: Switch camera
    }
}

/**
 * Internet calling screen composable
 */
@Composable
fun InternetCallScreen(
    onHangup: () -> Unit,
    onMuteToggle: (Boolean) -> Unit,
    onCameraToggle: (Boolean) -> Unit,
    onSwitchCamera: () -> Unit,
    signalingViewModel: SignalingViewModel,
    peerConnectionManager: PeerConnectionManager,
    navController: androidx.navigation.NavController?,
    modifier: Modifier = Modifier
) {
    // State
    var isMuted by remember { mutableStateOf(false) }
    var isCameraOn by remember { mutableStateOf(true) }
    var callDuration by remember { mutableStateOf(0L) }
    var callStartTime by remember { mutableStateOf(System.currentTimeMillis()) }

    // Collect signaling state
    val currentState by signalingViewModel.state.collectAsState()
    val callId by signalingViewModel.callId.collectAsState()

    // Collect ICE candidates
    val remoteCandidates by signalingViewModel.remoteCandidates.collectAsState()
    val localCandidates by signalingViewModel.localCandidates.collectAsState()

    // Set up peer connection observation
    LaunchedEffect(Unit) {
        // Observe connection state changes
        signalingViewModel.connectionState.collect { state ->
            // Handle state changes
        }
    }

    // Collect call duration
    LaunchedEffect(currentState) {
        if (currentState == SignalingViewModel.PeerConnectionState.CONNECTED) {
            callStartTime = System.currentTimeMillis()
        }
    }

    // Duration timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            callDuration = System.currentTimeMillis() - callStartTime
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // User info
            Text(
                text = "Internet Call",
                style = NovaCallTypography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.weight(1f))

            // Hangup button
            Button(
                onClick = onHangup,
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NovaCallColorScheme.DarkError,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.CallEnd,
                    contentDescription = "Hang up",
                    tint = Color.White
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Video area (placeholder for now)
        if (currentState == SignalingViewModel.PeerConnectionState.CONNECTED) {
            // Remote video
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(120.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Remote Video",
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            }
        } else {
            // Waiting for call
            Text(
                text = "Waiting for connection...",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(64.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Call duration
        Text(
            text = "Duration: ${formatDuration(callDuration)}",
            style = NovaCallTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(24.dp))

        // Action controls
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Mute button
            Button(
                onClick = { onMuteToggle(!isMuted) },
                modifier = Modifier
                    .width(64.dp)
                    .height(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMuted) NovaCallColorScheme.DarkError else MaterialTheme.colorScheme.surface,
                    contentColor = if (isMuted) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isMuted) "Unmute" : "Mute",
                    style = NovaCallTypography.labelSmall
                )
            }

            // Camera toggle
            Button(
                onClick = { onCameraToggle(!isCameraOn) },
                modifier = Modifier
                    .width(64.dp)
                    .height(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCameraOn) MaterialTheme.colorScheme.surface else NovaCallColorScheme.DarkError,
                    contentColor = if (isCameraOn) MaterialTheme.colorScheme.onSurface else Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Image(
                    painter = if (isCameraOn) {
                        androidx.compose.ui painter painterResource(
                            id = androidx.compose.R.drawable.ic_baseline_videocam_24
                        )
                    } else {
                        androidx.compose.ui painter painterResource(
                            id = androidx.compose.R.drawable.ic_baseline_videocam_off_24
                        )
                    },
                    contentDescription = if (isCameraOn) "Camera off" : "Camera on",
                    tint = if (isCameraOn) MaterialTheme.colorScheme.onSurface else Color.White
                )
            }

            // Switch camera
            Button(
                onClick = onSwitchCamera,
                modifier = Modifier
                    .width(64.dp)
                    .height(32.dp),
                content = {
                    Image(
                        painter = painterResource(
                            id = androidx.compose.R.drawable.ic_baseline_cameraswitch_24
                        ),
                        contentDescription = "Switch camera",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }

        Spacer(Modifier.weight(1f))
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