package com.kobi.app_fatvis.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.kobi.app_fatvis.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        Log.d("FatVis_Boot", "Se recibió la acción: $action")

        // Lista de acciones que nos interesan
        val validActions = listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_USER_PRESENT,
            "android.intent.action.QUICKBOOT_POWERON"
        )

        if (action in validActions) {
            val appContext = context.applicationContext
            val userPrefs = UserPreferencesRepository(appContext)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val isEnabled = userPrefs.isProtectionEnabled.first()

                    if (isEnabled) {
                        Log.d("FatVis_Boot", "DataStore dice TRUE. Intentando arrancar servicio...")

                        val serviceIntent = Intent(appContext, FatVisService::class.java)

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            appContext.startForegroundService(serviceIntent)
                        } else {
                            appContext.startService(serviceIntent)
                        }
                    } else {
                        Log.d("FatVis_Boot", "DataStore dice FALSE. No se arranca nada.")
                    }
                } catch (e: Exception) {
                    Log.e("FatVis_Boot", "Error en el arranque automático: ${e.message}")
                }
            }
        }
    }
}