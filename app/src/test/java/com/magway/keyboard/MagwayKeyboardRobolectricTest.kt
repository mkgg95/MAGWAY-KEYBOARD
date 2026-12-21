package com.magway.keyboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.test.core.app.ApplicationProvider
import com.magway.keyboard.data.BackupManager
import com.magway.keyboard.data.PersonalWordEntity
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeBackdropStyle
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemeFontWeight
import com.magway.keyboard.theme.ThemePresets
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MagwayKeyboardRobolectricTest {

    @Test
    fun `package identity and resources match specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.magway.keyboard", context.packageName)
        assertEquals("မကွေးကီးဘုတ်", context.getString(R.string.app_name))
        assertEquals("MAGWAY KEYBOARD", context.getString(R.string.app_name_en))
    }

    @Test
    fun `manifest registers native InputMethodService and omits Internet permission`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(
            context.packageName,
            PackageManager.GET_SERVICES or PackageManager.GET_PERMISSIONS
        )

        val requestedPerms = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertFalse("Offline keyboard must not request INTERNET permission", requestedPerms.contains(Manifest.permission.INTERNET))
        assertTrue(requestedPerms.contains(Manifest.permission.VIBRATE))
        assertTrue(requestedPerms.contains(Manifest.permission.RECORD_AUDIO))
        assertTrue(requestedPerms.contains(Manifest.permission.ACCESS_NETWORK_STATE))

        val imeService = pkgInfo.services?.firstOrNull {
            it.name == "com.magway.keyboard.keyboard.MagwayInputMethodService"
        }
        assertTrue("MagwayInputMethodService must be registered in manifest", imeService != null)
        assertEquals(Manifest.permission.BIND_INPUT_METHOD, imeService?.permission)
    }

    @Test
    fun `backup manager round trips extended settings and custom themes`() {
        val settings = KeyboardSettings(
            appUiLanguage = "en",
            selectedThemeId = "custom_test_1",
            favoriteThemeIds = listOf("liquid_3d_glass"),
            recentThemeIds = listOf("liquid_3d_glass", "amoled_obsidian"),
            voiceLanguageCode = "en-US",
            toolbarItems = listOf("VOICE", "CURSOR", "EMOJI"),
            performanceMode = true,
            enabledLanguages = listOf("my", "en", "fr", "ru")
        )
        val customTheme = KeyboardTheme(
            id = "custom_test_1",
            name = "Custom Studio Test",
            nameMy = "Custom Studio Test",
            isBuiltIn = false,
            category = ThemeCategory.CUSTOM,
            backgroundColor = 0xFF101828,
            backgroundSecondaryColor = 0xFF1D2939,
            backgroundBlurDp = 10f,
            backgroundDimAlpha = 0.55f,
            backgroundCropCenter = false,
            keyColor = 0xFF344054,
            keySecondaryColor = 0xFF283446,
            keyBorderColor = 0x55FFFFFF,
            keyBorderWidthDp = 1.5f,
            specialKeyColor = 0xFF1D2939,
            toolbarColor = 0xFF0C111D,
            keyTextColor = 0xFFF9FAFB,
            secondaryLabelColor = 0xFFD0D5DD,
            accentColor = 0xFF38BDF8,
            pressedKeyColor = 0xFF0284C7,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.HEX_GAMING,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backdropStyle = ThemeBackdropStyle.CYBERPUNK_GRID,
            pressAnimation = KeyPressAnimationStyle.NEON_PULSE,
            isGlassEnabled = false
        )
        val words = listOf(PersonalWordEntity(id = 1, word = "မကွေး", shortcut = "mg", frequency = 3))

        val json = BackupManager.serializeToJson(settings, words, listOf(customTheme))
        val parsed = BackupManager.parseFromJson(json).getOrNull()
        assertNotNull(parsed)
        parsed!!

        assertEquals("en", parsed.settings.appUiLanguage)
        assertEquals("en-US", parsed.settings.voiceLanguageCode)
        assertEquals(listOf("VOICE", "CURSOR", "EMOJI"), parsed.settings.toolbarItems)
        assertTrue(parsed.settings.performanceMode)
        assertEquals(listOf("my", "en", "fr", "ru"), parsed.settings.enabledLanguages)

        assertEquals(1, parsed.personalWords.size)
        assertEquals("မကွေး", parsed.personalWords.first().word)

        assertEquals(1, parsed.customThemes.size)
        val restoredTheme = parsed.customThemes.first()
        assertEquals(KeyShapeStyle.HEX_GAMING, restoredTheme.keyShape)
        assertEquals(ThemeFontWeight.SEMIBOLD, restoredTheme.fontWeight)
        assertEquals(ThemeBackdropStyle.CYBERPUNK_GRID, restoredTheme.backdropStyle)
        assertEquals(KeyPressAnimationStyle.NEON_PULSE, restoredTheme.pressAnimation)
        assertEquals(10f, restoredTheme.backgroundBlurDp, 0.01f)
        assertEquals(0.55f, restoredTheme.backgroundDimAlpha, 0.01f)
        assertFalse(restoredTheme.backgroundCropCenter)
        assertEquals(1.5f, restoredTheme.keyBorderWidthDp, 0.01f)
        assertFalse(restoredTheme.isGlassEnabled)

        assertTrue(VoiceTypingManager.mapErrorMessage(SpeechRecognizer.ERROR_NETWORK).isNotBlank())
        assertTrue(VoiceTypingManager.mapErrorMessage(SpeechRecognizer.ERROR_NO_MATCH).isNotBlank())
    }

    @Test
    fun `theme repository downloads theme pack tracks bytes and clears non-active cache`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        val repo = app.themeRepository

        val packTheme = ThemePresets.all.first { it.isPremiumPack }
        val otherPack = ThemePresets.all.last { it.isPremiumPack && it.id != packTheme.id }

        val downloadedBytes = repo.downloadThemePack(packTheme).getOrThrow()
        assertTrue(downloadedBytes > 100L)
        repo.downloadThemePack(otherPack).getOrThrow()

        repo.applyTheme(packTheme.id)
        repo.refreshStorageSummary()
        val beforeClear = repo.storageSummaryFlow.value
        assertTrue(beforeClear.downloadedPackIds.contains(packTheme.id))
        assertTrue(beforeClear.downloadedPackIds.contains(otherPack.id))
        assertTrue(beforeClear.totalCacheBytes >= downloadedBytes)

        val freed = repo.clearThemeCache()
        assertTrue(freed > 0L)

        val afterClear = repo.storageSummaryFlow.value
        assertTrue("Active theme pack should stay cached", afterClear.downloadedPackIds.contains(packTheme.id))
        assertFalse("Inactive theme pack should be cleared", afterClear.downloadedPackIds.contains(otherPack.id))
    }

    @Test
    fun `applying any theme persists selection without changing user keyboard language`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        val settingsRepo = app.settingsRepository
        val themeRepo = app.themeRepository

        // User uses Myanmar Unicode and switches to Neon Blue
        settingsRepo.setActiveLanguage("my")
        themeRepo.applyTheme("neon_blue")

        val afterMy = settingsRepo.settingsFlow.first()
        assertEquals("my", afterMy.activeLanguage)
        assertEquals("neon_blue", afterMy.selectedThemeId)
        assertEquals("Neon Blue", themeRepo.activeThemeFlow.first().name)

        // User switches to English and applies Pink Dream -> language stays "en"
        settingsRepo.setActiveLanguage("en")
        themeRepo.applyTheme("pastel_pink")

        val afterEn = settingsRepo.settingsFlow.first()
        assertEquals("en", afterEn.activeLanguage)
        assertEquals("pastel_pink", afterEn.selectedThemeId)
        assertEquals("Pink Dream", themeRepo.activeThemeFlow.first().name)
    }
}
