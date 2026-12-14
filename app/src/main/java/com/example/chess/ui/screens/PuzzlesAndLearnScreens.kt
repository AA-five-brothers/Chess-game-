package com.example.chess.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.data.local.ChessContentCatalog
import com.example.chess.data.local.ChessLesson
import com.example.chess.data.local.ChessPuzzle
import com.example.chess.data.local.PuzzleCategory
import com.example.chess.data.local.UserPreferences
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.ChessRules
import com.example.chess.engine.FenCodec
import com.example.chess.engine.OpeningBook
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.ChessStrings
import com.example.chess.ui.components.ChessBoardView
import com.example.chess.ui.components.PromotionPickerDialog
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.RoyalGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PuzzlesScreen(
    strings: ChessStrings,
    language: AppLanguage,
    puzzleRating: Int,
    solvedIds: Set<String>,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    showLegalMoves: Boolean,
    showCoordinates: Boolean,
    prefs: UserPreferences = UserPreferences(),
    onPuzzleSolved: (ChessPuzzle) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PuzzleCategory?>(null) }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == null) ChessContentCatalog.PUZZLES
        else ChessContentCatalog.PUZZLES.filter { it.category == selectedCategory }
    }
    var activePuzzle by remember { mutableStateOf(ChessContentCatalog.PUZZLES.first()) }
    var position by remember(activePuzzle) { mutableStateOf(FenCodec.fromFen(activePuzzle.fen) ?: ChessPosition.initial()) }
    var stepIndex by remember(activePuzzle) { mutableIntStateOf(0) }
    var selectedSquare by remember(activePuzzle) { mutableStateOf<Square?>(null) }
    var legalTargets by remember(activePuzzle) { mutableStateOf<List<ChessMove>>(emptyList()) }
    var showHint by remember(activePuzzle) { mutableStateOf(false) }
    var feedbackMsg by remember(activePuzzle) { mutableStateOf<String?>(null) }
    var solvedNow by remember(activePuzzle) { mutableStateOf(false) }

    fun resetPuzzle(puz: ChessPuzzle) {
        activePuzzle = puz
        position = FenCodec.fromFen(puz.fen) ?: ChessPosition.initial()
        stepIndex = 0
        selectedSquare = null
        legalTargets = emptyList()
        showHint = false
        feedbackMsg = null
        solvedNow = false
    }

    fun handleMoveAttempt(move: ChessMove) {
        val expectedUci = activePuzzle.solutionUci.getOrNull(stepIndex) ?: return
        if (move.toUci() == expectedUci) {
            var nextPos = ChessRules.applyMoveRaw(position, move)
            var nextStep = stepIndex + 1
            if (nextStep < activePuzzle.solutionUci.size) {
                val replyMove = ChessRules.moveFromUci(nextPos, activePuzzle.solutionUci[nextStep])
                if (replyMove != null) {
                    nextPos = ChessRules.applyMoveRaw(nextPos, replyMove)
                    nextStep++
                }
            }
            position = nextPos
            stepIndex = nextStep
            selectedSquare = null
            legalTargets = emptyList()
            if (nextStep >= activePuzzle.solutionUci.size) {
                solvedNow = true
                feedbackMsg = if (language == AppLanguage.HINDI) "शाबाश! पहेली हल हो गई (+20 कॉइन्स)" else "Brilliant! Puzzle Solved (+20 Coins)"
                onPuzzleSolved(activePuzzle)
            } else {
                feedbackMsg = if (language == AppLanguage.HINDI) "सही चाल! आगे बढ़ें।" else "Great move! Find the continuation."
            }
        } else {
            feedbackMsg = if (language == AppLanguage.HINDI) "यह सही चाल नहीं है, पुनः प्रयास करें।" else "Not the winning move — try another tactic!"
            selectedSquare = null
            legalTargets = emptyList()
        }
    }

    val hintMove = if (showHint && !solvedNow) {
        activePuzzle.solutionUci.getOrNull(stepIndex)?.let { ChessRules.moveFromUci(position, it) }
    } else null

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("puzzles_screen")
    ) {
        val isLandscape = maxWidth > maxHeight
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.weight(0.54f).fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    ChessBoardView(
                        position = position,
                        boardTheme = boardTheme,
                        pieceStyle = pieceStyle,
                        selectedSquare = selectedSquare,
                        legalTargets = legalTargets,
                        lastMove = null,
                        hintMove = hintMove,
                        flipped = false,
                        showLegalMoves = showLegalMoves,
                        showCoordinates = showCoordinates,
                        interactive = !solvedNow,
                        showLastMove = prefs.showLastMove,
                        is3DBoard = prefs.is3DBoard,
                        cameraAngle = prefs.cameraAngle,
                        dynamicLighting = prefs.dynamicLighting,
                        onSquareClick = { sq ->
                            val sel = selectedSquare
                            if (sel != null) {
                                val match = legalTargets.firstOrNull { it.to == sq }
                                if (match != null) {
                                    handleMoveAttempt(match)
                                    return@ChessBoardView
                                }
                            }
                            val p = position.pieceAt(sq)
                            if (p != null && p.color == position.turn) {
                                selectedSquare = sq
                                legalTargets = ChessRules.legalMovesFrom(position, sq)
                            } else {
                                selectedSquare = null
                                legalTargets = emptyList()
                            }
                        },
                        modifier = Modifier.fillMaxHeight(0.95f)
                    )
                }

                Column(
                    modifier = Modifier.weight(0.46f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PuzzleHeaderAndControls(
                        strings, language, puzzleRating, activePuzzle, position.turn, solvedNow, showHint, feedbackMsg,
                        onHint = { showHint = true },
                        onReset = { resetPuzzle(activePuzzle) },
                        onNext = {
                            val idx = filtered.indexOf(activePuzzle)
                            val next = filtered[(idx + 1) % filtered.size]
                            resetPuzzle(next)
                        }
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("All") })
                        PuzzleCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(if (language == AppLanguage.HINDI) cat.titleHi else cat.titleEn) }
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.id }) { puz ->
                            PuzzleListItem(puz, language, solved = puz.id in solvedIds, selected = puz.id == activePuzzle.id) {
                                resetPuzzle(puz)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    PuzzleHeaderAndControls(
                        strings, language, puzzleRating, activePuzzle, position.turn, solvedNow, showHint, feedbackMsg,
                        onHint = { showHint = true },
                        onReset = { resetPuzzle(activePuzzle) },
                        onNext = {
                            val idx = filtered.indexOf(activePuzzle)
                            val next = filtered[(idx + 1) % filtered.size]
                            resetPuzzle(next)
                        }
                    )
                }
                item {
                    ChessBoardView(
                        position = position,
                        boardTheme = boardTheme,
                        pieceStyle = pieceStyle,
                        selectedSquare = selectedSquare,
                        legalTargets = legalTargets,
                        lastMove = null,
                        hintMove = hintMove,
                        flipped = false,
                        showLegalMoves = showLegalMoves,
                        showCoordinates = showCoordinates,
                        interactive = !solvedNow,
                        showLastMove = prefs.showLastMove,
                        is3DBoard = prefs.is3DBoard,
                        cameraAngle = prefs.cameraAngle,
                        dynamicLighting = prefs.dynamicLighting,
                        onSquareClick = { sq ->
                            val sel = selectedSquare
                            if (sel != null) {
                                val match = legalTargets.firstOrNull { it.to == sq }
                                if (match != null) {
                                    handleMoveAttempt(match)
                                    return@ChessBoardView
                                }
                            }
                            val p = position.pieceAt(sq)
                            if (p != null && p.color == position.turn) {
                                selectedSquare = sq
                                legalTargets = ChessRules.legalMovesFrom(position, sq)
                            } else {
                                selectedSquare = null
                                legalTargets = emptyList()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("All") })
                        PuzzleCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(if (language == AppLanguage.HINDI) cat.titleHi else cat.titleEn) }
                            )
                        }
                    }
                }
                items(filtered, key = { it.id }) { puz ->
                    PuzzleListItem(puz, language, solved = puz.id in solvedIds, selected = puz.id == activePuzzle.id) {
                        resetPuzzle(puz)
                    }
                }
            }
        }
    }
}

