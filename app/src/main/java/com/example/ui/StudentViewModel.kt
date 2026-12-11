package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicEventEntity
import com.example.data.AttendanceEntity
import com.example.data.AttendanceStatus
import com.example.data.AuthResult
import com.example.data.CashDueEntity
import com.example.data.DateUtils
import com.example.data.DayPrepEntity
import com.example.data.DictionaryLookupResult
import com.example.data.DictionarySearchResult
import com.example.data.EBookEntity
import com.example.data.ExamEntity
import com.example.data.ExtracurricularEntity
import com.example.data.FeedbackEntity
import com.example.data.FeedbackSubmitResult
import com.example.data.FinanceTxEntity
import com.example.data.FlashcardEntity
import com.example.data.GradeEntity
import com.example.data.GroupSubmissionEntity
import com.example.data.HolidaySyncResult
import com.example.data.PeriodicElementEntity
import com.example.data.SavingsGoalEntity
import com.example.data.ScheduleItemEntity
import com.example.data.StickyNoteEntity
import com.example.data.StickyNoteTone
import com.example.data.StudentPreferences
import com.example.data.StudentLearningMaterial
import com.example.data.StudentAssignmentAttachment
import com.example.data.StudentRepository
import com.example.data.SupabaseConfig
import com.example.data.SupabaseMaterialSyncResult
import com.example.data.SupabaseStartupSyncResult
import com.example.data.StudyNoteEntity
import com.example.data.SubmissionStatus
import com.example.data.SubtaskEntity
import com.example.data.TaskEntity
import com.example.data.TaskType
import com.example.data.TaskWithSubtasks
import com.example.data.UserPreferencesRepository
import com.example.data.WeekType
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.ClassifyThemeOption
import com.example.ui.theme.stringsFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

enum class MainTab {
    DASHBOARD,
    ACADEMIC,
    ANNOUNCEMENTS,
    TASKS,
    STUDY,
    FINANCE;

    fun localizedLabel(s: AppStrings): String = when (this) {
        DASHBOARD -> s.navDashboard
        ACADEMIC -> s.navAcademic
        ANNOUNCEMENTS -> s.navAnnouncements
        TASKS -> s.navTasks
        STUDY -> s.navStudy
        FINANCE -> s.navFinance
    }
}

enum class PomodoroMode(val minutes: Int) {
    FOCUS(25),
    SHORT_BREAK(5),
    LONG_BREAK(15);

    fun localizedLabel(s: AppStrings): String = when (this) {
        FOCUS -> s.pomodoroFocus
        SHORT_BREAK -> s.pomodoroShortBreak
        LONG_BREAK -> s.pomodoroLongBreak
    }
}

data class PomodoroState(
    val mode: PomodoroMode = PomodoroMode.FOCUS,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0,
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

data class HolidaySyncUiState(
    val isLoading: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false,
)

data class DictionaryUiState(
    val isLoading: Boolean = false,
    val result: DictionarySearchResult? = null,
    val errorMessage: String? = null,
)

data class FeedbackBannerState(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val isError: Boolean = false,
)

data class FeedbackFormUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
)

private data class AcademicBundle(
    val schedule: List<ScheduleItemEntity>,
    val dayPreps: List<DayPrepEntity>,
    val grades: List<GradeEntity>,
    val exams: List<ExamEntity>,
    val events: List<AcademicEventEntity>,
)

private data class ActivityBundle(
    val attendance: List<AttendanceEntity>,
    val tasks: List<TaskWithSubtasks>,
    val groupSubmissions: List<GroupSubmissionEntity>,
    val extracurriculars: List<ExtracurricularEntity>,
)

private data class FinanceBundle(
    val transactions: List<FinanceTxEntity>,
    val cashDues: List<CashDueEntity>,
    val savingsGoals: List<SavingsGoalEntity>,
)

private data class StudyBundle(
    val ebooks: List<EBookEntity>,
    val notes: List<StudyNoteEntity>,
    val flashcards: List<FlashcardEntity>,
    val stickyNotes: List<StickyNoteEntity>,
    val periodicElements: List<PeriodicElementEntity>,
)

private data class ContentBundle(
    val study: StudyBundle,
    val teacherMaterials: List<StudentLearningMaterial>,
    val assignmentAttachments: List<StudentAssignmentAttachment>,
    val feedbacks: List<FeedbackEntity>,
    val asyncUi: AsyncUiBundle,
)

