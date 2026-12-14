package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Palette — Premium Chess Club
val RoyalGold = Color(0xFFD9B45B)
val RoyalGoldBright = Color(0xFFF0D27A)
val RoyalGoldDeep = Color(0xFFA9832B)

val MidnightNavy = Color(0xFF17243A)
val MidnightNavyDeep = Color(0xFF0C1422)
val MidnightNavySurface = Color(0xFF1E2E4A)
val MidnightNavyElevated = Color(0xFF263A5C)

val IvoryLight = Color(0xFFF1E5CC)
val WalnutDark = Color(0xFF98704D)

val CreamBackground = Color(0xFFFBF7EE)
val CreamSurface = Color(0xFFF4ECDB)
val CreamSurfaceVariant = Color(0xFFE9DEC7)

val EmeraldAccent = Color(0xFF2FA876)
val CrimsonCheck = Color(0xFFD94A4A)
val AmberHighlight = Color(0xFFE8C547)

enum class BoardSurfaceStyle {
    CLASSIC,
    WOOD,
    MARBLE,
    GLASS,
    HOLOGRAPHIC
}

enum class BoardCameraAngle(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val tiltDegrees: Float,
    val perspectiveScale: Float
) {
    FLAT_2D("flat_2d", "2D Top", "2D सीधा", 0f, 1f),
    TILT_3D("tilt_3d", "3D Classic", "3D क्लासिक", 22f, 0.96f),
    DEEP_3D("deep_3d", "3D Broadcast", "3D प्रसारण", 34f, 0.92f);

    companion object {
        fun byId(id: String): BoardCameraAngle = entries.firstOrNull { it.id == id } ?: FLAT_2D
    }
}

enum class ClockStyle(val id: String, val labelEn: String, val labelHi: String) {
    CLASSIC_DIGITAL("classic_digital", "Classic Digital", "क्लासिक डिजिटल"),
    ANALOG_RING("analog_ring", "Analog Ring", "एनालॉग रिंग"),
    MINIMAL_PILL("minimal_pill", "Minimal Pill", "मिनिमल पिल"),
    ROYAL_GOLD_BAR("royal_gold_bar", "Royal Gold Bar", "रॉयल गोल्ड बार");

    companion object {
        fun byId(id: String): ClockStyle = entries.firstOrNull { it.id == id } ?: CLASSIC_DIGITAL
    }
}

enum class SoundPack(val id: String, val labelEn: String, val labelHi: String) {
    CLASSIC_WOOD("classic_wood", "Classic Wood", "क्लासिक लकड़ी"),
    CRYSTAL_GLASS("crystal_glass", "Crystal Glass", "क्रिस्टल ग्लास"),
    ROYAL_FANFARE("royal_fanfare", "Royal Fanfare", "रॉयल फैनफेयर"),
    MINIMAL_SOFT("minimal_soft", "Minimal Soft", "मिनिमल सॉफ्ट");

    companion object {
        fun byId(id: String): SoundPack = entries.firstOrNull { it.id == id } ?: CLASSIC_WOOD
    }
}

enum class MusicTrack(val id: String, val labelEn: String, val labelHi: String) {
    ROYAL_CLASSICAL("royal_classical", "Royal Classical", "शाही शास्त्रीय"),
    AMBIENT_FOCUS("ambient_focus", "Zen Focus", "शांत एकाग्रता"),
    EPIC_TOURNAMENT("epic_tournament", "Grandmaster Arena", "ग्रैंडमास्टर एरीना");

    companion object {
        fun byId(id: String): MusicTrack = entries.firstOrNull { it.id == id } ?: ROYAL_CLASSICAL
    }
}

data class BoardBackgroundTheme(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val topColor: Color,
    val bottomColor: Color,
    val accentGlow: Color,
    val priceCoins: Int
)