@Composable
private fun PuzzleHeaderAndControls(
    strings: ChessStrings,
    language: AppLanguage,
    puzzleRating: Int,
    puzzle: ChessPuzzle,
    turn: com.example.chess.engine.ChessColor,
    solvedNow: Boolean,
    showHint: Boolean,
    feedbackMsg: String?,
    onHint: () -> Unit,
    onReset: () -> Unit,
    onNext: () -> Unit
) {
    val turnPrompt = if (language == AppLanguage.HINDI) {
        if (turn == com.example.chess.engine.ChessColor.WHITE) "सफ़ेद की चाल • मोहरा और लक्ष्य वर्ग चुनें" else "काले की चाल • मोहरा और लक्ष्य वर्ग चुनें"
    } else {
        if (turn == com.example.chess.engine.ChessColor.WHITE) "White to move • Tap piece & destination" else "Black to move • Tap piece & destination"
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (language == AppLanguage.HINDI) puzzle.titleHi else puzzle.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${strings.eloLabel} $puzzleRating",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalGold
                )
            }
            Text(
                text = turnPrompt,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showHint) {
                Text(
                    text = if (language == AppLanguage.HINDI) puzzle.hintHi else puzzle.hintEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (feedbackMsg != null) {
                Text(
                    text = feedbackMsg,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (solvedNow) EmeraldAccent else CrimsonCheck
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onHint) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.hint)
                }
                OutlinedButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep)
                ) {
                    Text("Next")
                }
            }
        }
    }
}

