package com.example.chess.engine

import kotlin.math.abs

object ChessRules {

    private val knightOffsets = arrayOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )

    private val kingOffsets = arrayOf(
        -1 to -1, -1 to 0, -1 to 1,
        0 to -1, 0 to 1,
        1 to -1, 1 to 0, 1 to 1
    )

    private val bishopDirs = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val rookDirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val queenDirs = bishopDirs + rookDirs

    fun legalMoves(position: ChessPosition): List<ChessMove> {
        val pseudo = generatePseudoLegalMoves(position)
        val result = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveRaw(position, move)
            if (!isInCheck(next, position.turn)) {
                result.add(move)
            }
        }
        return result
    }

    fun legalMovesFrom(position: ChessPosition, from: Square): List<ChessMove> {
        val piece = position.pieceAt(from) ?: return emptyList()
        if (piece.color != position.turn) return emptyList()
        val pseudo = ArrayList<ChessMove>(28)
        generatePieceMoves(position, from, piece, pseudo)
        val result = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveRaw(position, move)
            if (!isInCheck(next, position.turn)) {
                result.add(move)
            }
        }
        return result
    }

    fun isMoveLegal(position: ChessPosition, move: ChessMove): Boolean {
        return legalMovesFrom(position, move.from).any {
            it.to == move.to && it.promotion == move.promotion
        }
    }

    fun findKingSquare(board: List<Piece?>, color: ChessColor): Square? {
        for (i in 0 until 64) {
            val p = board[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square.fromIndex(i)
            }
        }
        return null
    }

    fun isInCheck(position: ChessPosition, color: ChessColor): Boolean {
        val kingSq = findKingSquare(position.board, color) ?: return false
        return isSquareAttacked(position.board, kingSq, color.opposite())
    }

    fun isSquareAttacked(board: List<Piece?>, target: Square, byColor: ChessColor): Boolean {
        // 1. Pawn attacks
        val pawnDir = if (byColor == ChessColor.WHITE) 1 else -1
        val pawnRow = target.row + pawnDir
        if (pawnRow in 0..7) {
            for (dc in intArrayOf(-1, 1)) {
                val pc = target.col + dc
                if (pc in 0..7) {
                    val p = board[pawnRow * 8 + pc]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // 2. Knight attacks
        for ((dr, dc) in knightOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // 3. King attacks
        for ((dr, dc) in kingOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null && p.color == byColor && p.type == PieceType.KING) return true
            }
        }

        // 4. Orthogonal sliding (Rook / Queen)
        for ((dr, dc) in rookDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }

        // 5. Diagonal sliding (Bishop / Queen)
        for ((dr, dc) in bishopDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r * 8 + c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    private fun generatePseudoLegalMoves(position: ChessPosition): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        for (i in 0 until 64) {
            val piece = position.board[i] ?: continue
            if (piece.color != position.turn) continue
            generatePieceMoves(position, Square.fromIndex(i), piece, moves)
        }
        return moves
    }

    private fun generatePieceMoves(
        position: ChessPosition,
        from: Square,
        piece: Piece,
        out: MutableList<ChessMove>
    ) {
        when (piece.type) {
            PieceType.PAWN -> generatePawnMoves(position, from, piece.color, out)
            PieceType.KNIGHT -> {
                for ((dr, dc) in knightOffsets) {
                    val r = from.row + dr
                    val c = from.col + dc
                    if (r in 0..7 && c in 0..7) {
                        val target = position.board[r * 8 + c]
                        if (target == null || target.color != piece.color) {
                            out.add(ChessMove(from, Square(r, c)))
                        }
                    }
                }
            }
            PieceType.BISHOP -> generateSlidingMoves(position, from, piece.color, bishopDirs, out)
            PieceType.ROOK -> generateSlidingMoves(position, from, piece.color, rookDirs, out)
            PieceType.QUEEN -> generateSlidingMoves(position, from, piece.color, queenDirs, out)
            PieceType.KING -> generateKingMoves(position, from, piece.color, out)
        }
    }

    private fun generatePawnMoves(
        position: ChessPosition,
        from: Square,
        color: ChessColor,
        out: MutableList<ChessMove>
    ) {
        val dir = if (color == ChessColor.WHITE) -1 else 1
        val startRow = if (color == ChessColor.WHITE) 6 else 1
        val promoRow = if (color == ChessColor.WHITE) 0 else 7
        val oneStepRow = from.row + dir

        if (oneStepRow in 0..7) {
            val oneStepSq = Square(oneStepRow, from.col)
            if (position.board[oneStepSq.index] == null) {
                if (oneStepRow == promoRow) {
                    addPromotionMoves(from, oneStepSq, out)
                } else {
                    out.add(ChessMove(from, oneStepSq))
                    if (from.row == startRow) {
                        val twoStepRow = from.row + 2 * dir
                        val twoStepSq = Square(twoStepRow, from.col)
                        if (position.board[twoStepSq.index] == null) {
                            out.add(ChessMove(from, twoStepSq))
                        }
                    }
                }
            }

            // Captures + En Passant
            for (dc in intArrayOf(-1, 1)) {
                val cc = from.col + dc
                if (cc !in 0..7) continue
                val capSq = Square(oneStepRow, cc)
                val target = position.board[capSq.index]
                if (target != null && target.color != color) {
                    if (oneStepRow == promoRow) {
                        addPromotionMoves(from, capSq, out)
                    } else {
                        out.add(ChessMove(from, capSq))
                    }
                } else if (position.enPassantTarget == capSq) {
                    val epPawnSq = Square(from.row, cc)
                    val epPawn = position.board[epPawnSq.index]
                    if (epPawn != null && epPawn.color != color && epPawn.type == PieceType.PAWN) {
                        out.add(ChessMove(from, capSq, isEnPassant = true))
                    }
                }
            }
        }
    }

    private fun addPromotionMoves(from: Square, to: Square, out: MutableList<ChessMove>) {
        out.add(ChessMove(from, to, promotion = PieceType.QUEEN))
        out.add(ChessMove(from, to, promotion = PieceType.ROOK))
        out.add(ChessMove(from, to, promotion = PieceType.BISHOP))
        out.add(ChessMove(from, to, promotion = PieceType.KNIGHT))
    }

    private fun generateSlidingMoves(
        position: ChessPosition,
        from: Square,
        color: ChessColor,
        dirs: Array<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val idx = r * 8 + c
                val target = position.board[idx]
                if (target == null) {
                    out.add(ChessMove(from, Square(r, c)))
                } else {
                    if (target.color != color) {
                        out.add(ChessMove(from, Square(r, c)))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    private fun generateKingMoves(
        position: ChessPosition,
        from: Square,
        color: ChessColor,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in kingOffsets) {
            val r = from.row + dr
            val c = from.col + dc
            if (r in 0..7 && c in 0..7) {
                val target = position.board[r * 8 + c]
                if (target == null || target.color != color) {
                    out.add(ChessMove(from, Square(r, c)))
                }
            }
        }

        // Castling
        val homeRow = if (color == ChessColor.WHITE) 7 else 0
        if (from.row == homeRow && from.col == 4 && !isSquareAttacked(position.board, from, color.opposite())) {
            val canKingSide = if (color == ChessColor.WHITE) position.castlingRights.whiteKingSide else position.castlingRights.blackKingSide
            if (canKingSide) {
                val rook = position.board[homeRow * 8 + 7]
                if (rook != null && rook.color == color && rook.type == PieceType.ROOK &&
                    position.board[homeRow * 8 + 5] == null &&
                    position.board[homeRow * 8 + 6] == null &&
                    !isSquareAttacked(position.board, Square(homeRow, 5), color.opposite()) &&
                    !isSquareAttacked(position.board, Square(homeRow, 6), color.opposite())
                ) {
                    out.add(ChessMove(from, Square(homeRow, 6), isCastleKingSide = true))
                }
            }

            val canQueenSide = if (color == ChessColor.WHITE) position.castlingRights.whiteQueenSide else position.castlingRights.blackQueenSide
            if (canQueenSide) {
                val rook = position.board[homeRow * 8 + 0]
                if (rook != null && rook.color == color && rook.type == PieceType.ROOK &&
                    position.board[homeRow * 8 + 1] == null &&
                    position.board[homeRow * 8 + 2] == null &&
                    position.board[homeRow * 8 + 3] == null &&
                    !isSquareAttacked(position.board, Square(homeRow, 3), color.opposite()) &&
                    !isSquareAttacked(position.board, Square(homeRow, 2), color.opposite())
                ) {
                    out.add(ChessMove(from, Square(homeRow, 2), isCastleQueenSide = true))
                }
            }
        }
    }

    fun applyMoveRaw(position: ChessPosition, move: ChessMove): ChessPosition {
        val nextBoard = position.board.toMutableList()
        val movingPiece = nextBoard[move.from.index] ?: return position
        val capturedPiece = nextBoard[move.to.index]

        nextBoard[move.from.index] = null

        if (move.isEnPassant) {
            val epCapturedRow = move.from.row
            val epCapturedCol = move.to.col
            nextBoard[epCapturedRow * 8 + epCapturedCol] = null
        }

        if (move.isCastleKingSide) {
            val row = move.from.row
            val rook = nextBoard[row * 8 + 7]
            nextBoard[row * 8 + 7] = null
            nextBoard[row * 8 + 5] = rook
        } else if (move.isCastleQueenSide) {
            val row = move.from.row
            val rook = nextBoard[row * 8 + 0]
            nextBoard[row * 8 + 0] = null
            nextBoard[row * 8 + 3] = rook
        }

        val placedPiece = if (move.promotion != null) {
            Piece(move.promotion, movingPiece.color)
        } else {
            movingPiece
        }
        nextBoard[move.to.index] = placedPiece

        // Update castling rights
        var cr = position.castlingRights
        if (movingPiece.type == PieceType.KING) {
            cr = if (movingPiece.color == ChessColor.WHITE) {
                cr.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                cr.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (movingPiece.type == PieceType.ROOK) {
            cr = when (move.from) {
                Square(7, 7) -> cr.copy(whiteKingSide = false)
                Square(7, 0) -> cr.copy(whiteQueenSide = false)
                Square(0, 7) -> cr.copy(blackKingSide = false)
                Square(0, 0) -> cr.copy(blackQueenSide = false)
                else -> cr
            }
        }
        if (capturedPiece != null && capturedPiece.type == PieceType.ROOK) {
            cr = when (move.to) {
                Square(7, 7) -> cr.copy(whiteKingSide = false)
                Square(7, 0) -> cr.copy(whiteQueenSide = false)
                Square(0, 7) -> cr.copy(blackKingSide = false)
                Square(0, 0) -> cr.copy(blackQueenSide = false)
                else -> cr
            }
        }

        // Update en passant target (only if opponent can potentially capture or standard FEN rule: always record double push square if pawn pushed 2)
        val epTarget = if (movingPiece.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val isCapture = capturedPiece != null || move.isEnPassant
        val halfMove = if (movingPiece.type == PieceType.PAWN || isCapture) 0 else position.halfMoveClock + 1
        val fullMove = if (position.turn == ChessColor.BLACK) position.fullMoveNumber + 1 else position.fullMoveNumber

        return ChessPosition(
            board = nextBoard,
            turn = position.turn.opposite(),
            castlingRights = cr,
            enPassantTarget = epTarget,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
    }

    fun sanForMove(positionBefore: ChessPosition, move: ChessMove): String {
        val movingPiece = positionBefore.pieceAt(move.from) ?: return move.toUci()
        val after = applyMoveRaw(positionBefore, move)
        val inCheck = isInCheck(after, after.turn)
        val hasLegalReply = if (inCheck) legalMoves(after).isNotEmpty() else true
        val suffix = when {
            inCheck && !hasLegalReply -> "#"
            inCheck -> "+"
            else -> ""
        }

        if (move.isCastleKingSide) return "O-O$suffix"
        if (move.isCastleQueenSide) return "O-O-O$suffix"

        val isCapture = positionBefore.pieceAt(move.to) != null || move.isEnPassant
        val sb = StringBuilder()

        if (movingPiece.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append('a' + move.from.col).append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=').append(move.promotion.sanLetter)
            }
        } else {
            sb.append(movingPiece.type.sanLetter)
            val allSamePieceMoves = legalMoves(positionBefore).filter { other ->
                other.to == move.to &&
                    other.from != move.from &&
                    positionBefore.pieceAt(other.from)?.type == movingPiece.type
            }
            if (allSamePieceMoves.isNotEmpty()) {
                val sameCol = allSamePieceMoves.any { it.from.col == move.from.col }
                val sameRow = allSamePieceMoves.any { it.from.row == move.from.row }
                if (!sameCol) {
                    sb.append('a' + move.from.col)
                } else if (!sameRow) {
                    sb.append('8' - move.from.row)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }

        sb.append(suffix)
        return sb.toString()
    }

    fun applyMoveWithRecord(position: ChessPosition, move: ChessMove): Pair<ChessPosition, MoveRecord> {
        val san = sanForMove(position, move)
        val captured = if (move.isEnPassant) {
            position.pieceAt(Square(move.from.row, move.to.col))
        } else {
            position.pieceAt(move.to)
        }
        val next = applyMoveRaw(position, move)
        val record = MoveRecord(
            move = move,
            san = san,
            fenAfter = FenCodec.toFen(next),
            positionKeyAfter = next.positionKey(),
            capturedPiece = captured
        )
        return next to record
    }

    fun evaluateStatus(position: ChessPosition, positionKeyCounts: Map<String, Int>): GameStatus {
        val moves = legalMoves(position)
        val inCheck = isInCheck(position, position.turn)

        if (moves.isEmpty()) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (isInsufficientMaterial(position)) {
            return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        }
        if (position.halfMoveClock >= 100) {
            return GameStatus.DRAW_FIFTY_MOVE
        }
        if ((positionKeyCounts[position.positionKey()] ?: 0) >= 3) {
            return GameStatus.DRAW_THREEFOLD_REPETITION
        }
        return if (inCheck) GameStatus.CHECK else GameStatus.ONGOING
    }

    fun isInsufficientMaterial(position: ChessPosition): Boolean {
        val whitePieces = mutableListOf<Pair<PieceType, Square>>()
        val blackPieces = mutableListOf<Pair<PieceType, Square>>()
        for (i in 0 until 64) {
            val p = position.board[i] ?: continue
            if (p.type == PieceType.KING) continue
            val sq = Square.fromIndex(i)
            if (p.color == ChessColor.WHITE) whitePieces.add(p.type to sq)
            else blackPieces.add(p.type to sq)
        }
        if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
        if (whitePieces.size == 1 && blackPieces.isEmpty() &&
            (whitePieces[0].first == PieceType.BISHOP || whitePieces[0].first == PieceType.KNIGHT)
        ) return true
        if (blackPieces.size == 1 && whitePieces.isEmpty() &&
            (blackPieces[0].first == PieceType.BISHOP || blackPieces[0].first == PieceType.KNIGHT)
        ) return true
        if (whitePieces.size == 1 && blackPieces.size == 1 &&
            whitePieces[0].first == PieceType.BISHOP && blackPieces[0].first == PieceType.BISHOP &&
            whitePieces[0].second.isLightSquare == blackPieces[0].second.isLightSquare
        ) return true
        return false
    }

    fun moveFromUci(position: ChessPosition, uci: String): ChessMove? {
        if (uci.length < 4) return null
        val from = Square.fromAlgebraic(uci.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(uci.substring(2, 4)) ?: return null
        val promo = if (uci.length >= 5) PieceType.fromFenChar(uci[4]) else null
        return legalMovesFrom(position, from).firstOrNull {
            it.to == to && it.promotion == promo
        }
    }
}
