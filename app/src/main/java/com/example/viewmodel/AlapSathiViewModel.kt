package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.FirestoreRepository
import com.example.data.GeneratedAnalysisResult
import com.example.data.OfflinePhrasebook
import com.example.model.AiToolMode
import com.example.model.AppTab
import com.example.model.BusinessProduct
import com.example.model.BusinessProfile
import com.example.model.OfflineTemplate
import com.example.model.OutputLanguage
import com.example.model.RelationshipType
import com.example.model.ReplyGeneration
import com.example.model.ReplyLength
import com.example.model.SavedReply
import com.example.model.SettingsSubPage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.BilingualStrings
import com.example.ui.MlpPreferences
import com.example.ui.WorldLanguageCatalog
import com.example.ui.parseBilingualStringsJson
import com.example.ui.stringsFor
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AlapSathiVM"
private const val STOP_TIMEOUT_MS = 5000L

class AlapSathiViewModel(
    private val appContext: Context,
    private val firestoreRepository: FirestoreRepository,
    private val aiRepository: AiRepository,
    private val currentUserId: String
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        firestoreRepository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing profile", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val generationsState: StateFlow<UiState<List<ReplyGeneration>>> =
        firestoreRepository.observeGenerations(currentUserId)
            .map<List<ReplyGeneration>, UiState<List<ReplyGeneration>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing generations", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load history"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedRepliesState: StateFlow<UiState<List<SavedReply>>> =
        firestoreRepository.observeSavedReplies(currentUserId)
            .map<List<SavedReply>, UiState<List<SavedReply>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing saved replies", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load saved replies"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val businessProfileState: StateFlow<UiState<BusinessProfile?>> =
        firestoreRepository.observeBusinessProfile(currentUserId)
            .map<BusinessProfile?, UiState<BusinessProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing business profile", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load business profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _settingsSubPage = MutableStateFlow(SettingsSubPage.MAIN)
    val settingsSubPage: StateFlow<SettingsSubPage> = _settingsSubPage.asStateFlow()

    private val _showQuickGuide = MutableStateFlow(true)
    val showQuickGuide: StateFlow<Boolean> = _showQuickGuide.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _selectedTool = MutableStateFlow(AiToolMode.SMART_REPLY)
    val selectedTool: StateFlow<AiToolMode> = _selectedTool.asStateFlow()

    private val _selectedRelationship = MutableStateFlow(RelationshipType.FRIEND)
    val selectedRelationship: StateFlow<RelationshipType> = _selectedRelationship.asStateFlow()

    private val initialWorldLang = MlpPreferences.getSelectedLanguageCode(appContext)

    private val _selectedLanguage = MutableStateFlow(
        when (initialWorldLang) {
            "bn" -> OutputLanguage.BANGLISH
            "en" -> OutputLanguage.EN
            else -> OutputLanguage.WORLD
        }
    )
    val selectedLanguage: StateFlow<OutputLanguage> = _selectedLanguage.asStateFlow()

    private val _selectedLength = MutableStateFlow(ReplyLength.MEDIUM)
    val selectedLength: StateFlow<ReplyLength> = _selectedLength.asStateFlow()

    private val _dialectFlavor = MutableStateFlow("Dhakaiya")
    val dialectFlavor: StateFlow<String> = _dialectFlavor.asStateFlow()

    private val _screenshotUri = MutableStateFlow<Uri?>(null)
    val screenshotUri: StateFlow<Uri?> = _screenshotUri.asStateFlow()

    private val _screenshotBitmap = MutableStateFlow<Bitmap?>(null)
    val screenshotBitmap: StateFlow<Bitmap?> = _screenshotBitmap.asStateFlow()

    private val _generationState = MutableStateFlow<UiState<GeneratedAnalysisResult>>(UiState.Idle)
    val generationState: StateFlow<UiState<GeneratedAnalysisResult>> = _generationState.asStateFlow()

    private val _refiningIndex = MutableStateFlow<Int?>(null)
    val refiningIndex: StateFlow<Int?> = _refiningIndex.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _worldLanguageCode = MutableStateFlow(initialWorldLang)
    val worldLanguageCode: StateFlow<String> = _worldLanguageCode.asStateFlow()

    private val _localUiLanguage = MutableStateFlow(if (initialWorldLang == "bn") "bn" else "en")
    val localUiLanguage: StateFlow<String> = _localUiLanguage.asStateFlow()

    private val _translatedStrings = MutableStateFlow(resolveInitialStrings(initialWorldLang))
    val translatedStrings: StateFlow<BilingualStrings> = _translatedStrings.asStateFlow()

    private val _localThemeMode = MutableStateFlow("system")
    val localThemeMode: StateFlow<String> = _localThemeMode.asStateFlow()

    private val _quickTransformResult = MutableStateFlow<UiState<String>>(UiState.Idle)
    val quickTransformResult: StateFlow<UiState<String>> = _quickTransformResult.asStateFlow()

    val offlineTemplates: List<OfflineTemplate> by lazy { OfflinePhrasebook.allTemplates }

    init {
        val user = Firebase.auth.currentUser
        viewModelScope.launch {
            firestoreRepository.ensureUserProfile(
                displayName = user?.displayName,
                email = user?.email
            )
            firestoreRepository.updatePreferences(
                uiLanguage = if (initialWorldLang == "bn") "bn" else "en"
            )
        }
        viewModelScope.launch {
            userProfileState.collect { state ->
                if (state is UiState.Success && state.data != null) {
                    _localThemeMode.value = state.data.themeMode
                }
            }
        }
        if (initialWorldLang != "bn" && initialWorldLang != "en") {
            loadOrTranslateWorldUiStrings(initialWorldLang)
        }
    }

    private fun resolveInitialStrings(code: String): BilingualStrings {
        if (code == "bn" || code == "en") return stringsFor(code)
        val cached = MlpPreferences.getCachedStringsJson(appContext, code)
        return cached?.let { parseBilingualStringsJson(it) } ?: stringsFor("en")
    }

    private fun loadOrTranslateWorldUiStrings(code: String) {
        if (code == "bn" || code == "en") {
            _translatedStrings.value = stringsFor(code)
            return
        }
        val cached = MlpPreferences.getCachedStringsJson(appContext, code)?.let {
            parseBilingualStringsJson(it)
        }
        if (cached != null) {
            _translatedStrings.value = cached
            return
        }
        _translatedStrings.value = stringsFor("en")
        viewModelScope.launch {
            try {
                val target = WorldLanguageCatalog.findByCode(code)
                val translatedJson = aiRepository.translateUiStringsJson(target)
                if (translatedJson != null) {
                    MlpPreferences.saveCachedStringsJson(appContext, code, translatedJson)
                    if (_worldLanguageCode.value == code) {
                        parseBilingualStringsJson(translatedJson)?.let {
                            _translatedStrings.value = it
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "UI language pack translation skipped for $code", e)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        if (tab != AppTab.SETTINGS) {
            _settingsSubPage.value = SettingsSubPage.MAIN
        }
    }

    fun openSettingsSubPage(subPage: SettingsSubPage) {
        _activeTab.value = AppTab.SETTINGS
        _settingsSubPage.value = subPage
    }

    fun dismissQuickGuide() {
        _showQuickGuide.value = false
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun selectTool(tool: AiToolMode, jumpToReplyTab: Boolean = true) {
        _selectedTool.value = tool
        _selectedRelationship.value = tool.defaultRelationship
        if (jumpToReplyTab) {
            _activeTab.value = AppTab.HOME
        }
    }

    fun selectRelationship(rel: RelationshipType) {
        _selectedRelationship.value = rel
    }

    fun selectLanguage(lang: OutputLanguage) {
        _selectedLanguage.value = lang
    }

    fun selectLength(length: ReplyLength) {
        _selectedLength.value = length
    }

    fun updateDialectFlavor(flavor: String) {
        _dialectFlavor.value = flavor
    }

    fun attachScreenshot(uri: Uri?, bitmap: Bitmap?) {
        _screenshotUri.value = uri
        _screenshotBitmap.value = bitmap
    }

    fun handleExternalShare(sharedText: String?, sharedImageUri: Uri?, bitmap: Bitmap?) {
        if (!sharedText.isNullOrBlank()) {
            _inputText.value = sharedText
        }
        if (sharedImageUri != null && bitmap != null) {
            _screenshotUri.value = sharedImageUri
            _screenshotBitmap.value = bitmap
        }
        _activeTab.value = AppTab.HOME
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun generateReplies() {
        val currentText = _inputText.value.trim()
        val currentBitmap = _screenshotBitmap.value
        if (currentText.isEmpty() && currentBitmap == null) {
            _snackbarMessage.value = if (_localUiLanguage.value == "en") {
                "Please enter a message or attach a screenshot first."
            } else {
                "অনুগ্রহ করে একটি মেসেজ লিখুন বা স্ক্রিনশট যোগ করুন।"
            }
            return
        }

        val profile = (userProfileState.value as? UiState.Success)?.data
        val business = (businessProfileState.value as? UiState.Success)?.data
        val tool = _selectedTool.value
        val rel = _selectedRelationship.value
        val lang = _selectedLanguage.value
        val len = _selectedLength.value

        viewModelScope.launch {
            _generationState.value = UiState.Loading
            try {
                val activeWorldLang = WorldLanguageCatalog.findByCode(_worldLanguageCode.value)
                val result = aiRepository.generateStructuredReplies(
                    inputText = currentText,
                    screenshot = currentBitmap,
                    relationship = rel,
                    outputLanguage = lang,
                    replyLength = len,
                    toolMode = tool,
                    dialectFlavor = _dialectFlavor.value,
                    styleSamples = profile?.styleSampleMessages.orEmpty(),
                    styleTwinEnabled = profile?.styleTwinEnabled ?: false,
                    businessProfile = business,
                    worldLanguage = activeWorldLang,
                    onStreamingProgress = { partial ->
                        _generationState.value = UiState.Streaming(partial)
                    }
                )
                _generationState.value = UiState.Success(result)

                // Save to Firestore history (map WORLD -> "dialect" for Firestore rules compatibility)
                val inputType = when {
                    currentBitmap != null -> "screenshot"
                    tool != AiToolMode.SMART_REPLY -> "tool"
                    else -> "text"
                }
                val firestoreOutLang = if (lang == OutputLanguage.WORLD) "dialect" else lang.id
                val preview = currentText.ifBlank { "[Chat Screenshot Analysis]" }.take(500)
                val genRecord = ReplyGeneration(
                    userId = currentUserId,
                    inputType = inputType,
                    toolUsed = tool.id,
                    relationship = rel.id,
                    outputLanguage = firestoreOutLang,
                    inputPreview = preview,
                    emotion = result.emotion,
                    subtext = result.subtext,
                    strategyTip = result.strategyTip,
                    nextStepPrediction = result.nextStepPrediction,
                    riskScore = result.riskScore,
                    replies = result.replies
                )
                val saveRes = firestoreRepository.saveGeneration(genRecord)
                if (saveRes.isFailure) {
                    Log.w(TAG, "Failed to persist generation history", saveRes.exceptionOrNull())
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _generationState.value = UiState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _generationState.value = UiState.Error(e.localizedMessage ?: "Failed to generate replies.")
            }
        }
    }

    fun refineReplyAt(index: Int, instruction: String) {
        val currentSuccess = _generationState.value as? UiState.Success ?: return
        val replies = currentSuccess.data.replies
        if (index !in replies.indices) return
        val targetReply = replies[index]

        viewModelScope.launch {
            _refiningIndex.value = index
            try {
                val activeWorldLang = WorldLanguageCatalog.findByCode(_worldLanguageCode.value)
                val refinedText = aiRepository.refineSingleReply(
                    originalText = targetReply.text,
                    refinementInstruction = instruction,
                    outputLanguage = _selectedLanguage.value,
                    worldLanguage = activeWorldLang
                )
                val updatedReplies = replies.toMutableList().apply {
                    set(index, targetReply.copy(text = refinedText))
                }
                _generationState.value = UiState.Success(
                    currentSuccess.data.copy(replies = updatedReplies)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Refine reply failed", e)
                _snackbarMessage.value = e.localizedMessage ?: "Could not refine reply."
            } finally {
                _refiningIndex.value = null
            }
        }
    }

    fun saveReplyToVault(category: String, tag: String, text: String, successToast: String) {
        viewModelScope.launch {
            val res = firestoreRepository.addSavedReply(category, tag, text)
            _snackbarMessage.value = if (res.isSuccess) {
                successToast
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save reply."
            }
        }
    }

    fun deleteSavedReply(replyId: String) {
        viewModelScope.launch {
            val res = firestoreRepository.deleteSavedReply(replyId)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete."
            }
        }
    }

    fun incrementSavedUsage(replyId: String) {
        viewModelScope.launch {
            firestoreRepository.incrementSavedReplyUsage(replyId)
        }
    }

    fun deleteHistoryItem(genId: String) {
        viewModelScope.launch {
            val res = firestoreRepository.deleteGeneration(genId)
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete history."
            }
        }
    }

    fun loadGenerationIntoStudio(gen: ReplyGeneration) {
        _inputText.value = gen.inputPreview
        _generationState.value = UiState.Success(
            GeneratedAnalysisResult(
                emotion = gen.emotion,
                subtext = gen.subtext,
                strategyTip = gen.strategyTip,
                nextStepPrediction = gen.nextStepPrediction,
                riskScore = gen.riskScore,
                replies = gen.replies
            )
        )
        _activeTab.value = AppTab.HOME
    }

    fun setWorldLanguage(code: String) {
        MlpPreferences.setSelectedLanguageCode(appContext, code)
        _worldLanguageCode.value = code
        val uiFallback = if (code == "bn") "bn" else "en"
        _localUiLanguage.value = uiFallback
        when (code) {
            "bn" -> if (_selectedLanguage.value == OutputLanguage.WORLD) _selectedLanguage.value = OutputLanguage.BANGLISH
            "en" -> if (_selectedLanguage.value == OutputLanguage.WORLD) _selectedLanguage.value = OutputLanguage.EN
            else -> _selectedLanguage.value = OutputLanguage.WORLD
        }
        loadOrTranslateWorldUiStrings(code)
        viewModelScope.launch {
            firestoreRepository.updatePreferences(uiLanguage = uiFallback)
        }
    }

    fun setUiLanguage(lang: String) {
        setWorldLanguage(lang)
    }

    fun setThemeMode(mode: String) {
        _localThemeMode.value = mode
        viewModelScope.launch {
            firestoreRepository.updatePreferences(themeMode = mode)
        }
    }

    fun updateStyleTwin(enabled: Boolean, samples: List<String>) {
        viewModelScope.launch {
            val summary = if (samples.isNotEmpty()) {
                try {
                    aiRepository.extractStylePersonaSummary(samples)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            } else {
                ""
            }
            val res = firestoreRepository.updatePreferences(
                styleTwinEnabled = enabled,
                styleSampleMessages = samples,
                stylePersonaSummary = summary
            )
            _snackbarMessage.value = if (res.isSuccess) {
                if (_localUiLanguage.value == "en") "Style Twin updated!" else "স্টাইল টুইন আপডেট হয়েছে!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update Style Twin."
            }
        }
    }

    fun saveBusinessProfile(
        shopName: String,
        insideDhaka: Long,
        outsideDhaka: Long,
        paymentMethods: List<String>,
        returnPolicy: String,
        greeting: String,
        products: List<BusinessProduct>
    ) {
        viewModelScope.launch {
            val res = firestoreRepository.saveBusinessProfile(
                shopName = shopName,
                insideDhaka = insideDhaka,
                outsideDhaka = outsideDhaka,
                paymentMethods = paymentMethods,
                returnPolicy = returnPolicy,
                autoReplyGreeting = greeting,
                products = products
            )
            _snackbarMessage.value = if (res.isSuccess) {
                if (_localUiLanguage.value == "en") "Business catalog saved!" else "বিজনেস ক্যাটালগ সেভ হয়েছে!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save business catalog."
            }
        }
    }

    fun runQuickTransform(input: String, actionType: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _quickTransformResult.value = UiState.Loading
            try {
                val out = aiRepository.quickKeyboardAction(input, actionType)
                _quickTransformResult.value = UiState.Success(out)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _quickTransformResult.value = UiState.Error(e.localizedMessage ?: "Transform failed")
            }
        }
    }

    fun deleteAccountAndData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = firestoreRepository.deleteAllUserData()
            if (res.isSuccess) {
                try {
                    Firebase.auth.currentUser?.delete()
                } catch (_: Exception) {
                }
                onComplete()
            } else {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete user data."
            }
        }
    }
}
