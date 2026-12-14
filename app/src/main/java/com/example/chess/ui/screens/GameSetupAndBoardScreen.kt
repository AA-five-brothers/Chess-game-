package com.example.chess.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.data.local.UserPreferences
import com.example.chess.engine.AiDifficulty
import com.example.chess.engine.AiPersonality
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.GameStatus
import com.example.chess.engine.MoveQuality
import com.example.chess.engine.TimeControlPreset
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.ChessStrings
import com.example.chess.ui.components.AiCoachCard
import com.example.chess.ui.components.ChessBoardView
import com.example.chess.ui.components.PostGameReportDialog
import com.example.chess.ui.components.PromotionPickerDialog
import com.example.chess.ui.components.VictoryCelebrationOverlay
import com.example.chess.viewmodel.OfflineGameState
import com.example.chess.viewmodel.OfflinePlayMode
import com.example.ui.theme.BoardBackgrounds
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ClockStyle
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.RoyalGold
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchSetupScreen(
    strings: ChessStrings,
    language: AppLanguage,
    initialMode: OfflinePlayMode,
    onStartMatch: (OfflinePlayMode, AiDifficulty, AiPersonality, ChessColor, TimeControlPreset, String, Long?) -> Unit
) {
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var difficulty by remember { mutableStateOf(AiDifficulty.MEDIUM) }
    var personality by remember { mutableStateOf(AiPersonality.BALANCED) }
    var sideChoice by remember { mutableIntStateOf(0) } // 0=White, 1=Black, 2=Random
    var selectedTime by remember { mutableStateOf(TimeControlPreset.PRESETS[4]) } // 5+0
    var showCustomTimer by remember { mutableStateOf(false) }
    var customMinutes by remember { mutableIntStateOf(7) }
    var customInc by remember { mutableIntStateOf(3) }
    var customThinkMs by remember { mutableIntStateOf(difficulty.maxThinkMs.toInt()) }
    var customFen by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("match_setup_screen")
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (mode == OfflinePlayMode.LOCAL_2P) strings.passAndPlay else strings.playVsAi,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = mode == OfflinePlayMode.AI,
                    onClick = { mode = OfflinePlayMode.AI },
                    label = { Text(strings.playVsAi) },
                    modifier = Modifier.testTag("setup_mode_ai")
                )
                FilterChip(
                    selected = mode == OfflinePlayMode.LOCAL_2P,
                    onClick = { mode = OfflinePlayMode.LOCAL_2P },
                    label = { Text(strings.passAndPlay) },
                    modifier = Modifier.testTag("setup_mode_2p")
                )
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (mode == OfflinePlayMode.AI) {
                            DifficultySection(strings, difficulty) {
                                difficulty = it
                                customThinkMs = it.maxThinkMs.toInt()
                            }
                            AiPersonalitySection(strings, language, personality) {
                                personality = it
                                if (it == AiPersonality.GRANDMASTER) {
                                    difficulty = AiDifficulty.GRANDMASTER
                                    customThinkMs = AiDifficulty.GRANDMASTER.maxThinkMs.toInt()
                                }
                            }
                            SidePickerSection(strings, sideChoice) { sideChoice = it }
                        } else {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Text(
                                    text = strings.passAndPlayDesc,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TimeControlSection(
                            strings = strings,
                            selected = selectedTime,
                            onSelect = { selectedTime = it },
                            onCustomClick = { showCustomTimer = true }
                        )
                        if (mode == OfflinePlayMode.AI) {
                            Text(
                                text = "Engine Think Budget: ${customThinkMs}ms",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = customThinkMs.toFloat(),
                                onValueChange = { customThinkMs = it.toInt() },
                                valueRange = 200f..3200f
                            )
                        }
                        OutlinedTextField(
                            value = customFen,
                            onValueChange = { customFen = it },
                            label = { Text("${strings.importFen} (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                if (mode == OfflinePlayMode.AI) {
                    DifficultySection(strings, difficulty) {
                        difficulty = it
                        customThinkMs = it.maxThinkMs.toInt()
                    }
                    AiPersonalitySection(strings, language, personality) {
                        personality = it
                        if (it == AiPersonality.GRANDMASTER) {
                            difficulty = AiDifficulty.GRANDMASTER
                            customThinkMs = AiDifficulty.GRANDMASTER.maxThinkMs.toInt()
                        }
                    }
                    SidePickerSection(strings, sideChoice) { sideChoice = it }
                }
                TimeControlSection(
                    strings = strings,
                    selected = selectedTime,
                    onSelect = { selectedTime = it },
                    onCustomClick = { showCustomTimer = true }
                )
                OutlinedTextField(
                    value = customFen,
                    onValueChange = { customFen = it },
                    label = { Text("${strings.importFen} (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val side = when (sideChoice) {
                        1 -> ChessColor.BLACK
                        2 -> if (Random.nextBoolean()) ChessColor.WHITE else ChessColor.BLACK
                        else -> ChessColor.WHITE
                    }
                    val fen = customFen.trim().ifBlank { ChessPosition.INITIAL_FEN }
                    onStartMatch(mode, difficulty, personality, side, selectedTime, fen, customThinkMs.toLong())
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_match_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.startMatch, style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showCustomTimer) {
        AlertDialog(
            onDismissRequest = { showCustomTimer = false },
            title = { Text("Custom Clock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Minutes per player: $customMinutes min")
                    Slider(
                        value = customMinutes.toFloat(),
                        onValueChange = { customMinutes = it.toInt() },
                        valueRange = 1f..60f
                    )
                    Text("Increment per move: +$customInc sec")
                    Slider(
                        value = customInc.toFloat(),
                        onValueChange = { customInc = it.toInt() },
                        valueRange = 0f..30f
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedTime = TimeControlPreset(
                        id = "custom",
                        label = "${customMinutes}+${customInc}",
                        initialSeconds = customMinutes * 60,
                        incrementSeconds = customInc,
                        category = com.example.chess.engine.TimeCategory.RAPID
                    )
                    showCustomTimer = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTimer = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DifficultySection(
    strings: ChessStrings,
    selected: AiDifficulty,
    onSelect: (AiDifficulty) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.chooseDifficulty, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AiDifficulty.entries.forEach { diff ->
                FilterChip(
                    selected = diff == selected,
                    onClick = { onSelect(diff) },
                    label = {
                        Text("${diff.name.lowercase().replaceFirstChar { it.uppercase() }} (${diff.eloEstimate})")
                    },
                    modifier = Modifier.testTag("diff_${diff.name.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiPersonalitySection(
    strings: ChessStrings,
    language: AppLanguage,
    selected: AiPersonality,
    onSelect: (AiPersonality) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.chooseAiPersonality, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AiPersonality.entries.forEach { pers ->
                FilterChip(
                    selected = pers == selected,
                    onClick = { onSelect(pers) },
                    label = { Text(if (isHi) pers.labelHi else pers.labelEn) },
                    modifier = Modifier.testTag("pers_${pers.id}")
                )
            }
        }
        Text(
            text = if (isHi) selected.descHi else selected.descEn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SidePickerSection(
    strings: ChessStrings,
    choice: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.playAs, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = choice == 0, onClick = { onSelect(0) }, label = { Text(strings.white) })
            FilterChip(selected = choice == 1, onClick = { onSelect(1) }, label = { Text(strings.black) })
            FilterChip(selected = choice == 2, onClick = { onSelect(2) }, label = { Text(strings.randomSide) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimeControlSection(
    strings: ChessStrings,
    selected: TimeControlPreset,
    onSelect: (TimeControlPreset) -> Unit,
    onCustomClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.chooseTimeControl, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TimeControlPreset.PRESETS.forEach { preset ->
                FilterChip(
                    selected = preset.id == selected.id,
                    onClick = { onSelect(preset) },
                    label = { Text(preset.label) },
                    modifier = Modifier.testTag("tc_${preset.id}")
                )
            }
            OutlinedButton(
                onClick = onCustomClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Custom")
            }
        }
    }
}

@Composable
fun OfflineChessPlayScreen(
    strings: ChessStrings,
    language: AppLanguage,
    state: OfflineGameState,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    prefs: UserPreferences = UserPreferences(),
    onSquareClick: (com.example.chess.engine.Square) -> Unit,
    onConfirmPromotion: (com.example.chess.engine.PieceType) -> Unit,
    onDismissPromotion: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onFlip: () -> Unit,
    onResign: () -> Unit,
    onOfferDraw: () -> Unit,
    onRematch: () -> Unit,
    onAnalyze: () -> Unit,
    onSelectReplayPly: (Int?) -> Unit,
    onExportPgn: () -> String,
    onExportFen: () -> String,
    onTogglePracticeCoach: (Boolean) -> Unit = {},
    onSpeakCoachTip: () -> Unit = {},
    onToggleCameraAngle: () -> Unit = {},
    onToggleMusic: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onDismissCelebration: () -> Unit = {},
    onAdvanceTournamentRound: (() -> Unit)? = null
) {
    val clipboard = LocalClipboardManager.current
    var copiedMessage by remember { mutableStateOf<String?>(null) }
    var showFenDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val bgTheme = remember(prefs.boardBackgroundId) { BoardBackgrounds.byId(prefs.boardBackgroundId) }
    val topColor = if (state.flipped) ChessColor.WHITE else ChessColor.BLACK
    val bottomColor = topColor.opposite()
    val predictedArrow = if (prefs.practiceCoachMode) state.coachingSnapshot?.predictedReplyMove else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTheme.topColor, bgTheme.bottomColor)))
            .testTag("offline_chess_screen")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val boardBlock: @Composable () -> Unit = {
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1.05f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!prefs.leftHandedControls) {
                                EvalBarVertical(
                                    evalCp = state.whiteEvalCp,
                                    modifier = Modifier.fillMaxHeight(0.92f).width(12.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            ChessBoardView(
                                position = state.position,
                                boardTheme = boardTheme,
                                pieceStyle = pieceStyle,
                                selectedSquare = state.selectedSquare,
                                legalTargets = state.legalTargetsForSelected,
                                lastMove = state.moves.lastOrNull()?.move,
                                hintMove = state.hintMove,
                                flipped = state.flipped,
                                showLegalMoves = prefs.showLegalMoves,
                                showCoordinates = prefs.showCoordinates,
                                interactive = !state.status.isTerminal && state.replayPlyIndex == null,
                                onSquareClick = onSquareClick,
                                showLastMove = prefs.showLastMove,
                                is3DBoard = prefs.is3DBoard,
                                cameraAngle = prefs.cameraAngle,
                                dynamicLighting = prefs.dynamicLighting,
                                predictedMove = predictedArrow,
                                captureBurstKey = state.captureBurstKey,
                                modifier = Modifier.fillMaxHeight(0.95f)
                            )
                            if (prefs.leftHandedControls) {
                                Spacer(Modifier.width(8.dp))
                                EvalBarVertical(
                                    evalCp = state.whiteEvalCp,
                                    modifier = Modifier.fillMaxHeight(0.92f).width(12.dp)
                                )
                            }
                        }
                    }

                    val sidePanelBlock: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayerClockBanner(
                                name = if (topColor == ChessColor.WHITE) state.whiteName else state.blackName,
                                timeMs = if (topColor == ChessColor.WHITE) state.whiteTimeMs else state.blackTimeMs,
                                initialMs = state.timeControl.initialMs,
                                isTimed = state.timeControl.initialMs > 0,
                                isActive = !state.status.isTerminal && state.position.turn == topColor,
                                isWhite = topColor == ChessColor.WHITE,
                                clockStyle = prefs.clockStyle
                            )

                            StatusAndOpeningStrip(
                                strings = strings,
                                language = language,
                                state = state,
                                cameraAngle = prefs.cameraAngle,
                                musicEnabled = prefs.musicEnabled,
                                soundEnabled = prefs.soundEnabled,
                                onToggleCameraAngle = onToggleCameraAngle,
                                onToggleMusic = onToggleMusic,
                                onToggleSound = onToggleSound
                            )

                            AiCoachCard(
                                language = language,
                                practiceEnabled = prefs.practiceCoachMode,
                                lastMoveNote = state.lastMoveCoachNote,
                                snapshot = state.coachingSnapshot,
                                onTogglePractice = onTogglePracticeCoach,
                                onShowBestMoveHint = onHint,
                                onSpeakTip = onSpeakCoachTip
                            )

                            MoveHistoryCard(
                                state = state,
                                onSelectPly = onSelectReplayPly,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )

                            PlayerClockBanner(
                                name = if (bottomColor == ChessColor.WHITE) state.whiteName else state.blackName,
                                timeMs = if (bottomColor == ChessColor.WHITE) state.whiteTimeMs else state.blackTimeMs,
                                initialMs = state.timeControl.initialMs,
                                isTimed = state.timeControl.initialMs > 0,
                                isActive = !state.status.isTerminal && state.position.turn == bottomColor,
                                isWhite = bottomColor == ChessColor.WHITE,
                                clockStyle = prefs.clockStyle
                            )

                            GameActionBar(
                                strings = strings,
                                state = state,
                                leftHanded = prefs.leftHandedControls,
                                onUndo = onUndo,
                                onRedo = onRedo,
                                onHint = onHint,
                                onFlip = onFlip,
                                onResign = onResign,
                                onOfferDraw = onOfferDraw,
                                onRematch = onRematch,
                                onOpenReport = {
                                    if (state.analysisSummary == null) onAnalyze()
                                    showReportDialog = true
                                },
                                onCopyPgn = {
                                    clipboard.setText(AnnotatedString(onExportPgn()))
                                    copiedMessage = "PGN copied"
                                },
                                onShowFen = { showFenDialog = true },
                                onAdvanceTournamentRound = onAdvanceTournamentRound
                            )
                            if (copiedMessage != null) {
                                Text(copiedMessage!!, style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                            }
                        }
                    }

                    if (prefs.leftHandedControls) {
                        sidePanelBlock()
                        boardBlock()
                    } else {
                        boardBlock()
                        sidePanelBlock()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PlayerClockBanner(
                        name = if (topColor == ChessColor.WHITE) state.whiteName else state.blackName,
                        timeMs = if (topColor == ChessColor.WHITE) state.whiteTimeMs else state.blackTimeMs,
                        initialMs = state.timeControl.initialMs,
                        isTimed = state.timeControl.initialMs > 0,
                        isActive = !state.status.isTerminal && state.position.turn == topColor,
                        isWhite = topColor == ChessColor.WHITE,
                        clockStyle = prefs.clockStyle
                    )

                    StatusAndOpeningStrip(
                        strings = strings,
                        language = language,
                        state = state,
                        cameraAngle = prefs.cameraAngle,
                        musicEnabled = prefs.musicEnabled,
                        soundEnabled = prefs.soundEnabled,
                        onToggleCameraAngle = onToggleCameraAngle,
                        onToggleMusic = onToggleMusic,
                        onToggleSound = onToggleSound
                    )

                    ChessBoardView(
                        position = state.position,
                        boardTheme = boardTheme,
                        pieceStyle = pieceStyle,
                        selectedSquare = state.selectedSquare,
                        legalTargets = state.legalTargetsForSelected,
                        lastMove = state.moves.lastOrNull()?.move,
                        hintMove = state.hintMove,
                        flipped = state.flipped,
                        showLegalMoves = prefs.showLegalMoves,
                        showCoordinates = prefs.showCoordinates,
                        interactive = !state.status.isTerminal && state.replayPlyIndex == null,
                        onSquareClick = onSquareClick,
                        showLastMove = prefs.showLastMove,
                        is3DBoard = prefs.is3DBoard,
                        cameraAngle = prefs.cameraAngle,
                        dynamicLighting = prefs.dynamicLighting,
                        predictedMove = predictedArrow,
                        captureBurstKey = state.captureBurstKey,
                        modifier = Modifier.fillMaxWidth(0.95f)
                    )

                    PlayerClockBanner(
                        name = if (bottomColor == ChessColor.WHITE) state.whiteName else state.blackName,
                        timeMs = if (bottomColor == ChessColor.WHITE) state.whiteTimeMs else state.blackTimeMs,
                        initialMs = state.timeControl.initialMs,
                        isTimed = state.timeControl.initialMs > 0,
                        isActive = !state.status.isTerminal && state.position.turn == bottomColor,
                        isWhite = bottomColor == ChessColor.WHITE,
                        clockStyle = prefs.clockStyle
                    )

                    MoveStripCompact(state, onSelectReplayPly)

                    AiCoachCard(
                        language = language,
                        practiceEnabled = prefs.practiceCoachMode,
                        lastMoveNote = state.lastMoveCoachNote,
                        snapshot = state.coachingSnapshot,
                        onTogglePractice = onTogglePracticeCoach,
                        onShowBestMoveHint = onHint,
                        onSpeakTip = onSpeakCoachTip
                    )

                    GameActionBar(
                        strings = strings,
                        state = state,
                        leftHanded = prefs.leftHandedControls,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onHint = onHint,
                        onFlip = onFlip,
                        onResign = onResign,
                        onOfferDraw = onOfferDraw,
                        onRematch = onRematch,
                        onOpenReport = {
                            if (state.analysisSummary == null) onAnalyze()
                            showReportDialog = true
                        },
                        onCopyPgn = {
                            clipboard.setText(AnnotatedString(onExportPgn()))
                            copiedMessage = "PGN copied"
                        },
                        onShowFen = { showFenDialog = true },
                        onAdvanceTournamentRound = onAdvanceTournamentRound
                    )
                }
            }
        }

        val playerWonCelebration = when {
            state.mode == OfflinePlayMode.LOCAL_2P -> state.status == GameStatus.CHECKMATE
            state.playerSide == ChessColor.WHITE -> state.resultString == "1-0"
            else -> state.resultString == "0-1"
        }
        val celebrationTitle = when {
            state.status == GameStatus.CHECKMATE && playerWonCelebration -> strings.checkmateTitle
            state.status == GameStatus.CHECKMATE -> "${strings.checkmateTitle}!"
            state.resultString == "1/2-1/2" -> strings.drawTitle
            else -> state.resultReason.ifBlank { strings.resignedTitle }
        }
        VictoryCelebrationOverlay(
            visible = state.showVictoryCelebration,
            isVictory = playerWonCelebration,
            title = celebrationTitle,
            subtitle = "${state.whiteName} vs ${state.blackName} • ${state.resultReason}",
            xpEarned = state.lastXpEarned,
            coinsEarned = state.lastCoinsEarned,
            onViewReport = {
                onDismissCelebration()
                if (state.analysisSummary == null) onAnalyze()
                showReportDialog = true
            },
            onRematchOrNew = {
                onDismissCelebration()
                onRematch()
            },
            onDismiss = onDismissCelebration
        )
    }

    if (state.pendingPromotion != null) {
        PromotionPickerDialog(
            color = state.position.turn,
            pieceStyle = pieceStyle,
            onSelect = onConfirmPromotion,
            onDismiss = onDismissPromotion
        )
    }

    PostGameReportDialog(
        visible = showReportDialog,
        language = language,
        summary = state.analysisSummary,
        isAnalyzing = state.isAnalyzing,
        onDismiss = { showReportDialog = false }
    )

    if (showFenDialog) {
        val fen = onExportFen()
        AlertDialog(
            onDismissRequest = { showFenDialog = false },
            title = { Text("FEN & PGN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(fen, style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(fen))
                    copiedMessage = "FEN copied"
                    showFenDialog = false
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.copyFen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFenDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun EvalBarVertical(evalCp: Int, modifier: Modifier = Modifier) {
    val clamped = evalCp.coerceIn(-1000, 1000)
    val whiteFrac = (0.5f + clamped / 2000f).coerceIn(0.08f, 0.92f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1D2433))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f - whiteFrac)
                .background(Color(0xFF1D2433))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(whiteFrac)
                .background(Color(0xFFF1E5CC))
        )
    }
}

@Composable
private fun PlayerClockBanner(
    name: String,
    timeMs: Long,
    initialMs: Long,
    isTimed: Boolean,
    isActive: Boolean,
    isWhite: Boolean,
    clockStyle: ClockStyle
) {
    val shape = when (clockStyle) {
        ClockStyle.MINIMAL_PILL -> RoundedCornerShape(999.dp)
        else -> RoundedCornerShape(12.dp)
    }
    val containerColor = when (clockStyle) {
        ClockStyle.ROYAL_GOLD_BAR -> if (isActive) RoyalGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
        ClockStyle.MINIMAL_PILL -> if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f) else Color.Black.copy(alpha = 0.28f)
        else -> if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(
        shape = shape,
        color = containerColor,
        border = if (isActive) BorderStroke(1.5.dp, RoyalGold) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (isWhite) Color(0xFFF6F0E4) else Color(0xFF17243A))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isTimed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (clockStyle == ClockStyle.ANALOG_RING && initialMs > 0L) {
                        val frac = (timeMs.toFloat() / initialMs.toFloat()).coerceIn(0f, 1f)
                        Canvas(modifier = Modifier.size(20.dp)) {
                            drawCircle(color = Color.White.copy(alpha = 0.2f), style = Stroke(width = 3.dp.toPx()))
                            drawArc(
                                color = if (timeMs < 15_000L && isActive) CrimsonCheck else RoyalGold,
                                startAngle = -90f,
                                sweepAngle = 360f * frac,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = formatClock(timeMs),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (timeMs < 15_000L && isActive) CrimsonCheck else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusAndOpeningStrip(
    strings: ChessStrings,
    language: AppLanguage,
    state: OfflineGameState,
    cameraAngle: BoardCameraAngle,
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    onToggleCameraAngle: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit
) {
    val statusText = when {
        state.aiThinking -> strings.aiThinking
        state.status == GameStatus.CHECKMATE -> "${strings.checkmateTitle} • ${if (state.resultString == "1-0") strings.whiteWins else strings.blackWins}"
        state.status == GameStatus.STALEMATE -> strings.stalemateTitle
        state.status == GameStatus.TIMEOUT -> "${strings.timeoutTitle} • ${state.resultReason}"
        state.status == GameStatus.RESIGNED -> "${strings.resignedTitle} • ${state.resultReason}"
        state.status.isTerminal -> "${strings.drawTitle} • ${state.resultReason}"
        state.status == GameStatus.CHECK -> strings.checkWarning
        state.drawOfferedBy != null -> "Draw offered (${state.drawOfferedBy.name})"
        else -> if (state.position.turn == ChessColor.WHITE) "${strings.white} to move" else "${strings.black} to move"
    }

    val bg = when {
        state.status == GameStatus.CHECK -> CrimsonCheck.copy(alpha = 0.22f)
        state.status.isTerminal -> RoyalGold.copy(alpha = 0.2f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.status == GameStatus.CHECK) CrimsonCheck else MaterialTheme.colorScheme.onSurface
                )
                state.detectedOpening?.let { op ->
                    Text(
                        text = "${op.eco} ${if (language == AppLanguage.HINDI) op.nameHi else op.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier.testTag("ingame_music_toggle")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        contentDescription = strings.backgroundMusicLabel,
                        tint = if (musicEnabled) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("ingame_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = strings.soundEffects,
                        tint = if (soundEnabled) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalGold.copy(alpha = 0.18f),
                    modifier = Modifier
                        .clickable { onToggleCameraAngle() }
                        .testTag("camera_angle_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ViewInAr, contentDescription = "2D/3D Camera", tint = RoyalGold, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) cameraAngle.labelHi else cameraAngle.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveHistoryCard(
    state: OfflineGameState,
    onSelectPly: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            if (state.analysisSummary != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("W Acc: ${state.analysisSummary.whiteAccuracy}%", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                    Text("B Acc: ${state.analysisSummary.blackAccuracy}%", style = MaterialTheme.typography.labelMedium, color = RoyalGold)
                    Text("Blunders: ${state.analysisSummary.blundersCount}", style = MaterialTheme.typography.labelMedium, color = CrimsonCheck)
                }
            }
            if (state.moves.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("1. ... (Tap a piece to begin)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val pairs = state.moves.chunked(2)
                    itemsIndexed(pairs) { pairIdx, pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${pairIdx + 1}.", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(28.dp))
                            val ply1 = pairIdx * 2 + 1
                            val quality1 = state.analysisSummary?.analyzedMoves?.getOrNull(ply1 - 1)?.quality
                            MoveChip(
                                san = pair[0].san,
                                quality = quality1,
                                selected = state.replayPlyIndex == ply1,
                                onClick = { onSelectPly(if (state.replayPlyIndex == ply1) null else ply1) },
                                modifier = Modifier.weight(1f)
                            )
                            if (pair.size > 1) {
                                val ply2 = pairIdx * 2 + 2
                                val quality2 = state.analysisSummary?.analyzedMoves?.getOrNull(ply2 - 1)?.quality
                                MoveChip(
                                    san = pair[1].san,
                                    quality = quality2,
                                    selected = state.replayPlyIndex == ply2,
                                    onClick = { onSelectPly(if (state.replayPlyIndex == ply2) null else ply2) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveChip(
    san: String,
    quality: MoveQuality?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (quality) {
        MoveQuality.BLUNDER -> CrimsonCheck
        MoveQuality.MISTAKE -> Color(0xFFF97316)
        MoveQuality.BEST -> EmeraldAccent
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (selected) RoyalGold.copy(alpha = 0.25f) else Color.Transparent,
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = san,
            style = MaterialTheme.typography.labelMedium,
            color = badgeColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun MoveStripCompact(state: OfflineGameState, onSelectPly: (Int?) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(state.moves) { idx, rec ->
            val ply = idx + 1
            val label = if (idx % 2 == 0) "${idx / 2 + 1}.${rec.san}" else rec.san
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (state.replayPlyIndex == ply) RoyalGold.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { onSelectPly(if (state.replayPlyIndex == ply) null else ply) }
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }
}

@Composable
private fun GameActionBar(
    strings: ChessStrings,
    state: OfflineGameState,
    leftHanded: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onHint: () -> Unit,
    onFlip: () -> Unit,
    onResign: () -> Unit,
    onOfferDraw: () -> Unit,
    onRematch: () -> Unit,
    onOpenReport: () -> Unit,
    onCopyPgn: () -> Unit,
    onShowFen: () -> Unit,
    onAdvanceTournamentRound: (() -> Unit)?
) {
    if (state.status.isTerminal) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRematch,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep),
                    modifier = Modifier.weight(1f).testTag("rematch_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.rematch)
                }
                OutlinedButton(
                    onClick = onOpenReport,
                    enabled = !state.isAnalyzing,
                    modifier = Modifier.weight(1f).testTag("analyze_button")
                ) {
                    if (state.isAnalyzing) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.analyzeMatch)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopyPgn, modifier = Modifier.weight(1f)) {
                    Text(strings.exportPgn)
                }
                OutlinedButton(onClick = onShowFen, modifier = Modifier.weight(1f)) {
                    Text("FEN")
                }
                if (onAdvanceTournamentRound != null && state.tournamentRound < 3) {
                    Button(onClick = onAdvanceTournamentRound, modifier = Modifier.weight(1f)) {
                        Text("Next Round")
                    }
                }
            }
        }
    } else {
        val actions: List<@Composable () -> Unit> = listOf(
            {
                IconButton(onClick = onUndo, enabled = state.moves.isNotEmpty() && !state.aiThinking, modifier = Modifier.testTag("undo_button")) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undo)
                }
            },
            {
                IconButton(onClick = onRedo, enabled = state.redoStack.isNotEmpty() && !state.aiThinking, modifier = Modifier.testTag("redo_button")) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                }
            },
            {
                IconButton(onClick = onHint, enabled = !state.aiThinking, modifier = Modifier.testTag("hint_button")) {
                    Icon(Icons.Default.Lightbulb, contentDescription = strings.hint, tint = RoyalGold)
                }
            },
            {
                IconButton(onClick = onFlip, modifier = Modifier.testTag("flip_board_button")) {
                    Icon(Icons.Default.FlipCameraAndroid, contentDescription = strings.flipBoard)
                }
            },
            {
                IconButton(onClick = onOfferDraw, modifier = Modifier.testTag("draw_button")) {
                    Icon(Icons.Default.Handshake, contentDescription = strings.offerDraw)
                }
            },
            {
                IconButton(onClick = onResign, modifier = Modifier.testTag("resign_button")) {
                    Icon(Icons.Default.Flag, contentDescription = strings.resign, tint = CrimsonCheck)
                }
            },
            {
                IconButton(onClick = onShowFen, modifier = Modifier.testTag("fen_button")) {
                    Icon(Icons.Default.ContentCopy, contentDescription = strings.copyFen)
                }
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ordered = if (leftHanded) actions.reversed() else actions
            ordered.forEach { it() }
        }
    }
}

fun formatClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