@Composable
private fun PuzzleListItem(
    puzzle: ChessPuzzle,
    language: AppLanguage,
    solved: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, RoyalGold) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("puzzle_item_${puzzle.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(if (language == AppLanguage.HINDI) puzzle.titleHi else puzzle.titleEn, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${if (language == AppLanguage.HINDI) puzzle.category.titleHi else puzzle.category.titleEn} • ${puzzle.rating}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (solved) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Solved", tint = EmeraldAccent)
            }
        }
    }
}

@Composable
fun LearnChessScreen(
    strings: ChessStrings,
    language: AppLanguage,
    completedLessonIds: Set<String>,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    showLegalMoves: Boolean,
    showCoordinates: Boolean,
    prefs: UserPreferences = UserPreferences(),
    onLessonCompleted: (ChessLesson) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Interactive Lessons, 1 = Opening Explorer
    var activeLesson by remember { mutableStateOf(ChessContentCatalog.LESSONS.first()) }
    var position by remember(activeLesson) { mutableStateOf(FenCodec.fromFen(activeLesson.fen) ?: ChessPosition.initial()) }
    var selectedSquare by remember(activeLesson) { mutableStateOf<Square?>(null) }
    var legalTargets by remember(activeLesson) { mutableStateOf<List<ChessMove>>(emptyList()) }
    var pendingPromo by remember(activeLesson) { mutableStateOf<Pair<Square, Square>?>(null) }
    var lessonSolved by remember(activeLesson) { mutableStateOf(false) }
    var lessonMsg by remember(activeLesson) { mutableStateOf<String?>(null) }

    fun selectLesson(lesson: ChessLesson) {
        activeLesson = lesson
        position = FenCodec.fromFen(lesson.fen) ?: ChessPosition.initial()
        selectedSquare = null
        legalTargets = emptyList()
        pendingPromo = null
        lessonSolved = false
        lessonMsg = null
    }

    fun tryLessonMove(move: ChessMove) {
        if (move.toUci() == activeLesson.interactiveTargetMoveUci) {
            position = ChessRules.applyMoveRaw(position, move)
            selectedSquare = null
            legalTargets = emptyList()
            lessonSolved = true
            lessonMsg = if (language == AppLanguage.HINDI) "उत्कृष्ट! पाठ पूरा हुआ (+15 कॉइन्स)" else "Excellent! Lesson completed (+15 Coins)"
            onLessonCompleted(activeLesson)
        } else {
            lessonMsg = if (language == AppLanguage.HINDI) "फिर प्रयास करें: निर्देश देखें।" else "Try again — follow the lesson instruction."
            selectedSquare = null
            legalTargets = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("learn_chess_screen")
    ) {
        TabRow(selectedTabIndex = tabIndex) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text(strings.learnChess) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Opening Explorer") })
        }
        Spacer(Modifier.height(10.dp))

        if (tabIndex == 0) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isLandscape = maxWidth > maxHeight
                if (isLandscape) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(modifier = Modifier.weight(0.52f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                            ChessBoardView(
                                position = position,
                                boardTheme = boardTheme,
                                pieceStyle = pieceStyle,
                                selectedSquare = selectedSquare,
                                legalTargets = legalTargets,
                                lastMove = null,
                                hintMove = ChessRules.moveFromUci(position, activeLesson.interactiveTargetMoveUci),
                                flipped = false,
                                showLegalMoves = showLegalMoves,
                                showCoordinates = showCoordinates,
                                interactive = !lessonSolved,
                                showLastMove = prefs.showLastMove,
                                is3DBoard = prefs.is3DBoard,
                                cameraAngle = prefs.cameraAngle,
                                dynamicLighting = prefs.dynamicLighting,
                                onSquareClick = { sq ->
                                    val sel = selectedSquare
                                    if (sel != null) {
                                        val matches = legalTargets.filter { it.to == sq }
                                        if (matches.isNotEmpty()) {
                                            if (matches.size > 1 && matches.any { it.promotion != null }) {
                                                pendingPromo = sel to sq
                                            } else {
                                                tryLessonMove(matches.first())
                                            }
                                            return@ChessBoardView
                                        }
                                    }
                                    val p = position.pieceAt(sq)
                                    if (p != null && p.color == position.turn) {
                                        selectedSquare = sq
                                        legalTargets = ChessRules.legalMovesFrom(position, sq)
                                    } else {
                                        selectedSquare = null
                                        legalTargets = emptyList()
                                    }
                                },
                                modifier = Modifier.fillMaxHeight(0.94f)
                            )
                        }
                        Column(modifier = Modifier.weight(0.48f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LessonDetailCard(activeLesson, language, lessonSolved, lessonMsg) { selectLesson(activeLesson) }
                            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ChessContentCatalog.LESSONS, key = { it.id }) { les ->
                                    LessonRow(les, language, done = les.id in completedLessonIds, selected = les.id == activeLesson.id) {
                                        selectLesson(les)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item { LessonDetailCard(activeLesson, language, lessonSolved, lessonMsg) { selectLesson(activeLesson) } }
                        item {
                            ChessBoardView(
                                position = position,
                                boardTheme = boardTheme,
                                pieceStyle = pieceStyle,
                                selectedSquare = selectedSquare,
                                legalTargets = legalTargets,
                                lastMove = null,
                                hintMove = ChessRules.moveFromUci(position, activeLesson.interactiveTargetMoveUci),
                                flipped = false,
                                showLegalMoves = showLegalMoves,
                                showCoordinates = showCoordinates,
                                interactive = !lessonSolved,
                                showLastMove = prefs.showLastMove,
                                is3DBoard = prefs.is3DBoard,
                                cameraAngle = prefs.cameraAngle,
                                dynamicLighting = prefs.dynamicLighting,
                                onSquareClick = { sq ->
                                    val sel = selectedSquare
                                    if (sel != null) {
                                        val matches = legalTargets.filter { it.to == sq }
                                        if (matches.isNotEmpty()) {
                                            if (matches.size > 1 && matches.any { it.promotion != null }) {
                                                pendingPromo = sel to sq
                                            } else {
                                                tryLessonMove(matches.first())
                                            }
                                            return@ChessBoardView
                                        }
                                    }
                                    val p = position.pieceAt(sq)
                                    if (p != null && p.color == position.turn) {
                                        selectedSquare = sq
                                        legalTargets = ChessRules.legalMovesFrom(position, sq)
                                    } else {
                                        selectedSquare = null
                                        legalTargets = emptyList()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        items(ChessContentCatalog.LESSONS, key = { it.id }) { les ->
                            LessonRow(les, language, done = les.id in completedLessonIds, selected = les.id == activeLesson.id) {
                                selectLesson(les)
                            }
                        }
                    }
                }
            }
        } else {
            // Opening Explorer
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(OpeningBook.OPENINGS, key = { it.eco + it.name }) { op ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (language == AppLanguage.HINDI) op.nameHi else op.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(shape = RoundedCornerShape(8.dp), color = RoyalGold.copy(alpha = 0.2f)) {
                                    Text(op.eco, style = MaterialTheme.typography.labelMedium, color = RoyalGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                            Text(
                                text = op.moves.joinToString(" "),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) op.descriptionHi else op.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (pendingPromo != null) {
        PromotionPickerDialog(
            color = position.turn,
            pieceStyle = pieceStyle,
            onSelect = { type ->
                val (from, to) = pendingPromo!!
                pendingPromo = null
                val m = ChessRules.legalMovesFrom(position, from).firstOrNull { it.to == to && it.promotion == type }
                if (m != null) tryLessonMove(m)
            },
            onDismiss = { pendingPromo = null }
        )
    }
}

@Composable
private fun LessonDetailCard(
    lesson: ChessLesson,
    language: AppLanguage,
    solved: Boolean,
    feedback: String?,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = RoyalGold)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) lesson.titleHi else lesson.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (language == AppLanguage.HINDI) lesson.summaryHi else lesson.summaryEn,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (language == AppLanguage.HINDI) lesson.instructionHi else lesson.instructionEn,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (feedback != null) {
                Text(feedback, style = MaterialTheme.typography.labelLarge, color = if (solved) EmeraldAccent else CrimsonCheck)
            }
            OutlinedButton(onClick = onReset) {
                Text("Reset Lesson")
            }
        }
    }
}

@Composable
private fun LessonRow(
    lesson: ChessLesson,
    language: AppLanguage,
    done: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.dp, RoyalGold) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("lesson_item_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(if (language == AppLanguage.HINDI) lesson.titleHi else lesson.titleEn, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (language == AppLanguage.HINDI) lesson.categoryHi else lesson.categoryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (done) Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = EmeraldAccent)
        }
    }
}
