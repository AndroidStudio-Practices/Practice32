package com.example.practice32

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.practice32.ui.theme.Practice32Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Practice32Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotificationScreen()
                }
            }
        }
    }
}

@Composable
fun NotificationScreen() {
    val context = LocalContext.current
    var notificationCount by remember { mutableStateOf(0) }

    // Запрашиваем разрешения
    RequestNotificationPermission()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Уведомления с действиями",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Button(
            onClick = {
                notificationCount++
                // Проверяем разрешение перед показом уведомления
                if (ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    val notificationService = NotificationService(context)
                    notificationService.showNotification()
                } else {
                    android.widget.Toast.makeText(
                        context,
                        "Нет разрешения на показ уведомлений",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Показать уведомление")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Создано уведомлений: $notificationCount",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text("✅ Кнопка действия", style = MaterialTheme.typography.bodyMedium)
            Text("✅ Поле для ввода текста", style = MaterialTheme.typography.bodyMedium)
            Text("✅ Уникальная вибрация", style = MaterialTheme.typography.bodyMedium)
            Text("✅ Открытие из экрана блокировки", style = MaterialTheme.typography.bodyMedium)
        }
    }
}