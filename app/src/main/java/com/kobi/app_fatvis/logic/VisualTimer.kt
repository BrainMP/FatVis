package com.kobi.app_fatvis.logic

import android.os.CountDownTimer
import android.util.Log

class VisualTimer(
    private val onTickUpdate: (Long) -> Unit,
    private val onTimerFinish: () -> Unit
) {
    private var timer: CountDownTimer? = null

    // Mantengo tus 10 segundos (10000L) para pruebas rápidas en el Motorola.
    // Para la entrega final, esto deberá ser 1200000L (20 minutos).
    private val time20Minutes: Long = 10000

    fun start() {
        // Regla de oro de ingeniería: limpiar antes de ejecutar
        timer?.cancel()

        timer = object : CountDownTimer(time20Minutes, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                onTickUpdate(millisUntilFinished)
                Log.d("VisualTimer", "Segundos restantes: ${millisUntilFinished / 1000}")
            }

            override fun onFinish() {
                // 1. Ejecutamos la notificación/vibración/brillo
                onTimerFinish()

                Log.d("VisualTimer", "¡Ciclo completado! Automatizando el siguiente...")

                // 2. EL CAMBIO CLAVE: Reinicio automático.
                // Al llamar a start() desde aquí, creamos un bucle infinito.
                start()
            }
        }.start()
    }

    fun stop() {
        Log.d("VisualTimer", "Cronómetro detenido manualmente por el usuario.")
        timer?.cancel()
    }
}