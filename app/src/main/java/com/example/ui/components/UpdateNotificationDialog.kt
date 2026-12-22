package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.update.AppLinks
import com.example.core.update.DownloadState
import com.example.core.update.UpdateCheckState
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess

/**
 * Polished modal dialog announcing an available GitHub release with full rendered
 * Markdown release notes, live APK download/verification state, and permanent per-version dismissal.
 */
@Composable
fun UpdateNotificationDialog(
    update: UpdateCheckState.UpdateAvailable,
    downloadState: DownloadState,
    language: AppLanguage,
    onInstallClick: () -> Unit,
    onGrantPermissionClick: () -> Unit,
    onLaunchInstallerAgain: () -> Unit,
    onNeverShowForVersion: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val release = update.release
    val hasApk = update.compatibleAsset != null

    AlertDialog(
        onDismissRequest = {
            if (downloadState !is DownloadState.Downloading && downloadState !is DownloadState.Verifying) {
                onDismiss()
            }
        },
        modifier = Modifier.testTag("update_notification_dialog"),
        icon = {
            Icon(
                Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = trFmt(language, "Update available: {0}", "Aggiornamento disponibile: {0}", release.tagName),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildString {
                        append("v${update.installedVersion} → v${update.latestVersion}")
                        if (release.formattedDate.isNotBlank()) append(" · ${release.formattedDate}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (release.summaryLine.isNotBlank()) {
                    Text(
                        text = release.summaryLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Release notes scrollable card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        if (release.bodyMarkdown.isBlank()) {
                            Text(
                                text = tr(language, "No release notes provided.", "Nessuna nota di rilascio disponibile."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            ReleaseNotesMarkdownView(markdown = release.bodyMarkdown)
                        }
                    }
                }

                // Download / verification status
                when (downloadState) {
                    DownloadState.Idle -> {
                        if (!hasApk) {
                            Text(
                                text = tr(
                                    language,
                                    "No compatible APK asset is attached to this release. You can open the GitHub release page to review files.",
                                    "Nessun APK compatibile allegato. Apri la pagina GitHub del rilascio."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val assetMb = update.compatibleAsset.sizeBytes / (1024f * 1024f)
                            val sizeLabel = if (assetMb >= 0.1f) String.format("%.1f MB", assetMb) else ""
                            Text(
                                text = buildString {
                                    append(update.compatibleAsset.name)
                                    if (sizeLabel.isNotBlank()) append(" · $sizeLabel")
                                    if (update.compatibleAsset.sha256Hex != null || update.checksumAsset != null) {
                                        append(" · SHA-256")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SemanticSuccess
                            )
                        }
                    }
                    is DownloadState.Downloading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (downloadState.totalBytes > 0L) {
                                    val doneMb = downloadState.bytesDownloaded / (1024f * 1024f)
                                    val totMb = downloadState.totalBytes / (1024f * 1024f)
                                    trFmt(
                                        language,
                                        "Downloading… {0} / {1} MB",
                                        "Download… {0} / {1} MB",
                                        String.format("%.1f", doneMb),
                                        String.format("%.1f", totMb)
                                    )
                                } else {
                                    tr(language, "Downloading update…", "Download aggiornamento…")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (downloadState.fraction >= 0f) {
                                ForgeProgressBar(progress = downloadState.fraction, heightDp = 6)
                            } else {
                                ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    DownloadState.Verifying -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(language, "Verifying package integrity…", "Verifica integrità pacchetto…"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth())
                        }
                    }
                    is DownloadState.ReadyToInstall -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.VerifiedUser, null, tint = SemanticSuccess, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (downloadState.verifiedSha256) {
                                    tr(language, "SHA-256 verified. Android installer opened — finish installation there.", "SHA-256 verificato. Completa l'installazione in Android.")
                                } else {
                                    tr(language, "Package ready. Confirm installation in Android's installer.", "Pacchetto pronto. Conferma l'installazione in Android.")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SemanticSuccess
                            )
                        }
                    }
                    is DownloadState.NeedsUnknownSourcesPermission -> {
                        Text(
                            text = tr(
                                language,
                                "Allow ML Forge to install unknown apps in Android settings, then tap Install again.",
                                "Consenti l'installazione di app sconosciute nelle impostazioni Android, poi riprova."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = ClassColorB
                        )
                    }
                    is DownloadState.Failed -> {
                        Text(
                            text = downloadState.reason,
                            style = MaterialTheme.typography.labelSmall,
                            color = ClassColorB
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Secondary actions row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onNeverShowForVersion(release.tagName) },
                        modifier = Modifier.testTag("update_never_show_btn")
                    ) {
                        Text(
                            text = tr(language, "Never show for this version", "Non mostrare per questa versione"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                downloadState is DownloadState.Downloading || downloadState is DownloadState.Verifying -> {
                    PrimaryForgeButton(
                        label = tr(language, "Working…", "Attendere…"),
                        onClick = {},
                        enabled = false
                    )
                }
                downloadState is DownloadState.NeedsUnknownSourcesPermission -> {
                    PrimaryForgeButton(
                        label = tr(language, "Allow & Install", "Consenti"),
                        onClick = onGrantPermissionClick,
                        testTag = "update_grant_perm_btn"
                    )
                }
                downloadState is DownloadState.ReadyToInstall -> {
                    PrimaryForgeButton(
                        label = tr(language, "Open Installer", "Apri installer"),
                        icon = Icons.Default.Download,
                        onClick = onLaunchInstallerAgain,
                        testTag = "update_reopen_installer_btn"
                    )
                }
                hasApk -> {
                    PrimaryForgeButton(
                        label = tr(language, "Install", "Installa"),
                        icon = Icons.Default.Download,
                        onClick = onInstallClick,
                        testTag = "update_install_btn"
                    )
                }
                else -> {
                    PrimaryForgeButton(
                        label = tr(language, "Open Release", "Apri rilascio"),
                        icon = Icons.Default.OpenInNew,
                        onClick = { AppLinks.openExternalUrl(context, release.htmlUrl) },
                        testTag = "update_open_release_btn"
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("update_cancel_btn")
            ) {
                Text(tr(language, "Cancel", "Annulla"))
            }
        }
    )
}
