package com.example.chess.engine

enum class ChessColor {
    WHITE,
    BLACK;

    fun opposite(): ChessColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanLetter: String, val centipawnValue: Int) {
    KING('k', "K", 20000),
    QUEEN('q', "Q", 900),
    ROOK('r', "R", 500),
    BISHOP('b', "B", 330),
    KNIGHT('n', "N", 320),
    PAWN('p', "", 100);

    companion object {
        fun fromFenChar(c: Char): PieceType? = entries.firstOrNull { it.fenChar == c.lowercaseChar() }
    }
}

data class Piece(val type: PieceType, val color: ChessColor) {
    fun toFenChar(): Char = if (color == ChessColor.WHITE) type.fenChar.uppercaseChar() else type.fenChar
}

data class Square(val row: Int, val col: Int) {
    init {
        require(row in 0..7 && col in 0..7) { "Square out of bounds: ($row, $col)" }
    }

    val index: Int get() = row * 8 + col
    val isLightSquare: Boolean get() = (row + col) % 2 == 0

    fun toAlgebraic(): String = "${'a' + col}${'8' - row}"

    companion object {
        fun fromIndex(idx: Int): Square = Square(idx / 8, idx % 8)

        fun fromAlgebraic(alg: String): Square? {
            if (alg.length != 2) return null
            val col = alg[0].lowercaseChar() - 'a'
            val row = '8' - alg[1]
            return if (row in 0..7 && col in 0..7) Square(row, col) else null
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        val NONE = CastlingRights(false, false, false, false)

        fun fromFen(token: String): CastlingRights {
            if (token == "-") return NONE
            return CastlingRights(
                whiteKingSide = 'K' in token,
                whiteQueenSide = 'Q' in token,
                blackKingSide = 'k' in token,
                blackQueenSide = 'q' in token
            )
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false,
    val isEnPassant: Boolean = false
) {
    fun toUci(): String {
        val promo = promotion?.fenChar?.toString().orEmpty()
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }
}

enum class GameStatus {
    ONGOING,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_THREEFOLD_REPETITION,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_AGREEMENT,
    RESIGNED,
    TIMEOUT;

    val isTerminal: Boolean
        get() = this != ONGOING && this != CHECK
}

data class ChessPosition(
    val board: List<Piece?>,
    val turn: ChessColor = ChessColor.WHITE,
    val castlingRights: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1
) {
    fun pieceAt(square: Square): Piece? = board[square.index]
    fun pieceAt(row: Int, col: Int): Piece? = if (row in 0..7 && col in 0..7) board[row * 8 + col] else null

    fun positionKey(): String {
        val sb = StringBuilder(80)
        for (p in board) {
            sb.append(p?.toFenChar() ?: '.')
        }
        sb.append('|').append(if (turn == ChessColor.WHITE) 'w' else 'b')
        sb.append('|').append(castlingRights.toFen())
        sb.append('|').append(enPassantTarget?.toAlgebraic() ?: "-")
        return sb.toString()
    }

    companion object {
        const val INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        fun initial(): ChessPosition = FenCodec.fromFen(INITIAL_FEN)!!
    }
}

data class MoveRecord(
    val move: ChessMove,
    val san: String,
    val fenAfter: String,
    val positionKeyAfter: String,
    val capturedPiece: Piece? = null,
    val evalCentipawns: Int = 0
)

enum class TimeCategory { BULLET, BLITZ, RAPID, CLASSICAL, UNLIMITED }

data class TimeControlPreset(
    val id: String,
    val label: String,
    val initialSeconds: Int,
    val incrementSeconds: Int,
    val category: TimeCategory,
    val delaySeconds: Int = 0
) {
    val initialMs: Long get() = initialSeconds * 1000L
    val incrementMs: Long get() = incrementSeconds * 1000L
    val delayMs: Long get() = delaySeconds * 1000L

    companion object {
        val PRESETS = listOf(
            TimeControlPreset("bullet_1_0", "1+0", 60, 0, TimeCategory.BULLET),
            TimeControlPreset("bullet_2_1", "2+1", 120, 1, TimeCategory.BULLET),
            TimeControlPreset("blitz_3_0", "3+0", 180, 0, TimeCategory.BLITZ),
            TimeControlPreset("blitz_3_2", "3+2", 180, 2, TimeCategory.BLITZ),
            TimeControlPreset("blitz_5_0", "5+0", 300, 0, TimeCategory.BLITZ),
            TimeControlPreset("rapid_10_0", "10+0", 600, 0, TimeCategory.RAPID),
            TimeControlPreset("rapid_15_10", "15+10", 900, 10, TimeCategory.RAPID),
            TimeControlPreset("classical_30_0", "30+0", 1800, 0, TimeCategory.CLASSICAL),
            TimeControlPreset("unlimited", "∞", 0, 0, TimeCategory.UNLIMITED)
        )
    }
}

enum class AiDifficulty(
    val level: Int,
    val eloEstimate: Int,
    val searchDepth: Int,
    val quiescenceDepth: Int,
    val noiseCp: Int,
    val blunderChancePercent: Int,
    val maxThinkMs: Long
) {
    BEGINNER(1, 450, 1, 0, 160, 35, 250L),
    EASY(2, 850, 2, 1, 75, 14, 380L),
    MEDIUM(3, 1250, 2, 2, 24, 4, 550L),
    HARD(4, 1650, 3, 3, 6, 0, 900L),
    EXPERT(5, 2050, 4, 3, 0, 0, 1450L),
    MASTER(6, 2350, 4, 4, 0, 0, 2200L),
    GRANDMASTER(7, 2650, 5, 4, 0, 0, 2900L)
}

enum class AiPersonality(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val descEn: String,
    val descHi: String
) {
    BALANCED("balanced", "Balanced", "संतुलित", "All-round tactical & positional play", "संतुलित रणनीतिक और स्थितिगत खेल"),
    DEFENSIVE("defensive", "Defensive", "रक्षात्मक", "Fortress king safety & solid pawn shields", "मजबूत किलेबंदी और राजा की सुरक्षा"),
    POSITIONAL("positional", "Positional", "स्थितिगत", "Outposts, center grip & bishop pair", "केंद्र नियंत्रण और मोहरों की श्रेष्ठ स्थिति"),
    GRANDMASTER("grandmaster", "Grandmaster", "ग्रैंडमास्टर", "Deep calculation & opening theory mastery", "गहरी गणना और ओपनिंग सिद्धांत"),
    ADAPTIVE("adaptive", "Adaptive", "अनुकूली", "Scales dynamically to match your strength", "आपकी शक्ति के अनुसार खुद ढलता है")
}

enum class MoveQuality { BEST, GOOD, INACCURACY, MISTAKE, BLUNDER }

data class AnalyzedMove(
    val ply: Int,
    val san: String,
    val color: ChessColor,
    val quality: MoveQuality,
    val cpLoss: Int,
    val bestMoveSan: String,
    val explanationEn: String = "",
    val explanationHi: String = ""
)

data class MoveCoachNote(
    val san: String,
    val quality: MoveQuality,
    val cpLoss: Int,
    val bestMoveSan: String,
    val explanationEn: String,
    val explanationHi: String
)

data class CoachingSnapshot(
    val bestMove: ChessMove?,
    val bestMoveSan: String?,
    val predictedReplyMove: ChessMove?,
    val predictedReplySan: String?,
    val threatsEn: List<String>,
    val threatsHi: List<String>,
    val mateInMoves: Int?,
    val coachTipEn: String,
    val coachTipHi: String,
    val recommendedPlanEn: String,
    val recommendedPlanHi: String
)

data class GameAnalysisSummary(
    val whiteAccuracy: Int,
    val blackAccuracy: Int,
    val analyzedMoves: List<AnalyzedMove>,
    val mistakesCount: Int,
    val blundersCount: Int,
    val bestMovesCount: Int = 0,
    val openingScore: Int = 80,
    val tacticalScore: Int = 80,
    val endgameScore: Int = 80,
    val trainingFocusEn: String = "",
    val trainingFocusHi: String = ""
)
