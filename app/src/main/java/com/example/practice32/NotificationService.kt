package com.example.practice32

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput

class NotificationService(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "my_notification_channel"
        const val NOTIFICATION_ID = 1
        const val KEY_TEXT_REPLY = "key_text_reply"
        const val ACTION_BUTTON = "action_button"
        const val ACTION_REPLY = "action_reply"
        const val ACTION_OPEN_APP = "action_open_app"
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "My Notification Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for notifications with actions"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 100, 200, 300)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification() {
        try {
            // Создаем уникальную вибрацию
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val vibrationPattern = longArrayOf(0, 100, 200, 300, 400, 500)
                    vibrator.vibrate(VibrationEffect.createWaveform(vibrationPattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(500)
                }
            }

            // Основное намерение для открытия приложения
            val mainIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val mainPendingIntent = PendingIntent.getActivity(
                context,
                0,
                mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            // Намерение для кнопки действия
            val buttonIntent = Intent(context, NotificationReceiver::class.java).apply {
                action = ACTION_BUTTON
            }
            val buttonPendingIntent = PendingIntent.getBroadcast(
                context,
                1,
                buttonIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            // Намерение для ответа
            val replyIntent = Intent(context, NotificationReceiver::class.java).apply {
                action = ACTION_REPLY
            }
            val replyPendingIntent = PendingIntent.getBroadcast(
                context,
                2,
                replyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            // RemoteInput для поля ввода текста
            val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY)
                .setLabel("Введите ваш ответ")
                .build()

            // Действие для ответа
            val replyAction = NotificationCompat.Action.Builder(
                R.drawable.ic_reply,
                "Ответить",
                replyPendingIntent
            ).addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .build()

            // Создаем уведомление
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("Уведомление с действиями")
                .setContentText("Нажмите для открытия приложения")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(mainPendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(longArrayOf(0, 100, 200, 300))
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .addAction(R.drawable.ic_action, "Действие", buttonPendingIntent)
                .addAction(replyAction)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()

            notificationManager.notify(NOTIFICATION_ID, notification)
            Log.d("NotificationService", "Notification shown successfully")

        } catch (e: Exception) {
            Log.e("NotificationService", "Error showing notification", e)
        }
    }
}