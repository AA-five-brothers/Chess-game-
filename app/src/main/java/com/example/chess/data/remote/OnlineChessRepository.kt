package com.example.chess.data.remote

import android.content.Context
import com.example.R
import com.example.chess.engine.ChessPosition
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class OnlineChessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing online features.")
    }

    private fun <T> wrapStreamError(flow: Flow<T>, op: OperationType, path: String, uid: String): Flow<T> {
        return flow.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }
    }

    suspend fun ensureUserProfileInitialized(
        displayName: String,
        localElo: Int,
        localPuzzleElo: Int,
        region: String = "IN",
        avatarId: String = "king_crown",
        frameId: String = "classic_navy"
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "Grandmaster" }.take(50)
            val safeRegion = region.trim().ifBlank { "IN" }.take(16)
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "eloRating" to localElo.toLong().coerceIn(100L, 4000L),
                    "puzzleRating" to localPuzzleElo.toLong().coerceIn(100L, 4000L),
                    "wins" to 0L,
                    "losses" to 0L,
                    "draws" to 0L,
                    "coins" to 0L,
                    "region" to safeRegion,
                    "onlineStatus" to "online",
                    "avatarId" to avatarId.take(40),
                    "frameId" to frameId.take(40),
                    "blockedUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            } else {
                userRef.update(
                    mapOf(
                        "onlineStatus" to "online",
                        "region" to safeRegion,
                        "avatarId" to avatarId.take(40),
                        "frameId" to frameId.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val lbRef = db.collection("leaderboard").document(uid)
            val existingLb = lbRef.get().await()
            if (!existingLb.exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "eloRating" to localElo.toLong().coerceIn(100L, 4000L),
                        "wins" to 0L,
                        "losses" to 0L,
                        "draws" to 0L,
                        "region" to safeRegion,
                        "avatarId" to avatarId.take(40),
                        "frameId" to frameId.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                lbRef.update(
                    mapOf(
                        "region" to safeRegion,
                        "avatarId" to avatarId.take(40),
                        "frameId" to frameId.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePresenceAndIdentity(
        onlineStatus: String,
        region: String,
        avatarId: String,
        frameId: String
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "onlineStatus" to onlineStatus,
                    "region" to region.take(16),
                    "avatarId" to avatarId.take(40),
                    "frameId" to frameId.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "region" to region.take(16),
                    "avatarId" to avatarId.take(40),
                    "frameId" to frameId.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation" }
        val path = "users/$uid"
        emitAll(
            wrapStreamError(
                db.collection("users").document(uid).snapshots().map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                },
                OperationType.GET,
                path,
                uid
            )
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            wrapStreamError(
                db.collection("leaderboard")
                    .whereGreaterThanOrEqualTo("eloRating", 0L)
                    .orderBy("eloRating", Query.Direction.DESCENDING)
                    .limit(100)
                    .snapshots()
                    .map { it.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user friends observation" }
        val path = "users/$uid/friends"
        emitAll(
            wrapStreamError(
                db.collection("users").document(uid).collection("friends")
                    .snapshots()
                    .map { it.toObjects(FriendEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    suspend fun addFriend(friendUid: String, friendName: String, friendElo: Long): Result<Unit> {
        var docPath = "users/unknown/friends"
        return try {
            val uid = requireUserId()
            val cleanUid = friendUid.trim().take(128).replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            require(cleanUid.isNotBlank()) { "Friend ID cannot be empty" }
            val cleanName = friendName.trim().ifBlank { "Chess Friend" }.take(50)
            val docRef = db.collection("users").document(uid).collection("friends").document(cleanUid)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "friendUid" to cleanUid,
                    "friendName" to cleanName,
                    "friendElo" to friendElo.coerceIn(100L, 4000L),
                    "status" to "accepted",
                    "onlineStatus" to "online",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendId: String): Result<Unit> {
        var docPath = "users/unknown/friends/$friendId"
        return try {
            val uid = requireUserId()
            require(friendId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("friends").document(friendId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun blockPlayer(targetUid: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanTarget = targetUid.trim().take(128)
            require(cleanTarget.isNotBlank() && cleanTarget != uid)
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val snap = userRef.get().await()
            val existingProfile = snap.toObject(UserProfile::class.java)
            val nextBlocked = (existingProfile?.blockedUids.orEmpty() + cleanTarget).distinct().take(200)
            userRef.update(
                mapOf(
                    "blockedUids" to nextBlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reportPlayer(reportedUid: String, roomId: String, reason: String, details: String): Result<Unit> {
        var docPath = "reports"
        return try {
            val uid = requireUserId()
            val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val ref = db.collection("reports").document(reportId)
            docPath = ref.path
            val validReason = if (reason in setOf("stalling", "cheating", "abuse", "other")) reason else "other"
            ref.set(
                mapOf(
                    "reporterUid" to uid,
                    "reportedUid" to reportedUid.trim().take(128).ifBlank { "unknown" },
                    "roomId" to roomId.trim().take(128),
                    "reason" to validReason,
                    "details" to details.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyRooms(userId: String): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "rooms"
        emitAll(
            wrapStreamError(
                db.collection("rooms")
                    .whereArrayContains("memberUids", uid)
                    .snapshots()
                    .map { it.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeOpenWaitingRooms(): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            wrapStreamError(
                db.collection("rooms")
                    .whereEqualTo("status", "waiting")
                    .limit(20)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .filter { !it.privateRoom }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeSpectatableRooms(): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            wrapStreamError(
                db.collection("rooms")
                    .whereEqualTo("allowSpectators", true)
                    .whereEqualTo("status", "active")
                    .limit(20)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeRoom(roomId: String): Flow<OnlineRoom?> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId"
        emitAll(
            wrapStreamError(
                db.collection("rooms").document(roomId)
                    .snapshots()
                    .map { snap ->
                        if (snap.exists()) {
                            snap.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } else null
                    },
                OperationType.GET,
                path,
                uid
            )
        )
    }

    suspend fun createRoom(
        hostName: String,
        privateRoom: Boolean,
        timeControlLabel: String,
        initialTimeMs: Long,
        allowSpectators: Boolean = !privateRoom
    ): Result<OnlineRoom> {
        var docPath = "rooms"
        return try {
            val uid = requireUserId()
            val roomId = "rm_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val roomCode = generateRoomCode()
            val docRef = db.collection("rooms").document(roomId)
            docPath = docRef.path
            val safeName = hostName.trim().ifBlank { "Host" }.take(50)
            val safeTimeMs = initialTimeMs.coerceIn(60_000L, 7_200_000L)

            val payload = mapOf(
                "roomCode" to roomCode,
                "hostUid" to uid,
                "hostName" to safeName,
                "guestUid" to "",
                "guestName" to "",
                "memberUids" to listOf(uid),
                "privateRoom" to privateRoom,
                "allowSpectators" to allowSpectators,
                "timeControl" to timeControlLabel.take(16),
                "whiteTimeMs" to safeTimeMs,
                "blackTimeMs" to safeTimeMs,
                "fen" to ChessPosition.INITIAL_FEN,
                "turn" to "WHITE",
                "lastMoveUci" to "",
                "movesSan" to emptyList<String>(),
                "status" to "waiting",
                "winnerUid" to "",
                "resultReason" to "",
                "rematchRequestedBy" to "",
                "rematchRoomId" to "",
                "fairPlayStatus" to "clean",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await().toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: OnlineRoom(id = roomId, roomCode = roomCode, hostUid = uid, hostName = safeName, privateRoom = privateRoom, allowSpectators = allowSpectators)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoomById(roomId: String, guestName: String): Result<OnlineRoom> {
        var docPath = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("rooms").document(roomId)
            docPath = docRef.path
            val snap = docRef.get().await()
            val room = snap.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Room not found"))
            if (room.hostUid == uid || room.guestUid == uid) return Result.success(room)
            if (room.status != "waiting" || room.guestUid.isNotEmpty()) {
                return Result.failure(IllegalStateException("Room is already full"))
            }
            val safeGuest = guestName.trim().ifBlank { "Challenger" }.take(50)
            docRef.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to safeGuest,
                    "memberUids" to listOf(room.hostUid, uid),
                    "status" to "active",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updated = docRef.get().await().toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: room
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoomByCode(code: String, guestName: String): Result<OnlineRoom> {
        return try {
            val uid = requireUserId()
            val cleanCode = code.trim().uppercase()
            require(cleanCode.length in 4..12) { "Invalid room code" }
            val snap = db.collection("rooms")
                .whereEqualTo("status", "waiting")
                .whereEqualTo("roomCode", cleanCode)
                .limit(1)
                .get()
                .await()
            val doc = snap.documents.firstOrNull()
                ?: return Result.failure(IllegalStateException("No waiting room found for code $cleanCode"))
            if (doc.getString("hostUid") == uid) {
                val room = doc.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)!!
                return Result.success(room)
            }
            joinRoomById(doc.id, guestName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "rooms")
            Result.failure(e)
        }
    }

    suspend fun requestRematchRoom(finishedRoom: OnlineRoom, requesterName: String): Result<OnlineRoom> {
        var docPath = "rooms/${finishedRoom.id}"
        return try {
            val uid = requireUserId()
            if (finishedRoom.rematchRoomId.isNotBlank()) {
                return joinRoomById(finishedRoom.rematchRoomId, requesterName)
            }
            val newRoomRes = createRoom(
                hostName = requesterName,
                privateRoom = true,
                timeControlLabel = finishedRoom.timeControl,
                initialTimeMs = finishedRoom.whiteTimeMs.coerceAtLeast(180_000L),
                allowSpectators = finishedRoom.allowSpectators
            )
            val newRoom = newRoomRes.getOrThrow()
            val oldRef = db.collection("rooms").document(finishedRoom.id)
            docPath = oldRef.path
            oldRef.update(
                mapOf(
                    "rematchRequestedBy" to uid,
                    "rematchRoomId" to newRoom.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(newRoom)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushRoomMove(
        roomId: String,
        newFen: String,
        nextTurn: String,
        lastMoveUci: String,
        movesSan: List<String>,
        whiteTimeMs: Long,
        blackTimeMs: Long,
        status: String,
        winnerUid: String,
        resultReason: String,
        fairPlayStatus: String = "clean"
    ): Result<Unit> {
        var docPath = "rooms/$roomId"
        return try {
            requireUserId()
            val docRef = db.collection("rooms").document(roomId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fen" to newFen.take(160),
                    "turn" to nextTurn,
                    "lastMoveUci" to lastMoveUci.take(8),
                    "movesSan" to movesSan.take(300),
                    "whiteTimeMs" to whiteTimeMs.coerceIn(0L, 7_200_000L),
                    "blackTimeMs" to blackTimeMs.coerceIn(0L, 7_200_000L),
                    "status" to status,
                    "winnerUid" to winnerUid.take(128),
                    "resultReason" to resultReason.take(64),
                    "fairPlayStatus" to if (fairPlayStatus == "review") "review" else "clean",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingRoom(roomId: String): Result<Unit> {
        var docPath = "rooms/$roomId"
        return try {
            requireUserId()
            val docRef = db.collection("rooms").document(roomId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordOnlineOutcome(won: Boolean, drew: Boolean, newElo: Long): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val snap = userRef.get().await()
            val displayName = snap.getString("displayName") ?: (auth.currentUser?.displayName ?: "Player")
            val region = snap.getString("region") ?: "IN"
            val avatarId = snap.getString("avatarId") ?: "king_crown"
            val frameId = snap.getString("frameId") ?: "classic_navy"
            val wins = (snap.getLong("wins") ?: 0L) + if (won) 1L else 0L
            val losses = (snap.getLong("losses") ?: 0L) + if (!won && !drew) 1L else 0L
            val draws = (snap.getLong("draws") ?: 0L) + if (drew) 1L else 0L
            val coins = (snap.getLong("coins") ?: 0L) + if (won) 40L else if (drew) 15L else 5L

            userRef.update(
                mapOf(
                    "eloRating" to newElo.coerceIn(100L, 4000L),
                    "wins" to wins,
                    "losses" to losses,
                    "draws" to draws,
                    "coins" to coins,
                    "onlineStatus" to "online",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(50),
                    "eloRating" to newElo.coerceIn(100L, 4000L),
                    "wins" to wins,
                    "losses" to losses,
                    "draws" to draws,
                    "region" to region,
                    "avatarId" to avatarId,
                    "frameId" to frameId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeOpenTournaments(): Flow<List<OnlineTournament>> = flow {
        val uid = requireUserId()
        emitAll(
            wrapStreamError(
                db.collection("tournaments")
                    .whereEqualTo("openForJoin", true)
                    .limit(30)
                    .snapshots()
                    .map { it.toObjects(OnlineTournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) },
                OperationType.LIST,
                "tournaments",
                uid
            )
        )
    }

    suspend fun createAndJoinTournament(
        title: String,
        timeControl: String,
        displayName: String,
        elo: Long,
        category: String = "LIVE",
        leagueTier: String = "Open Cup"
    ): Result<Unit> {
        var docPath = "tournaments"
        return try {
            val uid = requireUserId()
            val id = "tour_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            val ref = db.collection("tournaments").document(id)
            docPath = ref.path
            val safeCategory = if (category in setOf("LIVE", "WEEKLY", "MONTHLY")) category else "LIVE"
            ref.set(
                mapOf(
                    "title" to title.trim().ifBlank { "Grandmaster Swiss" }.take(80),
                    "timeControl" to timeControl.take(16),
                    "creatorUid" to uid,
                    "openForJoin" to true,
                    "participantCount" to 1L,
                    "prizeCoins" to if (safeCategory == "MONTHLY") 1000L else if (safeCategory == "WEEKLY") 650L else 500L,
                    "status" to "open",
                    "category" to safeCategory,
                    "leagueTier" to leagueTier.take(32),
                    "seasonName" to "Season 1",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            ref.collection("participants").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "Player" }.take(50),
                    "eloRating" to elo.coerceIn(100L, 4000L),
                    "score" to 0L,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinTournament(tournamentId: String, displayName: String, elo: Long): Result<Unit> {
        var docPath = "tournaments/$tournamentId"
        return try {
            val uid = requireUserId()
            val tRef = db.collection("tournaments").document(tournamentId)
            val pRef = tRef.collection("participants").document(uid)
            docPath = pRef.path
            if (!pRef.get().await().exists()) {
                pRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().ifBlank { "Player" }.take(50),
                        "eloRating" to elo.coerceIn(100L, 4000L),
                        "score" to 0L,
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                tRef.update(
                    mapOf(
                        "participantCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudAccountData(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "rooms"
            runCatching {
                val myRooms = db.collection("rooms")
                    .whereArrayContains("memberUids", uid)
                    .get()
                    .await()
                for (doc in myRooms.documents) {
                    if (doc.getString("hostUid") == uid && doc.getString("status") == "waiting") {
                        runCatching { doc.reference.delete().await() }
                    }
                }
            }
            docPath = "users/$uid/friends"
            runCatching {
                val friends = db.collection("users").document(uid).collection("friends").get().await()
                for (doc in friends.documents) {
                    runCatching { doc.reference.delete().await() }
                }
            }
            docPath = "leaderboard/$uid"
            runCatching { db.collection("leaderboard").document(uid).delete().await() }
            docPath = "users/$uid"
            runCatching { db.collection("users").document(uid).delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars.random() }.joinToString("")
    }
}
