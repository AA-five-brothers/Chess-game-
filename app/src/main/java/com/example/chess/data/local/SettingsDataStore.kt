package com.example.chess.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.localization.AppLanguage
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.ClockStyle
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.SoundPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chess_preferences")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val boardThemeId: String = "walnut_ivory",
    val pieceStyleId: String = "royal_staunton",
    val boardBackgroundId: String = "royal_club",
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicTrack: MusicTrack = MusicTrack.ROYAL_CLASSICAL,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.85f,
    val hapticsEnabled: Boolean = true,
    val showLegalMoves: Boolean = true,
    val showLastMove: Boolean = true,
    val showCoordinates: Boolean = true,
    val is3DBoard: Boolean = false,
    val cameraAngle: BoardCameraAngle = BoardCameraAngle.FLAT_2D,
    val dynamicLighting: Boolean = true,
    val leftHandedControls: Boolean = false,
    val autoFlipLocal2P: Boolean = false,
    val clockStyle: ClockStyle = ClockStyle.CLASSIC_DIGITAL,
    val soundPack: SoundPack = SoundPack.CLASSIC_WOOD,
    val voiceCoachEnabled: Boolean = false,
    val practiceCoachMode: Boolean = true,
    val playerRegion: String = "IN",
    val onboardingCompleted: Boolean = false,
    val pendingCloudDataWipe: Boolean = false
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BOARD_THEME_ID = stringPreferencesKey("board_theme_id")
        val PIECE_STYLE_ID = stringPreferencesKey("piece_style_id")
        val BOARD_BACKGROUND_ID = stringPreferencesKey("board_background_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_TRACK_ID = stringPreferencesKey("music_track_id")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_LEGAL_MOVES = booleanPreferencesKey("show_legal_moves")
        val SHOW_LAST_MOVE = booleanPreferencesKey("show_last_move")
        val SHOW_COORDINATES = booleanPreferencesKey("show_coordinates")
        val IS_3D_BOARD = booleanPreferencesKey("is_3d_board")
        val CAMERA_ANGLE_ID = stringPreferencesKey("camera_angle_id")
        val DYNAMIC_LIGHTING = booleanPreferencesKey("dynamic_lighting")
        val LEFT_HANDED_CONTROLS = booleanPreferencesKey("left_handed_controls")
        val AUTO_FLIP_LOCAL_2P = booleanPreferencesKey("auto_flip_local_2p")
        val CLOCK_STYLE_ID = stringPreferencesKey("clock_style_id")
        val SOUND_PACK_ID = stringPreferencesKey("sound_pack_id")
        val VOICE_COACH_ENABLED = booleanPreferencesKey("voice_coach_enabled")
        val PRACTICE_COACH_MODE = booleanPreferencesKey("practice_coach_mode")
        val PLAYER_REGION = stringPreferencesKey("player_region")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CLEAN_DATA_EPOCH = intPreferencesKey("clean_data_epoch")
        val PENDING_CLOUD_DATA_WIPE = booleanPreferencesKey("pending_cloud_data_wipe")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            themeMode = runCatching { AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "DARK") }
                .getOrDefault(AppThemeMode.DARK),
            boardThemeId = prefs[Keys.BOARD_THEME_ID] ?: "walnut_ivory",
            pieceStyleId = prefs[Keys.PIECE_STYLE_ID] ?: "royal_staunton",
            boardBackgroundId = prefs[Keys.BOARD_BACKGROUND_ID] ?: "royal_club",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicTrack = MusicTrack.byId(prefs[Keys.MUSIC_TRACK_ID] ?: "royal_classical"),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            showLegalMoves = prefs[Keys.SHOW_LEGAL_MOVES] ?: true,
            showLastMove = prefs[Keys.SHOW_LAST_MOVE] ?: true,
            showCoordinates = prefs[Keys.SHOW_COORDINATES] ?: true,
            is3DBoard = prefs[Keys.IS_3D_BOARD] ?: false,
            cameraAngle = BoardCameraAngle.byId(prefs[Keys.CAMERA_ANGLE_ID] ?: "flat_2d"),
            dynamicLighting = prefs[Keys.DYNAMIC_LIGHTING] ?: true,
            leftHandedControls = prefs[Keys.LEFT_HANDED_CONTROLS] ?: false,
            autoFlipLocal2P = prefs[Keys.AUTO_FLIP_LOCAL_2P] ?: false,
            clockStyle = ClockStyle.byId(prefs[Keys.CLOCK_STYLE_ID] ?: "classic_digital"),
            soundPack = SoundPack.byId(prefs[Keys.SOUND_PACK_ID] ?: "classic_wood"),
            voiceCoachEnabled = prefs[Keys.VOICE_COACH_ENABLED] ?: false,
            practiceCoachMode = prefs[Keys.PRACTICE_COACH_MODE] ?: true,
            playerRegion = prefs[Keys.PLAYER_REGION] ?: "IN",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            pendingCloudDataWipe = prefs[Keys.PENDING_CLOUD_DATA_WIPE] ?: false
        )
    }

    suspend fun ensureCleanUpgradePreferences(onCleanNeeded: suspend () -> Unit) {
        var needsFullClean = false
        context.dataStore.edit { prefs ->
            val epoch = prefs[Keys.CLEAN_DATA_EPOCH] ?: 0
            if (epoch < CURRENT_CLEAN_DATA_EPOCH) {
                prefs.clear()
                prefs[Keys.ONBOARDING_COMPLETED] = true
                prefs[Keys.CLEAN_DATA_EPOCH] = CURRENT_CLEAN_DATA_EPOCH
                prefs[Keys.PENDING_CLOUD_DATA_WIPE] = true
                needsFullClean = true
            }
        }
        if (needsFullClean) {
            onCleanNeeded()
        }
    }

    suspend fun clearPendingCloudDataWipe() {
        context.dataStore.edit { it[Keys.PENDING_CLOUD_DATA_WIPE] = false }
    }

    suspend fun resetGamePreferences(preserveLanguage: AppLanguage? = null) {
        context.dataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.CLEAN_DATA_EPOCH] = CURRENT_CLEAN_DATA_EPOCH
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setBoardTheme(id: String) {
        context.dataStore.edit { it[Keys.BOARD_THEME_ID] = id }
    }

    suspend fun setPieceStyle(id: String) {
        context.dataStore.edit { it[Keys.PIECE_STYLE_ID] = id }
    }

    suspend fun setBoardBackground(id: String) {
        context.dataStore.edit { it[Keys.BOARD_BACKGROUND_ID] = id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setMusicTrack(track: MusicTrack) {
        context.dataStore.edit { it[Keys.MUSIC_TRACK_ID] = track.id }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.dataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setShowLegalMoves(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LEGAL_MOVES] = show }
    }

    suspend fun setShowLastMove(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LAST_MOVE] = show }
    }

    suspend fun setShowCoordinates(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_COORDINATES] = show }
    }

    suspend fun setIs3DBoard(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_3D_BOARD] = enabled }
    }

    suspend fun setCameraAngle(angle: BoardCameraAngle) {
        context.dataStore.edit { it[Keys.CAMERA_ANGLE_ID] = angle.id }
    }

    suspend fun setDynamicLighting(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_LIGHTING] = enabled }
    }

    suspend fun setLeftHandedControls(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LEFT_HANDED_CONTROLS] = enabled }
    }

    suspend fun setAutoFlipLocal2P(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_FLIP_LOCAL_2P] = enabled }
    }

    suspend fun setClockStyle(style: ClockStyle) {
        context.dataStore.edit { it[Keys.CLOCK_STYLE_ID] = style.id }
    }

    suspend fun setSoundPack(pack: SoundPack) {
        context.dataStore.edit { it[Keys.SOUND_PACK_ID] = pack.id }
    }

    suspend fun setVoiceCoachEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_COACH_ENABLED] = enabled }
    }

    suspend fun setPracticeCoachMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRACTICE_COACH_MODE] = enabled }
    }

    suspend fun setPlayerRegion(region: String) {
        context.dataStore.edit { it[Keys.PLAYER_REGION] = region }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    companion object {
        const val CURRENT_CLEAN_DATA_EPOCH = 4
    }
}
