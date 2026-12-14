package com.example.chess.engine

object FenCodec {
    fun toFen(position: ChessPosition): String {
        val sb = StringBuilder(90)
        for (row in 0..7) {
            var emptyCount = 0
            for (col in 0..7) {
                val p = position.board[row * 8 + col]
                if (p == null) {
                    emptyCount++
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount)
                        emptyCount = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (emptyCount > 0) sb.append(emptyCount)
            if (row < 7) sb.append('/')
        }
        sb.append(' ').append(if (position.turn == ChessColor.WHITE) 'w' else 'b')
        sb.append(' ').append(position.castlingRights.toFen())
        sb.append(' ').append(position.enPassantTarget?.toAlgebraic() ?: "-")
        sb.append(' ').append(position.halfMoveClock)
        sb.append(' ').append(position.fullMoveNumber)
        return sb.toString()
    }

    fun fromFen(fen: String): ChessPosition? {
        val parts = fen.trim().split(Regex("\\s+"))
        if (parts.size < 4) return null
        val rows = parts[0].split('/')
        if (rows.size != 8) return null

        val board = MutableList<Piece?>(64) { null }
        for (row in 0..7) {
            var col = 0
            for (ch in rows[row]) {
                if (ch.isDigit()) {
                    col += ch.digitToInt()
                } else {
                    val type = PieceType.fromFenChar(ch) ?: return null
                    val color = if (ch.isUpperCase()) ChessColor.WHITE else ChessColor.BLACK
                    if (col !in 0..7) return null
                    board[row * 8 + col] = Piece(type, color)
                    col++
                }
            }
            if (col != 8) return null
        }

        val turn = when (parts[1]) {
            "w" -> ChessColor.WHITE
            "b" -> ChessColor.BLACK
            else -> return null
        }
        val castling = CastlingRights.fromFen(parts[2])
        val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
        val halfMove = parts.getOrNull(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

        return ChessPosition(
            board = board,
            turn = turn,
            castlingRights = castling,
            enPassantTarget = ep,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
    }
}

object PgnCodec {
    fun exportPgn(
        event: String = "Game of Chess Match",
        white: String = "White",
        black: String = "Black",
        result: String = "*",
        movesSan: List<String>,
        initialFen: String? = null
    ): String {
        val sb = StringBuilder()
        sb.append("[Event \"$event\"]\n")
        sb.append("[Site \"Game of Chess – Chess Master\"]\n")
        sb.append("[White \"$white\"]\n")
        sb.append("[Black \"$black\"]\n")
        sb.append("[Result \"$result\"]\n")
        if (initialFen != null && initialFen != ChessPosition.INITIAL_FEN) {
            sb.append("[FEN \"$initialFen\"]\n")
            sb.append("[SetUp \"1\"]\n")
        }
        sb.append("\n")
        for (i in movesSan.indices) {
            if (i % 2 == 0) {
                sb.append("${i / 2 + 1}. ")
            }
            sb.append(movesSan[i]).append(' ')
        }
        sb.append(result)
        return sb.toString().trim()
    }

    fun parsePgnMoves(pgnText: String): List<ChessMove>? {
        val cleaned = pgnText
            .replace(Regex("\\[[^\\]]*]"), " ")
            .replace(Regex("\\{[^}]*}"), " ")
            .replace(Regex(";[^\\n]*"), " ")
            .trim()
        if (cleaned.isBlank()) return emptyList()

        val tokens = cleaned.split(Regex("\\s+")).filter { token ->
            token.isNotBlank() &&
                !token.matches(Regex("^\\d+\\.+$")) &&
                token !in setOf("1-0", "0-1", "1/2-1/2", "*")
        }

        var pos = ChessPosition.initial()
        val result = mutableListOf<ChessMove>()
        for (rawToken in tokens) {
            val cleanSan = rawToken.replace(Regex("^\\d+\\.+"), "").trimEnd('+', '#', '!', '?')
            if (cleanSan.isEmpty()) continue
            val legal = ChessRules.legalMoves(pos)
            val matched = legal.firstOrNull { move ->
                val candidateSan = ChessRules.sanForMove(pos, move).trimEnd('+', '#')
                candidateSan == cleanSan
            } ?: return null
            result.add(matched)
            pos = ChessRules.applyMoveRaw(pos, matched)
        }
        return result
    }
}

data class OpeningEntry(
    val name: String,
    val nameHi: String,
    val eco: String,
    val moves: List<String>,
    val description: String,
    val descriptionHi: String
)

object OpeningBook {
    val OPENINGS = listOf(
        OpeningEntry("Ruy Lopez", "रुई लोपेज़", "C60", listOf("e4", "e5", "Nf3", "Nc6", "Bb5"),
            "Classic Spanish Opening pressuring Black's knight on c6.",
            "c6 पर काले घोड़े पर दबाव बनाने वाली क्लासिक स्पेनिश ओपनिंग।"),
        OpeningEntry("Italian Game", "इटैलियन गेम", "C50", listOf("e4", "e5", "Nf3", "Nc6", "Bc4"),
            "Rapid piece development targeting the vulnerable f7 square.",
            "f7 मोहरे को निशाना बनाते हुए तेज़ मोहरे विकास।"),
        OpeningEntry("Sicilian Defense", "सिसिलियन डिफेंस", "B20", listOf("e4", "c5"),
            "Sharp asymmetrical counter-attack fighting for the center.",
            "केंद्र के लिए तेज़ असंतुलित जवाबी हमला।"),
        OpeningEntry("French Defense", "फ्रेंच डिफेंस", "C00", listOf("e4", "e6"),
            "Solid counter-attack preparing d5 to challenge e4.",
            "e4 को चुनौती देने के लिए d5 की तैयारी करने वाला मज़बूत बचाव।"),
        OpeningEntry("Caro-Kann Defense", "कैरो-कान डिफेंस", "B10", listOf("e4", "c6"),
            "Resilient structural defense preparing d5 with c6 support.",
            "c6 के सहारे d5 की तैयारी के साथ टिकाऊ संरचनात्मक बचाव।"),
        OpeningEntry("Queen's Gambit", "क्वीन्स गैम्बिट", "D06", listOf("d4", "d5", "c4"),
            "Classical central pawn sacrifice for rapid development and space.",
            "तेज़ विकास और स्थान के लिए केंद्र मोहरे की शास्त्रीय कुर्बानी।"),
        OpeningEntry("King's Indian Defense", "किंग्स इंडियन डिफेंस", "E60", listOf("d4", "Nf6", "c4", "g6"),
            "Hypermodern kingside fianchetto leading to dynamic attacks.",
            "राजा की ओर फियानचेटो से गतिशील आक्रमण।"),
        OpeningEntry("London System", "लंदन सिस्टम", "D02", listOf("d4", "d5", "Bf4"),
            "Reliable, flexible pyramid setup suitable for all levels.",
            "सभी स्तरों के लिए विश्वसनीय और लचीली पिरामिड संरचना।"),
        OpeningEntry("Scandinavian Defense", "स्कैंडिनेवियन डिफेंस", "B01", listOf("e4", "d5"),
            "Immediate central challenge against White's king pawn.",
            "सफेद के राजा के मोहरे के विरुद्ध तुरंत केंद्रीय चुनौती।")
    )

    fun detectOpening(sans: List<String>): OpeningEntry? {
        if (sans.isEmpty()) return null
        return OPENINGS
            .filter { entry ->
                sans.size >= entry.moves.size &&
                    entry.moves.indices.all { idx -> sans[idx] == entry.moves[idx] }
            }
            .maxByOrNull { it.moves.size }
    }
}
