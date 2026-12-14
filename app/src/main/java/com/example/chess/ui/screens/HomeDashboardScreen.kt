package com.example.chess.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.SavedMatchEntity
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.ChessStrings
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.PlayerAvatars
import com.example.ui.theme.ProfileFrames
import com.example.ui.theme.RoyalGold

private data class HomeModeTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeDashboardScreen(
    strings: ChessStrings,
    language: AppLanguage,
    stats: LocalStatsEntity,
    ongoingMatch: SavedMatchEntity?,
    onToggleLanguage: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onResumeMatch: (SavedMatchEntity) -> Unit,
    onPlayVsAi: () -> Unit,
    onPassAndPlay: () -> Unit,
    onOpenOnline: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    musicEnabled: Boolean = true,
    onToggleMusic: () -> Unit = {}
) {
    val today = System.currentTimeMillis() / 86_400_000L
    val dailyAvailable = stats.lastDailyClaimEpochDay < today

    val tiles = listOf(
        HomeModeTile("tile_ai", strings.playVsAi, strings.playVsAiDesc, Icons.Default.SmartToy, RoyalGold, onPlayVsAi),
        HomeModeTile("tile_local", strings.passAndPlay, strings.passAndPlayDesc, Icons.Default.Groups, Color(0xFF60A5FA), onPassAndPlay),
        HomeModeTile("tile_online", strings.onlineMultiplayer, strings.onlineMultiplayerDesc, Icons.Default.Public, EmeraldAccent, onOpenOnline),
        HomeModeTile("tile_puzzles", strings.dailyPuzzles, strings.dailyPuzzlesDesc, Icons.Default.Extension, Color(0xFFF59E0B), onOpenPuzzles),
        HomeModeTile("tile_learn", strings.learnChess, strings.learnChessDesc, Icons.Default.School, Color(0xFFA78BFA), onOpenLearn),
        HomeModeTile("tile_tournaments", strings.tournaments, strings.tournamentsDesc, Icons.Default.EmojiEvents, Color(0xFFFB7185), onOpenTournaments),
        HomeModeTile("tile_history", strings.matchHistory, "${stats.wins}W • ${stats.losses}L • ${stats.draws}D", Icons.Default.History, Color(0xFF38BDF8), onOpenHistory),
        HomeModeTile("tile_themes", strings.themeStore, strings.proClubTitle, Icons.Default.Palette, RoyalGold, onOpenThemes)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("home_dashboard")
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Hero & Resume Column
                LazyColumn(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        HomeHeaderRow(strings, language, stats, musicEnabled, onToggleLanguage, onToggleMusic, onOpenSettings)
                    }
                    item {
                        HeroBannerCard(strings, stats, dailyAvailable, onClaimDailyReward, onPlayVsAi)
                    }
                    if (ongoingMatch != null) {
                        item {
                            ResumeMatchCard(strings, ongoingMatch) { onResumeMatch(ongoingMatch) }
                        }
                    }
                }

                // Right Mode Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(tiles, key = { it.id }) { tile ->
                        ModeActionCard(tile, compact = true)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                item {
                    HomeHeaderRow(strings, language, stats, musicEnabled, onToggleLanguage, onToggleMusic, onOpenSettings)
                }
                item {
                    HeroBannerCard(strings, stats, dailyAvailable, onClaimDailyReward, onPlayVsAi)
                }
                if (ongoingMatch != null) {
                    item {
                        ResumeMatchCard(strings, ongoingMatch) { onResumeMatch(ongoingMatch) }
                    }
                }
                items(tiles.size) { index ->
                    if (index % 2 == 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                ModeActionCard(tiles[index], compact = false)
                            }
                            if (index + 1 < tiles.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ModeActionCard(tiles[index + 1], compact = false)
                                }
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
private fun HomeHeaderRow(
    strings: ChessStrings,
    language: AppLanguage,
    stats: LocalStatsEntity,
    musicEnabled: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val avatar = remember(stats.selectedAvatarId) { PlayerAvatars.byId(stats.selectedAvatarId) }
        val frame = remember(stats.selectedFrameId) { ProfileFrames.byId(stats.selectedFrameId) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(avatar.bgTop, avatar.bgBottom)))
                    .border(2.5.dp, Brush.linearGradient(listOf(frame.primary, frame.secondary)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(avatar.glyph, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lv.${stats.playerLevel} • ${strings.eloLabel} ${stats.eloRating} • ${stats.coins} ${strings.coinsLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .clickable { onToggleLanguage() }
                    .testTag("home_language_toggle")
            ) {
                Text(
                    text = if (language == AppLanguage.ENGLISH) "EN / हिं" else "हिं / EN",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            IconButton(
                onClick = onToggleMusic,
                modifier = Modifier.testTag("home_music_toggle")
            ) {
                Icon(
                    imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    contentDescription = strings.backgroundMusicLabel,
                    tint = if (musicEnabled) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("home_settings_button")
            ) {
                Icon(Icons.Default.Settings, contentDescription = strings.settings)
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    strings: ChessStrings,
    stats: LocalStatsEntity,
    dailyAvailable: Boolean,
    onClaimDailyReward: () -> Unit,
    onQuickPlay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MidnightNavy),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.height(168.dp).fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = strings.subtitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MidnightNavyDeep.copy(alpha = 0.92f),
                                MidnightNavy.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = strings.subtitle.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalGold
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onQuickPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_quick_play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.startMatch, style = MaterialTheme.typography.labelLarge)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (dailyAvailable) EmeraldAccent else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clickable(enabled = dailyAvailable) { onClaimDailyReward() }
                            .testTag("daily_reward_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (dailyAvailable) strings.dailyRewardClaim else "${stats.loginStreak}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumeMatchCard(
    strings: ChessStrings,
    match: SavedMatchEntity,
    onResume: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onResume() }
            .testTag("resume_match_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.resumeGame,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${match.whiteName} vs ${match.blackName} • ${match.moveCount} moves (${match.timeControlLabel})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = strings.resumeGame,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun ModeActionCard(tile: HomeModeTile, compact: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 96.dp else 112.dp)
            .clickable { tile.onClick() }
            .testTag(tile.id)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tile.accent.copy(alpha = 0.18f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(tile.icon, contentDescription = null, tint = tile.accent, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Column {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
