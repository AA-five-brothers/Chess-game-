package com.example

import com.example.chess.data.local.ChessContentCatalog
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.SettingsDataStore
import com.example.chess.engine.AiDifficulty
import com.example.chess.engine.AiPersonality
import com.example.chess.engine.ChessAiEngine
import com.example.chess.engine.ChessCoachEngine
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.ChessRules
import com.example.chess.engine.FenCodec
import com.example.chess.engine.GameStatus
import com.example.chess.engine.PgnCodec
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.ui.theme.BoardBackgrounds
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.PlayerAvatars
import com.example.ui.theme.ProfileFrames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessRulesAndEngineTest {

    @Test
    fun initialPositionHas20LegalMovesAndValidFen() {
        val pos = ChessPosition.initial()
        assertEquals(20, ChessRules.legalMoves(pos).size)
        assertEquals(ChessPosition.INITIAL_FEN, FenCodec.toFen(pos))
    }

    @Test
    fun foolsMateDetectedAsCheckmate() {
        val moves = listOf("f2f3", "e7e5", "g2g4", "d8h4")
        var pos = ChessPosition.initial()
        val counts = mutableMapOf(pos.positionKey() to 1)
        for (uci in moves) {
            val move = ChessRules.moveFromUci(pos, uci)!!
            val (next, rec) = ChessRules.applyMoveWithRecord(pos, move)
            pos = next
            counts[rec.positionKeyAfter] = (counts[rec.positionKeyAfter] ?: 0) + 1
        }
        assertEquals(GameStatus.CHECKMATE, ChessRules.evaluateStatus(pos, counts))
        assertTrue(ChessRules.isInCheck(pos, ChessColor.WHITE))
    }

    @Test
    fun stalemateDetectedCorrectly() {
        val pos = FenCodec.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")!!
        val status = ChessRules.evaluateStatus(pos, mapOf(pos.positionKey() to 1))
        assertEquals(GameStatus.STALEMATE, status)
    }

    @Test
    fun castlingKingSideAndQueenSideRulesEnforced() {
        val pos = FenCodec.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")!!
        val kingMoves = ChessRules.legalMovesFrom(pos, Square.fromAlgebraic("e1")!!)
        assertTrue(kingMoves.any { it.isCastleKingSide && it.to == Square.fromAlgebraic("g1") })
        assertTrue(kingMoves.any { it.isCastleQueenSide && it.to == Square.fromAlgebraic("c1") })

        // Attacked f1 blocks kingside castling
        val attackedF1 = FenCodec.fromFen("5r2/8/8/8/8/8/8/R3K2R w KQ - 0 1")!!
        val restrictedMoves = ChessRules.legalMovesFrom(attackedF1, Square.fromAlgebraic("e1")!!)
        assertFalse(restrictedMoves.any { it.isCastleKingSide })
        assertTrue(restrictedMoves.any { it.isCastleQueenSide })
    }

    @Test
    fun enPassantCaptureWorksImmediately() {
        val pos = FenCodec.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")!!
        val epMove = ChessRules.moveFromUci(pos, "e5d6")
        assertNotNull(epMove)
        assertTrue(epMove!!.isEnPassant)
        val after = ChessRules.applyMoveRaw(pos, epMove)
        assertEquals(null, after.pieceAt(Square.fromAlgebraic("d5")!!))
        assertEquals(PieceType.PAWN, after.pieceAt(Square.fromAlgebraic("d6")!!)?.type)
    }

    @Test
    fun pawnPromotionSupportsAllFourPieces() {
        val pos = FenCodec.fromFen("6k1/2P5/8/8/8/8/8/4K3 w - - 0 1")!!
        val promos = ChessRules.legalMovesFrom(pos, Square.fromAlgebraic("c7")!!)
            .filter { it.to == Square.fromAlgebraic("c8") }
            .mapNotNull { it.promotion }
            .toSet()
        assertEquals(setOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT), promos)
    }

    @Test
    fun fiftyMoveAndInsufficientMaterialAndThreefoldDetected() {
        val fiftyPos = FenCodec.fromFen("4k3/8/8/8/8/8/R7/4K3 w - - 100 60")!!
        assertEquals(GameStatus.DRAW_FIFTY_MOVE, ChessRules.evaluateStatus(fiftyPos, mapOf(fiftyPos.positionKey() to 1)))

        val insuffPos = FenCodec.fromFen("4k3/8/8/8/8/8/4B3/4K3 w - - 0 1")!!
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, ChessRules.evaluateStatus(insuffPos, mapOf(insuffPos.positionKey() to 1)))

        val repPos = ChessPosition.initial()
        assertEquals(GameStatus.DRAW_THREEFOLD_REPETITION, ChessRules.evaluateStatus(repPos, mapOf(repPos.positionKey() to 3)))
    }

    @Test
    fun pgnExportAndImportRoundTrip() {
        val sans = listOf("e4", "e5", "Nf3", "Nc6", "Bb5")
        val pgn = PgnCodec.exportPgn(movesSan = sans, result = "*")
        val parsed = PgnCodec.parsePgnMoves(pgn)
        assertNotNull(parsed)
        assertEquals(5, parsed!!.size)
    }

    @Test
    fun allSixAiLevelsSelectLegalMoves() {
        val pos = ChessPosition.initial()
        for (diff in AiDifficulty.entries) {
            val move = ChessAiEngine.chooseMove(pos, diff, emptyList(), customThinkMs = 150L)
            assertNotNull("AI level ${diff.name} returned null", move)
            assertTrue(ChessRules.isMoveLegal(pos, move!!))
        }
    }

    @Test
    fun allCatalogPuzzlesAndLessonsHaveValidLegalSolutions() {
        for (puz in ChessContentCatalog.PUZZLES) {
            var pos = FenCodec.fromFen(puz.fen)
            assertNotNull("Invalid FEN in puzzle ${puz.id}", pos)
            for (uci in puz.solutionUci) {
                val move = ChessRules.moveFromUci(pos!!, uci)
                assertNotNull("Illegal solution move $uci in puzzle ${puz.id}", move)
                pos = ChessRules.applyMoveRaw(pos, move!!)
            }
        }
        for (les in ChessContentCatalog.LESSONS) {
            val pos = FenCodec.fromFen(les.fen)
            assertNotNull("Invalid FEN in lesson ${les.id}", pos)
            val move = ChessRules.moveFromUci(pos!!, les.interactiveTargetMoveUci)
            assertNotNull("Illegal target move ${les.interactiveTargetMoveUci} in lesson ${les.id}", move)
        }
    }

    @Test
    fun allAiPersonalitiesSelectLegalMovesAndCoachDetectsMate() {
        val start = ChessPosition.initial()
        for (pers in AiPersonality.entries) {
            val move = ChessAiEngine.chooseMove(
                position = start,
                difficulty = AiDifficulty.MEDIUM,
                moveHistoryUci = emptyList(),
                customThinkMs = 120L,
                personality = pers,
                playerElo = 1400
            )
            assertNotNull("Personality ${pers.name} returned null", move)
            assertTrue(ChessRules.isMoveLegal(start, move!!))
        }

        // Mate-in-1 position: Rook d1 -> d8#
        val matePos = FenCodec.fromFen("6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1")!!
        val mateDist = ChessAiEngine.findForcedMateInMoves(matePos, maxMoves = 2)
        assertEquals(1, mateDist)

        val snap = ChessCoachEngine.inspectPosition(
            position = matePos,
            playerColor = ChessColor.WHITE,
            detectedOpening = null,
            playerElo = 1200,
            recentBlunders = 0
        )
        assertNotNull(snap.bestMove)
        assertEquals(1, snap.mateInMoves)
        assertTrue(snap.coachTipEn.isNotBlank())
        assertTrue(snap.coachTipHi.isNotBlank())
    }

    @Test
    fun customizationCatalogMeetsBoardPieceAvatarAndSeasonThresholds() {
        assertTrue(BoardThemes.ALL.size >= 20)
        assertTrue(PieceStyle.entries.size >= 30)
        assertTrue(BoardBackgrounds.ALL.size >= 8)
        assertTrue(PlayerAvatars.ALL.size >= 10)
        assertTrue(ProfileFrames.ALL.size >= 5)
        assertTrue(ChessContentCatalog.SEASON_REWARDS.size >= 5)
    }

    @Test
    fun musicTracksAndCleanStatsDefaultsAreValid() {
        assertTrue(MusicTrack.entries.size >= 3)
        assertEquals(MusicTrack.AMBIENT_FOCUS, MusicTrack.byId("ambient_focus"))
        assertEquals(MusicTrack.ROYAL_CLASSICAL, MusicTrack.byId("unknown"))

        val cleanStats = LocalStatsEntity()
        assertEquals("Player", cleanStats.playerName)
        assertEquals(1200, cleanStats.eloRating)
        assertEquals(0, cleanStats.coins)
        assertEquals(0, cleanStats.wins)
        assertEquals(0, cleanStats.losses)
        assertEquals(0, cleanStats.draws)
        assertTrue(SettingsDataStore.CURRENT_CLEAN_DATA_EPOCH >= 4)
    }
}
