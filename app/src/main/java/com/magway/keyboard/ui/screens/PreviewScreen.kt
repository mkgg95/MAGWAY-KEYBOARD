package com.magway.keyboard.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.magway.keyboard.MagwayKeyboardApp
import com.magway.keyboard.keyboard.ActivePanel
import com.magway.keyboard.keyboard.InputTarget
import com.magway.keyboard.keyboard.KeyboardController
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.keyboard.MagwayKeyboardView
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyboardLedMode
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.MagwaySlider
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.theme.StatusSuccess
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private fun formatCurrentTimeLabel(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

private data class ChatBubbleMessage(
    val id: Int,
    val text: String,
    val time: String,
    val isOutgoing: Boolean
)

@Composable
fun KeyboardPreviewScreen(
    activeTheme: KeyboardTheme,
    settings: KeyboardSettings,
    onHeightChange: (Float) -> Unit,
    onToggleNumberRow: (Boolean) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenAppearance: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val app = context.applicationContext as MagwayKeyboardApp
    val scope = rememberCoroutineScope()

    var previewTextValue by remember { mutableStateOf(TextFieldValue("")) }
    var showQuickTuning by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf(
            ChatBubbleMessage(
                id = 1,
                text = "မင်္ဂလာပါ",
                time = "9:41 AM",
                isOutgoing = false
            )
        )
    }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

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
                val trimmed = previewTextValue.text.trim()
                if (trimmed.isNotEmpty()) {
                    messages.add(
                        ChatBubbleMessage(
                            id = messages.size + 1,
                            text = trimmed,
                            time = formatCurrentTimeLabel(),
                            isOutgoing = true
                        )
                    )
                    previewTextValue = TextFieldValue("")
                } else {
                    commitText("\n")
                }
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

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        previewController.refreshVoiceCapability()
        if (granted) {
            previewController.startVoiceTyping()
        }
    }

    DisposableEffect(Unit) {
        onDispose { previewController.destroy() }
    }

    val uiState by previewController.uiState.collectAsStateWithLifecycle()
    val voiceState by previewController.voiceState.collectAsStateWithLifecycle()
    val voiceCapability by previewController.voiceCapability.collectAsStateWithLifecycle()
    val clipboardEntries by app.clipboardRepository.recentEntriesFlow.collectAsStateWithLifecycle(emptyList())
    val enabledLanguages = remember(settings.enabledLanguages) {
        settings.enabledLanguages.map { KeyboardLanguage.fromCode(it) }.distinct()
    }

    fun sendCurrentMessage() {
        val text = previewTextValue.text.trim()
        if (text.isNotEmpty()) {
            messages.add(
                ChatBubbleMessage(
                    id = messages.size + 1,
                    text = text,
                    time = formatCurrentTimeLabel(),
                    isOutgoing = true
                )
            )
            previewTextValue = TextFieldValue("")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Top Chat Playground Header (Dark frosted glass matching sample screenshot)
        Surface(
            color = Color(0xD910182B),
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(modifier = Modifier.size(40.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.secondary,
                                            MaterialTheme.colorScheme.primary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "T",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(StatusSuccess)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Thazin May",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (strings.isEnglish) "Keyboard Playground" else "ကီးဘုတ် စမ်းသပ်ခန်း",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onOpenAppearance,
                        modifier = Modifier.testTag("preview_appearance_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Keyboard Appearance",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showQuickTuning = !showQuickTuning },
                        modifier = Modifier.testTag("preview_quick_tune_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Quick Keyboard Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            }
        }

        // Expandable Quick Tuning & Language Strip when header Tune icon is tapped
        AnimatedVisibility(visible = showQuickTuning) {
            ProductSurfaceCard(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    enabledLanguages.forEach { lang ->
                        val isSelected = uiState.activeLanguage == lang
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF070C18))
                                .padding(bottom = 2.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                    } else {
                                        Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                    else Color(0xFF475569).copy(alpha = 0.48f),
                                    shape = CircleShape
                                )
                                .clickable { previewController.selectLanguage(lang) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${lang.flag} ${lang.nativeName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFFE2ECF9)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Height" else "ကီးဘုတ်အမြင့်",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF1A3658))
                                .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.45f), CircleShape)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${settings.keyboardHeightDp.roundToInt()} dp",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBAE6FD)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Number Row" else "ဂဏန်းတန်း",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Switch(
                            checked = settings.numberRowEnabled,
                            onCheckedChange = onToggleNumberRow
                        )
                    }
                }
                MagwaySlider(
                    value = settings.keyboardHeightDp.coerceIn(215f, 325f),
                    onValueChange = onHeightChange,
                    valueRange = 215f..325f,
                    compact = true
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KeyboardLedMode.entries.forEach { mode ->
                        val active = settings.ledMode.equals(mode.id, ignoreCase = true)
                        val colors = mode.previewColors.map { Color(it) }
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    width = if (active) 1.2.dp else 0.7.dp,
                                    color = if (active) (colors.firstOrNull() ?: MaterialTheme.colorScheme.primary)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { scope.launch { app.settingsRepository.setLedMode(mode.id) } }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (colors.size >= 2) Brush.linearGradient(colors)
                                        else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                                    )
                            )
                            Text(
                                text = mode.label(strings.isEnglish),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Chat Conversation Canvas
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (msg.isOutgoing) {
                        Text(
                            text = msg.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 6.dp, bottom = 4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .widthIn(max = 260.dp)
                                .shadow(2.dp, RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.secondary,
                                            MaterialTheme.colorScheme.primary
                                        )
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 260.dp)
                                .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = Color.Black.copy(alpha = 0.4f))
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF334361), Color(0xFF23304A))
                                    )
                                )
                                .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 11.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = Color(0xFFF4F7FF),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Text(
                            text = msg.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
                        )
                    }
                }
            }
        }

        // Composer Pill Bar: Emoji | Type a message... | Paperclip | Blue Send Circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF23314D), Color(0xFF172136))
                        )
                    )
                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.30f), CircleShape)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { previewController.togglePanel(ActivePanel.EMOJI) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Emoji",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (previewTextValue.text.isEmpty()) {
                        Text(
                            text = if (strings.isEnglish) "Type a message..." else "စာရိုက်ကြည့်ပါ...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    BasicTextField(
                        value = previewTextValue,
                        onValueChange = { previewTextValue = it },
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_text_field")
                    )
                }

                IconButton(
                    onClick = { previewController.togglePanel(ActivePanel.CLIPBOARD) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = "Clipboard & Tools",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = { sendCurrentMessage() },
                modifier = Modifier.testTag("chat_send_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(10.dp, CircleShape, ambientColor = Color(0xFF3B82F6).copy(alpha = 0.55f))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF60A5FA),
                                    Color(0xFF2563EB)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Docked Live MAGWAY Keyboard
        MagwayKeyboardView(
            theme = activeTheme,
            uiState = uiState,
            settings = settings,
            clipboardEntries = clipboardEntries,
            voiceState = voiceState,
            voiceCapability = voiceCapability,
            onKeyPressed = previewController::onKeyPressed,
            onBackspaceRepeat = previewController::handleBackspaceRepeat,
            onDeleteWordBackward = previewController::handleDeleteWordBackward,
            onSuggestionClick = previewController::commitSuggestion,
            onEmojiClick = previewController::commitEmoji,
            onToggleFavoriteEmoji = previewController::toggleFavoriteEmoji,
            onSelectLanguage = previewController::selectLanguage,
            onSpaceSwipeLanguage = previewController::cycleLanguage,
            onTogglePanel = previewController::togglePanel,
            onCursorLeft = previewController::onCursorLeft,
            onCursorRight = previewController::onCursorRight,
            onSelectAll = previewController::onSelectAll,
            onCopy = previewController::onCopy,
            onCut = previewController::onCut,
            onPasteSystem = previewController::onPasteFromSystem,
            onUndo = previewController::undoLastEdit,
            onRedo = previewController::redoLastEdit,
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
            onSpaceLongPress = previewController::showInputMethodPicker,
            onStartVoice = previewController::startVoiceTyping,
            onStopVoice = previewController::stopVoiceTyping,
            onCancelVoice = previewController::cancelVoiceTyping,
            onInsertVoiceText = previewController::insertVoiceText,
            onSelectVoiceLanguage = previewController::setVoiceLanguage,
            onRequestMicPermission = {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onOpenThemes = onOpenThemes,
            onOpenSettings = onOpenSettings,
            onSetOneHandedMode = { mode ->
                scope.launch { app.settingsRepository.setOneHandedMode(mode) }
            },
            onTranslateSourceChange = previewController::setTranslateSourceLang,
            onTranslateTargetChange = previewController::setTranslateTargetLang,
            onSwapTranslateLanguages = previewController::swapTranslateLanguages,
            onTranslateInputChange = previewController::setTranslateInput,
            onPullTextForTranslate = { previewController.pullTextForTranslate(autoRunIfNonEmpty = true) },
            onRunTranslate = { previewController.runTranslate() },
            onInsertTranslatedText = { previewController.insertTranslatedText(it) },
            onGlidePreview = previewController::previewGlidePath,
            onCommitGlide = previewController::commitGlidePath,
            onAdjustHeight = { h ->
                scope.launch { app.settingsRepository.setKeyboardHeightDp(h) }
            },
            onSelectLedMode = { modeId ->
                scope.launch { app.settingsRepository.setLedMode(modeId) }
            },
            applySystemNavPadding = false
        )
    }
}
