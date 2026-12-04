package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.signOut
import com.example.model.SettingsSubPage
import com.example.model.UiState
import com.example.ui.BilingualStrings
import com.example.ui.MultiLanguagePickerSheet
import com.example.ui.WorldLanguageCatalog
import com.example.viewmodel.AlapSathiViewModel

@Composable
fun SettingsScreen(
    viewModel: AlapSathiViewModel,
    strings: BilingualStrings,
    uiLang: String,
    themeMode: String,
    modifier: Modifier = Modifier
) {
    val subPage by viewModel.settingsSubPage.collectAsStateWithLifecycle()

    if (subPage != SettingsSubPage.MAIN) {
        BackHandler {
            viewModel.openSettingsSubPage(SettingsSubPage.MAIN)
        }
        when (subPage) {
            SettingsSubPage.WRITING_STYLE -> WritingStyleSubPage(
                viewModel = viewModel,
                strings = strings,
                uiLang = uiLang,
                onBack = { viewModel.openSettingsSubPage(SettingsSubPage.MAIN) },
                modifier = modifier
            )
            SettingsSubPage.AI_KEYBOARD -> AiKeyboardSubPage(
                viewModel = viewModel,
                strings = strings,
                uiLang = uiLang,
                onBack = { viewModel.openSettingsSubPage(SettingsSubPage.MAIN) },
                modifier = modifier
            )
            SettingsSubPage.WHATSAPP_DIRECT -> WhatsAppDirectSubPage(
                viewModel = viewModel,
                uiLang = uiLang,
                onBack = { viewModel.openSettingsSubPage(SettingsSubPage.MAIN) },
                modifier = modifier
            )
            SettingsSubPage.SHOP_CATALOG -> ShopCatalogSubPage(
                viewModel = viewModel,
                uiLang = uiLang,
                onBack = { viewModel.openSettingsSubPage(SettingsSubPage.MAIN) },
                modifier = modifier
            )
            SettingsSubPage.MAIN -> Unit
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val businessState by viewModel.businessProfileState.collectAsStateWithLifecycle()
    val worldLangCode by viewModel.worldLanguageCode.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val business = (businessState as? UiState.Success)?.data

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    if (showLanguagePicker) {
        MultiLanguagePickerSheet(
            selectedCode = worldLangCode,
            onSelect = { chosen ->
                viewModel.setWorldLanguage(chosen.code)
            },
            onDismiss = { showLanguagePicker = false }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(if (uiLang == "en") "Delete account and data?" else "অ্যাকাউন্ট ও সব তথ্য মুছবেন?")
            },
            text = {
                Text(
                    if (uiLang == "en") {
                        "This permanently deletes your saved replies, writing style samples, and shop catalog."
                    } else {
                        "এতে আপনার সব সেভড রিপ্লাই, লেখার ধরন এবং শপ ক্যাটালগ স্থায়ীভাবে মুছে যাবে।"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteAccountAndData {
                            signOut(credentialManager, scope)
                        }
                    }
                ) {
                    Text(
                        text = if (uiLang == "en") "Delete" else "মুছে ফেলুন",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(if (uiLang == "en") "Cancel" else "বাতিল")
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = strings.settingsHeader,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Account Header Card
            item {
                val displayName = profile?.displayName?.ifBlank { "Alap-Sathi User" } ?: "Alap-Sathi User"
                val email = profile?.email.orEmpty()
                val totalReplies = profile?.totalRepliesGenerated ?: 0L
                val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (email.isNotBlank()) {
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (uiLang == "en") {
                                    "$totalReplies replies generated"
                                } else {
                                    "মোট ${totalReplies}টি রিপ্লাই তৈরি হয়েছে"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Preferences Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionCaption(if (uiLang == "en") "PREFERENCES" else "পছন্দসমূহ")
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.uiLanguageLabel,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                val activeWorld = WorldLanguageCatalog.findByCode(worldLangCode)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = worldLangCode == "bn",
                                        onClick = { viewModel.setWorldLanguage("bn") },
                                        label = { Text("বাংলা") },
                                        modifier = Modifier.testTag("settings_lang_bn")
                                    )
                                    FilterChip(
                                        selected = worldLangCode == "en",
                                        onClick = { viewModel.setWorldLanguage("en") },
                                        label = { Text("English") },
                                        modifier = Modifier.testTag("settings_lang_en")
                                    )
                                    FilterChip(
                                        selected = worldLangCode != "bn" && worldLangCode != "en",
                                        onClick = { showLanguagePicker = true },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Language,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                if (worldLangCode != "bn" && worldLangCode != "en") {
                                                    "${activeWorld.nativeName} (A–Z)"
                                                } else {
                                                    "MLP (A–Z)"
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("settings_lang_mlp")
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.themeLabel,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val themes = listOf(
                                        Triple("system", "সিস্টেম", "System"),
                                        Triple("light", "হালকা", "Light"),
                                        Triple("dark", "ডার্ক", "Dark")
                                    )
                                    themes.forEach { (id, bn, en) ->
                                        FilterChip(
                                            selected = themeMode == id,
                                            onClick = { viewModel.setThemeMode(id) },
                                            label = { Text(if (uiLang == "en") en else bn) },
                                            modifier = Modifier.testTag("settings_theme_$id")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tools & Setup Group
            item {
                val sampleCount = profile?.styleSampleMessages?.size ?: 0
                val styleSubtitle = when {
                    profile?.styleTwinEnabled == true -> if (uiLang == "en") "Active ($sampleCount samples)" else "চালু আছে (${sampleCount}টি নমুনা)"
                    else -> if (uiLang == "en") "Match your personal tone" else "আপনার লেখার ধরন শেখান"
                }
                val shopSubtitle = if (!business?.shopName.isNullOrBlank()) {
                    business?.shopName.orEmpty()
                } else if (uiLang == "en") {
                    "Add shop name, price & delivery"
                } else {
                    "শপের নাম, দাম ও ডেলিভারি চার্জ সেট করুন"
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionCaption(if (uiLang == "en") "PERSONALIZATION & TOOLS" else "পার্সোনালাইজেশন ও টুলস")
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SettingsNavRow(
                                icon = Icons.Rounded.AutoFixHigh,
                                title = strings.writingStyleTitle,
                                subtitle = styleSubtitle,
                                onClick = { viewModel.openSettingsSubPage(SettingsSubPage.WRITING_STYLE) },
                                modifier = Modifier.testTag("settings_writing_style_row")
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SettingsNavRow(
                                icon = Icons.Rounded.Keyboard,
                                title = if (uiLang == "en") "AI Keyboard" else "AI কীবোর্ড",
                                subtitle = if (uiLang == "en") "Reply & translate inside any chat app" else "যেকোনো চ্যাট অ্যাপ থেকেই বাংলা/ইংরেজি রিপ্লাই",
                                onClick = { viewModel.openSettingsSubPage(SettingsSubPage.AI_KEYBOARD) },
                                modifier = Modifier.testTag("settings_keyboard_row")
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SettingsNavRow(
                                icon = Icons.AutoMirrored.Rounded.Send,
                                title = if (uiLang == "en") "Direct WhatsApp Sender" else "সরাসরি হোয়াটসঅ্যাপ মেসেজ",
                                subtitle = if (uiLang == "en") "Message a number without saving contact" else "নম্বর সেভ না করেই হোয়াটসঅ্যাপে পাঠান",
                                onClick = { viewModel.openSettingsSubPage(SettingsSubPage.WHATSAPP_DIRECT) },
                                modifier = Modifier.testTag("settings_whatsapp_row")
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SettingsNavRow(
                                icon = Icons.Rounded.Storefront,
                                title = if (uiLang == "en") "My Shop Details" else "আমার শপ ও পণ্যের তালিকা",
                                subtitle = shopSubtitle,
                                onClick = { viewModel.openSettingsSubPage(SettingsSubPage.SHOP_CATALOG) },
                                modifier = Modifier.testTag("settings_shop_row")
                            )
                        }
                    }
                }
            }

            // Account Actions Group
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionCaption(if (uiLang == "en") "ACCOUNT" else "অ্যাকাউন্ট")
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SettingsNavRow(
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                title = strings.signOut,
                                subtitle = null,
                                showChevron = false,
                                onClick = { signOut(credentialManager, scope) },
                                modifier = Modifier.testTag("sign_out_button")
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SettingsNavRow(
                                icon = Icons.Rounded.DeleteForever,
                                title = strings.deleteAccount,
                                subtitle = null,
                                tint = MaterialTheme.colorScheme.error,
                                showChevron = false,
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.testTag("delete_account_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCaption(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = tint
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
