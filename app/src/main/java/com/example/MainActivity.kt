package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.chess.audio.BackgroundMusicManager
import com.example.chess.audio.SoundEffectsManager
import com.example.chess.audio.VoiceCoachSpeaker
import com.example.chess.auth.attemptAutoSignIn
import com.example.chess.auth.authStateFlow
import com.example.chess.auth.signOut
import com.example.chess.data.local.ChessRoomDatabase
import com.example.chess.data.local.SettingsDataStore
import com.example.chess.data.remote.OnlineChessRepository
import com.example.chess.engine.AiDifficulty
import com.example.chess.engine.ChessColor
import com.example.chess.engine.TimeControlPreset
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.StringsProvider
import com.example.chess.ui.screens.HomeDashboardScreen
import com.example.chess.ui.screens.LearnChessScreen
import com.example.chess.ui.screens.MatchHistoryScreen
import com.example.chess.ui.screens.MatchSetupScreen
import com.example.chess.ui.screens.OfflineChessPlayScreen
import com.example.chess.ui.screens.OnboardingScreen
import com.example.chess.ui.screens.OnlineArenaGateScreen
import com.example.chess.ui.screens.ProfileScreen
import com.example.chess.ui.screens.PuzzlesScreen
import com.example.chess.ui.screens.SettingsScreen
import com.example.chess.ui.screens.SplashScreen
import com.example.chess.ui.screens.ThemeStoreScreen
import com.example.chess.viewmodel.AppHubViewModel
import com.example.chess.viewmodel.OfflineGameViewModel
import com.example.chess.viewmodel.OfflinePlayMode
import com.example.ui.theme.BoardCameraAngle
import com.example.ui.theme.BoardThemes
import com.example.ui.theme.GameOfChessTheme
import com.example.ui.theme.PieceStyle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val PLAY_SETUP = "play_setup"
    const val OFFLINE_GAME = "offline_game"
    const val PUZZLES = "puzzles"
    const val LEARN = "learn"
    const val ONLINE = "online"
    const val PROFILE = "profile"
    const val HISTORY = "history"
    const val THEMES = "themes"
    const val SETTINGS = "settings"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameOfChessRoot()
        }
    }
}

