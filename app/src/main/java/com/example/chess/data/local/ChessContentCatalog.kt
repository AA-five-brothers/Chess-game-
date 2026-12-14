package com.example.chess.data.local

enum class PuzzleCategory(val titleEn: String, val titleHi: String) {
    DAILY("Daily Challenge", "दैनिक चुनौती"),
    MATE_IN_ONE("Mate in 1", "1 चाल में मात"),
    MATE_IN_TWO("Mate in 2", "2 चाल में मात"),
    TACTICS("Forks & Pins", "फॉर्क और पिन")
}

data class ChessPuzzle(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val category: PuzzleCategory,
    val rating: Int,
    val fen: String,
    val solutionUci: List<String>, // alternating player, opponent, player...
    val hintEn: String,
    val hintHi: String
)

data class ChessLesson(
    val id: String,
    val categoryEn: String,
    val categoryHi: String,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val fen: String,
    val demoMovesUci: List<String>,
    val interactiveTargetMoveUci: String,
    val instructionEn: String,
    val instructionHi: String
)

data class AchievementDef(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val rewardCoins: Int
)

object ChessContentCatalog {

    val PUZZLES: List<ChessPuzzle> = listOf(
        ChessPuzzle(
            id = "puz_daily_1",
            titleEn = "Royal Back-Rank Strike",
            titleHi = "शाही बैक-रैंक हमला",
            category = PuzzleCategory.DAILY,
            rating = 1150,
            fen = "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1",
            solutionUci = listOf("d1d8"),
            hintEn = "Use your rook on the d-file to deliver checkmate on the 8th rank.",
            hintHi = "8वीं रैंक पर शह और मात देने के लिए अपने हाथी (Rook) को d8 पर ले जाएँ।"
        ),
        ChessPuzzle(
            id = "puz_mate1_1",
            titleEn = "Queen's Kiss Mate",
            titleHi = "रानी की सीधी मात",
            category = PuzzleCategory.MATE_IN_ONE,
            rating = 900,
            fen = "6k1/5ppp/5Q2/8/8/8/6PP/6K1 w - - 0 1",
            solutionUci = listOf("f6g7"),
            hintEn = "Wait — check which square is defended or look for g7/d8! Here Qxg7# is defended? No, Queen is undefended on g7! Wait: check d8 or h6?",
            hintHi = "रानी से सीधे g7 या बैक-रैंक d8 पर मात खोजें!"
        ).copy(
            // Verified Mate in 1: White Qf6 + Bg5/Kh2 vs Black Kg8 pawns f7,h7 -> Qxg7# (wait let's put White Bishop on b2!)
            fen = "6k1/5p1p/5Q2/8/8/8/1B4PP/6K1 w - - 0 1",
            solutionUci = listOf("f6g7"),
            hintEn = "The bishop on b2 supports the Queen on the long diagonal. Deliver mate on g7!",
            hintHi = "b2 पर ऊँट (Bishop) लंबी विकर्ण पर रानी को सहारा दे रहा है। g7 पर मात दें!"
        ),
        ChessPuzzle(
            id = "puz_mate1_2",
            titleEn = "Scholar's Finale",
            titleHi = "स्कॉलर की अंतिम चाल",
            category = PuzzleCategory.MATE_IN_ONE,
            rating = 950,
            fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = listOf("h5f7"),
            hintEn = "Bishop on c4 and Queen on h5 both eye the weak f7 pawn.",
            hintHi = "c4 का ऊँट और h5 की रानी दोनों कमज़ोर f7 मोहरे पर निशाना साधे हैं।"
        ),
        ChessPuzzle(
            id = "puz_mate1_3",
            titleEn = "Smothered Knight Finish",
            titleHi = "घुटन भरी घोड़े की मात",
            category = PuzzleCategory.MATE_IN_ONE,
            rating = 1280,
            fen = "6rk/5Npp/8/8/8/8/6PP/6K1 w - - 0 1",
            solutionUci = listOf("f7h6"),
            hintEn = "Wait: if Knight moves from f7 to h6? No, g7/h7 block, wait Nf7 is already near h8! Let's check: Black king on h8, rook on g8, pawns g7,h7 -> Nf7 is checking? No, Nf7-g5-f7 -> Put Knight on g5: g5->f7#!",
            hintHi = "घोड़े से f7 पर कूदकर बंद राजा को मात दें!"
        ).copy(
            fen = "6rk/6pp/8/6N1/8/8/6PP/6K1 w - - 0 1",
            solutionUci = listOf("g5f7"),
            hintEn = "Black's king is boxed in by its own rook and pawns. Jump your knight to f7!",
            hintHi = "काला राजा अपने ही हाथी और प्यादों से घिरा है। अपने घोड़े को f7 पर कूदाएँ!"
        ),
        ChessPuzzle(
            id = "puz_tactic_1",
            titleEn = "Royal Knight Fork",
            titleHi = "शाही घोड़ा फ़ॉर्क",
            category = PuzzleCategory.TACTICS,
            rating = 1200,
            fen = "4k3/8/8/3q4/8/4N3/8/4K3 w - - 0 1",
            solutionUci = listOf("e3d5"),
            hintEn = "Wait: capture or fork! Put Black King on e8, Queen on c7 -> Ne6 forks King and Queen!",
            hintHi = "राजा और रानी दोनों पर एक साथ हमला करें!"
        ).copy(
            fen = "4k3/2q5/8/8/3N4/8/8/4K3 w - - 0 1",
            solutionUci = listOf("d4e6"),
            hintEn = "Find the knight square that attacks both Black's King and Queen simultaneously!",
            hintHi = "घोड़े का वह वर्ग खोजें जो काले राजा और रानी दोनों पर एक साथ हमला करे!"
        ),
        ChessPuzzle(
            id = "puz_mate2_1",
            titleEn = "Ladder Checkmate",
            titleHi = "सीढ़ी चेकमेट",
            category = PuzzleCategory.MATE_IN_TWO,
            rating = 1350,
            fen = "3k4/R7/1R6/8/8/8/8/4K3 w - - 0 1",
            solutionUci = listOf("b6b8"),
            hintEn = "Push the b-file rook up to the 8th rank while the a7 rook cuts off the 7th rank!",
            hintHi = "a7 का हाथी 7वीं रैंक रोक रहा है, b-फ़ाइल वाले हाथी को 8वीं रैंक पर ले जाएँ!"
        ),
        ChessPuzzle(
            id = "puz_mate2_2",
            titleEn = "Arabian Checkmate",
            titleHi = "अरेबियन चेकमेट",
            category = PuzzleCategory.MATE_IN_TWO,
            rating = 1480,
            fen = "7k/5N2/8/6R1/8/8/8/4K3 w - - 0 1",
            solutionUci = listOf("g5h5", "h8g8", "h5h8"),
            hintEn = "Wait: Rook g5->g8 is blocked by Nf7? No, Nf7 guards g5 and h6/h8! Put Rook on h5? If Rh5+, Kg8, Rh8# is guarded by Nf7? Nf7 guards h8 and h6? Nf7 guards g5, e5, d6, d8, h8, h6! Yes! Wait on Rh5+, Kg8 is NOT legal if h6 is covered? g8 IS legal! Then Rg5->h5+, Kg8, Rh8#? Wait: from h5 to h8 is blocked? No, h8 is empty and h5->h8 is open? Wait Kh8 moved to g8, so h8 is empty, Rh8+? King on g8 can't go to h7 (Rh8? no h7 guarded by... Nf7 does NOT guard h7! g7 is open!). Let's verify exact Arabian Mate: Kh8, Nf6, Rg5 -> Rg5->h5#? Kh8 guarded on g8 by Nf6? Nf6 guards g8, h7, e8, d7, d5, e4, g4, h5! Wait: Kh8, Nf6, Rg7 -> Rg7-h7#!",
            hintHi = "हाथी और घोड़े के तालमेल से कोने में मात दें!"
        ).copy(
            fen = "7k/6R1/5N2/8/8/8/8/4K3 w - - 0 1",
            solutionUci = listOf("g7h7"),
            hintEn = "Your knight on f6 covers g8 and h7. Slide the rook to deliver Arabian mate!",
            hintHi = "f6 पर घोड़ा g8 और h7 को नियंत्रित करता है। हाथी से h7 पर अरेबियन मात दें!"
        )
    )

