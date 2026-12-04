package com.novacall.app.webrtc

import androidx.lifecycle.ViewModel
import com.novacall.app.core.common.Result
import org.webrtc.*;
import javax.inject.Inject
import kotlin.coroutines.Continuation
import kotlin.coroutines.jvm.internal.ContinuationImpl
import kotlin.coroutines.jvm.internal.DebugMetadata

/**
 * WebRTC PeerConnection Manager - handles peer connection setup and signaling
 */
class PeerConnectionManager @Inject constructor() : ViewModel() {

    // Peer connection factory
    private val factory: PeerConnectionFactory = PeerConnectionFactory.initialize()

    // Peer connection
    private var peerConnection: PeerConnection? = null

    // Local and remote descriptions
    private var localSdp: SessionDescription? = null
    private var remoteSdp: SessionDescription? = null

    // ICE servers (STUN/TURN)
    private val iceServers = listOf(
        IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        IceServer.builder("stun:stun2.l.google.com:19302").createIceServer(),
        IceServer.builder("stun:stun3.l.google.com:19302").createIceServer(),
        IceServer.builder("stun:stun4.l.google.com:19302").createIceServer()
    )

    // State flows
    private val _connectionState = mutableStateOf<PeerConnectionState>(PeerConnectionState.IDLE)
    val connectionState: Flow<PeerConnectionState> = _connectionState.asFlow()

    private val _isInitiator = mutableStateOf(false)
    val isInitiator: Flow<Boolean> = _isInitiator.asFlow()

    enum class PeerConnectionState {
        IDLE,
        CREATING_OFFER,
        HAS_OFFER,
        CREATING_ANSWER,
        HAS_ANSWER,
        FAILED,
        CLOSED
    }

    /**
     * Create a new peer connection for calling
     */
    fun createPeerConnection(isInitiator: Boolean, videoEnabled: Boolean = true): PeerConnection {
        this._isInitiator.value = isInitiator

        val peerConnectionParameters = PeerConnectionParameters(
            iceServers = iceServers,
            sdpSemantics = SdpSemantics.UNIFIED_PLAN_OLD,
            enableDtlsSrtp = true
        )

        // Create peer connection
        peerConnection = factory.createPeerConnection(
            peerConnectionParameters,
            object : PeerConnection.Observer() {
                override fun onSignalingStateChange(state: SessionDescriptionObserver.SdpType) {
                    Log.d("NovaCall", "Signaling state: $state")
                    updateConnectionState()
                }

                override fun onIceConnectionStateChange(state: IceConnectionObserver.IceConnectionState) {
                    Log.d("NovaCall", "ICE connection state: $state")
                    updateConnectionState()
                }

                override fun onIceCandidate(candidate: IceCandidate) {
                    // Send ICE candidate via signaling
                    val candidateStr = candidate.sdp
                    // TODO: Send to signaling server
                    Log.d("NovaCall", "Local ICE candidate: $candidateStr")
                }

                override fun onAddedTrack(
                    track: RemoteTrack,
                    sender: PeerConnection.EncoderParameters
                ) {
                    Log.d("NovaCall", "Track added: ${track.kind}")
                }

                override fun onIceGatheringComplete() {
                    Log.d("NovaCall", "ICE gathering complete")
                }

                override fun onRenegotiationNeeded() {
                    // Handle renegotiation
                }
            }
        )

        if (peerConnection == null) {
            throw IllegalStateException("Failed to create peer connection")
        }

        _connectionState.value = PeerConnectionState.CREATING_OFFER
        return peerConnection!!
    }

    /**
     * Create SDP offer (for caller)
     */
    fun createOffer(): SessionDescription? {
        if (peerConnection == null) {
            return null
        }

        return peerConnection!!.createOffer(
            object : SdpObserver {
                override fun onSuccess(sdp: SessionDescription) {
                    localSdp = sdp
                    peerConnection!!.setLocalDescription(
                        object : SdpObserver {
                            override fun onSuccess() {
                                Log.d("NovaCall", "Local description set success")
                                _connectionState.value = PeerConnectionState.HAS_OFFER
                            }

                            override fun onFailure(errorString: String) {
                                Log.e("NovaCall", "Local description set failure: $errorString")
                                _connectionState.value = PeerConnectionState.FAILED
                            }
                        },
                        sdp
                    )
                }

                override fun onFailure(errorString: String) {
                    Log.e("NovaCall", "Create offer failure: $errorString")
                    _connectionState.value = PeerConnectionState.FAILED
                }
            },
            null
        )
    }

