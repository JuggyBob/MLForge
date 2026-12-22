package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.update.AppLinks
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.theme.SemanticWarning

fun LazyListScope.supportSubscreen(
    language: AppLanguage,
    onLinkFeedback: (String) -> Unit
) {
    item {
        val context = LocalContext.current
        ForgeCard(highlighted = true) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        tr(language, "Support ML Forge", "Supporta ML Forge"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        tr(
                            language,
                            "Open-source, free, and 100% offline at its core. Zero ads, zero tracking.",
                            "Open source, gratuita e 100% offline nel nucleo. Zero pubblicità, zero tracciamento."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            PrimaryForgeButton(
                label = tr(language, "Star ML Forge on GitHub", "Metti una stella su GitHub"),
                icon = Icons.Default.Star,
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.REPO_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open browser.", "Impossibile aprire il browser."))
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "support_star_github_btn"
            )
            Spacer(Modifier.height(6.dp))
            Text(
                tr(
                    language,
                    "Opens the GitHub repository in your browser so you can star it manually — starring helps other learners discover ML Forge.",
                    "Apre il repository GitHub nel browser così puoi lasciare una stella manualmente."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    item {
        val context = LocalContext.current
        ForgeSectionHeader(title = tr(language, "Creator YouTube Channels", "Canali YouTube"))
        Spacer(Modifier.height(6.dp))
        ForgeGroupedSection {
            SupportLinkRow(
                icon = Icons.Default.PlayArrow,
                iconTint = Color(0xFFEF4444),
                title = "JuggyCode",
                subtitle = tr(language, "Programming, ML projects & developer tutorials (@JuggyCode)", "Programmazione, progetti ML e tutorial (@JuggyCode)"),
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.YOUTUBE_JUGGYCODE_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_yt_juggycode"
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            SupportLinkRow(
                icon = Icons.Default.PlayArrow,
                iconTint = Color(0xFFEF4444),
                title = "JuggyBob",
                subtitle = tr(language, "Creator channel, builds & streams (@JuggyBob)", "Canale del creatore, progetti e live (@JuggyBob)"),
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.YOUTUBE_JUGGYBOB_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_yt_juggybob"
            )
        }
    }

    item {
        val context = LocalContext.current
        ForgeSectionHeader(title = tr(language, "GitHub & Community", "GitHub e Community"))
        Spacer(Modifier.height(6.dp))
        ForgeGroupedSection {
            SupportLinkRow(
                icon = Icons.Default.Code,
                iconTint = MaterialTheme.colorScheme.primary,
                title = tr(language, "JuggyBob on GitHub", "JuggyBob su GitHub"),
                subtitle = tr(language, "Explore AndroidForge, PixelForge, CodeScope & more", "Scopri AndroidForge, PixelForge, CodeScope e altri"),
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.GITHUB_PROFILE_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_github_profile"
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            SupportLinkRow(
                icon = Icons.Default.Star,
                iconTint = SemanticWarning,
                title = tr(language, "ML Forge Repository", "Repository ML Forge"),
                subtitle = "github.com/JuggyBob/MLForge",
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.REPO_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_repo_link"
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            SupportLinkRow(
                icon = Icons.Default.Forum,
                iconTint = MaterialTheme.colorScheme.primary,
                title = tr(language, "Questions & Discussions", "Domande e Discussioni"),
                subtitle = tr(language, "Ask for help or share ideas with the community", "Chiedi aiuto o condividi idee"),
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.DISCUSSIONS_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_discussions_link"
            )
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            SupportLinkRow(
                icon = Icons.Default.BugReport,
                iconTint = MaterialTheme.colorScheme.error,
                title = tr(language, "Report a Bug or Issue", "Segnala un Bug"),
                subtitle = tr(language, "Open a structured issue on GitHub", "Apri una segnalazione su GitHub"),
                onClick = {
                    val ok = AppLinks.openExternalUrl(context, AppLinks.ISSUES_URL)
                    if (!ok) onLinkFeedback(tr(language, "Could not open link.", "Impossibile aprire il link."))
                },
                testTag = "support_issues_link"
            )
        }
    }
}

@Composable
private fun SupportLinkRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconTint.copy(alpha = 0.14f)
        ) {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(16.dp)
        )
    }
}
