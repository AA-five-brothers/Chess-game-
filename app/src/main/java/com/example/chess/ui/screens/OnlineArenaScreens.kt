package com.example.chess.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.chess.audio.SoundEffectsManager
import com.example.chess.auth.GoogleSignInButton
import com.example.chess.data.local.LocalStatsEntity
import com.example.chess.data.local.UserPreferences
import com.example.chess.data.remote.OnlineChessRepository
import com.example.chess.data.remote.OnlineRoom
import com.example.chess.engine.ChessColor
import com.example.chess.engine.ChessPosition
import com.example.chess.engine.FenCodec
import com.example.chess.engine.TimeControlPreset
import com.example.chess.localization.ChessStrings
import com.example.chess.ui.components.ChessBoardView
import com.example.chess.ui.components.PromotionPickerDialog
import com.example.chess.viewmodel.ActiveRoomUiState
import com.example.chess.viewmodel.OnlineArenaViewModel
import com.example.chess.viewmodel.OnlineUiState
import com.example.ui.theme.BoardThemeColors
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.PieceStyle
import com.example.ui.theme.PlayerAvatars
import com.example.ui.theme.RoyalGold
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun OnlineArenaGateScreen(
    strings: ChessStrings,
    currentUser: FirebaseUser?,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    prefs: UserPreferences = UserPreferences(),
    stats: LocalStatsEntity = LocalStatsEntity(),
    soundManager: SoundEffectsManager,
    onStartSoloCup: () -> Unit,
    onSignOut: () -> Unit,
    onToggleMusic: () -> Unit = {},
    onToggleSound: () -> Unit = {}
) {
    var authError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    if (currentUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .testTag("online_auth_gate"),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(44.dp))
                    Text(strings.onlineMultiplayer, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Text(strings.signInOnlinePrompt, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    if (authError != null) {
                        Text(authError!!, style = MaterialTheme.typography.bodyMedium, color = CrimsonCheck, textAlign = TextAlign.Center)
                    }
                    GoogleSignInButton(
                        label = strings.signInWithGoogle,
                        onAuthSuccess = { authError = null },
                        onAuthError = { msg -> authError = msg },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )
                    OutlinedButton(
                        onClick = onStartSoloCup,
                        modifier = Modifier.fillMaxWidth().testTag("offline_cup_fallback_button")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play Offline Swiss Cup (No Login)")
                    }
                }
            }
        }
    } else {
        val uid = currentUser.uid
        key(uid) {
            val viewModel: OnlineArenaViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        OnlineArenaViewModel(
                            repository = OnlineChessRepository(db),
                            currentUserId = uid,
                            initialDisplayName = currentUser.displayName ?: stats.playerName,
                            soundManager = soundManager,
                            appContext = context.applicationContext,
                            initialRegion = prefs.playerRegion,
                            initialAvatarId = stats.selectedAvatarId,
                            initialFrameId = stats.selectedFrameId
                        )
                    }
                }
            )
            LaunchedEffect(prefs.playerRegion, stats.selectedAvatarId, stats.selectedFrameId) {
                viewModel.syncIdentity(prefs.playerRegion, stats.selectedAvatarId, stats.selectedFrameId)
            }
            OnlineArenaAuthenticatedContent(
                strings = strings,
                uid = uid,
                viewModel = viewModel,
                boardTheme = boardTheme,
                pieceStyle = pieceStyle,
                prefs = prefs,
                onStartSoloCup = onStartSoloCup,
                onSignOut = onSignOut,
                onToggleMusic = onToggleMusic,
                onToggleSound = onToggleSound
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineArenaAuthenticatedContent(
    strings: ChessStrings,
    uid: String,
    viewModel: OnlineArenaViewModel,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    prefs: UserPreferences,
    onStartSoloCup: () -> Unit,
    onSignOut: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit
) {
    val activeRoomUi by viewModel.activeRoomUi.collectAsStateWithLifecycle()
    val observedRoomState by viewModel.observedActiveRoom.collectAsStateWithLifecycle()
    val myRoomsState by viewModel.myRoomsState.collectAsStateWithLifecycle()
    val waitingRoomsState by viewModel.waitingRoomsState.collectAsStateWithLifecycle()
    val spectatableRoomsState by viewModel.spectatableRoomsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val tournamentsState by viewModel.tournamentsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isNetworkOnline.collectAsStateWithLifecycle()

    val prof = (profileState as? OnlineUiState.Success)?.data
    val blockedSet = remember(prof?.blockedUids) { prof?.blockedUids?.toSet() ?: emptySet() }

    val activeRoom = (observedRoomState as? OnlineUiState.Success)?.data
    if (activeRoomUi.roomId != null && activeRoom != null) {
        BackHandler { viewModel.leaveRoomScreen() }
        OnlineLiveMatchView(
            strings = strings,
            uid = uid,
            room = activeRoom,
            uiState = activeRoomUi,
            isNetworkOnline = isOnline,
            boardTheme = boardTheme,
            pieceStyle = pieceStyle,
            prefs = prefs,
            onSquareClick = { sq -> viewModel.onSquareClicked(sq, activeRoom) },
            onConfirmPromo = { type -> viewModel.confirmPromotion(activeRoom, type) },
            onDismissPromo = { viewModel.dismissPromotion() },
            onFlip = { viewModel.toggleFlip() },
            onResign = { viewModel.resignOnlineMatch(activeRoom) },
            onRematch = { viewModel.requestOrAcceptRematch(activeRoom) },
            onReport = { targetUid, reason, details ->
                viewModel.reportOpponent(targetUid, activeRoom.id, reason, details)
            },
            onBlock = { targetUid -> viewModel.blockPlayer(targetUid) },
            onCancelWaiting = { viewModel.cancelWaitingRoom(activeRoom.id) },
            onBackToLobby = { viewModel.leaveRoomScreen() },
            onToggleMusic = onToggleMusic,
            onToggleSound = onToggleSound
        )
        return
    }

    var subTab by remember { mutableIntStateOf(0) } // 0=Lobby, 1=Friends, 2=Leaderboard, 3=Tournaments
    var joinCodeInput by remember { mutableStateOf("") }
    var allowSpectatorsToggle by remember { mutableStateOf(true) }
    var friendUidInput by remember { mutableStateOf("") }
    var friendNameInput by remember { mutableStateOf("") }
    var leaderboardScope by remember { mutableStateOf("GLOBAL") } // "GLOBAL" or "REGIONAL"
    var tourTitleInput by remember { mutableStateOf("") }
    var tourCategoryFilter by remember { mutableStateOf("ALL") } // ALL, LIVE, WEEKLY, MONTHLY
    var tourCreateCategory by remember { mutableStateOf("LIVE") } // LIVE, WEEKLY, MONTHLY

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("online_arena_screen")
    ) {
        if (!isOnline) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CrimsonCheck.copy(alpha = 0.22f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = CrimsonCheck, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Internet disconnected — Firestore auto-reconnects when back online.",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonCheck
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.onlineMultiplayer, style = MaterialTheme.typography.headlineMedium, color = RoyalGold)
                Text(
                    "${prof?.displayName ?: "Player"} • ${strings.eloLabel}: ${prof?.eloRating ?: 1200} • Region: ${prof?.region ?: prefs.playerRegion} • ID: ${uid.take(8)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("online_sign_out_button")) {
                Text(strings.signOut)
            }
        }

        Spacer(Modifier.height(8.dp))
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Lobby") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text(strings.friends) })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text(strings.leaderboard) })
            Tab(selected = subTab == 3, onClick = { subTab = 3 }, text = { Text(strings.tournaments) })
        }
        Spacer(Modifier.height(10.dp))

        if (activeRoomUi.errorBanner != null) {
            Text(activeRoomUi.errorBanner!!, color = CrimsonCheck, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
        }
        if (activeRoomUi.infoBanner != null) {
            Text(activeRoomUi.infoBanner!!, color = EmeraldAccent, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
        }

        when (subTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.createRoom(privateRoom = false, TimeControlPreset.PRESETS[4], allowSpectatorsToggle) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep),
                                    modifier = Modifier.weight(1f).testTag("create_public_room_button")
                                ) {
                                    Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.quickMatchmaking)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.createRoom(privateRoom = true, TimeControlPreset.PRESETS[4], allowSpectatorsToggle) },
                                    modifier = Modifier.weight(1f).testTag("create_private_room_button")
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.createPrivateRoom)
                                }
                            }
                            FilterChip(
                                selected = allowSpectatorsToggle,
                                onClick = { allowSpectatorsToggle = !allowSpectatorsToggle },
                                leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(if (allowSpectatorsToggle) "Spectators Allowed" else "Spectators Off") }
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { joinCodeInput = it.uppercase().take(8) },
                                label = { Text(strings.roomCodePlaceholder) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { if (joinCodeInput.isNotBlank()) viewModel.joinRoomByCode(joinCodeInput) },
                                modifier = Modifier.height(54.dp).testTag("join_room_code_button")
                            ) {
                                Text(strings.joinByCode)
                            }
                        }
                    }

                    item { Text("Your Active & Waiting Rooms", style = MaterialTheme.typography.titleMedium) }
                    when (val state = myRoomsState) {
                        OnlineUiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                        is OnlineUiState.Error -> item { Text(state.message, color = CrimsonCheck) }
                        is OnlineUiState.Success -> {
                            val active = state.data.filter { it.status != "finished" }
                            if (active.isEmpty()) {
                                item { Text("No active rooms yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            } else {
                                items(active, key = { it.id }) { room ->
                                    RoomSummaryCard(room = room, actionLabel = "Open") { viewModel.selectRoom(room) }
                                }
                            }
                        }
                    }

                    item { Text("Open Matchmaking Lobby", style = MaterialTheme.typography.titleMedium) }
                    when (val state = waitingRoomsState) {
                        OnlineUiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                        is OnlineUiState.Error -> item { Text(state.message, color = CrimsonCheck) }
                        is OnlineUiState.Success -> {
                            val joinable = state.data.filter { it.hostUid != uid && it.hostUid !in blockedSet }
                            if (joinable.isEmpty()) {
                                item { Text("No open public rooms right now — create one above!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            } else {
                                items(joinable, key = { it.id }) { room ->
                                    RoomSummaryCard(room = room, actionLabel = "Join") { viewModel.joinRoomById(room) }
                                }
                            }
                        }
                    }

                    item { Text(strings.spectateRooms, style = MaterialTheme.typography.titleMedium) }
                    when (val state = spectatableRoomsState) {
                        OnlineUiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                        is OnlineUiState.Error -> item { Text(state.message, color = CrimsonCheck) }
                        is OnlineUiState.Success -> {
                            val watchable = state.data.filter { uid !in it.memberUids }
                            if (watchable.isEmpty()) {
                                item { Text("No live public games currently in progress.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            } else {
                                items(watchable, key = { "spec_${it.id}" }) { room ->
                                    RoomSummaryCard(
                                        room = room,
                                        subtitleOverride = "${room.hostName} vs ${room.guestName} • ${room.movesSan.size} moves",
                                        actionLabel = strings.watchLive
                                    ) { viewModel.spectateRoom(room) }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(strings.addFriend, style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = friendUidInput,
                                        onValueChange = { friendUidInput = it },
                                        label = { Text("Friend User ID") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = friendNameInput,
                                        onValueChange = { friendNameInput = it },
                                        label = { Text("Display Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (friendUidInput.isNotBlank()) {
                                            viewModel.addFriend(friendUidInput, friendNameInput)
                                            friendUidInput = ""
                                            friendNameInput = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("add_friend_submit")
                                ) {
                                    Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.addFriend)
                                }
                            }
                        }
                    }
                    when (val state = friendsState) {
                        OnlineUiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                        is OnlineUiState.Error -> item { Text(state.message, color = CrimsonCheck) }
                        is OnlineUiState.Success -> {
                            val visibleFriends = state.data.filter { it.friendUid !in blockedSet }
                            if (visibleFriends.isEmpty()) {
                                item { Text("Add friends using their Player ID to see online status & challenge them.", style = MaterialTheme.typography.bodyMedium) }
                            } else {
                                items(visibleFriends, key = { it.id }) { friend ->
                                    val dotColor = when (friend.onlineStatus) {
                                        "playing" -> RoyalGold
                                        "online" -> EmeraldAccent
                                        else -> Color.Gray
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                                                Spacer(Modifier.width(10.dp))
                                                Column {
                                                    Text(friend.friendName, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        "${friend.onlineStatus.uppercase()} • ELO ${friend.friendElo} • ${friend.friendUid.take(10)}",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(onClick = { viewModel.blockPlayer(friend.friendUid) }) {
                                                    Icon(Icons.Default.Block, contentDescription = "Block", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                IconButton(onClick = { viewModel.removeFriend(friend.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = CrimsonCheck)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = leaderboardScope == "GLOBAL",
                            onClick = { leaderboardScope = "GLOBAL" },
                            label = { Text("Global") }
                        )
                        FilterChip(
                            selected = leaderboardScope == "REGIONAL",
                            onClick = { leaderboardScope = "REGIONAL" },
                            label = { Text("Regional (${prefs.playerRegion})") }
                        )
                    }
                    when (val state = leaderboardState) {
                        OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is OnlineUiState.Error -> Text(state.message, color = CrimsonCheck)
                        is OnlineUiState.Success -> {
                            val entries = remember(state.data, leaderboardScope, prefs.playerRegion) {
                                if (leaderboardScope == "REGIONAL") {
                                    state.data.filter { it.region.equals(prefs.playerRegion, ignoreCase = true) }
                                } else state.data
                            }
                            if (entries.isEmpty()) {
                                Text("No ranked players in ${prefs.playerRegion} yet.", style = MaterialTheme.typography.bodyMedium)
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
                                    items(entries.withIndex().toList(), key = { it.value.id }) { (idx, entry) ->
                                        val av = PlayerAvatars.byId(entry.avatarId)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (entry.userId == uid) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium, color = RoyalGold, modifier = Modifier.width(34.dp))
                                                    Text(av.glyph, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(end = 8.dp))
                                                    Column {
                                                        Text(entry.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                        Text("${entry.region} • ${entry.wins}W • ${entry.losses}L • ${entry.draws}D", style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                                Text("${entry.eloRating}", style = MaterialTheme.typography.titleLarge, color = RoyalGold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth().clickable { onStartSoloCup() }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Solo Grandmaster Swiss Cup (Offline)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("3 rounds against rising AI masters", style = MaterialTheme.typography.bodyMedium)
                                }
                                Icon(Icons.Default.PlayArrow, contentDescription = "Start")
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("LIVE" to "Live Cup", "WEEKLY" to "Weekly Championship", "MONTHLY" to "Monthly League").forEach { (cat, label) ->
                                    FilterChip(
                                        selected = tourCreateCategory == cat,
                                        onClick = { tourCreateCategory = cat },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = tourTitleInput,
                                    onValueChange = { tourTitleInput = it },
                                    label = { Text("Tournament / League Title") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = {
                                    val leagueLabel = when (tourCreateCategory) {
                                        "WEEKLY" -> "Weekly Championship"
                                        "MONTHLY" -> "Monthly Masters League"
                                        else -> "Live Arena Cup"
                                    }
                                    viewModel.createTournament(tourTitleInput, "5+0", tourCreateCategory, leagueLabel)
                                    tourTitleInput = ""
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Host")
                                }
                            }
                        }
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("ALL" to "All", "LIVE" to "Live", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly").forEach { (cat, label) ->
                                FilterChip(
                                    selected = tourCategoryFilter == cat,
                                    onClick = { tourCategoryFilter = cat },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    when (val state = tournamentsState) {
                        OnlineUiState.Loading -> item { CircularProgressIndicator(Modifier.size(24.dp)) }
                        is OnlineUiState.Error -> item { Text(state.message, color = CrimsonCheck) }
                        is OnlineUiState.Success -> {
                            val list = state.data.filter { tourCategoryFilter == "ALL" || it.category == tourCategoryFilter }
                            if (list.isEmpty()) {
                                item { Text("No open events in this category — host one above!", style = MaterialTheme.typography.bodyMedium) }
                            } else {
                                items(list, key = { it.id }) { tour ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(tour.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${tour.leagueTier} • ${tour.timeControl} • ${tour.participantCount} players • ${tour.prizeCoins} coins",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            Button(onClick = { viewModel.joinTournament(tour.id) }) {
                                                Text("Join")
                                            }
                                        }
                                    }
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
private fun RoomSummaryCard(
    room: OnlineRoom,
    actionLabel: String,
    subtitleOverride: String? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${room.hostName} (${room.timeControl})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitleOverride ?: "Code: ${room.roomCode} • Status: ${room.status}", style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = onClick) { Text(actionLabel) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineLiveMatchView(
    strings: ChessStrings,
    uid: String,
    room: OnlineRoom,
    uiState: ActiveRoomUiState,
    isNetworkOnline: Boolean,
    boardTheme: BoardThemeColors,
    pieceStyle: PieceStyle,
    prefs: UserPreferences,
    onSquareClick: (com.example.chess.engine.Square) -> Unit,
    onConfirmPromo: (com.example.chess.engine.PieceType) -> Unit,
    onDismissPromo: () -> Unit,
    onFlip: () -> Unit,
    onResign: () -> Unit,
    onRematch: () -> Unit,
    onReport: (String, String, String) -> Unit,
    onBlock: (String) -> Unit,
    onCancelWaiting: () -> Unit,
    onBackToLobby: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("fair_play") }
    var reportDetails by remember { mutableStateOf("") }

    val pos = remember(room.fen) { FenCodec.fromFen(room.fen) ?: ChessPosition.initial() }
    val isMember = uid in room.memberUids
    val myColor = if (room.hostUid == uid) ChessColor.WHITE else ChessColor.BLACK
    val isMyTurn = isMember && !uiState.spectating && room.status == "active" && pos.turn == myColor
    val opponentUid = if (room.hostUid == uid) room.guestUid else room.hostUid

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("online_live_match")
    ) {
        val isLandscape = maxWidth > maxHeight
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(modifier = Modifier.weight(0.55f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    ChessBoardView(
                        position = pos,
                        boardTheme = boardTheme,
                        pieceStyle = pieceStyle,
                        selectedSquare = uiState.selectedSquare,
                        legalTargets = uiState.legalTargets,
                        lastMove = null,
                        hintMove = null,
                        flipped = uiState.flipped,
                        showLegalMoves = prefs.showLegalMoves,
                        showCoordinates = prefs.showCoordinates,
                        interactive = isMyTurn,
                        onSquareClick = onSquareClick,
                        showLastMove = prefs.showLastMove,
                        is3DBoard = prefs.is3DBoard,
                        cameraAngle = prefs.cameraAngle,
                        dynamicLighting = prefs.dynamicLighting,
                        modifier = Modifier.fillMaxHeight(0.95f)
                    )
                }
                Column(modifier = Modifier.weight(0.45f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OnlineRoomControlPanel(
                        strings, uid, room, uiState, isMember, isMyTurn, isNetworkOnline, clipboard,
                        prefs.musicEnabled, prefs.soundEnabled,
                        onFlip, onResign, onRematch,
                        onOpenReport = { showReportDialog = true },
                        onCancelWaiting, onBackToLobby, onToggleMusic, onToggleSound
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OnlineRoomControlPanel(
                    strings, uid, room, uiState, isMember, isMyTurn, isNetworkOnline, clipboard,
                    prefs.musicEnabled, prefs.soundEnabled,
                    onFlip, onResign, onRematch,
                    onOpenReport = { showReportDialog = true },
                    onCancelWaiting, onBackToLobby, onToggleMusic, onToggleSound
                )
                ChessBoardView(
                    position = pos,
                    boardTheme = boardTheme,
                    pieceStyle = pieceStyle,
                    selectedSquare = uiState.selectedSquare,
                    legalTargets = uiState.legalTargets,
                    lastMove = null,
                    hintMove = null,
                    flipped = uiState.flipped,
                    showLegalMoves = prefs.showLegalMoves,
                    showCoordinates = prefs.showCoordinates,
                    interactive = isMyTurn,
                    onSquareClick = onSquareClick,
                    showLastMove = prefs.showLastMove,
                    is3DBoard = prefs.is3DBoard,
                    cameraAngle = prefs.cameraAngle,
                    dynamicLighting = prefs.dynamicLighting,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (uiState.pendingPromotion != null) {
        PromotionPickerDialog(
            color = myColor,
            pieceStyle = pieceStyle,
            onSelect = onConfirmPromo,
            onDismiss = onDismissPromo
        )
    }

    if (showReportDialog && opponentUid.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Fair-Play & Safety") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Report or block opponent:", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("fair_play" to "Engine Abuse", "stalling" to "Stalling", "abuse" to "Harassment").forEach { (key, lbl) ->
                            FilterChip(selected = reportReason == key, onClick = { reportReason = key }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Optional details") },
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReport(opponentUid, reportReason, reportDetails)
                    showReportDialog = false
                }) { Text("Submit Report") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onBlock(opponentUid)
                        showReportDialog = false
                    }) { Text("Block Player", color = CrimsonCheck) }
                    TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineRoomControlPanel(
    strings: ChessStrings,
    uid: String,
    room: OnlineRoom,
    uiState: ActiveRoomUiState,
    isMember: Boolean,
    isMyTurn: Boolean,
    isNetworkOnline: Boolean,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    onFlip: () -> Unit,
    onResign: () -> Unit,
    onRematch: () -> Unit,
    onOpenReport: () -> Unit,
    onCancelWaiting: () -> Unit,
    onBackToLobby: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${room.hostName} vs ${room.guestName.ifBlank { "..." }}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleMusic, modifier = Modifier.testTag("online_music_toggle")) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = strings.backgroundMusicLabel,
                            tint = if (musicEnabled) RoyalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("online_sound_toggle")) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = strings.soundEffects,
                            tint = if (soundEnabled) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RoyalGold.copy(alpha = 0.2f),
                        modifier = Modifier.clickable { clipboard.setText(AnnotatedString(room.roomCode)) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(room.roomCode, style = MaterialTheme.typography.labelMedium, color = RoyalGold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = RoyalGold, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (uiState.spectating) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF38DDF2).copy(alpha = 0.2f)) {
                        Text("SPECTATOR MODE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38DDF2), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Fair-Play: ${room.fairPlayStatus}", style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
                }
                if (!isNetworkOnline) {
                    Text("Reconnecting...", style = MaterialTheme.typography.labelSmall, color = CrimsonCheck)
                }
            }

            Text(
                text = when {
                    uiState.spectating -> "Watching live • ${room.status.uppercase()}"
                    room.status == "waiting" -> strings.waitingForOpponent
                    room.status == "finished" -> "${room.resultReason} • ${if (room.winnerUid == uid) "Victory!" else if (room.winnerUid.isBlank()) "Draw" else "Opponent won"}"
                    else -> if (isMyTurn) strings.yourTurn else strings.opponentTurn
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (isMyTurn) EmeraldAccent else MaterialTheme.colorScheme.primary
            )

            if (uiState.infoBanner != null) {
                Text(uiState.infoBanner, style = MaterialTheme.typography.labelSmall, color = EmeraldAccent)
            }
            if (uiState.errorBanner != null) {
                Text(uiState.errorBanner, style = MaterialTheme.typography.labelSmall, color = CrimsonCheck)
            }

            if (room.movesSan.isNotEmpty()) {
                Text(
                    text = room.movesSan.takeLast(12).joinToString(" "),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onFlip) {
                    Icon(Icons.Default.FlipCameraAndroid, contentDescription = strings.flipBoard, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.flipBoard)
                }
                if (isMember && room.status == "waiting" && room.hostUid == uid) {
                    Button(
                        onClick = onCancelWaiting,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonCheck)
                    ) { Text(strings.cancelRoom) }
                } else if (isMember && !uiState.spectating && room.status == "active") {
                    Button(
                        onClick = onResign,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonCheck)
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.resign)
                    }
                } else {
                    if (isMember && room.status == "finished" && room.guestUid.isNotBlank()) {
                        Button(
                            onClick = onRematch,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.rematch)
                        }
                    }
                    Button(onClick = onBackToLobby) { Text("Back to Lobby") }
                }
                if (isMember && room.guestUid.isNotBlank()) {
                    OutlinedButton(onClick = onOpenReport) {
                        Icon(Icons.Default.Report, contentDescription = "Report", modifier = Modifier.size(16.dp), tint = CrimsonCheck)
                        Spacer(Modifier.width(4.dp))
                        Text("Safety")
                    }
                }
            }
        }
    }
}
