package com.kobi.app_fatvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kobi.app_fatvis.data.UserPreferencesRepository
import com.kobi.app_fatvis.ui.screens.DashboardScreen
import com.kobi.app_fatvis.ui.theme.App_FatVisTheme
import com.kobi.app_fatvis.util.PermissionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Inicializamos el búnker de datos (Persistencia)
        val userPrefs = UserPreferencesRepository(this)

        // 2. Verificación de permisos de sistema (Brillo)
        if (!PermissionManager.hasWriteSettingsPermission(this)) {
            PermissionManager.requestWriteSettingsPermission(this)
        }

        setContent {
            App_FatVisTheme {
                // 3. Llamamos a la pantalla profesional que creamos en ui/screens
                // Solo le pasamos el repositorio como herramienta de trabajo
                DashboardScreen(userPrefs = userPrefs)
            }
        }
    }
}