package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GeneratedAnalysisResult
import com.example.model.AiToolMode
import com.example.model.OutputLanguage
import com.example.model.RelationshipType
import com.example.model.ReplyLength
import com.example.model.ReplyOption
import com.example.model.UiState
import com.example.ui.BilingualStrings
import com.example.ui.WorldLanguageCatalog
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.WarningAmber
import com.example.util.DeviceUtils
import com.example.viewmodel.AlapSathiViewModel
import java.util.Locale

@Composable
fun ReplyStudioScreen(
    viewModel: AlapSathiViewModel,
    strings: BilingualStrings,
    uiLang: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val selectedTool by viewModel.selectedTool.collectAsStateWithLifecycle()
    val selectedRelationship by viewModel.selectedRelationship.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedLength by viewModel.selectedLength.collectAsStateWithLifecycle()
    val worldLangCode by viewModel.worldLanguageCode.collectAsStateWithLifecycle()
    val dialectFlavor by viewModel.dialectFlavor.collectAsStateWithLifecycle()
    val screenshotBitmap by viewModel.screenshotBitmap.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val refiningIndex by viewModel.refiningIndex.collectAsStateWithLifecycle()
    val showQuickGuide by viewModel.showQuickGuide.collectAsStateWithLifecycle()

    val activeWorldLang = remember(worldLangCode) {
        WorldLanguageCatalog.findByCode(worldLangCode)
    }

    var isListening by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var pendingSpeakText by remember { mutableStateOf<String?>(null) }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
            speechRecognizer?.destroy()
        }
    }

    fun speakText(text: String) {
        val currentTts = ttsEngine
        if (currentTts != null && ttsReady) {
            currentTts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alap_tts")
            return
        }
        pendingSpeakText = text
        if (currentTts == null) {
            var created: TextToSpeech? = null
            created = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val bdLocale = Locale.Builder().setLanguage("bn").setRegion("BD").build()
                    val res = created?.setLanguage(bdLocale)
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        created?.setLanguage(Locale.US)
                    }
                    ttsReady = true
                    pendingSpeakText?.let { queued ->
                        created?.speak(queued, TextToSpeech.QUEUE_FLUSH, null, "alap_tts")
                        pendingSpeakText = null
                    }
                }
            }
            ttsEngine = created
        }
    }

    fun startVoiceRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            viewModel.showMessage(
                if (uiLang == "en") "Speech recognition is unavailable on this device."
                else "এই ডিভাইসে ভয়েস ইনপুট পাওয়া যাচ্ছে না।"
            )
            return
        }
        val recognizer = speechRecognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            speechRecognizer = it
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                viewModel.showMessage(
                    if (uiLang == "en") "Could not recognize voice. Please try again."
                    else "ভয়েস বোঝা যায়নি, আবার চেষ্টা করুন।"
                )
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    val combined = if (inputText.isBlank()) spoken else "$inputText\n$spoken"
                    viewModel.updateInputText(combined)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (selectedLanguage == OutputLanguage.EN) "en-US" else "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        recognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecognition()
        else viewModel.showMessage(
            if (uiLang == "en") "Microphone permission is needed for voice input."
            else "ভয়েস ইনপুটের জন্য মাইক্রোফোন অনুমতি প্রয়োজন।"
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = DeviceUtils.decodeBitmapFromUri(context, uri)
            if (bmp != null) viewModel.attachScreenshot(uri, bmp)
            else viewModel.showMessage("Could not read selected image.")
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Simple 3-step guide for first-time learners (dismissible)
            if (showQuickGuide && generationState is UiState.Idle) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.guideTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = strings.guideSteps,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                                )
                            }
                            IconButton(onClick = { viewModel.dismissQuickGuide() }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Dismiss guide",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Mode Indicator (only when using a specialized mode)
            if (selectedTool != AiToolMode.SMART_REPLY) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (uiLang == "en") selectedTool.enTitle else selectedTool.bnTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (uiLang == "en") selectedTool.enDesc else selectedTool.bnDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { viewModel.selectTool(AiToolMode.SMART_REPLY, jumpToReplyTab = false) }) {
                                Text(if (uiLang == "en") "Clear" else "বন্ধ করুন")
                            }
                        }
                    }
                }
            }

            // Clean Composer Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top bar: label + compact input actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.inputLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                CompactActionChip(
                                    icon = Icons.Rounded.ContentPaste,
                                    label = strings.pasteClipboard,
                                    onClick = {
                                        val clip = DeviceUtils.readFromClipboard(context)
                                        if (!clip.isNullOrBlank()) viewModel.updateInputText(clip)
                                        else viewModel.showMessage(
                                            if (uiLang == "en") "Clipboard is empty." else "ক্লিপবোর্ডে কোনো টেক্সট নেই।"
                                        )
                                    },
                                    modifier = Modifier.testTag("paste_button")
                                )
                                CompactActionChip(
                                    icon = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    label = if (isListening) strings.listening else strings.voiceInput,
                                    isActive = isListening,
                                    onClick = {
                                        if (isListening) {
                                            speechRecognizer?.stopListening()
                                            isListening = false
                                        } else {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) startVoiceRecognition()
                                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    modifier = Modifier.testTag("voice_button")
                                )
                                CompactActionChip(
                                    icon = Icons.Rounded.Image,
                                    label = strings.uploadScreenshot,
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("screenshot_button")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { viewModel.updateInputText(it) },
                            placeholder = {
                                Text(
                                    strings.inputHint,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("message_input")
                        )

                        AnimatedVisibility(visible = screenshotBitmap != null) {
                            screenshotBitmap?.let { bmp ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Attached chat screenshot",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    FilledTonalButton(
                                        onClick = { viewModel.attachScreenshot(null, null) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = strings.clearScreenshot, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.clearScreenshot, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Replying to
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.relationshipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RelationshipType.entries.forEach { rel ->
                                    val selected = selectedRelationship == rel
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.selectRelationship(rel) },
                                        label = { Text(if (uiLang == "en") rel.enLabel else rel.bnLabel) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        // Language & Length
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${strings.languageLabel} & ${strings.lengthLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutputLanguage.entries.forEach { lang ->
                                    val isWorldOption = lang == OutputLanguage.WORLD
                                    val hasCustomWorldLang = worldLangCode != "bn" && worldLangCode != "en"
                                    if (!isWorldOption || hasCustomWorldLang) {
                                        val chipLabel = if (isWorldOption) {
                                            activeWorldLang.nativeName
                                        } else if (uiLang == "en") {
                                            lang.enLabel
                                        } else {
                                            lang.bnLabel
                                        }
                                        FilterChip(
                                            selected = selectedLanguage == lang,
                                            onClick = { viewModel.selectLanguage(lang) },
                                            label = { Text(chipLabel) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = selectedLanguage == OutputLanguage.DIALECT) {
                                OutlinedTextField(
                                    value = dialectFlavor,
                                    onValueChange = { viewModel.updateDialectFlavor(it) },
                                    label = { Text(strings.dialectHint) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ReplyLength.entries.forEach { len ->
                                    FilterChip(
                                        selected = selectedLength == len,
                                        onClick = { viewModel.selectLength(len) },
                                        label = { Text(if (uiLang == "en") len.enLabel else len.bnLabel) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        val isGenerating = generationState is UiState.Loading || generationState is UiState.Streaming
                        Button(
                            onClick = { viewModel.generateReplies() },
                            enabled = !isGenerating,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_button")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(strings.generating)
                            } else {
                                Text(
                                    strings.generateReplies,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Quick-try inline examples when idle
            when (val state = generationState) {
                is UiState.Idle -> {
                    item {
                        QuickExamplesStrip(
                            uiLang = uiLang,
                            onSelect = { text, mode ->
                                viewModel.selectTool(mode, jumpToReplyTab = false)
                                viewModel.updateInputText(text)
                            }
                        )
                    }
                }
                is UiState.Loading, is UiState.Streaming -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                Text(
                                    text = strings.generating,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val result = state.data
                    item {
                        CleanInsightCard(result = result, strings = strings, uiLang = uiLang)
                    }
                    itemsIndexed(result.replies) { index, reply ->
                        CleanReplyCard(
                            reply = reply,
                            index = index,
                            isRefining = refiningIndex == index,
                            strings = strings,
                            onCopy = {
                                DeviceUtils.copyToClipboard(context, reply.text)
                                viewModel.showMessage(strings.copiedToast)
                            },
                            onWhatsApp = { DeviceUtils.openWhatsAppWithText(context, reply.text) },
                            onShare = { DeviceUtils.shareTextSystem(context, reply.text) },
                            onSpeak = { speakText(reply.text) },
                            onSave = {
                                viewModel.saveReplyToVault(
                                    category = reply.category,
                                    tag = selectedRelationship.enLabel,
                                    text = reply.text,
                                    successToast = strings.savedToast
                                )
                            },
                            onRefine = { instruction -> viewModel.refineReplyAt(index, instruction) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    Surface(
        color = if (isActive) ErrorRed.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickExamplesStrip(
    uiLang: String,
    onSelect: (String, AiToolMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (uiLang == "en") "Quick examples" else "উদাহরণ দিয়ে দেখুন",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val examples = listOf(
                Triple(
                    if (uiLang == "en") "Partner upset" else "অভিমানী মেসেজ",
                    "Na na tomar kono dosh nei, sob dosh amar e. Tumi tomar bondhuder niyei thako. Good night.",
                    AiToolMode.RELATIONSHIP
                ),
                Triple(
                    if (uiLang == "en") "Customer price query" else "কাস্টমারের দাম জিজ্ঞাসা",
                    "Vaiya ei Cotton Panjabi tar price koto ar Sylhet e delivery hobe?",
                    AiToolMode.FCOMMERCE
                ),
                Triple(
                    if (uiLang == "en") "Suspicious bKash SMS" else "সন্দেহজনক বিকাশ মেসেজ",
                    "Congratulations! Apnar bKash account e 25,000 taka bonus joma hoyeche. Taka uthate PIN ar OTP din.",
                    AiToolMode.REDFLAG
                )
            )
            examples.forEach { (label, text, mode) ->
                SuggestionChip(
                    onClick = { onSelect(text, mode) },
                    label = { Text(label) }
                )
            }
        }
    }
}

@Composable
private fun CleanInsightCard(
    result: GeneratedAnalysisResult,
    strings: BilingualStrings,
    uiLang: String
) {
    var expanded by remember { mutableStateOf((result.riskScore ?: 0L) > 0L) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.emotionLabel}: ${result.emotion}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (result.strategyTip.isNotBlank()) {
                        Text(
                            text = result.strategyTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (uiLang == "en") "Toggle details" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (result.riskScore != null && result.riskScore > 0L) {
                val score = result.riskScore.toInt().coerceIn(0, 100)
                val riskColor = when {
                    score >= 70 -> ErrorRed
                    score >= 35 -> WarningAmber
                    else -> SafeEmerald
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.riskScoreLabel, style = MaterialTheme.typography.labelMedium, color = riskColor)
                        Text("$score%", style = MaterialTheme.typography.labelLarge, color = riskColor)
                    }
                    LinearProgressIndicator(
                        progress = { score / 100f },
                        color = riskColor,
                        trackColor = riskColor.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (result.subtext.isNotBlank()) {
                        Text(
                            text = "${strings.subtextLabel}: ${result.subtext}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (result.nextStepPrediction.isNotBlank()) {
                        Text(
                            text = "${strings.nextStepLabel}: ${result.nextStepPrediction}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanReplyCard(
    reply: ReplyOption,
    index: Int,
    isRefining: Boolean,
    strings: BilingualStrings,
    onCopy: () -> Unit,
    onWhatsApp: () -> Unit,
    onShare: () -> Unit,
    onSpeak: () -> Unit,
    onSave: () -> Unit,
    onRefine: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reply_card_$index")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reply.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (isRefining) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                }
            }

            Text(
                text = reply.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onCopy,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("copy_reply_$index")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copyAction, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.copyAction)
                }

                OutlinedButton(
                    onClick = onWhatsApp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("whatsapp_reply_$index")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.whatsappAction, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.whatsappAction)
                }

                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = strings.shareAction, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onSpeak) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = strings.speakAction, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onSave) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = strings.saveAction, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SuggestionChip(
                    onClick = { onRefine("Make it much shorter (1 crisp line)") },
                    label = { Text(strings.refineShorter) }
                )
                SuggestionChip(
                    onClick = { onRefine("Make it noticeably more polite and respectful") },
                    label = { Text(strings.refinePoliter) }
                )
                SuggestionChip(
                    onClick = { onRefine("Make it warmer and more caring") },
                    label = { Text(strings.refineWarmer) }
                )
                SuggestionChip(
                    onClick = { onRefine("Add 1-2 natural, tasteful emojis") },
                    label = { Text(strings.refineEmoji) }
                )
            }
        }
    }
}
