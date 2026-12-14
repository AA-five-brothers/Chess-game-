package com.example.chess.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_matches")
data class SavedMatchEntity(
    @PrimaryKey val id: String,
    val mode: String, // "AI", "LOCAL_2P", "ONLINE", "TOURNAMENT"
    val whiteName: String,
    val blackName: String,
    val currentFen: String,
    val initialFen: String,
    val movesSanJoined: String, // pipe-delimited SANs
    val movesUciJoined: String, // pipe-delimited UCIs
    val moveCount: Int,
    val result: String, // "*", "1-0", "0-1", "1/2-1/2"
    val resultReason: String,
    val timeControlLabel: String,
    val whiteTimeMs: Long,
    val blackTimeMs: Long,
    val aiDifficultyLevel: Int,
    val playerColor: String, // "WHITE" or "BLACK"
    val isCompleted: Boolean,
    val whiteAccuracy: Int,
    val blackAccuracy: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val aiPersonality: String = "BALANCED"
)

@Entity(tableName = "local_stats")
data class LocalStatsEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Player",
    val eloRating: Int = 1200,
    val puzzleRating: Int = 1200,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val coins: Int = 0,
    val lastDailyClaimEpochDay: Long = 0L,
    val loginStreak: Int = 0,
    val unlockedBoardThemes: String = "walnut_ivory",
    val unlockedPieceStyles: String = "royal_staunton",
    val unlockedAchievements: String = "",
    val xp: Int = 0,
    val playerLevel: Int = 1,
    val seasonXp: Int = 0,
    val claimedSeasonTiers: String = "",
    val selectedAvatarId: String = "king_crown",
    val selectedFrameId: String = "classic_navy",
    val unlockedAvatars: String = "king_crown,knight_crest",
    val unlockedFrames: String = "classic_navy",
    val unlockedBackgrounds: String = "royal_club"
)

@Entity(tableName = "puzzle_completions")
data class PuzzleCompletionEntity(
    @PrimaryKey val puzzleId: String,
    val solvedAt: Long,
    val attempts: Int
)

@Entity(tableName = "lesson_completions")
data class LessonCompletionEntity(
    @PrimaryKey val lessonId: String,
    val completedAt: Long
)

@Dao
interface ChessLocalDao {
    @Query("SELECT * FROM saved_matches ORDER BY updatedAt DESC")
    fun observeAllMatches(): Flow<List<SavedMatchEntity>>

    @Query("SELECT * FROM saved_matches WHERE isCompleted = 0 ORDER BY updatedAt DESC LIMIT 1")
    fun observeLatestOngoingMatch(): Flow<SavedMatchEntity?>

    @Query("SELECT * FROM saved_matches WHERE id = :id LIMIT 1")
    suspend fun getMatchById(id: String): SavedMatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatch(match: SavedMatchEntity)

    @Query("DELETE FROM saved_matches WHERE id = :id")
    suspend fun deleteMatch(id: String)

    @Query("DELETE FROM saved_matches")
    suspend fun clearAllMatches()

    @Query("SELECT * FROM local_stats WHERE id = 1")
    fun observeStats(): Flow<LocalStatsEntity?>

    @Query("SELECT * FROM local_stats WHERE id = 1")
    suspend fun getStatsOnce(): LocalStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: LocalStatsEntity)

    @Query("SELECT * FROM puzzle_completions")
    fun observeSolvedPuzzles(): Flow<List<PuzzleCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markPuzzleSolved(entity: PuzzleCompletionEntity)

    @Query("SELECT * FROM lesson_completions")
    fun observeCompletedLessons(): Flow<List<LessonCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLessonCompleted(entity: LessonCompletionEntity)

    @Query("DELETE FROM puzzle_completions")
    suspend fun clearPuzzleProgress()

    @Query("DELETE FROM lesson_completions")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM local_stats")
    suspend fun clearStats()

    @Transaction
    suspend fun wipeAllDataClean() {
        clearAllMatches()
        clearPuzzleProgress()
        clearLessonProgress()
        clearStats()
        upsertStats(LocalStatsEntity())
    }
}

@Database(
    entities = [
        SavedMatchEntity::class,
        LocalStatsEntity::class,
        PuzzleCompletionEntity::class,
        LessonCompletionEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class ChessRoomDatabase : RoomDatabase() {
    abstract fun chessDao(): ChessLocalDao

    companion object {
        @Volatile
        private var INSTANCE: ChessRoomDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_matches ADD COLUMN aiPersonality TEXT NOT NULL DEFAULT 'BALANCED'")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN xp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN playerLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN seasonXp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN claimedSeasonTiers TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN selectedAvatarId TEXT NOT NULL DEFAULT 'king_crown'")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN selectedFrameId TEXT NOT NULL DEFAULT 'classic_navy'")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN unlockedAvatars TEXT NOT NULL DEFAULT 'king_crown,knight_crest'")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN unlockedFrames TEXT NOT NULL DEFAULT 'classic_navy'")
                db.execSQL("ALTER TABLE local_stats ADD COLUMN unlockedBackgrounds TEXT NOT NULL DEFAULT 'royal_club'")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM saved_matches")
                db.execSQL("DELETE FROM puzzle_completions")
                db.execSQL("DELETE FROM lesson_completions")
                db.execSQL("DELETE FROM local_stats")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM saved_matches")
                db.execSQL("DELETE FROM puzzle_completions")
                db.execSQL("DELETE FROM lesson_completions")
                db.execSQL("DELETE FROM local_stats")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM saved_matches")
                db.execSQL("DELETE FROM puzzle_completions")
                db.execSQL("DELETE FROM lesson_completions")
                db.execSQL("DELETE FROM local_stats")
            }
        }

        @Suppress("DEPRECATION")
        fun getInstance(context: Context): ChessRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessRoomDatabase::class.java,
                    "game_of_chess_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
