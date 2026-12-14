package com.example.chess.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.ChessRules
import com.example.chess.engine.Piece
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.BoardSurfaceStyle
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.RoyalGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ChessBoardView(
    position: ChessPosition,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    selectedSquare: Square?,
    legalTargets: List<ChessMove>,
    lastMove: ChessMove?,
    hintMove: ChessMove?,
    flipped: Boolean,
    showLegalMoves: Boolean,
    showCoordinates: Boolean,
    interactive: Boolean,
    onSquareClick: (Square) -> Unit,
    modifier: Modifier = Modifier,
    showLastMove: Boolean = true,
    is3DBoard: Boolean = false,
    cameraAngle: BoardCameraAngle = BoardCameraAngle.FLAT_2D,
    dynamicLighting: Boolean = true,
    predictedMove: ChessMove? = null,
    captureBurstKey: Int = 0
) {
    val checkedKingSq = if (ChessRules.isInCheck(position, position.turn)) {
        ChessRules.findKingSquare(position.board, position.turn)
    } else null

    val infiniteTransition = rememberInfiniteTransition(label = "check_pulse")
    val checkAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "check_alpha"
    )

    val effectiveAngle = if (is3DBoard && cameraAngle == BoardCameraAngle.FLAT_2D) {
        BoardCameraAngle.TILT_3D
    } else {
        cameraAngle
    }
    val tiltX by animateFloatAsState(
        targetValue = effectiveAngle.tiltDegrees,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "tilt_x"
    )
    val scale3d by animateFloatAsState(
        targetValue = effectiveAngle.perspectiveScale,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "scale_3d"
    )
    val use3DPieces = is3DBoard || effectiveAngle != BoardCameraAngle.FLAT_2D

    // Smooth move slide & capture burst animatables
    val moveProgress = remember { Animatable(1f) }
    LaunchedEffect(lastMove, position.fullMoveNumber, position.turn) {
        if (lastMove != null) {
            moveProgress.snapTo(0f)
            moveProgress.animateTo(1f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        } else {
            moveProgress.snapTo(1f)
        }
    }

    val captureBurst = remember { Animatable(1f) }
    LaunchedEffect(captureBurstKey) {
        if (captureBurstKey > 0) {
            captureBurst.snapTo(0f)
            captureBurst.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        }
    }

    val legalDestSet = legalTargets.map { it.to }.toSet()

    val frameBorderColor = when (boardTheme.surfaceStyle) {
        BoardSurfaceStyle.HOLOGRAPHIC -> boardTheme.highlightColor.copy(alpha = 0.9f)
        BoardSurfaceStyle.GLASS -> Color(0xFFB3E5FC).copy(alpha = 0.85f)
        else -> RoyalGold.copy(alpha = 0.72f)
    }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationX = tiltX
                scaleX = scale3d
                scaleY = scale3d
                cameraDistance = 16f * density
            }
            .testTag("chess_board"),
        shape = RoundedCornerShape(12.dp),
        color = boardTheme.borderColor,
        border = BorderStroke(if (use3DPieces) 3.dp else 2.dp, frameBorderColor),
        shadowElevation = if (use3DPieces) 18.dp else 10.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
        ) {
            val boardPxW = constraints.maxWidth.toFloat()
            val boardPxH = constraints.maxHeight.toFloat()
            val cellW = boardPxW / 8f
            val cellH = boardPxH / 8f

            Column(modifier = Modifier.fillMaxSize()) {
                for (displayRow in 0..7) {
                    val boardRow = if (flipped) 7 - displayRow else displayRow
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (displayCol in 0..7) {
                            val boardCol = if (flipped) 7 - displayCol else displayCol
                            val sq = Square(boardRow, boardCol)
                            val piece = position.pieceAt(sq)
                            val isSelected = selectedSquare == sq
                            val isLegalTarget = sq in legalDestSet
                            val isLastMoveSq = showLastMove && lastMove != null && (lastMove.from == sq || lastMove.to == sq)
                            val isHint = hintMove != null && (hintMove.from == sq || hintMove.to == sq)
                            val isPredicted = predictedMove != null && (predictedMove.from == sq || predictedMove.to == sq)
                            val isCheckedKing = checkedKingSq == sq

                            val baseColor = if (sq.isLightSquare) boardTheme.lightSquare else boardTheme.darkSquare
                            val targetColor = when {
                                isCheckedKing -> CrimsonCheck.copy(alpha = checkAlpha)
                                isSelected -> boardTheme.highlightColor.copy(alpha = 0.72f)
                                isHint -> Color(0xFF2FA876).copy(alpha = 0.56f)
                                isPredicted -> Color(0xFF38DDF2).copy(alpha = 0.34f)
                                isLastMoveSq -> boardTheme.highlightColor.copy(alpha = 0.38f)
                                else -> baseColor
                            }
                            val bgColor by animateColorAsState(targetValue = targetColor, animationSpec = tween(160), label = "sq_bg")

                            val isSlidingDestination = lastMove != null && lastMove.to == sq && moveProgress.value < 0.99f
                            val slideOffsetX: Int
                            val slideOffsetY: Int
                            if (isSlidingDestination && lastMove != null) {
                                val fromDispCol = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                                val fromDispRow = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                                val dx = (fromDispCol - displayCol) * cellW * (1f - moveProgress.value)
                                val dy = (fromDispRow - displayRow) * cellH * (1f - moveProgress.value)
                                slideOffsetX = dx.roundToInt()
                                slideOffsetY = dy.roundToInt()
                            } else {
                                slideOffsetX = 0
                                slideOffsetY = 0
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(baseColor)
                                    .background(bgColor)
                                    .then(
                                        when {
                                            isHint -> Modifier.border(2.dp, Color(0xFF2FA876))
                                            isPredicted -> Modifier.border(1.5.dp, Color(0xFF38DDF2).copy(alpha = 0.8f))
                                            else -> Modifier
                                        }
                                    )
                                    .clickable(enabled = interactive) { onSquareClick(sq) }
                                    .testTag("square_${sq.toAlgebraic()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                // Procedural material grain / marble / glass / holographic overlay per square
                                when (boardTheme.surfaceStyle) {
                                    BoardSurfaceStyle.WOOD -> Canvas(modifier = Modifier.fillMaxSize()) {
                                        val grainColor = if (sq.isLightSquare) Color(0xFF5D4026).copy(alpha = 0.055f) else Color.Black.copy(alpha = 0.08f)
                                        drawLine(grainColor, Offset(0f, size.height * 0.28f), Offset(size.width, size.height * 0.24f), strokeWidth = 1.2f)
                                        drawLine(grainColor, Offset(0f, size.height * 0.68f), Offset(size.width, size.height * 0.72f), strokeWidth = 1.2f)
                                    }
                                    BoardSurfaceStyle.MARBLE -> Canvas(modifier = Modifier.fillMaxSize()) {
                                        val vein = if (sq.isLightSquare) Color.Gray.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.12f)
                                        drawLine(vein, Offset(0f, size.height * 0.8f), Offset(size.width * 0.85f, size.height * 0.12f), strokeWidth = 1.4f)
                                    }
                                    BoardSurfaceStyle.GLASS -> Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                                start = Offset.Zero,
                                                end = Offset(size.width, size.height)
                                            )
                                        )
                                    }
                                    BoardSurfaceStyle.HOLOGRAPHIC -> Canvas(modifier = Modifier.fillMaxSize()) {
                                        val gridColor = boardTheme.highlightColor.copy(alpha = 0.22f)
                                        drawRect(color = gridColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f))
                                    }
                                    BoardSurfaceStyle.CLASSIC -> Unit
                                }

                                // Coordinates
                                if (showCoordinates) {
                                    val coordColor = if (sq.isLightSquare) boardTheme.darkSquare else boardTheme.lightSquare
                                    if (displayCol == 0) {
                                        Text(
                                            text = "${'8' - boardRow}",
                                            color = coordColor.copy(alpha = 0.88f),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(start = 2.dp, top = 1.dp)
                                        )
                                    }
                                    if (displayRow == 7) {
                                        Text(
                                            text = "${'a' + boardCol}",
                                            color = coordColor.copy(alpha = 0.88f),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp, bottom = 1.dp)
                                        )
                                    }
                                }

                                // Piece (with smooth slide offset)
                                if (piece != null) {
                                    ChessPieceIcon(
                                        piece = piece,
                                        style = pieceStyle,
                                        is3D = use3DPieces,
                                        dynamicLighting = dynamicLighting,
                                        modifier = Modifier
                                            .fillMaxSize(0.88f)
                                            .offset { IntOffset(slideOffsetX, slideOffsetY) }
                                    )
                                }

                                // Legal move indicator
                                if (showLegalMoves && isLegalTarget) {
                                    if (piece != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize(0.88f)
                                                .border(3.dp, Color(0xFF17243A).copy(alpha = 0.55f), CircleShape)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF17243A).copy(alpha = 0.42f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic overhead board lighting sheen + hint/predicted arrows + capture sparks
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (dynamicLighting) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (boardTheme.surfaceStyle == BoardSurfaceStyle.GLASS) 0.18f else 0.11f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.14f)
                            ),
                            center = Offset(size.width * 0.25f, size.height * 0.18f),
                            radius = size.maxDimension * 0.95f
                        )
                    )
                }

                // Draw best-move arrow (green)
                if (hintMove != null) {
                    drawBoardArrow(hintMove, flipped, Color(0xFF2FA876), dashed = false)
                }

                // Draw opponent predicted reply arrow (cyan dashed)
                if (predictedMove != null) {
                    drawBoardArrow(predictedMove, flipped, Color(0xFF38DDF2), dashed = true)
                }

                // Draw capture burst sparks on lastMove.to
                if (captureBurst.value < 0.99f && lastMove != null) {
                    val t = captureBurst.value
                    val dCol = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                    val dRow = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                    val cx = (dCol + 0.5f) * (size.width / 8f)
                    val cy = (dRow + 0.5f) * (size.height / 8f)
                    val maxR = (size.width / 8f) * 0.75f * t
                    val alpha = (1f - t).coerceIn(0f, 1f)
                    drawCircle(
                        color = RoyalGold.copy(alpha = alpha * 0.7f),
                        radius = maxR,
                        center = Offset(cx, cy),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx() * (1f - t))
                    )
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * Math.PI / 180.0
                        val sx = cx + (cos(angle) * maxR * 0.95).toFloat()
                        val sy = cy + (sin(angle) * maxR * 0.95).toFloat()
                        drawCircle(
                            color = Color(0xFFFFB74D).copy(alpha = alpha),
                            radius = 3.dp.toPx() * (1f - t * 0.5f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBoardArrow(
    move: ChessMove,
    flipped: Boolean,
    color: Color,
    dashed: Boolean
) {
    val sqW = size.width / 8f
    val sqH = size.height / 8f
    val fCol = if (flipped) 7 - move.from.col else move.from.col
    val fRow = if (flipped) 7 - move.from.row else move.from.row
    val tCol = if (flipped) 7 - move.to.col else move.to.col
    val tRow = if (flipped) 7 - move.to.row else move.to.row

    val start = Offset((fCol + 0.5f) * sqW, (fRow + 0.5f) * sqH)
    val end = Offset((tCol + 0.5f) * sqW, (tRow + 0.5f) * sqH)
    val strokeW = sqW * 0.14f
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) else null

    drawLine(
        color = color.copy(alpha = 0.85f),
        start = start,
        end = end,
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
        pathEffect = effect
    )

    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val headLen = sqW * 0.28f
    val leftAngle = angle + Math.toRadians(150.0)
    val rightAngle = angle - Math.toRadians(150.0)
    val leftPt = Offset(end.x + (headLen * cos(leftAngle)).toFloat(), end.y + (headLen * sin(leftAngle)).toFloat())
    val rightPt = Offset(end.x + (headLen * cos(rightAngle)).toFloat(), end.y + (headLen * sin(rightAngle)).toFloat())
    drawLine(color = color.copy(alpha = 0.95f), start = end, end = leftPt, strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
    drawLine(color = color.copy(alpha = 0.95f), start = end, end = rightPt, strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
}

@Composable
fun PromotionPickerDialog(
    color: ChessColor,
    pieceStyle: PieceStyle,
    onSelect: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Promote Pawn",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEach { type ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(58.dp)
                            .clickable { onSelect(type) }
                            .testTag("promo_${type.fenChar}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                            ChessPieceIcon(piece = Piece(type, color), style = pieceStyle)
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
