package com.magwaykeyboard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.magwaykeyboard.MagwayKeyboardApp
import com.magwaykeyboard.keyboard.InputTarget
import com.magwaykeyboard.keyboard.KeyboardController
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.keyboard.MagwayKeyboardView
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.components.HeroGlassSurface
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun KeyboardPreviewScreen(
    activeTheme: KeyboardTheme,
    settings: KeyboardSettings,
    onHeightChange: (Float) -> Unit,
    onToggleNumberRow: (Boolean) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as MagwayKeyboardApp
    val scope = rememberCoroutineScope()

    var previewTextValue by remember { mutableStateOf(TextFieldValue("မင်္ဂလာပါ မကွေးကီးဘုတ်")) }
    var useEmbeddedTestKeyboard by remember { mutableStateOf(true) }

    val textFieldTarget = remember {
        object : InputTarget {
            override fun getTextBeforeCursor(maxChars: Int): String {
                val end = previewTextValue.selection.start.coerceIn(0, previewTextValue.text.length)
                val start = (end - maxChars).coerceAtLeast(0)
                return previewTextValue.text.substring(start, end)
            }

            override fun getTextAfterCursor(maxChars: Int): String {
                val start = previewTextValue.selection.end.coerceIn(0, previewTextValue.text.length)
                val end = (start + maxChars).coerceAtMost(previewTextValue.text.length)
                return previewTextValue.text.substring(start, end)
            }

            override fun commitText(text: String) {
                val current = previewTextValue
                val start = current.selection.min.coerceIn(0, current.text.length)
                val end = current.selection.max.coerceIn(0, current.text.length)
                val updated = current.text.substring(0, start) + text + current.text.substring(end)
                val newCursor = start + text.length
                previewTextValue = TextFieldValue(updated, TextRange(newCursor))
            }

            override fun deleteSurrounding(beforeLength: Int, afterLength: Int) {
                val current = previewTextValue
                val start = current.selection.min.coerceIn(0, current.text.length)
                val end = current.selection.max.coerceIn(0, current.text.length)
                if (start != end) {
                    val updated = current.text.substring(0, start) + current.text.substring(end)
                    previewTextValue = TextFieldValue(updated, TextRange(start))
                } else {
                    val delStart = (start - beforeLength).coerceAtLeast(0)
                    val delEnd = (end + afterLength).coerceAtMost(current.text.length)
                    val updated = current.text.substring(0, delStart) + current.text.substring(delEnd)
                    previewTextValue = TextFieldValue(updated, TextRange(delStart))
                }
            }

            override fun performEnterAction(): Boolean {
                commitText("\n")
                return true
            }

            override fun moveCursorLeft() {
                val pos = (previewTextValue.selection.start - 1).coerceAtLeast(0)
                previewTextValue = previewTextValue.copy(selection = TextRange(pos))
            }

            override fun moveCursorRight() {
                val pos = (previewTextValue.selection.end + 1).coerceAtMost(previewTextValue.text.length)
                previewTextValue = previewTextValue.copy(selection = TextRange(pos))
            }

            override fun selectAll() {
                previewTextValue = previewTextValue.copy(selection = TextRange(0, previewTextValue.text.length))
            }

            override fun copy() {}
            override fun cut() {
                getSelectedText() ?: return
                deleteSurrounding(1, 0)
            }
            override fun paste() {}

            override fun getSelectedText(): String? {
                val s = previewTextValue.selection
                if (s.collapsed) return null
                return previewTextValue.text.substring(s.min, s.max)
            }
        }
    }

    val previewController = remember {
        KeyboardController(
            context = context,
            scope = scope,
            settingsRepository = app.settingsRepository,
            suggestionEngine = app.suggestionEngine,
            clipboardRepository = app.clipboardRepository,
            inputTarget = textFieldTarget
        )
    }

    DisposableEffect(Unit) {
        onDispose { }
    }

    val uiState by previewController.uiState.collectAsStateWithLifecycle()
    val clipboardEntries by app.clipboardRepository.recentEntriesFlow.collectAsStateWithLifecycle(emptyList())
    val enabledLanguages = remember(settings.enabledLanguages) {
        settings.enabledLanguages.map { KeyboardLanguage.fromCode(it) }.distinct()
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ကီးဘုတ် စမ်းသပ်ရန်",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        StatusBadge(
                            tone = StatusTone.SUCCESS,
                            text = "${uiState.activeLanguage.nativeName} • Unicode"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = previewTextValue,
                        onValueChange = { previewTextValue = it },
                        label = { Text("Unicode စမ်းသပ်အကွက်") },
                        trailingIcon = {
                            if (previewTextValue.text.isNotEmpty()) {
                                IconButton(onClick = { previewTextValue = TextFieldValue("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "စာသားရှင်းရန်")
                                }
                            }
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_text_field"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // Quick Multi-Language Switcher Bar
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "Active Language",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        enabledLanguages.forEach { lang ->
                            val isSelected = uiState.activeLanguage == lang
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                                    .clickable { previewController.selectLanguage(lang) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Quick Height / Number Row Adjustment + Unicode Codepoints Inspector
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    HeroGlassSurface(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Unicode Codepoints & Quick Tuning",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "${settings.keyboardHeightDp.roundToInt()}dp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val text = previewTextValue.text
                        val hexSummary = text.takeLast(10).map { ch ->
                            "U+${ch.code.toString(16).uppercase().padStart(4, '0')}"
                        }.joinToString(" ")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (hexSummary.isEmpty()) "Codepoints: —" else hexSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = settings.keyboardHeightDp.coerceIn(215f, 325f),
                            onValueChange = onHeightChange,
                            valueRange = 215f..325f
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "အပေါ်ဆုံး ဂဏန်းတန်း (Number Row)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = settings.numberRowEnabled,
                                onCheckedChange = onToggleNumberRow
                            )
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard(contentPadding = PaddingValues(12.dp)) {
                        Secondary3DButton(
                            onClick = { useEmbeddedTestKeyboard = !useEmbeddedTestKeyboard },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (useEmbeddedTestKeyboard) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (useEmbeddedTestKeyboard) "Embedded Test Keyboard ဝှက်ရန်" else "Embedded Test Keyboard ပြရန်")
                        }
                    }
                }
            }
        }

        if (useEmbeddedTestKeyboard) {
            MagwayKeyboardView(
                theme = activeTheme,
                uiState = uiState,
                settings = settings,
                clipboardEntries = clipboardEntries,
                onKeyPressed = previewController::onKeyPressed,
                onBackspaceRepeat = previewController::handleBackspaceRepeat,
                onSuggestionClick = previewController::commitSuggestion,
                onEmojiClick = previewController::commitEmoji,
                onSelectLanguage = previewController::selectLanguage,
                onTogglePanel = previewController::togglePanel,
                onCursorLeft = previewController::onCursorLeft,
                onCursorRight = previewController::onCursorRight,
                onSelectAll = previewController::onSelectAll,
                onCopy = previewController::onCopy,
                onCut = previewController::onCut,
                onPasteSystem = previewController::onPasteFromSystem,
                onPasteClipboardItem = previewController::pasteClipboardItem,
                onDeleteClipboardItem = { id ->
                    scope.launch { app.clipboardRepository.deleteEntry(id) }
                },
                onTogglePinClipboardItem = { id, pinned ->
                    scope.launch { app.clipboardRepository.togglePinned(id, pinned) }
                },
                onClearClipboard = {
                    scope.launch { app.clipboardRepository.clearAll() }
                },
                onEnableClipboard = {
                    scope.launch { app.settingsRepository.setClipboardHistoryEnabled(true) }
                },
                onToggleMyanmarDigits = previewController::toggleMyanmarDigits,
                onToggleFavoriteEmoji = previewController::toggleFavoriteEmoji,
                onSpaceLongPress = previewController::showInputMethodPicker,
                onOpenThemes = onOpenThemes,
                onOpenSettings = onOpenSettings,
                applySystemNavPadding = false
            )
        }
    }
}
