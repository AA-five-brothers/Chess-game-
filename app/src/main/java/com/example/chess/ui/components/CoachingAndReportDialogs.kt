package com.example.chess.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.engine.CoachingSnapshot
import com.example.chess.engine.GameAnalysisSummary
import com.example.chess.engine.MoveCoachNote
import com.example.chess.engine.MoveQuality
import com.example.chess.localization.AppLanguage
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.RoyalGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachCard(
    language: AppLanguage,
    practiceEnabled: Boolean,
    lastMoveNote: MoveCoachNote?,
    snapshot: CoachingSnapshot?,
    onTogglePractice: (Boolean) -> Unit,
    onShowBestMoveHint: () -> Unit,
    onSpeakTip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINDI
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_coach_card")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isHi) "AI शतरंज कोच" else "AI Chess Coach",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = RoyalGold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSpeakTip,
                        modifier = Modifier.size(36.dp).testTag("coach_speak_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isHi) "कोच सुनें" else "Voice Coach",
                            tint = RoyalGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isHi) "प्रैक्टिस" else "Practice",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Switch(
                        checked = practiceEnabled,
                        onCheckedChange = onTogglePractice,
                        modifier = Modifier.testTag("practice_coach_switch")
                    )
                }
            }

            if (lastMoveNote != null) {
                val (badgeLabel, badgeColor) = when (lastMoveNote.quality) {
                    MoveQuality.BEST -> (if (isHi) "सर्वोत्तम" else "BEST") to EmeraldAccent
                    MoveQuality.GOOD -> (if (isHi) "अच्छी" else "GOOD") to Color(0xFF60A5FA)
                    MoveQuality.INACCURACY -> (if (isHi) "अशुद्धि" else "INACCURACY") to Color(0xFFF59E0B)
                    MoveQuality.MISTAKE -> (if (isHi) "गलती" else "MISTAKE") to Color(0xFFF97316)
                    MoveQuality.BLUNDER -> (if (isHi) "बड़ी चूक" else "BLUNDER") to CrimsonCheck
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${lastMoveNote.san} • $badgeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                        Text(
                            text = if (isHi) lastMoveNote.explanationHi else lastMoveNote.explanationEn,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (practiceEnabled && snapshot != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (snapshot.bestMoveSan != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EmeraldAccent.copy(alpha = 0.18f),
                            onClick = onShowBestMoveHint,
                            modifier = Modifier.testTag("coach_best_move_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isHi) "सुझाव: ${snapshot.bestMoveSan}" else "Best: ${snapshot.bestMoveSan}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (snapshot.predictedReplySan != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF38DDF2).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (isHi) "अनुमान: ${snapshot.predictedReplySan}" else "Reply: ${snapshot.predictedReplySan}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF38DDF2),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (snapshot.mateInMoves != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RoyalGold.copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = if (isHi) "${snapshot.mateInMoves} चाल में मात!" else "Mate in ${snapshot.mateInMoves}!",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                val threats = if (isHi) snapshot.threatsHi else snapshot.threatsEn
                if (threats.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonCheck, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = threats.first(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonCheck
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isHi) snapshot.recommendedPlanHi else snapshot.recommendedPlanEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PostGameReportDialog(
    visible: Boolean,
    language: AppLanguage,
    summary: GameAnalysisSummary?,
    isAnalyzing: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val isHi = language == AppLanguage.HINDI

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Analytics, contentDescription = null, tint = RoyalGold)
                Spacer(Modifier.width(8.dp))
                Text(if (isHi) "मैच प्रदर्शन रिपोर्ट" else "Post-Game Performance Report")
            }
        },
        text = {
            if (isAnalyzing || summary == null) {
                Text(if (isHi) "चालों का गहन विश्लेषण हो रहा है..." else "Analyzing every move and phase accuracy...")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricBox(if (isHi) "सफ़ेद सटीकता" else "White Acc", "${summary.whiteAccuracy}%", EmeraldAccent)
                        MetricBox(if (isHi) "काला सटीकता" else "Black Acc", "${summary.blackAccuracy}%", RoyalGold)
                        MetricBox(if (isHi) "सर्वोत्तम" else "Best", "${summary.bestMovesCount}", Color(0xFF60A5FA))
                        MetricBox(if (isHi) "चूक" else "Blunders", "${summary.blundersCount}", CrimsonCheck)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${if (isHi) "ओपनिंग" else "Opening"}: ${summary.openingScore}%", style = MaterialTheme.typography.labelMedium)
                        Text("${if (isHi) "मिडिल" else "Tactics"}: ${summary.tacticalScore}%", style = MaterialTheme.typography.labelMedium)
                        Text("${if (isHi) "एंडगेम" else "Endgame"}: ${summary.endgameScore}%", style = MaterialTheme.typography.labelMedium)
                    }

                    val focusText = if (isHi) summary.trainingFocusHi else summary.trainingFocusEn
                    if (focusText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoyalGold.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = focusText,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isHi) "चाल-दर-चाल व्याख्या:" else "Move-by-Move Breakdown:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(summary.analyzedMoves, key = { it.ply }) { move ->
                            val qColor = when (move.quality) {
                                MoveQuality.BEST -> EmeraldAccent
                                MoveQuality.GOOD -> Color(0xFF60A5FA)
                                MoveQuality.INACCURACY -> Color(0xFFF59E0B)
                                MoveQuality.MISTAKE -> Color(0xFFF97316)
                                MoveQuality.BLUNDER -> CrimsonCheck
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${(move.ply + 1) / 2}${if (move.ply % 2 == 1) "." else "..."} ${move.san}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(move.quality.name, style = MaterialTheme.typography.labelSmall, color = qColor)
                                    }
                                    val exp = if (isHi) move.explanationHi else move.explanationEn
                                    if (exp.isNotBlank()) {
                                        Text(exp, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep)
            ) {
                Text(if (isHi) "बंद करें" else "Close")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
private fun MetricBox(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
