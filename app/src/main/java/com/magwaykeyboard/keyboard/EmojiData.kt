package com.magwaykeyboard.keyboard

data class EmojiItem(
    val emoji: String,
    val keywords: String,
    val supportsSkinTone: Boolean = false
)

enum class EmojiCategory(val label: String) {
    FAVORITES("အနှစ်သက်ဆုံး"),
    RECENT("မကြာခဏ"),
    SMILEYS("မျက်နှာ"),
    GESTURES("လက်ဟန်"),
    HEARTS("နှလုံးသား"),
    OBJECTS("ယဉ်ကျေးမှု"),
    NATURE_FOOD("သဘာဝ/အစား")
}

object EmojiData {

    val skinTones: List<Pair<String, String>> = listOf(
        "" to "Default",
        "\uD83C\uDFFB" to "Light",
        "\uD83C\uDFFC" to "Med-Light",
        "\uD83C\uDFFD" to "Medium",
        "\uD83C\uDFFE" to "Med-Dark",
        "\uD83C\uDFFF" to "Dark"
    )

    private val skinToneSupportedBase: Set<String> = setOf(
        "👍", "👎", "👌", "✌️", "🤞", "👏", "🙌", "🙏", "💪", "🫶", "👋", "✍️"
    )

    fun applySkinTone(emoji: String, toneModifier: String): String {
        if (toneModifier.isEmpty() || !skinToneSupportedBase.contains(emoji)) return emoji
        val base = emoji.replace("\uFE0F", "")
        return "$base$toneModifier"
    }

    val smileys = listOf(
        EmojiItem("😀", "grin smile happy"),
        EmojiItem("😃", "smile happy joy"),
        EmojiItem("😄", "laugh happy smile"),
        EmojiItem("😁", "grin beam smile"),
        EmojiItem("😆", "laugh haha"),
        EmojiItem("😅", "sweat smile"),
        EmojiItem("😂", "joy laugh tears haha"),
        EmojiItem("🤣", "rofl laugh"),
        EmojiItem("😊", "blush smile warm ပျော် ပြုံး"),
        EmojiItem("😇", "angel innocent"),
        EmojiItem("🙂", "slight smile"),
        EmojiItem("😉", "wink"),
        EmojiItem("😍", "heart eyes love ချစ်"),
        EmojiItem("🥰", "love hearts adore ချစ်"),
        EmojiItem("😘", "kiss love"),
        EmojiItem("😋", "yum delicious စား"),
        EmojiItem("😜", "wink tongue"),
        EmojiItem("🤔", "think hmm တွေး"),
        EmojiItem("🤗", "hug"),
        EmojiItem("😌", "relieved calm"),
        EmojiItem("😴", "sleep tired အိပ်"),
        EmojiItem("🥳", "party celebrate ပျော်"),
        EmojiItem("😎", "cool sunglasses"),
        EmojiItem("😢", "sad cry tear ဝမ်းနည်း"),
        EmojiItem("😭", "cry sob sad ငို"),
        EmojiItem("😤", "angry huff"),
        EmojiItem("😡", "angry mad စိတ်ဆိုး"),
        EmojiItem("😱", "shock surprised"),
        EmojiItem("🥺", "pleading cute"),
        EmojiItem("🙏", "pray please thank you sadhu ကျေးဇူး မင်္ဂလာ သာဓု", supportsSkinTone = true)
    )

    val gestures = listOf(
        EmojiItem("👍", "thumbs up good ok like ကောင်း", supportsSkinTone = true),
        EmojiItem("👎", "thumbs down bad", supportsSkinTone = true),
        EmojiItem("👌", "ok perfect", supportsSkinTone = true),
        EmojiItem("✌️", "peace victory", supportsSkinTone = true),
        EmojiItem("🤞", "fingers crossed luck", supportsSkinTone = true),
        EmojiItem("👏", "clap applause လက်ခုပ်", supportsSkinTone = true),
        EmojiItem("🙌", "celebrate hands", supportsSkinTone = true),
        EmojiItem("🤝", "handshake deal"),
        EmojiItem("🙏", "pray thanks namaste ကျေးဇူး", supportsSkinTone = true),
        EmojiItem("💪", "strong power muscle", supportsSkinTone = true),
        EmojiItem("🫶", "heart hands love ချစ်", supportsSkinTone = true),
        EmojiItem("👋", "wave hello bye မင်္ဂလာ", supportsSkinTone = true),
        EmojiItem("✍️", "write pen ရေး", supportsSkinTone = true),
        EmojiItem("🫡", "salute respect"),
        EmojiItem("🎉", "party confetti celebrate ဂုဏ်ယူ"),
        EmojiItem("🎊", "celebrate party"),
        EmojiItem("✨", "sparkle star shine"),
        EmojiItem("🔥", "fire hot lit မီး")
    )