object BoardBackgrounds {
    val ALL = listOf(
        BoardBackgroundTheme("royal_club", "Royal Chess Club", "रॉयल शतरंज क्लब", Color(0xFF0C1422), Color(0xFF1A2A47), Color(0xFFD9B45B), 0),
        BoardBackgroundTheme("wood_study", "Grandmaster Study", "ग्रैंडमास्टर कक्ष", Color(0xFF281911), Color(0xFF472C1D), Color(0xFFE0B866), 80),
        BoardBackgroundTheme("marble_hall", "Palace Marble Hall", "राजमहल संगमरमर", Color(0xFF1F242D), Color(0xFF394252), Color(0xFFE5ECF6), 120),
        BoardBackgroundTheme("cyber_arena", "Holographic Arena", "होलोग्राफिक एरीना", Color(0xFF06131F), Color(0xFF0E2942), Color(0xFF3CE8FF), 180),
        BoardBackgroundTheme("emerald_lounge", "Emerald Championship", "एमरल्ड चैंपियनशिप", Color(0xFF0A1F18), Color(0xFF163D2F), Color(0xFF4CD69B), 140),
        BoardBackgroundTheme("crimson_throne", "Imperial Crimson", "शाही क्रिमसन", Color(0xFF240B12), Color(0xFF441623), Color(0xFFFF7A90), 200),
        BoardBackgroundTheme("starry_night", "Cosmic Nebula", "कॉस्मिक नेबुला", Color(0xFF0B0B1E), Color(0xFF201644), Color(0xFFB388FF), 240),
        BoardBackgroundTheme("golden_pavilion", "Golden Pavilion", "स्वर्ण मंडप", Color(0xFF261D0A), Color(0xFF4B3813), Color(0xFFFFD86B), 300)
    )

    fun byId(id: String): BoardBackgroundTheme = ALL.firstOrNull { it.id == id } ?: ALL.first()
}

data class PlayerAvatar(
    val id: String,
    val glyph: String,
    val nameEn: String,
    val nameHi: String,
    val bgTop: Color,
    val bgBottom: Color,
    val priceCoins: Int
)

object PlayerAvatars {
    val ALL = listOf(
        PlayerAvatar("king_crown", "♔", "Royal Crown", "शाही मुकुट", Color(0xFF263A5C), Color(0xFF121C2E), 0),
        PlayerAvatar("knight_crest", "♘", "Silver Knight", "सिल्वर नाइट", Color(0xFF2C4257), Color(0xFF17222E), 0),
        PlayerAvatar("queen_star", "♕", "Golden Queen", "स्वर्ण रानी", Color(0xFF6B4C15), Color(0xFF342307), 100),
        PlayerAvatar("rook_fort", "♖", "Iron Bastion", "लौह दुर्ग", Color(0xFF38404C), Color(0xFF1A1E26), 120),
        PlayerAvatar("bishop_sage", "♗", "Grand Sage", "महाज्ञानी", Color(0xFF1C4739), Color(0xFF0C221B), 150),
        PlayerAvatar("dragon_gm", "🐉", "Dragon Master", "ड्रैगन मास्टर", Color(0xFF5A1E2B), Color(0xFF2B0B13), 220),
        PlayerAvatar("tiger_tactician", "🐯", "Royal Bengal", "रॉयल बंगाल", Color(0xFF6E3D14), Color(0xFF361B07), 240),
        PlayerAvatar("phoenix_rise", "🦅", "Golden Falcon", "स्वर्ण बाज", Color(0xFF243A6B), Color(0xFF101936), 260),
        PlayerAvatar("lotus_calm", "🪷", "Zen Lotus", "ज़ेन कमल", Color(0xFF5B274D), Color(0xFF281023), 280),
        PlayerAvatar("cyber_bot", "⚡", "Holo Tactician", "होलो रणनीतिकार", Color(0xFF0D4456), Color(0xFF061E29), 300),
        PlayerAvatar("trophy_champ", "🏆", "World Champion", "विश्व चैंपियन", Color(0xFF7D5A12), Color(0xFF3A2704), 400),
        PlayerAvatar("diamond_elite", "💎", "Diamond Elite", "डायमंड एलीट", Color(0xFF1C4E6E), Color(0xFF0B2336), 500)
    )

    fun byId(id: String): PlayerAvatar = ALL.firstOrNull { it.id == id } ?: ALL.first()
}

data class ProfileFrame(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val primary: Color,
    val secondary: Color,
    val priceCoins: Int
)

object ProfileFrames {
    val ALL = listOf(
        ProfileFrame("classic_navy", "Club Classic", "क्लब क्लासिक", Color(0xFF5E779E), Color(0xFF2A3B56), 0),
        ProfileFrame("royal_gold", "Royal Gold", "शाही सोना", Color(0xFFF5D57A), Color(0xFFB58624), 150),
        ProfileFrame("emerald_laurel", "Emerald Laurel", "एमरल्ड सम्मान", Color(0xFF5CE0A8), Color(0xFF1E704D), 220),
        ProfileFrame("crimson_champion", "Crimson Master", "क्रिमसन मास्टर", Color(0xFFFF7A8A), Color(0xFF9C2535), 280),
        ProfileFrame("holo_prism", "Holographic Prism", "होलोग्राफिक प्रिज्म", Color(0xFF54F0FF), Color(0xFF9B6BFF), 360),
        ProfileFrame("grandmaster_diamond", "Grandmaster Aura", "ग्रैंडमास्टर आभा", Color(0xFFFFE596), Color(0xFF52D1FF), 500)
    )

