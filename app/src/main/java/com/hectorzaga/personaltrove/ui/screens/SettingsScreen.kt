package com.hectorzaga.personaltrove.ui.screens

import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.hectorzaga.personaltrove.BuildConfig
import com.hectorzaga.personaltrove.data.AppearanceSettings
import com.hectorzaga.personaltrove.data.CatalogSnapshot
import com.hectorzaga.personaltrove.data.CatalogSource
import com.hectorzaga.personaltrove.data.SyncConfig
import com.hectorzaga.personaltrove.data.SyncUiState
import com.hectorzaga.personaltrove.data.ThemeMode
import com.hectorzaga.personaltrove.ui.components.SettingsSectionHeader
import com.hectorzaga.personaltrove.ui.components.SettingsSwitchRow
import com.hectorzaga.personaltrove.ui.components.openUrl
import com.hectorzaga.personaltrove.ui.theme.AccentPresets
import com.hectorzaga.personaltrove.ui.theme.MonoSmall
import com.hectorzaga.personaltrove.ui.theme.TroveTheme
import com.hectorzaga.personaltrove.update.AppUpdateStatus
import com.hectorzaga.personaltrove.update.AppUpdateUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    appearance: AppearanceSettings,
    syncConfig: SyncConfig,
    syncState: SyncUiState,
    catalog: CatalogSnapshot,
    tokenPreview: String?,
    updateState: AppUpdateUiState,
    onSavePat: (String) -> Unit,
    onClearPat: () -> Unit,
    onUpdateSyncConfig: (SyncConfig) -> Unit,
    onSyncNow: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateModal: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = TroveTheme.colors

    var patInput by remember { mutableStateOf("") }
    var showPat by remember { mutableStateOf(false) }
    var showPatGuide by remember { mutableStateOf(false) }

    var ownerInput by remember(syncConfig.owner) { mutableStateOf(syncConfig.owner) }
    var repoInput by remember(syncConfig.repo) { mutableStateOf(syncConfig.repo) }
    var branchInput by remember(syncConfig.branch) { mutableStateOf(syncConfig.branch) }
    var pathInput by remember(syncConfig.filePath) { mutableStateOf(syncConfig.filePath) }
    var showAdvancedRepo by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Ajustes",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        // Sync Status Card
        item {
            SettingsSectionHeader("Sincronización con GitHub")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.outlineGhost)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${syncConfig.owner}/${syncConfig.repo}",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${syncConfig.branch} · ${syncConfig.filePath}",
                                style = MonoSmall,
                                color = colors.textMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (catalog.source == CatalogSource.CACHED_REMOTE) colors.statusGreenSoft else colors.statusAmberSoft
                        ) {
                            Text(
                                text = if (catalog.source == CatalogSource.CACHED_REMOTE) "Remoto" else "Semilla local",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (catalog.source == CatalogSource.CACHED_REMOTE) colors.statusGreen else colors.statusAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = if (syncState.lastSyncEpochMs > 0L) {
                            "Última sincronización: ${formatTimestamp(syncState.lastSyncEpochMs)}"
                        } else {
                            "Aún no se ha sincronizado con GitHub"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )

                    if (!syncState.lastMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (syncState.isError) colors.statusRedSoft else colors.accentSoft
                        ) {
                            Text(
                                text = syncState.lastMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (syncState.isError) colors.statusRed else colors.accentContent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSyncNow(false) },
                            enabled = !syncState.isSyncing,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            )
                        ) {
                            if (syncState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.onAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sincronizando...")
                            } else {
                                Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sincronizar ahora")
                            }
                        }

                        OutlinedButton(
                            onClick = { onSyncNow(true) },
                            enabled = !syncState.isSyncing,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outlineGhost)
                        ) {
                            Text("Forzar", color = colors.textPrimary)
                        }
                    }
                }
            }
        }

        // PAT Keystore Card (Option A)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.outlineGhost)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Key,
                                contentDescription = null,
                                tint = colors.accentContent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "GitHub Fine-Grained PAT",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = { showPatGuide = !showPatGuide },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = "Cómo generar el token",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = if (tokenPreview != null) {
                            "Token guardado y cifrado con Android Keystore: $tokenPreview"
                        } else {
                            "Sin token configurado. Necesario si personal-trove es privado (permiso: Contents: Read)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (tokenPreview != null) colors.statusGreen else colors.textMuted
                    )

                    AnimatedVisibility(visible = showPatGuide) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceElevated
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Cómo crear tu token (solo lectura):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "1. GitHub → Settings → Developer settings → Fine-grained tokens.\n" +
                                        "2. Repository access → Only select repositories → personal-trove.\n" +
                                        "3. Repository permissions → Contents: Read-only.\n" +
                                        "4. Genera el token y pégalo aquí.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                                TextButton(
                                    onClick = { openUrl(context, "https://github.com/settings/personal-access-tokens/new") },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Abrir GitHub Tokens", color = colors.accentContent)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = patInput,
                        onValueChange = { patInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "github_pat_...",
                                style = MonoSmall,
                                color = colors.textMuted
                            )
                        },
                        visualTransformation = if (showPat) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPat = !showPat }) {
                                Icon(
                                    imageVector = if (showPat) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Mostrar/ocultar token",
                                    tint = colors.textMuted
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceElevated,
                            unfocusedContainerColor = colors.surfaceElevated,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.outlineGhost,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (patInput.isNotBlank()) {
                                    onSavePat(patInput)
                                    patInput = ""
                                    Toast.makeText(context, "Token cifrado y guardado", Toast.LENGTH_SHORT).show()
                                    onSyncNow(true)
                                }
                            },
                            enabled = patInput.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            )
                        ) {
                            Text("Guardar y probar")
                        }

                        if (tokenPreview != null) {
                            OutlinedButton(
                                onClick = {
                                    onClearPat()
                                    Toast.makeText(context, "Token eliminado", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.statusRed.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Eliminar token",
                                    tint = colors.statusRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Auto-sync controls
        item {
            SettingsSwitchRow(
                title = "Sincronización automática",
                description = "Actualiza el catálogo al abrir la app y en segundo plano.",
                checked = syncConfig.autoSyncEnabled,
                onCheckedChange = { onUpdateSyncConfig(syncConfig.copy(autoSyncEnabled = it)) }
            )
        }

        item {
            SettingsSwitchRow(
                title = "Solo con Wi-Fi en segundo plano",
                description = "Evita consumo de datos móviles durante las actualizaciones periódicas.",
                checked = syncConfig.wifiOnly,
                enabled = syncConfig.autoSyncEnabled,
                onCheckedChange = { onUpdateSyncConfig(syncConfig.copy(wifiOnly = it)) }
            )
        }

        if (syncConfig.autoSyncEnabled) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Intervalo en segundo plano",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6L, 12L, 24L).forEach { hours ->
                                val active = syncConfig.autoSyncIntervalHours == hours
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdateSyncConfig(syncConfig.copy(autoSyncIntervalHours = hours))
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) colors.accent else colors.surfaceElevated
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Cada ${hours}h",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) colors.onAccent else colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Advanced repo config
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.outlineGhost)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdvancedRepo = !showAdvancedRepo },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Configuración del repositorio",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (showAdvancedRepo) "Ocultar" else "Editar",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentContent
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedRepo) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ownerInput,
                                onValueChange = { ownerInput = it },
                                label = { Text("Owner") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = repoInput,
                                onValueChange = { repoInput = it },
                                label = { Text("Repositorio") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = branchInput,
                                onValueChange = { branchInput = it },
                                label = { Text("Rama") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = pathInput,
                                onValueChange = { pathInput = it },
                                label = { Text("Ruta de data.json") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateSyncConfig(
                                        syncConfig.copy(
                                            owner = ownerInput,
                                            repo = repoInput,
                                            branch = branchInput,
                                            filePath = pathInput
                                        )
                                    )
                                    showAdvancedRepo = false
                                    Toast.makeText(context, "Origen actualizado", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent
                                )
                            ) {
                                Text("Guardar origen")
                            }
                        }
                    }
                }
            }
        }

        // Appearance (nfc-bridge-android style)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SettingsSectionHeader("Apariencia")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Tema",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val active = appearance.themeMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onThemeModeChange(mode) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) colors.accent else colors.surfaceElevated
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) colors.onAccent else colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsSwitchRow(
                title = "Negro Puro OLED",
                description = "Usa fondo #000000 absoluto en modo oscuro.",
                checked = appearance.pureBlackOled,
                onCheckedChange = onPureBlackChange
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            item {
                SettingsSwitchRow(
                    title = "Material You dinámico",
                    description = "Adapta los colores al fondo de pantalla del sistema.",
                    checked = appearance.dynamicColor,
                    onCheckedChange = onDynamicColorChange
                )
            }
        }

        if (!appearance.dynamicColor) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Color de acento",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(AccentPresets) { (_, hex) ->
                                val selected = appearance.accentHex == hex
                                val swatchColor = Color(hex)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (selected) Modifier.border(2.5.dp, colors.textPrimary, CircleShape)
                                            else Modifier
                                        )
                                        .clickable { onAccentChange(hex) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Updates & About
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SettingsSectionHeader("Actualizaciones y Acerca de")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceCard,
                border = BorderStroke(1.dp, colors.outlineGhost)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Personal Trove v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Build ${BuildConfig.BUILD_ID} · ${catalog.uniqueRepoCount} repos · ${catalog.collections.size} colecciones",
                        style = MonoSmall,
                        color = colors.textMuted
                    )

                    val updateSummary = when (val st = updateState.status) {
                        AppUpdateStatus.Idle -> "GitHub Releases: HectorZaGa/PersonalTroveApp"
                        AppUpdateStatus.Checking -> "Buscando actualizaciones en GitHub..."
                        is AppUpdateStatus.UpToDate -> "Estás al día (v${st.checkedVersion})"
                        is AppUpdateStatus.UpdateAvailable -> "Nueva versión disponible: v${st.release.version}"
                        is AppUpdateStatus.Downloading -> "Descargando v${st.release.version} (${(st.progress * 100).toInt()}%)"
                        is AppUpdateStatus.ReadyToInstall -> "APK v${st.release.version} listo para instalar"
                        AppUpdateStatus.NoReleasesYet -> "Sin releases publicados todavía"
                        is AppUpdateStatus.Error -> "Error al comprobar: ${st.message}"
                    }

                    Text(
                        text = updateSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = when (updateState.status) {
                            is AppUpdateStatus.UpdateAvailable, is AppUpdateStatus.ReadyToInstall -> colors.statusGreen
                            is AppUpdateStatus.Error -> colors.statusRed
                            else -> colors.textMuted
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (updateState.hasUpdateAvailable) {
                            Button(
                                onClick = onOpenUpdateModal,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.onAccent
                                )
                            ) {
                                Text("Ver actualización")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onCheckUpdates,
                                enabled = updateState.status !is AppUpdateStatus.Checking,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outlineGhost)
                            ) {
                                Text(
                                    text = if (updateState.status is AppUpdateStatus.Checking) "Comprobando..." else "Buscar actualizaciones",
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(epochMs: Long): String {
    val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return fmt.format(Date(epochMs))
}
