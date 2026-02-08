package com.antigravity.phoneconnect.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.antigravity.phoneconnect.MainActivity
import com.antigravity.phoneconnect.R
import com.antigravity.phoneconnect.data.api.WebSocketManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Foreground service for maintaining persistent WebSocket connection.
 * Owns the WebSocket lifecycle - connection survives Activity destruction.
 */
@AndroidEntryPoint
class ChatForegroundService : Service() {

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var webSocketManager: WebSocketManager

    companion object {
        private const val CHANNEL_ID = "antigravity_chat_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START_CONNECTION = "com.antigravity.phoneconnect.START_CONNECTION"
        const val ACTION_DISCONNECT = "com.antigravity.phoneconnect.DISCONNECT"

        const val EXTRA_SERVER_URL = "server_url"
        const val EXTRA_COOKIE = "cookie"

        /**
         * Start the service and initiate WebSocket connection.
         */
        fun startConnection(context: Context, serverUrl: String, cookie: String? = null) {
            val intent = Intent(context, ChatForegroundService::class.java).apply {
                action = ACTION_START_CONNECTION
                putExtra(EXTRA_SERVER_URL, serverUrl)
                putExtra(EXTRA_COOKIE, cookie)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        /**
         * Stop the service and disconnect WebSocket.
         */
        fun disconnect(context: Context) {
            val intent = Intent(context, ChatForegroundService::class.java).apply {
                action = ACTION_DISCONNECT
            }
            context.startService(intent)
        }

        /**
         * Legacy method for backward compatibility.
         */
        fun startService(context: Context) {
            val intent = Intent(context, ChatForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, ChatForegroundService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Always start foreground immediately to avoid ANR
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)

        when (intent?.action) {
            ACTION_START_CONNECTION -> {
                val serverUrl = intent.getStringExtra(EXTRA_SERVER_URL)
                val cookie = intent.getStringExtra(EXTRA_COOKIE)
                if (!serverUrl.isNullOrBlank()) {
                    webSocketManager.connect(serverUrl, cookie)
                }
            }
            ACTION_DISCONNECT -> {
                webSocketManager.disconnect()
                stopSelf()
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        webSocketManager.disconnect()
        super.onDestroy()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    /**
     * Creates the notification channel for Android O and above.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Antigravity Chat Connection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent connection to Antigravity"
                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Creates the persistent notification.
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}

