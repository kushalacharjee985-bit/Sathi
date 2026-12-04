package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.OfflinePhrasebook
import com.example.model.ReplyGeneration
import com.example.model.SavedReply
import com.example.model.UiState
import com.example.ui.BilingualStrings
import com.example.util.DeviceUtils
import com.example.viewmodel.AlapSathiViewModel

@Composable
fun VaultScreen(
    viewModel: AlapSathiViewModel,
    strings: BilingualStrings,
    uiLang: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedState by viewModel.savedRepliesState.collectAsStateWithLifecycle()
    val historyState by viewModel.generationsState.collectAsStateWithLifecycle()

    var subTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOfflineCat by remember { mutableStateOf("all") }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddSavedReplyDialog(
            uiLang = uiLang,
            onDismiss = { showAddDialog = false },
            onSave = { tag, text ->
                viewModel.saveReplyToVault("Custom", tag, text, strings.savedToast)
                showAddDialog = false
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.savedHeader,
                    style = MaterialTheme.typography.headlineSmall
                )
                if (subTab == 0) {
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_custom_reply_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (uiLang == "en") "Add" else "যোগ করুন")
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(strings.savedStarredTab, strings.savedHistoryTab, strings.savedOfflineTab)
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = subTab == index,
                        onClick = { subTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag("vault_subtab_$index")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            when (subTab) {
                0 -> SavedRepliesList(
                    state = savedState,
                    strings = strings,
                    uiLang = uiLang,
                    onCopy = { item ->
                        DeviceUtils.copyToClipboard(context, item.text)
                        viewModel.incrementSavedUsage(item.id)
                        viewModel.showMessage(strings.copiedToast)
                    },
                    onWhatsApp = { item ->
                        viewModel.incrementSavedUsage(item.id)
                        DeviceUtils.openWhatsAppWithText(context, item.text)
                    },
                    onShare = { item -> DeviceUtils.shareTextSystem(context, item.text) },
                    onDelete = { item -> viewModel.deleteSavedReply(item.id) }
                )
                1 -> HistoryList(
                    state = historyState,
                    uiLang = uiLang,
                    onOpen = { gen -> viewModel.loadGenerationIntoStudio(gen) },
                    onDelete = { gen -> viewModel.deleteHistoryItem(gen.id) }
                )
                2 -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchTemplatesHint) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedOfflineCat == "all",
                            onClick = { selectedOfflineCat = "all" },
                            label = { Text(if (uiLang == "en") "All" else "সব") }
                        )
                        OfflinePhrasebook.categories.forEach { (id, bn, en) ->
                            FilterChip(
                                selected = selectedOfflineCat == id,
                                onClick = { selectedOfflineCat = id },
                                label = { Text(if (uiLang == "en") en else bn) }
                            )
                        }
                    }

                    val filtered = remember(searchQuery, selectedOfflineCat) {
                        viewModel.offlineTemplates.filter { tpl ->
                            (selectedOfflineCat == "all" || tpl.categoryId == selectedOfflineCat) &&
                                (searchQuery.isBlank() ||
                                    tpl.text.contains(searchQuery, ignoreCase = true) ||
                                    tpl.categoryBn.contains(searchQuery, ignoreCase = true) ||
                                    tpl.categoryEn.contains(searchQuery, ignoreCase = true))
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { tpl ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (uiLang == "en") tpl.categoryEn else tpl.categoryBn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(text = tpl.text, style = MaterialTheme.typography.bodyLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalButton(
                                            onClick = {
                                                DeviceUtils.copyToClipboard(context, tpl.text)
                                                viewModel.showMessage(strings.copiedToast)
                                            }
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.copyAction)
                                        }
                                        OutlinedButton(
                                            onClick = { DeviceUtils.openWhatsAppWithText(context, tpl.text) }
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.whatsappAction)
                                        }
                                        IconButton(onClick = { DeviceUtils.shareTextSystem(context, tpl.text) }) {
                                            Icon(Icons.Rounded.Share, contentDescription = strings.shareAction)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedRepliesList(
    state: UiState<List<SavedReply>>,
    strings: BilingualStrings,
    uiLang: String,
    onCopy: (SavedReply) -> Unit,
    onWhatsApp: (SavedReply) -> Unit,
    onShare: (SavedReply) -> Unit,
    onDelete: (SavedReply) -> Unit
) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (uiLang == "en") "No saved replies yet." else "এখনো কোনো রিপ্লাই সেভ করা হয়নি।",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (uiLang == "en") "Tap the bookmark icon on any reply to save it here." else "পছন্দের রিপ্লাইয়ের বুকমার্ক আইকনে ট্যাপ করে এখানে সেভ করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.data, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.tag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { onDelete(item) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(item.text, style = MaterialTheme.typography.bodyLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = { onCopy(item) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.copyAction)
                                    }
                                    OutlinedButton(onClick = { onWhatsApp(item) }) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.whatsappAction)
                                    }
                                    IconButton(onClick = { onShare(item) }) {
                                        Icon(Icons.Rounded.Share, contentDescription = strings.shareAction)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        else -> {}
    }
}

@Composable
private fun HistoryList(
    state: UiState<List<ReplyGeneration>>,
    uiLang: String,
    onOpen: (ReplyGeneration) -> Unit,
    onDelete: (ReplyGeneration) -> Unit
) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is UiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (uiLang == "en") "Your recent replies will appear here." else "আপনার সাম্প্রতিক রিপ্লাইগুলো এখানে দেখা যাবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.data, key = { it.id }) { gen ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            onClick = { onOpen(gen) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = gen.emotion,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { onDelete(gen) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete history")
                                    }
                                }
                                Text(text = gen.inputPreview, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                Text(
                                    text = if (uiLang == "en") "Tap to view ${gen.replies.size} replies" else "${gen.replies.size}টি রিপ্লাই দেখতে ট্যাপ করুন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        else -> {}
    }
}

@Composable
private fun AddSavedReplyDialog(
    uiLang: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var tag by remember { mutableStateOf("General") }
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (uiLang == "en") "Save Quick Reply" else "কুইক রিপ্লাই সেভ করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text(if (uiLang == "en") "Tag (Work, Love, Shop)" else "ট্যাগ (অফিস, প্রিয়জন, শপ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(if (uiLang == "en") "Reply text" else "রিপ্লাই টেক্সট") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onSave(tag, text) }, enabled = text.isNotBlank()) {
                Text(if (uiLang == "en") "Save" else "সেভ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (uiLang == "en") "Cancel" else "বাতিল")
            }
        }
    )
}