    fun byId(id: String): ProfileFrame = ALL.firstOrNull { it.id == id } ?: ALL.first()
}

data class BoardThemeColors(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val borderColor: Color,
    val highlightColor: Color,
    val priceCoins: Int,
    val surfaceStyle: BoardSurfaceStyle = BoardSurfaceStyle.CLASSIC,
    val isSeasonalExclusive: Boolean = false
)

object BoardThemes {
    val ALL = listOf(
        // Classic & Wooden Boards (1-7)
        BoardThemeColors("walnut_ivory", "Grandmaster Walnut", "ग्रैंडमास्टर अखरोट", IvoryLight, WalnutDark, Color(0xFF5D4026), Color(0xFFD9B45B), 0, BoardSurfaceStyle.WOOD),
        BoardThemeColors("midnight_gold", "Midnight Navy", "मिडनाइट नेवी", Color(0xFFD8E1EC), Color(0xFF31476B), Color(0xFF17243A), Color(0xFFF0D27A), 100, BoardSurfaceStyle.CLASSIC),
        BoardThemeColors("emerald_club", "Tournament Emerald", "टूर्नामेंट एमरल्ड", Color(0xFFEEEED2), Color(0xFF769656), Color(0xFF3E5629), Color(0xFFBACB44), 120, BoardSurfaceStyle.CLASSIC),
        BoardThemeColors("royal_mahogany", "Royal Mahogany", "शाही महोगनी", Color(0xFFEADBC8), Color(0xFF6B3A2A), Color(0xFF3D1E14), Color(0xFFE8B948), 160, BoardSurfaceStyle.WOOD),
        BoardThemeColors("cherry_maple", "Cherry & Maple", "चेरी व मेपल", Color(0xFFF7E5C8), Color(0xFFA64B34), Color(0xFF5E2418), Color(0xFFF0C65A), 180, BoardSurfaceStyle.WOOD),
        BoardThemeColors("nordic_birch", "Nordic Birch", "नॉर्डिक बर्च", Color(0xFFF4EFE4), Color(0xFF8C7456), Color(0xFF4A3C2C), Color(0xFFD9B45B), 190, BoardSurfaceStyle.WOOD),
        BoardThemeColors("ebony_teak", "Indian Rosewood", "भारतीय शीशम", Color(0xFFEBD7B5), Color(0xFF543322), Color(0xFF2B180E), Color(0xFFE8B948), 210, BoardSurfaceStyle.WOOD),

        // Royal Marble Boards (8-12)
        BoardThemeColors("obsidian_slate", "Obsidian Marble", "ओब्सीडियन संगमरमर", Color(0xFFDCDCDC), Color(0xFF474E5D), Color(0xFF1D222B), Color(0xFFD9B45B), 220, BoardSurfaceStyle.MARBLE),
        BoardThemeColors("royal_carrara", "Carrara Royal Marble", "करारा शाही संगमरमर", Color(0xFFF5F6F8), Color(0xFF6E7F91), Color(0xFF344150), Color(0xFFE3BD58), 250, BoardSurfaceStyle.MARBLE),
        BoardThemeColors("emerald_marble", "Taj Emerald Marble", "ताज एमरल्ड संगमरमर", Color(0xFFE8EFEA), Color(0xFF2E6B53), Color(0xFF15382B), Color(0xFF7AE5B5), 270, BoardSurfaceStyle.MARBLE),
        BoardThemeColors("crimson_onyx", "Crimson Onyx Marble", "क्रिमसन गोमेद", Color(0xFFF4E6E6), Color(0xFF7D2E38), Color(0xFF3E1218), Color(0xFFFFB27D), 290, BoardSurfaceStyle.MARBLE),
        BoardThemeColors("imperial_jade", "Imperial Jade", "शाही जेड", Color(0xFFE5F2EB), Color(0xFF3A7B69), Color(0xFF184237), Color(0xFFFFD86B), 310, BoardSurfaceStyle.MARBLE),

        // Glass Boards (13-16)
        BoardThemeColors("crystal_glass", "Crystal Ice Glass", "क्रिस्टल आइस ग्लास", Color(0xFFE6F4FA), Color(0xFF6FA8C7), Color(0xFF27526E), Color(0xFF69E2FF), 320, BoardSurfaceStyle.GLASS),
        BoardThemeColors("frosted_sapphire", "Frosted Sapphire", "फ्रॉस्टेड नीलम", Color(0xFFDCE6F7), Color(0xFF4465A8), Color(0xFF1B2C56), Color(0xFF9AC5FF), 340, BoardSurfaceStyle.GLASS),
        BoardThemeColors("rose_quartz_glass", "Rose Quartz Glass", "रोज़ क्वार्ट्ज ग्लास", Color(0xFFF7E5EC), Color(0xFFA86480), Color(0xFF4F2637), Color(0xFFFFB8D4), 350, BoardSurfaceStyle.GLASS),
        BoardThemeColors("amber_crystal", "Smoked Amber Glass", "स्मोक्ड एम्बर ग्लास", Color(0xFFF4EAD8), Color(0xFF966E3E), Color(0xFF463016), Color(0xFFFFD166), 360, BoardSurfaceStyle.GLASS),

        // Futuristic Holographic Boards (17-20)
        BoardThemeColors("holo_cyber", "Holographic Neon", "होलोग्राफिक नियॉन", Color(0xFF1B3A54), Color(0xFF0A1727), Color(0xFF06263A), Color(0xFF39F3FF), 380, BoardSurfaceStyle.HOLOGRAPHIC),
        BoardThemeColors("holo_nebula", "Quantum Nebula", "क्वांटम नेबुला", Color(0xFF2B224D), Color(0xFF120C29), Color(0xFF26124A), Color(0xFFC57BFF), 400, BoardSurfaceStyle.HOLOGRAPHIC),
        BoardThemeColors("holo_plasma", "Plasma Grid", "प्लाज़्मा ग्रिड", Color(0xFF143C38), Color(0xFF081A1A), Color(0xFF0D3330), Color(0xFF4DFFB8), 420, BoardSurfaceStyle.HOLOGRAPHIC),
        BoardThemeColors("holo_crimson", "Laser Matrix", "लेज़र मैट्रिक्स", Color(0xFF3D1928), Color(0xFF1A0911), Color(0xFF4A1024), Color(0xFFFF5E8E), 440, BoardSurfaceStyle.HOLOGRAPHIC),

        // Exclusive / Seasonal Championship Boards (21-22)
        BoardThemeColors("desert_sandstorm", "Sahara Gold & Sand", "सहारा स्वर्ण", Color(0xFFF3E2B8), Color(0xFFAA7B3E), Color(0xFF5A3D17), Color(0xFFFFD86B), 240, BoardSurfaceStyle.CLASSIC),
        BoardThemeColors("grandmaster_aurora", "Grandmaster Aurora", "ग्रैंडमास्टर ऑरोरा", Color(0xFFD6F5EC), Color(0xFF285B73), Color(0xFF0E2B3D), Color(0xFF66FFE0), 600, BoardSurfaceStyle.HOLOGRAPHIC, isSeasonalExclusive = true)
    )

