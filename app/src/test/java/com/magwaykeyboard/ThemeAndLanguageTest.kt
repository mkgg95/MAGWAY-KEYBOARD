package com.magwaykeyboard

import com.magwaykeyboard.engine.BackspaceHandler
import com.magwaykeyboard.engine.VoiceTypingManager
import com.magwaykeyboard.keyboard.KeyType
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.keyboard.KeyboardLayout
import com.magwaykeyboard.keyboard.KeyboardMode
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.ThemeCategory
import com.magwaykeyboard.theme.ThemePresets
import com.magwaykeyboard.ui.appStringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndLanguageTest {

    @Test
    fun themeStoreHasAtLeast34UniqueThemesAcrossAllCategoriesAndStyles() {
        assertTrue("Expected at least 34 built-in themes", ThemePresets.all.size >= 34)
        assertEquals(ThemePresets.all.size, ThemePresets.all.map { it.id }.distinct().size)

        ThemeCategory.designCategories.forEach { category ->
            val count = ThemePresets.all.count { it.category == category }
            assertTrue("Category ${category.name} should have at least 2 built-in themes", count >= 2)
        }

        // Verify all 20 explicitly requested Theme Store presets exist with distinct visuals
        val required20ThemeNames = listOf(
            "Neon Blue",
            "Pink Dream",
            "Purple Galaxy",
            "Black Carbon",
            "Ocean Blue",
            "Green Forest",
            "Sunset Orange",
            "Minimal White",
            "Glass Crystal",
            "Lavender Pastel",
            "Rose Gold",
            "Dark AMOLED",
            "3D Liquid Glass",
            "Soft Mint",
            "Cherry Blossom",
            "Midnight Purple",
            "Rainbow Gradient",
            "Transparent Glass",
            "Cute Pastel",
            "Classic Gray"
        )
        val presentByName = ThemePresets.all.associateBy { it.name }
        required20ThemeNames.forEach { expectedName ->
            assertTrue("Missing required theme: $expectedName", presentByName.containsKey(expectedName))
        }
        val visualSignatures = required20ThemeNames.map { name ->
            val t = presentByName.getValue(name)
            "${t.backgroundColor}_${t.keyColor}_${t.accentColor}_${t.backdropStyle}"
        }.distinct()
        assertEquals(
            "Each of the 20 themes must have a distinct visual appearance",
            required20ThemeNames.size,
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
            ThemeCategory.MYANMAR_TRADITIONAL
        )
        requiredNonEmptyTabs.forEach { tab ->
            val matches = ThemePresets.all.count {
                ThemePresets.matchesStoreTab(it, tab, emptyList(), emptyList())
            }
            assertTrue("Store tab ${tab.name} must contain at least 1 theme", matches >= 1)
        }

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

        // Fallback works cleanly
        val fallback = ThemePresets.findById("non_existent_theme_id")
        assertEquals(ThemePresets.all.first().id, fallback.id)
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
        assertTrue(defaults.toolbarItems.contains("VOICE"))
        assertFalse(appStringsFor("my").isEnglish)
        assertTrue(appStringsFor("en").isEnglish)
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
}