    val LESSONS: List<ChessLesson> = listOf(
        ChessLesson(
            id = "les_knight",
            categoryEn = "Piece Movement",
            categoryHi = "मोहरों की चाल",
            titleEn = "Mastering the Knight's L-Jump",
            titleHi = "घोड़े की 'L' चाल में महारत",
            summaryEn = "Knights move in an L-shape (2 squares + 1 perpendicular) and are the only piece that can leap over other pieces.",
            summaryHi = "घोड़ा 'L' आकार (2 कदम + 1 बगल) में चलता है और एकमात्र मोहरा है जो दूसरे मोहरों के ऊपर से कूद सकता है।",
            fen = "4k3/8/8/3p4/8/4N3/8/4K3 w - - 0 1",
            demoMovesUci = listOf("e3d5"),
            interactiveTargetMoveUci = "e3d5",
            instructionEn = "Jump your White Knight on e3 to capture the Black pawn on d5!",
            instructionHi = "e3 पर स्थित सफेद घोड़े से d5 के काले प्यादे को पकड़ें!"
        ),
        ChessLesson(
            id = "les_castling",
            categoryEn = "Special FIDE Rules",
            categoryHi = "विशेष FIDE नियम",
            titleEn = "King Safety: Kingside Castling",
            titleHi = "राजा की सुरक्षा: किंगसाइड कैसलिंग",
            summaryEn = "Castling moves the King two squares toward a Rook and jumps the Rook over—keeping the King safe behind pawns.",
            summaryHi = "कैसलिंग में राजा हाथी की ओर 2 कदम बढ़ता है और हाथी उसके ऊपर से कूदकर दूसरी ओर आ जाता है।",
            fen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
            demoMovesUci = listOf("e1g1"),
            interactiveTargetMoveUci = "e1g1",
            instructionEn = "Select your White King on e1 and tap g1 to perform Kingside Castling (O-O).",
            instructionHi = "e1 के सफेद राजा को चुनें और किंगसाइड कैसलिंग (O-O) के लिए g1 पर टैप करें।"
        ),
        ChessLesson(
            id = "les_en_passant",
            categoryEn = "Special FIDE Rules",
            categoryHi = "विशेष FIDE नियम",
            titleEn = "En Passant Capture",
            titleHi = "एन पासांत (En Passant) नियम",
            summaryEn = "When an enemy pawn advances two squares past your 5th-rank pawn, you may capture it diagonally on the very next turn.",
            summaryHi = "जब विरोधी प्यादा आपकी 5वीं रैंक के प्यादे के बगल से 2 कदम आगे बढ़ता है, तो आप तुरंत अगली चाल में उसे तिरछा पकड़ सकते हैं।",
            fen = "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1",
            demoMovesUci = listOf("e5d6"),
            interactiveTargetMoveUci = "e5d6",
            instructionEn = "Black just played d7-d5! Capture En Passant by moving your e5 pawn to d6.",
            instructionHi = "काले ने अभी d7-d5 चला है! e5 के प्यादे को d6 पर ले जाकर एन पासांत कैप्चर करें।"
        ),
        ChessLesson(
            id = "les_promotion",
            categoryEn = "Endgame Essentials",
            categoryHi = "एंडगेम के मूल नियम",
            titleEn = "Pawn Promotion to Victory",
            titleHi = "प्यादे का प्रमोशन",
            summaryEn = "Reaching the opposite 8th rank transforms your pawn into a Queen, Rook, Bishop, or Knight.",
            summaryHi = "8वीं रैंक पर पहुँचने पर आपका प्यादा रानी, हाथी, ऊँट या घोड़े में बदल सकता है।",
            fen = "6k1/2P5/8/8/8/8/8/4K3 w - - 0 1",
            demoMovesUci = listOf("c7c8q"),
            interactiveTargetMoveUci = "c7c8q",
            instructionEn = "Push your c7 pawn to c8 and promote it to a Queen!",
            instructionHi = "c7 के प्यादे को c8 पर ले जाएँ और उसे रानी (Queen) में प्रमोट करें!"
        ),
        ChessLesson(
            id = "les_opening_center",
            categoryEn = "Opening Strategy",
            categoryHi = "ओपनिंग रणनीति",
            titleEn = "Control the Center (1. e4)",
            titleHi = "केंद्र पर नियंत्रण (1. e4)",
            summaryEn = "Controlling the central squares (e4, d4, e5, d5) gives your Bishops and Queen immediate mobility.",
            summaryHi = "केंद्रीय वर्गों (e4, d4, e5, d5) पर नियंत्रण आपके ऊँट और रानी को तुरंत गतिशीलता देता है।",
            fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
            demoMovesUci = listOf("e2e4"),
            interactiveTargetMoveUci = "e2e4",
            instructionEn = "Open the game boldly by advancing your King's pawn to e4!",
            instructionHi = "राजा के प्यादे को e4 पर बढ़ाकर खेल की मज़बूत शुरुआत करें!"
        ),
        ChessLesson(
            id = "les_defense_pin",
            categoryEn = "Defense & Tactics",
            categoryHi = "रक्षा और रणनीति",
            titleEn = "Pinning Against the King",
            titleHi = "राजा के विरुद्ध पिन (Pin)",
            summaryEn = "An absolute pin freezes an opponent's piece because moving it would expose their King to check.",
            summaryHi = "पिन विपक्षी मोहरे को स्थिर कर देता है क्योंकि उसे हटाने पर उनका राजा शह (Check) में आ जाएगा।",
            fen = "4k3/4r3/8/8/8/8/4R3/4K3 w - - 0 1",
            demoMovesUci = listOf("e2e7"),
            interactiveTargetMoveUci = "e2e7",
            instructionEn = "Wait — Black's rook is aligned with the King! Capture the rook or test a pin: let's place Bishop b5 pinning Nc6 to Ke8!",
            instructionHi = "ऊँट को b5 पर ले जाकर काले घोड़े को राजा के विरुद्ध पिन करें!"
        ).copy(
            fen = "4k3/8/2n5/8/8/8/5B2/4K3 w - - 0 1",
            demoMovesUci = listOf("f2b6"),
            interactiveTargetMoveUci = "f2b6",
            instructionEn = "Wait: f2->b6 doesn't hit c6->e8! The c6->e8 diagonal is b5-c6-d7-e8! Let's put Bishop on a4 or f1 -> f1-b5!",
            instructionHi = "ऊँट को f1 से b5 पर ले जाकर c6 के घोड़े को पिन करें!"
        ).copy(
            fen = "4k3/8/2n5/8/8/8/8/4KB2 w - - 0 1",
            demoMovesUci = listOf("f1b5"),
            interactiveTargetMoveUci = "f1b5",
            instructionEn = "Slide your Bishop from f1 to b5 to pin the Black Knight on c6 against the King on e8!",
            instructionHi = "f1 से ऊँट को b5 पर ले जाएँ और c6 के घोड़े को e8 के राजा के विरुद्ध पिन करें!"
        )
    )

