package com.magway.keyboard.theme

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Non-destructive visual adjustments for any custom or built-in keyboard background image.
 */
data class BackgroundAdjustments(
    val zoom: Float = 1.0f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationDeg: Float = 0f,
    val brightness: Float = 0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f
) {
    val isDefault: Boolean
        get() = zoom == 1.0f &&
            offsetX == 0f &&
            offsetY == 0f &&
            rotationDeg == 0f &&
            brightness == 0f &&
            contrast == 1.0f &&
            saturation == 1.0f

    fun normalized(): BackgroundAdjustments = copy(
        zoom = zoom.coerceIn(1.0f, 3.0f),
        offsetX = offsetX.coerceIn(-1f, 1f),
        offsetY = offsetY.coerceIn(-1f, 1f),
        rotationDeg = rotationDeg.coerceIn(-180f, 180f),
        brightness = brightness.coerceIn(-0.5f, 0.5f),
        contrast = contrast.coerceIn(0.5f, 1.8f),
        saturation = saturation.coerceIn(0f, 2.0f)
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("zoom", zoom.toDouble())
        put("offsetX", offsetX.toDouble())
        put("offsetY", offsetY.toDouble())
        put("rotationDeg", rotationDeg.toDouble())
        put("brightness", brightness.toDouble())
        put("contrast", contrast.toDouble())
        put("saturation", saturation.toDouble())
    }

    companion object {
        fun fromJson(o: JSONObject?): BackgroundAdjustments {
            if (o == null) return BackgroundAdjustments()
            return BackgroundAdjustments(
                zoom = o.optDouble("zoom", 1.0).toFloat(),
                offsetX = o.optDouble("offsetX", 0.0).toFloat(),
                offsetY = o.optDouble("offsetY", 0.0).toFloat(),
                rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                brightness = o.optDouble("brightness", 0.0).toFloat(),
                contrast = o.optDouble("contrast", 1.0).toFloat(),
                saturation = o.optDouble("saturation", 1.0).toFloat()
            ).normalized()
        }
    }
}

/**
 * Optional override applied to a specific key target (e.g., "ENTER", "SPACE", "SHIFT",
 * "BACKSPACE", "MODE", "GLOBE", or an individual key label like "က", "အ", "မြန်မာ").
 */
data class KeyDesignOverride(
    val backgroundColor: Long? = null,
    val secondaryColor: Long? = null,
    val borderColor: Long? = null,
    val borderWidthDp: Float? = null,
    val cornerRadiusDp: Float? = null,
    val backgroundImagePath: String? = null,
    val glossIntensity: Float? = null,
    val textColor: Long? = null
) {
    fun isEmpty(): Boolean =
        backgroundColor == null &&
            secondaryColor == null &&
            borderColor == null &&
            borderWidthDp == null &&
            cornerRadiusDp == null &&
            backgroundImagePath.isNullOrBlank() &&
            glossIntensity == null &&
            textColor == null

    fun toJson(): JSONObject = JSONObject().apply {
        backgroundColor?.let { put("backgroundColor", it) }
        secondaryColor?.let { put("secondaryColor", it) }
        borderColor?.let { put("borderColor", it) }
        borderWidthDp?.let { put("borderWidthDp", it.toDouble()) }
        cornerRadiusDp?.let { put("cornerRadiusDp", it.toDouble()) }
        backgroundImagePath?.takeIf { it.isNotBlank() }?.let { put("backgroundImagePath", it) }
        glossIntensity?.let { put("glossIntensity", it.toDouble()) }
        textColor?.let { put("textColor", it) }
    }

    companion object {
        fun fromJson(o: JSONObject?): KeyDesignOverride? {
            if (o == null) return null
            val override = KeyDesignOverride(
                backgroundColor = if (o.has("backgroundColor")) o.optLong("backgroundColor") else null,
                secondaryColor = if (o.has("secondaryColor")) o.optLong("secondaryColor") else null,
                borderColor = if (o.has("borderColor")) o.optLong("borderColor") else null,
                borderWidthDp = if (o.has("borderWidthDp")) o.optDouble("borderWidthDp").toFloat() else null,
                cornerRadiusDp = if (o.has("cornerRadiusDp")) o.optDouble("cornerRadiusDp").toFloat() else null,
                backgroundImagePath = o.optString("backgroundImagePath", "").takeIf { it.isNotBlank() },
                glossIntensity = if (o.has("glossIntensity")) o.optDouble("glossIntensity").toFloat() else null,
                textColor = if (o.has("textColor")) o.optLong("textColor") else null
            )
            return if (override.isEmpty()) null else override
        }

        fun mapToJson(map: Map<String, KeyDesignOverride>): JSONObject {
            val obj = JSONObject()
            map.forEach { (key, value) ->
                if (!value.isEmpty()) {
                    obj.put(key, value.toJson())
                }
            }
            return obj
        }

        fun mapFromJson(o: JSONObject?): Map<String, KeyDesignOverride> {
            if (o == null) return emptyMap()
            return buildMap {
                val keys = o.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val parsed = fromJson(o.optJSONObject(key))
                    if (parsed != null) {
                        put(key, parsed)
                    }
                }
            }
        }
    }
}

