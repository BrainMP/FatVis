package com.kobi.app_fatvis.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager // IMPORTANTE
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import com.kobi.app_fatvis.MainActivity
import com.kobi.app_fatvis.logic.VisualTimer

class FatVisService : Service() {

    private var visualTimer: VisualTimer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        visualTimer = VisualTimer(
            onTickUpdate = { /* Silencio en el log */ },
            onTimerFinish = {
                ejecutarVibracion()
            }
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        iniciarNotificacionPersistente()
        visualTimer?.start()
        return START_STICKY
    }

    // --- LÓGICA DE ALERTA INTELIGENTE ---

    private fun ejecutarVibracion() {
        // 1. Verificamos el estado de la pantalla (PowerManager)
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val isScreenOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            powerManager.isInteractive
        } else {
            @Suppress("DEPRECATION")
            powerManager.isScreenOn
        }

        // 2. Solo disparamos la alerta física si el usuario tiene la pantalla encendida
        if (isScreenOn) {
            Log.d("FatVisService", "Pantalla encendida: Ejecutando alerta.")

            // Vibración
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(1000)
            }

            // Lanzar aviso visual (Notificación de descanso)
            mostrarNotificacionAlerta()
        } else {
            // Si la pantalla está apagada, el ciclo del timer termina y reinicia en silencio
            Log.d("FatVisService", "Alerta omitida: Pantalla apagada (Ahorro de batería).")
        }
    }

    private fun mostrarNotificacionAlerta() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alertaChannelId = "FATVIS_ALERTA_MOMENTO"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                alertaChannelId,
                "Avisos de Descanso",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para avisar el momento exacto del descanso"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val alerta = NotificationCompat.Builder(this, alertaChannelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("¡Momento de descansar!")
            .setContentText("Aplica la regla 20-20-20: mira a 6 metros por 20 segundos.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1002, alerta)
    }

    // --- GESTIÓN DEL SERVICIO EN PRIMER PLANO ---

    private fun iniciarNotificacionPersistente() {
        val channelId = "FATVIS_ALERTA_CHANNEL"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Protección Visual Activa", NotificationManager.IMPORTANCE_LOW)
            manager.createNotificationChannel(channel)
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("FatVis: Cuidando tu vista")
            .setContentText("La regla 20-20-20 está funcionando.")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        visualTimer?.stop()
        super.onDestroy()
    }
}