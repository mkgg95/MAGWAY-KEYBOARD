package com.magway.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CopyAll
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.magway.keyboard.theme.BackgroundAdjustments
import com.magway.keyboard.theme.BuiltInSticker
import com.magway.keyboard.theme.BuiltInStickerArt
import com.magway.keyboard.theme.DecorationLayer
import com.magway.keyboard.theme.KeyDesignOverride
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeBackdropStyle
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemeDecoration
import com.magway.keyboard.theme.ThemeEditorHistory
import com.magway.keyboard.theme.ThemeFontWeight
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.InteractiveKeyboardPreview
import com.magway.keyboard.ui.components.MagwaySlider
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.theme.NotoMyanmarFontFamily
import java.util.Locale
import kotlin.math.roundToInt

private enum class EditorTab(val labelEn: String, val labelMy: String, val icon: ImageVector) {
    BACKGROUND("Background", "နောက်ခံ", Icons.Rounded.Image),
    KEYS("Keys", "ခလုတ်", Icons.Rounded.Keyboard),
    DECOR("Decor", "အလှဆင်", Icons.Rounded.AutoAwesome),
    FONT("Font", "ဖောင့်", Icons.Rounded.FormatSize);

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy
}

private data class KeyTargetOption(val id: String, val labelEn: String, val labelMy: String)

private val keyTargetOptions = listOf(
    KeyTargetOption("ALL", "All Keys", "အားလုံး"),
    KeyTargetOption("LETTERS", "Letters", "စာလုံး"),
    KeyTargetOption("SPACE", "Spacebar", "Spacebar"),
    KeyTargetOption("ENTER", "Enter", "Enter"),
    KeyTargetOption("SHIFT", "Shift", "Shift"),
    KeyTargetOption("BACKSPACE", "Delete", "ဖျက်ခလုတ်"),
    KeyTargetOption("MODE", "?၁၂၃", "?၁၂၃"),
    KeyTargetOption("GLOBE", "Globe", "ဘာသာ")
)

private val builtinBackdropChoices = listOf(
    null to ("None" to "မရှိ"),
    "img_theme_japanese_ocean_1797855814993" to ("Ocean" to "ပင်လယ်"),
    "img_theme_pink_cute_1797855811102" to ("Pink Plush" to "ပန်းနု"),
    "img_theme_kuromi_inspired_1797855814452" to ("Midnight" to "ခရမ်းနက်"),
    "img_theme_pink_3d_1797855814873" to ("Pink Silk" to "ပန်း 3D")
)

