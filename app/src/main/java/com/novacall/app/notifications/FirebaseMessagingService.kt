package com.novacall.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import javax.inject.Inject

/**
 * Firebase Messaging Service - handles incoming push notifications
 */
class NovaCallFirebaseMessagingService : FirebaseMessagingService() {

    private static val NOTIFICATION_CHANNEL_ID = "novacall_incoming_calls"
    private static val NOTIFICATION_CHANNEL_NAME = "Nova Call Incoming Calls"
    private static val NOTIFICATION_ID = 1001

    @Inject
    lateinit var preferencesDataStore: com.novacall.app.data.datastore.PreferencesDataStore

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        // Save the FCM token to DataStore
        preferencesDataStore.setDeviceToken(token)

        Log.d("NovaCall", "FCM Token: $token")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Handle incoming message
        val notification = remoteMessage.notification
        val data = remoteMessage.data

        if (notification != null || data.isNotEmpty()) {
            // Show notification for incoming call
            showIncomingCallNotification(
                remoteMessage.from,
                data["title"] ?: "Incoming Call",
                data["body"] ?: "You have an incoming call",
                data["contact_name"] ?: "",
                data["phone_number"] ?: ""
            )
        }
    }

    /**
     * Show incoming call notification
     */
    private fun showIncomingCallNotification(
        sender: String,
        title: String,
        body: String,
        contactName: String,
        phoneNumber: String
    ) {
        // Create notification channel (only on Android O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Incoming call notifications for Nova Call"
                enableLights(true)
                lightColor = androidx.compose.ui.graphics.Color.GREEN
                enableVibration(true)
                setPattern(NotificationPattern.DEFAULT)
            }

            val notificationManager = getSystemService(
                NotificationManager::class.java
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Build notification
        val notification = NotificationCompat.Builder(
            this, NOTIFICATION_CHANNEL_ID
        ).setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (contactName.isNotEmpty()) "$contactName is calling" : "Incoming Call")
            .setContentText(phoneNumber)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(body)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(android.media.RingtoneManager.getDefaultUri(
                android.media.RingtoneType.NOTIFICATION
            ))
            .addAction(
                android.app.Notification.Action(
                    R.drawable.ic_call_accept,
                    "Answer",
                    PendingIntent.getActivity(
                        this,
                        0,
                        Intent(this, com.novacall.app.telecom.IncomingCallActivity::class.java).apply {
                            putExtra("phone_number", phoneNumber)
                            putExtra("contact_name", contactName)
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            )
            .addAction(
                android.app.Notification.Action(
                    R.drawable.ic_call_reject,
                    "Reject",
                    PendingIntent.getActivity(
                        this,
                        1,
                        Intent(this, com.novacall.app.telecom.IncomingCallActivity::class.java).apply {
                            putExtra("phone_number", phoneNumber)
                            putExtra("contact_name", contactName)
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            )
            .build()

        // Show notification
        val notificationManager = getSystemService(
            NotificationManager::class.java
        )
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}