enum class DecorationLayer(val labelEn: String, val labelMy: String) {
    BACKGROUND("Background", "နောက်ခံ"),
    OVER_KEYS("Over Keys", "ခလုတ်ပေါ်"),
    SPACEBAR("Spacebar", "Spacebar");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    companion object {
        fun fromName(name: String): DecorationLayer =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OVER_KEYS
    }
}

/**
 * 100% original copyright-safe built-in sticker decorations drawn cleanly with Compose Canvas.
 */
enum class BuiltInSticker(val key: String, val labelEn: String, val labelMy: String) {
    PINK_BOW("pink_bow", "Pink Bow", "ပန်းရောင်ဖဲကြိုး"),
    LAVENDER_BOW("lavender_bow", "Dark Bow", "ခရမ်းနက်ဖဲကြိုး"),
    SAKURA_BLOSSOM("sakura_blossom", "Blossom", "ချယ်ရီပန်း"),
    OCEAN_WAVE("ocean_wave", "Wave Crest", "ပင်လယ်လှိုင်း"),
    SPARKLE_STAR("sparkle_star", "Sparkle", "ကြယ်တောက်"),
    PASTEL_HEART("pastel_heart", "Heart", "အသည်းပုံ"),
    CRESCENT_MOON("crescent_moon", "Moon", "လခြမ်း"),
    LACE_TRIM("lace_trim", "Lace Ribbon", "ဇာအနားသတ်"),
    CUTE_PAW("cute_paw", "Cute Paw", "ခြေရာလေး"),
    GOTHIC_DIAMOND("gothic_diamond", "Charm Gem", "စိန်အလှဆင်"),
    MINI_CUPCAKE("mini_cupcake", "Cupcake", "ကိတ်မုန့်လေး");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    companion object {
        fun fromKey(key: String?): BuiltInSticker? =
            if (key.isNullOrBlank()) null else entries.firstOrNull { it.key.equals(key, ignoreCase = true) }
    }
}

data class ThemeDecoration(
    val id: String = "dec_${UUID.randomUUID().toString().take(8)}",
    val stickerKey: String? = null,
    val imagePath: String? = null,
    val layer: DecorationLayer = DecorationLayer.OVER_KEYS,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.5f,
    val scale: Float = 1.0f,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1.0f,
    val zOrder: Int = 0
) {
    fun normalized(): ThemeDecoration = copy(
        xNorm = xNorm.coerceIn(0f, 1f),
        yNorm = yNorm.coerceIn(0f, 1f),
        scale = scale.coerceIn(0.3f, 2.6f),
        rotationDeg = rotationDeg.coerceIn(-180f, 180f),
        opacity = opacity.coerceIn(0.05f, 1.0f)
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        stickerKey?.let { put("stickerKey", it) }
        imagePath?.takeIf { it.isNotBlank() }?.let { put("imagePath", it) }
        put("layer", layer.name)
        put("xNorm", xNorm.toDouble())
        put("yNorm", yNorm.toDouble())
        put("scale", scale.toDouble())
        put("rotationDeg", rotationDeg.toDouble())
        put("opacity", opacity.toDouble())
        put("zOrder", zOrder)
    }

    companion object {
        fun fromJson(o: JSONObject?): ThemeDecoration? {
            if (o == null) return null
            val stickerKey = o.optString("stickerKey", "").takeIf { it.isNotBlank() }
            val imagePath = o.optString("imagePath", "").takeIf { it.isNotBlank() }
            if (stickerKey == null && imagePath == null) return null
            return ThemeDecoration(
                id = o.optString("id", "dec_${UUID.randomUUID().toString().take(8)}"),
                stickerKey = stickerKey,
                imagePath = imagePath,
                layer = DecorationLayer.fromName(o.optString("layer", "OVER_KEYS")),
                xNorm = o.optDouble("xNorm", 0.5).toFloat(),
                yNorm = o.optDouble("yNorm", 0.5).toFloat(),
                scale = o.optDouble("scale", 1.0).toFloat(),
                rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                opacity = o.optDouble("opacity", 1.0).toFloat(),
                zOrder = o.optInt("zOrder", 0)
            ).normalized()
        }

        fun listToJson(list: List<ThemeDecoration>): JSONArray {
            val arr = JSONArray()
            list.sortedBy { it.zOrder }.forEach { arr.put(it.toJson()) }
            return arr
        }

        fun listFromJson(arr: JSONArray?): List<ThemeDecoration> {
            if (arr == null) return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    fromJson(arr.optJSONObject(i))?.let { add(it) }
                }
            }.sortedBy { it.zOrder }
        }
    }
}

