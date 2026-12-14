package com.example.chess.engine

import kotlin.math.abs

/**
 * Bilingual (English + Hindi) Chess AI Coach engine providing real-time move evaluation,
 * threat detection, forced-mate prediction, opening guidance, and personalized study plans.
 */
object ChessCoachEngine {

    fun inspectPosition(
        position: ChessPosition,
        playerColor: ChessColor,
        detectedOpening: OpeningEntry? = null,
        playerElo: Int = 1200,
        recentBlunders: Int = 0
    ): CoachingSnapshot {
        val bestPair = ChessAiEngine.suggestBestMove(position)
        val bestMove = bestPair?.first
        val bestSan = bestMove?.let { ChessRules.sanForMove(position, it) }
        val predictedReply = bestMove?.let { ChessAiEngine.predictOpponentReply(position, it) }
        val predictedReplySan = if (bestMove != null && predictedReply != null) {
            val afterBest = ChessRules.applyMoveRaw(position, bestMove)
            ChessRules.sanForMove(afterBest, predictedReply)
        } else null

        val mateIn = ChessAiEngine.findForcedMateInMoves(position, maxMoves = 2)

        val threatsEn = mutableListOf<String>()
        val threatsHi = mutableListOf<String>()
        val enemy = playerColor.opposite()

        if (ChessRules.isInCheck(position, playerColor)) {
            threatsEn += "Your King is in check! Resolve the check immediately."
            threatsHi += "आपका राजा शह (Check) में है! तुरंत बचाव करें।"
        }

        // Scan valuable friendly pieces under attack by enemy
        val valuableTypes = setOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
        for (idx in 0 until 64) {
            val sq = Square.fromIndex(idx)
            val piece = position.pieceAt(sq) ?: continue
            if (piece.color == playerColor && piece.type in valuableTypes) {
                val attackedByEnemy = ChessRules.isSquareAttacked(position.board, sq, enemy)
                val defendedBySelf = ChessRules.isSquareAttacked(position.board, sq, playerColor)
                if (attackedByEnemy && !defendedBySelf) {
                    val pieceEn = pieceNameEn(piece.type)
                    val pieceHi = pieceNameHi(piece.type)
                    threatsEn += "Undefended $pieceEn on ${sq.toAlgebraic()} is under attack!"
                    threatsHi += "${sq.toAlgebraic()} पर असुरक्षित $pieceHi पर हमला है!"
                }
            }
        }

        if (mateIn != null) {
            threatsEn += "Forced Checkmate in $mateIn move(s) available!"
            threatsHi += "$mateIn चाल में अनिवार्य चेकमेट उपलब्ध है!"
        }

        val coachTipEn: String
        val coachTipHi: String
        when {
            mateIn != null && bestSan != null -> {
                coachTipEn = "Checkmate Alert: Play $bestSan to force mate in $mateIn!"
                coachTipHi = "चेकमेट अलर्ट: $mateIn चाल में जीत के लिए $bestSan खेलें!"
            }
            threatsEn.isNotEmpty() && bestSan != null -> {
                coachTipEn = "${threatsEn.first()} Coach suggests $bestSan."
                coachTipHi = "${threatsHi.first()} कोच का सुझाव: $bestSan।"
            }
            detectedOpening != null && bestSan != null -> {
                coachTipEn = "${detectedOpening.name} (${detectedOpening.eco}): Best continuation is $bestSan."
                coachTipHi = "${detectedOpening.nameHi} (${detectedOpening.eco}): सर्वश्रेष्ठ अगली चाल $bestSan है।"
            }
            bestSan != null -> {
                val after = ChessRules.applyMoveRaw(position, bestMove)
                val isCheck = ChessRules.isInCheck(after, after.turn)
                val isCapture = position.pieceAt(bestMove.to) != null || bestMove.isEnPassant
                coachTipEn = when {
                    bestMove.isCastleKingSide || bestMove.isCastleQueenSide ->
                        "Coach suggests $bestSan to castle your King to safety and activate the Rook."
                    isCheck ->
                        "Coach suggests $bestSan to seize the initiative with a forcing check."
                    isCapture ->
                        "Coach suggests $bestSan to win material or favorable piece trades."
                    else ->
                        "Coach suggests $bestSan to strengthen piece coordination and center control."
                }
                coachTipHi = when {
                    bestMove.isCastleKingSide || bestMove.isCastleQueenSide ->
                        "कोच का सुझाव: राजा की सुरक्षा और हाथी को सक्रिय करने के लिए $bestSan (कैसलिंग) खेलें।"
                    isCheck ->
                        "कोच का सुझाव: विपक्षी राजा पर दबाव बनाने के लिए $bestSan से शह दें।"
                    isCapture ->
                        "कोच का सुझाव: मोहरा जीतने या बेहतर अदला-बदली के लिए $bestSan खेलें।"
                    else ->
                        "कोच का सुझाव: केंद्र और मोहरों के तालमेल के लिए $bestSan मजबूत चाल है।"
                }
            }
            else -> {
                coachTipEn = "Analyze candidate moves carefully before deciding."
                coachTipHi = "निर्णय लेने से पहले संभावित चालों का विश्लेषण करें।"
            }
        }

        val (planEn, planHi) = buildLearningPlan(playerElo, recentBlunders)

        return CoachingSnapshot(
            bestMove = bestMove,
            bestMoveSan = bestSan,
            predictedReplyMove = predictedReply,
            predictedReplySan = predictedReplySan,
            threatsEn = threatsEn,
            threatsHi = threatsHi,
            mateInMoves = mateIn,
            coachTipEn = coachTipEn,
            coachTipHi = coachTipHi,
            recommendedPlanEn = planEn,
            recommendedPlanHi = planHi
        )
    }