    fun byId(id: String): BoardThemeColors = ALL.firstOrNull { it.id == id } ?: ALL.first()
}

enum class PieceSilhouette {
    STAUNTON,
    MODERN,
    ROYAL,
    FUTURISTIC
}

enum class PieceStyle(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val priceCoins: Int,
    val silhouette: PieceSilhouette,
    val fillTopLight: Color,
    val fillBottomLight: Color,
    val strokeLight: Color,
    val detailLight: Color,
    val fillTopDark: Color,
    val fillBottomDark: Color,
    val strokeDark: Color,
    val detailDark: Color,
    val isMetallicOrGlow: Boolean = false
) {
    ROYAL_STAUNTON("royal_staunton", "Royal Staunton", "रॉयल स्टॉन्टन", 0, PieceSilhouette.STAUNTON, Color(0xFFFFFBF0), Color(0xFFE5CFA0), Color(0xFF4A3516), Color(0xFFD9B45B), Color(0xFF33415C), Color(0xFF131B2E), Color(0xFFD9B45B), Color(0xFFD9B45B)),
    NEO_CLASSIC("neo_classic", "Neo-Classic Gold", "नियो-क्लासिक गोल्ड", 120, PieceSilhouette.MODERN, Color(0xFFFCE7A8), Color(0xFFD9B45B), Color(0xFF3B280A), Color(0xFFFFF9E2), Color(0xFF283044), Color(0xFF0E131F), Color(0xFF8DA2C8), Color(0xFFE6C873), true),
    EMERALD_IVORY("emerald_ivory", "Ivory & Obsidian", "हाथीदांत व ओब्सीडियन", 150, PieceSilhouette.STAUNTON, Color(0xFFFFFFFF), Color(0xFFDCE5DC), Color(0xFF1F4E3D), Color(0xFF2FA876), Color(0xFF1F3B34), Color(0xFF0E1E1B), Color(0xFF8BE0BD), Color(0xFF56C99B)),
    GOLD_AND_SILVER("gold_silver", "Gold & Silver", "सोना और चाँदी", 180, PieceSilhouette.ROYAL, Color(0xFFFFF2AD), Color(0xFFC89B2B), Color(0xFF523805), Color(0xFFFFFFFF), Color(0xFFE9EFF5), Color(0xFF8896A6), Color(0xFF2C3645), Color(0xFFFFFFFF), true),
    PLATINUM_OBSIDIAN("platinum_obsidian", "Platinum & Onyx", "प्लैटिनम व गोमेद", 200, PieceSilhouette.ROYAL, Color(0xFFF6FAFF), Color(0xFFB5C4D6), Color(0xFF2C3B4D), Color(0xFFFFFFFF), Color(0xFF292E38), Color(0xFF0D1017), Color(0xFFC4D1E0), Color(0xFFE3EEFF), true),
    ROSE_GOLD_CHARCOAL("rose_gold", "Rose Gold Luxury", "रोज़ गोल्ड लक्ज़री", 220, PieceSilhouette.ROYAL, Color(0xFFFFDFDA), Color(0xFFD4887F), Color(0xFF5C2824), Color(0xFFFFF2F0), Color(0xFF3E3237), Color(0xFF1B1417), Color(0xFFE8A49B), Color(0xFFF7BFB8), true),
    WALNUT_BOXWOOD("walnut_boxwood", "Carved Boxwood", "नक्काशीदार शीशम", 100, PieceSilhouette.STAUNTON, Color(0xFFF5DFB5), Color(0xFFCFA56D), Color(0xFF543716), Color(0xFFE8C48E), Color(0xFF6B3E22), Color(0xFF381C0C), Color(0xFFE5C494), Color(0xFFD4A366)),
    CRIMSON_ROYAL("crimson_royal", "Imperial Ruby", "शाही माणिक", 240, PieceSilhouette.ROYAL, Color(0xFFFFEBEB), Color(0xFFE2B4B4), Color(0xFF631820), Color(0xFFD93848), Color(0xFF7D1B27), Color(0xFF380910), Color(0xFFFFB5BE), Color(0xFFFF6E80)),
    SAPPHIRE_CROWN("sapphire_crown", "Sapphire Crown", "नीलम मुकुट", 240, PieceSilhouette.ROYAL, Color(0xFFEBF4FF), Color(0xFFB6D1F2), Color(0xFF183666), Color(0xFF3B82F6), Color(0xFF1C3F7A), Color(0xFF0A1A38), Color(0xFF9AC5FF), Color(0xFF60A5FA)),
    CRYSTAL_GLASS_SET("crystal_glass_set", "Crystal Clear Glass", "क्रिस्टल ग्लास", 260, PieceSilhouette.MODERN, Color(0xFFFFFFFF), Color(0xFFC7E8FA), Color(0xFF3A7B9E), Color(0xFFFFFFFF), Color(0xFF7EB6D9), Color(0xFF3B6B8C), Color(0xFFDDF4FF), Color(0xFF9CE6FF), true),
    FROSTED_ICE("frosted_ice", "Frosted Glacier", "फ्रॉस्टेड ग्लेशियर", 260, PieceSilhouette.MODERN, Color(0xFFF2FAFF), Color(0xFFBEE3F8), Color(0xFF2B6CB0), Color(0xFFFFFFFF), Color(0xFF2C5282), Color(0xFF1A365D), Color(0xFF90CDF4), Color(0xFFBEE3F8)),
    HOLO_CYAN("holo_cyan", "Holographic Cyan", "होलोग्राफिक सियान", 300, PieceSilhouette.FUTURISTIC, Color(0xFFD1FBFF), Color(0xFF38DDF2), Color(0xFF065E73), Color(0xFFFFFFFF), Color(0xFF0E475C), Color(0xFF051C29), Color(0xFF3CE8FF), Color(0xFF72F5FF), true),
    HOLO_VIOLET("holo_violet", "Quantum Violet", "क्वांटम वायलेट", 320, PieceSilhouette.FUTURISTIC, Color(0xFFF3E5FF), Color(0xFFA76BFF), Color(0xFF42187A), Color(0xFFFFFFFF), Color(0xFF3B1A6E), Color(0xFF160830), Color(0xFFC899FF), Color(0xFFE2C7FF), true),
    CYBER_LIME("cyber_lime", "Cyber Matrix", "साइबर मैट्रिक्स", 320, PieceSilhouette.FUTURISTIC, Color(0xFFE2FFE8), Color(0xFF48E58B), Color(0xFF0E5E32), Color(0xFFFFFFFF), Color(0xFF134229), Color(0xFF061A0F), Color(0xFF54FF9F), Color(0xFF9AFFC7), true),
    BRONZE_ANTIQUE("bronze_antique", "Antique Bronze", "प्राचीन कांस्य", 170, PieceSilhouette.STAUNTON, Color(0xFFF7DEC0), Color(0xFFC4925A), Color(0xFF4F2F12), Color(0xFFFFEBD2), Color(0xFF5E3B1E), Color(0xFF2B1707), Color(0xFFD9A66C), Color(0xFFE5BE8E), true),
    COPPER_FORGE("copper_forge", "Hammered Copper", "तांबा कारीगरी", 190, PieceSilhouette.MODERN, Color(0xFFFFDFC7), Color(0xFFD68052), Color(0xFF5E2810), Color(0xFFFFEFE3), Color(0xFF6B3219), Color(0xFF2E1206), Color(0xFFF2A077), Color(0xFFFFC2A3), true),
    PEARL_JADE("pearl_jade", "Mother of Pearl", "मोती व जेड", 250, PieceSilhouette.ROYAL, Color(0xFFFFFBF7), Color(0xFFE6DCD2), Color(0xFF335C52), Color(0xFF52B89A), Color(0xFF285449), Color(0xFF102621), Color(0xFF9BE8D0), Color(0xFF6CD6B7)),
    AMETHYST_GOLD("amethyst_gold", "Amethyst & Gold", "नीलमणि व सोना", 270, PieceSilhouette.ROYAL, Color(0xFFFCEBFF), Color(0xFFD7AEEB), Color(0xFF4B2163), Color(0xFFF0D27A), Color(0xFF4A2266), Color(0xFF200B30), Color(0xFFF0D27A), Color(0xFFE2B4FF)),
    TITANIUM_CARBON("titanium_carbon", "Carbon & Titanium", "कार्बन टाइटेनियम", 290, PieceSilhouette.FUTURISTIC, Color(0xFFEAEEF2), Color(0xFF9BA7B5), Color(0xFF222831), Color(0xFF38BDF8), Color(0xFF272D36), Color(0xFF0E1117), Color(0xFF7D8B9E), Color(0xFF38BDF8), true),
    NORDIC_OAK("nordic_oak", "Nordic Minimal", "नॉर्डिक मिनिमल", 130, PieceSilhouette.MODERN, Color(0xFFFBF8F1), Color(0xFFE2D7C1), Color(0xFF524739), Color(0xFFA38E72), Color(0xFF4E4337), Color(0xFF29221B), Color(0xFFD9CCB8), Color(0xFFB5A48B)),
    BAMBOO_ZEN("bamboo_zen", "Kyoto Bamboo", "क्योटो बाँस", 160, PieceSilhouette.MODERN, Color(0xFFF5F7DF), Color(0xFFCFE09C), Color(0xFF3E4E24), Color(0xFF759642), Color(0xFF3F5227), Color(0xFF1E2911), Color(0xFFC2DC8A), Color(0xFF9CC25B)),
    DESERT_SAND("desert_sand", "Dune Sandstone", "रेगिस्तानी बलुआ", 150, PieceSilhouette.STAUNTON, Color(0xFFFFF0D4), Color(0xFFD9B277), Color(0xFF5E411C), Color(0xFFAD7D3E), Color(0xFF785124), Color(0xFF3D270E), Color(0xFFE8C894), Color(0xFFD1A462)),
    SUNSET_AMBER("sunset_amber", "Amber Dusk", "संध्या एम्बर", 210, PieceSilhouette.MODERN, Color(0xFFFFE5B4), Color(0xFFF09848), Color(0xFF6E2E0B), Color(0xFFFFF1D6), Color(0xFF5E2B20), Color(0xFF290F0B), Color(0xFFFFAE63), Color(0xFFFFCA8A)),
    CORAL_REEF("coral_reef", "Coral & Deep Sea", "मूंगा व गहरा समुद्र", 230, PieceSilhouette.MODERN, Color(0xFFFFE8E0), Color(0xFFF28B72), Color(0xFF6B2418), Color(0xFFFFF5F0), Color(0xFF174A5C), Color(0xFF09222B), Color(0xFFFFA58F), Color(0xFF66D4E8)),
    TURQUOISE_MAJESTY("turquoise_majesty", "Persian Turquoise", "फ़िरोज़ा शाही", 240, PieceSilhouette.ROYAL, Color(0xFFE5FFFC), Color(0xFF8AE6D8), Color(0xFF11524B), Color(0xFFD9B45B), Color(0xFF144E54), Color(0xFF082429), Color(0xFF7CE8DF), Color(0xFFF0D27A)),
    MARBLE_CLASSIC("marble_classic", "Greek Marble", "ग्रीक संगमरमर", 220, PieceSilhouette.STAUNTON, Color(0xFFFAFAFA), Color(0xFFD4D7DD), Color(0xFF3B4048), Color(0xFF8C96A6), Color(0xFF3E444D), Color(0xFF1A1D22), Color(0xFFD9DCE2), Color(0xFF9EA7B5)),
    MIDNIGHT_BLUE("midnight_blue", "Cobalt Night", "कोबाल्ट नाइट", 180, PieceSilhouette.STAUNTON, Color(0xFFE8EEFA), Color(0xFFB5C7E8), Color(0xFF1E325C), Color(0xFF4772C4), Color(0xFF1D3466), Color(0xFF0B1630), Color(0xFF89AEF2), Color(0xFF5D8BE0)),
    CHERRY_BLOSSOM("cherry_blossom", "Sakura Ivory", "सकुरा हाथीदांत", 230, PieceSilhouette.MODERN, Color(0xFFFFF5F8), Color(0xFFF5C6D6), Color(0xFF6E2740), Color(0xFFE06992), Color(0xFF592338), Color(0xFF290E19), Color(0xFFF7B5CB), Color(0xFFEB89AA)),
    ROYAL_VELVET("royal_velvet", "Royal Velvet", "शाही मखमल", 280, PieceSilhouette.ROYAL, Color(0xFFFFF4DC), Color(0xFFE6C88C), Color(0xFF5C192D), Color(0xFFD9B45B), Color(0xFF5E162B), Color(0xFF290611), Color(0xFFF0D27A), Color(0xFFFFA3BA)),
    GRANDMASTER_DIAMOND("gm_diamond", "Grandmaster Diamond", "ग्रैंडमास्टर डायमंड", 450, PieceSilhouette.ROYAL, Color(0xFFFFFFFF), Color(0xFFB3EFFF), Color(0xFF1B5B78), Color(0xFF38DDF2), Color(0xFF1E3D59), Color(0xFF0A1826), Color(0xFF8CEBFF), Color(0xFF38DDF2), true),
    SOLAR_FLARE("solar_flare", "Solar Flare Gold", "सोलर फ्लेयर", 480, PieceSilhouette.FUTURISTIC, Color(0xFFFFFAC7), Color(0xFFFFB238), Color(0xFF733200), Color(0xFFFFFFFF), Color(0xFF4A1812), Color(0xFF1F0604), Color(0xFFFF9838), Color(0xFFFFD07A), true),
    CHAMPION_CROWN("champion_crown", "Champion's Laurel", "विजेता मुकुट", 550, PieceSilhouette.ROYAL, Color(0xFFFFF7D1), Color(0xFFD9B45B), Color(0xFF4D3408), Color(0xFF2FA876), Color(0xFF182B42), Color(0xFF09121E), Color(0xFFF5D57A), Color(0xFF4CD69B), true);

    companion object {
        fun byId(id: String): PieceStyle = entries.firstOrNull { it.id == id } ?: ROYAL_STAUNTON
    }
}