@Composable
fun AdvancedThemeEditorStudio(
    initialTheme: KeyboardTheme,
    onImportPhoto: (Uri, (String?) -> Unit) -> Unit,
    onImportSticker: (Uri, (String?) -> Unit) -> Unit,
    onImportKeyImage: (Uri, (String?) -> Unit) -> Unit,
    onSaveOnly: (KeyboardTheme, (KeyboardTheme) -> Unit) -> Unit,
    onSaveAndApply: (KeyboardTheme) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isEn = strings.isEnglish

    val defaultDraft = remember(initialTheme.id) {
        if (initialTheme.isBuiltIn) {
            initialTheme.copy(
                id = "",
                isBuiltIn = false,
                name = "My ${initialTheme.name}",
                nameMy = "ကိုယ်ပိုင် ${initialTheme.nameMy}",
                category = ThemeCategory.CUSTOM
            )
        } else {
            initialTheme.copy(category = ThemeCategory.CUSTOM)
        }
    }

    val history = remember(initialTheme.id) { ThemeEditorHistory(defaultDraft) }
    var draft by remember(initialTheme.id) { mutableStateOf(defaultDraft) }
    var historyTick by remember { mutableStateOf(0) }
    var activeTab by remember { mutableStateOf(EditorTab.BACKGROUND) }
    var selectedKeyTarget by remember { mutableStateOf("ALL") }
    var selectedDecorationId by remember { mutableStateOf<String?>(defaultDraft.decorations.firstOrNull()?.id) }
    var panBgMode by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var saveAsName by remember { mutableStateOf("") }

    fun commitDraft(next: KeyboardTheme, pushHistory: Boolean = true) {
        draft = next
        if (pushHistory) {
            history.push(next)
            historyTick++
        }
    }

    val bgPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhoto(uri) { savedPath ->
                if (savedPath != null) {
                    commitDraft(draft.copy(backgroundPhotoPath = savedPath, backgroundDrawableName = null))
                    statusMessage = if (isEn) "Background photo added" else "နောက်ခံပုံ ထည့်ပြီးပါပြီ"
                }
            }
        }
    }

    val stickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportSticker(uri) { savedPath ->
                if (savedPath != null) {
                    val maxZ = (draft.decorations.maxOfOrNull { it.zOrder } ?: 0) + 1
                    val newDec = ThemeDecoration(
                        imagePath = savedPath,
                        layer = DecorationLayer.OVER_KEYS,
                        xNorm = 0.5f,
                        yNorm = 0.5f,
                        scale = 1.0f,
                        opacity = 0.95f,
                        zOrder = maxZ
                    )
                    commitDraft(draft.copy(decorations = draft.decorations + newDec))
                    selectedDecorationId = newDec.id
                    activeTab = EditorTab.DECOR
                    statusMessage = if (isEn) "Sticker added — drag it on preview" else "Sticker ထည့်ပြီး — Preview ပေါ်ဆွဲရွှေ့နိုင်ပါသည်"
                }
            }
        }
    }

    val keyImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportKeyImage(uri) { savedPath ->
                if (savedPath != null) {
                    if (selectedKeyTarget == "ALL") {
                        commitDraft(draft.copy(keyBackgroundImagePath = savedPath))
                    } else {
                        val current = draft.perKeyOverrides[selectedKeyTarget] ?: KeyDesignOverride()
                        val updatedMap = draft.perKeyOverrides.toMutableMap()
                        updatedMap[selectedKeyTarget] = current.copy(backgroundImagePath = savedPath)
                        commitDraft(draft.copy(perKeyOverrides = updatedMap))
                    }
                    statusMessage = if (isEn) "Key image updated" else "ခလုတ်ပုံ ပြောင်းပြီးပါပြီ"
                }
            }
        }
    }

    // Touch historyTick so undo/redo button enabled state always recomputes cleanly
    val canUndo = historyTick >= 0 && history.canUndo
    val canRedo = historyTick >= 0 && history.canRedo

    val bgPalette = listOf(
        0xFF1F2D3A, 0xFF0B1220, 0xFF19191E, 0xFF000000, 0xFF3A0A12,
        0xFF0A261E, 0xFF3B1F26, 0xFFFADAE6, 0xFFFFE5EE, 0xFFF1F5F9
    )
    val keyPalette = listOf(
        0xFF334A5E, 0xFF47474F, 0xFF1E2D4A, 0xFF121418, 0xFF52121D,
        0xFF6684F0, 0xFFEC5B8E, 0xFFF797B8, 0xFFFFFAF7, 0xFFFFFFFF
    )
    val borderPalette = listOf(
        0x44FFFFFFL, 0xFF6B3A47L, 0xFF3B526BL, 0xCCF4A8C2L, 0xAAFBBF24L, 0xFF38BDF8L, 0xFF000000L
    )
    val textPalette = listOf(
        0xFFFFFFFFL, 0xFFFFF8ECL, 0xFFF8F4FFL, 0xFF0F172AL, 0xFF542333L, 0xFF7A3550L, 0xFFFEF3C7L
    )

    Column(modifier = modifier.fillMaxSize()) {
        // 1. Top Studio Header with Undo / Redo / Reset
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "Theme Studio" else "Theme ဖန်တီးရန်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = draft.name.ifBlank { "Custom Theme" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        draft = history.undo()
                        historyTick++
                    },
                    enabled = canUndo,
                    modifier = Modifier.testTag("editor_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                }
                IconButton(
                    onClick = {
                        draft = history.redo()
                        historyTick++
                    },
                    enabled = canRedo,
                    modifier = Modifier.testTag("editor_redo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                }
                IconButton(
                    onClick = {
                        draft = history.reset()
                        selectedDecorationId = draft.decorations.firstOrNull()?.id
                        historyTick++
                        statusMessage = if (isEn) "Reset to starting theme" else "မူလပုံစံသို့ ပြန်ပြင်ပြီးပါပြီ"
                    },
                    modifier = Modifier.testTag("editor_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset")
                }
            }
        }

        // 2. Scrollable Live Preview + Tab Controls
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Preview Card (always visible at top of scroll area)
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProductSurfaceCard(contentPadding = PaddingValues(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    activeTab == EditorTab.DECOR ->
                                        if (isEn) "Drag stickers directly on keyboard" else "Sticker များကို လက်ဖြင့် ဆွဲရွှေ့ပါ"
                                    activeTab == EditorTab.BACKGROUND && panBgMode ->
                                        if (isEn) "Drag to move background photo" else "နောက်ခံပုံကို လက်ဖြင့် ဆွဲရွှေ့ပါ"
                                    else ->
                                        if (isEn) "Live Preview" else "တိုက်ရိုက် အစမ်းကြည့်"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (activeTab == EditorTab.BACKGROUND && (draft.backgroundPhotoPath != null || draft.backgroundDrawableName != null)) {
                                StudioMiniChip(
                                    label = if (panBgMode) (if (isEn) "Moving BG" else "ရွှေ့နေ") else (if (isEn) "Drag BG" else "ပုံရွှေ့"),
                                    selected = panBgMode,
                                    icon = Icons.Rounded.OpenWith,
                                    onClick = { panBgMode = !panBgMode }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        InteractiveKeyboardPreview(
                            theme = draft,
                            editableDecorations = activeTab == EditorTab.DECOR,
                            selectedDecorationId = selectedDecorationId,
                            onSelectDecoration = { id -> selectedDecorationId = id },
                            onMoveDecoration = { id, x, y ->
                                val updated = draft.decorations.map { dec ->
                                    if (dec.id == id) dec.copy(xNorm = x, yNorm = y).normalized() else dec
                                }
                                commitDraft(draft.copy(decorations = updated), pushHistory = false)
                            },
                            panBackgroundMode = activeTab == EditorTab.BACKGROUND && panBgMode,
                            onPanBackground = { dx, dy ->
                                val adj = draft.backgroundAdjustments
                                commitDraft(
                                    draft.copy(
                                        backgroundAdjustments = adj.copy(
                                            offsetX = (adj.offsetX + dx).coerceIn(-1f, 1f),
                                            offsetY = (adj.offsetY + dy).coerceIn(-1f, 1f)
                                        )
                                    ),
                                    pushHistory = false
                                )
                            }
                        )
                    }

                    if (statusMessage != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = statusMessage!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isEn) "OK" else "သိပြီ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable { statusMessage = null }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // 4-Tab Bar (Tactile 3D Pill Switcher)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EditorTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                RoundedCornerShape(15.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable {
                                        activeTab = tab
                                        if (tab != EditorTab.BACKGROUND) panBgMode = false
                                    }
                                    .padding(horizontal = 4.dp, vertical = 8.dp)
                                    .testTag("editor_tab_${tab.name.lowercase()}"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label(isEn),
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = tab.label(isEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    fontFamily = NotoMyanmarFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Active Tab Content
            item {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        EditorTab.BACKGROUND -> BackgroundEditorPanel(
                            draft = draft,
                            isEn = isEn,
                            bgPalette = bgPalette,
                            onPickPhoto = {
                                bgPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onUpdate = { commitDraft(it) },
                            onUpdateLive = { commitDraft(it, pushHistory = false) }
                        )

                        EditorTab.KEYS -> KeyDesignEditorPanel(
                            draft = draft,
                            selectedTarget = selectedKeyTarget,
                            onSelectTarget = { selectedKeyTarget = it },
                            isEn = isEn,
                            keyPalette = keyPalette,
                            borderPalette = borderPalette,
                            textPalette = textPalette,
                            onPickKeyImage = {
                                keyImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onUpdate = { commitDraft(it) },
                            onUpdateLive = { commitDraft(it, pushHistory = false) }
                        )

                        EditorTab.DECOR -> DecorationEditorPanel(
                            draft = draft,
                            selectedDecorationId = selectedDecorationId,
                            onSelectDecoration = { selectedDecorationId = it },
                            isEn = isEn,
                            onPickStickerPhoto = {
                                stickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onUpdate = { commitDraft(it) },
                            onUpdateLive = { commitDraft(it, pushHistory = false) }
                        )

                        EditorTab.FONT -> FontEditorPanel(
                            draft = draft,
                            isEn = isEn,
                            textPalette = textPalette,
                            outlinePalette = borderPalette,
                            onUpdate = { commitDraft(it) },
                            onUpdateLive = { commitDraft(it, pushHistory = false) }
                        )
                    }
                }
            }
        }

        // 3. Bottom Action Bar: Save | Save As | Apply
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Secondary3DButton(
                    onClick = {
                        onSaveOnly(draft) { saved ->
                            draft = saved
                            statusMessage = if (isEn) "Saved to My Themes" else "ကိုယ်ပိုင် Theme ထဲသိမ်းပြီးပါပြီ"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isEn) "Save" else "သိမ်းမည်", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        saveAsName = "${draft.name.ifBlank { "Custom Theme" }} 2"
                        showSaveAsDialog = true
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("editor_save_as_button"),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Icon(Icons.Rounded.CopyAll, contentDescription = "Save As New", modifier = Modifier.size(18.dp))
                }
                Primary3DButton(
                    onClick = { onSaveAndApply(draft) },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("editor_apply_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isEn) "Apply" else "သုံးမည်", maxLines = 1)
                }
            }
        }
    }

    if (showSaveAsDialog) {
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false },
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
            title = { Text(if (isEn) "Save As New Theme" else "Theme အသစ်အဖြစ် သိမ်းရန်") },
            text = {
                OutlinedTextField(
                    value = saveAsName,
                    onValueChange = { saveAsName = it },
                    label = { Text(if (isEn) "Theme Name" else "Theme အမည်") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = saveAsName.trim().ifBlank { "Custom Theme" }
                        val newCopy = draft.copy(
                            id = "",
                            isBuiltIn = false,
                            name = trimmed,
                            nameMy = trimmed,
                            category = ThemeCategory.CUSTOM
                        )
                        showSaveAsDialog = false
                        onSaveOnly(newCopy) { saved ->
                            draft = saved
                            statusMessage = if (isEn) "Saved new theme: $trimmed" else "Theme အသစ် သိမ်းပြီး: $trimmed"
                        }
                    }
                ) {
                    Text(if (isEn) "Save New" else "အသစ်သိမ်း")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false }) {
                    Text(if (isEn) "Cancel" else "မလုပ်တော့")
                }
            }
        )
    }
}

