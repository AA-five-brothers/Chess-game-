package com.example.chess.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.chess.engine.ChessColor
import com.example.chess.engine.Piece
import com.example.chess.engine.PieceType
import com.example.ui.theme.PieceSilhouette
import com.example.ui.theme.PieceStyle

@Composable
fun ChessPieceIcon(
    piece: Piece,
    style: PieceStyle = PieceStyle.ROYAL_STAUNTON,
    modifier: Modifier = Modifier,
    is3D: Boolean = false,
    dynamicLighting: Boolean = true
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pad = minOf(w, h) * if (is3D) 0.08f else 0.1f
        val s = minOf(w, h) - 2 * pad
        val ox = (w - s) / 2f
        val oy = (h - s) / 2f - (if (is3D) s * 0.03f else 0f)

        val colors = pieceColors(piece.color, style)
        val fillBrush = if (is3D || style.isMetallicOrGlow) {
            Brush.linearGradient(
                colors = listOf(
                    colors.fillTop,
                    colors.fillTop.copy(alpha = 0.94f),
                    colors.fillBottom
                ),
                start = Offset(ox + s * 0.22f, oy),
                end = Offset(ox + s * 0.82f, oy + s)
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(colors.fillTop, colors.fillBottom),
                startY = oy,
                endY = oy + s
            )
        }
        val strokeWidth = (s * if (style.silhouette == PieceSilhouette.MODERN) 0.036f else 0.042f).coerceAtLeast(1.4f)

        // Realistic 3D cast shadow or classic drop shadow
        if (is3D) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(ox + s * 0.54f, oy + s * 0.90f),
                    radius = s * 0.44f
                ),
                topLeft = Offset(ox + s * 0.10f, oy + s * 0.82f),
                size = Size(s * 0.84f, s * 0.17f)
            )
        } else {
            drawOval(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset(ox + s * 0.14f, oy + s * 0.86f),
                size = Size(s * 0.72f, s * 0.11f)
            )
        }

        when (piece.type) {
            PieceType.PAWN -> drawPawn(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
            PieceType.ROOK -> drawRook(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
            PieceType.KNIGHT -> drawKnight(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
            PieceType.BISHOP -> drawBishop(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
            PieceType.QUEEN -> drawQueen(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
            PieceType.KING -> drawKing(ox, oy, s, fillBrush, colors.stroke, colors.detail, strokeWidth, is3D, style.silhouette)
        }

        // Dynamic 3D / metallic specular rim glint
        if (dynamicLighting && (is3D || style.isMetallicOrGlow)) {
            drawOval(
                color = Color.White.copy(alpha = if (piece.color == ChessColor.WHITE) 0.36f else 0.18f),
                topLeft = Offset(ox + s * 0.36f, oy + s * 0.30f),
                size = Size(s * 0.10f, s * 0.24f)
            )
        }
    }
}

private data class PieceColorSet(
    val fillTop: Color,
    val fillBottom: Color,
    val stroke: Color,
    val detail: Color
)

private fun pieceColors(color: ChessColor, style: PieceStyle): PieceColorSet {
    return if (color == ChessColor.WHITE) {
        PieceColorSet(
            fillTop = style.fillTopLight,
            fillBottom = style.fillBottomLight,
            stroke = style.strokeLight,
            detail = style.detailLight
        )
    } else {
        PieceColorSet(
            fillTop = style.fillTopDark,
            fillBottom = style.fillBottomDark,
            stroke = style.strokeDark,
            detail = style.detailDark
        )
    }
}

private fun DrawScope.drawBase(
    ox: Float,
    oy: Float,
    s: Float,
    widthFrac: Float,
    fill: Brush,
    stroke: Color,
    detail: Color,
    strokeWidth: Float,
    is3D: Boolean,
    silhouette: PieceSilhouette
) {
    val bw = s * widthFrac
    val bx = ox + (s - bw) / 2f
    val by = oy + s * 0.77f
    val bh = s * if (is3D) 0.135f else 0.12f

    if (is3D) {
        // 3D pedestal under-lip
        drawRoundRect(
            color = stroke.copy(alpha = 0.72f),
            topLeft = Offset(bx - s * 0.015f, by + bh * 0.38f),
            size = Size(bw + s * 0.03f, bh * 0.85f),
            cornerRadius = CornerRadius(bh * 0.5f, bh * 0.5f),
            style = Fill
        )
    }

    drawRoundRect(
        brush = fill,
        topLeft = Offset(bx, by),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bh * 0.45f, bh * 0.45f),
        style = Fill
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(bx, by),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bh * 0.45f, bh * 0.45f),
        style = Stroke(width = strokeWidth)
    )

    if (is3D || silhouette == PieceSilhouette.ROYAL || silhouette == PieceSilhouette.FUTURISTIC) {
        drawLine(
            color = detail.copy(alpha = 0.75f),
            start = Offset(bx + bw * 0.16f, by + bh * 0.46f),
            end = Offset(bx + bw * 0.84f, by + bh * 0.46f),
            strokeWidth = strokeWidth * 0.65f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawPawn(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    val body = Path().apply {
        moveTo(ox + s * 0.30f, oy + s * 0.78f)
        quadraticTo(ox + s * 0.38f, oy + s * 0.56f, ox + s * 0.41f, oy + s * 0.42f)
        lineTo(ox + s * 0.59f, oy + s * 0.42f)
        quadraticTo(ox + s * 0.62f, oy + s * 0.56f, ox + s * 0.70f, oy + s * 0.78f)
        close()
    }
    drawPath(body, brush = fill)
    drawPath(body, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))

    drawRoundRect(
        brush = fill,
        topLeft = Offset(ox + s * 0.36f, oy + s * 0.37f),
        size = Size(s * 0.28f, s * 0.07f),
        cornerRadius = CornerRadius(s * 0.035f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(ox + s * 0.36f, oy + s * 0.37f),
        size = Size(s * 0.28f, s * 0.07f),
        cornerRadius = CornerRadius(s * 0.035f),
        style = Stroke(sw)
    )

    val headRadius = if (silhouette == PieceSilhouette.FUTURISTIC) s * 0.135f else s * 0.145f
    drawCircle(brush = fill, radius = headRadius, center = Offset(ox + s * 0.5f, oy + s * 0.24f))
    drawCircle(color = stroke, radius = headRadius, center = Offset(ox + s * 0.5f, oy + s * 0.24f), style = Stroke(sw))

    if (silhouette == PieceSilhouette.FUTURISTIC) {
        drawCircle(color = detail, radius = s * 0.042f, center = Offset(ox + s * 0.5f, oy + s * 0.24f))
    }

    drawBase(ox, oy, s, 0.54f, fill, stroke, detail, sw, is3D, silhouette)
}

private fun DrawScope.drawRook(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    val path = Path().apply {
        moveTo(ox + s * 0.27f, oy + s * 0.78f)
        lineTo(ox + s * 0.33f, oy + s * 0.36f)
        lineTo(ox + s * 0.26f, oy + s * 0.29f)
        lineTo(ox + s * 0.26f, oy + s * 0.13f)
        lineTo(ox + s * 0.35f, oy + s * 0.13f)
        lineTo(ox + s * 0.35f, oy + s * 0.21f)
        lineTo(ox + s * 0.44f, oy + s * 0.21f)
        lineTo(ox + s * 0.44f, oy + s * 0.13f)
        lineTo(ox + s * 0.56f, oy + s * 0.13f)
        lineTo(ox + s * 0.56f, oy + s * 0.21f)
        lineTo(ox + s * 0.65f, oy + s * 0.21f)
        lineTo(ox + s * 0.65f, oy + s * 0.13f)
        lineTo(ox + s * 0.74f, oy + s * 0.13f)
        lineTo(ox + s * 0.74f, oy + s * 0.29f)
        lineTo(ox + s * 0.67f, oy + s * 0.36f)
        lineTo(ox + s * 0.73f, oy + s * 0.78f)
        close()
    }
    drawPath(path, brush = fill)
    drawPath(path, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))
    drawLine(
        color = detail,
        start = Offset(ox + s * 0.33f, oy + s * 0.36f),
        end = Offset(ox + s * 0.67f, oy + s * 0.36f),
        strokeWidth = sw * 0.9f
    )
    if (silhouette == PieceSilhouette.ROYAL || is3D) {
        drawLine(
            color = detail.copy(alpha = 0.7f),
            start = Offset(ox + s * 0.44f, oy + s * 0.44f),
            end = Offset(ox + s * 0.44f, oy + s * 0.70f),
            strokeWidth = sw * 0.65f
        )
        drawLine(
            color = detail.copy(alpha = 0.7f),
            start = Offset(ox + s * 0.56f, oy + s * 0.44f),
            end = Offset(ox + s * 0.56f, oy + s * 0.70f),
            strokeWidth = sw * 0.65f
        )
    }
    drawBase(ox, oy, s, 0.62f, fill, stroke, detail, sw, is3D, silhouette)
}

private fun DrawScope.drawKnight(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    val path = Path().apply {
        moveTo(ox + s * 0.26f, oy + s * 0.78f)
        quadraticTo(ox + s * 0.27f, oy + s * 0.45f, ox + s * 0.44f, oy + s * 0.22f)
        lineTo(ox + s * 0.43f, oy + s * 0.11f)
        lineTo(ox + s * 0.54f, oy + s * 0.18f)
        quadraticTo(ox + s * 0.72f, oy + s * 0.20f, ox + s * 0.78f, oy + s * 0.39f)
        quadraticTo(ox + s * 0.75f, oy + s * 0.48f, ox + s * 0.63f, oy + s * 0.47f)
        lineTo(ox + s * 0.55f, oy + s * 0.42f)
        quadraticTo(ox + s * 0.67f, oy + s * 0.56f, ox + s * 0.72f, oy + s * 0.78f)
        close()
    }
    drawPath(path, brush = fill)
    drawPath(path, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))
    drawCircle(color = detail, radius = s * 0.032f, center = Offset(ox + s * 0.57f, oy + s * 0.29f))
    drawBase(ox, oy, s, 0.62f, fill, stroke, detail, sw, is3D, silhouette)
}

private fun DrawScope.drawBishop(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    val path = Path().apply {
        moveTo(ox + s * 0.27f, oy + s * 0.78f)
        quadraticTo(ox + s * 0.34f, oy + s * 0.56f, ox + s * 0.35f, oy + s * 0.40f)
        quadraticTo(ox + s * 0.33f, oy + s * 0.24f, ox + s * 0.50f, oy + s * 0.15f)
        quadraticTo(ox + s * 0.67f, oy + s * 0.24f, ox + s * 0.65f, oy + s * 0.40f)
        quadraticTo(ox + s * 0.66f, oy + s * 0.56f, ox + s * 0.73f, oy + s * 0.78f)
        close()
    }
    drawPath(path, brush = fill)
    drawPath(path, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))

    drawCircle(brush = fill, radius = s * 0.055f, center = Offset(ox + s * 0.50f, oy + s * 0.11f))
    drawCircle(color = stroke, radius = s * 0.055f, center = Offset(ox + s * 0.50f, oy + s * 0.11f), style = Stroke(sw))

    drawLine(
        color = detail,
        start = Offset(ox + s * 0.43f, oy + s * 0.29f),
        end = Offset(ox + s * 0.56f, oy + s * 0.41f),
        strokeWidth = sw * 1.15f,
        cap = StrokeCap.Round
    )
    drawBase(ox, oy, s, 0.60f, fill, stroke, detail, sw, is3D, silhouette)
}

private fun DrawScope.drawQueen(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    val crown = Path().apply {
        moveTo(ox + s * 0.26f, oy + s * 0.78f)
        lineTo(ox + s * 0.18f, oy + s * 0.27f)
        lineTo(ox + s * 0.35f, oy + s * 0.46f)
        lineTo(ox + s * 0.38f, oy + s * 0.20f)
        lineTo(ox + s * 0.50f, oy + s * 0.44f)
        lineTo(ox + s * 0.62f, oy + s * 0.20f)
        lineTo(ox + s * 0.65f, oy + s * 0.46f)
        lineTo(ox + s * 0.82f, oy + s * 0.27f)
        lineTo(ox + s * 0.74f, oy + s * 0.78f)
        close()
    }
    drawPath(crown, brush = fill)
    drawPath(crown, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))

    val tips = listOf(
        Offset(ox + s * 0.17f, oy + s * 0.24f),
        Offset(ox + s * 0.37f, oy + s * 0.17f),
        Offset(ox + s * 0.63f, oy + s * 0.17f),
        Offset(ox + s * 0.83f, oy + s * 0.24f),
        Offset(ox + s * 0.50f, oy + s * 0.14f)
    )
    for (pt in tips) {
        drawCircle(color = detail, radius = s * 0.042f, center = pt)
        drawCircle(color = stroke, radius = s * 0.042f, center = pt, style = Stroke(sw * 0.7f))
    }
    drawBase(ox, oy, s, 0.64f, fill, stroke, detail, sw, is3D, silhouette)
}

