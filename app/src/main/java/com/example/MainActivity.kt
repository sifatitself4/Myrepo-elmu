package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ProposalChoice
import com.example.data.SifatAiRepository
import com.example.data.UniverseConfig
import com.example.data.UniverseRepository
import com.example.media.AiVoiceSpeaker
import com.example.media.AmbientMusicPlayer
import com.example.media.PrivateVoicePlayer
import com.example.security.authStateFlow
import com.example.security.configureAppCheck
import com.example.security.isVerifiedAdminUser
import com.example.security.signOutUser
import com.example.ui.chapters.AdminStudioScreen
import com.example.ui.chapters.AnniversaryCountdownScreen
import com.example.ui.chapters.DateProposalScreen
import com.example.ui.chapters.FinalGalaxyScreen
import com.example.ui.chapters.MarriageProposalScreen
import com.example.ui.chapters.MemoryMuseumScreen
import com.example.ui.chapters.MissYouModeScreen
import com.example.ui.chapters.OurFutureScreen
import com.example.ui.chapters.PlanOurDateScreen
import com.example.ui.chapters.RelationshipQuizScreen
import com.example.ui.chapters.SevenDoorsScreen
import com.example.ui.chapters.SifatAiScreen
import com.example.ui.chapters.SurpriseMeScreen
import com.example.ui.chapters.TenThousandKissesScreen
import com.example.ui.chapters.VirtualHugScreen
import com.example.ui.chapters.VoiceOfSifatScreen
import com.example.ui.chapters.WelcomeScreen
import com.example.ui.components.AuthScreen
import com.example.ui.components.ChapterMapSheet
import com.example.ui.components.RomanticUniverseBackdrop
import com.example.ui.components.UniverseChapter
import com.example.ui.components.UniverseTopBar
import com.example.ui.state.UiState
import com.example.ui.state.UniverseViewModel
import com.example.ui.theme.NourinverseTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_CHAPTER = "chapter/{chapterNumber}"
const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            NourinverseTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates automatically */ })
    } else {
        key(user.uid) {
            val viewModel: UniverseViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        UniverseViewModel(
                            repository = UniverseRepository(db, auth),
                            aiRepository = SifatAiRepository(),
                            currentUserId = user.uid,
                            isVerifiedAdmin = user.isVerifiedAdminUser()
                        )
                    }
                }
            )
            NourinverseShell(viewModel = viewModel)
        }
    }
}