@Composable
fun GameOfChessRoot() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val soundManager = remember(context) { SoundEffectsManager(context.applicationContext) }
    val musicManager = remember(context) { BackgroundMusicManager() }
    val voiceCoach = remember(context) { VoiceCoachSpeaker(context.applicationContext) }

    DisposableEffect(lifecycleOwner, musicManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> musicManager.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE -> musicManager.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            musicManager.release()
        }
    }

    val hubViewModel: AppHubViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val db = ChessRoomDatabase.getInstance(app)
                AppHubViewModel(
                    dao = db.chessDao(),
                    prefs = SettingsDataStore(app),
                    soundManager = soundManager,
                    musicManager = musicManager,
                    voiceCoach = voiceCoach
                )
            }
        }
    )

    val gameViewModel: OfflineGameViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val db = ChessRoomDatabase.getInstance(app)
                OfflineGameViewModel(
                    dao = db.chessDao(),
                    soundManager = soundManager,
                    voiceCoach = voiceCoach
                )
            }
        }
    )

    val prefs by hubViewModel.userPreferences.collectAsStateWithLifecycle()
    val stats by hubViewModel.localStats.collectAsStateWithLifecycle()
    val ongoingMatch by hubViewModel.latestOngoingMatch.collectAsStateWithLifecycle()
    val allMatches by hubViewModel.allSavedMatches.collectAsStateWithLifecycle()
    val solvedPuzzles by hubViewModel.solvedPuzzleIds.collectAsStateWithLifecycle()
    val completedLessons by hubViewModel.completedLessonIds.collectAsStateWithLifecycle()
    val gameState by gameViewModel.state.collectAsStateWithLifecycle()

    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(
        prefs.autoFlipLocal2P,
        prefs.voiceCoachEnabled,
        prefs.practiceCoachMode,
        prefs.language,
        stats.eloRating
    ) {
        gameViewModel.autoFlipLocal2P = prefs.autoFlipLocal2P
        gameViewModel.voiceCoachEnabled = prefs.voiceCoachEnabled
        gameViewModel.practiceCoachEnabled = prefs.practiceCoachMode
        gameViewModel.activeLanguage = prefs.language
        gameViewModel.playerEloRating = stats.eloRating
    }

    LaunchedEffect(Unit) {
        val cm = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = cm,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    LaunchedEffect(currentUser?.uid, prefs.pendingCloudDataWipe) {
        if (currentUser != null && prefs.pendingCloudDataWipe) {
            runCatching {
                val repo = OnlineChessRepository(
                    FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                )
                repo.deleteCloudAccountData()
            }
            hubViewModel.markCloudDataWipeDone()
        }
    }

    val strings = remember(prefs.language) { StringsProvider.get(prefs.language) }
    val boardTheme = remember(prefs.boardThemeId) { BoardThemes.byId(prefs.boardThemeId) }
    val pieceStyle = remember(prefs.pieceStyleId) { PieceStyle.byId(prefs.pieceStyleId) }

    GameOfChessTheme(themeMode = prefs.themeMode) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: Routes.SPLASH

        var setupMode by remember { mutableStateOf(OfflinePlayMode.AI) }

        val topLevelTabs = remember(strings) {
            listOf(
                NavTabItem(Routes.HOME, strings.navHome, Icons.Default.Home, "nav_home"),
                NavTabItem(Routes.PLAY_SETUP, strings.navPlay, Icons.Default.SportsEsports, "nav_play"),
                NavTabItem(Routes.PUZZLES, strings.navPuzzles, Icons.Default.Extension, "nav_puzzles"),
                NavTabItem(Routes.LEARN, strings.navLearn, Icons.Default.School, "nav_learn"),
                NavTabItem(Routes.ONLINE, strings.navOnline, Icons.Default.Public, "nav_online"),
                NavTabItem(Routes.PROFILE, strings.navProfile, Icons.Default.Person, "nav_profile")
            )
        }

        val showNavChrome = currentRoute !in setOf(Routes.SPLASH, Routes.ONBOARDING)

        fun navigateTopLevel(route: String) {
            val targetRoute = if (route == Routes.PLAY_SETUP &&
                gameState.status == com.example.chess.engine.GameStatus.ONGOING &&
                gameState.moves.isNotEmpty()
            ) {
                Routes.OFFLINE_GAME
            } else {
                route
            }
            if (currentRoute == targetRoute) return
            if (route == Routes.PLAY_SETUP && currentRoute == Routes.OFFLINE_GAME) return

            if (targetRoute == Routes.HOME) {
                val poppedToHome = navController.popBackStack(Routes.HOME, inclusive = false)
                if (!poppedToHome) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } else {
                val homeInStack = runCatching { navController.getBackStackEntry(Routes.HOME) }.isSuccess
                navController.navigate(targetRoute) {
                    if (homeInStack) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    } else {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                    launchSingleTop = true
                }
            }
        }

        if (showNavChrome && currentRoute != Routes.HOME) {
            BackHandler {
                navigateTopLevel(Routes.HOME)
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isHorizontalLayout = showNavChrome && maxWidth > maxHeight
                val showBottomBar = showNavChrome && !isHorizontalLayout

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route ||
                                        (tab.route == Routes.PLAY_SETUP && currentRoute == Routes.OFFLINE_GAME)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isHorizontalLayout) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.weight(0.2f))
                                topLevelTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route ||
                                        (tab.route == Routes.PLAY_SETUP && currentRoute == Routes.OFFLINE_GAME)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        alwaysShowLabel = true,
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            AppNavHost(
                                navController = navController,
                                prefs = prefs,
                                strings = strings,
                                stats = stats,
                                ongoingMatch = ongoingMatch,
                                allMatches = allMatches,
                                solvedPuzzles = solvedPuzzles,
                                completedLessons = completedLessons,
                                gameState = gameState,
                                boardTheme = boardTheme,
                                pieceStyle = pieceStyle,
                                setupMode = setupMode,
                                currentUser = currentUser,
                                soundManager = soundManager,
                                onUpdateSetupMode = { setupMode = it },
                                onNavigateTopLevel = ::navigateTopLevel,
                                hubViewModel = hubViewModel,
                                gameViewModel = gameViewModel,
                                onResetAllGameData = {
                                    hubViewModel.clearAllLocalData(context.cacheDir)
                                    gameViewModel.resetToCleanState()
                                    if (Firebase.auth.currentUser != null) {
                                        scope.launch {
                                            runCatching {
                                                val repo = OnlineChessRepository(
                                                    FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                                                )
                                                repo.deleteCloudAccountData()
                                            }
                                        }
                                    }
                                },
                                onSignOut = {
                                    val cm = CredentialManager.create(context)
                                    signOut(cm, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    navController: androidx.navigation.NavHostController,
    prefs: com.example.chess.data.local.UserPreferences,
    strings: com.example.chess.localization.ChessStrings,
    stats: com.example.chess.data.local.LocalStatsEntity,
    ongoingMatch: com.example.chess.data.local.SavedMatchEntity?,
    allMatches: List<com.example.chess.data.local.SavedMatchEntity>,
    solvedPuzzles: Set<String>,
    completedLessons: Set<String>,
    gameState: com.example.chess.viewmodel.OfflineGameState,
    boardTheme: com.example.ui.theme.BoardThemeColors,
    pieceStyle: PieceStyle,
    setupMode: OfflinePlayMode,
    currentUser: com.google.firebase.auth.FirebaseUser?,
    soundManager: SoundEffectsManager,
    onUpdateSetupMode: (OfflinePlayMode) -> Unit,
    onNavigateTopLevel: (String) -> Unit,
    hubViewModel: AppHubViewModel,
    gameViewModel: OfflineGameViewModel,
    onResetAllGameData: () -> Unit,
    onSignOut: () -> Unit
) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(strings = strings) {
                val target = if (prefs.onboardingCompleted) Routes.HOME else Routes.ONBOARDING
                navController.navigate(target) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                strings = strings,
                currentLanguage = prefs.language,
                onLanguageChange = { hubViewModel.setLanguage(it) },
                onComplete = {
                    hubViewModel.completeOnboarding()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeDashboardScreen(
                strings = strings,
                language = prefs.language,
                stats = stats,
                ongoingMatch = ongoingMatch,
                onToggleLanguage = {
                    val next = if (prefs.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                    hubViewModel.setLanguage(next)
                },
                onClaimDailyReward = { hubViewModel.claimDailyReward() },
                onResumeMatch = { saved ->
                    gameViewModel.resumeSavedMatch(saved)
                    navController.navigate(Routes.OFFLINE_GAME) { launchSingleTop = true }
                },
                onPlayVsAi = {
                    onUpdateSetupMode(OfflinePlayMode.AI)
                    onNavigateTopLevel(Routes.PLAY_SETUP)
                },
                onPassAndPlay = {
                    onUpdateSetupMode(OfflinePlayMode.LOCAL_2P)
                    onNavigateTopLevel(Routes.PLAY_SETUP)
                },
                onOpenOnline = { onNavigateTopLevel(Routes.ONLINE) },
                onOpenPuzzles = { onNavigateTopLevel(Routes.PUZZLES) },
                onOpenLearn = { onNavigateTopLevel(Routes.LEARN) },
                onOpenTournaments = {
                    gameViewModel.startNewMatch(
                        mode = OfflinePlayMode.TOURNAMENT_CUP,
                        difficulty = AiDifficulty.EASY,
                        playerSide = ChessColor.WHITE,
                        timeControl = TimeControlPreset.PRESETS[4],
                        tournamentRound = 1,
                        tournamentScore = 0
                    )
                    navController.navigate(Routes.OFFLINE_GAME) { launchSingleTop = true }
                },
                onOpenHistory = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } },
                onOpenThemes = { navController.navigate(Routes.THEMES) { launchSingleTop = true } },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) { launchSingleTop = true } },
                musicEnabled = prefs.musicEnabled,
                onToggleMusic = { hubViewModel.setMusicEnabled(!prefs.musicEnabled) }
            )
        }
        composable(Routes.PLAY_SETUP) {
            MatchSetupScreen(
                strings = strings,
                language = prefs.language,
                initialMode = setupMode,
                onStartMatch = { mode, diff, personality, side, tc, fen, thinkMs ->
                    gameViewModel.startNewMatch(
                        mode = mode,
                        difficulty = diff,
                        personality = personality,
                        playerSide = side,
                        timeControl = tc,
                        initialFen = fen,
                        aiCustomThinkMs = thinkMs
                    )
                    navController.navigate(Routes.OFFLINE_GAME) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.OFFLINE_GAME) {
            OfflineChessPlayScreen(
                strings = strings,
                language = prefs.language,
                state = gameState,
                boardTheme = boardTheme,
                pieceStyle = pieceStyle,
                prefs = prefs,
                onSquareClick = { gameViewModel.onSquareClicked(it) },
                onConfirmPromotion = { gameViewModel.confirmPromotion(it) },
                onDismissPromotion = { gameViewModel.dismissPromotion() },
                onUndo = { gameViewModel.undoMove() },
                onRedo = { gameViewModel.redoMove() },
                onHint = { gameViewModel.requestHint() },
                onFlip = { gameViewModel.toggleFlipBoard() },
                onResign = { gameViewModel.resignMatch() },
                onOfferDraw = { gameViewModel.offerOrAcceptDraw() },
                onRematch = {
                    gameViewModel.startNewMatch(
                        mode = gameState.mode,
                        difficulty = gameState.aiDifficulty,
                        personality = gameState.aiPersonality,
                        playerSide = gameState.playerSide,
                        timeControl = gameState.timeControl
                    )
                },
                onAnalyze = { gameViewModel.analyzeCurrentMatch() },
                onSelectReplayPly = { gameViewModel.setReplayPly(it) },
                onExportPgn = { gameViewModel.exportCurrentPgn() },
                onExportFen = { gameViewModel.exportCurrentFen() },
                onTogglePracticeCoach = { enabled ->
                    hubViewModel.setPracticeCoachMode(enabled)
                    if (enabled) gameViewModel.refreshCoachingAsync()
                },
                onSpeakCoachTip = { gameViewModel.speakCoachTip() },
                onToggleCameraAngle = {
                    val angles = BoardCameraAngle.entries
                    val next = angles[(angles.indexOf(prefs.cameraAngle) + 1) % angles.size]
                    hubViewModel.setCameraAngle(next)
                },
                onToggleMusic = { hubViewModel.setMusicEnabled(!prefs.musicEnabled) },
                onToggleSound = { hubViewModel.setSoundEnabled(!prefs.soundEnabled) },
                onDismissCelebration = { gameViewModel.dismissCelebration() },
                onAdvanceTournamentRound = if (gameState.mode == OfflinePlayMode.TOURNAMENT_CUP) {
                    {
                        val nextRound = (gameState.tournamentRound + 1).coerceAtMost(3)
                        val nextDiff = when (nextRound) {
                            2 -> AiDifficulty.MEDIUM
                            else -> AiDifficulty.HARD
                        }
                        gameViewModel.startNewMatch(
                            mode = OfflinePlayMode.TOURNAMENT_CUP,
                            difficulty = nextDiff,
                            playerSide = if (nextRound % 2 == 0) ChessColor.BLACK else ChessColor.WHITE,
                            timeControl = gameState.timeControl,
                            tournamentRound = nextRound,
                            tournamentScore = gameState.tournamentScore
                        )
                    }
                } else null
            )
        }
        composable(Routes.PUZZLES) {
            PuzzlesScreen(
                strings = strings,
                language = prefs.language,
                puzzleRating = stats.puzzleRating,
                solvedIds = solvedPuzzles,
                boardTheme = boardTheme,
                pieceStyle = pieceStyle,
                showLegalMoves = prefs.showLegalMoves,
                showCoordinates = prefs.showCoordinates,
                prefs = prefs,
                onPuzzleSolved = { hubViewModel.recordPuzzleSolved(it) }
            )
        }
        composable(Routes.LEARN) {
            LearnChessScreen(
                strings = strings,
                language = prefs.language,
                completedLessonIds = completedLessons,
                boardTheme = boardTheme,
                pieceStyle = pieceStyle,
                showLegalMoves = prefs.showLegalMoves,
                showCoordinates = prefs.showCoordinates,
                prefs = prefs,
                onLessonCompleted = { hubViewModel.recordLessonCompleted(it) }
            )
        }
        composable(Routes.ONLINE) {
            OnlineArenaGateScreen(
                strings = strings,
                currentUser = currentUser,
                boardTheme = boardTheme,
                pieceStyle = pieceStyle,
                prefs = prefs,
                stats = stats,
                soundManager = soundManager,
                onStartSoloCup = {
                    gameViewModel.startNewMatch(
                        mode = OfflinePlayMode.TOURNAMENT_CUP,
                        difficulty = AiDifficulty.EASY,
                        playerSide = ChessColor.WHITE,
                        timeControl = TimeControlPreset.PRESETS[4],
                        tournamentRound = 1,
                        tournamentScore = 0
                    )
                    navController.navigate(Routes.OFFLINE_GAME) { launchSingleTop = true }
                },
                onSignOut = onSignOut,
                onToggleMusic = { hubViewModel.setMusicEnabled(!prefs.musicEnabled) },
                onToggleSound = { hubViewModel.setSoundEnabled(!prefs.soundEnabled) }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                strings = strings,
                language = prefs.language,
                stats = stats,
                solvedPuzzlesCount = solvedPuzzles.size,
                completedLessonsCount = completedLessons.size,
                onUpdatePlayerName = { hubViewModel.updatePlayerName(it) },
                onClaimSeasonTier = { hubViewModel.claimSeasonalTier(it) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } },
                onOpenThemes = { navController.navigate(Routes.THEMES) { launchSingleTop = true } },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) { launchSingleTop = true } }
            )
        }
        composable(Routes.HISTORY) {
            MatchHistoryScreen(
                strings = strings,
                matches = allMatches,
                onOpenOrReplayMatch = { saved ->
                    gameViewModel.resumeSavedMatch(saved)
                    navController.navigate(Routes.OFFLINE_GAME) { launchSingleTop = true }
                },
                onDeleteMatch = { hubViewModel.deleteSavedMatch(it) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.THEMES) {
            ThemeStoreScreen(
                strings = strings,
                language = prefs.language,
                prefs = prefs,
                stats = stats,
                onSelectOrUnlockBoard = { hubViewModel.selectOrUnlockBoardTheme(it) },
                onSelectOrUnlockPiece = { hubViewModel.selectOrUnlockPieceStyle(it) },
                onSelectOrUnlockBackground = { hubViewModel.selectOrUnlockBackground(it) },
                onSelectOrUnlockAvatar = { hubViewModel.selectOrUnlockAvatar(it) },
                onSelectOrUnlockFrame = { hubViewModel.selectOrUnlockFrame(it) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                strings = strings,
                prefs = prefs,
                onLanguageChange = { hubViewModel.setLanguage(it) },
                onThemeModeChange = { hubViewModel.setThemeMode(it) },
                onSoundChange = { hubViewModel.setSoundEnabled(it) },
                onMusicChange = { hubViewModel.setMusicEnabled(it) },
                onMusicTrackChange = { hubViewModel.setMusicTrack(it) },
                onMusicVolumeChange = { hubViewModel.setMusicVolume(it) },
                onSfxVolumeChange = { hubViewModel.setSfxVolume(it) },
                onHapticsChange = { hubViewModel.setHapticsEnabled(it) },
                onLegalMovesChange = { hubViewModel.setShowLegalMoves(it) },
                onLastMoveChange = { hubViewModel.setShowLastMove(it) },
                onCoordinatesChange = { hubViewModel.setShowCoordinates(it) },
                onIs3DBoardChange = { hubViewModel.setIs3DBoard(it) },
                onCameraAngleChange = { hubViewModel.setCameraAngle(it) },
                onDynamicLightingChange = { hubViewModel.setDynamicLighting(it) },
                onLeftHandedChange = { hubViewModel.setLeftHandedControls(it) },
                onAutoFlip2PChange = { hubViewModel.setAutoFlipLocal2P(it) },
                onClockStyleChange = { hubViewModel.setClockStyle(it) },
                onSoundPackChange = { hubViewModel.setSoundPack(it) },
                onVoiceCoachChange = { hubViewModel.setVoiceCoachEnabled(it) },
                onPracticeCoachChange = { hubViewModel.setPracticeCoachMode(it) },
                onRegionChange = { hubViewModel.setPlayerRegion(it) },
                onClearLocalData = onResetAllGameData,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
