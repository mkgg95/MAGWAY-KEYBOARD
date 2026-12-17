package com.magwaykeyboard.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.theme.ThemeCategory
import com.magwaykeyboard.ui.components.MiniKeyboardPreview
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone
import com.magwaykeyboard.ui.components.TertiaryTextButton
import kotlin.math.roundToInt

@Composable
fun ThemeGalleryScreen(
    allThemes: List<KeyboardTheme>,
    activeThemeId: String,
    favoriteThemeIds: List<String>,
    onApplyTheme: (String) -> Unit,
    onToggleFavoriteTheme: (String) -> Unit,
    onCreateCustomTheme: () -> Unit,
    onEditTheme: (KeyboardTheme) -> Unit,
    onRenameTheme: (String, String) -> Unit,
    onDeleteTheme: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ThemeCategory.ALL) }
    var renameTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<KeyboardTheme?>(null) }

    val filteredThemes = remember(allThemes, selectedCategory, favoriteThemeIds) {
        when (selectedCategory) {
            ThemeCategory.ALL -> allThemes
            ThemeCategory.FAVORITES -> allThemes.filter { favoriteThemeIds.contains(it.id) }
            ThemeCategory.CUSTOM -> allThemes.filter { !it.isBuiltIn }
            else -> allThemes.filter { it.category == selectedCategory }
        }
    }

    val custom = filteredThemes.filter { !it.isBuiltIn }
    val builtIn = filteredThemes.filter { it.isBuiltIn }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Theme ပြခန်း",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Built-in Theme (၁၀) မျိုးနှင့် ကိုယ်ပိုင် Theme များ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Primary3DButton(
                        onClick = onCreateCustomTheme,
                        modifier = Modifier.testTag("create_custom_theme_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("အသစ်ဖန်တီး")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeCategory.entries.forEach { cat ->
                        val isSel = selectedCategory == cat
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSel) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (filteredThemes.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = if (selectedCategory == ThemeCategory.FAVORITES) {
                                "အနှစ်သက်ဆုံး Theme မရွေးရသေးပါ"
                            } else {
                                "ဤအမျိုးအစားတွင် Theme မရှိသေးပါ"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Theme ကတ်ပေါ်ရှိ နှလုံးပုံ (Favorite) ကို နှိပ်၍ သို့မဟုတ် Theme အသစ် ဖန်တီး၍ စုစည်းနိုင်ပါသည်။",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (custom.isNotEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Text(
                        text = "ကိုယ်ပိုင် Theme များ (${custom.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            items(custom, key = { it.id }) { theme ->
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ThemeGalleryCard(
                        theme = theme,
                        isSelected = theme.id == activeThemeId,
                        isFavorite = favoriteThemeIds.contains(theme.id),
                        onApply = { onApplyTheme(theme.id) },
                        onToggleFavorite = { onToggleFavoriteTheme(theme.id) },
                        onEdit = { onEditTheme(theme) },
                        onRename = {
                            renameTarget = theme
                            renameText = theme.name
                        },
                        onDelete = { deleteTarget = theme }
                    )
                }
            }
        }

        if (builtIn.isNotEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Text(
                        text = "Built-in Theme များ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            items(builtIn, key = { it.id }) { theme ->
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ThemeGalleryCard(
                        theme = theme,
                        isSelected = theme.id == activeThemeId,
                        isFavorite = favoriteThemeIds.contains(theme.id),
                        onApply = { onApplyTheme(theme.id) },
                        onToggleFavorite = { onToggleFavoriteTheme(theme.id) },
                        onEdit = { onEditTheme(theme.copy(id = "", isBuiltIn = false, name = "${theme.name} Custom", category = ThemeCategory.CUSTOM)) },
                        onRename = null,
                        onDelete = null
                    )
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Theme အမည်ပြောင်းရန်") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Theme အမည်") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameTheme(target.id, renameText)
                    renameTarget = null
                }) { Text("သိမ်းမည်") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("ပယ်ဖျက်") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Theme ဖျက်မည်လား?") },
            text = { Text("\"${target.name}\" ကို အပြီးဖျက်ပါမည်။") },
            confirmButton = {
                Button(onClick = {
                    onDeleteTheme(target.id)
                    deleteTarget = null
                }) { Text("ဖျက်မည်") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("မဖျက်တော့ပါ") }
            }
        )
    }
}

