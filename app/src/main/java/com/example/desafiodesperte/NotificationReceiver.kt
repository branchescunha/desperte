package com.example.desafiodesperte

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val mensagem = intent.getStringExtra("mensagem") ?: "Hora do seu alarme!"
        NotificationService(context).mostrarNotificacao(mensagem)
    }
}