@Composable
fun NourinverseShell(viewModel: UniverseViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val musicPlayer = remember { AmbientMusicPlayer() }
    val voicePlayer = remember(context) { PrivateVoicePlayer(context) }
    val aiSpeaker = remember(context) { AiVoiceSpeaker(context) }

    DisposableEffect(Unit) {
        onDispose {
            musicPlayer.release()
            voicePlayer.stop()
            aiSpeaker.release()
        }
    }

    val isMusicPlaying by musicPlayer.isPlaying.collectAsStateWithLifecycle()
    val playingVoiceId by voicePlayer.playingId.collectAsStateWithLifecycle()

    val configState by viewModel.universeConfigState.collectAsStateWithLifecycle()
    val memoriesState by viewModel.memoriesState.collectAsStateWithLifecycle()
    val surprisesState by viewModel.surprisesState.collectAsStateWithLifecycle()
    val voicesState by viewModel.voicesState.collectAsStateWithLifecycle()
    val aiMemoriesState by viewModel.aiMemoriesState.collectAsStateWithLifecycle()
    val progressState by viewModel.userProgressState.collectAsStateWithLifecycle()
    val datePlanState by viewModel.datePlanState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val userAiNotesState by viewModel.userAiNotesState.collectAsStateWithLifecycle()

    val selectedPersonality by viewModel.selectedPersonality.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val statusFeedback by viewModel.statusFeedback.collectAsStateWithLifecycle()
    val adminPreviewAsVisitor by viewModel.adminPreviewAsVisitor.collectAsStateWithLifecycle()
    val adminSessionVerified by viewModel.adminSessionVerified.collectAsStateWithLifecycle()

    val config = (configState as? UiState.Success)?.data ?: UniverseConfig()
    val memories = (memoriesState as? UiState.Success)?.data ?: emptyList()
    val surprises = (surprisesState as? UiState.Success)?.data ?: emptyList()
    val voices = (voicesState as? UiState.Success)?.data ?: emptyList()
    val aiMemories = (aiMemoriesState as? UiState.Success)?.data ?: emptyList()
    val progress = (progressState as? UiState.Success)?.data
    val datePlan = (datePlanState as? UiState.Success)?.data
    val chatMessages = (chatMessagesState as? UiState.Success)?.data ?: emptyList()
    val userAiNotes = (userAiNotesState as? UiState.Success)?.data ?: emptyList()

    val reducedMotion = progress?.reducedMotion ?: false
    val visitCount = progress?.visitCount ?: 1L
    val aiMemoryEnabled = progress?.aiMemoryEnabled ?: true
    val aiVoiceOutputEnabled = progress?.aiVoiceOutputEnabled ?: false
    val showAdminEntry = viewModel.isVerifiedAdmin && !adminPreviewAsVisitor

    var showChapterMap by remember { mutableStateOf(false) }

    LaunchedEffect(statusFeedback) {
        statusFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusFeedback()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isAdminScreen = currentRoute == ROUTE_ADMIN
    val activeChapterNum = navBackStackEntry?.arguments?.getInt("chapterNumber") ?: 1
    val activeChapter = UniverseChapter.entries.firstOrNull { it.number == activeChapterNum }
        ?: UniverseChapter.WELCOME

    fun navigateToChapter(chapter: UniverseChapter) {
        viewModel.updateCurrentChapter(chapter.number)
        navController.navigate("chapter/${chapter.number}") {
            launchSingleTop = true
        }
    }

    RomanticUniverseBackdrop(reducedMotion = reducedMotion) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                UniverseTopBar(
                    chapter = activeChapter,
                    isAdminScreen = isAdminScreen,
                    isMusicPlaying = isMusicPlaying,
                    onToggleMusic = { musicPlayer.toggle() },
                    onBack = if (navController.previousBackStackEntry != null) {
                        { navController.popBackStack() }
                    } else null,
                    onOpenMap = { showChapterMap = true },
                    onOpenAdmin = if (showAdminEntry) {
                        {
                            navController.navigate(ROUTE_ADMIN) {
                                launchSingleTop = true
                            }
                        }
                    } else null
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "chapter/1"
                ) {
                    composable(
                        route = ROUTE_CHAPTER,
                        arguments = listOf(navArgument("chapterNumber") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val chNum = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
                        val chapter = UniverseChapter.entries.firstOrNull { it.number == chNum }
                            ?: UniverseChapter.WELCOME

                        when (chapter) {
                            UniverseChapter.WELCOME -> WelcomeScreen(
                                welcomeSubtitle = config.welcomeSubtitle,
                                visitCount = visitCount,
                                reducedMotion = reducedMotion,
                                onEnterUniverse = { navigateToChapter(UniverseChapter.KISSES) },
                                onJumpToSifatAi = { navigateToChapter(UniverseChapter.SIFAT_AI) }
                            )

                            UniverseChapter.KISSES -> TenThousandKissesScreen(
                                initialKisses = (progress?.kissesCount ?: 0L).toInt(),
                                reducedMotion = reducedMotion,
                                onProgressSaved = { viewModel.saveKissesProgress(it) },
                                onNextChapter = { navigateToChapter(UniverseChapter.DATE_PROPOSAL) }
                            )

                            UniverseChapter.DATE_PROPOSAL -> DateProposalScreen(
                                alreadyAccepted = progress?.dateProposalAccepted ?: false,
                                reducedMotion = reducedMotion,
                                onAcceptDate = { viewModel.acceptDateProposal() },
                                onNextChapter = { navigateToChapter(UniverseChapter.PLAN_DATE) }
                            )

                            UniverseChapter.PLAN_DATE -> PlanOurDateScreen(
                                existingPlan = datePlan,
                                onSaveDatePlan = { date, time, loc, act, notes, conf ->
                                    viewModel.saveDatePlan(date, time, loc, act, notes, conf)
                                },
                                onNextChapter = { navigateToChapter(UniverseChapter.MARRIAGE_PROPOSAL) }
                            )

                            UniverseChapter.MARRIAGE_PROPOSAL -> MarriageProposalScreen(
                                savedChoice = ProposalChoice.fromRaw(progress?.proposalChoice ?: ""),
                                proposalLetter = config.proposalLetter,
                                reducedMotion = reducedMotion,
                                isMusicPlaying = isMusicPlaying,
                                onToggleMusic = { musicPlayer.toggle() },
                                onSelectChoice = { viewModel.saveProposalChoice(it) },
                                onNextChapter = { navigateToChapter(UniverseChapter.OUR_FUTURE) }
                            )

                            UniverseChapter.OUR_FUTURE -> OurFutureScreen(
                                onNextChapter = { navigateToChapter(UniverseChapter.QUIZ) }
                            )

                            UniverseChapter.QUIZ -> RelationshipQuizScreen(
                                bestScore = progress?.quizBestScore ?: 0L,
                                onQuizCompleted = { viewModel.saveQuizScore(it) },
                                onNextChapter = { navigateToChapter(UniverseChapter.MEMORY_MUSEUM) }
                            )

                            UniverseChapter.MEMORY_MUSEUM -> MemoryMuseumScreen(
                                memories = memories.filter { it.published || showAdminEntry },
                                isAdmin = showAdminEntry,
                                playingAudioId = playingVoiceId,
                                onToggleMemoryAudio = { item ->
                                    voicePlayer.togglePlay("mem_${item.id}", item.audioData) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                                onNextChapter = { navigateToChapter(UniverseChapter.SEVEN_DOORS) }
                            )

                            UniverseChapter.SEVEN_DOORS -> SevenDoorsScreen(
                                customSurprises = surprises.filter { it.published },
                                musicTrackTitle = config.musicTrackTitle,
                                isMusicPlaying = isMusicPlaying,
                                onToggleMusic = { musicPlayer.toggle() },
                                onNextChapter = { navigateToChapter(UniverseChapter.SIFAT_AI) }
                            )

                            UniverseChapter.SIFAT_AI -> SifatAiScreen(
                                messages = chatMessages,
                                selectedMode = selectedPersonality,
                                streamState = aiStreamState,
                                aiMemoryEnabled = aiMemoryEnabled,
                                aiVoiceOutputEnabled = aiVoiceOutputEnabled,
                                approvedMemories = aiMemories.filter { it.approvedForAi },
                                userNotes = userAiNotes,
                                onSelectMode = { viewModel.setPersonalityMode(it) },
                                onSendMessage = { msg ->
                                    viewModel.sendChatToSifatAi(msg) { reply ->
                                        if (aiVoiceOutputEnabled) aiSpeaker.speak(reply)
                                    }
                                },
                                onRequestSurprise = {
                                    viewModel.requestAiSurpriseMessage { reply ->
                                        if (aiVoiceOutputEnabled) aiSpeaker.speak(reply)
                                    }
                                },
                                onRetryFailed = { failedPrompt ->
                                    viewModel.sendChatToSifatAi(failedPrompt) { reply ->
                                        if (aiVoiceOutputEnabled) aiSpeaker.speak(reply)
                                    }
                                },
                                onClearHistory = { viewModel.clearChatHistory() },
                                onToggleMemoryEnabled = { viewModel.setAiMemoryEnabled(it) },
                                onToggleVoiceOutput = { enabled ->
                                    viewModel.setAiVoiceOutputEnabled(enabled)
                                    if (!enabled) aiSpeaker.stop()
                                },
                                onDeleteUserNote = { viewModel.deleteUserAiNote(it) },
                                onDismissError = { viewModel.dismissAiError() },
                                onNextChapter = { navigateToChapter(UniverseChapter.VOICE_OF_SIFAT) }
                            )

                            UniverseChapter.VOICE_OF_SIFAT -> VoiceOfSifatScreen(
                                voices = voices.filter { it.published },
                                playingVoiceId = playingVoiceId,
                                onTogglePlayVoice = { item ->
                                    voicePlayer.togglePlay(item.id, item.audioData) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                onNextChapter = { navigateToChapter(UniverseChapter.VIRTUAL_HUG) }
                            )

                            UniverseChapter.VIRTUAL_HUG -> VirtualHugScreen(
                                reducedMotion = reducedMotion,
                                onHugPressedSound = { musicPlayer.playSoftChime() },
                                onNextChapter = { navigateToChapter(UniverseChapter.SURPRISE_ME) }
                            )

                            UniverseChapter.SURPRISE_ME -> SurpriseMeScreen(
                                adminSurprises = surprises.filter { it.published },
                                onNextChapter = { navigateToChapter(UniverseChapter.MISS_YOU) }
                            )

                            UniverseChapter.MISS_YOU -> MissYouModeScreen(
                                memories = memories.filter { it.published },
                                voices = voices.filter { it.published },
                                onQuickHug = { musicPlayer.playSoftChime() },
                                onOpenSifatAi = { navigateToChapter(UniverseChapter.SIFAT_AI) },
                                onOpenVoices = { navigateToChapter(UniverseChapter.VOICE_OF_SIFAT) },
                                onNextChapter = { navigateToChapter(UniverseChapter.ANNIVERSARY) }
                            )

                            UniverseChapter.ANNIVERSARY -> AnniversaryCountdownScreen(
                                anniversaryDateIso = config.anniversaryDateIso,
                                anniversaryTitle = config.anniversaryTitle,
                                isAdmin = showAdminEntry,
                                onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                                onNextChapter = { navigateToChapter(UniverseChapter.FINAL_GALAXY) }
                            )

                            UniverseChapter.FINAL_GALAXY -> FinalGalaxyScreen(
                                finalLetter = config.finalLetter,
                                onReturnHome = {
                                    navController.navigate("chapter/1") {
                                        popUpTo("chapter/1") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    composable(route = ROUTE_ADMIN) {
                        AdminStudioScreen(
                            isVerifiedAdmin = viewModel.isVerifiedAdmin,
                            adminSessionVerified = adminSessionVerified,
                            config = config,
                            memories = memories,
                            surprises = surprises,
                            voices = voices,
                            aiMemories = aiMemories,
                            onVerifyAdminEmail = { viewModel.verifyAdminSession(it) },
                            onSaveConfig = { viewModel.saveUniverseConfig(it) },
                            onSaveMemory = { viewModel.saveMemory(it) },
                            onDeleteMemory = { viewModel.deleteMemory(it) },
                            onSaveSurprise = { viewModel.saveSurprise(it) },
                            onDeleteSurprise = { viewModel.deleteSurprise(it) },
                            onSaveVoice = { viewModel.saveVoiceMessage(it) },
                            onDeleteVoice = { viewModel.deleteVoiceMessage(it) },
                            onSaveAiMemory = { viewModel.saveAiMemory(it) },
                            onDeleteAiMemory = { viewModel.deleteAiMemory(it) }
                        )
                    }
                }
            }
        }
    }

    if (showChapterMap) {
        ChapterMapSheet(
            currentChapter = activeChapter,
            visitCount = visitCount,
            reducedMotion = reducedMotion,
            isVerifiedAdmin = viewModel.isVerifiedAdmin,
            previewAsVisitor = adminPreviewAsVisitor,
            onToggleReducedMotion = { viewModel.setReducedMotion(it) },
            onTogglePreviewAsVisitor = { viewModel.setAdminPreviewAsVisitor(it) },
            onSelectChapter = { navigateToChapter(it) },
            onOpenAdmin = {
                navController.navigate(ROUTE_ADMIN) { launchSingleTop = true }
            },
            onResetProgress = {
                viewModel.resetProgress()
                navigateToChapter(UniverseChapter.WELCOME)
            },
            onSignOut = {
                musicPlayer.pause()
                voicePlayer.stop()
                aiSpeaker.stop()
                signOutUser(credentialManager, scope)
            },
            onDismiss = { showChapterMap = false }
        )
    }
}
