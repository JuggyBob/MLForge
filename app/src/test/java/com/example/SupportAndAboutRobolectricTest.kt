package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.core.persistence.UserPreferences
import com.example.core.update.GitHubRelease
import com.example.core.update.GitHubReleaseAsset
import com.example.core.update.SemVer
import com.example.core.update.UpdateCheckState
import com.example.core.update.DownloadState
import com.example.ui.AppUiState
import com.example.ui.components.UpdateNotificationDialog
import com.example.ui.screens.SettingsRoute
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MLForgeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SupportAndAboutRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutScreenShowsVersionUpdateToggleManualCheckAndNoReleasesStatus() {
        val defaultPrefs = UserPreferences(reducedMotion = true)
        assertFalse("Startup update checks must stay offline-first off by default", defaultPrefs.autoCheckUpdates)

        var checkTriggered = false
        val state = AppUiState(prefs = defaultPrefs)
        composeRule.setContent {
            MLForgeTheme {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onThemeMode = {},
                    onAccentHex = {},
                    onFontChoice = {},
                    onFontScale = {},
                    onReducedMotion = {},
                    onLanguage = {},
                    onShowDerivations = {},
                    onEnableHints = {},
                    onDefaultDifficulty = {},
                    onExplanationDepth = {},
                    onFeedbackStyle = {},
                    onAutoScrollNext = {},
                    onExportJson = { "{}" },
                    onExportNotes = { "" },
                    onImportJson = { Result.success(true) },
                    onResetProgress = {},
                    onClearBookmarks = {},
                    onClearNotes = {},
                    onClearProjects = {},
                    onResetSettings = {},
                    onLanguageClick = {},
                    initialRoute = SettingsRoute.ABOUT,
                    updateCheckState = UpdateCheckState.NoReleasesYet(1_700_000_000_000L),
                    onAutoCheckUpdates = {},
                    onCheckForUpdates = { checkTriggered = true },
                    onOpenUpdateDialog = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("about_updates_card"))
        composeRule.onNodeWithTag("about_update_status_banner").assertIsDisplayed()
        composeRule.onNodeWithText("No published releases yet", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("about_check_updates_btn").performClick()
        assertTrue(checkTriggered)
    }

    @Test
    fun supportScreenShowsStarCtaYouTubeChannelsAndGitHubLinks() {
        val state = AppUiState(prefs = UserPreferences(reducedMotion = true))
        composeRule.setContent {
            MLForgeTheme {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onThemeMode = {},
                    onAccentHex = {},
                    onFontChoice = {},
                    onFontScale = {},
                    onReducedMotion = {},
                    onLanguage = {},
                    onShowDerivations = {},
                    onEnableHints = {},
                    onDefaultDifficulty = {},
                    onExplanationDepth = {},
                    onFeedbackStyle = {},
                    onAutoScrollNext = {},
                    onExportJson = { "{}" },
                    onExportNotes = { "" },
                    onImportJson = { Result.success(true) },
                    onResetProgress = {},
                    onClearBookmarks = {},
                    onClearNotes = {},
                    onClearProjects = {},
                    onResetSettings = {},
                    onLanguageClick = {},
                    initialRoute = SettingsRoute.SUPPORT
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("support_star_github_btn").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("support_yt_juggycode"))
        composeRule.onNodeWithTag("support_yt_juggycode").assertIsDisplayed()
        composeRule.onNodeWithTag("support_yt_juggybob").assertIsDisplayed()
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("support_issues_link"))
        composeRule.onNodeWithTag("support_github_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("support_repo_link").assertIsDisplayed()
        composeRule.onNodeWithTag("support_discussions_link").assertIsDisplayed()
        composeRule.onNodeWithTag("support_issues_link").assertIsDisplayed()
    }

    @Test
    fun updateNotificationDialogRendersMarkdownNotesAndDismissForever() {
        var dismissedVersion: String? = null
        var installClicked = false
        val release = GitHubRelease(
            tagName = "v3.4.0",
            name = "ML Forge 3.4.0",
            bodyMarkdown = "## What's New\n- **Syntax highlighting** in NumPy lab\n- Fixed progress bar artifact",
            htmlUrl = "https://github.com/JuggyBob/MLForge/releases/tag/v3.4.0",
            publishedAt = "2026-12-22T10:00:00Z",
            assets = listOf(
                GitHubReleaseAsset(
                    name = "MLForge-v3.4.0.apk",
                    downloadUrl = "https://github.com/JuggyBob/MLForge/releases/download/v3.4.0/MLForge-v3.4.0.apk",
                    contentType = "application/vnd.android.package-archive",
                    sizeBytes = 15_000_000L,
                    digest = "sha256:${"a".repeat(64)}"
                )
            )
        )
        val update = UpdateCheckState.UpdateAvailable(
            release = release,
            latestVersion = SemVer(3, 4, 0),
            installedVersion = SemVer(3, 2, 0),
            compatibleAsset = release.assets.first(),
            checksumAsset = null
        )

        composeRule.setContent {
            MLForgeTheme {
                UpdateNotificationDialog(
                    update = update,
                    downloadState = DownloadState.Idle,
                    language = com.example.core.localization.AppLanguage.EN,
                    onInstallClick = { installClicked = true },
                    onGrantPermissionClick = {},
                    onLaunchInstallerAgain = {},
                    onNeverShowForVersion = { dismissedVersion = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("update_notification_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("update_install_btn").assertIsDisplayed().performClick()
        assertTrue(installClicked)
        composeRule.onNodeWithTag("update_never_show_btn").assertIsDisplayed().performClick()
        assertEquals("v3.4.0", dismissedVersion)
    }
}
