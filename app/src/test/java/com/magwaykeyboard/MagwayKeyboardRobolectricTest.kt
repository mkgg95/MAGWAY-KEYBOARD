package com.magwaykeyboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals("com.magwaykeyboard", context.packageName)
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

        val imeService = pkgInfo.services?.firstOrNull {
            it.name == "com.magwaykeyboard.keyboard.MagwayInputMethodService"
        }
        assertTrue("MagwayInputMethodService must be registered in manifest", imeService != null)
        assertEquals(Manifest.permission.BIND_INPUT_METHOD, imeService?.permission)
    }
}
