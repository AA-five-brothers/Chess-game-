package com.example.chess.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.audio.SoundEffectsManager
import com.example.chess.data.remote.FriendEntry
import com.example.chess.data.remote.LeaderboardEntry
import com.example.chess.data.remote.OnlineChessRepository
import com.example.chess.data.remote.OnlineRoom
import com.example.chess.data.remote.OnlineTournament
import com.example.chess.data.remote.UserProfile
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessMove
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.ChessRules
import com.example.chess.engine.FenCodec
import com.example.chess.engine.GameStatus
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import com.example.chess.engine.TimeControlPreset
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}

data class ActiveRoomUiState(
    val roomId: String? = null,
    val spectating: Boolean = false,
    val selectedSquare: Square? = null,
    val legalTargets: List<ChessMove> = emptyList(),
    val pendingPromotion: Pair<Square, Square>? = null,
    val flipped: Boolean = false,
    val errorBanner: String? = null,
    val infoBanner: String? = null,
    val busy: Boolean = false
)

class OnlineArenaViewModel(
    private val repository: OnlineChessRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val soundManager: SoundEffectsManager,
    appContext: Context? = null,
    initialRegion: String = "IN",
    initialAvatarId: String = "king_crown",
    initialFrameId: String = "classic_navy"
) : ViewModel() {

    private val _isNetworkOnline = MutableStateFlow(true)
    val isNetworkOnline: StateFlow<Boolean> = _isNetworkOnline.asStateFlow()

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private fun <T> Flow<T>.toUiState(tagLabel: String): StateFlow<OnlineUiState<T>> {
        return this
            .map<T, OnlineUiState<T>> { OnlineUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("OnlineArenaVM", "Error observing $tagLabel", rootError)
                emit(OnlineUiState.Error(rootError.message ?: "Failed to load $tagLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = OnlineUiState.Loading
            )
    }

    val profileState: StateFlow<OnlineUiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val leaderboardState: StateFlow<OnlineUiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard().toUiState("leaderboard")

    val friendsState: StateFlow<OnlineUiState<List<FriendEntry>>> =
        repository.observeFriends(currentUserId).toUiState("friends")

    val myRoomsState: StateFlow<OnlineUiState<List<OnlineRoom>>> =
        repository.observeMyRooms(currentUserId).toUiState("myRooms")

    val waitingRoomsState: StateFlow<OnlineUiState<List<OnlineRoom>>> =
        repository.observeOpenWaitingRooms().toUiState("waitingRooms")

    val spectatableRoomsState: StateFlow<OnlineUiState<List<OnlineRoom>>> =
        repository.observeSpectatableRooms().toUiState("spectatableRooms")

    val tournamentsState: StateFlow<OnlineUiState<List<OnlineTournament>>> =
        repository.observeOpenTournaments().toUiState("tournaments")

    private val _activeRoomUi = MutableStateFlow(ActiveRoomUiState())
    val activeRoomUi: StateFlow<ActiveRoomUiState> = _activeRoomUi.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val observedActiveRoom: StateFlow<OnlineUiState<OnlineRoom?>> = _activeRoomUi
        .map { it.roomId }
        .flatMapLatest { rid ->
            if (rid.isNullOrBlank()) flowOf<OnlineRoom?>(null) else repository.observeRoom(rid)
        }
        .toUiState("activeRoom")

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized(
                displayName = initialDisplayName,
                localElo = 1200,
                localPuzzleElo = 1200,
                region = initialRegion,
                avatarId = initialAvatarId,
                frameId = initialFrameId
            )
        }
        if (appContext != null) {
            setupConnectivityMonitor(appContext.applicationContext)
        }
    }

    private fun setupConnectivityMonitor(context: Context) {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            connectivityManager = cm
            val active = cm.activeNetwork?.let { net ->
                cm.getNetworkCapabilities(net)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            } ?: false
            _isNetworkOnline.value = active
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val wasOffline = !_isNetworkOnline.value
                    _isNetworkOnline.value = true
                    if (wasOffline && _activeRoomUi.value.roomId != null) {
                        _activeRoomUi.update { it.copy(infoBanner = "Connection restored — live match synced") }
                    }
                }

                override fun onLost(network: Network) {
                    _isNetworkOnline.value = false
                }
            }
            networkCallback = cb
            cm.registerDefaultNetworkCallback(cb)
        }
    }

    fun syncIdentity(region: String, avatarId: String, frameId: String) {
        viewModelScope.launch {
            val status = if (_activeRoomUi.value.roomId != null && !_activeRoomUi.value.spectating) "playing" else "online"
            repository.updatePresenceAndIdentity(status, region, avatarId, frameId)
        }
    }

    fun selectRoom(room: OnlineRoom) {
        val isMember = currentUserId in room.memberUids
        val isGuest = room.guestUid == currentUserId
        _activeRoomUi.value = ActiveRoomUiState(
            roomId = room.id,
            spectating = !isMember,
            flipped = isGuest
        )
    }

    fun spectateRoom(room: OnlineRoom) {
        _activeRoomUi.value = ActiveRoomUiState(
            roomId = room.id,
            spectating = true,
            flipped = false,
            infoBanner = "Spectating live match: ${room.hostName} vs ${room.guestName}"
        )
    }

    fun leaveRoomScreen() {
        _activeRoomUi.value = ActiveRoomUiState()
    }

    fun createRoom(privateRoom: Boolean, timeControl: TimeControlPreset, allowSpectators: Boolean = !privateRoom) {
        val name = (profileState.value as? OnlineUiState.Success)?.data?.displayName ?: initialDisplayName
        _activeRoomUi.update { it.copy(busy = true, errorBanner = null, infoBanner = null) }
        viewModelScope.launch {
            val res = repository.createRoom(
                hostName = name,
                privateRoom = privateRoom,
                timeControlLabel = timeControl.label,
                initialTimeMs = timeControl.initialMs.coerceAtLeast(180_000L),
                allowSpectators = allowSpectators
            )
            res.onSuccess { room ->
                _activeRoomUi.value = ActiveRoomUiState(
                    roomId = room.id,
                    flipped = false,
                    infoBanner = if (privateRoom) "Room Code: ${room.roomCode}" else "Matchmaking room created"
                )
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(busy = false, errorBanner = err.message ?: "Failed to create room") }
            }
        }
    }

    fun joinRoomById(room: OnlineRoom) {
        val name = (profileState.value as? OnlineUiState.Success)?.data?.displayName ?: initialDisplayName
        _activeRoomUi.update { it.copy(busy = true, errorBanner = null) }
        viewModelScope.launch {
            val res = repository.joinRoomById(room.id, name)
            res.onSuccess { joined ->
                _activeRoomUi.value = ActiveRoomUiState(
                    roomId = joined.id,
                    spectating = false,
                    flipped = joined.guestUid == currentUserId
                )
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(busy = false, errorBanner = err.message ?: "Unable to join room") }
            }
        }
    }

    fun joinRoomByCode(code: String) {
        val name = (profileState.value as? OnlineUiState.Success)?.data?.displayName ?: initialDisplayName
        _activeRoomUi.update { it.copy(busy = true, errorBanner = null) }
        viewModelScope.launch {
            val res = repository.joinRoomByCode(code, name)
            res.onSuccess { joined ->
                _activeRoomUi.value = ActiveRoomUiState(
                    roomId = joined.id,
                    spectating = false,
                    flipped = joined.guestUid == currentUserId
                )
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(busy = false, errorBanner = err.message ?: "Room code not found") }
            }
        }
    }

    fun requestOrAcceptRematch(finishedRoom: OnlineRoom) {
        val name = (profileState.value as? OnlineUiState.Success)?.data?.displayName ?: initialDisplayName
        _activeRoomUi.update { it.copy(busy = true, errorBanner = null) }
        viewModelScope.launch {
            val res = repository.requestRematchRoom(finishedRoom, name)
            res.onSuccess { newRoom ->
                _activeRoomUi.value = ActiveRoomUiState(
                    roomId = newRoom.id,
                    spectating = false,
                    flipped = newRoom.guestUid == currentUserId,
                    infoBanner = "Rematch ready!"
                )
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(busy = false, errorBanner = err.message ?: "Could not start rematch") }
            }
        }
    }

    fun cancelWaitingRoom(roomId: String) {
        viewModelScope.launch {
            repository.cancelWaitingRoom(roomId)
            _activeRoomUi.value = ActiveRoomUiState()
        }
    }

    fun onSquareClicked(square: Square, room: OnlineRoom) {
        if (room.status != "active" || _activeRoomUi.value.spectating) return
        if (currentUserId !in room.memberUids) return
        val myColor = if (room.hostUid == currentUserId) ChessColor.WHITE else ChessColor.BLACK
        val pos = FenCodec.fromFen(room.fen) ?: return
        if (pos.turn != myColor) return

        val ui = _activeRoomUi.value
        val selected = ui.selectedSquare
        if (selected != null) {
            val matching = ui.legalTargets.filter { it.to == square }
            if (matching.isNotEmpty()) {
                if (matching.size > 1 && matching.any { it.promotion != null }) {
                    _activeRoomUi.update { it.copy(pendingPromotion = selected to square) }
                } else {
                    sendMove(room, pos, matching.first())
                }
                return
            }
        }

        val piece = pos.pieceAt(square)
        if (piece != null && piece.color == myColor) {
            _activeRoomUi.update {
                it.copy(selectedSquare = square, legalTargets = ChessRules.legalMovesFrom(pos, square))
            }
        } else {
            _activeRoomUi.update { it.copy(selectedSquare = null, legalTargets = emptyList()) }
        }
    }

    fun confirmPromotion(room: OnlineRoom, pieceType: PieceType) {
        val pos = FenCodec.fromFen(room.fen) ?: return
        val (from, to) = _activeRoomUi.value.pendingPromotion ?: return
        val move = ChessRules.legalMovesFrom(pos, from).firstOrNull { it.to == to && it.promotion == pieceType } ?: return
        _activeRoomUi.update { it.copy(pendingPromotion = null) }
        sendMove(room, pos, move)
    }

    fun dismissPromotion() {
        _activeRoomUi.update { it.copy(pendingPromotion = null) }
    }

    private fun sendMove(room: OnlineRoom, pos: ChessPosition, move: ChessMove) {
        val (nextPos, record) = ChessRules.applyMoveWithRecord(pos, move)
        val newMoves = room.movesSan + record.san
        val status = ChessRules.evaluateStatus(nextPos, emptyMap())

        val roomStatus = if (status.isTerminal) "finished" else "active"
        val winnerUid = when (status) {
            GameStatus.CHECKMATE -> currentUserId
            else -> ""
        }
        val reason = when (status) {
            GameStatus.CHECKMATE -> "Checkmate"
            GameStatus.STALEMATE -> "Stalemate"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Insufficient material"
            GameStatus.DRAW_FIFTY_MOVE -> "50-move rule"
            else -> ""
        }

        when {
            status == GameStatus.CHECKMATE -> soundManager.playVictory()
            status.isTerminal -> soundManager.playDraw()
            status == GameStatus.CHECK -> soundManager.playCheck()
            move.promotion != null -> soundManager.playPromotion()
            move.isCastleKingSide || move.isCastleQueenSide -> soundManager.playCastle()
            record.capturedPiece != null -> soundManager.playCapture()
            else -> soundManager.playMove()
        }

        _activeRoomUi.update { it.copy(selectedSquare = null, legalTargets = emptyList()) }
        viewModelScope.launch {
            val res = repository.pushRoomMove(
                roomId = room.id,
                newFen = record.fenAfter,
                nextTurn = nextPos.turn.name,
                lastMoveUci = move.toUci(),
                movesSan = newMoves,
                whiteTimeMs = room.whiteTimeMs,
                blackTimeMs = room.blackTimeMs,
                status = roomStatus,
                winnerUid = winnerUid,
                resultReason = reason,
                fairPlayStatus = room.fairPlayStatus.ifBlank { "clean" }
            )
            res.onFailure { err ->
                _activeRoomUi.update { it.copy(errorBanner = err.message ?: "Failed to sync move — will retry on reconnect") }
            }
            if (roomStatus == "finished") {
                val curElo = (profileState.value as? OnlineUiState.Success)?.data?.eloRating ?: 1200L
                val won = winnerUid == currentUserId
                val drew = winnerUid.isEmpty()
                val newElo = curElo + if (won) 18L else if (drew) 0L else -14L
                repository.recordOnlineOutcome(won, drew, newElo)
            }
        }
    }

    fun resignOnlineMatch(room: OnlineRoom) {
        if (room.status != "active" || currentUserId !in room.memberUids) return
        val winner = if (room.hostUid == currentUserId) room.guestUid else room.hostUid
        viewModelScope.launch {
            repository.pushRoomMove(
                roomId = room.id,
                newFen = room.fen,
                nextTurn = room.turn,
                lastMoveUci = room.lastMoveUci,
                movesSan = room.movesSan,
                whiteTimeMs = room.whiteTimeMs,
                blackTimeMs = room.blackTimeMs,
                status = "finished",
                winnerUid = winner,
                resultReason = "Resignation"
            )
            val curElo = (profileState.value as? OnlineUiState.Success)?.data?.eloRating ?: 1200L
            repository.recordOnlineOutcome(won = false, drew = false, newElo = (curElo - 14L).coerceAtLeast(100L))
            soundManager.playDefeat()
        }
    }

    fun reportOpponent(reportedUid: String, roomId: String, reason: String, details: String) {
        viewModelScope.launch {
            val res = repository.reportPlayer(reportedUid, roomId, reason, details)
            res.onSuccess {
                _activeRoomUi.update { it.copy(infoBanner = "Fair-play report submitted safely.") }
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(errorBanner = err.message ?: "Could not submit report") }
            }
        }
    }

    fun blockPlayer(targetUid: String) {
        viewModelScope.launch {
            val res = repository.blockPlayer(targetUid)
            res.onSuccess {
                _activeRoomUi.update { it.copy(infoBanner = "Player blocked from matchmaking.") }
            }.onFailure { err ->
                _activeRoomUi.update { it.copy(errorBanner = err.message ?: "Could not block player") }
            }
        }
    }

    fun toggleFlip() {
        _activeRoomUi.update { it.copy(flipped = !it.flipped) }
    }

    fun addFriend(uidInput: String, nameInput: String) {
        viewModelScope.launch {
            val res = repository.addFriend(uidInput, nameInput, 1200L)
            res.onFailure { err ->
                _activeRoomUi.update { it.copy(errorBanner = err.message ?: "Failed to add friend") }
            }
        }
    }

    fun removeFriend(friendId: String) {
        viewModelScope.launch { repository.removeFriend(friendId) }
    }

    fun createTournament(
        title: String,
        timeControl: String,
        category: String = "LIVE",
        leagueTier: String = "Open Cup"
    ) {
        val profile = (profileState.value as? OnlineUiState.Success)?.data
        val name = profile?.displayName ?: initialDisplayName
        val elo = profile?.eloRating ?: 1200L
        viewModelScope.launch {
            repository.createAndJoinTournament(title, timeControl, name, elo, category, leagueTier)
        }
    }

    fun joinTournament(tournamentId: String) {
        val profile = (profileState.value as? OnlineUiState.Success)?.data
        val name = profile?.displayName ?: initialDisplayName
        val elo = profile?.eloRating ?: 1200L
        viewModelScope.launch {
            repository.joinTournament(tournamentId, name, elo)
        }
    }

    fun deleteCloudData(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteCloudAccountData()
            onDone()
        }
    }

    fun clearBanner() {
        _activeRoomUi.update { it.copy(errorBanner = null, infoBanner = null) }
    }

    override fun onCleared() {
        super.onCleared()
        networkCallback?.let { cb ->
            runCatching { connectivityManager?.unregisterNetworkCallback(cb) }
        }
    }
}