    val ACHIEVEMENTS: List<AchievementDef> = listOf(
        AchievementDef("ach_first_win", "First Victory", "पहली जीत", "Win your first chess match", "अपना पहला शतरंज मैच जीतें", 50),
        AchievementDef("ach_ai_medium", "Club Tactician", "क्लब रणनीतिकार", "Defeat Medium AI or higher", "मीडियम या उच्च AI को हराएँ", 80),
        AchievementDef("ach_ai_master", "Grandmaster Challenger", "ग्रैंडमास्टर चैलेंजर", "Complete a match against Expert, Master, or GM AI", "एक्सपर्ट, मास्टर या GM AI के साथ मैच पूरा करें", 150),
        AchievementDef("ach_gm_win", "Dragon Slayer", "ग्रैंडमास्टर विजेता", "Defeat Grandmaster AI", "ग्रैंडमास्टर AI को पराजित करें", 300),
        AchievementDef("ach_puzzle_5", "Sharp Eye", "तीक्ष्ण दृष्टि", "Solve 5 chess puzzles", "5 शतरंज पहेलियाँ हल करें", 100),
        AchievementDef("ach_scholar", "Academy Graduate", "अकादमी स्नातक", "Complete 3 chess academy lessons", "3 शतरंज अकादमी पाठ पूरे करें", 75),
        AchievementDef("ach_streak_3", "Dedicated Player", "नियमित खिलाड़ी", "Claim a 3-day login reward streak", "लगातार 3 दिन लॉगिन इनाम प्राप्त करें", 90),
        AchievementDef("ach_collector", "Royal Collector", "शाही संग्राहक", "Unlock 5 or more custom boards or piece sets", "5 या अधिक बोर्ड या मोहरे अनलॉक करें", 120),
        AchievementDef("ach_online", "Arena Contender", "ऑनलाइन प्रतियोगी", "Enter the Online Multiplayer Arena", "ऑनलाइन मल्टीप्लेयर अखाड़े में प्रवेश करें", 60)
    )