private data class AsyncFlagsBundle(
    val isSavingGroup: Boolean,
    val isDeletingAccount: Boolean,
    val isRefreshing: Boolean,
    val feedbackForm: FeedbackFormUiState,
    val feedbackBanner: FeedbackBannerState?,
    val supabaseStartupChecked: Boolean,
)

private data class AsyncUiBundle(
    val pomodoro: PomodoroState,
    val auth: AuthUiState,
    val holidaySync: HolidaySyncUiState,
    val dictionary: DictionaryUiState,
    val isSavingGroup: Boolean,
    val isDeletingAccount: Boolean,
    val isRefreshing: Boolean,
    val feedbackForm: FeedbackFormUiState,
    val feedbackBanner: FeedbackBannerState?,
    val supabaseStartupChecked: Boolean,
)

data class StudentUiState(
    val isReady: Boolean = false,
    val supabaseStartupChecked: Boolean = false,
    val prefs: StudentPreferences = StudentPreferences(),
    val schedule: List<ScheduleItemEntity> = emptyList(),
    val dayPreps: List<DayPrepEntity> = emptyList(),
    val grades: List<GradeEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val events: List<AcademicEventEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val tasks: List<TaskWithSubtasks> = emptyList(),
    val groupSubmissions: List<GroupSubmissionEntity> = emptyList(),
    val extracurriculars: List<ExtracurricularEntity> = emptyList(),
    val transactions: List<FinanceTxEntity> = emptyList(),
    val cashDues: List<CashDueEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val ebooks: List<EBookEntity> = emptyList(),
    val teacherMaterials: List<StudentLearningMaterial> = emptyList(),
    val assignmentAttachments: List<StudentAssignmentAttachment> = emptyList(),
    val notes: List<StudyNoteEntity> = emptyList(),
    val flashcards: List<FlashcardEntity> = emptyList(),
    val stickyNotes: List<StickyNoteEntity> = emptyList(),
    val periodicElements: List<PeriodicElementEntity> = emptyList(),
    val userFeedback: List<FeedbackEntity> = emptyList(),
    val pomodoro: PomodoroState = PomodoroState(),
    val auth: AuthUiState = AuthUiState(),
    val holidaySync: HolidaySyncUiState = HolidaySyncUiState(),
    val dictionary: DictionaryUiState = DictionaryUiState(),
    val isSavingGroup: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val isRefreshing: Boolean = false,
    val feedbackForm: FeedbackFormUiState = FeedbackFormUiState(),
    val feedbackBanner: FeedbackBannerState? = null,
) {
    val gradeAverage: Double
        get() = if (grades.isEmpty()) 0.0 else grades.map { it.average }.average()

    val allowanceTransactions: List<FinanceTxEntity>
        get() = transactions.filter { it.category != "Uang Kas" && it.category != "Tabungan" }

    val allowanceIncome: Long
        get() = allowanceTransactions.filter { it.isIncome }.sumOf { it.amount }

    val allowanceExpense: Long
        get() = allowanceTransactions.filter { !it.isIncome }.sumOf { it.amount }

    val allowanceBalance: Long
        get() = allowanceIncome - allowanceExpense

    val walletBalance: Long
        get() = allowanceBalance

    val totalIncome: Long
        get() = allowanceIncome

    val totalExpense: Long
        get() = allowanceExpense

    val classCashTransactions: List<FinanceTxEntity>
        get() = transactions.filter { it.category == "Uang Kas" }

    val studentCashPaidTotal: Long
        get() = classCashTransactions.sumOf { it.amount }

    val classCashTotal: Long
        get() = prefs.classCashTotal

    val classCashBalance: Long
        get() = if (classCashTotal > 0L) classCashTotal else studentCashPaidTotal

    val savingsBalance: Long
        get() = savingsGoals.sumOf { it.savedAmount }

    val savingsTargetTotal: Long
        get() = savingsGoals.sumOf { it.targetAmount }

    val savingsRemainingTotal: Long
        get() = (savingsTargetTotal - savingsBalance).coerceAtLeast(0L)

    val pendingTasks: List<TaskWithSubtasks>
        get() = tasks.filter { !it.task.isCompleted }

    val pendingGroupCount: Int
        get() = tasks.count { it.taskTypeEnum == TaskType.KELOMPOK && !it.task.isCompleted }

    val knownSubjects: List<String>
        get() = (schedule.map { it.subject } + grades.map { it.subject } + tasks.map { it.task.subject })
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("Upacara", ignoreCase = true) }
            .distinct()
            .sorted()

    val attendancePresentRate: String
        get() {
            if (attendance.isEmpty()) return "100"
            val hadir = attendance.count { it.status == AttendanceStatus.HADIR.name }
            val rate = (hadir * 100.0) / attendance.size
            return NumberFormat.getNumberInstance(Locale.getDefault()).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 1
            }.format(rate)
        }

    fun scheduleForDay(dayOfWeek: Int): List<ScheduleItemEntity> {
        return schedule.filter { item ->
            item.dayOfWeek == dayOfWeek &&
                (item.weekType == WeekType.ALL.name || item.weekType == prefs.activeWeekParity.name)
        }
    }

    fun prepForDay(dayOfWeek: Int): DayPrepEntity? =
        dayPreps.firstOrNull { it.dayOfWeek == dayOfWeek }
}