@Composable
private fun BackgroundEditorPanel(
    draft: KeyboardTheme,
    isEn: Boolean,
    bgPalette: List<Long>,
    onPickPhoto: () -> Unit,
    onUpdate: (KeyboardTheme) -> Unit,
    onUpdateLive: (KeyboardTheme) -> Unit
) {
    val adj = draft.backgroundAdjustments
    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
        Text(
            text = if (isEn) "Background Photo & Artwork" else "နောက်ခံပုံနှင့် ဒီဇိုင်း",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Primary3DButton(
                onClick = onPickPhoto,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isEn) "Pick Photo" else "ပုံရွေးမည်", maxLines = 1)
            }
            if (draft.backgroundPhotoPath != null || draft.backgroundDrawableName != null) {
                Secondary3DButton(
                    onClick = {
                        onUpdate(
                            draft.copy(
                                backgroundPhotoPath = null,
                                backgroundDrawableName = null,
                                backgroundAdjustments = BackgroundAdjustments()
                            )
                        )
                    },
                    modifier = Modifier.weight(0.8f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEn) "Remove" else "ဖယ်ရှား", maxLines = 1)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isEn) "Featured Artwork" else "အထူးနောက်ခံပုံများ",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            builtinBackdropChoices.forEach { (resName, labelPair) ->
                StudioMiniChip(
                    label = if (isEn) labelPair.first else labelPair.second,
                    selected = draft.backgroundPhotoPath == null && draft.backgroundDrawableName == resName,
                    onClick = {
                        onUpdate(draft.copy(backgroundPhotoPath = null, backgroundDrawableName = resName))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Crop, Move & Rotate" else "ချုံ့ချဲ့၊ ရွှေ့၊ လှည့်",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = {
                onUpdate(draft.copy(backgroundAdjustments = BackgroundAdjustments(), backgroundBlurDp = 0f, backgroundDimAlpha = 0.15f))
            }) {
                Text(if (isEn) "Reset Photo" else "ပုံပြန်ချိန်")
            }
        }
        StudioSliderRow(if (isEn) "Zoom" else "အကြီးအသေး", adj.zoom, 1.0f..3.0f, "${(adj.zoom * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(zoom = it)))
        }
        StudioSliderRow(if (isEn) "Move X" else "ဘေးရွှေ့ (X)", adj.offsetX, -1f..1f, "${(adj.offsetX * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(offsetX = it)))
        }
        StudioSliderRow(if (isEn) "Move Y" else "အပေါ်အောက် (Y)", adj.offsetY, -1f..1f, "${(adj.offsetY * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(offsetY = it)))
        }
        StudioSliderRow(if (isEn) "Rotate" else "လှည့်ရန်", adj.rotationDeg, -180f..180f, "${adj.rotationDeg.roundToInt()}°") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(rotationDeg = it)))
        }
        StudioSliderRow(if (isEn) "Blur" else "မှုန်ဝါးမှု", draft.backgroundBlurDp, 0f..20f, "${draft.backgroundBlurDp.roundToInt()}dp") {
            onUpdateLive(draft.copy(backgroundBlurDp = it))
        }
        StudioSliderRow(if (isEn) "Dim Overlay" else "အမှောင်အလွှာ", draft.backgroundDimAlpha, 0f..0.85f, "${(draft.backgroundDimAlpha * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundDimAlpha = it))
        }
        StudioSliderRow(if (isEn) "Brightness" else "အလင်းအမှောင်", adj.brightness, -0.5f..0.5f, "${(adj.brightness * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(brightness = it)))
        }
        StudioSliderRow(if (isEn) "Contrast" else "Contrast", adj.contrast, 0.5f..1.8f, "${(adj.contrast * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(contrast = it)))
        }
        StudioSliderRow(if (isEn) "Saturation" else "အရောင်စိုပြေ", adj.saturation, 0f..2.0f, "${(adj.saturation * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundAdjustments = adj.copy(saturation = it)))
        }
        StudioSliderRow(if (isEn) "Opacity" else "အလင်းပေါက်", draft.backgroundOpacity, 0.25f..1f, "${(draft.backgroundOpacity * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(backgroundOpacity = it))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isEn) "Crop to Fill" else "အပြည့်ဖြတ်ညှိ (Crop)", style = MaterialTheme.typography.bodySmall)
            Switch(checked = draft.backgroundCropCenter, onCheckedChange = { onUpdate(draft.copy(backgroundCropCenter = it)) })
        }

        Spacer(modifier = Modifier.height(8.dp))
        StudioColorRow(if (isEn) "Primary Background Color" else "နောက်ခံအရောင် ၁", bgPalette, draft.backgroundColor) {
            onUpdate(draft.copy(backgroundColor = it))
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioColorRow(if (isEn) "Secondary Gradient Color" else "နောက်ခံအရောင် ၂", bgPalette, draft.backgroundSecondaryColor) {
            onUpdate(draft.copy(backgroundSecondaryColor = it))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(if (isEn) "Backdrop Effect" else "နောက်ခံ Effect", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ThemeBackdropStyle.entries.forEach { style ->
                StudioMiniChip(
                    label = style.label(isEn),
                    selected = draft.backdropStyle == style,
                    onClick = { onUpdate(draft.copy(backdropStyle = style)) }
                )
            }
        }
    }
}