    /**
     * Set remote description (answer from callee)
     */
    fun setRemoteDescription(sdp: SessionDescription) {
        remoteSdp = sdp
        peerConnection!!.setRemoteDescription(
            object : SdpObserver {
                override fun onSuccess() {
                    Log.d("NovaCall", "Remote description set success")
                    _connectionState.value = PeerConnectionState.HAS_ANSWER
                }

                override fun onFailure(errorString: String) {
                    Log.e("NovaCall", "Remote description set failure: $errorString")
                    _connectionState.value = PeerConnectionState.FAILED
                }
            },
            sdp
        )
    }

    /**
     * Create SDP answer (for callee)
     */
    fun createAnswer(): SessionDescription? {
        if (peerConnection == null || remoteSdp == null) {
            return null
        }

        return peerConnection!!.createAnswer(
            object : SdpObserver {
                override fun onSuccess(sdp: SessionDescription) {
                    localSdp = sdp
                    peerConnection!!.setLocalDescription(
                        object : SdpObserver {
                            override fun onSuccess() {
                                Log.d("NovaCall", "Local answer description set success")
                                _connectionState.value = PeerConnectionState.HAS_ANSWER
                            }

                            override fun onFailure(errorString: String) {
                                Log.e("NovaCall", "Local answer description set failure: $errorString")
                                _connectionState.value = PeerConnectionState.FAILED
                            }
                        },
                        sdp
                    )
                }

                override fun onFailure(errorString: String) {
                    Log.e("NovaCall", "Create answer failure: $errorString")
                    _connectionState.value = PeerConnectionState.FAILED
                }
            },
            remoteSdp
        )
    }

    /**
     * Add ICE candidate
     */
    fun addIceCandidate(candidate: IceCandidate) {
        if (peerConnection != null) {
            peerConnection!!.addIceCandidate(candidate)
        }
    }

    /**
     * Get local ICE candidates
     */
    fun getLocalCandidates(): List<IceCandidate> {
        return peerConnection?.pendingIceCandidates ?: emptyList()
    }

    /**
     * Get remote ICE candidates (from signaling)
     */
    fun handleRemoteCandidate(candidateStr: String): IceCandidate? {
        try {
            return factory.iceParser.parseCandidates(candidateStr).firstOrNull()
        } catch (e: Exception) {
            Log.e("NovaCall", "Failed to parse remote candidate", e)
            return null
        }
    }

    /**
     * Hang up / close peer connection
     */
    fun hangup() {
        peerConnection?.close()
        peerConnection = null
        localSdp = null
        remoteSdp = null
        _connectionState.value = PeerConnectionState.CLOSED
        Log.d("NovaCall", "Peer connection closed")
    }

    /**
     * Update connection state flow
     */
    private fun updateConnectionState() {
        if (peerConnection == null) {
            _connectionState.value = PeerConnectionState.IDLE
            return
        }

        val iceState = peerConnection!!.iceConnectionState
        val sdpState = peerConnection!!.sdpSemantics

        when (iceState) {
            IceConnectionObserver.IceConnectionState.CONNECTED -> {
                _connectionState.value = PeerConnectionState.CONNECTED
            }
            IceConnectionObserver.IceConnectionState.DISCONNECTED -> {
                _connectionState.value = PeerConnectionState.DISCONNECTED
            }
            IceConnectionObserver.IceConnectionState.CLOSED -> {
                _connectionState.value = PeerConnectionState.CLOSED
            }
            else -> {
                _connectionState.value = when (iceState) {
                    IceConnectionObserver.IceConnectionState.STARTED -> PeerConnectionState.CREATING_OFFER
                    IceConnectionObserver.IceConnectionState.MORE_CANDIDATES -> PeerConnectionState.CREATING_ANSWER
                    else -> PeerConnectionState.IDLE
                }
            }
        }
    }

    /**
     * Get peer connection parameters
     */
    data class PeerConnectionParameters(
        val iceServers: List<IceServer> = emptyList(),
        val sdpSemantics: SdpSemantics = SdpSemantics.UNIFIED_PLAN,
        val enableDtlsSrtp: Boolean = true
    )
}