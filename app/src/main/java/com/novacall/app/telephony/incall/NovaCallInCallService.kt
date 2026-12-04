package com.novacall.app.telephony.incall

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.telecom.Call
import android.telecom.CallManager
import android.telecom.IncomingCall
import android.telecom.IncallService
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telecom.VideoState
import android.util.Log
import androidx.core.app.ActivityCompat
import com.novacall.app.R
import com.novacall.app.core.designsystem.CallStateIndicator
import com.novacall.app.domain.model.CallRecord
import kotlinx.coroutines.*

/**
 * InCallService - handles incoming and outgoing calls via Android Telecom
 * This is the core service for managing phone calls in Nova Call
 */
class NovaCallInCallService : IncallService() {

    private var telecomManager: TelecomManager? = null
    private var currentCall: Call? = null
    private var callState: String = "IDLE"
    private var callStartTime: Long = 0
    private var muteEnabled: Boolean = false
    private var speakerEnabled: Boolean = false

    // Coroutine scope for call management
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        telecomManager = getSystemService(TELECOM_SERVICE) as TelecomManager
        startCallStateObserver()
    }

    /**
     * Start observing call state changes
     */
    private fun startCallStateObserver() {
        // Register for call state changes
        val intentFilter = IntentFilter().apply {
            addAction(TelecomManager.ACTION_CALL_STATE_CHANGED)
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent != null) {
                    val state = intent.getStringExtra(TelecomManager.EXTRA_CALL_STATE)
                    if (state != null) {
                        updateCallState(state)
                    }
                }
            }
        }

        registerReceiver(receiver, intentFilter)
    }

    /**
     * Update call state and handle UI updates
     */
    private fun updateCallState(newState: String) {
        callState = newState

        when (newState) {
            "RINGING" -> {
                // Incoming call - show incoming call screen
                Log.d("NovaCall", "Incoming call received")
                showIncomingCallScreen()
            }
            "ACTIVE" -> {
                // Active call - start duration timer
                Log.d("NovaCall", "Call established")
                callStartTime = System.currentTimeMillis()
                startCallDurationTimer()
            }
            "ON_HOLD" -> {
                // Call on hold
                Log.d("NovaCall", "Call on hold")
            }
            "ENDED" -> {
                // Call ended - stop timer and clean up
                Log.d("NovaCall", "Call ended")
                stopCallDurationTimer()
                currentCall = null
                // Return to home screen after short delay
                // Handler().postDelayed({ /* navigate home */ }, 1000)
            }
            "DISCONNECTED" -> {
                Log.d("NovaCall", "Call disconnected")
                stopCallDurationTimer()
                currentCall = null
            }
        }
    }

    /**
     * Show incoming call screen
     */
    private fun showIncomingCallScreen() {
        // Create an incoming call intent
        val intent = Intent(this, IncomingCallActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.putExtra("call_type", "incoming")
        intent.putExtra("call_state", "RINGING")

        // Start the activity
        startActivity(intent)
    }

    /**
     * Start call duration timer
     */
    private fun startCallDurationTimer() {
        coroutineScope.launch {
            while (callState == "ACTIVE" && isActive) {
                delay(1000)
                callDuration = System.currentTimeMillis() - callStartTime
                // Update UI with duration
                // UI will observe this value
            }
        }
    }

    /**
     * Stop call duration timer
     */
    private fun stopCallDurationTimer() {
        // Cancel the timer
        // coroutineScope.cancel()
    }

    /***
     * Check if the service is still active
     */
    private val isActive: Boolean
        get() {
            return this.isInitialized
        }

    /**
     * Mute/unmute the microphone
     */
    fun setMute(mute: Boolean) {
        muteEnabled = mute
        // Send mute command to telecom manager
        if (currentCall != null) {
            try {
                currentCall?.setMute(mute)
            } catch (e: SecurityException) {
                Log.e("NovaCall", "Failed to mute call", e)
            }
        }
    }

    /**
     * Enable/disable speakerphone
     */
    fun setSpeakerphone(speaker: Boolean) {
        speakerEnabled = speaker
        // Send speaker command to telecom manager
        if (currentCall != null) {
            try {
                currentCall?.setSpeakerphoneEnabled(speaker)
            } catch (e: SecurityException) {
                Log.e("NovaCall", "Failed to enable speakerphone", e)
            }
        }
    }

    /**
     * Answer incoming call
     */
    fun answerCall() {
        if (currentCall != null) {
            try {
                currentCall?.answer()
                callState = "ACTIVE"
                startCallDurationTimer()
            } catch (e: SecurityException) {
                Log.e("NovaCall", "Failed to answer call", e)
            }
        }
    }

    /**
     * Reject incoming call
     */
    fun rejectCall() {
        if (currentCall != null) {
            try {
                currentCall?.reject()
                callState = "IDLE"
                stopCallDurationTimer()
            } catch (e: SecurityException) {
                Log.e("NovaCall", "Failed to reject call", e)
            }
        }
    }

    /**
     * End active call
     */
    fun hangupCall() {
        if (currentCall != null) {
            try {
                currentCall?.hangup()
                callState = "IDLE"
                stopCallDurationTimer()
            } catch (e: SecurityException) {
                Log.e("NovaCall", "Failed to end call", e)
            }
        }
    }

    /**
     * Handle incoming call from Telecom
     */
    override fun onInitializeConnection(connection: Connection) {
        super.onInitializeConnection(connection)

        // Set up connection properties
        connection.setVideoState(VideoState.AUDIO_ONLY)

        // Handle incoming connections
        connection.setShouldAssignCallerVideoState(VideoState.OFF)

        Log.d("NovaCall", "Connection initialized: ${connection.id}")
    }

    /**
     * Handle outgoing call initialization
     */
    override fun onInitializeOutgoingConnection(phoneAccountHandle: PhoneAccountHandle?,
                                                  dialedNumber: String?, connection: Connection) {
        super.onInitializeOutgoingConnection(phoneAccountHandle, dialedNumber, connection)

        // Set the dialed number
        if (dialedNumber != null) {
            connection.setDescription(dialedNumber)
        }

        Log.d("NovaCall", "Outgoing connection initialized for: $dialedNumber")
    }

    /**
     * On call created - called when a new call is created
     */
    override fun onCallCreated(call: Call) {
        super.onCallCreated(call)
        currentCall = call

        // Observe call state changes
        val callStateListener = object : Call.CallListener() {
            override fun onStateChanged(state: Int, extras: Bundle?) {
                val stateString = when (state) {
                    Call.STATE_RINGING -> "RINGING"
                    Call.STATE_ACTIVE -> "ACTIVE"
                    Call.STATE_HOLDING -> "ON_HOLD"
                    Call.STATE_DISCONNECTED -> "DISCONNECTED"
                    Call.STATE_ENDED -> "ENDED"
                    else -> "UNKNOWN:$state"
                }
                updateCallState(stateString)
            }
        }

        call.addCallListener(callStateListener)

        Log.d("NovaCall", "Call created: ${call.id}, state: ${callState}")
    }

    /**
     * On destroyed - clean up resources
     */
    override fun onDestroy() {
        super.onDestroy()
        stopCallDurationTimer()
        currentCall = null
        // Unregister receivers
        try {
            unregisterReceiver(receiver)
        } catch (e: IllegalArgumentException) {
            // Already unregistered
        }
        Log.d("NovaCall", "InCallService destroyed")
    }
}

