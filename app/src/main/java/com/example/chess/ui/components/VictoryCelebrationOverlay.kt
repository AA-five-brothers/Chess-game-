package com.example.chess.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VictoryCelebrationOverlay(
    visible: Boolean,
    isVictory: Boolean,
    title: String,
    subtitle: String,
    xpEarned: Int,
    coinsEarned: Int,
    onViewReport: () -> Unit,
    onRematchOrNew: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val popScale = remember { Animatable(0.6f) }
    LaunchedEffect(visible) {
        popScale.snapTo(0.6f)
        popScale.animateTo(1f, animationSpec = tween(380))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "victory_confetti")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "trophy_pulse"
    )

    val confettiColors = remember {
        listOf(RoyalGold, RoyalGoldBright, EmeraldAccent, Color(0xFF54F0FF), Color(0xFFFF7A8A))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .testTag("victory_celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (isVictory) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Checkmate shockwave rings
                val center = Offset(size.width * 0.5f, size.height * 0.42f)
                val ringRadius = (phase * size.maxDimension * 0.55f)
                drawCircle(
                    color = RoyalGold.copy(alpha = (1f - phase) * 0.45f),
                    radius = ringRadius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
                )

                // Falling golden & emerald confetti ribbons
                for (i in 0 until 36) {
                    val xSeed = ((i * 73 + 19) % 100) / 100f
                    val yOffset = ((phase + i * 0.083f) % 1f) * size.height
                    val drift = sin((phase * 6.28f + i).toDouble()).toFloat() * 18.dp.toPx()
                    val cx = xSeed * size.width + drift
                    val c = confettiColors[i % confettiColors.size]
                    drawCircle(
                        color = c.copy(alpha = 0.9f),
                        radius = (4 + (i % 4)).dp.toPx(),
                        center = Offset(cx, yOffset)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .scale(popScale.value),
            shape = RoundedCornerShape(24.dp),
            color = MidnightNavyDeep,
            border = androidx.compose.foundation.BorderStroke(2.dp, if (isVictory) RoyalGold else Color.White.copy(alpha = 0.2f)),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(MidnightNavy, MidnightNavyDeep)
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(if (isVictory) pulse else 1f)
                        .background(
                            color = (if (isVictory) RoyalGold else Color(0xFF455A7A)).copy(alpha = 0.22f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = title,
                        tint = if (isVictory) RoyalGoldBright else Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(999.dp), color = RoyalGold.copy(alpha = 0.2f)) {
                        Text(
                            text = "+$xpEarned XP",
                            color = RoyalGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    if (coinsEarned > 0) {
                        Surface(shape = RoundedCornerShape(999.dp), color = EmeraldAccent.copy(alpha = 0.2f)) {
                            Text(
                                text = "+$coinsEarned Coins",
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onViewReport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("celebration_report_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep)
                ) {
                    Text("Post-Game Report & Analysis", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("celebration_dismiss_btn")
                    ) {
                        Text("Board", color = Color.White)
                    }
                    Button(
                        onClick = onRematchOrNew,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("celebration_rematch_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                    ) {
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
