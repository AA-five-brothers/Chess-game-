package com.example.chess.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.data.local.ChessContentCatalog
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.SavedMatchEntity
import com.example.chess.data.local.SeasonalRewardTier
import com.example.chess.data.local.UserPreferences
import com.example.chess.engine.ChessColor
import com.example.chess.engine.Piece
import com.example.chess.engine.PieceType
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.ChessStrings
import com.example.chess.ui.components.ChessPieceIcon
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BoardBackgroundTheme
import com.example.ui.theme.BoardBackgrounds
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.ClockStyle
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.PlayerAvatar
import com.example.ui.theme.PlayerAvatars
import com.example.ui.theme.ProfileFrame
import com.example.ui.theme.ProfileFrames
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoundPack
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    strings: ChessStrings,
    language: AppLanguage,
    stats: LocalStatsEntity,
    solvedPuzzlesCount: Int,
    completedLessonsCount: Int,
    onUpdatePlayerName: (String) -> Unit,
    onClaimSeasonTier: (SeasonalRewardTier) -> Boolean = { false },
    onOpenHistory: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    var nameEdit by remember(stats.playerName) { mutableStateOf(stats.playerName) }
    val unlockedAch = remember(stats.unlockedAchievements) {
        stats.unlockedAchievements.split(",").filter { it.isNotBlank() }.toSet()
    }
    val claimedTiers = remember(stats.claimedSeasonTiers) {
        stats.claimedSeasonTiers.split(",").filter { it.isNotBlank() }.toSet()
    }
    val avatar = remember(stats.selectedAvatarId) { PlayerAvatars.byId(stats.selectedAvatarId) }
    val frame = remember(stats.selectedFrameId) { ProfileFrames.byId(stats.selectedFrameId) }
    val levelProgress = (stats.xp % 250) / 250f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("profile_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(avatar.bgTop, avatar.bgBottom)))
                                    .border(3.dp, Brush.linearGradient(listOf(frame.primary, frame.secondary)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(avatar.glyph, style = MaterialTheme.typography.headlineSmall)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(stats.playerName, style = MaterialTheme.typography.headlineSmall, color = RoyalGold)
                                Text(
                                    "Lv.${stats.playerLevel} • ${stats.xp} ${strings.xpLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldAccent
                                )
                                Text(strings.developerCredit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = RoyalGold.copy(alpha = 0.2f)) {
                            Text(
                                "${stats.coins} ${strings.coinsLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            color = RoyalGold,
                            trackColor = RoyalGold.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "${stats.xp % 250} / 250 XP to Level ${stats.playerLevel + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = nameEdit,
                            onValueChange = { nameEdit = it },
                            label = { Text("Player Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { onUpdatePlayerName(nameEdit) }) { Text("Save") }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatBadge(strings.eloLabel, "${stats.eloRating}", RoyalGold)
                        StatBadge("Puzzle", "${stats.puzzleRating}", Color(0xFF60A5FA))
                        StatBadge(strings.winsLabel, "${stats.wins}", EmeraldAccent)
                        StatBadge(strings.lossesLabel, "${stats.losses}", CrimsonCheck)
                        StatBadge(strings.drawsLabel, "${stats.draws}", Color(0xFFA78BFA))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onOpenHistory,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f).testTag("profile_history_button")
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.matchHistory, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onOpenThemes,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f).testTag("profile_themes_button")
                            ) {
                                Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.themeStore, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenSettings,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_settings_button")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.settings, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isHi) "सीज़न इनाम ट्रैक (${stats.seasonXp} Season XP)" else "Seasonal Rewards Track (${stats.seasonXp} Season XP)",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalGold
            )
        }

        items(ChessContentCatalog.SEASON_REWARDS, key = { "season_${it.tier}" }) { tier ->
            val isClaimed = tier.tier.toString() in claimedTiers
            val canClaim = !isClaimed && stats.seasonXp >= tier.requiredSeasonXp
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isClaimed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = if (canClaim) BorderStroke(1.5.dp, EmeraldAccent) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (isClaimed || canClaim) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(if (isHi) tier.titleHi else tier.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${if (isHi) tier.unlockRewardLabelHi else tier.unlockRewardLabelEn} • ${tier.requiredSeasonXp} Season XP",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    when {
                        isClaimed -> Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = EmeraldAccent)
                        canClaim -> Button(
                            onClick = { onClaimSeasonTier(tier) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep)
                        ) { Text(if (isHi) "लें" else "Claim") }
                        else -> Text("${stats.seasonXp}/${tier.requiredSeasonXp}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Text(
                "Trophies & Achievements (${unlockedAch.size}/${ChessContentCatalog.ACHIEVEMENTS.size}) • Puzzles: $solvedPuzzlesCount • Lessons: $completedLessonsCount",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(ChessContentCatalog.ACHIEVEMENTS, key = { it.id }) { ach ->
            val earned = ach.id in unlockedAch
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (earned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = if (earned) BorderStroke(1.dp, RoyalGold) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            if (earned) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (earned) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(if (isHi) ach.titleHi else ach.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(if (isHi) ach.descHi else ach.descEn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("+${ach.rewardCoins}", style = MaterialTheme.typography.labelLarge, color = RoyalGold)
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MatchHistoryScreen(
    strings: ChessStrings,
    matches: List<SavedMatchEntity>,
    onOpenOrReplayMatch: (SavedMatchEntity) -> Unit,
    onDeleteMatch: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("match_history_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("history_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(strings.matchHistory, style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
        }
        Spacer(Modifier.height(10.dp))
        if (matches.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No saved matches yet. Start a game to record move history & replay!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matches, key = { it.id }) { match ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().clickable { onOpenOrReplayMatch(match) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${match.whiteName} vs ${match.blackName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${match.mode} • ${match.timeControlLabel} • ${match.moveCount} moves • Result: ${match.result}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onOpenOrReplayMatch(match) }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Replay", tint = RoyalGold)
                                }
                                IconButton(onClick = { onDeleteMatch(match.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonCheck)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeStoreScreen(
    strings: ChessStrings,
    language: AppLanguage,
    prefs: UserPreferences,
    stats: LocalStatsEntity,
    onSelectOrUnlockBoard: (BoardThemeColors) -> Boolean,
    onSelectOrUnlockPiece: (PieceStyle) -> Boolean,
    onSelectOrUnlockBackground: (BoardBackgroundTheme) -> Boolean = { false },
    onSelectOrUnlockAvatar: (PlayerAvatar) -> Boolean = { false },
    onSelectOrUnlockFrame: (ProfileFrame) -> Boolean = { false },
    onBack: () -> Unit = {}
) {
    val isHi = language == AppLanguage.HINDI
    var tabIdx by remember { mutableIntStateOf(0) } // 0=Boards, 1=Pieces, 2=Backgrounds, 3=Avatars, 4=Frames

    val unlockedBoards = remember(stats.unlockedBoardThemes) { stats.unlockedBoardThemes.split(",").filter { it.isNotBlank() }.toSet() }
    val unlockedPieces = remember(stats.unlockedPieceStyles) { stats.unlockedPieceStyles.split(",").filter { it.isNotBlank() }.toSet() }
    val unlockedBgs = remember(stats.unlockedBackgrounds) { stats.unlockedBackgrounds.split(",").filter { it.isNotBlank() }.toSet() }
    val unlockedAvatars = remember(stats.unlockedAvatars) { stats.unlockedAvatars.split(",").filter { it.isNotBlank() }.toSet() }
    val unlockedFrames = remember(stats.unlockedFrames) { stats.unlockedFrames.split(",").filter { it.isNotBlank() }.toSet() }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("theme_store_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(strings.themeStore, style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
                    Text(strings.proClubDesc, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
            }
            Surface(shape = RoundedCornerShape(12.dp), color = RoyalGold.copy(alpha = 0.2f)) {
                Text("${stats.coins} ${strings.coinsLabel}", color = RoyalGold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(10.dp))
            }
        }

        if (statusBanner != null) {
            Text(statusBanner!!, color = CrimsonCheck, style = MaterialTheme.typography.bodyMedium)
        }

        ScrollableTabRow(selectedTabIndex = tabIdx, edgePadding = 0.dp) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("Boards (${BoardThemes.ALL.size})") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("Pieces (${PieceStyle.entries.size})") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("Backgrounds (${BoardBackgrounds.ALL.size})") })
            Tab(selected = tabIdx == 3, onClick = { tabIdx = 3 }, text = { Text("Avatars (${PlayerAvatars.ALL.size})") })
            Tab(selected = tabIdx == 4, onClick = { tabIdx = 4 }, text = { Text("Frames (${ProfileFrames.ALL.size})") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            when (tabIdx) {
                0 -> items(BoardThemes.ALL, key = { it.id }) { theme ->
                    val unlocked = theme.id in unlockedBoards
                    val active = prefs.boardThemeId == theme.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, RoyalGold) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            statusBanner = if (!onSelectOrUnlockBoard(theme)) "Need ${theme.priceCoins} coins to unlock!" else null
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))) {
                                    Box(Modifier.weight(1f).height(42.dp).background(theme.lightSquare))
                                    Box(Modifier.weight(1f).height(42.dp).background(theme.darkSquare))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(if (isHi) theme.nameHi else theme.nameEn, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${theme.surfaceStyle.name} • " + if (unlocked) (if (active) "Equipped" else "Unlocked") else "${theme.priceCoins} Coins",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = EmeraldAccent)
                        }
                    }
                }

                1 -> items(PieceStyle.entries, key = { it.id }) { style ->
                    val unlocked = style.id in unlockedPieces
                    val active = prefs.pieceStyleId == style.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, RoyalGold) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            statusBanner = if (!onSelectOrUnlockPiece(style)) "Need ${style.priceCoins} coins to unlock!" else null
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ChessPieceIcon(
                                    piece = Piece(PieceType.KING, ChessColor.WHITE),
                                    style = style,
                                    is3D = true,
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(if (isHi) style.nameHi else style.nameEn, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${style.silhouette.name} • " + if (unlocked) (if (active) "Equipped" else "Unlocked") else "${style.priceCoins} Coins",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = EmeraldAccent)
                        }
                    }
                }

                2 -> items(BoardBackgrounds.ALL, key = { it.id }) { bg ->
                    val unlocked = bg.id in unlockedBgs
                    val active = prefs.boardBackgroundId == bg.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, RoyalGold) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            statusBanner = if (!onSelectOrUnlockBackground(bg)) "Need ${bg.priceCoins} coins to unlock!" else null
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Brush.verticalGradient(listOf(bg.topColor, bg.bottomColor)))
                                        .border(1.dp, bg.accentGlow, RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(if (isHi) bg.nameHi else bg.nameEn, style = MaterialTheme.typography.titleMedium)
                                    Text(if (unlocked) (if (active) "Equipped" else "Unlocked") else "${bg.priceCoins} Coins", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = EmeraldAccent)
                        }
                    }
                }

                3 -> items(PlayerAvatars.ALL, key = { it.id }) { av ->
                    val unlocked = av.id in unlockedAvatars
                    val active = stats.selectedAvatarId == av.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, RoyalGold) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            statusBanner = if (!onSelectOrUnlockAvatar(av)) "Need ${av.priceCoins} coins to unlock!" else null
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(av.bgTop, av.bgBottom))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av.glyph, style = MaterialTheme.typography.titleLarge)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(if (isHi) av.nameHi else av.nameEn, style = MaterialTheme.typography.titleMedium)
                                    Text(if (unlocked) (if (active) "Equipped" else "Unlocked") else "${av.priceCoins} Coins", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = EmeraldAccent)
                        }
                    }
                }

                4 -> items(ProfileFrames.ALL, key = { it.id }) { fr ->
                    val unlocked = fr.id in unlockedFrames
                    val active = stats.selectedFrameId == fr.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (active) BorderStroke(1.5.dp, RoyalGold) else null,
                        modifier = Modifier.fillMaxWidth().clickable {
                            statusBanner = if (!onSelectOrUnlockFrame(fr)) "Need ${fr.priceCoins} coins to unlock!" else null
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .border(4.dp, Brush.linearGradient(listOf(fr.primary, fr.secondary)), CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(if (isHi) fr.nameHi else fr.nameEn, style = MaterialTheme.typography.titleMedium)
                                    Text(if (unlocked) (if (active) "Equipped" else "Unlocked") else "${fr.priceCoins} Coins", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (active) Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = EmeraldAccent)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: ChessStrings,
    prefs: UserPreferences,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onMusicChange: (Boolean) -> Unit = {},
    onMusicTrackChange: (MusicTrack) -> Unit = {},
    onMusicVolumeChange: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {},
    onHapticsChange: (Boolean) -> Unit,
    onLegalMovesChange: (Boolean) -> Unit,
    onLastMoveChange: (Boolean) -> Unit = {},
    onCoordinatesChange: (Boolean) -> Unit,
    onIs3DBoardChange: (Boolean) -> Unit = {},
    onCameraAngleChange: (BoardCameraAngle) -> Unit = {},
    onDynamicLightingChange: (Boolean) -> Unit = {},
    onLeftHandedChange: (Boolean) -> Unit = {},
    onAutoFlip2PChange: (Boolean) -> Unit = {},
    onClockStyleChange: (ClockStyle) -> Unit = {},
    onSoundPackChange: (SoundPack) -> Unit = {},
    onVoiceCoachChange: (Boolean) -> Unit = {},
    onPracticeCoachChange: (Boolean) -> Unit = {},
    onRegionChange: (String) -> Unit = {},
    onClearLocalData: () -> Unit,
    onBack: () -> Unit = {}
) {
    val isHi = prefs.language == AppLanguage.HINDI
    var clearedBanner by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(strings.settings, style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
                    Text("${strings.appTitle} • ${strings.developerCredit}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.displayLabel) },
                                modifier = Modifier.testTag("lang_${lang.code}")
                            )
                        }
                    }

                    Text(strings.darkMode, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    Text(strings.regionLabel, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("IN", "US", "EU", "AS", "GL").forEach { region ->
                            FilterChip(
                                selected = prefs.playerRegion == region,
                                onClick = { onRegionChange(region) },
                                label = { Text(region) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("3D Camera Angle", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BoardCameraAngle.entries.forEach { angle ->
                            FilterChip(
                                selected = prefs.cameraAngle == angle,
                                onClick = { onCameraAngleChange(angle) },
                                label = { Text(if (isHi) angle.labelHi else angle.labelEn) }
                            )
                        }
                    }

                    Text(strings.clockStyleLabel, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockStyle.entries.forEach { cs ->
                            FilterChip(
                                selected = prefs.clockStyle == cs,
                                onClick = { onClockStyleChange(cs) },
                                label = { Text(if (isHi) cs.labelHi else cs.labelEn) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = RoyalGold)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.backgroundMusicLabel} & ${strings.soundEffects}", style = MaterialTheme.typography.titleMedium)
                    }
                    SettingToggleRow(
                        label = strings.backgroundMusicLabel,
                        checked = prefs.musicEnabled,
                        onChange = onMusicChange,
                        testTag = "settings_music_switch"
                    )
                    if (prefs.musicEnabled) {
                        Text(strings.musicTrackLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MusicTrack.entries.forEach { track ->
                                FilterChip(
                                    selected = prefs.musicTrack == track,
                                    onClick = { onMusicTrackChange(track) },
                                    label = { Text(if (isHi) track.labelHi else track.labelEn) },
                                    modifier = Modifier.testTag("music_track_${track.id}")
                                )
                            }
                        }
                        Text(
                            text = "${strings.musicVolumeLabel}: ${(prefs.musicVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = prefs.musicVolume,
                            onValueChange = onMusicVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("music_volume_slider")
                        )
                    }

                    SettingToggleRow(
                        label = strings.soundEffects,
                        checked = prefs.soundEnabled,
                        onChange = onSoundChange,
                        testTag = "settings_sound_switch"
                    )
                    if (prefs.soundEnabled) {
                        Text(strings.soundPackLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SoundPack.entries.forEach { sp ->
                                FilterChip(
                                    selected = prefs.soundPack == sp,
                                    onClick = { onSoundPackChange(sp) },
                                    label = { Text(if (isHi) sp.labelHi else sp.labelEn) }
                                )
                            }
                        }
                        Text(
                            text = "${strings.sfxVolumeLabel}: ${(prefs.sfxVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = prefs.sfxVolume,
                            onValueChange = onSfxVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("sfx_volume_slider")
                        )
                    }
                    SettingToggleRow(strings.haptics, prefs.hapticsEnabled, onHapticsChange)
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SettingToggleRow(strings.board3DMode, prefs.is3DBoard, onIs3DBoardChange)
                    SettingToggleRow(strings.dynamicLighting, prefs.dynamicLighting, onDynamicLightingChange)
                    SettingToggleRow(strings.legalMoveDots, prefs.showLegalMoves, onLegalMovesChange)
                    SettingToggleRow(strings.lastMoveHighlight, prefs.showLastMove, onLastMoveChange)
                    SettingToggleRow(strings.boardCoordinates, prefs.showCoordinates, onCoordinatesChange)
                    SettingToggleRow(strings.leftHandedControls, prefs.leftHandedControls, onLeftHandedChange)
                    SettingToggleRow(strings.autoFlip2P, prefs.autoFlipLocal2P, onAutoFlip2PChange)
                    SettingToggleRow(strings.practiceCoachLabel, prefs.practiceCoachMode, onPracticeCoachChange)
                    SettingToggleRow(strings.voiceCoachLabel, prefs.voiceCoachEnabled, onVoiceCoachChange)
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = RoyalGold)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.privacyTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(strings.privacySummary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("reset_old_data_button")
                    ) {
                        Text(strings.resetOldDataLabel, color = CrimsonCheck)
                    }
                    if (clearedBanner) {
                        Text(strings.resetOldDataDone, color = EmeraldAccent, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.resetOldDataConfirmTitle) },
            text = { Text(strings.resetOldDataConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearLocalData()
                        clearedBanner = true
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonCheck),
                    modifier = Modifier.testTag("confirm_reset_old_data_button")
                ) {
                    Text(if (isHi) "हटाएँ" else "Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(if (isHi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
