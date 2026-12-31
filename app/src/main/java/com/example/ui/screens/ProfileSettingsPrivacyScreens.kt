package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.NotificationSettings
import com.example.data.model.PrivacySettings
import com.example.data.model.PublicUserProfile
import com.example.data.model.UserReportEntity
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatConversationTime
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.reels.ReelVideoCacheManager
import com.example.ui.components.InviteContactsSheet
import com.example.ui.i18n.LocalStrings
import com.example.update.AppUpdateUiState
import com.example.update.parseGitHubRepoSlug

@Composable
fun SettingsScreen(
    language: AppLanguage,
    notifications: NotificationSettings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNotificationsChange: (NotificationSettings) -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenFontStore: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenSetupInfo: () -> Unit,
    githubUpdateRepo: String = com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO,
    autoCheckUpdates: Boolean = true,
    updateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onSaveGithubUpdateRepo: (String) -> Unit = {},
    onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
    onCheckForUpdateNow: (String) -> Unit = {},
    onOpenStoryArchive: () -> Unit = {},
    onOpenWatchHistory: () -> Unit = {},
    archivedStoriesCount: Int = 0,
    watchHistoryCount: Int = 0,
    premium: com.example.data.model.PremiumSettings = com.example.data.model.PremiumSettings(),
    onOpenPremium: () -> Unit = {},
    dataSaverEnabled: Boolean = false,
    onToggleDataSaver: (Boolean) -> Unit = {},
    currentUsername: String = "chatvibe",
    currentDisplayName: String = "",
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalStrings.current
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var repoDraft by remember(githubUpdateRepo) { mutableStateOf(githubUpdateRepo) }
    val videoCacheBytes by ReelVideoCacheManager.cacheSizeBytes.collectAsStateWithLifecycle()
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(strings.settings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ChatVibe Premium Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = androidx.compose.ui.graphics.Color(0xFF281D08),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        com.example.ui.components.PremiumGoldBrush
                    ),
                    onClick = onOpenPremium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_premium_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.components.PremiumGoldBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "ChatVibe Premium",
                                tint = androidx.compose.ui.graphics.Color(0xFF261700),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (premium.isActive) "ChatVibe Premium • ACTIVE" else "ChatVibe Premium • ₹59/mo",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = androidx.compose.ui.graphics.Color(0xFFFFD54F)
                            )
                            Text(
                                text = if (premium.isActive) {
                                    "Custom ChatVibe photo icon & VIP perks unlocked"
                                } else {
                                    "Apna photo icon lagao, Gold badge, VIP themes & more"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.82f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open Premium",
                            tint = androidx.compose.ui.graphics.Color(0xFFFFD54F)
                        )
                    }
                }
            }

            // Language
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    onClick = { showLanguagePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_language_picker_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = language.flag,
                                fontSize = 22.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    strings.language,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = language.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${language.englishName} • ${language.countryHint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${AppLanguage.entries.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Choose language",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Notifications
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(strings.notifications, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        SwitchRow(strings.notificationsEnabled, notifications.notificationsEnabled) {
                            onNotificationsChange(notifications.copy(notificationsEnabled = it))
                        }
                        SwitchRow(strings.messageSound, notifications.messageSound) {
                            onNotificationsChange(notifications.copy(messageSound = it))
                        }
                        SwitchRow(strings.vibration, notifications.vibrationEnabled) {
                            onNotificationsChange(notifications.copy(vibrationEnabled = it))
                        }
                        SwitchRow(strings.notificationPreview, notifications.previewInNotifications) {
                            onNotificationsChange(notifications.copy(previewInNotifications = it))
                        }
                        SwitchRow(strings.mediaAutoDownload, notifications.mediaAutoDownload) {
                            onNotificationsChange(notifications.copy(mediaAutoDownload = it))
                        }
                    }
                }
            }

            // App Updates (GitHub Releases)
            item {
                val parsedRepo = remember(repoDraft) { parseGitHubRepoSlug(repoDraft) }
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "App Updates",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Current version: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = repoDraft,
                            onValueChange = { repoDraft = it },
                            label = { Text("GitHub Repository (owner/repo)") },
                            placeholder = { Text(com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO) },
                            singleLine = true,
                            isError = repoDraft.isNotBlank() && parsedRepo == null,
                            supportingText = {
                                if (repoDraft.isNotBlank() && parsedRepo == null) {
                                    Text("Enter a valid owner/repo or GitHub repository URL")
                                } else if (parsedRepo != null) {
                                    Text("API: api.github.com/repos/$parsedRepo/releases/latest")
                                } else {
                                    Text("Default: ${com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO}")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("update_repo_input")
                        )

                        SwitchRow("Auto-check on app launch", autoCheckUpdates, onToggleAutoCheckUpdates)

                        val statusText = when (updateState) {
                            is AppUpdateUiState.Checking -> "Checking GitHub Releases..."
                            is AppUpdateUiState.UpToDate ->
                                "Up to date (latest: ${updateState.checkedTag ?: "v${updateState.currentVersion}"})"
                            is AppUpdateUiState.UpdateAvailable ->
                                "Update available: ${updateState.release.tagName}"
                            is AppUpdateUiState.Error -> updateState.message
                            is AppUpdateUiState.RepoNotConfigured ->
                                "Enter your GitHub repository above first."
                            else -> null
                        }
                        if (!statusText.isNullOrBlank()) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (updateState is AppUpdateUiState.Error) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveGithubUpdateRepo(parsedRepo ?: repoDraft.trim()) },
                                enabled = repoDraft.isBlank() || parsedRepo != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_update_repo_button")
                            ) {
                                Text("Save Repo")
                            }
                            Button(
                                onClick = {
                                    val target = parsedRepo ?: repoDraft.trim()
                                    if (parsedRepo != null) onSaveGithubUpdateRepo(parsedRepo)
                                    onCheckForUpdateNow(target)
                                },
                                enabled = updateState !is AppUpdateUiState.Checking,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("check_update_button")
                            ) {
                                if (updateState is AppUpdateUiState.Checking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text("Check Updates")
                            }
                        }
                    }
                }
            }

            // Data Saver & Offline Video Cache
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DataSaverOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Network & Offline Reels", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Network band hone par bhi 2–3 cached Reels chalengi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SwitchRow("Data Saver (Kam Data Mode)", dataSaverEnabled, onToggleDataSaver)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Offline Reel Cache: ${ReelVideoCacheManager.formatBytes(videoCacheBytes)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    ReelVideoCacheManager.clearCache()
                                    onShowMessage("Offline video cache cleared!")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("clear_video_cache_button")
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            // Story Archive, Watch History & Invite Friends
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column {
                        MenuRowItem(
                            Icons.Rounded.PersonAdd,
                            "Invite Friends & Contacts",
                            onClick = { showInviteSheet = true }
                        )
                        MenuRowItem(
                            Icons.Rounded.Archive,
                            "Story Archive ($archivedStoriesCount)",
                            onClick = onOpenStoryArchive
                        )
                        MenuRowItem(
                            Icons.Rounded.History,
                            "Watch History ($watchHistoryCount)",
                            onClick = onOpenWatchHistory
                        )
                    }
                }
            }

            // Shortcuts
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column {
                        MenuRowItem(Icons.Rounded.Palette, strings.themeStore, onClick = onOpenThemeStore)
                        MenuRowItem(Icons.Rounded.TextFields, strings.fontStore, onClick = onOpenFontStore)
                        MenuRowItem(Icons.Rounded.Shield, strings.privacySecurity, onClick = onOpenPrivacy)
                        MenuRowItem(Icons.Rounded.CloudQueue, strings.setupInfoTitle, onClick = onOpenSetupInfo)
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            selectedLanguage = language,
            onSelect = { selected ->
                onLanguageChange(selected)
                showLanguagePicker = false
            },
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showInviteSheet) {
        InviteContactsSheet(
            myUsername = currentUsername,
            myDisplayName = currentDisplayName,
            onDismiss = { showInviteSheet = false },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
fun PrivacySecurityScreen(
    privacy: PrivacySettings,
    blockedUsers: List<PublicUserProfile>,
    reports: List<UserReportEntity>,
    onBack: () -> Unit,
    onUpdatePrivacy: (PrivacySettings) -> Unit,
    onSetAppLockPin: (Boolean, String?) -> Unit,
    onUnblockUser: (String) -> Unit
) {
    val strings = LocalStrings.current
    var showPinDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(strings.privacySecurity, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SwitchRow(strings.showOnline, privacy.showOnlineStatus) {
                            onUpdatePrivacy(privacy.copy(showOnlineStatus = it))
                        }
                        SwitchRow(strings.showLastSeen, privacy.showLastSeen) {
                            onUpdatePrivacy(privacy.copy(showLastSeen = it))
                        }
                        SwitchRow(strings.readReceipts, privacy.readReceipts) {
                            onUpdatePrivacy(privacy.copy(readReceipts = it))
                        }
                        SwitchRow(strings.typingIndicatorSetting, privacy.typingIndicatorEnabled) {
                            onUpdatePrivacy(privacy.copy(typingIndicatorEnabled = it))
                        }
                        SwitchRow(strings.appLock, privacy.appLockEnabled) { enable ->
                            if (enable) showPinDialog = true
                            else onSetAppLockPin(false, null)
                        }
                    }
                }
            }

            // Blocked Accounts
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.blockedUsers, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        if (blockedUsers.isEmpty()) {
                            Text(strings.noBlockedUsers, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            blockedUsers.forEach { user ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    UserAvatar(user.displayName, user.photoUri, size = 36.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(user.displayName, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { onUnblockUser(user.id) }) { Text(strings.unblock) }
                                }
                            }
                        }
                    }
                }
            }

            // Reports History
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.reportsHistory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        if (reports.isEmpty()) {
                            Text(strings.noReports, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            reports.forEach { rpt ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(10.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(rpt.reason, style = MaterialTheme.typography.titleSmall)
                                        Text(formatConversationTime(rpt.createdAtMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (rpt.details.isNotBlank()) {
                                        Text(rpt.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(strings.setPin) },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text(strings.enterPin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetAppLockPin(true, pin)
                        showPinDialog = false
                    },
                    enabled = pin.length == 4
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
fun AppLockOverlay(onUnlockAttempt: (String) -> Boolean) {
    val strings = LocalStrings.current
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                Text(strings.appLock, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pin = it
                            wrong = false
                        }
                    },
                    label = { Text(strings.enterPin) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    isError = wrong
                )
                if (wrong) {
                    Text("Incorrect PIN", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        if (!onUnlockAttempt(pin)) {
                            wrong = true
                            pin = ""
                        }
                    },
                    enabled = pin.length == 4,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(strings.confirm)
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun MenuRowItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
