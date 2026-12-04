package com.example.ui

import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

data class WorldLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String
)

object WorldLanguageCatalog {

    val popularCodes: List<String> = listOf(
        "bn", "en", "ar", "hi", "es", "fr", "zh", "ms", "id", "ur", "pt", "de", "ja", "ko", "tr", "ru"
    )

    val allLanguages: List<WorldLanguage> by lazy {
        val seenNames = HashSet<String>()
        val list = mutableListOf<WorldLanguage>()

        for (rawCode in Locale.getISOLanguages()) {
            val code = normalizeIsoCode(rawCode)
            val locale = Locale.Builder().setLanguage(code).build()
            val enName = locale.getDisplayLanguage(Locale.ENGLISH)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ENGLISH) else it.toString() }
                .trim()
            if (enName.isBlank() || enName.equals(code, ignoreCase = true)) continue
            if (!seenNames.add(enName.lowercase(Locale.ROOT))) continue

            val nativeRaw = locale.getDisplayLanguage(locale).trim()
            val nativeName = nativeRaw
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
                .ifBlank { enName }

            list.add(
                WorldLanguage(
                    code = code,
                    englishName = enName,
                    nativeName = nativeName
                )
            )
        }

        // Ensure Bangla / Bengali & English are always crisp and clearly labeled
        val hasBn = list.any { it.code == "bn" }
        if (!hasBn) {
            list.add(WorldLanguage("bn", "Bengali", "বাংলা"))
        }
        val hasEn = list.any { it.code == "en" }
        if (!hasEn) {
            list.add(WorldLanguage("en", "English", "English"))
        }

        list.sortedBy { it.englishName.lowercase(Locale.ROOT) }
    }

    val popularLanguages: List<WorldLanguage> by lazy {
        val byCode = allLanguages.associateBy { it.code }
        popularCodes.mapNotNull { byCode[it] }
    }

    private fun normalizeIsoCode(raw: String): String = when (raw) {
        "in" -> "id" // Indonesian
        "iw" -> "he" // Hebrew
        "ji" -> "yi" // Yiddish
        else -> raw
    }

    fun findByCode(code: String): WorldLanguage {
        val normalized = normalizeIsoCode(code.lowercase(Locale.ROOT))
        return allLanguages.firstOrNull { it.code == normalized }
            ?: WorldLanguage("en", "English", "English")
    }
}

object MlpPreferences {
    private const val PREFS_NAME = "alap_sathi_mlp_prefs"
    private const val KEY_WORLD_LANG = "selected_world_lang_code"
    private const val KEY_UI_CACHE_PREFIX = "ui_strings_v1_"

    fun getSelectedLanguageCode(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_WORLD_LANG, "bn") ?: "bn"
    }

    fun setSelectedLanguageCode(context: Context, code: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_WORLD_LANG, code).apply()
    }

    fun getCachedStringsJson(context: Context, code: String): String? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("$KEY_UI_CACHE_PREFIX$code", null)
    }

    fun saveCachedStringsJson(context: Context, code: String, json: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("$KEY_UI_CACHE_PREFIX$code", json).apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiLanguagePickerSheet(
    selectedCode: String,
    onSelect: (WorldLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val allLangs = remember { WorldLanguageCatalog.allLanguages }
    val popularLangs = remember { WorldLanguageCatalog.popularLanguages }

    val filteredLangs = remember(searchQuery, allLangs) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allLangs
        } else {
            allLangs.filter { lang ->
                lang.englishName.contains(q, ignoreCase = true) ||
                    lang.nativeName.contains(q, ignoreCase = true) ||
                    lang.code.equals(q, ignoreCase = true)
            }
        }
    }

    val groupedByLetter = remember(filteredLangs) {
        filteredLangs.groupBy { lang ->
            lang.englishName.firstOrNull()?.uppercaseChar() ?: '#'
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column {
                        Text(
                            text = if (selectedCode == "bn") "মাল্টি-ল্যাঙ্গুয়েজ প্রোগ্রাম (MLP)" else "Multi-Language Program (MLP)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedCode == "bn") {
                                "বিশ্বের সব ভাষা A থেকে Z (${allLangs.size}টি ভাষা)"
                            } else {
                                "Every language in the world A–Z (${allLangs.size} languages)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close language picker"
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (selectedCode == "bn") "যেকোনো ভাষা খুঁজুন (A–Z)..." else "Search any language (A–Z)..."
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedContainerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mlp_search_input")
            )

            // Popular Quick Chips when not searching
            if (searchQuery.isBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (selectedCode == "bn") "জনপ্রিয় ভাষাসমূহ" else "POPULAR LANGUAGES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        popularLangs.forEach { lang ->
                            val isSelected = lang.code == selectedCode
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSelect(lang)
                                    onDismiss()
                                },
                                label = { Text(lang.nativeName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Full A-Z Directory
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("mlp_language_list"),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groupedByLetter.forEach { (letter, langsInLetter) ->
                    item(key = "header_$letter") {
                        Text(
                            text = letter.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }
                    items(langsInLetter, key = { it.code }) { lang ->
                        val isSelected = lang.code == selectedCode
                        Surface(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelect(lang)
                                    onDismiss()
                                }
                                .testTag("mlp_lang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = lang.code.uppercase(Locale.ROOT),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = lang.englishName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (!lang.nativeName.equals(lang.englishName, ignoreCase = true)) {
                                            Text(
                                                text = lang.nativeName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
