package com.example.chess.data.remote

import androidx.annotation.Keep
import com.example.chess.engine.ChessPosition
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Chess Master",
    val eloRating: Long = 1200L,
    val puzzleRating: Long = 1200L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val coins: Long = 150L,
    val region: String = "IN",
    val onlineStatus: String = "online",
    val avatarId: String = "king_crown",
    val frameId: String = "classic_navy",
    val blockedUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val eloRating: Long = 1200L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val region: String = "IN",
    val avatarId: String = "king_crown",
    val frameId: String = "classic_navy",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val friendUid: String = "",
    val friendName: String = "",
    val friendElo: Long = 1200L,
    val status: String = "accepted",
    val onlineStatus: String = "online",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val memberUids: List<String> = emptyList(),
    val privateRoom: Boolean = false,
    val allowSpectators: Boolean = true,
    val timeControl: String = "5+0",
    val whiteTimeMs: Long = 300_000L,
    val blackTimeMs: Long = 300_000L,
    val fen: String = ChessPosition.INITIAL_FEN,
    val turn: String = "WHITE",
    val lastMoveUci: String = "",
    val movesSan: List<String> = emptyList(),
    val status: String = "waiting",
    val winnerUid: String = "",
    val resultReason: String = "",
    val rematchRequestedBy: String = "",
    val rematchRoomId: String = "",
    val fairPlayStatus: String = "clean",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineTournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val timeControl: String = "3+2",
    val creatorUid: String = "",
    val openForJoin: Boolean = true,
    val participantCount: Long = 1L,
    val prizeCoins: Long = 500L,
    val status: String = "open",
    val category: String = "LIVE",
    val leagueTier: String = "Open Cup",
    val seasonName: String = "Season 1",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val eloRating: Long = 1200L,
    val score: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null
)