class StudentViewModel(
    private val repo: StudentRepository,
    private val prefsRepo: UserPreferencesRepository,
) : ViewModel() {

    private val pomodoroFlow = MutableStateFlow(PomodoroState())
    private val authFlow = MutableStateFlow(AuthUiState())
    private val holidaySyncFlow = MutableStateFlow(HolidaySyncUiState())
    private val dictionaryFlow = MutableStateFlow(DictionaryUiState())
    private val savingGroupFlow = MutableStateFlow(false)
    private val deletingAccountFlow = MutableStateFlow(false)
    private val refreshingFlow = MutableStateFlow(false)
    private val feedbackFormFlow = MutableStateFlow(FeedbackFormUiState())
    private val feedbackBannerFlow = MutableStateFlow<FeedbackBannerState?>(null)
    private val supabaseStartupCheckedFlow = MutableStateFlow(false)
    private var timerJob: Job? = null
    private var bannerJob: Job? = null
    private var refreshJob: Job? = null
    private var classCashPaymentInFlight = false

    private val academicFlow = combine(
        repo.scheduleItems,
        repo.dayPreps,
        repo.grades,
        repo.exams,
        repo.academicEvents,
    ) { schedule, preps, grades, exams, events ->
        AcademicBundle(schedule, preps, grades, exams, events)
    }

    private val activityFlow = combine(
        repo.attendance,
        repo.tasks,
        repo.groupSubmissions,
        repo.extracurriculars,
    ) { attendance, tasks, groupSubs, ekskul ->
        ActivityBundle(attendance, tasks, groupSubs, ekskul)
    }

    private val financeFlow = combine(
        repo.financeTx,
        repo.cashDues,
        repo.savingsGoals,
    ) { tx, dues, goals ->
        FinanceBundle(tx, dues, goals)
    }

    private val studyFlow = combine(
        repo.ebooks,
        repo.studyNotes,
        repo.flashcards,
        repo.stickyNotes,
        repo.periodicElements,
    ) { books, notes, cards, stickies, elements ->
        StudyBundle(books, notes, cards, stickies, elements)
    }

    private val asyncUiFlow = combine(
        pomodoroFlow,
        authFlow,
        holidaySyncFlow,
        dictionaryFlow,
        combine(
            combine(savingGroupFlow, deletingAccountFlow, refreshingFlow) { g, d, r -> Triple(g, d, r) },
            feedbackFormFlow,
            feedbackBannerFlow,
            supabaseStartupCheckedFlow,
        ) { flags, ff, fb, startupChecked ->
            AsyncFlagsBundle(
                isSavingGroup = flags.first,
                isDeletingAccount = flags.second,
                isRefreshing = flags.third,
                feedbackForm = ff,
                feedbackBanner = fb,
                supabaseStartupChecked = startupChecked,
            )
        },
    ) { pomo, auth, holiday, dict, extra ->
        AsyncUiBundle(
            pomodoro = pomo,
            auth = auth,
            holidaySync = holiday,
            dictionary = dict,
            isSavingGroup = extra.isSavingGroup,
            isDeletingAccount = extra.isDeletingAccount,
            isRefreshing = extra.isRefreshing,
            feedbackForm = extra.feedbackForm,
            feedbackBanner = extra.feedbackBanner,
            supabaseStartupChecked = extra.supabaseStartupChecked,
        )
    }

    val uiState: StateFlow<StudentUiState> = combine(
        prefsRepo.preferences,
        academicFlow,
        activityFlow,
        financeFlow,
        combine(studyFlow, repo.teacherMaterials, repo.assignmentAttachments, repo.userFeedback, asyncUiFlow) { study, teacherMaterials, assignmentAttachments, feedbacks, asyncUi ->
            ContentBundle(study, teacherMaterials, assignmentAttachments, feedbacks, asyncUi)
        },
    ) { prefs, academic, activity, finance, content ->
        val study = content.study
        val asyncUi = content.asyncUi
        StudentUiState(
            isReady = true,
            supabaseStartupChecked = asyncUi.supabaseStartupChecked,
            prefs = prefs,
            schedule = academic.schedule,
            dayPreps = academic.dayPreps,
            grades = academic.grades,
            exams = academic.exams,
            events = academic.events,
            attendance = activity.attendance,
            tasks = activity.tasks,
            groupSubmissions = activity.groupSubmissions,
            extracurriculars = activity.extracurriculars,
            transactions = finance.transactions,
            cashDues = finance.cashDues,
            savingsGoals = finance.savingsGoals,
            ebooks = study.ebooks,
            teacherMaterials = content.teacherMaterials,
            assignmentAttachments = content.assignmentAttachments,
            notes = study.notes,
            flashcards = study.flashcards,
            stickyNotes = study.stickyNotes,
            periodicElements = study.periodicElements,
            userFeedback = content.feedbacks,
            pomodoro = asyncUi.pomodoro,
            auth = asyncUi.auth,
            holidaySync = asyncUi.holidaySync,
            dictionary = asyncUi.dictionary,
            isSavingGroup = asyncUi.isSavingGroup,
            isDeletingAccount = asyncUi.isDeletingAccount,
            isRefreshing = asyncUi.isRefreshing,
            feedbackForm = asyncUi.feedbackForm,
            feedbackBanner = asyncUi.feedbackBanner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = StudentUiState(),
    )

    init {
        viewModelScope.launch {
            try {
                val prefs = prefsRepo.preferences.first()
                if (!SupabaseConfig.isConfigured || !prefs.isLoggedIn) return@launch

                when (val result = repo.syncSupabaseWorkspace(prefs.loggedInEmail)) {
                    is SupabaseStartupSyncResult.Synced -> prefsRepo.setClassCashTotal(result.classCashTotal)
                    SupabaseStartupSyncResult.Unavailable -> showFeedbackBanner(
                        stringsFor(prefs.language).refreshErrorBanner,
                        isError = true,
                    )
                    SupabaseStartupSyncResult.NeedsSignIn -> {
                        repo.clearSupabaseSession()
                        prefsRepo.logout()
                    }
                }
            } finally {
                supabaseStartupCheckedFlow.value = true
            }
        }
    }

    fun showFeedbackBanner(message: String, isError: Boolean = false) {
        bannerJob?.cancel()
        val item = FeedbackBannerState(id = System.currentTimeMillis(), message = message, isError = isError)
        feedbackBannerFlow.value = item
        bannerJob = viewModelScope.launch {
            delay(2800L)
            if (feedbackBannerFlow.value?.id == item.id) {
                feedbackBannerFlow.value = null
            }
        }
    }

    fun dismissFeedbackBanner() {
        bannerJob?.cancel()
        feedbackBannerFlow.value = null
    }

    fun refreshWorkspaceData() {
        if (refreshingFlow.value) return
        refreshJob = viewModelScope.launch {
            refreshingFlow.value = true
            val s = stringsFor(uiState.value.prefs.language)
            try {
                val prefs = prefsRepo.preferences.first()
                if (!prefs.isLoggedIn) return@launch

                if (SupabaseConfig.isConfigured && prefs.loggedInEmail.isNotBlank()) {
                    when (val result = repo.syncSupabaseWorkspace(prefs.loggedInEmail)) {
                        is SupabaseStartupSyncResult.Synced -> {
                            prefsRepo.setClassCashTotal(result.classCashTotal)
                            showFeedbackBanner(s.refreshSuccessBanner)
                        }
                        SupabaseStartupSyncResult.NeedsSignIn -> {
                            showFeedbackBanner(s.refreshSessionExpiredBanner, isError = true)
                            repo.clearSupabaseSession()
                            prefsRepo.logout()
                        }
                        SupabaseStartupSyncResult.Unavailable -> {
                            showFeedbackBanner(s.refreshErrorBanner, isError = true)
                        }
                    }
                } else {
                    delay(350L)
                    showFeedbackBanner(s.refreshLocalBanner)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showFeedbackBanner(s.refreshErrorBanner, isError = true)
            } finally {
                refreshingFlow.value = false
            }
        }
    }

    suspend fun refreshTeacherMaterials() {
        if (!SupabaseConfig.isConfigured) return
        val prefs = prefsRepo.preferences.first()
        if (!prefs.isLoggedIn || prefs.loggedInEmail.isBlank()) return

        when (repo.refreshSupabaseTeacherMaterials()) {
            SupabaseMaterialSyncResult.Synced,
            SupabaseMaterialSyncResult.Unavailable -> Unit
            SupabaseMaterialSyncResult.NeedsSignIn -> {
                repo.clearSupabaseSession()
                prefsRepo.logout()
            }
        }
    }

    suspend fun createSignedTeacherMaterialUrl(storagePath: String): String =
        repo.createSignedTeacherMaterialUrl(storagePath)

    suspend fun createSignedAssignmentAttachmentUrl(storagePath: String): String =
        repo.createSignedAssignmentAttachmentUrl(storagePath)

    // Welcome & Auth
    fun setHasSeenWelcome(seen: Boolean) {
        viewModelScope.launch { prefsRepo.setHasSeenWelcome(seen) }
    }

    fun clearAuthError() {
        authFlow.update { it.copy(errorMessage = null) }
    }

    fun loginWithEmail(
        studentName: String,
        studentClass: String,
        email: String,
        password: String,
        confirmPassword: String,
    ) {
        viewModelScope.launch {
            val strings = stringsFor(uiState.value.prefs.language)
            authFlow.update { it.copy(isLoading = true, errorMessage = null) }
            delay(220L)
            when (
                val res = repo.loginWithEmail(
                    studentName = studentName,
                    studentClass = studentClass,
                    email = email,
                    password = password,
                    confirmPassword = confirmPassword,
                    strings = strings,
                )
            ) {
                is AuthResult.Success -> {
                    prefsRepo.setLoggedInSession(
                        firstName = res.firstName,
                        studentClass = res.studentClass,
                        email = res.email,
                        classCashTotal = res.classCashTotal,
                    )
                    authFlow.value = AuthUiState()
                }
                is AuthResult.Error -> {
                    authFlow.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun logout() {
        refreshJob?.cancel()
        refreshingFlow.value = false
        viewModelScope.launch {
            repo.clearSupabaseSession()
            prefsRepo.logout()
            authFlow.value = AuthUiState()
        }
    }

    fun deleteAccount(onCompleted: () -> Unit) {
        refreshJob?.cancel()
        refreshingFlow.value = false
        viewModelScope.launch {
            deletingAccountFlow.value = true
            delay(280L)
            val currentEmail = uiState.value.prefs.loggedInEmail
            repo.deleteAccountAndData(currentEmail)
            repo.clearSupabaseSession()
            prefsRepo.clearSessionOnDeleteAccount()
            deletingAccountFlow.value = false
            authFlow.value = AuthUiState()
            onCompleted()
        }
    }

    // Academic & Prep
    fun updateDayPrep(prep: DayPrepEntity) {
        viewModelScope.launch {
            repo.upsertDayPrep(prep)
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackBagSaved)
        }
    }

    fun toggleExamTopic(exam: ExamEntity, lineIndex: Int) {
        val lines = exam.topicsRaw.lines().filter { it.isNotBlank() }.toMutableList()
        if (lineIndex in lines.indices) {
            val line = lines[lineIndex]
            val done = line.startsWith("1|")
            val text = line.removePrefix("1|").removePrefix("0|")
            lines[lineIndex] = if (done) "0|$text" else "1|$text"
            viewModelScope.launch {
                repo.upsertExam(exam.copy(topicsRaw = lines.joinToString("\n")))
            }
        }
    }

    fun syncIndonesianHolidays() {
        viewModelScope.launch {
            val lang = uiState.value.prefs.language
            val s = stringsFor(lang)
            holidaySyncFlow.value = HolidaySyncUiState(isLoading = true)
            when (val res = repo.syncIndonesianHolidays(DateUtils.currentYear(), lang)) {
                is HolidaySyncResult.Success -> {
                    holidaySyncFlow.value = HolidaySyncUiState(
                        isLoading = false,
                        feedbackMessage = s.syncHolidaysSuccess(res.addedCount),
                        isError = false,
                    )
                }
                is HolidaySyncResult.Error -> {
                    holidaySyncFlow.value = HolidaySyncUiState(
                        isLoading = false,
                        feedbackMessage = s.syncHolidaysError,
                        isError = true,
                    )
                }
            }
        }
    }

    // Tasks
    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            val wasDone = task.isCompleted
            repo.toggleTaskComplete(task)
            if (!wasDone) {
                val s = stringsFor(uiState.value.prefs.language)
                showFeedbackBanner(s.feedbackTaskSubmitted)
            }
        }
    }

    fun updateSubmissionStatus(task: TaskEntity, status: SubmissionStatus) {
        viewModelScope.launch {
            repo.updateSubmissionStatus(task, status)
            if (status == SubmissionStatus.DIKUMPULKAN) {
                val s = stringsFor(uiState.value.prefs.language)
                showFeedbackBanner(s.feedbackTaskSubmitted)
            }
        }
    }

    fun submitTask(
        task: TaskEntity,
        answer: String,
        groupName: String,
        groupMembers: String,
        onResult: (Boolean) -> Unit,
    ) {
        val s = stringsFor(uiState.value.prefs.language)
        if (answer.isBlank()) {
            showFeedbackBanner(s.submitTaskAnswerRequired, isError = true)
            onResult(false)
            return
        }
        viewModelScope.launch {
            try {
                repo.submitTask(task, answer, groupName, groupMembers)
                showFeedbackBanner(s.feedbackTaskSubmitted)
                onResult(true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showFeedbackBanner(s.assignmentSubmitError, isError = true)
                onResult(false)
            }
        }
    }
    fun toggleSubtaskDone(subtask: SubtaskEntity) = viewModelScope.launch { repo.toggleSubtaskDone(subtask) }

    // Group Task Submissions (Per-Subject)
    fun saveGroupSubmission(item: GroupSubmissionEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            savingGroupFlow.value = true
            delay(180L)
            repo.upsertGroupSubmission(item.copy(updatedAtKey = DateUtils.todayKey()))
            savingGroupFlow.value = false
            onDone()
        }
    }

    fun updateGroupSubmissionStatus(item: GroupSubmissionEntity, status: SubmissionStatus) {
        viewModelScope.launch {
            repo.upsertGroupSubmission(
                item.copy(status = status.name, updatedAtKey = DateUtils.todayKey())
            )
        }
    }

    fun deleteGroupSubmission(id: Long) = viewModelScope.launch { repo.deleteGroupSubmission(id) }

    // Finance & Tomorrow Class Cash
    fun addFinanceTx(title: String, amount: Long, isIncome: Boolean, category: String) {
        viewModelScope.launch {
            repo.addFinanceTx(
                FinanceTxEntity(
                    title = title.trim(),
                    amount = amount,
                    isIncome = isIncome,
                    category = category.trim().ifEmpty { if (isIncome) "Pemasukan" else "Jajan" },
                    dateKey = DateUtils.todayKey(),
                )
            )
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackTxRecorded)
        }
    }

    fun deleteFinanceTx(id: Long) = viewModelScope.launch { repo.deleteFinanceTx(id) }
    fun payCashDue(due: CashDueEntity) {
        if (classCashPaymentInFlight) return
        classCashPaymentInFlight = true
        viewModelScope.launch {
            try {
                repo.payCashDue(due)
                refreshClassCashTotal()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                val s = stringsFor(uiState.value.prefs.language)
                showFeedbackBanner(s.cashPaymentFailed, isError = true)
            } finally {
                classCashPaymentInFlight = false
            }
        }
    }

    fun setTomorrowCashPlan(amount: Long) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            if (amount < 1000L) {
                showFeedbackBanner(s.tomorrowCashValidationErr, isError = true)
                return@launch
            }
            prefsRepo.setTomorrowCashPlan(amount, DateUtils.tomorrowKey())
            showFeedbackBanner(s.tomorrowCashSavedBanner(DateUtils.formatRupiah(amount)))
        }
    }

    fun payCustomClassCash(amount: Long, note: String) {
        if (classCashPaymentInFlight) return
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            if (amount < 1000L) {
                showFeedbackBanner(s.tomorrowCashValidationErr, isError = true)
                return@launch
            }
            classCashPaymentInFlight = true
            val label = note.trim().ifEmpty {
                if (uiState.value.prefs.language == AppLanguage.EN) {
                    "Class Cash Payment"
                } else {
                    "Bayar Uang Kas Kelas"
                }
            }
            try {
                repo.payCustomClassCash(amount, label)
                refreshClassCashTotal()
                prefsRepo.setTomorrowCashPlan(0L, "")
                showFeedbackBanner(s.tomorrowCashPaidBanner(DateUtils.formatRupiah(amount)))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showFeedbackBanner(s.cashPaymentFailed, isError = true)
            } finally {
                classCashPaymentInFlight = false
            }
        }
    }

    private suspend fun refreshClassCashTotal() {
        val email = uiState.value.prefs.loggedInEmail
        if (!SupabaseConfig.isConfigured || email.isBlank()) return
        val result = repo.syncSupabaseWorkspace(email)
        if (result is SupabaseStartupSyncResult.Synced) {
            prefsRepo.setClassCashTotal(result.classCashTotal)
        }
    }

    fun addSavingsGoal(title: String, target: Long) = viewModelScope.launch { repo.addSavingsGoal(title.trim(), target) }

    fun depositSavings(goal: SavingsGoalEntity, amount: Long) {
        viewModelScope.launch {
            repo.depositSavings(goal, amount)
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackSavingsDeposited(DateUtils.formatRupiah(amount)))
        }
    }

    fun deleteSavingsGoal(id: Long) = viewModelScope.launch { repo.deleteSavingsGoal(id) }

    // Validated User Feedback
    fun clearFeedbackFormError() {
        feedbackFormFlow.update { it.copy(errorMessage = null) }
    }

    fun submitValidatedFeedback(
        category: String,
        rating: Int,
        message: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            feedbackFormFlow.value = FeedbackFormUiState(isSubmitting = true, errorMessage = null)
            delay(160L)
            val prefs = uiState.value.prefs
            when (
                val res = repo.submitValidatedFeedback(
                    authorName = prefs.userName,
                    authorEmail = prefs.loggedInEmail,
                    studentClass = prefs.studentClass,
                    category = category,
                    rating = rating,
                    message = message,
                    strings = s,
                )
            ) {
                FeedbackSubmitResult.Success -> {
                    feedbackFormFlow.value = FeedbackFormUiState(isSubmitting = false, errorMessage = null)
                    showFeedbackBanner(s.feedbackSubmittedBanner)
                    onSuccess()
                }
                is FeedbackSubmitResult.Error -> {
                    feedbackFormFlow.value = FeedbackFormUiState(isSubmitting = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteFeedback(id: Long) {
        viewModelScope.launch {
            repo.deleteFeedback(id)
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackDeletedBanner)
        }
    }

    // Study Space: E-Books, Notes, Flashcards, Sticky Notes, Periodic Table, Dictionary API
    fun saveEBook(book: EBookEntity) = viewModelScope.launch { repo.upsertEBook(book) }
    fun deleteEBook(id: Long) = viewModelScope.launch { repo.deleteEBook(id) }

    fun saveStudyNote(title: String, subject: String, content: String, photoUri: String?) {
        viewModelScope.launch {
            repo.upsertStudyNote(
                StudyNoteEntity(
                    title = title.trim(),
                    subject = subject.trim().ifEmpty { "Umum" },
                    content = content.trim(),
                    photoUri = photoUri,
                    createdDateKey = DateUtils.todayKey(),
                )
            )
        }
    }

    fun deleteStudyNote(id: Long) = viewModelScope.launch { repo.deleteStudyNote(id) }

    fun saveFlashcard(subject: String, question: String, answer: String) {
        viewModelScope.launch {
            repo.upsertFlashcard(
                FlashcardEntity(
                    subject = subject.trim().ifEmpty { "Umum" },
                    question = question.trim(),
                    answer = answer.trim(),
                    mastered = false,
                )
            )
        }
    }

    fun setFlashcardMastered(card: FlashcardEntity, mastered: Boolean) {
        viewModelScope.launch { repo.upsertFlashcard(card.copy(mastered = mastered)) }
    }

    fun deleteFlashcard(id: Long) = viewModelScope.launch { repo.deleteFlashcard(id) }

    // Sticky Notes
    fun saveStickyNote(id: Long?, title: String, content: String, tone: StickyNoteTone) {
        viewModelScope.launch {
            repo.upsertStickyNote(id = id, title = title, content = content, tone = tone)
        }
    }

    fun moveStickyNote(noteId: Long, moveUp: Boolean) {
        viewModelScope.launch { repo.moveStickyNote(noteId, moveUp) }
    }

    fun deleteStickyNote(id: Long) {
        viewModelScope.launch { repo.deleteStickyNote(id) }
    }

    // Periodic Table (Editable & Customizable)
    fun savePeriodicElement(element: PeriodicElementEntity) {
        viewModelScope.launch {
            repo.upsertPeriodicElement(element)
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackPeriodicSaved(element.symbol))
        }
    }

    fun resetPeriodicTable() {
        viewModelScope.launch {
            repo.resetPeriodicTableToDefault()
            val s = stringsFor(uiState.value.prefs.language)
            showFeedbackBanner(s.feedbackPeriodicReset)
        }
    }

    // Dictionary API Lookup
    fun lookupDictionaryWord(word: String) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.prefs.language)
            dictionaryFlow.value = DictionaryUiState(isLoading = true)
            when (val res = repo.lookupEnglishWord(word)) {
                is DictionaryLookupResult.Success -> {
                    dictionaryFlow.value = DictionaryUiState(isLoading = false, result = res.data)
                }
                DictionaryLookupResult.NotFound -> {
                    dictionaryFlow.value = DictionaryUiState(isLoading = false, errorMessage = s.dictNotFound)
                }
                is DictionaryLookupResult.Error -> {
                    dictionaryFlow.value = DictionaryUiState(isLoading = false, errorMessage = s.dictNetworkError)
                }
            }
        }
    }

    // Pomodoro Controls
    fun selectPomodoroMode(mode: PomodoroMode) {
        timerJob?.cancel()
        pomodoroFlow.update {
            it.copy(mode = mode, remainingSeconds = mode.minutes * 60, isRunning = false)
        }
    }

    fun togglePomodoroRun() {
        val current = pomodoroFlow.value
        if (current.isRunning) {
            timerJob?.cancel()
            pomodoroFlow.update { it.copy(isRunning = false) }
        } else {
            pomodoroFlow.update { it.copy(isRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (pomodoroFlow.value.isRunning && pomodoroFlow.value.remainingSeconds > 0) {
                    delay(1000L)
                    pomodoroFlow.update { st ->
                        if (st.remainingSeconds <= 1) {
                            val nextCompleted = if (st.mode == PomodoroMode.FOCUS) st.completedSessions + 1 else st.completedSessions
                            st.copy(remainingSeconds = 0, isRunning = false, completedSessions = nextCompleted)
                        } else {
                            st.copy(remainingSeconds = st.remainingSeconds - 1)
                        }
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        pomodoroFlow.update {
            it.copy(remainingSeconds = it.mode.minutes * 60, isRunning = false)
        }
    }

    // Personalization & Reminders
    fun setUserName(name: String) = viewModelScope.launch { prefsRepo.setUserName(name) }
    fun setThemeOption(option: ClassifyThemeOption) = viewModelScope.launch { prefsRepo.setThemeOption(option) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(language) }
    fun setUse24HourFormat(enabled: Boolean) = viewModelScope.launch { prefsRepo.setUse24HourFormat(enabled) }
    fun setIncludeSaturdaySchool(enabled: Boolean) = viewModelScope.launch { prefsRepo.setIncludeSaturdaySchool(enabled) }
    fun setWeekParity(parity: WeekType) = viewModelScope.launch { prefsRepo.setWeekParity(parity) }
    fun setEveningReminder(enabled: Boolean, hour: Int, minute: Int) = viewModelScope.launch { prefsRepo.setEveningReminder(enabled, hour, minute) }
    fun setAlertToggles(task: Boolean, exam: Boolean, cash: Boolean) = viewModelScope.launch { prefsRepo.setAlertToggles(task, exam, cash) }

    fun exportBackupJson(state: StudentUiState): String {
        val root = JSONObject().apply {
            put("app", "Classify")
            put("userName", state.prefs.userName)
            put("studentClass", state.prefs.studentClass)
            put("email", state.prefs.loggedInEmail)
            put("language", state.prefs.language.code)
            put("theme", state.prefs.themeOption.name)
            put("exportedAt", DateUtils.todayKey())
            put("tasks", JSONArray().apply {
                state.tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("title", t.task.title)
                        put("subject", t.task.subject)
                        put("dueDate", t.task.dueDateKey)
                        put("status", t.task.submissionStatus)
                    })
                }
            })
            put("groupSubmissions", JSONArray().apply {
                state.groupSubmissions.forEach { g ->
                    put(JSONObject().apply {
                        put("subject", g.subject)
                        put("taskTitle", g.taskTitle)
                        put("groupName", g.groupName)
                        put("members", g.members)
                        put("status", g.status)
                    })
                }
            })
            put("stickyNotes", JSONArray().apply {
                state.stickyNotes.forEach { n ->
                    put(JSONObject().apply {
                        put("title", n.title)
                        put("content", n.content)
                    })
                }
            })
            put("grades", JSONArray().apply {
                state.grades.forEach { g ->
                    put(JSONObject().apply {
                        put("subject", g.subject)
                        put("uh", g.uhScore)
                        put("uts", g.utsScore)
                        put("uas", g.uasScore)
                    })
                }
            })
            put("walletBalance", state.allowanceBalance)
            put("classCashBalance", state.classCashBalance)
            put("savingsBalance", state.savingsBalance)
        }
        return root.toString(2)
    }

    class Factory(
        private val repo: StudentRepository,
        private val prefsRepo: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentViewModel(repo, prefsRepo) as T
        }
    }
}