private fun DrawScope.drawKing(
    ox: Float, oy: Float, s: Float,
    fill: Brush, stroke: Color, detail: Color, sw: Float, is3D: Boolean, silhouette: PieceSilhouette
) {
    drawLine(
        color = detail,
        start = Offset(ox + s * 0.50f, oy + s * 0.06f),
        end = Offset(ox + s * 0.50f, oy + s * 0.24f),
        strokeWidth = sw * 1.6f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = detail,
        start = Offset(ox + s * 0.42f, oy + s * 0.13f),
        end = Offset(ox + s * 0.58f, oy + s * 0.13f),
        strokeWidth = sw * 1.6f,
        cap = StrokeCap.Round
    )

    val path = Path().apply {
        moveTo(ox + s * 0.26f, oy + s * 0.78f)
        lineTo(ox + s * 0.23f, oy + s * 0.37f)
        quadraticTo(ox + s * 0.24f, oy + s * 0.23f, ox + s * 0.41f, oy + s * 0.25f)
        lineTo(ox + s * 0.50f, oy + s * 0.22f)
        lineTo(ox + s * 0.59f, oy + s * 0.25f)
        quadraticTo(ox + s * 0.76f, oy + s * 0.23f, ox + s * 0.77f, oy + s * 0.37f)
        lineTo(ox + s * 0.74f, oy + s * 0.78f)
        close()
    }
    drawPath(path, brush = fill)
    drawPath(path, color = stroke, style = Stroke(sw, join = StrokeJoin.Round))

    drawLine(
        color = detail,
        start = Offset(ox + s * 0.30f, oy + s * 0.62f),
        end = Offset(ox + s * 0.70f, oy + s * 0.62f),
        strokeWidth = sw
    )
    drawBase(ox, oy, s, 0.64f, fill, stroke, detail, sw, is3D, silhouette)
}