    val hearts = listOf(
        EmojiItem("❤️", "red heart love ချစ် အချစ်"),
        EmojiItem("🧡", "orange heart"),
        EmojiItem("💛", "yellow heart gold"),
        EmojiItem("💚", "green heart"),
        EmojiItem("💙", "blue heart"),
        EmojiItem("💜", "purple heart"),
        EmojiItem("🤍", "white heart"),
        EmojiItem("🖤", "black heart"),
        EmojiItem("💖", "sparkling heart love ချစ်"),
        EmojiItem("💗", "growing heart"),
        EmojiItem("💓", "beating heart"),
        EmojiItem("💞", "revolving hearts"),
        EmojiItem("💕", "two hearts"),
        EmojiItem("❣️", "heart exclamation"),
        EmojiItem("💔", "broken heart sad"),
        EmojiItem("💯", "100 percent"),
        EmojiItem("⭐", "star ကြယ်"),
        EmojiItem("🌟", "glowing star")
    )

    val objectsAndCulture = listOf(
        EmojiItem("🇲🇲", "myanmar burma flag မြန်မာ"),
        EmojiItem("🏮", "lantern festival"),
        EmojiItem("🪔", "oil lamp light"),
        EmojiItem("🪷", "lotus flower ကြာပန်း"),
        EmojiItem("🛕", "temple pagoda ဘုရား"),
        EmojiItem("📱", "phone mobile ဖုန်း"),
        EmojiItem("💻", "laptop computer"),
        EmojiItem("⌨️", "keyboard ကီးဘုတ်"),
        EmojiItem("📝", "note memo write စာ"),
        EmojiItem("📚", "books study စာအုပ်"),
        EmojiItem("🎵", "music note သီချင်း"),
        EmojiItem("🎶", "music song"),
        EmojiItem("📷", "camera photo ဓာတ်ပုံ"),
        EmojiItem("🎁", "gift present လက်ဆောင်"),
        EmojiItem("🏆", "trophy win ဆု"),
        EmojiItem("⚽", "football soccer ဘောလုံး"),
        EmojiItem("🚗", "car travel ကား"),
        EmojiItem("✈️", "airplane travel")
    )

    val natureAndFood = listOf(
        EmojiItem("🌸", "cherry blossom flower ပန်း"),
        EmojiItem("🌺", "hibiscus flower ပန်း"),
        EmojiItem("🌻", "sunflower နေကြာ"),
        EmojiItem("🌹", "rose flower နှင်းဆီ"),
        EmojiItem("🌿", "leaf green nature"),
        EmojiItem("☀️", "sun sunny နေ"),
        EmojiItem("🌙", "moon night လ"),
        EmojiItem("🌧️", "rain weather မိုး"),
        EmojiItem("🌈", "rainbow"),
        EmojiItem("🍚", "rice food ထမင်း"),
        EmojiItem("🍜", "noodle mohinga food မုန့်ဟင်းခါး ခေါက်ဆွဲ"),
        EmojiItem("☕", "coffee tea ကော်ဖီ"),
        EmojiItem("🍵", "green tea laphet လက်ဖက်ရည်"),
        EmojiItem("🍰", "cake dessert ကိတ်"),
        EmojiItem("🍉", "watermelon fruit ဖရဲသီး"),
        EmojiItem("🥭", "mango fruit သရက်သီး"),
        EmojiItem("🍌", "banana fruit ငှက်ပျောသီး"),
        EmojiItem("🥤", "drink juice")
    )

    val allItems: List<EmojiItem> = smileys + gestures + hearts + objectsAndCulture + natureAndFood

    fun forCategory(
        category: EmojiCategory,
        recent: List<String>,
        favorites: List<String> = emptyList(),
        skinTone: String = ""
    ): List<String> {
        return when (category) {
            EmojiCategory.FAVORITES -> favorites.ifEmpty { listOf("❤️", "🙏", "😊", "👍", "✨", "🇲🇲") }
            EmojiCategory.RECENT -> recent.ifEmpty { listOf("😊", "🙏", "❤️", "👍", "😂", "🌸", "🇲🇲", "✨") }
            EmojiCategory.SMILEYS -> smileys.map { applySkinTone(it.emoji, skinTone) }
            EmojiCategory.GESTURES -> gestures.map { applySkinTone(it.emoji, skinTone) }
            EmojiCategory.HEARTS -> hearts.map { it.emoji }
            EmojiCategory.OBJECTS -> objectsAndCulture.map { it.emoji }
            EmojiCategory.NATURE_FOOD -> natureAndFood.map { it.emoji }
        }
    }

    fun search(query: String, skinTone: String = ""): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allItems.map { applySkinTone(it.emoji, skinTone) }
        return allItems.filter { it.keywords.contains(q) }.map { applySkinTone(it.emoji, skinTone) }.distinct()
    }

    fun suggestForText(token: String, skinTone: String = "", limit: Int = 2): List<String> {
        val q = token.trim().lowercase()
        if (q.length < 2) return emptyList()
        return allItems
            .filter { item ->
                item.keywords.split(" ").any { kw -> kw == q || (q.length >= 3 && kw.startsWith(q)) }
            }
            .map { applySkinTone(it.emoji, skinTone) }
            .distinct()
            .take(limit)
    }
}