    fun explainMoveOutcome(
        beforePos: ChessPosition,
        move: ChessMove,
        san: String,
        bestSan: String,
        quality: MoveQuality,
        cpLoss: Int
    ): Pair<String, String> {
        val after = ChessRules.applyMoveRaw(beforePos, move)
        val gaveCheck = ChessRules.isInCheck(after, after.turn)
        val wasCapture = beforePos.pieceAt(move.to) != null || move.isEnPassant
        val wasCastle = move.isCastleKingSide || move.isCastleQueenSide
        val centralSquare = move.to.row in 3..4 && move.to.col in 3..4

        val en = when (quality) {
            MoveQuality.BEST -> when {
                gaveCheck -> "$san is the top engine move, creating forcing pressure with check."
                wasCastle -> "$san is best — safeguards the King and connects the Rooks."
                wasCapture -> "$san is the strongest tactical capture, gaining decisive advantage."
                centralSquare -> "$san is optimal, seizing central squares and piece activity."
                else -> "$san matches the engine's #1 choice (+accuracy)."
            }
            MoveQuality.GOOD -> "$san is solid; $bestSan was slightly sharper (${cpLoss}cp diff)."
            MoveQuality.INACCURACY -> "$san is slightly passive (-${cpLoss}cp). Consider $bestSan for better activity."
            MoveQuality.MISTAKE -> "$san is a tactical mistake (-${cpLoss}cp) — $bestSan kept your position secure."
            MoveQuality.BLUNDER -> "$san is a critical blunder (-${cpLoss}cp) that drops material or invites mate! $bestSan was needed."
        }

        val hi = when (quality) {
            MoveQuality.BEST -> when {
                gaveCheck -> "$san सर्वश्रेष्ठ चाल है, जो शह देकर दबाव बनाती है।"
                wasCastle -> "$san सबसे अच्छी चाल है — राजा सुरक्षित होता है और हाथी सक्रिय होते हैं।"
                wasCapture -> "$san सबसे मजबूत चाल है, जिससे मोहरों का लाभ मिलता है।"
                centralSquare -> "$san उत्तम चाल है, जिससे केंद्र पर मजबूत नियंत्रण मिलता है।"
                else -> "$san इंजन की #1 सर्वश्रेष्ठ चाल है।"
            }
            MoveQuality.GOOD -> "$san अच्छी चाल है; $bestSan थोड़ा और प्रभावी विकल्प था (${cpLoss}cp अंतर)।"
            MoveQuality.INACCURACY -> "$san थोड़ी निष्क्रिय चाल है (-${cpLoss}cp)। बेहतर गतिविधि के लिए $bestSan चुनें।"
            MoveQuality.MISTAKE -> "$san एक रणनीतिक गलती है (-${cpLoss}cp) — $bestSan स्थिति को सुरक्षित रखता।"
            MoveQuality.BLUNDER -> "$san एक बड़ा ब्लंडर है (-${cpLoss}cp), जिससे मोहरा या खेल फिसल सकता है! सही चाल $bestSan थी।"
        }

        return en to hi
    }

    fun buildLearningPlan(elo: Int, recentBlunders: Int): Pair<String, String> {
        return when {
            recentBlunders >= 2 ->
                "Plan: Daily Blunder Check (3 Mate-in-1 puzzles + Hanging Piece drill)" to
                    "योजना: दैनिक ब्लंडर जाँच (3 मेट-इन-1 पहेलियाँ + असुरक्षित मोहरा अभ्यास)"
            elo < 1000 ->
                "Plan: Opening Principles (Center pawns, Knights before Bishops, Early Castling)" to
                    "योजना: ओपनिंग सिद्धांत (केंद्र प्यादे, ऊँट से पहले घोड़ा, जल्दी कैसलिंग)"
            elo < 1500 ->
                "Plan: Tactical Mastery (Forks, Pins & Italian / Sicilian Opening Prep)" to
                    "योजना: रणनीतिक दक्षता (फ़ॉर्क, पिन और इटैलियन / सिसिलियन ओपनिंग तैयारी)"
            else ->
                "Plan: Grandmaster Endgames (Opposition, Rook 7th Rank & Calculation Depth)" to
                    "योजना: ग्रैंडमास्टर एंडगेम (किंग अपोज़िशन और गहरी गणना)"
        }
    }

    private fun pieceNameEn(type: PieceType): String = when (type) {
        PieceType.KING -> "King"
        PieceType.QUEEN -> "Queen"
        PieceType.ROOK -> "Rook"
        PieceType.BISHOP -> "Bishop"
        PieceType.KNIGHT -> "Knight"
        PieceType.PAWN -> "Pawn"
    }

    private fun pieceNameHi(type: PieceType): String = when (type) {
        PieceType.KING -> "राजा"
        PieceType.QUEEN -> "रानी"
        PieceType.ROOK -> "हाथी"
        PieceType.BISHOP -> "ऊँट"
        PieceType.KNIGHT -> "घोड़ा"
        PieceType.PAWN -> "प्यादा"
    }
}
