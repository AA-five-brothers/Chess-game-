package com.example.chess.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.audio.SoundEffectsManager
import com.example.chess.audio.VoiceCoachSpeaker
import com.example.chess.data.local.ChessLocalDao
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.SavedMatchEntity
import com.example.chess.engine.AiDifficulty
import com.example.chess.engine.AiPersonality
import com.example.chess.engine.ChessAiEngine
import com.example.chess.engine.ChessCoachEngine
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.ChessRules
import com.example.chess.engine.CoachingSnapshot
import com.example.chess.engine.FenCodec
import com.example.chess.engine.GameAnalysisSummary
import com.example.chess.engine.GameStatus
import com.example.chess.engine.MoveCoachNote
import com.example.chess.engine.MoveQuality
import com.example.chess.engine.MoveRecord
import com.example.chess.engine.OpeningBook
import com.example.chess.engine.OpeningEntry
import com.example.chess.engine.PgnCodec
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.chess.engine.TimeControlPreset
import com.example.chess.localization.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt

enum class OfflinePlayMode { AI, LOCAL_2P, TOURNAMENT_CUP }

data class OfflineGameState(
    val matchId: String = UUID.randomUUID().toString(),
    val mode: OfflinePlayMode = OfflinePlayMode.AI,
    val aiDifficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val aiPersonality: AiPersonality = AiPersonality.BALANCED,
    val playerSide: ChessColor = ChessColor.WHITE,
    val whiteName: String = "You",
    val blackName: String = "Engine (Medium)",
    val initialPosition: ChessPosition = ChessPosition.initial(),
    val position: ChessPosition = ChessPosition.initial(),
    val moves: List<MoveRecord> = emptyList(),
    val redoStack: List<MoveRecord> = emptyList(),
    val positionCounts: Map<String, Int> = mapOf(ChessPosition.initial().positionKey() to 1),
    val selectedSquare: Square? = null,
    val legalTargetsForSelected: List<ChessMove> = emptyList(),
    val pendingPromotion: Pair<Square, Square>? = null,
    val hintMove: ChessMove? = null,
    val status: GameStatus = GameStatus.ONGOING,
    val resultString: String = "*",
    val resultReason: String = "",
    val flipped: Boolean = false,
    val timeControl: TimeControlPreset = TimeControlPreset.PRESETS[4], // 5+0 default
    val whiteTimeMs: Long = 300_000L,
    val blackTimeMs: Long = 300_000L,
    val aiThinking: Boolean = false,
    val aiCustomThinkMs: Long? = null,
    val detectedOpening: OpeningEntry? = null,
    val whiteEvalCp: Int = 0,
    val analysisSummary: GameAnalysisSummary? = null,
    val isAnalyzing: Boolean = false,
    val drawOfferedBy: ChessColor? = null,
    val replayPlyIndex: Int? = null, // null = live
    val tournamentRound: Int = 1,
    val tournamentScore: Int = 0,
    val coachingSnapshot: CoachingSnapshot? = null,
    val lastMoveCoachNote: MoveCoachNote? = null,
    val recentBlundersCount: Int = 0,
    val captureBurstKey: Int = 0,
    val showVictoryCelebration: Boolean = false,
    val lastXpEarned: Int = 0,
    val lastCoinsEarned: Int = 0
)