@Composable
private fun ThemeGalleryCard(
    theme: KeyboardTheme,
    isSelected: Boolean,
    isFavorite: Boolean,
    onApply: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onRename: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (theme.nameMy != theme.name) {
                    Text(
                        text = theme.nameMy,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                StatusBadge(tone = StatusTone.SUCCESS, text = "Active")
                Spacer(modifier = Modifier.width(4.dp))
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Favorite ဖယ်ရန်" else "Favorite ထည့်ရန်",
                    tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        MiniKeyboardPreview(theme = theme)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Primary3DButton(
                onClick = onApply,
                modifier = Modifier.weight(1f)
            ) {
                if (isSelected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (isSelected) "Applied" else "Apply")
            }
            Secondary3DButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Customize", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (theme.isBuiltIn) "Customize" else "Edit")
            }
            if (onRename != null) {
                IconButton(onClick = onRename) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename")
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
fun ThemeEditorScreen(
    initialTheme: KeyboardTheme,
    onImportPhoto: (android.net.Uri, (String?) -> Unit) -> Unit,
    onSaveAndApply: (KeyboardTheme) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultDraft = remember(initialTheme.id) {
        if (initialTheme.isBuiltIn) {
            initialTheme.copy(
                id = "",
                isBuiltIn = false,
                name = "My ${initialTheme.name}",
                category = ThemeCategory.CUSTOM
            )
        } else {
            initialTheme.copy(category = ThemeCategory.CUSTOM)
        }
    }
    var draft by remember(initialTheme.id) { mutableStateOf(defaultDraft) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhoto(uri) { savedPath ->
                if (savedPath != null) {
                    draft = draft.copy(backgroundPhotoPath = savedPath)
                }
            }
        }
    }

    val bgPalette = listOf(
        0xFF0B1220, 0xFF0E1015, 0xFF050608, 0xFF140A26, 0xFF0A1E3A,
        0xFF09090B, 0xFF1E1B4B, 0xFFFCE7F3, 0xFFF8FAFC
    )
    val keyPalette = listOf(
        0xFF1E2D4A, 0xFF232834, 0xFF151821, 0xFF2D1654, 0xFF1B457A,
        0xFF1C1914, 0xFFFFFFFF, 0xFFFFF5FA, 0xFF0F172A
    )
    val textPalette = listOf(
        0xFFF8FAFC, 0xFFFDE68A, 0xFF38BDF8, 0xFFC084FC,
        0xFF0F172A, 0xFF500724, 0xFF10B981
    )
    val accentPalette = listOf(
        0xFF0369A1, 0xFF38BDF8, 0xFFF59E0B, 0xFFC084FC,
        0xFFDB2777, 0xFF10B981, 0xFFEF4444
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                        text = "Theme Editor",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TertiaryTextButton(onClick = { draft = defaultDraft }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Draft")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                MiniKeyboardPreview(theme = draft)
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it, nameMy = it) },
                        label = { Text("Theme အမည်") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Secondary3DButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ဓာတ်ပုံနောက်ခံ ရွေးရန်")
                        }
                        if (!draft.backgroundPhotoPath.isNullOrBlank()) {
                            Secondary3DButton(
                                onClick = { draft = draft.copy(backgroundPhotoPath = null) }
                            ) {
                                Text("ဓာတ်ပုံဖယ်")
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    ColorSwatchRow("နောက်ခံအရောင် (Background)", bgPalette, draft.backgroundColor) { col ->
                        draft = draft.copy(backgroundColor = col, backgroundSecondaryColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Key အရောင် (Key Color)", keyPalette, draft.keyColor) { col ->
                        draft = draft.copy(keyColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("စာလုံးအရောင် (Key Text)", textPalette, draft.keyTextColor) { col ->
                        draft = draft.copy(keyTextColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("အထူးအရောင် (Accent / Enter)", accentPalette, draft.accentColor) { col ->
                        draft = draft.copy(accentColor = col)
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3D Glassmorphism အကျိုးသက်ရောက်မှု", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = draft.isGlassEnabled,
                            onCheckedChange = { draft = draft.copy(isGlassEnabled = it) }
                        )
                    }
                    ThemeSlider("နောက်ခံ အလင်းဖောက် (Background Opacity)", draft.backgroundOpacity, 0.35f..1.0f) {
                        draft = draft.copy(backgroundOpacity = it)
                    }
                    ThemeSlider("Key အလင်းဖောက် (Key Opacity)", draft.keyOpacity, 0.35f..1.0f) {
                        draft = draft.copy(keyOpacity = it)
                    }
                    ThemeSlider("ထောင့်ကွေး (Corner Radius)", draft.cornerRadiusDp, 4f..20f, suffix = "dp") {
                        draft = draft.copy(cornerRadiusDp = it)
                    }
                    ThemeSlider("Key အရွယ်အစား (Key Size)", draft.keySizeScale, 0.85f..1.15f) {
                        draft = draft.copy(keySizeScale = it)
                    }
                    ThemeSlider("ကီးဘုတ်အမြင့် (Keyboard Height)", draft.keyboardHeightDp, 215f..325f, suffix = "dp") {
                        draft = draft.copy(keyboardHeightDp = it)
                    }
                    ThemeSlider("စာလုံးအရွယ် (Font Size)", draft.fontSizeSp, 15f..24f, suffix = "sp") {
                        draft = draft.copy(fontSizeSp = it)
                    }
                    ThemeSlider("အရိပ်အနက် (Shadow Intensity)", draft.shadowIntensity, 0f..1f) {
                        draft = draft.copy(shadowIntensity = it)
                    }
                    ThemeSlider("Key ကြားအကွာအဝေး (Key Spacing)", draft.keySpacingDp, 2f..8f, suffix = "dp") {
                        draft = draft.copy(keySpacingDp = it)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Secondary3DButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("ပယ်ဖျက်")
                }
                Primary3DButton(
                    onClick = {
                        val validName = draft.name.trim().ifEmpty { "Custom Theme" }
                        onSaveAndApply(draft.copy(name = validName, nameMy = validName, category = ThemeCategory.CUSTOM))
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("save_theme_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("သိမ်း၍ Apply")
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    palette: List<Long>,
    selectedColor: Long,
    onSelect: (Long) -> Unit
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            palette.forEach { hex ->
                val isSel = hex == selectedColor
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (isSel) 3.dp else 1.dp,
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSel) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = if (hex == 0xFFFFFFFF || hex == 0xFFF8FAFC || hex == 0xFFFCE7F3 || hex == 0xFFFFF5FA) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String = "",
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            val display = if (suffix.isEmpty()) {
                "${(value * 100).roundToInt()}%"
            } else {
                "${value.roundToInt()}$suffix"
            }
            Text(
                text = display,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}
