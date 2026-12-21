package com.magway.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.magway.keyboard.keyboard.KeyboardMode
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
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
import kotlin.math.roundToInt

@Composable
fun ThemeGalleryScreen(
    allThemes: List<KeyboardTheme>,
    activeThemeId: String,
    favoriteThemeIds: List<String>,
    recentThemeIds: List<String>,
    storageSummary: ThemeStorageSummary = ThemeStorageSummary(),
    onApplyTheme: (String) -> Unit,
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
    val promoKeyboardTheme = remember(allThemes) {
        allThemes.firstOrNull { it.id == "purple_galaxy" }
            ?: allThemes.firstOrNull { it.id == "neon_blue" }
            ?: allThemes.first()
    }

    val popularSectionThemes = remember(allThemes) {
        allThemes.filter { it.isBuiltIn && it.isPopular }.take(2)
    }
    val natureSectionThemes = remember(allThemes) {
        allThemes.filter { it.isBuiltIn && it.category == ThemeCategory.NATURE_CALM }.take(2)
    }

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
    val storeThemes = filteredThemes.filter { it.isBuiltIn }
    val totalStorageUsed = storageSummary.totalCacheBytes + storageSummary.totalPhotoBytes

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val gridColumns = if (maxWidth >= 720.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Header Bar matching Screen 3 (<- Theme Store  [Search] [Storage])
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
                            text = strings.themeGalleryTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showSearchBar = !showSearchBar },
                            modifier = Modifier.testTag("theme_search_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Themes",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable { showStorageDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("theme_storage_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = "Theme Storage",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = ThemeStorageSummary.formatBytes(totalStorageUsed),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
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

                    // Tactile Raised 3D Category Filter Pills with smooth horizontal scrolling
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        storeTabs.forEach { cat ->
                            val isSel = selectedCategory == cat
                            val pillTop by animateColorAsState(
                                targetValue = if (isSel) Color(0xFF567DB5) else Color(0xFFFFFFFF),
                                animationSpec = tween(200),
                                label = "cat_top_${cat.name}"
                            )
                            val pillBottom by animateColorAsState(
                                targetValue = if (isSel) MaterialTheme.colorScheme.primary else Color(0xFFF3F6FA),
                                animationSpec = tween(200),
                                label = "cat_bot_${cat.name}"
                            )
                            val pillLip by animateColorAsState(
                                targetValue = if (isSel) Color(0xFF2C4B7B) else Color(0xFFCBD5E1),
                                animationSpec = tween(200),
                                label = "cat_lip_${cat.name}"
                            )
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .shadow(
                                        elevation = if (isSel) 4.dp else 2.dp,
                                        shape = CircleShape,
                                        ambientColor = Color(0xFF475569).copy(alpha = 0.16f)
                                    )
                                    .clip(CircleShape)
                                    .background(pillLip)
                                    .padding(bottom = if (isSel) 2.5.dp else 2.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(pillTop, pillBottom)))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSel) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.85f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.label(strings.isEnglish),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Calm Soft Slate-Blue & Muted Teal Hero Banner Card (non-glaring)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF2C4B7B))
                            .padding(bottom = 3.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF3E649E),
                                        Color(0xFF5276AB),
                                        Color(0xFF4A8EA3)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1.15f)) {
                                Text(
                                    text = if (strings.isEnglish) "Premium Themes" else "Premium Themes",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (strings.isEnglish) {
                                        "Make your keyboard more beautiful!"
                                    } else {
                                        "သင့်ကီးဘုတ်ကို ပိုမိုလှပစေဖို့ စိတ်ကြိုက်ဖန်တီးပါ"
                                    },
                                    color = Color.White.copy(alpha = 0.90f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2C4B7B).copy(alpha = 0.85f))
                                            .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape)
                                            .clickable { selectedCategory = ThemeCategory.PREMIUM }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (strings.isEnglish) "Explore" else "ကြည့်မည်",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f))
                                            .clickable(onClick = onCreateCustomTheme)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("create_custom_theme_button"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Brush, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "DIY",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable { importThemeLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("import_theme_button"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.FolderOpen, contentDescription = "Import Theme", tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.85f)
                                    .graphicsLayer {
                                        rotationZ = -8f
                                        scaleX = 0.96f
                                        scaleY = 0.96f
                                    }
                            ) {
                                MiniKeyboardPreview(
                                    theme = promoKeyboardTheme,
                                    mode = KeyboardMode.MYANMAR,
                                    heightDp = 110.dp
                                )
                            }
                        }
                    }

                    if (statusNotice != null) {
                        Spacer(modifier = Modifier.height(8.dp))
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

            // 2. Popular Themes & Nature Themes spotlight rows (Screen 3) when viewing ALL without search
            if (selectedCategory == ThemeCategory.ALL && searchQuery.isBlank()) {
                if (popularSectionThemes.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.widthIn(max = 760.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StoreSectionHeader(
                                title = if (strings.isEnglish) "Popular Themes" else "လူကြိုက်များ Theme များ",
                                actionLabel = if (strings.isEnglish) "See All" else "အားလုံး",
                                onSeeAll = { selectedCategory = ThemeCategory.POPULAR }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                popularSectionThemes.forEach { theme ->
                                    StoreThemeGridCard(
                                        theme = theme,
                                        isEnglish = strings.isEnglish,
                                        isSelected = theme.id == activeThemeId,
                                        onApply = { onApplyTheme(theme.id) },
                                        onPreview = { previewTarget = theme },
                                        modifier = Modifier.weight(1f),
                                        applyTagSuffix = "_popular"
                                    )
                                }
                            }
                        }
                    }
                }

                if (natureSectionThemes.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.widthIn(max = 760.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StoreSectionHeader(
                                title = if (strings.isEnglish) "Nature Themes" else "သဘာဝ Theme များ",
                                actionLabel = if (strings.isEnglish) "See All" else "အားလုံး",
                                onSeeAll = { selectedCategory = ThemeCategory.NATURE_CALM }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                natureSectionThemes.forEach { theme ->
                                    StoreThemeGridCard(
                                        theme = theme,
                                        isEnglish = strings.isEnglish,
                                        isSelected = theme.id == activeThemeId,
                                        onApply = { onApplyTheme(theme.id) },
                                        onPreview = { previewTarget = theme },
                                        modifier = Modifier.weight(1f),
                                        applyTagSuffix = "_nature"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Empty State
            if (filteredThemes.isEmpty()) {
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
                                    "Tap any theme to preview & favorite it, or tap DIY to design your own."
                                } else {
                                    "Theme ကတ်ကို နှိပ်၍ စမ်းသပ်/Favorite လုပ်နိုင်ပြီး DIY ဖြင့် ကိုယ်ပိုင်ဖန်တီးနိုင်ပါသည်။"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 4. Custom / Photo Themes Section
            if (customThemes.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        StoreSectionHeader(
                            title = if (strings.isEnglish) "My Custom Themes (${customThemes.size})" else "ကိုယ်ပိုင် Theme များ (${customThemes.size})",
                            actionLabel = if (strings.isEnglish) "+ Create" else "+ အသစ်",
                            onSeeAll = onCreateCustomTheme
                        )
                    }
                }

                items(customThemes.chunked(gridColumns), key = { row -> "custom_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            StoreThemeGridCard(
                                theme = theme,
                                isEnglish = strings.isEnglish,
                                isSelected = theme.id == activeThemeId,
                                onApply = { onApplyTheme(theme.id) },
                                onPreview = { previewTarget = theme },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(gridColumns - rowThemes.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 5. All / Filtered Store Grid
            if (storeThemes.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.widthIn(max = 760.dp)) {
                        StoreSectionHeader(
                            title = if (strings.isEnglish) {
                                "${selectedCategory.label(true)} Themes (${storeThemes.size})"
                            } else {
                                "${selectedCategory.label(false)} (${storeThemes.size})"
                            },
                            actionLabel = null,
                            onSeeAll = {}
                        )
                    }
                }

                items(storeThemes.chunked(gridColumns), key = { row -> "store_${row.joinToString("_") { it.id }}" }) { rowThemes ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            StoreThemeGridCard(
                                theme = theme,
                                isEnglish = strings.isEnglish,
                                isSelected = theme.id == activeThemeId,
                                onApply = { onApplyTheme(theme.id) },
                                onPreview = { previewTarget = theme },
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

    // Interactive Preview & Studio Dialog
    previewTarget?.let { theme ->
        val isDownloaded = !theme.isPremiumPack || storageSummary.downloadedPackIds.contains(theme.id)
        val isSelected = theme.id == activeThemeId
        val isFav = favoriteThemeIds.contains(theme.id)

        AlertDialog(
            onDismissRequest = { previewTarget = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${theme.category.label(strings.isEnglish)} • ${theme.backdropStyle.label(strings.isEnglish)} • ${storageSummary.formattedSizeFor(theme)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onToggleFavoriteTheme(theme.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InteractiveKeyboardPreview(theme = theme)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            height = 40.dp
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (theme.isBuiltIn) "Studio" else "Edit")
                        }
                        Secondary3DButton(
                            onClick = {
                                onDuplicateTheme(theme)
                                previewTarget = null
                            },
                            height = 40.dp
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                        Secondary3DButton(
                            onClick = {
                                exportTarget = theme
                                exportThemeLauncher.launch("${theme.name.lowercase().replace(' ', '_')}.json")
                            },
                            height = 40.dp
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export")
                        }
                        if (!theme.isBuiltIn) {
                            Secondary3DButton(
                                onClick = {
                                    previewTarget = null
                                    renameTarget = theme
                                    renameText = theme.name
                                },
                                height = 40.dp
                            ) { Text("Rename") }
                            Secondary3DButton(
                                onClick = {
                                    previewTarget = null
                                    deleteTarget = theme
                                },
                                height = 40.dp
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!isDownloaded) {
                            onDownloadThemePack(theme) { onApplyTheme(theme.id) }
                        } else {
                            onApplyTheme(theme.id)
                        }
                        previewTarget = null
                    },
                    modifier = Modifier.testTag("preview_apply_theme_button")
                ) {
                    Text(
                        when {
                            isSelected -> if (strings.isEnglish) "Active Theme" else "အသုံးပြုနေသည်"
                            !isDownloaded -> if (strings.isEnglish) "Download & Apply" else "Download ၍ Apply"
                            else -> if (strings.isEnglish) "Apply to Keyboard" else "ကီးဘုတ်တွင် အသုံးပြုမည်"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { previewTarget = null }) {
                    Text(if (strings.isEnglish) "Close" else "ပိတ်မည်")
                }
            }
        )
    }

    if (showStorageDialog) {
        AlertDialog(
            onDismissRequest = { showStorageDialog = false },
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
    val tierBg = if (theme.isPremiumPack) MaterialTheme.colorScheme.primaryContainer else StatusSuccess.copy(alpha = 0.14f)
    val tierColor = if (theme.isPremiumPack) MaterialTheme.colorScheme.primary else StatusSuccess
    ProductSurfaceCard(
        onClick = onPreview,
        contentPadding = PaddingValues(10.dp),
        modifier = modifier
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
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
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                    .border(0.8.dp, tierColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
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
            // Raised 3D Preview action (never auto-applies)
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFCBD5E1))
                    .padding(bottom = 2.5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9))))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .clickable(onClick = onPreview)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isEnglish) "Preview" else "ကြည့်ရန်",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }

            // Raised 3D Apply / Selected action
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 42.dp)
                    .weight(1.1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFF1F7457) else Color(0xFF2C4B7B))
                    .padding(bottom = 2.5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) {
                            Brush.verticalGradient(listOf(Color(0xFF3CB087), StatusSuccess))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFF567DB5), MaterialTheme.colorScheme.primary))
                        }
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(12.dp))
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
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = if (isSelected) {
                            if (isEnglish) "Selected" else "သုံးနေ"
                        } else {
                            if (isEnglish) "Apply" else "သုံးမည်"
                        },
                        style = MaterialTheme.typography.labelSmall,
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
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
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
    var interactivePreview by remember { mutableStateOf(true) }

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
        0xFF0B1220, 0xFF000000, 0xFF0E1015, 0xFF140A26, 0xFF0A1E3A,
        0xFF0F2922, 0xFF1E1B4B, 0xFF24090B, 0xFFFCE7F3, 0xFFF8FAFC
    )
    val keyPalette = listOf(
        0xFF1E2D4A, 0xFF111111, 0xFF232834, 0xFF2D1654, 0xFF1B457A,
        0xFF1C3B31, 0xFF361115, 0xFFFFFFFF, 0xFFFFF5FA, 0xFFE2E8F0
    )
    val borderPalette = listOf<Long>(
        0x26FFFFFFL, 0x66BAE6FDL, 0xCC00F5D4L, 0x99FBBF24L, 0xFFF472B6L, 0xFF111827L
    )
    val textPalette = listOf(
        0xFFF8FAFC, 0xFFFDE68A, 0xFF38BDF8, 0xFFC084FC,
        0xFF0F172A, 0xFF500724, 0xFF10B981, 0xFF1E293B
    )
    val accentPalette = listOf(
        0xFF1652F0, 0xFF38BDF8, 0xFFF59E0B, 0xFFC084FC,
        0xFFEC4899, 0xFF10B981, 0xFFF43F5E, 0xFFD97706
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.titleThemeEditor,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TertiaryTextButton(onClick = { interactivePreview = !interactivePreview }) {
                            Text(if (interactivePreview) "Compact" else "Live Test")
                        }
                        TertiaryTextButton(onClick = { draft = defaultDraft }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (interactivePreview) {
                    InteractiveKeyboardPreview(theme = draft)
                } else {
                    MiniKeyboardPreview(theme = draft)
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                ProductSurfaceCard {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it, nameMy = it) },
                        label = { Text("Theme Name") },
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
                            Text(if (strings.isEnglish) "Pick Photo Background" else "ဓာတ်ပုံနောက်ခံ ရွေးရန်")
                        }
                        if (!draft.backgroundPhotoPath.isNullOrBlank()) {
                            Secondary3DButton(
                                onClick = { draft = draft.copy(backgroundPhotoPath = null) }
                            ) {
                                Text(if (strings.isEnglish) "Remove" else "ဖယ်မည်")
                            }
                        }
                    }
                    if (!draft.backgroundPhotoPath.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Center Crop Photo", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = draft.backgroundCropCenter,
                                onCheckedChange = { draft = draft.copy(backgroundCropCenter = it) }
                            )
                        }
                        ThemeSlider("Photo Blur", draft.backgroundBlurDp, 0f..16f, suffix = "dp") {
                            draft = draft.copy(backgroundBlurDp = it)
                        }
                        ThemeSlider("Photo Dim Overlay", draft.backgroundDimAlpha, 0f..0.85f) {
                            draft = draft.copy(backgroundDimAlpha = it)
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Backdrop Style & Key Animation" else "နောက်ခံ Effect နှင့် Animation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeBackdropStyle.entries.forEach { effect ->
                            val selected = draft.backdropStyle == effect
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { draft = draft.copy(backdropStyle = effect) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = effect.label(strings.isEnglish),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (strings.isEnglish) "Key Press Animation" else "ခလုတ်နှိပ် Animation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeyPressAnimationStyle.entries.forEach { anim ->
                            val selected = draft.pressAnimation == anim
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { draft = draft.copy(pressAnimation = anim) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = anim.label(strings.isEnglish),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                ProductSurfaceCard {
                    ColorSwatchRow("Background Color", bgPalette, draft.backgroundColor) { col ->
                        draft = draft.copy(backgroundColor = col, backgroundSecondaryColor = col, toolbarColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Toolbar Color", bgPalette, draft.toolbarColor) { col ->
                        draft = draft.copy(toolbarColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Key Color", keyPalette, draft.keyColor) { col ->
                        draft = draft.copy(keyColor = col, keySecondaryColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Key Border Color", borderPalette, draft.keyBorderColor) { col ->
                        draft = draft.copy(keyBorderColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Text Color", textPalette, draft.keyTextColor) { col ->
                        draft = draft.copy(keyTextColor = col, secondaryLabelColor = col)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorSwatchRow("Accent / Enter Color", accentPalette, draft.accentColor) { col ->
                        draft = draft.copy(accentColor = col, pressedKeyColor = col)
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Key Shape & Font Weight" else "ခလုတ်ပုံစံနှင့် စာလုံးအထူ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeyShapeStyle.entries.forEach { shape ->
                            val selected = draft.keyShape == shape
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { draft = draft.copy(keyShape = shape) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shape.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeFontWeight.entries.forEach { fw ->
                            val selected = draft.fontWeight == fw
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { draft = draft.copy(fontWeight = fw) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fw.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                ProductSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3D Glassmorphism Highlight", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = draft.isGlassEnabled,
                            onCheckedChange = { draft = draft.copy(isGlassEnabled = it) }
                        )
                    }
                    ThemeSlider("Background Opacity", draft.backgroundOpacity, 0.35f..1.0f) {
                        draft = draft.copy(backgroundOpacity = it)
                    }
                    ThemeSlider("Key Opacity", draft.keyOpacity, 0.30f..1.0f) {
                        draft = draft.copy(keyOpacity = it)
                    }
                    ThemeSlider("Key Corner Radius", draft.cornerRadiusDp, 4f..20f, suffix = "dp") {
                        draft = draft.copy(cornerRadiusDp = it)
                    }
                    ThemeSlider("Border Width", draft.keyBorderWidthDp, 0.4f..2.5f, suffix = "dp") {
                        draft = draft.copy(keyBorderWidthDp = it)
                    }
                    ThemeSlider("Key Size Scale", draft.keySizeScale, 0.85f..1.15f) {
                        draft = draft.copy(keySizeScale = it)
                    }
                    ThemeSlider("Keyboard Height", draft.keyboardHeightDp, 215f..325f, suffix = "dp") {
                        draft = draft.copy(keyboardHeightDp = it)
                    }
                    ThemeSlider("Font Size", draft.fontSizeSp, 15f..24f, suffix = "sp") {
                        draft = draft.copy(fontSizeSp = it)
                    }
                    ThemeSlider("Key Shadow", draft.shadowIntensity, 0f..1f) {
                        draft = draft.copy(shadowIntensity = it)
                    }
                    ThemeSlider("Key Spacing", draft.keySpacingDp, 2f..8f, suffix = "dp") {
                        draft = draft.copy(keySpacingDp = it)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Secondary3DButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (strings.isEnglish) "Cancel" else "ပယ်ဖျက်")
                }
                Primary3DButton(
                    onClick = {
                        val validName = draft.name.trim().ifEmpty { "Custom Theme" }
                        onSaveAndApply(draft.copy(name = validName, nameMy = validName, category = ThemeCategory.CUSTOM))
                    },
                    modifier = Modifier
                        .weight(1.6f)
                        .testTag("save_theme_button")
                ) {
                    Text(if (strings.isEnglish) "Apply Changes ✓" else "ပြောင်းလဲမှု သိမ်းမည် ✓")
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
                            tint = if (hex == 0xFFFFFFFF || hex == 0xFFF8FAFC || hex == 0xFFFCE7F3 || hex == 0xFFFFF5FA || hex == 0xFFFFFBF2 || hex == 0xFFE2E8F0) Color.Black else Color.White,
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
            } else if (suffix == "dp" && value < 5f) {
                "${(value * 10).roundToInt() / 10f}$suffix"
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
