package com.kobi.app_fatvis.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object PermissionManager {

    // 1. Verifica si el usuario ya nos dio permiso de modificar ajustes
    fun hasWriteSettingsPermission(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }

    // 2. Abre la pantalla de ajustes del celular para que el usuario nos autorice
    fun requestWriteSettingsPermission(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    // 3. LA FUNCIÓN ESTRELLA: Cambia el brillo físicamente (0 a 255)
    fun setBrightness(context: Context, level: Int) {
        try {
            if (hasWriteSettingsPermission(context)) {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    level
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("PermissionManager", "Error al cambiar brillo: ${e.message}")
        }
    }

    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }
}