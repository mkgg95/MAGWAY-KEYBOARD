package com.magway.keyboard

import com.magway.keyboard.engine.BackspaceHandler
import com.magway.keyboard.engine.UnicodeComposer
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.suggestion.SuggestionEngine
import com.magway.keyboard.keyboard.EmojiCategory
import com.magway.keyboard.keyboard.EmojiData
import com.magway.keyboard.keyboard.KeyType
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.keyboard.KeyboardLayout
import com.magway.keyboard.keyboard.KeyboardMode
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.settings.ThemeStudioExtras
import com.magway.keyboard.theme.BackgroundAdjustments
import com.magway.keyboard.theme.BuiltInSticker
import com.magway.keyboard.theme.DecorationLayer
import com.magway.keyboard.theme.KeyDesignOverride
import com.magway.keyboard.theme.TextEffectConfig
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemeDecoration
import com.magway.keyboard.theme.ThemeEditorHistory
import com.magway.keyboard.theme.ThemePresets
import com.magway.keyboard.theme.resolveKeyOverrideFor
import com.magway.keyboard.ui.appStringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndLanguageTest {

    @Test
    fun curatedThemeStoreHas24UniqueThemesWith4SignatureThemes() {
        assertEquals("Expected curated catalog of 24 built-in themes", 24, ThemePresets.all.size)
        assertEquals(ThemePresets.all.size, ThemePresets.all.map { it.id }.distinct().size)

        // Every design category must remain represented with at least 1 curated theme
        ThemeCategory.designCategories.forEach { category ->
            val count = ThemePresets.all.count { it.category == category }
            assertTrue("Category ${category.name} should have at least 1 built-in theme", count >= 1)
        }

        // Verify the 4 reference-inspired signature themes sit at the top with bundled drawables
        val signatureIds = listOf(
            "japanese_ocean",
            "pink_cute_ribbon",
            "kuromi_inspired_cute",
            "pink_3d_gloss"
        )
        assertEquals(signatureIds, ThemePresets.all.take(4).map { it.id })
        signatureIds.forEach { id ->
            val t = ThemePresets.findById(id)
            assertEquals(id, t.id)
            assertTrue("Signature theme $id must define a backgroundDrawableName", !t.backgroundDrawableName.isNullOrBlank())
            assertTrue("Signature theme $id must be marked featured", t.isFeatured)
        }

        // Verify zero duplicate visual signatures across the entire curated catalog
        val visualSignatures = ThemePresets.all.map { t ->
            "${t.backgroundColor}_${t.keyColor}_${t.accentColor}_${t.backdropStyle}_${t.backgroundDrawableName ?: ""}"
        }.distinct()
        assertEquals(
            "Every curated theme must have a distinct visual signature",
            ThemePresets.all.size,
            visualSignatures.size
        )

        // Verify key store sections return themes
        val requiredNonEmptyTabs = listOf(
            ThemeCategory.ALL,
            ThemeCategory.FEATURED,
            ThemeCategory.POPULAR,
            ThemeCategory.NEW,
            ThemeCategory.FREE,
            ThemeCategory.PREMIUM,
            ThemeCategory.TACTILE_3D,
            ThemeCategory.GLASS_CRYSTAL,
            ThemeCategory.CUTE_PLAYFUL,
            ThemeCategory.ANIME,
            ThemeCategory.NATURE_CALM,
            ThemeCategory.MINIMAL_CLEAN,
            ThemeCategory.PREMIUM_DARK,
            ThemeCategory.GRADIENT,
            ThemeCategory.GAMING_RGB,
            ThemeCategory.NEON_CYBER,
            ThemeCategory.SOFT_PASTEL,
            ThemeCategory.MYANMAR_TRADITIONAL
        )
        assertTrue(
            "ThemeCategory.storeFilterTabs must include NEON_CYBER",
            ThemeCategory.storeFilterTabs.contains(ThemeCategory.NEON_CYBER)
        )
        assertTrue(
            "ThemeCategory.storeFilterTabs must include SOFT_PASTEL",
            ThemeCategory.storeFilterTabs.contains(ThemeCategory.SOFT_PASTEL)
        )
        requiredNonEmptyTabs.forEach { tab ->
            val matches = ThemePresets.all.count {
                ThemePresets.matchesStoreTab(it, tab, emptyList(), emptyList())
            }
            assertTrue("Store tab ${tab.name} must contain at least 1 theme", matches >= 1)
        }

        // Verify exact 4-row Gboard Myanmar (Unicode) layout
        val mmUnshiftedRows = KeyboardLayout.rowsFor(mode = KeyboardMode.MYANMAR, shifted = false)
        assertEquals("Myanmar unshifted layout must have 4 rows", 4, mmUnshiftedRows.size)
        assertEquals(listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ"), mmUnshiftedRows[0].map { it.label })
        assertEquals(listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း", "ဒ"), mmUnshiftedRows[1].map { it.label })
        assertEquals(listOf("Shift", "ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ာ", "Del"), mmUnshiftedRows[2].map { it.label })
        assertEquals(listOf("?123", ",", "Lang", "မြန်မာ", ".", "Enter"), mmUnshiftedRows[3].map { it.label })
        val mmFlat = mmUnshiftedRows.flatten()
        assertTrue(mmFlat.any { it.type == KeyType.MODE_SWITCH && it.label == "?123" })
        assertTrue(mmFlat.any { it.type == KeyType.SHIFT })
        assertTrue(mmFlat.any { it.type == KeyType.BACKSPACE })
        assertTrue(mmFlat.any { it.type == KeyType.LANGUAGE_SWITCH })
        assertTrue(mmFlat.any { it.type == KeyType.SPACE && it.label == "မြန်မာ" })
        assertTrue(mmFlat.any { it.type == KeyType.ENTER })

        val mmShiftedRows = KeyboardLayout.rowsFor(mode = KeyboardMode.MYANMAR, shifted = true)
        assertEquals("Myanmar shifted layout must have 4 rows", 4, mmShiftedRows.size)
        assertEquals(listOf("ဈ", "ဝ", "ဣ", "၎", "ဤ", "၌", "ဥ", "၍", "ဿ", "ဏ", "ဧ"), mmShiftedRows[0].map { it.label })
        assertEquals(listOf("ဗ", "ှ", "ီ", "္", "ွ", "ံ", "ဲ", "ဒ", "ဓ", "ဂ", "ဋ"), mmShiftedRows[1].map { it.label })
        assertEquals(listOf("Shift", "ဇ", "ဌ", "ဃ", "ဠ", "ယ", "ဉ", "ဦ", "Del"), mmShiftedRows[2].map { it.label })
        assertEquals(listOf("?123", ",", "Lang", "မြန်မာ", ".", "Enter"), mmShiftedRows[3].map { it.label })

        // Verify dotted-circle visual formatter keeps raw output clean
        assertTrue(KeyboardLayout.formatKeyDisplayLabel("ျ").startsWith("\u25CC"))
        assertTrue(KeyboardLayout.formatKeyDisplayLabel("ေ").contains("\u25CC"))
        assertEquals("က", KeyboardLayout.formatKeyDisplayLabel("က"))

        // Verify requested long-press slide-to-select alternates & Myanmar symbols return key
        assertEquals(listOf("ခ", "ဂ", "ဃ", "င"), mmFlat.first { it.label == "က" }.longPressOptions)
        assertEquals(listOf("ဆ", "ဇ", "ဈ"), mmFlat.first { it.label == "စ" }.longPressOptions)
        assertEquals(listOf("ထ", "ဒ", "ဓ", "ဏ"), mmFlat.first { it.label == "တ" }.longPressOptions)
        assertEquals(listOf("ဲ", "ံ", "့"), mmFlat.first { it.label == "ေ" }.longPressOptions)
        assertEquals(listOf("ါ", "ံ"), mmFlat.first { it.label == "ာ" }.longPressOptions)
        val yaPinKey = mmFlat.first { it.label == "ျ" }
        assertTrue(yaPinKey.longPressOptions.contains("ျွ"))
        val asatKey = mmFlat.first { it.label == "်" }
        assertTrue(asatKey.longPressOptions.contains("္"))
        val mmSymbolsFlat = KeyboardLayout.rowsFor(
            mode = KeyboardMode.SYMBOLS_1,
            shifted = false,
            useMyanmarDigits = true,
            activeLanguageLabel = "မြန်မာ"
        ).flatten()
        assertTrue(mmSymbolsFlat.any { it.type == KeyType.MODE_SWITCH && it.label == "ကခ" })

        // Verify English QWERTY layout contains all required keys
        val qwertyRows = KeyboardLayout.rowsFor(mode = KeyboardMode.ENGLISH, shifted = true)
        val qwertyFlat = qwertyRows.flatten()
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "A", "S", "D", "F", "G", "H", "J", "K", "L", "Z", "X", "C", "V", "B", "N", "M").forEach { ch ->
            assertTrue("English QWERTY must contain $ch", qwertyFlat.any { it.label == ch })
        }
        assertTrue(qwertyFlat.any { it.type == KeyType.SHIFT })
        assertTrue(qwertyFlat.any { it.type == KeyType.BACKSPACE })
        assertTrue(qwertyFlat.any { it.type == KeyType.MODE_SWITCH })
        assertTrue(qwertyFlat.any { it.type == KeyType.LANGUAGE_SWITCH })
        assertTrue(qwertyFlat.any { it.type == KeyType.SPACE })
        assertTrue(qwertyFlat.any { it.type == KeyType.ENTER })

        // Fallback works cleanly to bright-white & light-blue Material You minimal_white theme
        val fallback = ThemePresets.findById("non_existent_theme_id")
        assertEquals("minimal_white", fallback.id)
        assertEquals(0xFFF2F6FAL, fallback.backgroundColor)
        assertEquals(0xFFFFFFFFL, fallback.keyColor)
        assertEquals(0xFFDCE6F1L, fallback.specialKeyColor)
        assertEquals(0xFF00A3FFL, fallback.accentColor)
    }

    @Test
    fun themeEditorHistorySupportsPushUndoRedoAndReset() {
        val base = ThemePresets.findById("minimal_white")
        val history = ThemeEditorHistory(base)
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)

        val step1 = base.copy(name = "Step 1")
        val step2 = base.copy(name = "Step 2")
        history.push(step1)
        history.push(step2)
        assertTrue(history.canUndo)
        assertFalse(history.canRedo)

        val undone = history.undo()
        assertEquals("Step 1", undone.name)
        assertTrue(history.canRedo)

        val redone = history.redo()
        assertEquals("Step 2", redone.name)
        assertFalse(history.canRedo)

        val reset = history.reset()
        assertEquals(base.name, reset.name)
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)
    }

    @Test
    fun resolveKeyOverrideMatchesSpecificTargetThenLettersFallback() {
        val letterOverride = KeyDesignOverride(backgroundColor = 0xFF112233)
        val spaceOverride = KeyDesignOverride(backgroundColor = 0xFF445566, cornerRadiusDp = 18f)
        val overrides = mapOf(
            "LETTERS" to letterOverride,
            "SPACE" to spaceOverride
        )

        assertEquals(spaceOverride, resolveKeyOverrideFor(overrides, KeyType.SPACE.name, "မြန်မာ"))
        assertEquals(letterOverride, resolveKeyOverrideFor(overrides, KeyType.CHARACTER.name, "က"))
        assertNull(resolveKeyOverrideFor(overrides, KeyType.ENTER.name, "↵"))
    }

    @Test
    fun all17LanguagesAndSymbolLayoutsHaveValidRowsWithSpaceAndEnter() {
        assertEquals(17, KeyboardLanguage.entries.size)
        assertEquals(17, KeyboardLanguage.entries.map { it.code }.distinct().size)

        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.MYANMAR })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.ENGLISH })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.FRENCH })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.SPANISH })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.GERMAN })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.PORTUGUESE })
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.RUSSIAN })

        KeyboardMode.entries.forEach { mode ->
            listOf(false, true).forEach { shifted ->
                listOf(false, true).forEach { numberRow ->
                    val rows = KeyboardLayout.rowsFor(
                        mode = mode,
                        shifted = shifted,
                        numberRowEnabled = numberRow
                    )
                    assertTrue("Mode $mode shifted=$shifted num=$numberRow must not be empty", rows.size >= 4)
                    val flat = rows.flatten()
                    assertTrue("Mode $mode must contain SPACE key", flat.any { it.type == KeyType.SPACE })
                    assertTrue("Mode $mode must contain ENTER key", flat.any { it.type == KeyType.ENTER })
                    assertTrue("Mode $mode must contain BACKSPACE key", flat.any { it.type == KeyType.BACKSPACE })
                }
            }
        }
    }

    @Test
    fun voiceTypingLanguagesAndDefaultSettingsAreValid() {
        val languages = VoiceTypingManager.supportedVoiceLanguages
        assertTrue(languages.any { it.tag == "my-MM" })
        assertTrue(languages.any { it.tag == "en-US" })
        val defaults = KeyboardSettings()
        assertEquals("my", defaults.appUiLanguage)
        assertEquals("my-MM", defaults.voiceLanguageCode)
        assertEquals(listOf("my", "en"), KeyboardLanguage.defaultEnabledCodes)
        assertEquals(listOf("my", "en"), defaults.enabledLanguages)
        assertTrue(defaults.toolbarItems.contains("VOICE"))
        assertFalse(appStringsFor("my").isEnglish)
        assertTrue(appStringsFor("en").isEnglish)

        // Verify Gboard-style NUMBER_PAD layout contains 0..9, math operators, and navigation keys
        val numpadRows = KeyboardLayout.rowsFor(
            mode = KeyboardMode.NUMBER_PAD,
            shifted = false,
            useMyanmarDigits = false,
            activeLanguageLabel = "မြန်မာ"
        )
        assertEquals(4, numpadRows.size)
        val numpadFlat = numpadRows.flatten()
        listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "+", "-", "*", "/", "%", "=", ".").forEach { sym ->
            assertTrue("NUMBER_PAD must contain $sym", numpadFlat.any { it.label == sym })
        }
        assertTrue(numpadFlat.any { it.type == KeyType.SPACE })
        assertTrue(numpadFlat.any { it.type == KeyType.BACKSPACE })
        assertTrue(numpadFlat.any { it.type == KeyType.ENTER })
        assertTrue(numpadFlat.any { it.type == KeyType.MODE_SWITCH && it.targetMode == KeyboardMode.MYANMAR })
        assertTrue(numpadFlat.any { it.type == KeyType.MODE_SWITCH && it.targetMode == KeyboardMode.SYMBOLS_1 })
    }

    @Test
    fun backspaceHandlerDeletesEmojiGraphemeClustersAndViramaStacks() {
        val stacked = "မန္တ"
        assertEquals(2, BackspaceHandler.computeDeleteLength(stacked))

        val flag = "\uD83C\uDDF2\uD83C\uDDF2" // 🇲🇲 Myanmar flag
        assertEquals(flag.length, BackspaceHandler.computeDeleteLength("abc$flag"))

        val zwjFamily = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67" // 👨‍👩‍👧
        assertEquals(zwjFamily.length, BackspaceHandler.computeDeleteLength("Hi $zwjFamily"))
    }

    @Test
    fun emojiCategoriesToolbarItemsAndShanShiftedAreCompleteAndUnique() {
        // 10 standard Emoji categories + Favorites = 11 entries
        assertEquals(11, EmojiCategory.entries.size)
        EmojiCategory.entries.forEach { cat ->
            val items = EmojiData.forCategory(cat, emptyList(), emptyList(), "")
            assertTrue("Emoji category ${cat.name} must not be empty", items.isNotEmpty())
        }
        assertTrue(EmojiData.search("myanmar").contains("🇲🇲"))
        assertTrue(EmojiData.search("ကျေးဇူး").any { it.contains("🙏") })
        assertTrue("Emoji catalog should be comprehensive (got ${EmojiData.allItems.size})", EmojiData.allItems.size >= 500)
        KeyboardLanguage.entries.forEach { lang ->
            assertTrue("Language ${lang.code} must have a country flag", lang.flag.isNotBlank())
        }

        // All requested toolbar actions are registered including COLLAPSE
        listOf("EMOJI", "GIF", "STICKER", "CLIPBOARD", "LANGUAGES", "THEMES", "VOICE", "TRANSLATE", "SETTINGS", "MORE", "COLLAPSE").forEach { id ->
            assertTrue("ALL_TOOLBAR_ITEMS must contain $id", KeyboardSettings.ALL_TOOLBAR_ITEMS.contains(id))
        }
        assertTrue("DEFAULT_TOOLBAR_ITEMS must contain COLLAPSE", KeyboardSettings.DEFAULT_TOOLBAR_ITEMS.contains("COLLAPSE"))
        assertEquals(280, KeyboardSettings().longPressDurationMs)
        assertEquals(16f, com.magway.keyboard.keyboard.KeyboardTouchView.SPACE_CURSOR_STEP_DP, 0.01f)
        assertEquals(380L, com.magway.keyboard.keyboard.KeyboardTouchView.BACKSPACE_INITIAL_DELAY_MS)
        assertEquals(55L, com.magway.keyboard.keyboard.KeyboardTouchView.BACKSPACE_REPEAT_INTERVAL_MS)

        // Shan shifted row 2 has no duplicate keys
        val shanShiftedRow2 = KeyboardLayout.rowsFor(KeyboardMode.SHAN, shifted = true)[1]
        assertEquals(shanShiftedRow2.size, shanShiftedRow2.map { it.label }.distinct().size)

        // Arabic shifted rows have no duplicate keys
        val arabicShiftedChars = KeyboardLayout.rowsFor(KeyboardMode.ARABIC, shifted = true)
            .flatten()
            .filter { it.type == KeyType.CHARACTER }
            .map { it.label }
        assertEquals(
            "Arabic shifted layout must not contain duplicate characters",
            arabicShiftedChars.size,
            arabicShiftedChars.distinct().size
        )

        // Japanese shifted row 3 obeys uppercase state
        val jpShiftedLabels = KeyboardLayout.rowsFor(KeyboardMode.JAPANESE, shifted = true)
            .flatten()
            .map { it.label }
        listOf("Z", "X", "C", "V", "B", "N", "M").forEach { upper ->
            assertTrue("Japanese shifted layout must contain uppercase $upper", jpShiftedLabels.contains(upper))
        }
    }

    @Test
    fun unicodeComposerReordersStackedConsonantsAndDeduplicatesMarks() {
        val htha = UnicodeComposer.compose("ေ", "ဋ္ဌ", true)
        assertEquals(1, htha.deleteBeforeCursor)
        assertEquals("ဋ္ဌေ", htha.commitText)

        val nda = UnicodeComposer.compose("ေ", "ဏ္ဍ", true)
        assertEquals(1, nda.deleteBeforeCursor)
        assertEquals("ဏ္ဍေ", nda.commitText)

        assertEquals("ကိ", UnicodeComposer.normalizeMyanmarText("ကိိ"))
    }

    @Test
    fun glidePathMatchesEnglishAndMyanmarWords() {
        val englishMatches = SuggestionEngine.matchFromPool(
            collapsed = listOf("h", "e", "r", "t", "y", "u", "i", "o", "p", "l", "o"),
            pool = listOf("help", "hello", "home", "world"),
            isMyanmarScript = false
        )
        assertEquals("hello", englishMatches.firstOrNull())

        val myanmarMatches = SuggestionEngine.matchFromPool(
            collapsed = listOf("မ", "င", "်", "ဂ", "လ", "ာ", "ပ", "ါ"),
            pool = listOf("မင်္ဂလာပါ", "နေကောင်းလား", "ကျေးဇူး"),
            isMyanmarScript = true
        )
        assertEquals("မင်္ဂလာပါ", myanmarMatches.firstOrNull())
    }
}
