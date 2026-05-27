package com.kobi.app_fatvis.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kobi.app_fatvis.data.UserPreferencesRepository
import com.kobi.app_fatvis.service.FatVisService
import com.kobi.app_fatvis.util.PermissionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(userPrefs: UserPreferencesRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEnabledByDataStore by userPrefs.isProtectionEnabled.collectAsState(initial = null)

    LaunchedEffect(isEnabledByDataStore) {
        if (isEnabledByDataStore == true) {
            val intent = Intent(context, FatVisService::class.java)
            if (!PermissionManager.isServiceRunning(context, FatVisService::class.java)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("FatVis", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Mi salud visual importa",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // --- TARJETA 1: REGLA 20-20-20 ---
            DashboardCard(
                title = "Regla 20-20-20",
                subtitle = "Descansos automáticos",
                icon = Icons.Default.Visibility,
                action = {
                    Switch(
                        checked = isEnabledByDataStore ?: false,
                        onCheckedChange = { active ->
                            scope.launch { userPrefs.saveProtectionState(active) }
                            val intent = Intent(context, FatVisService::class.java)
                            if (active) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(intent)
                                } else {
                                    context.startService(intent)
                                }
                            } else {
                                context.stopService(intent)
                            }
                        }
                    )
                }
            )

            // --- TARJETA 2: FILTRO NATIVO ---
            DashboardCard(
                title = "Modo Noche",
                subtitle = "Filtro de luz azul nativo",
                icon = Icons.Default.RemoveRedEye,
                action = {
                    Button(onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_NIGHT_DISPLAY_SETTINGS))
                        } catch (e: Exception) {
                            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                        }
                    }) {
                        Text("Abrir")
                    }
                }
            )

            // --- TARJETA 3: CONTROL DE BRILLO (ACTUALIZADA) ---
            DashboardCard(
                title = "Control de Brillo",
                subtitle = "Ajuste rápido",
                icon = Icons.Default.BrightnessMedium,
                isVertical = true, // Diseño vertical para evitar amontonamiento
                action = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilledTonalButton(onClick = { PermissionManager.setBrightness(context, 30) }) { Text("Bajo") }
                        FilledTonalButton(onClick = { PermissionManager.setBrightness(context, 128) }) { Text("Medio") }
                        FilledTonalButton(onClick = { PermissionManager.setBrightness(context, 255) }) { Text("Max") }
                    }
                }
            )
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isVertical: Boolean = false,
    action: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (isVertical) {
            // Diseño Vertical: Título arriba, acción abajo
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                action()
            }
        } else {
            // Diseño Horizontal: Título a la izquierda, acción a la derecha
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall)
                }
                action()
            }
        }
    }
}