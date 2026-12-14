package com.example.chess.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Pure-Kotlin Minimax + Alpha-Beta + Quiescence + MVV-LVA + Piece-Square Table + Opening Book
 * chess engine with 6 calibrated difficulty levels, hint suggestion, and post-game analysis.
 */
object ChessAiEngine {

    private val pawnTable = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
         5,  5, 10, 27, 27, 10,  5,  5,
         0,  0,  0, 24, 24,  0,  0,  0,
         5, -5,-10,  0,  0,-10, -5,  5,
         5, 10, 10,-22,-22, 10, 10,  5,
         0,  0,  0,  0,  0,  0,  0,  0
    )

    private val knightTable = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 12, 16, 16, 12,  0,-30,
        -30,  5, 16, 22, 22, 16,  5,-30,
        -30,  0, 16, 22, 22, 16,  0,-30,
        -30,  5, 12, 16, 16, 12,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val bishopTable = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  8, 12, 12,  8,  0,-10,
        -10,  6,  6, 12, 12,  6,  6,-10,
        -10,  0, 12, 12, 12, 12,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  6,  0,  0,  0,  0,  6,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val rookTable = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
         5, 12, 12, 12, 12, 12, 12,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
         0,  0,  0,  6,  6,  0,  0,  0
    )

    private val queenTable = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
         -5,  0,  5,  5,  5,  5,  0, -5,
          0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val kingMidTable = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
         20, 20,  0,  0,  0,  0, 20, 20,
         20, 30, 10,  0,  0, 10, 30, 20
    )

    private val kingEndTable = intArrayOf(
        -50,-40,-30,-20,-20,-30,-40,-50,
        -30,-20,-10,  0,  0,-10,-20,-30,
        -30,-10, 20, 30, 30, 20,-10,-30,
        -30,-10, 30, 40, 40, 30,-10,-30,
        -30,-10, 30, 40, 40, 30,-10,-30,
        -30,-10, 20, 30, 30, 20,-10,-30,
        -30,-30,  0,  0,  0,  0,-30,-30,
        -50,-30,-30,-30,-30,-30,-30,-50
    )

    // Compact Grandmaster Opening Book (UCI replies for opening move histories)
    private val bookLines = listOf(
        listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6"),
        listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5"),
        listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3"),
        listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6"),
        listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7"),
        listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3"),
        listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3"),
        listOf("d2d4", "d7d5", "c1f4", "g8f6", "e2e3")
    )

    fun chooseMove(
        position: ChessPosition,
        difficulty: AiDifficulty,
        moveHistoryUci: List<String> = emptyList(),
        customThinkMs: Long? = null,
        personality: AiPersonality = AiPersonality.BALANCED,
        playerElo: Int = 1200
    ): ChessMove? {
        val legal = ChessRules.legalMoves(position)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal[0]

        val effectiveDiff = if (personality == AiPersonality.ADAPTIVE) {
            when {
                playerElo < 750 -> AiDifficulty.BEGINNER
                playerElo < 1050 -> AiDifficulty.EASY
                playerElo < 1400 -> AiDifficulty.MEDIUM
                playerElo < 1750 -> AiDifficulty.HARD
                playerElo < 2150 -> AiDifficulty.EXPERT
                else -> AiDifficulty.MASTER
            }
        } else if (personality == AiPersonality.GRANDMASTER && difficulty.level < AiDifficulty.GRANDMASTER.level) {
            AiDifficulty.GRANDMASTER
        } else {
            difficulty
        }

        // Opening book lookup for Medium..Grandmaster
        if (effectiveDiff.level >= 3 && moveHistoryUci.size < 9) {
            val matchingBookReplies = bookLines.mapNotNull { line ->
                if (line.size > moveHistoryUci.size &&
                    moveHistoryUci.indices.all { line[it] == moveHistoryUci[it] }
                ) {
                    val uci = line[moveHistoryUci.size]
                    legal.firstOrNull { it.toUci() == uci }
                } else null
            }
            if (matchingBookReplies.isNotEmpty()) {
                return matchingBookReplies[Random.nextInt(matchingBookReplies.size)]
            }
        }

        // Beginner intentional inaccuracy/randomness
        if (effectiveDiff.blunderChancePercent > 0 && Random.nextInt(100) < effectiveDiff.blunderChancePercent) {
            return legal[Random.nextInt(legal.size)]
        }

        val deadline = System.currentTimeMillis() + (customThinkMs ?: effectiveDiff.maxThinkMs)
        val ordered = orderMoves(position, legal, null)

        var bestMove = ordered[0]
        val scoredMoves = mutableListOf<Pair<ChessMove, Int>>()

        // Iterative deepening up to effectiveDiff.searchDepth
        for (depth in 1..effectiveDiff.searchDepth) {
            if (depth > 1 && System.currentTimeMillis() >= deadline) break
            scoredMoves.clear()
            var alpha = -1_000_000
            val beta = 1_000_000
            val currentOrdered = if (depth == 1) ordered else orderMoves(position, legal, bestMove)

            for (move in currentOrdered) {
                val next = ChessRules.applyMoveRaw(position, move)
                val score = -alphaBeta(
                    position = next,
                    depth = depth - 1,
                    quiescenceLeft = effectiveDiff.quiescenceDepth,
                    alpha = -beta,
                    beta = -alpha,
                    deadline = deadline,
                    personality = personality
                )
                scoredMoves.add(move to score)
                if (score > alpha) {
                    alpha = score
                    bestMove = move
                }
                if (System.currentTimeMillis() >= deadline && scoredMoves.isNotEmpty()) break
            }
        }

        if (effectiveDiff.noiseCp > 0 && scoredMoves.size > 1) {
            val bestScore = scoredMoves.maxOf { it.second }
            val nearBest = scoredMoves.filter { bestScore - it.second <= effectiveDiff.noiseCp }
            if (nearBest.isNotEmpty()) {
                return nearBest[Random.nextInt(nearBest.size)].first
            }
        }

        return bestMove
    }

    fun suggestBestMove(position: ChessPosition): Pair<ChessMove, Int>? {
        val legal = ChessRules.legalMoves(position)
        if (legal.isEmpty()) return null
        val deadline = System.currentTimeMillis() + 900L
        var bestMove = legal[0]
        var bestScore = Int.MIN_VALUE / 2
        val ordered = orderMoves(position, legal, null)
        for (move in ordered) {
            val next = ChessRules.applyMoveRaw(position, move)
            val score = -alphaBeta(next, depth = 2, quiescenceLeft = 3, alpha = -1_000_000, beta = 1_000_000, deadline = deadline)
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
        }
        val whitePerspective = if (position.turn == ChessColor.WHITE) bestScore else -bestScore
        return bestMove to whitePerspective
    }

    fun predictOpponentReply(position: ChessPosition, candidateMove: ChessMove): ChessMove? {
        val after = ChessRules.applyMoveRaw(position, candidateMove)
        val legalReplies = ChessRules.legalMoves(after)
        if (legalReplies.isEmpty()) return null
        val deadline = System.currentTimeMillis() + 300L
        var bestReply = legalReplies[0]
        var bestScore = Int.MIN_VALUE / 2
        for (reply in orderMoves(after, legalReplies, null)) {
            val afterReply = ChessRules.applyMoveRaw(after, reply)
            val score = -alphaBeta(afterReply, depth = 1, quiescenceLeft = 2, alpha = -1_000_000, beta = 1_000_000, deadline = deadline)
            if (score > bestScore) {
                bestScore = score
                bestReply = reply
            }
        }
        return bestReply
    }

    fun findForcedMateInMoves(position: ChessPosition, maxMoves: Int = 2): Int? {
        val legal = ChessRules.legalMoves(position)
        if (legal.isEmpty()) return null
        fun isMate(p: ChessPosition): Boolean = ChessRules.isInCheck(p, p.turn) && ChessRules.legalMoves(p).isEmpty()
        // Mate in 1 check
        for (m in legal) {
            val next = ChessRules.applyMoveRaw(position, m)
            if (isMate(next)) return 1
        }
        if (maxMoves < 2) return null
        // Mate in 2 check (checks & forcing captures only for speed)
        val checks = legal.filter { m ->
            val next = ChessRules.applyMoveRaw(position, m)
            ChessRules.isInCheck(next, next.turn)
        }
        for (m in checks) {
            val next = ChessRules.applyMoveRaw(position, m)
            val replies = ChessRules.legalMoves(next)
            if (replies.isEmpty()) continue
            val allRepliesLoseInOne = replies.all { reply ->
                val afterReply = ChessRules.applyMoveRaw(next, reply)
                ChessRules.legalMoves(afterReply).any { m2 ->
                    isMate(ChessRules.applyMoveRaw(afterReply, m2))
                }
            }
            if (allRepliesLoseInOne) return 2
        }
        return null
    }

    fun evaluateWhiteCentipawns(position: ChessPosition): Int {
        val score = evaluateSideToMove(position, AiPersonality.BALANCED)
        return if (position.turn == ChessColor.WHITE) score else -score
    }

    fun analyzeGame(moves: List<MoveRecord>, initialPosition: ChessPosition = ChessPosition.initial()): GameAnalysisSummary {
        var pos = initialPosition
        val analyzed = mutableListOf<AnalyzedMove>()
        val whiteLosses = mutableListOf<Int>()
        val blackLosses = mutableListOf<Int>()
        val openingLosses = mutableListOf<Int>()
        val tacticalLosses = mutableListOf<Int>()
        val endgameLosses = mutableListOf<Int>()
        var mistakes = 0
        var blunders = 0
        var bestMoves = 0

        for (i in moves.indices) {
            val rec = moves[i]
            val turn = pos.turn
            val bestPair = suggestBestMove(pos)
            val bestMove = bestPair?.first
            val bestSan = bestMove?.let { ChessRules.sanForMove(pos, it) } ?: rec.san
            val bestScoreSide = bestMove?.let {
                val afterBest = ChessRules.applyMoveRaw(pos, it)
                -alphaBeta(afterBest, depth = 1, quiescenceLeft = 2, alpha = -1_000_000, beta = 1_000_000, deadline = System.currentTimeMillis() + 180L)
            } ?: 0

            val afterPlayed = ChessRules.applyMoveRaw(pos, rec.move)
            val playedScoreSide = -alphaBeta(afterPlayed, depth = 1, quiescenceLeft = 2, alpha = -1_000_000, beta = 1_000_000, deadline = System.currentTimeMillis() + 180L)
            val cpLoss = (bestScoreSide - playedScoreSide).coerceAtLeast(0)

            val quality = when {
                bestMove == rec.move || cpLoss <= 15 -> {
                    bestMoves++
                    MoveQuality.BEST
                }
                cpLoss <= 50 -> MoveQuality.GOOD
                cpLoss <= 115 -> MoveQuality.INACCURACY
                cpLoss <= 240 -> {
                    mistakes++
                    MoveQuality.MISTAKE
                }
                else -> {
                    blunders++
                    MoveQuality.BLUNDER
                }
            }

            if (turn == ChessColor.WHITE) whiteLosses.add(cpLoss) else blackLosses.add(cpLoss)
            when {
                i < 12 -> openingLosses.add(cpLoss)
                pos.board.count { it != null && it.type != PieceType.KING && it.type != PieceType.PAWN } <= 6 -> endgameLosses.add(cpLoss)
                else -> tacticalLosses.add(cpLoss)
            }

            val (expEn, expHi) = ChessCoachEngine.explainMoveOutcome(pos, rec.move, rec.san, bestSan, quality, cpLoss)

            analyzed.add(
                AnalyzedMove(
                    ply = i + 1,
                    san = rec.san,
                    color = turn,
                    quality = quality,
                    cpLoss = cpLoss,
                    bestMoveSan = bestSan,
                    explanationEn = expEn,
                    explanationHi = expHi
                )
            )
            pos = afterPlayed
        }

        fun lossesToAccuracy(losses: List<Int>): Int {
            if (losses.isEmpty()) return 90
            val avgLoss = losses.average()
            return (100.0 - (avgLoss * 0.22)).toInt().coerceIn(25, 100)
        }

        val openingAcc = lossesToAccuracy(openingLosses)
        val tacticalAcc = lossesToAccuracy(tacticalLosses)
        val endgameAcc = lossesToAccuracy(endgameLosses)

        val focusEn = when {
            blunders > 0 -> "Focus on blunder checks & undefended piece scans before moving."
            openingAcc < tacticalAcc && openingAcc < endgameAcc -> "Study opening development & quick castling lines."
            endgameAcc < tacticalAcc -> "Practice pawn promotion races and king opposition endgames."
            else -> "Sharpen 2-move tactical puzzles for forks and pins."
        }
        val focusHi = when {
            blunders > 0 -> "चाल चलने से पहले असुरक्षित मोहरों और ब्लंडर की जाँच पर ध्यान दें।"
            openingAcc < tacticalAcc && openingAcc < endgameAcc -> "ओपनिंग विकास और त्वरित कैसलिंग का अभ्यास करें।"
            endgameAcc < tacticalAcc -> "एंडगेम में प्यादे के प्रमोशन और राजा के उपयोग का अभ्यास करें।"
            else -> "फ़ॉर्क और पिन की 2-चाल वाली रणनीतिक पहेलियों का अभ्यास करें।"
        }

        return GameAnalysisSummary(
            whiteAccuracy = lossesToAccuracy(whiteLosses),
            blackAccuracy = lossesToAccuracy(blackLosses),
            analyzedMoves = analyzed,
            mistakesCount = mistakes,
            blundersCount = blunders,
            bestMovesCount = bestMoves,
            openingScore = openingAcc,
            tacticalScore = tacticalAcc,
            endgameScore = endgameAcc,
            trainingFocusEn = focusEn,
            trainingFocusHi = focusHi
        )
    }

    private fun alphaBeta(
        position: ChessPosition,
        depth: Int,
        quiescenceLeft: Int,
        alpha: Int,
        beta: Int,
        deadline: Long,
        personality: AiPersonality = AiPersonality.BALANCED
    ): Int {
        if (depth <= 0 || System.currentTimeMillis() >= deadline) {
            return quiescence(position, quiescenceLeft, alpha, beta, deadline, personality)
        }

        val legal = ChessRules.legalMoves(position)
        if (legal.isEmpty()) {
            return if (ChessRules.isInCheck(position, position.turn)) {
                -100_000 - depth * 100
            } else {
                0
            }
        }
        if (position.halfMoveClock >= 100 || ChessRules.isInsufficientMaterial(position)) {
            return 0
        }

        val ordered = orderMoves(position, legal, null)
        var currentAlpha = alpha
        for (move in ordered) {
            val next = ChessRules.applyMoveRaw(position, move)
            val score = -alphaBeta(next, depth - 1, quiescenceLeft, -beta, -currentAlpha, deadline, personality)
            if (score >= beta) return beta
            if (score > currentAlpha) currentAlpha = score
        }
        return currentAlpha
    }

    private fun quiescence(
        position: ChessPosition,
        quiescenceLeft: Int,
        alpha: Int,
        beta: Int,
        deadline: Long,
        personality: AiPersonality
    ): Int {
        val standPat = evaluateSideToMove(position, personality)
        if (quiescenceLeft <= 0 || System.currentTimeMillis() >= deadline) return standPat
        if (standPat >= beta) return beta
        var currentAlpha = max(alpha, standPat)

        val tacticalMoves = ChessRules.legalMoves(position).filter { move ->
            position.pieceAt(move.to) != null || move.isEnPassant || move.promotion != null
        }
        val ordered = orderMoves(position, tacticalMoves, null)
        for (move in ordered) {
            val next = ChessRules.applyMoveRaw(position, move)
            val score = -quiescence(next, quiescenceLeft - 1, -beta, -currentAlpha, deadline, personality)
            if (score >= beta) return beta
            if (score > currentAlpha) currentAlpha = score
        }
        return currentAlpha
    }

    private fun orderMoves(
        position: ChessPosition,
        moves: List<ChessMove>,
        pvMove: ChessMove?
    ): List<ChessMove> {
        return moves.sortedByDescending { move ->
            if (move == pvMove) return@sortedByDescending 10_000_000
            var score = 0
            val captured = position.pieceAt(move.to)
            val attacker = position.pieceAt(move.from)
            if (captured != null && attacker != null) {
                score += 100_000 + captured.type.centipawnValue * 10 - attacker.type.centipawnValue
            } else if (move.isEnPassant) {
                score += 100_900
            }
            if (move.promotion != null) {
                score += 90_000 + move.promotion.centipawnValue
            }
            if (move.isCastleKingSide || move.isCastleQueenSide) {
                score += 500
            }
            score
        }
    }

    private fun evaluateSideToMove(position: ChessPosition, personality: AiPersonality): Int {
        var nonKingMaterial = 0
        for (p in position.board) {
            if (p != null && p.type != PieceType.KING && p.type != PieceType.PAWN) {
                nonKingMaterial += p.type.centipawnValue
            }
        }
        val isEndgame = nonKingMaterial <= 2600

        var whiteScore = 0
        var blackScore = 0
        var whiteBishops = 0
        var blackBishops = 0

        for (idx in 0 until 64) {
            val p = position.board[idx] ?: continue
            val row = idx / 8
            val col = idx % 8
            val tableIdx = if (p.color == ChessColor.WHITE) row * 8 + col else (7 - row) * 8 + col
            val pst = when (p.type) {
                PieceType.PAWN -> pawnTable[tableIdx]
                PieceType.KNIGHT -> knightTable[tableIdx]
                PieceType.BISHOP -> {
                    if (p.color == ChessColor.WHITE) whiteBishops++ else blackBishops++
                    bishopTable[tableIdx]
                }
                PieceType.ROOK -> rookTable[tableIdx]
                PieceType.QUEEN -> queenTable[tableIdx]
                PieceType.KING -> if (isEndgame) kingEndTable[tableIdx] else kingMidTable[tableIdx]
            }
            var positionalBonus = 0
            if (personality == AiPersonality.POSITIONAL || personality == AiPersonality.GRANDMASTER) {
                // Center control bonus (d4,e4,d5,e5)
                if (row in 3..4 && col in 3..4) positionalBonus += 14
                // Open/semi-open file bonus for rooks
                if (p.type == PieceType.ROOK) {
                    val ownPawnsOnFile = (0..7).count { r ->
                        val fp = position.pieceAt(r, col)
                        fp != null && fp.type == PieceType.PAWN && fp.color == p.color
                    }
                    if (ownPawnsOnFile == 0) positionalBonus += 18
                }
            }
            if (personality == AiPersonality.DEFENSIVE && p.type == PieceType.KING && !isEndgame) {
                // Strong pawn shield bonus in front of castled king
                val shieldRow = if (p.color == ChessColor.WHITE) (row - 1).coerceAtLeast(0) else (row + 1).coerceAtMost(7)
                var shields = 0
                for (dc in -1..1) {
                    val sc = col + dc
                    if (sc in 0..7) {
                        val sp = position.pieceAt(shieldRow, sc)
                        if (sp != null && sp.type == PieceType.PAWN && sp.color == p.color) shields++
                    }
                }
                positionalBonus += shields * 22
            }

            val total = p.type.centipawnValue + pst + positionalBonus
            if (p.color == ChessColor.WHITE) whiteScore += total else blackScore += total
        }

        val bishopBonus = if (personality == AiPersonality.POSITIONAL || personality == AiPersonality.GRANDMASTER) 50 else 35
        if (whiteBishops >= 2) whiteScore += bishopBonus
        if (blackBishops >= 2) blackScore += bishopBonus

        val whiteDiff = whiteScore - blackScore
        return if (position.turn == ChessColor.WHITE) whiteDiff else -whiteDiff
    }
}
