package com.magway.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.magway.keyboard.keyboard.KeyboardMode
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardLedMode
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeBackdropStyle
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemeFontWeight
import com.magway.keyboard.theme.ThemePresets
import com.magway.keyboard.theme.ThemeStorageSummary
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.InteractiveKeyboardPreview
import com.magway.keyboard.ui.components.MiniKeyboardPreview
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.components.TertiaryTextButton
import com.magway.keyboard.ui.theme.StatusSuccess
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ThemeGalleryScreen(
    allThemes: List<KeyboardTheme>,
    activeThemeId: String,
    activeLedModeId: String = "AURORA_FLOW",
    favoriteThemeIds: List<String>,
    recentThemeIds: List<String>,
    storageSummary: ThemeStorageSummary = ThemeStorageSummary(),
    onApplyTheme: (String) -> Unit,
    onSelectLedMode: (String) -> Unit = {},
    onDownloadThemePack: (KeyboardTheme, (Result<Long>) -> Unit) -> Unit = { _, _ -> },
    onRemoveThemePack: (String) -> Unit = {},
    onClearThemeCache: ((Long) -> Unit) -> Unit = {},
    onToggleFavoriteTheme: (String) -> Unit,
    onCreateCustomTheme: () -> Unit,
    onEditTheme: (KeyboardTheme) -> Unit,
    onDuplicateTheme: (KeyboardTheme) -> Unit,
    onExportThemeJson: (KeyboardTheme, Uri, (Result<Unit>) -> Unit) -> Unit,
    onImportThemeJson: (Uri, (Result<KeyboardTheme>) -> Unit) -> Unit,
    onRenameTheme: (String, String) -> Unit,
    onDeleteTheme: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf(ThemeCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }

    var previewTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var renameTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var exportTarget by remember { mutableStateOf<KeyboardTheme?>(null) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val exportThemeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val theme = exportTarget
        if (uri != null && theme != null) {
            onExportThemeJson(theme, uri) { res ->
                statusNotice = res.fold(
                    onSuccess = {
                        if (strings.isEnglish) "Exported \"${theme.name}\" JSON"
                        else "\"${theme.name}\" ကို JSON အဖြစ် သိမ်းဆည်းပြီးပါပြီ"
                    },
                    onFailure = { err -> "Export failed: ${err.message ?: "Error"}" }
                )
            }
        }
        exportTarget = null
    }

    val importThemeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportThemeJson(uri) { res ->
                statusNotice = res.fold(
                    onSuccess = { imported ->
                        if (strings.isEnglish) "Imported & applied \"${imported.name}\""
                        else "\"${imported.name}\" ကို Import လုပ်ပြီး Apply လုပ်ပြီးပါပြီ"
                    },
                    onFailure = { err -> "Import failed: ${err.message ?: "Invalid theme JSON"}" }
                )
            }
        }
    }

    val storeTabs = remember { ThemeCategory.storeFilterTabs }
    var colorsExpanded by remember { mutableStateOf(true) }
    var artExpanded by remember { mutableStateOf(true) }

    val featured3dIds = remember {
        listOf(
            "liquid_3d_glass",
            "rainbow_neon",
            "premium_dark",
            "mango_sunset_grad",
            "irrawaddy_jade",
            "japanese_ocean"
        )
    }
    val featured3dThemes = remember(allThemes) {
        val byId = allThemes.filter { it.isBuiltIn }.associateBy { it.id }
        featured3dIds.mapNotNull { byId[it] }.ifEmpty { allThemes.filter { it.isBuiltIn }.take(6) }
    }
    val defaultIds = featured3dIds
    val showGboardSections = selectedCategory == ThemeCategory.ALL && searchQuery.isBlank()

    val filteredThemes = remember(allThemes, selectedCategory, favoriteThemeIds, recentThemeIds, searchQuery) {
        val catFiltered = allThemes.filter { theme ->
            ThemePresets.matchesStoreTab(theme, selectedCategory, favoriteThemeIds, recentThemeIds)
        }
        val query = searchQuery.trim().lowercase()
        if (query.isEmpty()) {
            catFiltered
        } else {
            catFiltered.filter {
                it.name.lowercase().contains(query) ||
                    it.nameMy.lowercase().contains(query) ||
                    it.category.labelEn.lowercase().contains(query) ||
                    it.backdropStyle.labelEn.lowercase().contains(query)
            }
        }
    }

    val customThemes = filteredThemes.filter { !it.isBuiltIn }
    val artThemes = remember(filteredThemes, defaultIds) {
        filteredThemes.filter {
            it.isBuiltIn && it.id !in defaultIds && !it.backgroundDrawableName.isNullOrBlank()
        }
    }
    val colorThemes = remember(filteredThemes, defaultIds) {
        filteredThemes.filter {
            it.isBuiltIn && it.id !in defaultIds && it.backgroundDrawableName.isNullOrBlank()
        }
    }
    val filteredBuiltInThemes = remember(filteredThemes) { filteredThemes.filter { it.isBuiltIn } }
    val totalStorageUsed = storageSummary.totalCacheBytes + storageSummary.totalPhotoBytes

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 680.dp) 4 else 3

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Clean Gboard-style Top Bar (<- Theme   [Search] [Import] [Storage])
            item {
                Column(modifier = Modifier.widthIn(max = 760.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        Text(
                            text = if (strings.isEnglish) "Themes" else "Theme များ",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF67E8F9),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showSearchBar = !showSearchBar },
                            modifier = Modifier.testTag("theme_search_toggle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF243452), Color(0xFF172238))))
                                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search Themes",
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { importThemeLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            modifier = Modifier.testTag("import_theme_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xFF243452), Color(0xFF172238))))
                                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = "Import Theme",
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 38.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(Color(0xFF223352), Color(0xFF162138))))
                                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), CircleShape)
                                .clickable { showStorageDialog = true }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                .testTag("theme_storage_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = "Theme Storage",
                                tint = Color(0xFF67E8F9),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = ThemeStorageSummary.formatBytes(totalStorageUsed),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSearchBar || searchQuery.isNotEmpty()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            placeholder = { Text(strings.searchThemesHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .testTag("theme_search_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Luminous category filter pills (violet-to-cyan gradient active pill)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        storeTabs.forEach { cat ->
                            val isSel = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF070C18))
                                    .padding(bottom = 2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSel) {
                                            Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSel) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                        else Color(0xFF475569).copy(alpha = 0.48f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 15.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.label(strings.isEnglish),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color.White else Color(0xFFE2ECF9),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sleek RGB LED quick-switcher row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isEnglish) "LED" else "LED မီး",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        KeyboardLedMode.entries.forEach { mode ->
                            val isSel = activeLedModeId.equals(mode.id, ignoreCase = true)
                            val colors = mode.previewColors.map { Color(it) }
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSel) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    )
                                    .border(
                                        width = if (isSel) 1.4.dp else 0.7.dp,
                                        color = if (isSel) (colors.firstOrNull() ?: MaterialTheme.colorScheme.primary)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectLedMode(mode.id) }
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                                    .testTag("theme_led_${mode.id.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (colors.size >= 2) Brush.linearGradient(colors)
                                            else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                                        )
                                )
                                Text(
                                    text = mode.label(strings.isEnglish),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (statusNotice != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ProductSurfaceCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = statusNotice!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { statusNotice = null }) {
                                    Text(if (strings.isEnglish) "OK" else "သိပြီ")
                                }
                            }
                        }
                    }
                }
            }

            // 2. My Themes (+ DIY Create tile matching Gboard)
            if (showGboardSections || customThemes.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        StoreSectionHeader(
                            title = if (strings.isEnglish) "My themes" else "ကိုယ်ပိုင် Theme များ",
                            actionLabel = if (strings.isEnglish) "+ Create" else "+ အသစ်",
                            onSeeAll = onCreateCustomTheme
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // First tile: Create DIY Theme (+) with glowing glass border
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1F2D4D), Color(0xFF162039), Color(0xFF282048))
                                    )
                                )
                                .border(
                                    width = 1.4.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            Color(0xFF67E8F9).copy(alpha = 0.65f),
                                            Color(0xFFA855F7).copy(alpha = 0.55f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable(onClick = onCreateCustomTheme)
                                .testTag("create_custom_theme_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Create Theme",
                                    tint = Color(0xFF67E8F9),
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = if (strings.isEnglish) "Custom" else "ကိုယ်ပိုင်",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE0F2FE)
                                )
                            }
                        }
                        customThemes.take(gridColumns - 1).forEach { theme ->
                            GboardThemeSwatchCard(
                                theme = theme,
                                label = theme.name,
                                isSelected = theme.id == activeThemeId,
                                onClick = { previewTarget = theme },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val filled = 1 + customThemes.take(gridColumns - 1).size
                        repeat((gridColumns - filled).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (customThemes.size > gridColumns - 1) {
                    val rest = customThemes.drop(gridColumns - 1)
                    items(rest.chunked(gridColumns), key = { row -> "custom_more_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                        Row(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowThemes.forEach { theme ->
                                GboardThemeSwatchCard(
                                    theme = theme,
                                    label = theme.name,
                                    isSelected = theme.id == activeThemeId,
                                    onClick = { previewTarget = theme },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridColumns - rowThemes.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (showGboardSections) {
                // 3. Featured Original 3D Themes 2-column grid (real interactive MiniKeyboardPreview cards!)
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        GboardCollapsibleHeader(
                            title = if (strings.isEnglish) "Original 3D Themes" else "မူရင်း 3D Theme များ",
                            expanded = true,
                            showToggle = false,
                            onToggle = {}
                        )
                    }
                }
                items(featured3dThemes.chunked(2), key = { row -> "f3d_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            Dark3DThemePreviewCard(
                                theme = theme,
                                label = if (strings.isEnglish) theme.name else theme.nameMy,
                                isSelected = theme.id == activeThemeId,
                                onClick = { previewTarget = theme },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowThemes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // 4. Colors section (clean 3-column solid/gradient swatches, collapsible)
                if (colorThemes.isNotEmpty()) {
                    item {
                        Column(modifier = Modifier.widthIn(max = 760.dp)) {
                            GboardCollapsibleHeader(
                                title = if (strings.isEnglish) "Colors" else "အရောင်များ",
                                expanded = colorsExpanded,
                                showToggle = true,
                                onToggle = { colorsExpanded = !colorsExpanded }
                            )
                        }
                    }
                    if (colorsExpanded) {
                        items(colorThemes.chunked(gridColumns), key = { row -> "col_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowThemes.forEach { theme ->
                                    GboardThemeSwatchCard(
                                        theme = theme,
                                        label = null,
                                        isSelected = theme.id == activeThemeId,
                                        onClick = { previewTarget = theme },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(gridColumns - rowThemes.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // 5. Landscapes & Art section (image-backed cards matching Gboard Screenshot 1)
                if (artThemes.isNotEmpty()) {
                    item {
                        Column(modifier = Modifier.widthIn(max = 760.dp)) {
                            GboardCollapsibleHeader(
                                title = if (strings.isEnglish) "Art & Landscapes" else "အနုပညာနှင့် ရှုခင်း",
                                expanded = artExpanded,
                                showToggle = true,
                                onToggle = { artExpanded = !artExpanded }
                            )
                        }
                    }
                    if (artExpanded) {
                        items(artThemes.chunked(gridColumns), key = { row -> "art_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowThemes.forEach { theme ->
                                    GboardThemeSwatchCard(
                                        theme = theme,
                                        label = if (strings.isEnglish) theme.name else theme.nameMy,
                                        isSelected = theme.id == activeThemeId,
                                        onClick = { previewTarget = theme },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(gridColumns - rowThemes.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            } else if (filteredThemes.isEmpty()) {
                // Empty state for filtered/searched view
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        ProductSurfaceCard {
                            Text(
                                text = when (selectedCategory) {
                                    ThemeCategory.FAVORITES ->
                                        if (strings.isEnglish) "No favorite themes yet" else "အနှစ်သက်ဆုံး Theme မရွေးရသေးပါ"
                                    ThemeCategory.CUSTOM ->
                                        if (strings.isEnglish) "No custom themes yet" else "ကိုယ်ပိုင် Theme မဖန်တီးရသေးပါ"
                                    else ->
                                        if (strings.isEnglish) "No matching themes found" else "ဤအမျိုးအစားတွင် Theme မတွေ့ပါ"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (strings.isEnglish) {
                                    "Tap any theme to preview & apply it, or tap Custom to design your own."
                                } else {
                                    "Theme ကတ်ကို နှိပ်၍ စမ်းသပ်/သုံးနိုင်ပြီး ကိုယ်ပိုင်ခလုတ်ဖြင့် ဖန်တီးနိုင်ပါသည်။"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (filteredBuiltInThemes.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        GboardCollapsibleHeader(
                            title = "${selectedCategory.label(strings.isEnglish)} (${filteredBuiltInThemes.size})",
                            expanded = true,
                            showToggle = false,
                            onToggle = {}
                        )
                    }
                }
                items(filteredBuiltInThemes.chunked(gridColumns), key = { row -> "flt_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            GboardThemeSwatchCard(
                                theme = theme,
                                label = if (strings.isEnglish) theme.name else theme.nameMy,
                                isSelected = theme.id == activeThemeId,
                                onClick = { previewTarget = theme },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(gridColumns - rowThemes.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    // Interactive Preview & Studio Dialog (spacious width so keycaps keep crisp square proportions)
    previewTarget?.let { theme ->
        val isDownloaded = !theme.isPremiumPack || storageSummary.downloadedPackIds.contains(theme.id)
        val isSelected = theme.id == activeThemeId
        val isFav = favoriteThemeIds.contains(theme.id)
        val dialogShape = RoundedCornerShape(28.dp)

        Dialog(
            onDismissRequest = { previewTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 12.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = dialogShape,
                        ambientColor = Color(0xFF38BDF8).copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.72f)
                    )
                    .clip(dialogShape)
                    .background(Color(0xFF070C18))
                    .padding(bottom = 3.5.dp)
                    .clip(dialogShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xF8223152),
                                Color(0xF8151F35),
                                Color(0xF80F172A)
                            )
                        )
                    )
                    .border(
                        width = 1.1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color(0xFF7DD3FC).copy(alpha = 0.52f),
                                Color(0xFF3B82F6).copy(alpha = 0.18f)
                            )
                        ),
                        shape = dialogShape
                    )
                    .padding(horizontal = 14.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Header: Color Swatch + Title/Subtitle + Favorite pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(theme.backgroundColor),
                                            Color(theme.accentColor)
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isEnglish) theme.name else theme.nameMy.ifBlank { theme.name },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${theme.name} • ${theme.category.label(strings.isEnglish)} • ${storageSummary.formattedSizeFor(theme)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavoriteTheme(theme.id) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isFav) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Full-width realistic keyboard preview
                    InteractiveKeyboardPreview(theme = theme)

                    // Tactile quick tool strip (Studio / Copy / Export)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Secondary3DButton(
                            onClick = {
                                previewTarget = null
                                onEditTheme(
                                    if (theme.isBuiltIn) {
                                        theme.copy(id = "", isBuiltIn = false, name = "${theme.name} Custom", category = ThemeCategory.CUSTOM)
                                    } else {
                                        theme
                                    }
                                )
                            },
                            height = 40.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (theme.isBuiltIn) "Studio" else "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Secondary3DButton(
                            onClick = {
                                onDuplicateTheme(theme)
                                previewTarget = null
                            },
                            height = 40.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Copy",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Secondary3DButton(
                            onClick = {
                                exportTarget = theme
                                exportThemeLauncher.launch("${theme.name.lowercase().replace(' ', '_')}.json")
                            },
                            height = 40.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Export",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    if (!theme.isBuiltIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Secondary3DButton(
                                onClick = {
                                    previewTarget = null
                                    renameTarget = theme
                                    renameText = theme.name
                                },
                                height = 40.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Rename", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                            Secondary3DButton(
                                onClick = {
                                    previewTarget = null
                                    deleteTarget = theme
                                },
                                height = 40.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Delete", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Lively tactile bottom action bar (no bare text links or clipped mixed scripts)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Secondary3DButton(
                            onClick = { previewTarget = null },
                            height = 46.dp,
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Text(
                                text = if (strings.isEnglish) "Close" else "ပိတ်မည်",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Primary3DButton(
                            onClick = {
                                if (!isDownloaded) {
                                    onDownloadThemePack(theme) { onApplyTheme(theme.id) }
                                } else {
                                    onApplyTheme(theme.id)
                                }
                                previewTarget = null
                            },
                            height = 46.dp,
                            accentColor = if (isSelected) StatusSuccess else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("preview_apply_theme_button")
                        ) {
                            Icon(
                                imageVector = when {
                                    isSelected -> Icons.Rounded.CheckCircle
                                    !isDownloaded -> Icons.Rounded.ArrowDownward
                                    else -> Icons.Rounded.Check
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isSelected -> if (strings.isEnglish) "Active" else "သုံးနေသည်"
                                    !isDownloaded -> if (strings.isEnglish) "Install & Apply" else "အသုံးပြုမည်"
                                    else -> if (strings.isEnglish) "Apply Theme" else "အသုံးပြုမည်"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
            title = {
                Text(
                    text = if (strings.isEnglish) "Theme Cache & Storage" else "Theme Cache နှင့် သိုလှောင်မှု",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (strings.isEnglish) {
                            "Built-in themes work offline. Cached theme packs and background photos are stored locally."
                        } else {
                            "Built-in Theme များသည် Offline အသင့်ဖြစ်ပြီး Download ထားသော Theme Pack များနှင့် ဓာတ်ပုံများကို ဖုန်းထဲတွင် သိမ်းဆည်းထားပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ProductSurfaceCard(contentPadding = PaddingValues(12.dp)) {
                        Text(
                            text = "${if (strings.isEnglish) "Downloaded Packs" else "Download ထားသော Pack"}: ${storageSummary.downloadedPackIds.size} (${ThemeStorageSummary.formatBytes(storageSummary.totalCacheBytes)})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${if (strings.isEnglish) "Custom Photos" else "ကိုယ်ပိုင်ဓာတ်ပုံများ"}: ${ThemeStorageSummary.formatBytes(storageSummary.totalPhotoBytes)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    storageSummary.downloadedPackIds.forEach { packId ->
                        val theme = ThemePresets.findById(packId)
                        val bytes = storageSummary.packSizeBytesById[packId] ?: 0L
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${theme.name} (${ThemeStorageSummary.formatBytes(bytes)})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (packId != activeThemeId) {
                                TextButton(onClick = { onRemoveThemePack(packId) }) {
                                    Text(if (strings.isEnglish) "Remove" else "ဖယ်")
                                }
                            } else {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearThemeCache { freed ->
                            statusNotice = if (strings.isEnglish) {
                                "Cleared ${ThemeStorageSummary.formatBytes(freed)} of cached theme packs."
                            } else {
                                "Cache ${ThemeStorageSummary.formatBytes(freed)} ကို ရှင်းလင်းပြီးပါပြီ။"
                            }
                        }
                        showStorageDialog = false
                    },
                    modifier = Modifier.testTag("clear_theme_cache_button")
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (strings.isEnglish) "Clear Cache" else "Cache ရှင်းမည်")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStorageDialog = false }) {
                    Text(if (strings.isEnglish) "Close" else "ပိတ်မည်")
                }
            }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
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
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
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
private fun GboardCollapsibleHeader(
    title: String,
    expanded: Boolean,
    showToggle: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (showToggle) Modifier.clickable(onClick = onToggle) else Modifier)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (showToggle) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun Dark3DThemePreviewCard(
    theme: KeyboardTheme,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    val glowBorder = if (isSelected) {
        Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFF8B5CF6)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF3B4D70).copy(alpha = 0.65f), Color(0xFF202C44).copy(alpha = 0.70f)))
    }
    Column(
        modifier = modifier
            .shadow(
                elevation = if (isSelected) 14.dp else 8.dp,
                shape = cardShape,
                ambientColor = if (isSelected) Color(0xFF38BDF8).copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.45f)
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1D2A46), Color(0xFF131B2F))
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = glowBorder,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("theme_card_${theme.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MiniKeyboardPreview(
                theme = theme,
                mode = KeyboardMode.MYANMAR,
                heightDp = 92.dp
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(22.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Active",
                        tint = Color(0xFF041C2B),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color(0xFF7DD3FC) else Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GboardThemeSwatchCard(
    theme: KeyboardTheme,
    label: String?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bgTop = Color(theme.backgroundColor)
    val bgBottom = Color(theme.backgroundSecondaryColor)
    val spaceColor = Color(theme.keyColor).copy(alpha = 0.90f)
    val enterColor = Color(theme.accentColor)
    val cardShape = RoundedCornerShape(16.dp)
    val photoFile = remember(theme.backgroundPhotoPath) {
        theme.backgroundPhotoPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val drawableRes = remember(theme.backgroundDrawableName, photoFile) {
        if (photoFile != null) 0
        else theme.backgroundDrawableName
            ?.takeIf { it.isNotBlank() }
            ?.let { name -> context.resources.getIdentifier(name, "drawable", context.packageName) }
            ?: 0
    }

    Column(
        modifier = modifier.testTag("theme_card_${theme.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(cardShape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    shape = cardShape
                )
                .clickable(onClick = onClick)
        ) {
            if (photoFile != null) {
                AsyncImage(
                    model = remember(photoFile) {
                        ImageRequest.Builder(context)
                            .data(photoFile)
                            .size(320, 200)
                            .allowRgb565(true)
                            .crossfade(false)
                            .build()
                    },
                    contentDescription = theme.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (drawableRes != 0) {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = theme.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Minimal iconic swatch silhouette: bottom spacebar pill + accent enter circle
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(0.28f))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(spaceColor)
                )
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(enterColor)
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF0284C7))
                            )
                        )
                        .border(0.9.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Active",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        if (!label.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StoreSectionHeader(
    title: String,
    actionLabel: String?,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!actionLabel.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun StoreThemeGridCard(
    theme: KeyboardTheme,
    isEnglish: Boolean,
    isSelected: Boolean,
    onApply: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier,
    applyTagSuffix: String = ""
) {
    val tierLabel = if (theme.isPremiumPack) "Premium" else "Free"
    val tierColor = if (theme.isPremiumPack) Color(0xFF7DD3FC) else Color(0xFF86EFAC)
    ProductSurfaceCard(
        onClick = onPreview,
        contentPadding = PaddingValues(10.dp),
        modifier = modifier
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
                } else {
                    Modifier
                }
            )
            .testTag("theme_card_${theme.id}$applyTagSuffix")
    ) {
        Box {
            MiniKeyboardPreview(
                theme = theme,
                mode = KeyboardMode.MYANMAR,
                heightDp = 128.dp
            )
            // Tier Badge (Free / Premium)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xEA0F172A))
                    .border(0.9.dp, tierColor.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tierLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = tierColor
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = theme.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = theme.category.label(isEnglish),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Raised 3D Secondary Pill: Preview (48.dp min touch target)
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .weight(1f)
                    .clip(CircleShape)
                    .background(Color(0xFF0E1628))
                    .padding(bottom = 2.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF23324F), Color(0xFF162038))))
                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.42f), CircleShape)
                    .clickable(onClick = onPreview)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEnglish) "Preview" else "ကြည့်ရန်",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE0F2FE),
                    maxLines = 1
                )
            }

            // Raised 3D Primary Pill: Apply / Selected (48.dp min touch target)
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .weight(1.1f)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF047857) else Color(0xFF4338CA))
                    .padding(bottom = 2.5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF059669)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFFA855F7)))
                        }
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                    .clickable(onClick = onApply)
                    .padding(horizontal = 6.dp)
                    .testTag("apply_theme_${theme.id}$applyTagSuffix"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (isSelected) {
                            if (isEnglish) "Selected" else "သုံးနေ"
                        } else {
                            if (isEnglish) "Apply" else "သုံးမည်"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeEditorScreen(
    initialTheme: KeyboardTheme,
    onImportPhoto: (Uri, (String?) -> Unit) -> Unit,
    onSaveAndApply: (KeyboardTheme) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onImportSticker: (Uri, (String?) -> Unit) -> Unit = onImportPhoto,
    onImportKeyImage: (Uri, (String?) -> Unit) -> Unit = onImportPhoto,
    onSaveOnly: (KeyboardTheme, (KeyboardTheme) -> Unit) -> Unit = { theme, cb ->
        onSaveAndApply(theme)
        cb(theme)
    }
) {
    AdvancedThemeEditorStudio(
        initialTheme = initialTheme,
        onImportPhoto = onImportPhoto,
        onImportSticker = onImportSticker,
        onImportKeyImage = onImportKeyImage,
        onSaveOnly = onSaveOnly,
        onSaveAndApply = onSaveAndApply,
        onBack = onBack,
        modifier = modifier
    )
}

