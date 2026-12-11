package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StudentDatabase
import com.example.data.StudentRepository
import com.example.data.StudentLearningMaterial
import com.example.data.StudentAssignmentAttachment
import com.example.data.SupabaseSessionStore
import com.example.data.UserPreferencesRepository
import com.example.ui.MainTab
import com.example.ui.StudentViewModel
import com.example.ui.components.CIRCLE_REVEAL_COLLAPSE_MS
import com.example.ui.components.CIRCLE_REVEAL_EXPAND_MS
import com.example.ui.components.CircleRevealStageContainer
import com.example.ui.components.ClassifyEase
import com.example.ui.components.ClassifyFeedbackBanner
import com.example.ui.components.ClassifyFloatingNavBar
import com.example.ui.components.TabSkeletonScreen
import com.example.ui.screens.AcademicScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.LaunchSplashScreen
import com.example.ui.screens.PersonalizationSheet
import com.example.ui.screens.RemindersSheet
import com.example.ui.screens.StudySpaceScreen
import com.example.ui.screens.TasksActivitiesScreen
import com.example.ui.screens.ValidFeedbackSheet
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.stringsFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class RootStage {
    SPLASH,
    WELCOME,
    AUTH,
    MAIN,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentAppRoot()
        }
    }
}

@Composable
fun StudentAppRoot() {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val viewModel: StudentViewModel = viewModel(
        factory = remember(context) {
            val db = StudentDatabase.getInstance(context)
            StudentViewModel.Factory(
                repo = StudentRepository(db.studentDao(), SupabaseSessionStore(context)),
                prefsRepo = UserPreferencesRepository(context),
            )
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var financeInitialTab by remember { mutableIntStateOf(0) }
    var financeNavTrigger by remember { mutableIntStateOf(0) }
    var isTabLoading by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showFeedbackSheet by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab, uiState.prefs.isLoggedIn) {
        if (uiState.prefs.isLoggedIn) {
            isTabLoading = true
            delay(180L)
            isTabLoading = false
        }
    }

    LaunchedEffect(activeTab, uiState.prefs.isLoggedIn, uiState.supabaseStartupChecked, lifecycleOwner) {
        if (activeTab != MainTab.STUDY || !uiState.prefs.isLoggedIn || !uiState.supabaseStartupChecked) {
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                viewModel.refreshTeacherMaterials()
                delay(60_000L)
            }
        }
    }

    if (activeTab != MainTab.DASHBOARD && uiState.prefs.isLoggedIn) {
        BackHandler { activeTab = MainTab.DASHBOARD }
    }

    val localizedStrings = remember(uiState.prefs.language) {
        stringsFor(uiState.prefs.language)
    }

    CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
        ClassifyTheme(themeOption = uiState.prefs.themeOption) {
            if (!uiState.isReady) {
                Box(modifier = Modifier.fillMaxSize())
                return@ClassifyTheme
            }

            val rootStage = when {
                showLaunchSplash || !uiState.supabaseStartupChecked -> RootStage.SPLASH
                uiState.prefs.isLoggedIn -> RootStage.MAIN
                !uiState.prefs.hasSeenWelcome -> RootStage.WELCOME
                else -> RootStage.AUTH
            }

            var rootSize by remember { mutableStateOf(IntSize.Zero) }
            var splashLogoOrigin by remember { mutableStateOf(Offset(0.5f, 0.45f)) }
            var welcomeContinueOrigin by remember { mutableStateOf(Offset(0.5f, 0.80f)) }
            var loginSubmitOrigin by remember { mutableStateOf(Offset(0.5f, 0.82f)) }

            fun normalizeRootOffset(centerPx: Offset): Offset {
                if (rootSize.width <= 0 || rootSize.height <= 0) return Offset(0.5f, 0.5f)
                return Offset(
                    x = (centerPx.x / rootSize.width.toFloat()).coerceIn(0.05f, 0.95f),
                    y = (centerPx.y / rootSize.height.toFloat()).coerceIn(0.05f, 0.95f),
                )
            }

            val rootTransition = updateTransition(
                targetState = rootStage,
                label = "rootStageCircleDeck",
            )

            val portalOrigin = when {
                (rootTransition.currentState == RootStage.SPLASH && rootTransition.targetState == RootStage.WELCOME) ||
                    (rootTransition.currentState == RootStage.WELCOME && rootTransition.targetState == RootStage.SPLASH) ||
                    (rootTransition.currentState == RootStage.SPLASH && rootTransition.targetState == RootStage.AUTH) ->
                    splashLogoOrigin
                (rootTransition.currentState == RootStage.WELCOME && rootTransition.targetState == RootStage.AUTH) ||
                    (rootTransition.currentState == RootStage.AUTH && rootTransition.targetState == RootStage.WELCOME) ->
                    welcomeContinueOrigin
                (rootTransition.currentState == RootStage.AUTH && rootTransition.targetState == RootStage.MAIN) ->
                    loginSubmitOrigin
                else -> Offset(0.5f, 0.5f)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { rootSize = it }
                    .background(ClassifyTheme.tokens.pageBackgroundBrush),
            ) {
                rootTransition.AnimatedContent(
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val enterAnim = if (forward) {
                            fadeIn(animationSpec = tween(durationMillis = 60))
                        } else {
                            fadeIn(animationSpec = tween(durationMillis = 360))
                        }
                        val exitAnim = if (forward) {
                            fadeOut(
                                animationSpec = tween(
                                    durationMillis = 90,
                                    delayMillis = CIRCLE_REVEAL_EXPAND_MS - 30,
                                ),
                            )
                        } else {
                            fadeOut(
                                animationSpec = tween(
                                    durationMillis = 90,
                                    delayMillis = CIRCLE_REVEAL_COLLAPSE_MS - 30,
                                ),
                            )
                        }

                        ContentTransform(
                            targetContentEnter = enterAnim,
                            initialContentExit = exitAnim,
                            targetContentZIndex = targetState.ordinal.toFloat(),
                            sizeTransform = SizeTransform(clip = false),
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                ) { stage ->
                    CircleRevealStageContainer(
                        stageOrdinal = stage.ordinal,
                        currentOrdinal = rootTransition.currentState.ordinal,
                        targetOrdinal = rootTransition.targetState.ordinal,
                        itemTransition = transition,
                        originNormalized = portalOrigin,
                    ) {
                        when (stage) {
                            RootStage.SPLASH -> LaunchSplashScreen(
                                onFinished = { showLaunchSplash = false },
                                onLogoCenterInRoot = { splashLogoOrigin = normalizeRootOffset(it) },
                            )

                            RootStage.WELCOME -> WelcomeScreen(
                                activeTheme = uiState.prefs.themeOption,
                                activeLanguage = uiState.prefs.language,
                                onSelectTheme = viewModel::setThemeOption,
                                onSelectLanguage = viewModel::setLanguage,
                                onContinue = { viewModel.setHasSeenWelcome(true) },
                                onContinueCenterInRoot = { welcomeContinueOrigin = normalizeRootOffset(it) },
                            )

                            RootStage.AUTH -> AuthScreen(
                                authState = uiState.auth,
                                onLoginWithEmail = viewModel::loginWithEmail,
                                onClearError = viewModel::clearAuthError,
                                onBackToWelcome = { viewModel.setHasSeenWelcome(false) },
                                onLoginCenterInRoot = { loginSubmitOrigin = normalizeRootOffset(it) },
                            )

                            RootStage.MAIN -> {
                                Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    containerColor = MaterialTheme.colorScheme.background,
                                    contentWindowInsets = WindowInsets.safeDrawing,
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                    ) {
                                        AnimatedContent(
                                            targetState = activeTab to isTabLoading,
                                            transitionSpec = {
                                                val switchingTabs = targetState.first != initialState.first
                                                if (switchingTabs) {
                                                    val forward = targetState.first.ordinal >= initialState.first.ordinal
                                                    (slideInHorizontally(tween(340, easing = ClassifyEase)) { w ->
                                                        if (forward) (w * 0.20f).toInt() else -(w * 0.20f).toInt()
                                                    } + fadeIn(tween(300, easing = ClassifyEase))) togetherWith
                                                        (slideOutHorizontally(tween(260, easing = ClassifyEase)) { w ->
                                                            if (forward) -(w * 0.14f).toInt() else (w * 0.14f).toInt()
                                                        } + fadeOut(tween(200, easing = ClassifyEase)))
                                                } else {
                                                    fadeIn(tween(260, easing = ClassifyEase)) togetherWith
                                                        fadeOut(tween(180, easing = ClassifyEase))
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                            label = "studentTabAndSkeletonTransition",
                                        ) { (tab, loading) ->
                                            if (loading) {
                                                TabSkeletonScreen(tab = tab)
                                            } else {
                                                when (tab) {
                                                    MainTab.DASHBOARD -> DashboardScreen(
                                                        uiState = uiState,
                                                        onNavigateTab = { tabTarget ->
                                                            if (tabTarget == MainTab.FINANCE) {
                                                                financeInitialTab = 0
                                                                financeNavTrigger++
                                                            }
                                                            activeTab = tabTarget
                                                        },
                                                        onOpenReminders = { showRemindersSheet = true },
                                                        onOpenSettings = { showSettingsSheet = true },
                                                        onOpenClassCash = {
                                                            financeInitialTab = 1
                                                            financeNavTrigger++
                                                            activeTab = MainTab.FINANCE
                                                        },
                                                        onOpenFeedback = { showFeedbackSheet = true },
                                                        onToggleTaskComplete = viewModel::toggleTaskComplete,
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )

                                                    MainTab.ACADEMIC -> AcademicScreen(
                                                        uiState = uiState,
                                                        onSetWeekParity = viewModel::setWeekParity,
                                                        onUpdateDayPrep = viewModel::updateDayPrep,
                                                        onToggleExamTopic = viewModel::toggleExamTopic,
                                                        onSyncHolidays = viewModel::syncIndonesianHolidays,
                                                        onOpenClassCash = {
                                                            financeInitialTab = 1
                                                            financeNavTrigger++
                                                            activeTab = MainTab.FINANCE
                                                        },
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )

                                                    MainTab.ANNOUNCEMENTS -> AnnouncementsScreen(
                                                        uiState = uiState,
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )

                                                    MainTab.TASKS -> TasksActivitiesScreen(
                                                        uiState = uiState,
                                                        onToggleTaskComplete = viewModel::toggleTaskComplete,
                                                        onUpdateSubmissionStatus = viewModel::updateSubmissionStatus,
                                                        onSubmitTask = viewModel::submitTask,
                                                        onToggleSubtaskDone = viewModel::toggleSubtaskDone,
                                                        onOpenAssignmentAttachment = { attachment: StudentAssignmentAttachment ->
                                                            openSupabaseStorageFile(
                                                                context = context,
                                                                scope = coroutineScope,
                                                                requestSignedUrl = viewModel::createSignedAssignmentAttachmentUrl,
                                                                storagePath = attachment.storagePath,
                                                                contentType = attachment.contentType,
                                                                title = attachment.originalFileName,
                                                                language = uiState.prefs.language,
                                                            )
                                                        },
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )

                                                    MainTab.STUDY -> StudySpaceScreen(
                                                        uiState = uiState,
                                                        onSelectPomodoroMode = viewModel::selectPomodoroMode,
                                                        onTogglePomodoroRun = viewModel::togglePomodoroRun,
                                                        onResetPomodoro = viewModel::resetPomodoro,
                                                        onSaveEBook = viewModel::saveEBook,
                                                        onDeleteEBook = viewModel::deleteEBook,
                                                        onOpenTeacherMaterial = { material: StudentLearningMaterial ->
                                                            openSupabaseStorageFile(
                                                                context = context,
                                                                scope = coroutineScope,
                                                                requestSignedUrl = viewModel::createSignedTeacherMaterialUrl,
                                                                storagePath = material.storagePath,
                                                                contentType = material.contentType,
                                                                title = material.title,
                                                                language = uiState.prefs.language,
                                                            )
                                                        },
                                                        onSaveNote = viewModel::saveStudyNote,
                                                        onDeleteNote = viewModel::deleteStudyNote,
                                                        onSaveStickyNote = viewModel::saveStickyNote,
                                                        onMoveStickyNote = viewModel::moveStickyNote,
                                                        onDeleteStickyNote = viewModel::deleteStickyNote,
                                                        onSaveFlashcard = viewModel::saveFlashcard,
                                                        onSetFlashcardMastered = viewModel::setFlashcardMastered,
                                                        onDeleteFlashcard = viewModel::deleteFlashcard,
                                                        onLookupDictionary = viewModel::lookupDictionaryWord,
                                                        onSavePeriodicElement = viewModel::savePeriodicElement,
                                                        onResetPeriodicTable = viewModel::resetPeriodicTable,
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )

                                                    MainTab.FINANCE -> FinanceScreen(
                                                        uiState = uiState,
                                                        initialSubTab = financeInitialTab,
                                                        navTrigger = financeNavTrigger,
                                                        onAddTransaction = viewModel::addFinanceTx,
                                                        onDeleteTransaction = viewModel::deleteFinanceTx,
                                                        onSetTomorrowCashPlan = viewModel::setTomorrowCashPlan,
                                                        onPayCustomClassCash = viewModel::payCustomClassCash,
                                                        onAddSavingsGoal = viewModel::addSavingsGoal,
                                                        onDepositSavings = viewModel::depositSavings,
                                                        onDeleteSavingsGoal = viewModel::deleteSavingsGoal,
                                                        onRefresh = viewModel::refreshWorkspaceData,
                                                    )
                                                }
                                            }
                                        }

                                        ClassifyFeedbackBanner(
                                            banner = uiState.feedbackBanner,
                                            onDismiss = viewModel::dismissFeedbackBanner,
                                            modifier = Modifier.align(Alignment.TopCenter),
                                        )

                                        ClassifyFloatingNavBar(
                                            activeTab = activeTab,
                                            onSelectTab = { newTab ->
                                                if (newTab != activeTab) {
                                                    if (newTab == MainTab.FINANCE) {
                                                        financeInitialTab = 0
                                                        financeNavTrigger++
                                                    }
                                                    activeTab = newTab
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.BottomCenter),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showRemindersSheet) {
                RemindersSheet(
                    uiState = uiState,
                    onDismiss = { showRemindersSheet = false },
                    onUpdateEveningReminder = viewModel::setEveningReminder,
                    onUpdateAlertToggles = viewModel::setAlertToggles,
                )
            }

            if (showSettingsSheet) {
                PersonalizationSheet(
                    uiState = uiState,
                    onDismiss = { showSettingsSheet = false },
                    onSetUserName = viewModel::setUserName,
                    onSetThemeOption = viewModel::setThemeOption,
                    onSetLanguage = viewModel::setLanguage,
                    onSetUse24Hour = viewModel::setUse24HourFormat,
                    onSetIncludeSaturday = viewModel::setIncludeSaturdaySchool,
                    exportBackupJson = { viewModel.exportBackupJson(uiState) },
                    onOpenFeedback = {
                        showSettingsSheet = false
                        showFeedbackSheet = true
                    },
                    onLogout = {
                        showSettingsSheet = false
                        activeTab = MainTab.DASHBOARD
                        viewModel.logout()
                    },
                    onDeleteAccount = {
                        viewModel.deleteAccount {
                            showSettingsSheet = false
                            activeTab = MainTab.DASHBOARD
                        }
                    },
                )
            }

            if (showFeedbackSheet) {
                ValidFeedbackSheet(
                    uiState = uiState,
                    onDismiss = {
                        viewModel.clearFeedbackFormError()
                        showFeedbackSheet = false
                    },
                    onSubmitFeedback = viewModel::submitValidatedFeedback,
                    onClearError = viewModel::clearFeedbackFormError,
                    onDeleteFeedback = viewModel::deleteFeedback,
                )
            }
        }
    }
}

private fun openSupabaseStorageFile(
    context: Context,
    scope: kotlinx.coroutines.CoroutineScope,
    requestSignedUrl: suspend (String) -> String,
    storagePath: String,
    contentType: String,
    title: String,
    language: AppLanguage,
) {
    scope.launch {
        try {
            val signedUrl = requestSignedUrl(storagePath)
            val openFile = Intent(Intent.ACTION_VIEW)
                .setDataAndType(signedUrl.toUri(), contentType)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(Intent.createChooser(openFile, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                if (language == AppLanguage.EN) "No app can open this file." else "Tidak ada aplikasi untuk membuka file ini.",
                Toast.LENGTH_LONG,
            ).show()
        } catch (error: Exception) {
            Toast.makeText(
                context,
                error.message ?: if (language == AppLanguage.EN) "The file could not be opened." else "File tidak dapat dibuka.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }
}
