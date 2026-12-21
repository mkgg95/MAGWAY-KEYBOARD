package com.magway.keyboard.keyboard

data class EmojiItem(
    val emoji: String,
    val keywords: String,
    val supportsSkinTone: Boolean = false
)

/**
 * All 10 standard Emoji categories requested (+ Favorites) with bilingual labels.
 */
enum class EmojiCategory(val label: String, val labelEn: String) {
    FAVORITES("အနှစ်သက်ဆုံး", "Favorites"),
    RECENT("မကြာခဏ", "Frequent"),
    SMILEYS("မျက်နှာ", "Smileys"),
    PEOPLE("လူ/လက်ဟန်", "People"),
    ANIMALS_NATURE("သဘာဝ", "Nature"),
    FOOD_DRINK("အစား/သောက်", "Food"),
    TRAVEL_PLACES("ခရီးသွား", "Travel"),
    ACTIVITIES("လှုပ်ရှားမှု", "Activities"),
    OBJECTS("ပစ္စည်းများ", "Objects"),
    SYMBOLS("သင်္ကေတ", "Symbols"),
    FLAGS("အလံများ", "Flags")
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
        "👍", "👎", "👌", "✌️", "🤞", "👏", "🙌", "🙏", "💪", "🫶", "👋", "✍️",
        "🤝", "✋", "🤚", "🖐️", "☝️", "👆", "👇", "👈", "👉", "👊", "✊", "🫰",
        "👶", "👦", "👧", "👨", "👩", "🧑", "🙋", "🙆", "🤦", "🤷"
    )

    fun applySkinTone(emoji: String, toneModifier: String): String {
        if (toneModifier.isEmpty() || !skinToneSupportedBase.contains(emoji)) return emoji
        val base = emoji.replace("\uFE0F", "")
        return "$base$toneModifier"
    }

    val smileys = listOf(
        EmojiItem("😀", "grin smile happy ပျော်"),
        EmojiItem("😃", "smile happy joy ပြုံး"),
        EmojiItem("😄", "laugh happy smile ရယ်"),
        EmojiItem("😁", "grin beam smile"),
        EmojiItem("😆", "laugh haha"),
        EmojiItem("😅", "sweat smile"),
        EmojiItem("😂", "joy laugh tears haha ရယ်"),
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
        EmojiItem("🤪", "zany crazy silly"),
        EmojiItem("🤔", "think hmm တွေး"),
        EmojiItem("🤗", "hug"),
        EmojiItem("😌", "relieved calm"),
        EmojiItem("😴", "sleep tired အိပ်"),
        EmojiItem("🥳", "party celebrate ပျော်"),
        EmojiItem("😎", "cool sunglasses"),
        EmojiItem("🤩", "star struck excited"),
        EmojiItem("😢", "sad cry tear ဝမ်းနည်း"),
        EmojiItem("😭", "cry sob sad ငို"),
        EmojiItem("😤", "angry huff"),
        EmojiItem("😡", "angry mad စိတ်ဆိုး"),
        EmojiItem("😱", "shock surprised"),
        EmojiItem("🥺", "pleading cute"),
        EmojiItem("🤯", "mind blown shock"),
        EmojiItem("🫶", "heart hands love ချစ်", supportsSkinTone = true),
        EmojiItem("❤️", "red heart love ချစ် အချစ်"),
        EmojiItem("💖", "sparkling heart love ချစ်"),
        EmojiItem("💔", "broken heart sad")
    )

    val people = listOf(
        EmojiItem("👍", "thumbs up good ok like ကောင်း", supportsSkinTone = true),
        EmojiItem("👎", "thumbs down bad မကောင်း", supportsSkinTone = true),
        EmojiItem("👌", "ok perfect", supportsSkinTone = true),
        EmojiItem("✌️", "peace victory", supportsSkinTone = true),
        EmojiItem("🤞", "fingers crossed luck", supportsSkinTone = true),
        EmojiItem("🫰", "finger heart love", supportsSkinTone = true),
        EmojiItem("👏", "clap applause လက်ခုပ်", supportsSkinTone = true),
        EmojiItem("🙌", "celebrate hands", supportsSkinTone = true),
        EmojiItem("🤝", "handshake deal"),
        EmojiItem("🙏", "pray please thank you sadhu ကျေးဇူး မင်္ဂလာ သာဓု", supportsSkinTone = true),
        EmojiItem("💪", "strong power muscle အား", supportsSkinTone = true),
        EmojiItem("👋", "wave hello bye မင်္ဂလာ", supportsSkinTone = true),
        EmojiItem("✋", "hand stop hi", supportsSkinTone = true),
        EmojiItem("✍️", "write pen ရေး", supportsSkinTone = true),
        EmojiItem("🫡", "salute respect"),
        EmojiItem("☝️", "point up one", supportsSkinTone = true),
        EmojiItem("👉", "point right", supportsSkinTone = true),
        EmojiItem("👈", "point left", supportsSkinTone = true),
        EmojiItem("👊", "fist bump", supportsSkinTone = true),
        EmojiItem("✊", "raised fist power", supportsSkinTone = true),
        EmojiItem("👶", "baby child ကလေး", supportsSkinTone = true),
        EmojiItem("👦", "boy ယောက်ျားလေး", supportsSkinTone = true),
        EmojiItem("👧", "girl မိန်းကလေး", supportsSkinTone = true),
        EmojiItem("👨", "man လူ", supportsSkinTone = true),
        EmojiItem("👩", "woman မိန်းမ", supportsSkinTone = true),
        EmojiItem("🧑", "person", supportsSkinTone = true),
        EmojiItem("🙋", "raise hand question", supportsSkinTone = true),
        EmojiItem("🤦", "facepalm", supportsSkinTone = true),
        EmojiItem("🤷", "shrug idk", supportsSkinTone = true),
        EmojiItem("👨‍👩‍👧‍👦", "family မိသားစု")
    )

    val animalsAndNature = listOf(
        EmojiItem("🌸", "cherry blossom flower ပန်း"),
        EmojiItem("🌺", "hibiscus flower ပန်း"),
        EmojiItem("🌻", "sunflower နေကြာ"),
        EmojiItem("🌹", "rose flower နှင်းဆီ"),
        EmojiItem("🪷", "lotus flower ကြာပန်း"),
        EmojiItem("🌿", "leaf green nature သစ်ရွက်"),
        EmojiItem("🍀", "clover lucky"),
        EmojiItem("🌳", "tree သစ်ပင်"),
        EmojiItem("🌴", "palm tree"),
        EmojiItem("☀️", "sun sunny နေ"),
        EmojiItem("🌙", "moon night လ"),
        EmojiItem("⭐", "star ကြယ်"),
        EmojiItem("🌧️", "rain weather မိုး"),
        EmojiItem("🌈", "rainbow သက်တံ့"),
        EmojiItem("🌊", "ocean wave ရေလှိုင်း"),
        EmojiItem("🔥", "fire hot lit မီး"),
        EmojiItem("🐶", "dog puppy ခွေး"),
        EmojiItem("🐱", "cat kitty ကြောင်"),
        EmojiItem("🐰", "rabbit bunny ယုန်"),
        EmojiItem("🐼", "panda"),
        EmojiItem("🦁", "lion ခြင်္သေ့"),
        EmojiItem("🐘", "elephant ဆင်"),
        EmojiItem("🦋", "butterfly လိပ်ပြာ"),
        EmojiItem("🐦", "bird ငှက်")
    )

    val foodAndDrink = listOf(
        EmojiItem("🍚", "rice food ထမင်း"),
        EmojiItem("🍜", "noodle mohinga food မုန့်ဟင်းခါး ခေါက်ဆွဲ"),
        EmojiItem("🍲", "soup stew ဟင်း"),
        EmojiItem("🍛", "curry rice"),
        EmojiItem("🍗", "chicken ကြက်"),
        EmojiItem("🍳", "egg fried"),
        EmojiItem("🥗", "salad laphet"),
        EmojiItem("🍞", "bread ပေါင်မုန့်"),
        EmojiItem("🍕", "pizza"),
        EmojiItem("🍔", "burger"),
        EmojiItem("🍰", "cake dessert ကိတ်"),
        EmojiItem("🎂", "birthday cake မွေးနေ့"),
        EmojiItem("🍩", "donut"),
        EmojiItem("🍦", "ice cream ရေခဲမုန့်"),
        EmojiItem("☕", "coffee tea ကော်ဖီ"),
        EmojiItem("🍵", "green tea laphet လက်ဖက်ရည်"),
        EmojiItem("🥤", "drink juice ဖျော်ရည်"),
        EmojiItem("🧋", "boba bubble tea"),
        EmojiItem("🍉", "watermelon fruit ဖရဲသီး"),
        EmojiItem("🥭", "mango fruit သရက်သီး"),
        EmojiItem("🍌", "banana fruit ငှက်ပျောသီး"),
        EmojiItem("🍎", "apple ပန်းသီး"),
        EmojiItem("🍊", "orange လိမ္မော်သီး"),
        EmojiItem("🍓", "strawberry")
    )

    val travelAndPlaces = listOf(
        EmojiItem("🛕", "temple pagoda ဘုရား ပုဂံ"),
        EmojiItem("🏠", "home house အိမ်"),
        EmojiItem("🏢", "office building ရုံး"),
        EmojiItem("🏫", "school ကျောင်း"),
        EmojiItem("🏥", "hospital ဆေးရုံ"),
        EmojiItem("🏪", "store shop ဆိုင်"),
        EmojiItem("🏖️", "beach sea ကမ်းခြေ"),
        EmojiItem("⛰️", "mountain တောင်"),
        EmojiItem("🚗", "car travel ကား"),
        EmojiItem("🚌", "bus travel"),
        EmojiItem("🛵", "scooter motorbike ဆိုင်ကယ်"),
        EmojiItem("🚲", "bike bicycle စက်ဘီး"),
        EmojiItem("✈️", "airplane travel လေယာဉ်"),
        EmojiItem("🚢", "ship boat သင်္ဘော"),
        EmojiItem("🚆", "train ရထား"),
        EmojiItem("🚀", "rocket space"),
        EmojiItem("🗺️", "map travel"),
        EmojiItem("🏨", "hotel")
    )

    val activities = listOf(
        EmojiItem("🎉", "party confetti celebrate ဂုဏ်ယူ"),
        EmojiItem("🎊", "celebrate party"),
        EmojiItem("🎁", "gift present လက်ဆောင်"),
        EmojiItem("🎈", "balloon"),
        EmojiItem("🏆", "trophy win ဆု"),
        EmojiItem("🥇", "gold medal"),
        EmojiItem("⚽", "football soccer ဘောလုံး"),
        EmojiItem("🏀", "basketball"),
        EmojiItem("🏸", "badminton"),
        EmojiItem("🎮", "gaming video game ဂိမ်း"),
        EmojiItem("🎲", "dice game"),
        EmojiItem("🎯", "target goal"),
        EmojiItem("🎵", "music note သီချင်း"),
        EmojiItem("🎶", "music song"),
        EmojiItem("🎤", "microphone karaoke sing"),
        EmojiItem("🎬", "movie film cinema"),
        EmojiItem("🎨", "art paint design"),
        EmojiItem("🏮", "lantern festival သီတင်းကျွတ်")
    )

    val objects = listOf(
        EmojiItem("📱", "phone mobile ဖုန်း"),
        EmojiItem("💻", "laptop computer ကွန်ပျူတာ"),
        EmojiItem("⌨️", "keyboard ကီးဘုတ်"),
        EmojiItem("🖥️", "desktop monitor"),
        EmojiItem("🎧", "headphones music"),
        EmojiItem("📷", "camera photo ဓာတ်ပုံ"),
        EmojiItem("💡", "bulb idea light မီးသီး"),
        EmojiItem("🪔", "oil lamp light ဆီမီး"),
        EmojiItem("📝", "note memo write စာ"),
        EmojiItem("📚", "books study စာအုပ်"),
        EmojiItem("📖", "open book read"),
        EmojiItem("✏️", "pencil write"),
        EmojiItem("📅", "calendar date"),
        EmojiItem("⏰", "alarm clock time"),
        EmojiItem("💰", "money bag ငွေ"),
        EmojiItem("🔒", "lock privacy secure လုံခြုံ"),
        EmojiItem("🔑", "key password"),
        EmojiItem("📦", "package box parcel")
    )

    val symbols = listOf(
        EmojiItem("❤️", "red heart love ချစ်"),
        EmojiItem("🧡", "orange heart"),
        EmojiItem("💛", "yellow heart gold"),
        EmojiItem("💚", "green heart"),
        EmojiItem("💙", "blue heart"),
        EmojiItem("💜", "purple heart"),
        EmojiItem("🤍", "white heart"),
        EmojiItem("🖤", "black heart"),
        EmojiItem("💕", "two hearts"),
        EmojiItem("💞", "revolving hearts"),
        EmojiItem("❣️", "heart exclamation"),
        EmojiItem("✨", "sparkle star shine"),
        EmojiItem("🌟", "glowing star"),
        EmojiItem("💯", "100 percent"),
        EmojiItem("✅", "check done ok"),
        EmojiItem("❌", "cross cancel no"),
        EmojiItem("⚠️", "warning alert"),
        EmojiItem("ℹ️", "info information"),
        EmojiItem("❓", "question"),
        EmojiItem("❗", "exclamation"),
        EmojiItem("⭕", "circle ok"),
        EmojiItem("♻️", "recycle"),
        EmojiItem("♾️", "infinity"),
        EmojiItem("➕", "plus add")
    )

    val flags = listOf(
        EmojiItem("🇲🇲", "myanmar burma flag မြန်မာ"),
        EmojiItem("🇹🇭", "thailand thai flag ထိုင်း"),
        EmojiItem("🇸🇬", "singapore flag"),
        EmojiItem("🇲🇾", "malaysia flag"),
        EmojiItem("🇮🇩", "indonesia flag"),
        EmojiItem("🇻🇳", "vietnam flag"),
        EmojiItem("🇯🇵", "japan flag ဂျပန်"),
        EmojiItem("🇰🇷", "korea south korea flag ကိုရီးယား"),
        EmojiItem("🇨🇳", "china flag တရုတ်"),
        EmojiItem("🇮🇳", "india flag"),
        EmojiItem("🇬🇧", "uk britain english flag အင်္ဂလိပ်"),
        EmojiItem("🇺🇸", "usa america english flag အမေရိကန်"),
        EmojiItem("🇦🇺", "australia flag"),
        EmojiItem("🇫🇷", "france french flag"),
        EmojiItem("🇩🇪", "germany german flag"),
        EmojiItem("🇪🇸", "spain spanish flag"),
        EmojiItem("🇷🇺", "russia russian flag"),
        EmojiItem("🇸🇦", "saudi arabia arabic flag")
    )

    // Backwards-compatible aliases
    val gestures: List<EmojiItem> get() = people
    val hearts: List<EmojiItem> get() = symbols
    val objectsAndCulture: List<EmojiItem> get() = objects
    val natureAndFood: List<EmojiItem> get() = animalsAndNature + foodAndDrink

    val allItems: List<EmojiItem> = (
        smileys + people + animalsAndNature + foodAndDrink +
            travelAndPlaces + activities + objects + symbols + flags
        ).distinctBy { it.emoji }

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
            EmojiCategory.PEOPLE -> people.map { applySkinTone(it.emoji, skinTone) }
            EmojiCategory.ANIMALS_NATURE -> animalsAndNature.map { it.emoji }
            EmojiCategory.FOOD_DRINK -> foodAndDrink.map { it.emoji }
            EmojiCategory.TRAVEL_PLACES -> travelAndPlaces.map { it.emoji }
            EmojiCategory.ACTIVITIES -> activities.map { it.emoji }
            EmojiCategory.OBJECTS -> objects.map { it.emoji }
            EmojiCategory.SYMBOLS -> symbols.map { it.emoji }
            EmojiCategory.FLAGS -> flags.map { it.emoji }
        }
    }

    fun search(query: String, skinTone: String = ""): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allItems.map { applySkinTone(it.emoji, skinTone) }
        return allItems
            .filter { it.keywords.lowercase().contains(q) || it.emoji.contains(q) }
            .map { applySkinTone(it.emoji, skinTone) }
            .distinct()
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
