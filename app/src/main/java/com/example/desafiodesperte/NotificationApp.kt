package com.example.desafiodesperte

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class NotificationApp : Application() {

    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "desperte_channel",
                "Canal de Alarmes",
                NotificationManager.IMPORTANCE_HIGH
            )

            channel.description = "Canal usado para alarmes do aplicativo Desperte"

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}