class OfflineGameViewModel(
    private val dao: ChessLocalDao,
    private val soundManager: SoundEffectsManager,
    private val voiceCoach: VoiceCoachSpeaker? = null
) : ViewModel() {

    private val _state = MutableStateFlow(OfflineGameState())
    val state: StateFlow<OfflineGameState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var aiJob: Job? = null
    private var coachJob: Job? = null
    private var createdAtMs: Long = System.currentTimeMillis()
    private var matchStatsRecorded: Boolean = false

    @Volatile
    var autoFlipLocal2P: Boolean = false
    @Volatile
    var voiceCoachEnabled: Boolean = false
    @Volatile
    var practiceCoachEnabled: Boolean = true
    @Volatile
    var activeLanguage: AppLanguage = AppLanguage.ENGLISH
    @Volatile
    var playerEloRating: Int = 1200

    fun startNewMatch(
        mode: OfflinePlayMode,
        difficulty: AiDifficulty = AiDifficulty.MEDIUM,
        personality: AiPersonality = AiPersonality.BALANCED,
        playerSide: ChessColor = ChessColor.WHITE,
        timeControl: TimeControlPreset = TimeControlPreset.PRESETS[4],
        initialFen: String = ChessPosition.INITIAL_FEN,
        aiCustomThinkMs: Long? = null,
        tournamentRound: Int = 1,
        tournamentScore: Int = 0
    ) {
        timerJob?.cancel()
        aiJob?.cancel()
        coachJob?.cancel()
        createdAtMs = System.currentTimeMillis()
        matchStatsRecorded = false

        val startPos = FenCodec.fromFen(initialFen) ?: ChessPosition.initial()
        val aiTag = if (personality == AiPersonality.BALANCED) "AI Lv.${difficulty.level}" else "${personality.labelEn} AI"
        val whiteLabel = when (mode) {
            OfflinePlayMode.AI -> if (playerSide == ChessColor.WHITE) "Player" else aiTag
            OfflinePlayMode.LOCAL_2P -> "Player 1 (White)"
            OfflinePlayMode.TOURNAMENT_CUP -> if (playerSide == ChessColor.WHITE) "Challenger" else "Cup $aiTag"
        }
        val blackLabel = when (mode) {
            OfflinePlayMode.AI -> if (playerSide == ChessColor.BLACK) "Player" else aiTag
            OfflinePlayMode.LOCAL_2P -> "Player 2 (Black)"
            OfflinePlayMode.TOURNAMENT_CUP -> if (playerSide == ChessColor.BLACK) "Challenger" else "Cup $aiTag"
        }

        val initialKey = startPos.positionKey()
        _state.value = OfflineGameState(
            matchId = UUID.randomUUID().toString(),
            mode = mode,
            aiDifficulty = difficulty,
            aiPersonality = personality,
            playerSide = playerSide,
            whiteName = whiteLabel,
            blackName = blackLabel,
            initialPosition = startPos,
            position = startPos,
            positionCounts = mapOf(initialKey to 1),
            flipped = (mode != OfflinePlayMode.LOCAL_2P && playerSide == ChessColor.BLACK),
            timeControl = timeControl,
            whiteTimeMs = timeControl.initialMs,
            blackTimeMs = timeControl.initialMs,
            aiCustomThinkMs = aiCustomThinkMs,
            status = ChessRules.evaluateStatus(startPos, mapOf(initialKey to 1)),
            tournamentRound = tournamentRound,
            tournamentScore = tournamentScore
        )

        startTimerIfTimed()
        triggerAiTurnIfNeeded()
        if (practiceCoachEnabled) refreshCoachingAsync()
        persistMatchAsync()
        soundManager.playGameStart()
    }

    fun resetToCleanState() {
        timerJob?.cancel()
        aiJob?.cancel()
        coachJob?.cancel()
        voiceCoach?.stop()
        createdAtMs = System.currentTimeMillis()
        matchStatsRecorded = false
        _state.value = OfflineGameState()
    }

    fun resumeSavedMatch(saved: SavedMatchEntity) {
        timerJob?.cancel()
        aiJob?.cancel()
        coachJob?.cancel()
        createdAtMs = saved.createdAt
        matchStatsRecorded = saved.isCompleted

        val startPos = FenCodec.fromFen(saved.initialFen) ?: ChessPosition.initial()
        val ucis = if (saved.movesUciJoined.isBlank()) emptyList() else saved.movesUciJoined.split("|")
        var pos = startPos
        val records = mutableListOf<MoveRecord>()
        val counts = mutableMapOf(startPos.positionKey() to 1)
        for (uci in ucis) {
            val move = ChessRules.moveFromUci(pos, uci) ?: break
            val (next, rec) = ChessRules.applyMoveWithRecord(pos, move)
            pos = next
            records.add(rec)
            counts[rec.positionKeyAfter] = (counts[rec.positionKeyAfter] ?: 0) + 1
        }

        val mode = when (saved.mode) {
            "LOCAL_2P" -> OfflinePlayMode.LOCAL_2P
            "TOURNAMENT" -> OfflinePlayMode.TOURNAMENT_CUP
            else -> OfflinePlayMode.AI
        }
        val diff = AiDifficulty.entries.firstOrNull { it.level == saved.aiDifficultyLevel } ?: AiDifficulty.MEDIUM
        val pers = runCatching { AiPersonality.valueOf(saved.aiPersonality) }.getOrDefault(AiPersonality.BALANCED)
        val pSide = if (saved.playerColor == "BLACK") ChessColor.BLACK else ChessColor.WHITE
        val tc = TimeControlPreset.PRESETS.firstOrNull { it.label == saved.timeControlLabel } ?: TimeControlPreset.PRESETS[4]
        val status = if (saved.isCompleted) {
            when (saved.result) {
                "1-0", "0-1" -> GameStatus.CHECKMATE
                "1/2-1/2" -> GameStatus.DRAW_AGREEMENT
                else -> ChessRules.evaluateStatus(pos, counts)
            }
        } else {
            ChessRules.evaluateStatus(pos, counts)
        }

        _state.value = OfflineGameState(
            matchId = saved.id,
            mode = mode,
            aiDifficulty = diff,
            aiPersonality = pers,
            playerSide = pSide,
            whiteName = saved.whiteName,
            blackName = saved.blackName,
            initialPosition = startPos,
            position = pos,
            moves = records,
            positionCounts = counts,
            status = status,
            resultString = saved.result,
            resultReason = saved.resultReason,
            flipped = (mode != OfflinePlayMode.LOCAL_2P && pSide == ChessColor.BLACK),
            timeControl = tc,
            whiteTimeMs = saved.whiteTimeMs,
            blackTimeMs = saved.blackTimeMs,
            detectedOpening = OpeningBook.detectOpening(records.map { it.san })
        )

        if (!status.isTerminal) {
            startTimerIfTimed()
            triggerAiTurnIfNeeded()
            if (practiceCoachEnabled) refreshCoachingAsync()
        }
    }

    fun onSquareClicked(square: Square) {
        val current = _state.value
        if (current.status.isTerminal || current.aiThinking || current.replayPlyIndex != null) return
        if (current.mode != OfflinePlayMode.LOCAL_2P && current.position.turn != current.playerSide) return

        val selected = current.selectedSquare
        if (selected != null) {
            val matching = current.legalTargetsForSelected.filter { it.to == square }
            if (matching.isNotEmpty()) {
                if (matching.size > 1 && matching.any { it.promotion != null }) {
                    _state.update { it.copy(pendingPromotion = selected to square) }
                } else {
                    executeMove(matching.first())
                }
                return
            }
        }

        val piece = current.position.pieceAt(square)
        if (piece != null && piece.color == current.position.turn) {
            val targets = ChessRules.legalMovesFrom(current.position, square)
            _state.update {
                it.copy(
                    selectedSquare = square,
                    legalTargetsForSelected = targets,
                    hintMove = null
                )
            }
        } else {
            _state.update { it.copy(selectedSquare = null, legalTargetsForSelected = emptyList()) }
        }
    }

    fun confirmPromotion(pieceType: PieceType) {
        val current = _state.value
        val (from, to) = current.pendingPromotion ?: return
        val move = ChessRules.legalMovesFrom(current.position, from)
            .firstOrNull { it.to == to && it.promotion == pieceType } ?: return
        _state.update { it.copy(pendingPromotion = null) }
        executeMove(move)
    }

    fun dismissPromotion() {
        _state.update { it.copy(pendingPromotion = null) }
    }

    private fun executeMove(move: ChessMove) {
        val current = _state.value
        if (current.status.isTerminal) return
        val beforePos = current.position
        val moverColor = beforePos.turn
        val (nextPos, record) = ChessRules.applyMoveWithRecord(beforePos, move)
        val newMoves = current.moves + record
        val newCounts = current.positionCounts.toMutableMap()
        newCounts[record.positionKeyAfter] = (newCounts[record.positionKeyAfter] ?: 0) + 1

        val newStatus = ChessRules.evaluateStatus(nextPos, newCounts)
        val opening = OpeningBook.detectOpening(newMoves.map { it.san })

        val inc = if (current.timeControl.initialMs > 0) current.timeControl.incrementMs else 0L
        val newWhiteMs = if (moverColor == ChessColor.WHITE) current.whiteTimeMs + inc else current.whiteTimeMs
        val newBlackMs = if (moverColor == ChessColor.BLACK) current.blackTimeMs + inc else current.blackTimeMs

        val (resStr, resReason) = terminalResultInfo(newStatus, nextPos.turn)

        when {
            newStatus == GameStatus.CHECKMATE -> {
                val playerWon = current.mode == OfflinePlayMode.LOCAL_2P || moverColor == current.playerSide
                if (playerWon) soundManager.playVictory() else soundManager.playDefeat()
            }
            newStatus.isTerminal -> soundManager.playDraw()
            newStatus == GameStatus.CHECK -> soundManager.playCheck()
            move.promotion != null -> soundManager.playPromotion()
            move.isCastleKingSide || move.isCastleQueenSide -> soundManager.playCastle()
            record.capturedPiece != null -> soundManager.playCapture()
            else -> soundManager.playMove()
        }

        val evalCp = ChessAiEngine.evaluateWhiteCentipawns(nextPos)
        val nextFlipped = if (current.mode == OfflinePlayMode.LOCAL_2P && autoFlipLocal2P && !newStatus.isTerminal) {
            nextPos.turn == ChessColor.BLACK
        } else current.flipped

        val newBurstKey = if (record.capturedPiece != null) current.captureBurstKey + 1 else current.captureBurstKey

        _state.update {
            it.copy(
                position = nextPos,
                moves = newMoves,
                redoStack = emptyList(),
                positionCounts = newCounts,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                pendingPromotion = null,
                hintMove = null,
                status = newStatus,
                resultString = resStr,
                resultReason = resReason,
                flipped = nextFlipped,
                whiteTimeMs = newWhiteMs,
                blackTimeMs = newBlackMs,
                detectedOpening = opening,
                whiteEvalCp = evalCp,
                drawOfferedBy = null,
                captureBurstKey = newBurstKey,
                showVictoryCelebration = newStatus.isTerminal
            )
        }

        // Evaluate human move asynchronously for instant coaching feedback
        if (current.mode == OfflinePlayMode.LOCAL_2P || moverColor == current.playerSide) {
            evaluatePlayerMoveCoachAsync(beforePos, move, record.san)
        }

        if (newStatus.isTerminal) {
            timerJob?.cancel()
            recordCompletionStats()
            analyzeCurrentMatch()
        } else {
            triggerAiTurnIfNeeded()
            if (practiceCoachEnabled && (current.mode == OfflinePlayMode.LOCAL_2P || nextPos.turn == current.playerSide)) {
                refreshCoachingAsync()
            }
        }
        persistMatchAsync()
    }

    private fun evaluatePlayerMoveCoachAsync(beforePos: ChessPosition, move: ChessMove, san: String) {
        viewModelScope.launch {
            val note = withContext(Dispatchers.Default) {
                val mover = beforePos.turn
                val bestPair = ChessAiEngine.suggestBestMove(beforePos)
                val bestMove = bestPair?.first
                val bestSan = bestMove?.let { ChessRules.sanForMove(beforePos, it) } ?: san
                val bestEvalWhite = bestMove?.let {
                    ChessAiEngine.evaluateWhiteCentipawns(ChessRules.applyMoveRaw(beforePos, it))
                } ?: ChessAiEngine.evaluateWhiteCentipawns(beforePos)

                val actualAfter = ChessRules.applyMoveRaw(beforePos, move)
                val actualEvalWhite = ChessAiEngine.evaluateWhiteCentipawns(actualAfter)
                val sign = if (mover == ChessColor.WHITE) 1 else -1
                val cpLoss = ((bestEvalWhite - actualEvalWhite) * sign).coerceAtLeast(0)

                val quality = when {
                    bestMove == move || cpLoss <= 15 -> MoveQuality.BEST
                    cpLoss <= 45 -> MoveQuality.GOOD
                    cpLoss <= 115 -> MoveQuality.INACCURACY
                    cpLoss <= 240 -> MoveQuality.MISTAKE
                    else -> MoveQuality.BLUNDER
                }
                val (en, hi) = ChessCoachEngine.explainMoveOutcome(beforePos, move, san, bestSan, quality, cpLoss)
                MoveCoachNote(san = san, quality = quality, cpLoss = cpLoss, bestMoveSan = bestSan, explanationEn = en, explanationHi = hi)
            }
            val blunderInc = if (note.quality == MoveQuality.MISTAKE || note.quality == MoveQuality.BLUNDER) 1 else 0
            _state.update {
                it.copy(
                    lastMoveCoachNote = note,
                    recentBlundersCount = it.recentBlundersCount + blunderInc
                )
            }
            if (voiceCoachEnabled && (note.quality == MoveQuality.MISTAKE || note.quality == MoveQuality.BLUNDER || note.quality == MoveQuality.BEST)) {
                val spoken = if (activeLanguage == AppLanguage.HINDI) note.explanationHi else note.explanationEn
                voiceCoach?.speak(spoken, activeLanguage)
            }
        }
    }

    fun refreshCoachingAsync() {
        val current = _state.value
        if (current.status.isTerminal) return
        coachJob?.cancel()
        coachJob = viewModelScope.launch {
            val snap = withContext(Dispatchers.Default) {
                ChessCoachEngine.inspectPosition(
                    position = current.position,
                    playerColor = if (current.mode == OfflinePlayMode.LOCAL_2P) current.position.turn else current.playerSide,
                    detectedOpening = current.detectedOpening,
                    playerElo = playerEloRating,
                    recentBlunders = current.recentBlundersCount
                )
            }
            _state.update { it.copy(coachingSnapshot = snap) }
        }
    }

    fun speakCoachTip() {
        val s = _state.value
        val snap = s.coachingSnapshot
        val text = when {
            s.lastMoveCoachNote != null ->
                if (activeLanguage == AppLanguage.HINDI) s.lastMoveCoachNote.explanationHi else s.lastMoveCoachNote.explanationEn
            snap != null ->
                if (activeLanguage == AppLanguage.HINDI) snap.coachTipHi else snap.coachTipEn
            else -> ""
        }
        if (text.isNotBlank()) {
            voiceCoach?.speak(text, activeLanguage)
        }
    }

    private fun triggerAiTurnIfNeeded() {
        val current = _state.value
        if (current.mode == OfflinePlayMode.LOCAL_2P || current.status.isTerminal) return
        if (current.position.turn == current.playerSide) return

        aiJob?.cancel()
        _state.update { it.copy(aiThinking = true) }
        aiJob = viewModelScope.launch {
            val posSnapshot = current.position
            val diff = current.aiDifficulty
            val personality = current.aiPersonality
            val historyUci = current.moves.map { it.move.toUci() }
            val thinkMs = current.aiCustomThinkMs

            val chosen = withContext(Dispatchers.Default) {
                delay(200L)
                ChessAiEngine.chooseMove(
                    position = posSnapshot,
                    difficulty = diff,
                    moveHistoryUci = historyUci,
                    customThinkMs = thinkMs,
                    personality = personality,
                    playerElo = playerEloRating
                )
            }

            _state.update { it.copy(aiThinking = false) }
            if (chosen != null && !_state.value.status.isTerminal && _state.value.position == posSnapshot) {
                executeMove(chosen)
            }
        }
    }

    fun undoMove() {
        val current = _state.value
        if (current.moves.isEmpty() || current.aiThinking || current.status.isTerminal) return

        val stepsToUndo = if (current.mode != OfflinePlayMode.LOCAL_2P &&
            current.position.turn == current.playerSide &&
            current.moves.size >= 2
        ) 2 else 1

        val remainingMoves = current.moves.dropLast(stepsToUndo)
        val undone = current.moves.takeLast(stepsToUndo)
        rebuildFromMoves(remainingMoves, current.redoStack + undone.reversed())
        soundManager.playClick()
    }

    fun redoMove() {
        val current = _state.value
        if (current.redoStack.isEmpty() || current.aiThinking || current.status.isTerminal) return

        val stepsToRedo = if (current.mode != OfflinePlayMode.LOCAL_2P && current.redoStack.size >= 2) 2 else 1
        val toApply = current.redoStack.takeLast(stepsToRedo).reversed()
        val newRedo = current.redoStack.dropLast(stepsToRedo)
        val combined = current.moves + toApply
        rebuildFromMoves(combined, newRedo)
        soundManager.playClick()
    }

    private fun rebuildFromMoves(movesToKeep: List<MoveRecord>, newRedoStack: List<MoveRecord>) {
        val current = _state.value
        var pos = current.initialPosition
        val counts = mutableMapOf(pos.positionKey() to 1)
        for (rec in movesToKeep) {
            pos = ChessRules.applyMoveRaw(pos, rec.move)
            counts[rec.positionKeyAfter] = (counts[rec.positionKeyAfter] ?: 0) + 1
        }
        val status = ChessRules.evaluateStatus(pos, counts)
        _state.update {
            it.copy(
                position = pos,
                moves = movesToKeep,
                redoStack = newRedoStack,
                positionCounts = counts,
                selectedSquare = null,
                legalTargetsForSelected = emptyList(),
                hintMove = null,
                status = status,
                detectedOpening = OpeningBook.detectOpening(movesToKeep.map { m -> m.san }),
                whiteEvalCp = ChessAiEngine.evaluateWhiteCentipawns(pos)
            )
        }
        if (practiceCoachEnabled) refreshCoachingAsync()
        persistMatchAsync()
    }

    fun requestHint() {
        val current = _state.value
        if (current.status.isTerminal || current.aiThinking) return
        viewModelScope.launch {
            val snap = withContext(Dispatchers.Default) {
                ChessCoachEngine.inspectPosition(
                    position = current.position,
                    playerColor = if (current.mode == OfflinePlayMode.LOCAL_2P) current.position.turn else current.playerSide,
                    detectedOpening = current.detectedOpening,
                    playerElo = playerEloRating,
                    recentBlunders = current.recentBlundersCount
                )
            }
            _state.update {
                it.copy(
                    hintMove = snap.bestMove,
                    coachingSnapshot = snap
                )
            }
            if (voiceCoachEnabled) {
                val spoken = if (activeLanguage == AppLanguage.HINDI) snap.coachTipHi else snap.coachTipEn
                voiceCoach?.speak(spoken, activeLanguage)
            }
            soundManager.playClick()
        }
    }

    fun toggleFlipBoard() {
        _state.update { it.copy(flipped = !it.flipped) }
        soundManager.playClick()
    }

    fun dismissCelebration() {
        _state.update { it.copy(showVictoryCelebration = false) }
    }

    fun resignMatch() {
        val current = _state.value
        if (current.status.isTerminal) return
        aiJob?.cancel()
        timerJob?.cancel()
        val resigningColor = if (current.mode == OfflinePlayMode.LOCAL_2P) current.position.turn else current.playerSide
        val resStr = if (resigningColor == ChessColor.WHITE) "0-1" else "1-0"
        _state.update {
            it.copy(
                aiThinking = false,
                status = GameStatus.RESIGNED,
                resultString = resStr,
                resultReason = if (resigningColor == ChessColor.WHITE) "White resigned" else "Black resigned",
                showVictoryCelebration = true
            )
        }
        soundManager.playDefeat()
        recordCompletionStats()
        analyzeCurrentMatch()
        persistMatchAsync()
    }

    fun offerOrAcceptDraw() {
        val current = _state.value
        if (current.status.isTerminal) return
        if (current.mode == OfflinePlayMode.LOCAL_2P) {
            if (current.drawOfferedBy != null && current.drawOfferedBy != current.position.turn) {
                finalizeDraw("Mutual draw agreement")
            } else {
                _state.update { it.copy(drawOfferedBy = current.position.turn) }
            }
        } else {
            val evalForAi = ChessAiEngine.evaluateWhiteCentipawns(current.position) *
                (if (current.playerSide == ChessColor.WHITE) -1 else 1)
            if (current.moves.size >= 16 && evalForAi <= 40) {
                finalizeDraw("Draw agreed with engine")
            } else {
                _state.update { it.copy(drawOfferedBy = null) }
            }
        }
    }

    private fun finalizeDraw(reason: String) {
        aiJob?.cancel()
        timerJob?.cancel()
        _state.update {
            it.copy(
                aiThinking = false,
                status = GameStatus.DRAW_AGREEMENT,
                resultString = "1/2-1/2",
                resultReason = reason,
                drawOfferedBy = null,
                showVictoryCelebration = true
            )
        }
        soundManager.playClick()
        recordCompletionStats()
        analyzeCurrentMatch()
        persistMatchAsync()
    }

    fun analyzeCurrentMatch() {
        val current = _state.value
        if (current.moves.isEmpty() || current.isAnalyzing) return
        _state.update { it.copy(isAnalyzing = true) }
        viewModelScope.launch {
            val summary = withContext(Dispatchers.Default) {
                ChessAiEngine.analyzeGame(current.moves, current.initialPosition)
            }
            _state.update { it.copy(analysisSummary = summary, isAnalyzing = false) }
            persistMatchAsync()
        }
    }

    fun setReplayPly(ply: Int?) {
        val current = _state.value
        if (ply == null) {
            var pos = current.initialPosition
            for (rec in current.moves) pos = ChessRules.applyMoveRaw(pos, rec.move)
            _state.update { it.copy(replayPlyIndex = null, position = pos) }
            return
        }
        val clamped = ply.coerceIn(0, current.moves.size)
        var pos = current.initialPosition
        for (i in 0 until clamped) {
            pos = ChessRules.applyMoveRaw(pos, current.moves[i].move)
        }
        _state.update { it.copy(replayPlyIndex = clamped, position = pos) }
    }

    fun loadFenPosition(fen: String): Boolean {
        val pos = FenCodec.fromFen(fen) ?: return false
        startNewMatch(
            mode = _state.value.mode,
            difficulty = _state.value.aiDifficulty,
            personality = _state.value.aiPersonality,
            playerSide = pos.turn,
            timeControl = _state.value.timeControl,
            initialFen = fen
        )
        return true
    }

    fun exportCurrentPgn(): String {
        val s = _state.value
        return PgnCodec.exportPgn(
            event = "Game of Chess (${s.mode.name})",
            white = s.whiteName,
            black = s.blackName,
            result = s.resultString,
            movesSan = s.moves.map { it.san },
            initialFen = FenCodec.toFen(s.initialPosition)
        )
    }

    fun exportCurrentFen(): String = FenCodec.toFen(_state.value.position)

    private fun startTimerIfTimed() {
        timerJob?.cancel()
        val tc = _state.value.timeControl
        if (tc.initialMs <= 0L) return
        timerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(200L)
                val now = System.currentTimeMillis()
                val elapsed = now - lastTick
                lastTick = now
                val current = _state.value
                if (current.status.isTerminal || current.moves.isEmpty()) continue

                if (current.position.turn == ChessColor.WHITE) {
                    val remaining = (current.whiteTimeMs - elapsed).coerceAtLeast(0L)
                    if (remaining == 0L) {
                        handleTimeout(ChessColor.WHITE)
                        break
                    } else {
                        _state.update { it.copy(whiteTimeMs = remaining) }
                    }
                } else {
                    val remaining = (current.blackTimeMs - elapsed).coerceAtLeast(0L)
                    if (remaining == 0L) {
                        handleTimeout(ChessColor.BLACK)
                        break
                    } else {
                        _state.update { it.copy(blackTimeMs = remaining) }
                    }
                }
            }
        }
    }

    private fun handleTimeout(flaggedColor: ChessColor) {
        aiJob?.cancel()
        val resStr = if (flaggedColor == ChessColor.WHITE) "0-1" else "1-0"
        _state.update {
            it.copy(
                aiThinking = false,
                whiteTimeMs = if (flaggedColor == ChessColor.WHITE) 0L else it.whiteTimeMs,
                blackTimeMs = if (flaggedColor == ChessColor.BLACK) 0L else it.blackTimeMs,
                status = GameStatus.TIMEOUT,
                resultString = resStr,
                resultReason = if (flaggedColor == ChessColor.WHITE) "White ran out of time" else "Black ran out of time",
                showVictoryCelebration = true
            )
        }
        soundManager.playDefeat()
        recordCompletionStats()
        analyzeCurrentMatch()
        persistMatchAsync()
    }

    private fun terminalResultInfo(status: GameStatus, turnToMove: ChessColor): Pair<String, String> {
        return when (status) {
            GameStatus.CHECKMATE -> if (turnToMove == ChessColor.BLACK) "1-0" to "Checkmate" else "0-1" to "Checkmate"
            GameStatus.STALEMATE -> "1/2-1/2" to "Stalemate"
            GameStatus.DRAW_FIFTY_MOVE -> "1/2-1/2" to "50-move rule"
            GameStatus.DRAW_THREEFOLD_REPETITION -> "1/2-1/2" to "Threefold repetition"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "1/2-1/2" to "Insufficient material"
            GameStatus.DRAW_AGREEMENT -> "1/2-1/2" to "Draw agreed"
            else -> "*" to ""
        }
    }

    private fun persistMatchAsync() {
        val s = _state.value
        viewModelScope.launch(Dispatchers.IO) {
            val entity = SavedMatchEntity(
                id = s.matchId,
                mode = when (s.mode) {
                    OfflinePlayMode.AI -> "AI"
                    OfflinePlayMode.LOCAL_2P -> "LOCAL_2P"
                    OfflinePlayMode.TOURNAMENT_CUP -> "TOURNAMENT"
                },
                whiteName = s.whiteName,
                blackName = s.blackName,
                currentFen = FenCodec.toFen(s.position),
                initialFen = FenCodec.toFen(s.initialPosition),
                movesSanJoined = s.moves.joinToString("|") { it.san },
                movesUciJoined = s.moves.joinToString("|") { it.move.toUci() },
                moveCount = s.moves.size,
                result = s.resultString,
                resultReason = s.resultReason,
                timeControlLabel = s.timeControl.label,
                whiteTimeMs = s.whiteTimeMs,
                blackTimeMs = s.blackTimeMs,
                aiDifficultyLevel = s.aiDifficulty.level,
                playerColor = s.playerSide.name,
                isCompleted = s.status.isTerminal,
                whiteAccuracy = s.analysisSummary?.whiteAccuracy ?: 0,
                blackAccuracy = s.analysisSummary?.blackAccuracy ?: 0,
                createdAt = createdAtMs,
                updatedAt = System.currentTimeMillis(),
                aiPersonality = s.aiPersonality.name
            )
            dao.upsertMatch(entity)
        }
    }

    private fun recordCompletionStats() {
        if (matchStatsRecorded) return
        matchStatsRecorded = true
        val s = _state.value
        if (s.mode == OfflinePlayMode.LOCAL_2P) {
            _state.update { it.copy(lastXpEarned = 25, lastCoinsEarned = 10) }
            return
        }

        val playerWon = (s.playerSide == ChessColor.WHITE && s.resultString == "1-0") ||
            (s.playerSide == ChessColor.BLACK && s.resultString == "0-1")
        val isDraw = s.resultString == "1/2-1/2"

        val xpGain = when {
            playerWon -> 60 + s.aiDifficulty.level * 15
            isDraw -> 35 + s.aiDifficulty.level * 5
            else -> 20
        }
        val coinGain = when {
            playerWon -> 25 + s.aiDifficulty.level * 10
            isDraw -> 15
            else -> 5
        }
        _state.update { it.copy(lastXpEarned = xpGain, lastCoinsEarned = coinGain) }

        viewModelScope.launch(Dispatchers.IO) {
            val currentStats = dao.getStatsOnce() ?: LocalStatsEntity()
            val opponentElo = s.aiDifficulty.eloEstimate
            val expected = 1.0 / (1.0 + Math.pow(10.0, (opponentElo - currentStats.eloRating) / 400.0))
            val actual = when {
                playerWon -> 1.0
                isDraw -> 0.5
                else -> 0.0
            }
            val eloDelta = (24.0 * (actual - expected)).roundToInt()
            val newElo = (currentStats.eloRating + eloDelta).coerceIn(400, 3200)

            val achSet = currentStats.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
            var bonusCoins = 0
            if (playerWon && achSet.add("ach_first_win")) bonusCoins += 50
            if (playerWon && s.aiDifficulty.level >= 3 && achSet.add("ach_ai_medium")) bonusCoins += 80
            if (s.aiDifficulty.level >= 5 && achSet.add("ach_ai_master")) bonusCoins += 150
            if (playerWon && s.aiDifficulty == AiDifficulty.GRANDMASTER && achSet.add("ach_gm_win")) bonusCoins += 300

            val nextTournamentScore = if (s.mode == OfflinePlayMode.TOURNAMENT_CUP) {
                s.tournamentScore + if (playerWon) 2 else if (isDraw) 1 else 0
            } else s.tournamentScore
            if (s.mode == OfflinePlayMode.TOURNAMENT_CUP) {
                _state.update { it.copy(tournamentScore = nextTournamentScore) }
            }

            val totalXp = currentStats.xp + xpGain
            val newLevel = 1 + totalXp / 250

            dao.upsertStats(
                currentStats.copy(
                    eloRating = newElo,
                    wins = currentStats.wins + if (playerWon) 1 else 0,
                    losses = currentStats.losses + if (!playerWon && !isDraw) 1 else 0,
                    draws = currentStats.draws + if (isDraw) 1 else 0,
                    coins = currentStats.coins + coinGain + bonusCoins,
                    xp = totalXp,
                    playerLevel = newLevel,
                    seasonXp = currentStats.seasonXp + xpGain,
                    unlockedAchievements = achSet.joinToString(",")
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        aiJob?.cancel()
        coachJob?.cancel()
    }
}
