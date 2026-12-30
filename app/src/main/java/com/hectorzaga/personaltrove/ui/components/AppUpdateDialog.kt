package com.hectorzaga.personaltrove.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hectorzaga.personaltrove.ui.theme.TroveTheme
import com.hectorzaga.personaltrove.update.AppReleaseInfo
import com.hectorzaga.personaltrove.update.AppUpdateStatus
import com.hectorzaga.personaltrove.update.AppUpdateUiState

@Composable
fun AppUpdateDialog(
    state: AppUpdateUiState,
    onDownloadAndInstall: (AppReleaseInfo) -> Unit,
    onInstallReady: (AppUpdateStatus.ReadyToInstall) -> Unit,
    onOpenUnknownAppsSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.showModal) return
    val release = state.availableRelease ?: return
    val colors = TroveTheme.colors

    AlertDialog(
        onDismissRequest = {
            if (state.status !is AppUpdateStatus.Downloading) onDismiss()
        },
        containerColor = colors.surfaceCard,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textPrimary,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Actualización v${release.version}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.needsInstallPermission) {
                    Text(
                        text = "Android requiere permiso para instalar aplicaciones desde Personal Trove. Actívalo y vuelve para continuar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.statusAmber
                    )
                }

                when (val status = state.status) {
                    is AppUpdateStatus.Downloading -> {
                        Text(
                            text = "Descargando ${release.assetName} (${(status.progress * 100).toInt()}%)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted
                        )
                        LinearProgressIndicator(
                            progress = { status.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.accent,
                            trackColor = colors.surfaceElevated
                        )
                    }
                    is AppUpdateStatus.ReadyToInstall -> {
                        Text(
                            text = "APK listo para instalar (${release.assetName}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.statusGreen
                        )
                    }
                    else -> {
                        val notes = release.releaseNotes.trim().ifEmpty {
                            "Nueva versión disponible en GitHub Releases (${release.assetName})."
                        }
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            modifier = Modifier
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                state.needsInstallPermission -> {
                    Button(
                        onClick = onOpenUnknownAppsSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Text("Dar permiso")
                    }
                }
                state.status is AppUpdateStatus.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallReady(state.status) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Text("Instalar ahora")
                    }
                }
                state.status is AppUpdateStatus.UpdateAvailable -> {
                    Button(
                        onClick = { onDownloadAndInstall(release) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Text("Descargar e instalar")
                    }
                }
            }
        },
        dismissButton = {
            if (state.status !is AppUpdateStatus.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text("Más tarde", color = colors.textMuted)
                }
            }
        }
    )
}