/**
 * Myanmar-safe keycap label typography effects (shadow & crisp outer stroke).
 */
data class TextEffectConfig(
    val shadowRadiusDp: Float = 0f,
    val shadowAlpha: Float = 0.45f,
    val outlineWidthDp: Float = 0f,
    val outlineColor: Long = 0xFF000000
) {
    val hasShadow: Boolean get() = shadowRadiusDp > 0.1f && shadowAlpha > 0.01f
    val hasOutline: Boolean get() = outlineWidthDp > 0.05f

    fun normalized(): TextEffectConfig = copy(
        shadowRadiusDp = shadowRadiusDp.coerceIn(0f, 8f),
        shadowAlpha = shadowAlpha.coerceIn(0f, 1f),
        outlineWidthDp = outlineWidthDp.coerceIn(0f, 2.2f)
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("shadowRadiusDp", shadowRadiusDp.toDouble())
        put("shadowAlpha", shadowAlpha.toDouble())
        put("outlineWidthDp", outlineWidthDp.toDouble())
        put("outlineColor", outlineColor)
    }

    companion object {
        fun fromJson(o: JSONObject?): TextEffectConfig {
            if (o == null) return TextEffectConfig()
            return TextEffectConfig(
                shadowRadiusDp = o.optDouble("shadowRadiusDp", 0.0).toFloat(),
                shadowAlpha = o.optDouble("shadowAlpha", 0.45).toFloat(),
                outlineWidthDp = o.optDouble("outlineWidthDp", 0.0).toFloat(),
                outlineColor = o.optLong("outlineColor", 0xFF000000)
            ).normalized()
        }
    }
}

/**
 * Bounded Undo / Redo history manager for live Theme Editor drafts.
 */
class ThemeEditorHistory(
    initial: KeyboardTheme,
    private val maxEntries: Int = 30
) {
    private val snapshots = mutableListOf(initial)
    private var cursor = 0
    val baseline: KeyboardTheme = initial

    val current: KeyboardTheme
        get() = snapshots[cursor]

    val canUndo: Boolean
        get() = cursor > 0

    val canRedo: Boolean
        get() = cursor < snapshots.lastIndex

    fun push(next: KeyboardTheme): KeyboardTheme {
        if (next == current) return current
        while (snapshots.lastIndex > cursor) {
            snapshots.removeAt(snapshots.lastIndex)
        }
        snapshots.add(next)
        if (snapshots.size > maxEntries) {
            snapshots.removeAt(0)
        } else {
            cursor++
        }
        cursor = snapshots.lastIndex
        return current
    }

    fun undo(): KeyboardTheme {
        if (canUndo) cursor--
        return current
    }

    fun redo(): KeyboardTheme {
        if (canRedo) cursor++
        return current
    }

    fun reset(): KeyboardTheme {
        snapshots.clear()
        snapshots.add(baseline)
        cursor = 0
        return baseline
    }
}

/**
 * Resolves per-key override by semantic key group ("ENTER", "SPACE", "SHIFT",
 * "BACKSPACE", "MODE", "GLOBE") or exact key label.
 */
fun resolveKeyOverrideFor(
    overrides: Map<String, KeyDesignOverride>,
    keyTypeName: String,
    keyLabel: String
): KeyDesignOverride? {
    if (overrides.isEmpty()) return null
    overrides[keyLabel]?.let { return it }
    val groupKey = when (keyTypeName) {
        "ENTER" -> "ENTER"
        "SPACE" -> "SPACE"
        "SHIFT" -> "SHIFT"
        "BACKSPACE" -> "BACKSPACE"
        "MODE_SWITCH", "KANA_TOGGLE" -> "MODE"
        "LANGUAGE_SWITCH" -> "GLOBE"
        else -> null
    }
    if (groupKey != null) {
        overrides[groupKey]?.let { return it }
    }
    return overrides["LETTERS"]?.takeIf { keyTypeName == "CHARACTER" }
}
