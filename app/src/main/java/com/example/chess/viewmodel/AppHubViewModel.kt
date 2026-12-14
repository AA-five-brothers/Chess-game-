package com.example.chess.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.audio.BackgroundMusicManager
import com.example.chess.audio.SoundEffectsManager
import com.example.chess.audio.VoiceCoachSpeaker
import com.example.chess.data.local.ChessContentCatalog
import com.example.chess.data.local.ChessLesson
import com.example.chess.data.local.ChessLocalDao
import com.example.chess.data.local.ChessPuzzle
import com.example.chess.data.local.LessonCompletionEntity
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.PuzzleCompletionEntity
import com.example.chess.data.local.SavedMatchEntity
import com.example.chess.data.local.SeasonalRewardTier
import com.example.chess.data.local.SettingsDataStore
import com.example.chess.data.local.UserPreferences
import com.example.chess.localization.AppLanguage
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BoardBackgroundTheme
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.ClockStyle
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.PlayerAvatar
import com.example.ui.theme.ProfileFrame
import com.example.ui.theme.SoundPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class AppHubViewModel(
    private val dao: ChessLocalDao,
    private val prefs: SettingsDataStore,
    private val soundManager: SoundEffectsManager,
    private val musicManager: BackgroundMusicManager? = null,
    private val voiceCoach: VoiceCoachSpeaker? = null
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val localStats: StateFlow<LocalStatsEntity> = dao.observeStats()
        .map { it ?: LocalStatsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocalStatsEntity())

    val latestOngoingMatch: StateFlow<SavedMatchEntity?> = dao.observeLatestOngoingMatch()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allSavedMatches: StateFlow<List<SavedMatchEntity>> = dao.observeAllMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solvedPuzzleIds: StateFlow<Set<String>> = dao.observeSolvedPuzzles()
        .map { list -> list.map { it.puzzleId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val completedLessonIds: StateFlow<Set<String>> = dao.observeCompletedLessons()
        .map { list -> list.map { it.lessonId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.ensureCleanUpgradePreferences {
                dao.wipeAllDataClean()
            }
            val currentStats = dao.getStatsOnce()
            if (currentStats == null) {
                dao.upsertStats(LocalStatsEntity())
            }
        }
        viewModelScope.launch {
            prefs.preferencesFlow.collect { p ->
                soundManager.soundEnabled = p.soundEnabled
                soundManager.hapticsEnabled = p.hapticsEnabled
                soundManager.soundPack = p.soundPack
                soundManager.sfxVolume = p.sfxVolume
                musicManager?.updateSettings(
                    enabled = p.musicEnabled,
                    track = p.musicTrack,
                    volumeLevel = p.musicVolume
                )
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(language) }
        soundManager.playClick()
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
        soundManager.playClick()
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setMusicEnabled(enabled) }
        soundManager.playClick()
    }

    fun setMusicTrack(track: MusicTrack) {
        viewModelScope.launch { prefs.setMusicTrack(track) }
        soundManager.playClick()
    }

    fun setMusicVolume(volume: Float) {
        viewModelScope.launch { prefs.setMusicVolume(volume) }
    }

    fun setSfxVolume(volume: Float) {
        viewModelScope.launch { prefs.setSfxVolume(volume) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    }

    fun setShowLegalMoves(show: Boolean) {
        viewModelScope.launch { prefs.setShowLegalMoves(show) }
    }

    fun setShowLastMove(show: Boolean) {
        viewModelScope.launch { prefs.setShowLastMove(show) }
    }

    fun setShowCoordinates(show: Boolean) {
        viewModelScope.launch { prefs.setShowCoordinates(show) }
    }

    fun setIs3DBoard(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setIs3DBoard(enabled)
            if (enabled && userPreferences.value.cameraAngle == BoardCameraAngle.FLAT_2D) {
                prefs.setCameraAngle(BoardCameraAngle.TILT_3D)
            } else if (!enabled) {
                prefs.setCameraAngle(BoardCameraAngle.FLAT_2D)
            }
        }
        soundManager.playClick()
    }

    fun setCameraAngle(angle: BoardCameraAngle) {
        viewModelScope.launch {
            prefs.setCameraAngle(angle)
            prefs.setIs3DBoard(angle != BoardCameraAngle.FLAT_2D)
        }
        soundManager.playClick()
    }

    fun setDynamicLighting(enabled: Boolean) {
        viewModelScope.launch { prefs.setDynamicLighting(enabled) }
    }

    fun setLeftHandedControls(enabled: Boolean) {
        viewModelScope.launch { prefs.setLeftHandedControls(enabled) }
    }

    fun setAutoFlipLocal2P(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoFlipLocal2P(enabled) }
    }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch { prefs.setClockStyle(style) }
        soundManager.playClick()
    }

    fun setSoundPack(pack: SoundPack) {
        viewModelScope.launch { prefs.setSoundPack(pack) }
        soundManager.soundPack = pack
        soundManager.playMove()
    }

    fun setVoiceCoachEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setVoiceCoachEnabled(enabled) }
        if (!enabled) voiceCoach?.stop()
    }

    fun setPracticeCoachMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setPracticeCoachMode(enabled) }
    }

    fun setPlayerRegion(region: String) {
        viewModelScope.launch { prefs.setPlayerRegion(region) }
        soundManager.playClick()
    }

    fun speakCoachText(text: String) {
        voiceCoach?.speak(text, userPreferences.value.language)
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefs.setOnboardingCompleted(true) }
    }

    fun updatePlayerName(name: String) {
        val trimmed = name.trim().take(24)
        if (trimmed.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val stats = dao.getStatsOnce() ?: LocalStatsEntity()
            dao.upsertStats(stats.copy(playerName = trimmed))
        }
    }

    fun claimDailyReward(): Boolean {
        val today = System.currentTimeMillis() / 86_400_000L
        val current = localStats.value
        if (current.lastDailyClaimEpochDay >= today) return false
        viewModelScope.launch(Dispatchers.IO) {
            val stats = dao.getStatsOnce() ?: LocalStatsEntity()
            val streak = if (stats.lastDailyClaimEpochDay == today - 1L) stats.loginStreak + 1 else 1
            val streakBonus = if (streak >= 3) 25 else 0
            val achSet = stats.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
            var achBonus = 0
            if (streak >= 3 && achSet.add("ach_streak_3")) achBonus += 90
            val newXp = stats.xp + 40
            val newLevel = 1 + newXp / 250
            dao.upsertStats(
                stats.copy(
                    coins = stats.coins + 50 + streakBonus + achBonus,
                    xp = newXp,
                    playerLevel = newLevel,
                    seasonXp = stats.seasonXp + 40,
                    lastDailyClaimEpochDay = today,
                    loginStreak = streak,
                    unlockedAchievements = achSet.joinToString(",")
                )
            )
        }
        soundManager.playVictory()
        return true
    }

    fun selectOrUnlockBoardTheme(theme: BoardThemeColors): Boolean {
        val stats = localStats.value
        val unlocked = stats.unlockedBoardThemes.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (theme.id in unlocked) {
            viewModelScope.launch { prefs.setBoardTheme(theme.id) }
            soundManager.playClick()
            return true
        }
        if (stats.coins < theme.priceCoins) return false
        unlocked.add(theme.id)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            val achSet = fresh.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
            val totalUnlocked = unlocked.size + fresh.unlockedPieceStyles.split(",").count { it.isNotBlank() }
            var bonus = 0
            if (totalUnlocked >= 5 && achSet.add("ach_collector")) bonus += 120
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins - theme.priceCoins + bonus,
                    unlockedBoardThemes = unlocked.joinToString(","),
                    unlockedAchievements = achSet.joinToString(",")
                )
            )
            prefs.setBoardTheme(theme.id)
        }
        soundManager.playVictory()
        return true
    }

    fun selectOrUnlockPieceStyle(style: PieceStyle): Boolean {
        val stats = localStats.value
        val unlocked = stats.unlockedPieceStyles.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (style.id in unlocked) {
            viewModelScope.launch { prefs.setPieceStyle(style.id) }
            soundManager.playClick()
            return true
        }
        if (stats.coins < style.priceCoins) return false
        unlocked.add(style.id)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            val achSet = fresh.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
            val totalUnlocked = unlocked.size + fresh.unlockedBoardThemes.split(",").count { it.isNotBlank() }
            var bonus = 0
            if (totalUnlocked >= 5 && achSet.add("ach_collector")) bonus += 120
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins - style.priceCoins + bonus,
                    unlockedPieceStyles = unlocked.joinToString(","),
                    unlockedAchievements = achSet.joinToString(",")
                )
            )
            prefs.setPieceStyle(style.id)
        }
        soundManager.playVictory()
        return true
    }

    fun selectOrUnlockBackground(bg: BoardBackgroundTheme): Boolean {
        val stats = localStats.value
        val unlocked = stats.unlockedBackgrounds.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (bg.id in unlocked) {
            viewModelScope.launch { prefs.setBoardBackground(bg.id) }
            soundManager.playClick()
            return true
        }
        if (stats.coins < bg.priceCoins) return false
        unlocked.add(bg.id)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins - bg.priceCoins,
                    unlockedBackgrounds = unlocked.joinToString(",")
                )
            )
            prefs.setBoardBackground(bg.id)
        }
        soundManager.playVictory()
        return true
    }

    fun selectOrUnlockAvatar(avatar: PlayerAvatar): Boolean {
        val stats = localStats.value
        val unlocked = stats.unlockedAvatars.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (avatar.id in unlocked) {
            viewModelScope.launch(Dispatchers.IO) {
                val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
                dao.upsertStats(fresh.copy(selectedAvatarId = avatar.id))
            }
            soundManager.playClick()
            return true
        }
        if (stats.coins < avatar.priceCoins) return false
        unlocked.add(avatar.id)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins - avatar.priceCoins,
                    selectedAvatarId = avatar.id,
                    unlockedAvatars = unlocked.joinToString(",")
                )
            )
        }
        soundManager.playVictory()
        return true
    }

    fun selectOrUnlockFrame(frame: ProfileFrame): Boolean {
        val stats = localStats.value
        val unlocked = stats.unlockedFrames.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (frame.id in unlocked) {
            viewModelScope.launch(Dispatchers.IO) {
                val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
                dao.upsertStats(fresh.copy(selectedFrameId = frame.id))
            }
            soundManager.playClick()
            return true
        }
        if (stats.coins < frame.priceCoins) return false
        unlocked.add(frame.id)
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins - frame.priceCoins,
                    selectedFrameId = frame.id,
                    unlockedFrames = unlocked.joinToString(",")
                )
            )
        }
        soundManager.playVictory()
        return true
    }

    fun claimSeasonalTier(tier: SeasonalRewardTier): Boolean {
        val stats = localStats.value
        val claimed = stats.claimedSeasonTiers.split(",").filter { it.isNotBlank() }.toMutableSet()
        val key = tier.tier.toString()
        if (key in claimed || stats.seasonXp < tier.requiredSeasonXp) return false
        claimed.add(key)

        viewModelScope.launch(Dispatchers.IO) {
            val fresh = dao.getStatsOnce() ?: LocalStatsEntity()
            val boards = fresh.unlockedBoardThemes.split(",").filter { it.isNotBlank() }.toMutableSet()
            val pieces = fresh.unlockedPieceStyles.split(",").filter { it.isNotBlank() }.toMutableSet()
            val frames = fresh.unlockedFrames.split(",").filter { it.isNotBlank() }.toMutableSet()
            tier.unlockBoardThemeId?.let { boards.add(it) }
            tier.unlockPieceStyleId?.let { pieces.add(it) }
            tier.unlockFrameId?.let { frames.add(it) }
            dao.upsertStats(
                fresh.copy(
                    coins = fresh.coins + tier.rewardCoins,
                    claimedSeasonTiers = claimed.joinToString(","),
                    unlockedBoardThemes = boards.joinToString(","),
                    unlockedPieceStyles = pieces.joinToString(","),
                    unlockedFrames = frames.joinToString(",")
                )
            )
        }
        soundManager.playVictory()
        return true
    }

    fun recordPuzzleSolved(puzzle: ChessPuzzle) {
        viewModelScope.launch(Dispatchers.IO) {
            val alreadySolved = solvedPuzzleIds.value.contains(puzzle.id)
            dao.markPuzzleSolved(PuzzleCompletionEntity(puzzle.id, System.currentTimeMillis(), 1))
            if (!alreadySolved) {
                val stats = dao.getStatsOnce() ?: LocalStatsEntity()
                val achSet = stats.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
                var bonus = 0
                val totalSolved = solvedPuzzleIds.value.size + 1
                if (totalSolved >= 5 && achSet.add("ach_puzzle_5")) bonus += 100
                val newXp = stats.xp + 45
                dao.upsertStats(
                    stats.copy(
                        puzzleRating = (stats.puzzleRating + 18).coerceAtMost(3000),
                        coins = stats.coins + 20 + bonus,
                        xp = newXp,
                        playerLevel = 1 + newXp / 250,
                        seasonXp = stats.seasonXp + 45,
                        unlockedAchievements = achSet.joinToString(",")
                    )
                )
            }
        }
        soundManager.playVictory()
    }

    fun recordLessonCompleted(lesson: ChessLesson) {
        viewModelScope.launch(Dispatchers.IO) {
            val alreadyDone = completedLessonIds.value.contains(lesson.id)
            dao.markLessonCompleted(LessonCompletionEntity(lesson.id, System.currentTimeMillis()))
            if (!alreadyDone) {
                val stats = dao.getStatsOnce() ?: LocalStatsEntity()
                val achSet = stats.unlockedAchievements.split(",").filter { it.isNotBlank() }.toMutableSet()
                var bonus = 0
                val totalDone = completedLessonIds.value.size + 1
                if (totalDone >= 3 && achSet.add("ach_scholar")) bonus += 75
                val newXp = stats.xp + 35
                dao.upsertStats(
                    stats.copy(
                        coins = stats.coins + 15 + bonus,
                        xp = newXp,
                        playerLevel = 1 + newXp / 250,
                        seasonXp = stats.seasonXp + 35,
                        unlockedAchievements = achSet.joinToString(",")
                    )
                )
            }
        }
        soundManager.playVictory()
    }

    fun deleteSavedMatch(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMatch(id)
        }
    }

    fun clearAllLocalData(cacheDir: File? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.wipeAllDataClean()
            prefs.resetGamePreferences(userPreferences.value.language)
            runCatching {
                cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
            }
        }
        soundManager.playClick()
    }

    fun markCloudDataWipeDone() {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.clearPendingCloudDataWipe()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceCoach?.shutdown()
    }
}
