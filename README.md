# Nova Call - Android Calling Application

## Overview
Nova Call is a complete, production-oriented Android calling application combining real SIM dialer functionality and internet-based voice/video calling, with a maintainable architecture and a GitHub-ready codebase.

## Project Structure
```
NovaCall/
├── app/
│   ├── src/main/java/com/novacall/app/
│   │   ├── core/
│   │   │   ├── common/
│   │   │   ├── designsystem/
│   │   │   ├── navigation/
│   │   │   ├── database/
│   │   │   ├── network/
│   │   │   └── permissions/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── NovaCallDatabase.kt
│   │   │   │   ├── LocalDataSource.kt
│   │   │   │   └── PreferencesDataStore.kt
│   │   │   └── repository/
│   │   │       ├── CallHistoryRepository.kt
│   │       └── ContactsRepository.kt
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── CallRecord.kt
│   │   │   │   └── Contact.kt
│   │   │   └── usecase/
│   │   │       ├── InsertCallRecordUseCase.kt
│   │       └── GetAllCallRecordsUseCase.kt
│   │   ├── telephony/
│   │   │   ├── dialer/
│   │   │   │   └── DialerScreen.kt
│   │   │   ├── incall/
│   │   │   │   └── NovaCallInCallService.kt
│   │   │   └── telecom/
│   │   │       ├── IncomingCallActivity.kt
│   │   │       └── ActiveCallActivity.kt
│   │   ├── webrtc/
│   │   │   ├── signaling/
│   │   │   │   └── SignalingViewModel.kt
│   │   │   ├── audio/
│   │   │   │   └── WebRtcAudioManager.kt
│   │   │   ├── video/
│   │   │   │   └── WebRtcVideoManager.kt
│   │   │   └── PeerConnectionManager.kt
│   │   ├── features/
│   │   │   ├── onboarding/
│   │   │   ├── auth/
│   │   │   ├── home/
│   │   │   ├── contacts/
│   │   │   ├── favorites/
│   │   │   ├── keypad/
│   │   │   ├── simcalling/
│   │   │   ├── internetcalling/
│   │   │   ├── profile/
│   │   │   ├── settings/
│   │   │   └── about/
│   │   └── di/
│   │       └── AppModule.kt
│   ├── src/main/AndroidManifest.xml
│   ├── res/
│   ├── java/
│   └── jni/
├── backend/
│   ├── src/
│   │   ├── auth/
│   │   ├── users/
│   │   ├── signaling/
│   │   ├── calls/
│   │   └── notifications/
│   ├── .env.example
│   ├── README.md
│   └── tests/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.properties
└── CONTRIBUTING.md
```

## Features

### 1. SIM Calling (Android Telecom)
- Default phone dialer using Android APIs
- InCallService integration
- TelecomManager for outgoing calls
- Incoming call handling with display
- Answer/reject/end calls
- Mute/unmute microphone
- Speakerphone enable/disable
- Bluetooth audio routing
- Call duration display
- Call waiting and multiple calls support
- SIM selection for multi-SIM devices

### 2. Internet Calling (WebRTC)
- User registration and login
- One-to-one voice and video calling
- PeerConnection with SDP offer/answer
- ICE candidate exchange
- STUN server configuration
- TURN server support (configurable)
- Incoming call notifications
- Camera switching (front/rear)
- Microphone mute
- Speakerphone

### 3. Contacts & Favorites
- Read contacts after permission approval
- Search by name and phone number
- Contact detail screen with profile image
- Favorites management
- Alphabetical contact list
- Add contact using Android Contacts Provider
- Edit contact through intents

### 4. Call History
- Incoming, outgoing, missed, rejected calls
- Call timestamps and durations
- Contact name and number display
- Callback button
- Filter by call type
- Search history
- Clear history with confirmation

### 5. Authentication & Profile
- Login and registration
- User profile with unique ID
- Online/offline status
- Push notification tokens

### 6. Bottom Navigation
- Favorites, Recents, Contacts, Keypad, Profile/Settings
- Material Design 3 interface
- AMOLED dark mode support
- Light mode

### 7. Notifications
- Firebase Cloud Messaging integration
- Incoming call notifications
- Notification channels
- Accept/reject actions

### 8. Local Storage
- Room database for call records and contacts
- DataStore for preferences
- Secure token storage using Android Keystore

### 9. Permissions
- Runtime permission handling
- Permission denied states
- Settings redirect for permanent denials

## Backend Requirements

### Signaling Server (WebSocket)
- Socket.IO or similar WebSocket protocol
- SDP offer/answer exchange
- ICE candidate exchange
- Call invitation and rejection
- User presence (online/offline)

### TURN Server
- STUN servers (Google default)
- TURN server with configurable credentials
- Expiring TURN passwords (short-lived)

### Firebase Configuration
- Firebase Cloud Messaging project
- Sender ID and server key
- FCM token registration and refresh

## Setup Instructions

### 1. Android SDK
- Install Android SDK 34 (target) and 24 (min)
- Set ANDROID_HOME or update local.properties
- Install platform-tools and build-tools 34.0.0

### 2. Backend Setup
```bash
cd backend
npm install
# Configure .env with:
# - Firebase project settings
# - TURN server credentials
# - WebSocket URL
npm run dev
```

### 3. Firebase Configuration
1. Create Firebase project
2. Add Android app (com.novacall.app)
3. Download google-services.json
4. Place in app/
5. Enable Firebase Messaging

### 4. Building the App
```bash
cd NovaCall
./gradlew clean
./gradlew test          # Run unit tests
./gradlew assembleDebug # Build debug APK
# APK location: app/build/outputs/apk/debug/app-debug.apk
```

### 5. Running Tests
```bash
./gradlew test
# Unit tests and some compose UI tests
```

## Known Limitations

1. **WebRTC Requires Backend**: Full WebRTC calling requires a configured backend with WebSocket signaling and TURN server. Without backend configuration, internet calling features will not function.

2. **SIM Calling Permissions**: Some telephony features require runtime permissions that users must grant. Behavior may vary by Android version and device manufacturer.

3. **Multi-SIM Support**: Basic SIM selection implemented; advanced multi-SIM features may require additional carrier support.

4. **Camera Permissions**: Front/rear camera switching requires camera permission, which may be denied by users.

5. **Background Execution**: Android background execution restrictions may affect call reception when app is not in foreground.

6. **Firebase Configuration**: Push notifications require Firebase project configuration. Without it, incoming internet call notifications will not be received.

7. **Testing**: Many tests require a physical Android device, another user account, or a configured backend to verify full functionality.

## License
MIT License - See LICENSE file for details.

## Contributing
See CONTRIBUTING.md for development guidelines and pull request process.