package com.example

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.data.AiRepository
import com.example.data.FirestoreRepository
import com.example.firebase.configureAppCheck
import com.example.model.AppTab
import com.example.model.SettingsSubPage
import com.example.ui.MultiLanguagePickerSheet
import com.example.ui.WorldLanguageCatalog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ReplyStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.AlapSathiTheme
import com.example.util.DeviceUtils
import com.example.viewmodel.AlapSathiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

data class SharedPayload(
    val text: String? = null,
    val imageUri: Uri? = null
)

class MainActivity : ComponentActivity() {

    private var pendingShareState by mutableStateOf<SharedPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        extractIncomingShare(intent)

        setContent {
            AlapSathiRoot(
                pendingShare = pendingShareState,
                onShareConsumed = { pendingShareState = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractIncomingShare(intent)
    }

    private fun extractIncomingShare(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type ?: return
        if (type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                pendingShareState = SharedPayload(text = sharedText)
            }
        } else if (type.startsWith("image/")) {
            val imageUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            if (imageUri != null) {
                pendingShareState = SharedPayload(imageUri = imageUri)
            }
        }
    }
}

@Composable
fun AlapSathiRoot(
    pendingShare: SharedPayload?,
    onShareConsumed: () -> Unit,
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AlapSathiTheme {
            Surface(modifier = Modifier.fillMaxSize()) {
                AuthScreen(onAuthSuccess = {})
            }
        }
    } else {
        key(user.uid) {
            AuthenticatedAppContent(
                currentUserId = user.uid,
                pendingShare = pendingShare,
                onShareConsumed = onShareConsumed
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedAppContent(
    currentUserId: String,
    pendingShare: SharedPayload?,
    onShareConsumed: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: AlapSathiViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AlapSathiViewModel(
                    appContext = app.applicationContext,
                    firestoreRepository = FirestoreRepository(db),
                    aiRepository = AiRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val settingsSubPage by viewModel.settingsSubPage.collectAsStateWithLifecycle()
    val uiLang by viewModel.localUiLanguage.collectAsStateWithLifecycle()
    val worldLangCode by viewModel.worldLanguageCode.collectAsStateWithLifecycle()
    val strings by viewModel.translatedStrings.collectAsStateWithLifecycle()
    val themeMode by viewModel.localThemeMode.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showLanguageSheet by remember { mutableStateOf(false) }
    val activeWorldLanguage = remember(worldLangCode) {
        WorldLanguageCatalog.findByCode(worldLangCode)
    }

    if (showLanguageSheet) {
        MultiLanguagePickerSheet(
            selectedCode = worldLangCode,
            onSelect = { chosen ->
                viewModel.setWorldLanguage(chosen.code)
            },
            onDismiss = { showLanguageSheet = false }
        )
    }

    LaunchedEffect(pendingShare) {
        if (pendingShare != null) {
            val bmp = pendingShare.imageUri?.let { DeviceUtils.decodeBitmapFromUri(context, it) }
            viewModel.handleExternalShare(pendingShare.text, pendingShare.imageUri, bmp)
            onShareConsumed()
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val isInsideSettingsSubPage = activeTab == AppTab.SETTINGS && settingsSubPage != SettingsSubPage.MAIN

    // Return to primary Home tab on back press from secondary top-level tabs
    BackHandler(enabled = activeTab != AppTab.HOME && !isInsideSettingsSubPage) {
        viewModel.selectTab(AppTab.HOME)
    }

    AlapSathiTheme(themeMode = themeMode) {
        val navItems = listOf(
            NavItem(AppTab.HOME, strings.tabHome, Icons.Rounded.Home, Icons.Outlined.Home),
            NavItem(AppTab.MODES, strings.tabModes, Icons.Rounded.GridView, Icons.Outlined.GridView),
            NavItem(AppTab.SAVED, strings.tabSaved, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
            NavItem(AppTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )

        val density = LocalDensity.current
        var useRail by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    val widthDp = with(density) { size.width.toDp() }
                    useRail = widthDp >= 600.dp
                }
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (!isInsideSettingsSubPage) {
                        Column {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = strings.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                actions = {
                                    TextButton(
                                        onClick = { showLanguageSheet = true },
                                        modifier = Modifier.testTag("header_lang_toggle")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = "Choose world language",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = activeWorldLanguage.code.uppercase(java.util.Locale.ROOT),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    titleContentColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                navItems.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${item.tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                navItems.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("rail_${item.tab.route}")
                                    )
                                }
                            }
                        }
                    }

                    when (activeTab) {
                        AppTab.HOME -> ReplyStudioScreen(
                            viewModel = viewModel,
                            strings = strings,
                            uiLang = uiLang,
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.MODES -> ToolsScreen(
                            viewModel = viewModel,
                            strings = strings,
                            uiLang = uiLang,
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.SAVED -> VaultScreen(
                            viewModel = viewModel,
                            strings = strings,
                            uiLang = uiLang,
                            modifier = Modifier.weight(1f)
                        )
                        AppTab.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            strings = strings,
                            uiLang = uiLang,
                            themeMode = themeMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