/**
 * Phone call broadcast receiver for system events
 */
class CallStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null) {
            val action = intent.action
            when (action) {
                android.telecom.TelecomManager.ACTION_CALL_STATE_CHANGED -> {
                    val state = intent.getStringExtra(TelecomManager.EXTRA_CALL_STATE)
                    Log.d("NovaCall", "Call state changed: $state")
                    // Could trigger UI updates here
                }
                android.telecom.TelecomManager.ACTION_NEW_OUTGOING_CALL -> {
                    val phoneNumber = intent.getStringExtra(TelecomManager.EXTRA_PHONE_NUMBER)
                    Log.d("NovaCall", "New outgoing call: $phoneNumber")
                }
            }
        }
    }
}

/**
 * Phone account setup for the dialer
 */
object PhoneAccountSetup {

    fun createPhoneAccount(context: Context): PhoneAccount {
        val capabilities = PhoneAccountCapabilities.newBuilder()
            .setAudioCapabilities(
                intArrayOf(android.media.AudioAttributes.QUALITY_DIAL)
            )
            .setVideoCapabilities(
                intArrayOf(VideoState.OFF)
            )
            .build()

        val phoneAccount = PhoneAccount.Builder(
            PhoneAccountHandle("com.novacall.app", null),
            "Nova Call"
        ).setCapabilities(capabilities).setDisplayName("Nova Call").build()

        val telecomManager = context.getSystemService(TELECOM_SERVICE) as TelecomManager
        val intent = Intent(context, NovaCallInCallService::class.java)

        return phoneAccount
    }
}