@Composable
private fun KeyDesignEditorPanel(
    draft: KeyboardTheme,
    selectedTarget: String,
    onSelectTarget: (String) -> Unit,
    isEn: Boolean,
    keyPalette: List<Long>,
    borderPalette: List<Long>,
    textPalette: List<Long>,
    onPickKeyImage: () -> Unit,
    onUpdate: (KeyboardTheme) -> Unit,
    onUpdateLive: (KeyboardTheme) -> Unit
) {
    val isAll = selectedTarget == "ALL"
    val currentOv = if (isAll) KeyDesignOverride() else (draft.perKeyOverrides[selectedTarget] ?: KeyDesignOverride())

    fun updateOverride(pushHistory: Boolean = true, transform: (KeyDesignOverride) -> KeyDesignOverride) {
        val next = transform(currentOv)
        val map = draft.perKeyOverrides.toMutableMap()
        if (next.isEmpty()) map.remove(selectedTarget) else map[selectedTarget] = next
        val updated = draft.copy(perKeyOverrides = map)
        if (pushHistory) onUpdate(updated) else onUpdateLive(updated)
    }

    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Apply To" else "ပြင်ဆင်မည့် ခလုတ်",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (!isAll && draft.perKeyOverrides.containsKey(selectedTarget)) {
                TextButton(onClick = {
                    val map = draft.perKeyOverrides.toMutableMap().apply { remove(selectedTarget) }
                    onUpdate(draft.copy(perKeyOverrides = map))
                }) {
                    Text(if (isEn) "Reset Key" else "မူလပြန်")
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            keyTargetOptions.forEach { target ->
                val hasCustom = target.id != "ALL" && draft.perKeyOverrides.containsKey(target.id)
                StudioMiniChip(
                    label = (if (isEn) target.labelEn else target.labelMy) + if (hasCustom) " •" else "",
                    selected = selectedTarget == target.id,
                    onClick = { onSelectTarget(target.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        StudioColorRow(
            label = if (isEn) "Key Color (Primary)" else "ခလုတ်အရောင် ၁",
            palette = keyPalette,
            selected = if (isAll) draft.keyColor else (currentOv.backgroundColor ?: draft.keyColor)
        ) { c ->
            if (isAll) onUpdate(draft.copy(keyColor = c)) else updateOverride { it.copy(backgroundColor = c) }
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioColorRow(
            label = if (isEn) "Key Gradient (Secondary)" else "ခလုတ် Gradient အရောင် ၂",
            palette = keyPalette,
            selected = if (isAll) draft.keySecondaryColor else (currentOv.secondaryColor ?: draft.keySecondaryColor)
        ) { c ->
            if (isAll) onUpdate(draft.copy(keySecondaryColor = c)) else updateOverride { it.copy(secondaryColor = c) }
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioColorRow(
            label = if (isEn) "Key Border Color" else "ခလုတ်ဘောင်အရောင်",
            palette = borderPalette,
            selected = if (isAll) draft.keyBorderColor else (currentOv.borderColor ?: draft.keyBorderColor)
        ) { c ->
            if (isAll) onUpdate(draft.copy(keyBorderColor = c)) else updateOverride { it.copy(borderColor = c) }
        }
        if (!isAll) {
            Spacer(modifier = Modifier.height(6.dp))
            StudioColorRow(
                label = if (isEn) "Key Label Color" else "စာလုံးအရောင်",
                palette = textPalette,
                selected = currentOv.textColor ?: draft.keyTextColor
            ) { c -> updateOverride { it.copy(textColor = c) } }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Secondary3DButton(
                onClick = onPickKeyImage,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isEn) "Key Image" else "ခလုတ်ပုံထည့်", maxLines = 1)
            }
            val hasImg = if (isAll) !draft.keyBackgroundImagePath.isNullOrBlank() else !currentOv.backgroundImagePath.isNullOrBlank()
            if (hasImg) {
                Secondary3DButton(
                    onClick = {
                        if (isAll) onUpdate(draft.copy(keyBackgroundImagePath = null))
                        else updateOverride { it.copy(backgroundImagePath = null) }
                    },
                    modifier = Modifier.weight(0.75f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEn) "Clear" else "ဖယ်ရှား", maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))

        if (isAll) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isEn) "Blend Background Through Keys" else "နောက်ခံပုံကို ခလုတ်ထဲဖောက်ပြ", style = MaterialTheme.typography.bodySmall)
                Switch(checked = draft.keyBgBlendMode, onCheckedChange = { onUpdate(draft.copy(keyBgBlendMode = it)) })
            }
            StudioSliderRow(if (isEn) "Corner Radius" else "ထောင့်ဝိုင်း", draft.cornerRadiusDp, 4f..22f, "${draft.cornerRadiusDp.roundToInt()}dp") {
                onUpdateLive(draft.copy(cornerRadiusDp = it))
            }
            StudioSliderRow(if (isEn) "Border Thickness" else "ဘောင်အထူ", draft.keyBorderWidthDp, 0.4f..2.6f, String.format(Locale.US, "%.1fdp", draft.keyBorderWidthDp)) {
                onUpdateLive(draft.copy(keyBorderWidthDp = it))
            }
            StudioSliderRow(if (isEn) "Key Width Scale" else "ခလုတ်အကျယ်", draft.keyWidthScale, 0.85f..1.05f, "${(draft.keyWidthScale * 100).roundToInt()}%") {
                onUpdateLive(draft.copy(keyWidthScale = it))
            }
            StudioSliderRow(if (isEn) "Key Height Scale" else "ခလုတ်အမြင့်", draft.keyHeightScale, 0.82f..1.05f, "${(draft.keyHeightScale * 100).roundToInt()}%") {
                onUpdateLive(draft.copy(keyHeightScale = it))
            }
            StudioSliderRow(if (isEn) "Key Spacing" else "ခလုတ်အကွာအဝေး", draft.keySpacingDp, 2f..8f, String.format(Locale.US, "%.1fdp", draft.keySpacingDp)) {
                onUpdateLive(draft.copy(keySpacingDp = it))
            }
            StudioSliderRow(if (isEn) "Key Opacity" else "ခလုတ်အလင်းပေါက်", draft.keyOpacity, 0.18f..1.0f, "${(draft.keyOpacity * 100).roundToInt()}%") {
                onUpdateLive(draft.copy(keyOpacity = it))
            }
            StudioSliderRow(if (isEn) "Key Shadow" else "ခလုတ်အရိပ်", draft.shadowIntensity, 0f..1.0f, "${(draft.shadowIntensity * 100).roundToInt()}%") {
                onUpdateLive(draft.copy(shadowIntensity = it))
            }
            StudioSliderRow(if (isEn) "3D Depth" else "3D ဖောင်းကြွမှု", draft.keyDepth3dDp, 0f..5.5f, String.format(Locale.US, "%.1fdp", draft.keyDepth3dDp)) {
                onUpdateLive(draft.copy(keyDepth3dDp = it))
            }
            StudioSliderRow(if (isEn) "Gloss / Highlight" else "တောက်ပအလင်း", draft.keyGlossIntensity, 0f..1.0f, "${(draft.keyGlossIntensity * 100).roundToInt()}%") {
                onUpdateLive(draft.copy(keyGlossIntensity = it))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(if (isEn) "Key Shape" else "ခလုတ်ပုံစံ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KeyShapeStyle.entries.forEach { shape ->
                    StudioMiniChip(shape.label, draft.keyShape == shape) {
                        onUpdate(draft.copy(keyShape = shape))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(if (isEn) "Press Animation" else "နှိပ်ချက် Animation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KeyPressAnimationStyle.entries.forEach { anim ->
                    StudioMiniChip(anim.label(isEn), draft.pressAnimation == anim) {
                        onUpdate(draft.copy(pressAnimation = anim))
                    }
                }
            }
        } else {
            val cr = currentOv.cornerRadiusDp ?: draft.cornerRadiusDp
            val bw = currentOv.borderWidthDp ?: draft.keyBorderWidthDp
            val gl = currentOv.glossIntensity ?: draft.keyGlossIntensity
            StudioSliderRow(if (isEn) "Key Corner Radius" else "ထောင့်ဝိုင်း", cr, 4f..22f, "${cr.roundToInt()}dp") {
                updateOverride(pushHistory = false) { ov -> ov.copy(cornerRadiusDp = it) }
            }
            StudioSliderRow(if (isEn) "Key Border Width" else "ဘောင်အထူ", bw, 0.4f..2.6f, String.format(Locale.US, "%.1fdp", bw)) {
                updateOverride(pushHistory = false) { ov -> ov.copy(borderWidthDp = it) }
            }
            StudioSliderRow(if (isEn) "Key Gloss" else "တောက်ပအလင်း", gl, 0f..1.0f, "${(gl * 100).roundToInt()}%") {
                updateOverride(pushHistory = false) { ov -> ov.copy(glossIntensity = it) }
            }
        }
    }
}

@Composable
private fun DecorationEditorPanel(
    draft: KeyboardTheme,
    selectedDecorationId: String?,
    onSelectDecoration: (String?) -> Unit,
    isEn: Boolean,
    onPickStickerPhoto: () -> Unit,
    onUpdate: (KeyboardTheme) -> Unit,
    onUpdateLive: (KeyboardTheme) -> Unit
) {
    val activeDec = draft.decorations.firstOrNull { it.id == selectedDecorationId }

    fun updateActive(pushHistory: Boolean = true, transform: (ThemeDecoration) -> ThemeDecoration) {
        val target = activeDec ?: return
        val nextList = draft.decorations.map { if (it.id == target.id) transform(it).normalized() else it }
        val updated = draft.copy(decorations = nextList)
        if (pushHistory) onUpdate(updated) else onUpdateLive(updated)
    }

    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
        Text(
            text = if (isEn) "Add Stickers & Decorations" else "Sticker နှင့် အလှဆင်ပုံများ ထည့်ရန်",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Primary3DButton(
            onClick = onPickStickerPhoto,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (isEn) "Upload PNG / Sticker from Gallery" else "Gallery မှ PNG Sticker ထည့်မည်",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isEn) "Built-in Original Stickers" else "အဆင်သင့် အလှဆင်ပုံများ",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuiltInSticker.entries.forEach { sticker ->
                Column(
                    modifier = Modifier
                        .width(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .clickable {
                            val maxZ = (draft.decorations.maxOfOrNull { it.zOrder } ?: 0) + 1
                            val newDec = ThemeDecoration(
                                stickerKey = sticker.key,
                                layer = if (sticker == BuiltInSticker.LACE_TRIM) DecorationLayer.SPACEBAR else DecorationLayer.OVER_KEYS,
                                xNorm = 0.5f,
                                yNorm = 0.25f,
                                scale = if (sticker == BuiltInSticker.LACE_TRIM) 1.8f else 0.9f,
                                zOrder = maxZ
                            )
                            onUpdate(draft.copy(decorations = draft.decorations + newDec))
                            onSelectDecoration(newDec.id)
                        }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BuiltInStickerArt(sticker = sticker, modifier = Modifier.size(34.dp))
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = sticker.label(isEn),
                        fontSize = 9.sp,
                        fontFamily = NotoMyanmarFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (draft.decorations.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isEn) "Active Decorations (${draft.decorations.size})" else "ထည့်ထားသော Sticker (${draft.decorations.size})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                draft.decorations.sortedBy { it.zOrder }.forEachIndexed { idx, dec ->
                    val label = BuiltInSticker.fromKey(dec.stickerKey)?.label(isEn) ?: "PNG ${idx + 1}"
                    StudioMiniChip(
                        label = label,
                        selected = dec.id == selectedDecorationId,
                        onClick = { onSelectDecoration(dec.id) }
                    )
                }
            }

            if (activeDec != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(if (isEn) "Layer" else "အလွှာ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DecorationLayer.entries.forEach { layer ->
                        StudioMiniChip(layer.label(isEn), activeDec.layer == layer) {
                            updateActive { it.copy(layer = layer) }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                StudioSliderRow(if (isEn) "Size / Scale" else "အရွယ်အစား", activeDec.scale, 0.35f..2.4f, "${(activeDec.scale * 100).roundToInt()}%") {
                    updateActive(pushHistory = false) { d -> d.copy(scale = it) }
                }
                StudioSliderRow(if (isEn) "Rotate" else "လှည့်ရန်", activeDec.rotationDeg, -180f..180f, "${activeDec.rotationDeg.roundToInt()}°") {
                    updateActive(pushHistory = false) { d -> d.copy(rotationDeg = it) }
                }
                StudioSliderRow(if (isEn) "Opacity" else "အလင်းပေါက်", activeDec.opacity, 0.1f..1.0f, "${(activeDec.opacity * 100).roundToInt()}%") {
                    updateActive(pushHistory = false) { d -> d.copy(opacity = it) }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Secondary3DButton(
                        onClick = {
                            val maxZ = (draft.decorations.maxOfOrNull { it.zOrder } ?: 0) + 1
                            updateActive { it.copy(zOrder = maxZ) }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Front" else "ရှေ့တင်", maxLines = 1)
                    }
                    Secondary3DButton(
                        onClick = {
                            val minZ = (draft.decorations.minOfOrNull { it.zOrder } ?: 0) - 1
                            updateActive { it.copy(zOrder = minZ) }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Back" else "နောက်ပို့", maxLines = 1)
                    }
                    IconButton(
                        onClick = {
                            val remaining = draft.decorations.filterNot { it.id == activeDec.id }
                            onUpdate(draft.copy(decorations = remaining))
                            onSelectDecoration(remaining.firstOrNull()?.id)
                        }
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Sticker",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FontEditorPanel(
    draft: KeyboardTheme,
    isEn: Boolean,
    textPalette: List<Long>,
    outlinePalette: List<Long>,
    onUpdate: (KeyboardTheme) -> Unit,
    onUpdateLive: (KeyboardTheme) -> Unit
) {
    val fx = draft.textEffect
    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
        Text(
            text = if (isEn) "Myanmar Font & Labels" else "မြန်မာဖောင့်နှင့် စာလုံးဒီဇိုင်း",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = draft.name,
            onValueChange = { onUpdateLive(draft.copy(name = it, nameMy = it)) },
            label = { Text(if (isEn) "Theme Name" else "Theme အမည်") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        StudioSliderRow(if (isEn) "Label Font Size" else "စာလုံးအရွယ်", draft.fontSizeSp, 15f..24f, "${draft.fontSizeSp.roundToInt()}sp") {
            onUpdateLive(draft.copy(fontSizeSp = it))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(if (isEn) "Font Weight" else "စာလုံးအထူ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ThemeFontWeight.entries.forEach { fw ->
                StudioMiniChip(fw.label, draft.fontWeight == fw) {
                    onUpdate(draft.copy(fontWeight = fw))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        StudioColorRow(if (isEn) "Key Label Color" else "စာလုံးအရောင်", textPalette, draft.keyTextColor) {
            onUpdate(draft.copy(keyTextColor = it))
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioColorRow(if (isEn) "Hint / Secondary Label" else "အပေါ်ထောင့်စာလုံး", textPalette, draft.secondaryLabelColor) {
            onUpdate(draft.copy(secondaryLabelColor = it))
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isEn) "Text Shadow & Outline" else "စာလုံးအရိပ်နှင့် အနားသတ်",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        StudioSliderRow(if (isEn) "Shadow Blur" else "အရိပ်အရွယ်", fx.shadowRadiusDp, 0f..8f, String.format(Locale.US, "%.1fdp", fx.shadowRadiusDp)) {
            onUpdateLive(draft.copy(textEffect = fx.copy(shadowRadiusDp = it)))
        }
        StudioSliderRow(if (isEn) "Shadow Strength" else "အရိပ်အား", fx.shadowAlpha, 0f..1f, "${(fx.shadowAlpha * 100).roundToInt()}%") {
            onUpdateLive(draft.copy(textEffect = fx.copy(shadowAlpha = it)))
        }
        StudioSliderRow(if (isEn) "Outline Width" else "အနားသတ်အထူ", fx.outlineWidthDp, 0f..2f, String.format(Locale.US, "%.1fdp", fx.outlineWidthDp)) {
            onUpdateLive(draft.copy(textEffect = fx.copy(outlineWidthDp = it)))
        }
        Spacer(modifier = Modifier.height(6.dp))
        StudioColorRow(if (isEn) "Outline Color" else "အနားသတ်အရောင်", outlinePalette, fx.outlineColor) {
            onUpdate(draft.copy(textEffect = fx.copy(outlineColor = it)))
        }
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    val badgeBg by animateColorAsState(
        targetValue = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        animationSpec = tween(150),
        label = "studio_badge_bg"
    )
    val badgeFg by animateColorAsState(
        targetValue = if (isDragging) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
        animationSpec = tween(150),
        label = "studio_badge_fg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "studio_badge_scale"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontFamily = NotoMyanmarFontFamily)
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    valueLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
        }
        MagwaySlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            compact = true,
            onActiveChange = { isDragging = it },
            modifier = Modifier.height(34.dp)
        )
    }
}

@Composable
private fun StudioColorRow(
    label: String,
    palette: List<Long>,
    selected: Long,
    onPick: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontFamily = NotoMyanmarFontFamily)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            palette.forEach { hex ->
                val active = hex == selected
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (active) 2.5.dp else 1.dp,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onPick(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (active) {
                        val lum = Color(hex).red * 0.299f + Color(hex).green * 0.587f + Color(hex).blue * 0.114f
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected color",
                            tint = if (lum > 0.6f) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioMiniChip(
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF070C18))
            .padding(bottom = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                }
            )
            .border(
                1.dp,
                if (selected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                else Color(0xFF475569).copy(alpha = 0.48f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else Color(0xFFC2D1EA),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else Color(0xFFE2ECF9),
            fontFamily = NotoMyanmarFontFamily,
            maxLines = 1
        )
    }
}
