package com.magwaykeyboard.keyboard

data class EmojiItem(
    val emoji: String,
    val keywords: String
)

enum class EmojiCategory(val label: String) {
    RECENT("မကြာခဏ"),
    SMILEYS("မျက်နှာ"),
    GESTURES("လက်ဟန်"),
    HEARTS("နှလုံးသား"),
    OBJECTS("ယဉ်ကျေးမှု"),
    NATURE_FOOD("သဘာဝ/အစား")
}

object EmojiData {

    val smileys = listOf(
        EmojiItem("😀", "grin smile happy"),
        EmojiItem("😃", "smile happy joy"),
        EmojiItem("😄", "laugh happy smile"),
        EmojiItem("😁", "grin beam smile"),
        EmojiItem("😆", "laugh haha"),
        EmojiItem("😅", "sweat smile"),
        EmojiItem("😂", "joy laugh tears haha"),
        EmojiItem("🤣", "rofl laugh"),
        EmojiItem("😊", "blush smile warm"),
        EmojiItem("😇", "angel innocent"),
        EmojiItem("🙂", "slight smile"),
        EmojiItem("😉", "wink"),
        EmojiItem("😍", "heart eyes love"),
        EmojiItem("🥰", "love hearts adore"),
        EmojiItem("😘", "kiss love"),
        EmojiItem("😋", "yum delicious"),
        EmojiItem("😜", "wink tongue"),
        EmojiItem("🤔", "think hmm"),
        EmojiItem("🤗", "hug"),
        EmojiItem("😌", "relieved calm"),
        EmojiItem("😴", "sleep tired"),
        EmojiItem("🥳", "party celebrate"),
        EmojiItem("😎", "cool sunglasses"),
        EmojiItem("😢", "sad cry tear"),
        EmojiItem("😭", "cry sob sad"),
        EmojiItem("😤", "angry huff"),
        EmojiItem("😡", "angry mad"),
        EmojiItem("😱", "shock surprised"),
        EmojiItem("🥺", "pleading cute"),
        EmojiItem("🙏", "pray please thank you sadhu")
    )

    val gestures = listOf(
        EmojiItem("👍", "thumbs up good ok like"),
        EmojiItem("👎", "thumbs down bad"),
        EmojiItem("👌", "ok perfect"),
        EmojiItem("✌️", "peace victory"),
        EmojiItem("🤞", "fingers crossed luck"),
        EmojiItem("👏", "clap applause"),
        EmojiItem("🙌", "celebrate hands"),
        EmojiItem("🤝", "handshake deal"),
        EmojiItem("🙏", "pray thanks namaste"),
        EmojiItem("💪", "strong power muscle"),
        EmojiItem("🫶", "heart hands love"),
        EmojiItem("👋", "wave hello bye"),
        EmojiItem("✍️", "write pen"),
        EmojiItem("🫡", "salute respect"),
        EmojiItem("🎉", "party confetti celebrate"),
        EmojiItem("🎊", "celebrate party"),
        EmojiItem("✨", "sparkle star shine"),
        EmojiItem("🔥", "fire hot lit")
    )

    val hearts = listOf(
        EmojiItem("❤️", "red heart love"),
        EmojiItem("🧡", "orange heart"),
        EmojiItem("💛", "yellow heart gold"),
        EmojiItem("💚", "green heart"),
        EmojiItem("💙", "blue heart"),
        EmojiItem("💜", "purple heart"),
        EmojiItem("🤍", "white heart"),
        EmojiItem("🖤", "black heart"),
        EmojiItem("💖", "sparkling heart love"),
        EmojiItem("💗", "growing heart"),
        EmojiItem("💓", "beating heart"),
        EmojiItem("💞", "revolving hearts"),
        EmojiItem("💕", "two hearts"),
        EmojiItem("❣️", "heart exclamation"),
        EmojiItem("💔", "broken heart sad"),
        EmojiItem("💯", "100 percent"),
        EmojiItem("⭐", "star"),
        EmojiItem("🌟", "glowing star")
    )

    val objectsAndCulture = listOf(
        EmojiItem("🇲🇲", "myanmar burma flag"),
        EmojiItem("🏮", "lantern festival"),
        EmojiItem("🪔", "oil lamp light"),
        EmojiItem("🪷", "lotus flower"),
        EmojiItem("🛕", "temple pagoda"),
        EmojiItem("📱", "phone mobile"),
        EmojiItem("💻", "laptop computer"),
        EmojiItem("⌨️", "keyboard"),
        EmojiItem("📝", "note memo write"),
        EmojiItem("📚", "books study"),
        EmojiItem("🎵", "music note"),
        EmojiItem("🎶", "music song"),
        EmojiItem("📷", "camera photo"),
        EmojiItem("🎁", "gift present"),
        EmojiItem("🏆", "trophy win"),
        EmojiItem("⚽", "football soccer"),
        EmojiItem("🚗", "car travel"),
        EmojiItem("✈️", "airplane travel")
    )

    val natureAndFood = listOf(
        EmojiItem("🌸", "cherry blossom flower"),
        EmojiItem("🌺", "hibiscus flower"),
        EmojiItem("🌻", "sunflower"),
        EmojiItem("🌹", "rose flower"),
        EmojiItem("🌿", "leaf green nature"),
        EmojiItem("☀️", "sun sunny"),
        EmojiItem("🌙", "moon night"),
        EmojiItem("🌧️", "rain weather"),
        EmojiItem("🌈", "rainbow"),
        EmojiItem("🍚", "rice food"),
        EmojiItem("🍜", "noodle mohinga food"),
        EmojiItem("☕", "coffee tea"),
        EmojiItem("🍵", "green tea laphet"),
        EmojiItem("🍰", "cake dessert"),
        EmojiItem("🍉", "watermelon fruit"),
        EmojiItem("🥭", "mango fruit"),
        EmojiItem("🍌", "banana fruit"),
        EmojiItem("🥤", "drink juice")
    )

    val allItems: List<EmojiItem> = smileys + gestures + hearts + objectsAndCulture + natureAndFood

    fun forCategory(category: EmojiCategory, recent: List<String>): List<String> {
        return when (category) {
            EmojiCategory.RECENT -> recent.ifEmpty { listOf("😊", "🙏", "❤️", "👍", "😂", "🌸", "🇲🇲", "✨") }
            EmojiCategory.SMILEYS -> smileys.map { it.emoji }
            EmojiCategory.GESTURES -> gestures.map { it.emoji }
            EmojiCategory.HEARTS -> hearts.map { it.emoji }
            EmojiCategory.OBJECTS -> objectsAndCulture.map { it.emoji }
            EmojiCategory.NATURE_FOOD -> natureAndFood.map { it.emoji }
        }
    }

    fun search(query: String): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allItems.map { it.emoji }
        return allItems.filter { it.keywords.contains(q) }.map { it.emoji }.distinct()
    }
}
