package com.example.practice32

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.core.app.RemoteInput

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        Log.d("NotificationReceiver", "Received action: ${intent?.action}")

        when (intent?.action) {
            NotificationService.ACTION_BUTTON -> {
                Toast.makeText(context, "Кнопка нажата!", Toast.LENGTH_SHORT).show()
                Log.d("NotificationReceiver", "Button action processed")
            }
            NotificationService.ACTION_REPLY -> {
                val remoteInput = RemoteInput.getResultsFromIntent(intent)
                val replyText = remoteInput?.getCharSequence(NotificationService.KEY_TEXT_REPLY)

                Toast.makeText(
                    context,
                    "Ответ: $replyText",
                    Toast.LENGTH_LONG
                ).show()
                Log.d("NotificationReceiver", "Reply action processed: $replyText")
            }
            else -> {
                Log.w("NotificationReceiver", "Unknown action: ${intent?.action}")
            }
        }
    }
}