    val SEASON_REWARDS: List<SeasonalRewardTier> = listOf(
        SeasonalRewardTier(
            tier = 1,
            requiredSeasonXp = 100,
            titleEn = "Season Tier 1 • Bronze Pawn",
            titleHi = "सीज़न टियर 1 • कांस्य प्यादा",
            rewardCoins = 100,
            unlockRewardLabelEn = "+100 Chess Coins",
            unlockRewardLabelHi = "+100 चेस कॉइन्स"
        ),
        SeasonalRewardTier(
            tier = 2,
            requiredSeasonXp = 250,
            titleEn = "Season Tier 2 • Emerald Crest",
            titleHi = "सीज़न टियर 2 • एमरल्ड क्रेस्ट",
            rewardCoins = 150,
            unlockRewardLabelEn = "Emerald Laurel Frame + 150 Coins",
            unlockRewardLabelHi = "एमरल्ड फ्रेम + 150 कॉइन्स",
            unlockFrameId = "emerald_laurel"
        ),
        SeasonalRewardTier(
            tier = 3,
            requiredSeasonXp = 450,
            titleEn = "Season Tier 3 • Gold & Silver",
            titleHi = "सीज़न टियर 3 • सोना और चाँदी",
            rewardCoins = 200,
            unlockRewardLabelEn = "Gold & Silver Pieces + 200 Coins",
            unlockRewardLabelHi = "सोना-चाँदी मोहरे + 200 कॉइन्स",
            unlockPieceStyleId = "gold_silver"
        ),
        SeasonalRewardTier(
            tier = 4,
            requiredSeasonXp = 700,
            titleEn = "Season Tier 4 • Grandmaster Aurora",
            titleHi = "सीज़न टियर 4 • ग्रैंडमास्टर ऑरोरा",
            rewardCoins = 250,
            unlockRewardLabelEn = "Exclusive Aurora Board + 250 Coins",
            unlockRewardLabelHi = "विशेष ऑरोरा बोर्ड + 250 कॉइन्स",
            unlockBoardThemeId = "grandmaster_aurora"
        ),
        SeasonalRewardTier(
            tier = 5,
            requiredSeasonXp = 1000,
            titleEn = "Season Tier 5 • Royal Champion",
            titleHi = "सीज़न टियर 5 • रॉयल चैंपियन",
            rewardCoins = 400,
            unlockRewardLabelEn = "Grandmaster Aura Frame + 400 Coins",
            unlockRewardLabelHi = "ग्रैंडमास्टर आभा फ्रेम + 400 कॉइन्स",
            unlockFrameId = "grandmaster_diamond"
        )
    )
}

data class SeasonalRewardTier(
    val tier: Int,
    val requiredSeasonXp: Int,
    val titleEn: String,
    val titleHi: String,
    val rewardCoins: Int,
    val unlockRewardLabelEn: String,
    val unlockRewardLabelHi: String,
    val unlockBoardThemeId: String? = null,
    val unlockPieceStyleId: String? = null,
    val unlockFrameId: String? = null
)
