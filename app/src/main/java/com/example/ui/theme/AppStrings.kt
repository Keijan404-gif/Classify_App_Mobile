package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val displayName: String, val code: String) {
    ID("Bahasa Indonesia", "ID"),
    EN("English", "EN");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) || it.code.equals(code, ignoreCase = true) } ?: ID
    }
}

@Immutable
interface AppStrings {
    val lang: AppLanguage
    // Brand & Common
    val appName: String
    val studentCompanion: String
    val studentMode: String
    val defaultStudentName: String
    val cancel: String
    val save: String
    val delete: String
    val edit: String
    val close: String
    val confirm: String
    val add: String
    val all: String
    val search: String
    val reset: String
    val refreshContentDesc: String
    val loading: String
    val emptyNoData: String
    val generalSubject: String
    // Navigation Tabs
    val navDashboard: String
    val navAcademic: String
    val navAnnouncements: String
    val navTasks: String
    val navStudy: String
    val navFinance: String
    val announcementsTitle: String
    val announcementsSubtitle: String
    val announcementsEmptyTitle: String
    val announcementsEmptyMessage: String
    val announcementsLoading: String
    // Themes
    val themeSectionTitle: String
    val themeLavenderLight: String
    val themeSageLight: String
    val themeMidnightDark: String
    val themeForestDark: String
    val lightTag: String
    val darkTag: String
    // Welcome & Splash Screen
    val splashTagline: String
    val welcomeHeadline: String
    val welcomeSubtitle: String
    val welcomeFeature1Title: String
    val welcomeFeature1Desc: String
    val welcomeFeature2Title: String
    val welcomeFeature2Desc: String
    val welcomeFeature3Title: String
    val welcomeFeature3Desc: String
    val welcomeContinue: String
    val welcomeThemeSwitchHint: String
    // Auth / Login Screen
    val authModeLogin: String
    val authModeRegister: String
    val authLoginTitle: String
    val authLoginSubtitle: String
    val authRegisterTitle: String
    val authRegisterSubtitle: String
    val authGreetingPreview: (String) -> String
    val authFullNameLabel: String
    val authFullNamePlaceholder: String
    val authClassLabel: String
    val authClassPlaceholder: String
    val authEmailLabel: String
    val authEmailPlaceholder: String
    val authPasswordLabel: String
    val authPasswordPlaceholder: String
    val authConfirmPasswordLabel: String
    val authConfirmPasswordPlaceholder: String
    val authShowPassword: String
    val authHidePassword: String
    val authLoginButton: String
    val authRegisterButton: String
    val authSwitchToRegister: String
    val authSwitchToLogin: String
    val authHighlightNight: String
    val authHighlightLocal: String
    val authErrEmailRequired: String
    val authErrEmailInvalid: String
    val authErrPasswordRequired: String
    val authErrPasswordMin: String
    val authErrNameRequired: String
    val authErrClassRequired: String
    val authErrPasswordMismatch: String
    val authErrAccountNotFound: String
    val authErrWrongPassword: String
    val authErrEmailExists: String
    val authSupabaseProfileMissing: String
    val authSupabaseAccessDenied: String
    val authSupabaseSyncFailed: String
    val authBackToWelcome: String
    // Dashboard
    val helloUser: (String) -> String
    val weekLabel: (String) -> String
    val remindersButtonDesc: String
    val settingsButtonDesc: String
    val todayShortTab: (String) -> String
    val tomorrowShortTab: (String) -> String
    val todaySummaryPill: String
    val tomorrowPrepPill: String
    val noLessonScheduled: String
    val entryBreakFormat: (String, String) -> String
    val seeAcademicDetails: String
    val uniformLabel: String
    val picketLabel: String
    val tasksThisWeekTitle: String
    val activeCount: (Int) -> String
    val pendingTasksSub: (Int) -> String
    val nearestExamTitle: String
    val examSafe: String
    val noExamYet: String
    val attendanceTitle: String
    val daysRecorded: (Int) -> String
    val classCashTitle: String
    val paidOff: String
    val dueBillsCount: (Int) -> String
    val allCashPaid: String
    val scheduleTodayTitle: String
    val scheduleTomorrowTitle: String
    val seeAll: String
    val noLessonsOnDay: (String) -> String
    val subjectTeacherFallback: String
    val classroomFallback: String
    val pendingTasksHeader: String
    val submitAction: String
    val allTasksDoneMsg: String
    val stickyNotesQuickTitle: String
    val stickyNotesQuickEmpty: String
    val openStudySpace: String
    val extracurricularHeader: String
    val seeSchedule: String
    val markDoneDesc: String
    // Academic
    val academicTitle: String
    val schoolDataPill: String
    val acadTabSchedule: String
    val acadTabGrades: String
    val acadTabExams: String
    val acadTabAttendance: String
    val weekPatternLabel: String
    val weekOdd: String
    val weekEven: String
    val weekAll: String
    val prepForDayTitle: (String) -> String
    val editBagChecklistDesc: String
    val bagContentsLabel: String
    val scheduleForDayHeader: (String) -> String
    val noScheduleToday: String
    val bagEditorTitle: (String) -> String
    val bagEditorFieldLabel: String
    val reportAverageLabel: String
    val reportAverageDesc: (Int) -> String
    val gradeQuizLabel: String
    val gradeMidtermLabel: String
    val gradeTaskLabel: String
    val subjectGradesHeader: String
    val examsAndTopicsHeader: String
    val calendarAndHolidaysHeader: String
    val syncHolidaysBtn: String
    val syncingHolidays: String
    val syncHolidaysSuccess: (Int) -> String
    val syncHolidaysError: String
    val attendanceSummaryTitle: String
    val attendanceTeacherDesc: (Int) -> String
    val attendanceHistoryHeader: String
    val attPresent: String
    val attSick: String
    val attPermit: String
    val attAbsent: String
    val evExam: String
    val evHoliday: String
    val evAnnouncement: String
    val evActivity: String
    // Tasks & Group Submissions
    val tasksTitle: String
    val tasksProgressLabel: String
    val tasksCompletedRatio: (Int, Int) -> String
    val tasksProgressDesc: String
    val taskTabAll: String
    val taskTabIndividual: String
    val taskTabGroup: String
    val teacherGroupAssignmentsHeader: String
    val taskTabEkskul: String
    val taskTypeIndividual: String
    val taskTypeGroup: String
    val statusTodo: String
    val statusInProgress: String
    val statusSubmitted: String
    val noTasksInCategory: String
    val duePrefix: (String) -> String
    val groupMembersPrefix: (String) -> String
    val startWorkingBtn: String
    val submitTaskBtn: String
    val submittedWaitingGrade: String
    val statusGraded: String
    val assignmentSubmitError: String
    val submitTaskDialogTitle: String
    val submitTaskNoteLabel: String
    val submitTaskNoteHint: String
    val submitTaskAnswerRequired: String
    val submitConfirmBtn: String
    val coachPrefix: (String) -> String
    // Group Submission per Subject
    val groupManagerHeader: String
    val groupSubjectFilterLabel: String
    val groupAddBtn: String
    val groupEmptyTitle: String
    val groupEmptyDesc: String
    val groupFormAddTitle: String
    val groupFormEditTitle: String
    val groupSubjectLabel: String
    val groupCustomSubjectLabel: String
    val groupNameLabel: String
    val groupNamePlaceholder: String
    val groupMembersLabel: String
    val groupMembersPlaceholder: String
    val groupTaskTitleLabel: String
    val groupTaskDescLabel: String
    val groupDueDateLabel: String
    val groupStatusLabel: String
    val groupSubmissionNoteLabel: String
    val groupSavingProgress: String
    val groupDeleteConfirmTitle: String
    val groupDeleteConfirmDesc: (String, String) -> String
    // Study Space + Sticky Notes + Dictionary + Periodic Table
    val studyTitle: String
    val studyTabFocus: String
    val studyTabEbooks: String
    val studyTabNotes: String
    val studyTabSticky: String
    val studyTabFlashcards: String
    val studyTabTools: String
    val pomodoroBadge: String
    val pomodoroSessionsDone: (Int) -> String
    val pomodoroFocus: String
    val pomodoroShortBreak: String
    val pomodoroLongBreak: String
    val pomodoroPause: String
    val pomodoroStart: String
    val pomodoroTipTitle: String
    val pomodoroTipBody: String
    val ebookShelfHeader: (Int) -> String
    val addEbookBtn: String
    val deleteBookDesc: String
    val ebookPagesRead: (Int, Int) -> String
    val saveProgress: String
    val addEbookDialogTitle: String
    val bookTitleLabel: String
    val subjectLabel: String
    val authorLabel: String
    val totalPagesLabel: String
    val summaryLabel: String
    val attachPdfOptional: String
    val pdfAttached: String
    val notesHeader: String
    val addNoteBtn: String
    val deleteNoteDesc: String
    val notesDialogTitle: String
    val noteTitleLabel: String
    val noteContentLabel: String
    val attachWhiteboardPhoto: String
    val changePhoto: String
    // Sticky Notes
    val stickyHeader: (Int) -> String
    val stickyAddBtn: String
    val stickyEmptyTitle: String
    val stickyEmptyDesc: String
    val stickyDialogAddTitle: String
    val stickyDialogEditTitle: String
    val stickyTitleLabel: String
    val stickyContentLabel: String
    val stickyColorLabel: String
    val stickyColorLavender: String
    val stickyColorMint: String
    val stickyColorButter: String
    val stickyColorPeach: String
    val stickyMoveUp: String
    val stickyMoveDown: String
    // Flashcards
    val flashcardsHeader: (Int) -> String
    val addFlashcardBtn: String
    val masteredLabel: String
    val reviewLabel: String
    val answerLabel: String
    val questionLabel: String
    val tapToFlip: String
    val repeatBtn: String
    val markMasteredBtn: String
    val addFlashcardDialogTitle: String
    val questionInputLabel: String
    val answerInputLabel: String
    // Dictionary API Tool
    val dictTitle: String
    val dictSubtitle: String
    val dictPlaceholder: String
    val dictSearchBtn: String
    val dictNotFound: String
    val dictNetworkError: String
    val dictSynonymsPrefix: String
    // Calculator & Periodic Table
    val calculatorTitle: String
    val periodicTitle: String
    val periodicSubtitle: String
    val periodicSearchPlaceholder: String
    val periodicCategoryFilterLabel: String
    val periodicAddElementBtn: String
    val periodicEditElementBtn: String
    val periodicResetBtn: String
    val periodicAtomicMass: String
    val periodicGroupLabel: String
    val periodicPeriodLabel: String
    val periodicCategoryLabel: String
    val periodicNotesLabel: String
    val periodicNoNotes: String
    val periodicEditDialogTitle: String
    val periodicAddDialogTitle: String
    val periodicNumberLabel: String
    val periodicSymbolLabel: String
    val periodicNameLabel: String
    val periodicLanthanideLabel: String
    val periodicActinideLabel: String
    val periodicCustomRowLabel: String
    val periodicScrollHint: String
    // Finance & Class Cash Tomorrow
    val financeTitle: String
    val recordBtn: String
    val goalBtn: String
    val allowanceBalance: String
    val classCashBalanceLabel: String
    val myPaidCashLabel: String
    val savingsBalanceLabel: String
    val savingsTargetTotalLabel: String
    val savingsRemainingLabel: String
    val incomeLabel: String
    val expenseLabel: String
    val finTabAllowance: String
    val finTabClassCash: String
    val finTabSavings: String
    val txHistoryHeader: String
    val classCashHeader: String
    val paidOnDate: (String) -> String
    val nominalLabel: (String) -> String
    val payCashBtn: String
    val cashHistoryHeader: String
    val cashPaymentFailed: String
    val weeklyCashScheduleTitle: String
    val weeklyCashScheduleDesc: String
    val weeklyCashAmountPerWeek: String
    val weeklyCashFixedShort: String
    val tomorrowCashTitle: String
    val tomorrowCashSubtitle: String
    val tomorrowCashInputLabel: String
    val tomorrowCashThousandsPreview: (Int, String) -> String
    val tomorrowCashSetBtn: String
    val tomorrowCashPayNowBtn: String
    val tomorrowCashValidationErr: String
    val setTomorrowCashShort: String
    val tomorrowCashPlannedSub: String
    val setTomorrowCashBtn: String
    val classCashTotalLabel: String
    val savingsGoalHeader: String
    val progressAchieved: (Int) -> String
    val depositBtn: String
    val addTxDialogTitle: String
    val descriptionLabel: String
    val amountRpLabel: String
    val newGoalDialogTitle: String
    val goalNameLabel: String
    val goalTargetRpLabel: String
    val depositDialogTitle: (String) -> String
    val depositAmountLabel: String
    val depositConfirmBtn: String
    // Valid Feedback Feature & Global Action Feedback
    val feedbackTitle: String
    val feedbackSubtitle: String
    val feedbackCardTitle: String
    val feedbackCardDesc: String
    val feedbackOpenBtn: String
    val feedbackBadgeValidated: String
    val feedbackCategoryLabel: String
    val feedbackRatingLabel: String
    val feedbackMessageLabel: String
    val feedbackMessagePlaceholder: String
    val feedbackSubmitBtn: String
    val feedbackValidationReady: String
    val feedbackValidationHint: (Int) -> String
    val feedbackHistoryHeader: String
    val feedbackEmptyMsg: String
    val feedbackErrRating: String
    val feedbackErrCategory: String
    val feedbackErrMinLength: String
    val feedbackSubmittedBanner: String
    val feedbackDeletedBanner: String
    val tomorrowCashSavedBanner: (String) -> String
    val tomorrowCashPaidBanner: (String) -> String
    val feedbackTxRecorded: String
    val feedbackSavingsDeposited: (String) -> String
    val feedbackTaskSubmitted: String
    val feedbackPeriodicSaved: (String) -> String
    val feedbackPeriodicReset: String
    val feedbackBagSaved: String
    val refreshSuccessBanner: String
    val refreshLocalBanner: String
    val refreshErrorBanner: String
    val refreshSessionExpiredBanner: String
    // Reminders & Settings
    val remindersTitle: String
    val nightReminderTitle: String
    val nightReminderSub: String
    val nightPreviewTitle: (String) -> String
    val noSubjectsTomorrow: String
    val subjectsTomorrowPrefix: (String) -> String
    val pendingTasksCountLine: (Int) -> String
    val toggleTaskDeadline: String
    val toggleExamReminder: String
    val toggleCashReminder: String
    val enablePushNotificationsBtn: String
    val pushNotificationsEnabledToast: String
    val pushNotificationsPermissionDeniedToast: String
    val pushNotificationsSetupMissingToast: String
    val sendPrepNotifBtn: String
    val notifPermissionDeniedToast: String
    val notifSentToast: String
    val settingsTitle: String
    val nicknameTitle: String
    val nicknameUpdatedToast: String
    val languageSectionTitle: String
    val languageComboLabel: String
    val time24hTitle: String
    val time24hSub: String
    val saturdaySchoolTitle: String
    val saturdaySchoolSub: String
    val widgetPreviewTitle: String
    val widgetLabel: String
    val widgetTomorrowPrefix: (String) -> String
    val backupSectionTitle: String
    val backupSectionDesc: String
    val copyJsonBtn: String
    val jsonCopiedToast: String
    val exportShareBtn: String
    val activeAccountTitle: String
    val logoutBtn: String
    val deleteAccountBtn: String
    val deleteAccountTitle: String
    val deleteAccountWarning: String
    val deleteAccountConsequences: String
    val deleteAccountConfirmBtn: String
    val deleteAccountDoneToast: String
}

private object IndonesianStrings : AppStrings {
    override val lang = AppLanguage.ID
    override val appName = "Classify"
    override val studentCompanion = "Pendamping Belajar Siswa"
    override val studentMode = "Mode Siswa"
    override val defaultStudentName = "Pelajar"
    override val cancel = "Batal"
    override val save = "Simpan"
    override val delete = "Hapus"
    override val edit = "Ubah"
    override val close = "Tutup"
    override val confirm = "Konfirmasi"
    override val add = "Tambah"
    override val all = "Semua"
    override val search = "Cari"
    override val reset = "Reset"
    override val refreshContentDesc = "Segarkan data"
    override val loading = "Memuat..."
    override val emptyNoData = "Belum ada data."
    override val generalSubject = "Umum"
    override val navDashboard = "Beranda"
    override val navAcademic = "Akademik"
    override val navAnnouncements = "Info"
    override val navTasks = "Tugas"
    override val navStudy = "Belajar"
    override val navFinance = "Keuangan"
    override val announcementsTitle = "Pengumuman"
    override val announcementsSubtitle = "Info terbaru dari guru dan sekolah."
    override val announcementsEmptyTitle = "Belum ada pengumuman"
    override val announcementsEmptyMessage = "Pengumuman dari guru akan muncul di sini."
    override val announcementsLoading = "Memuat pengumuman…"
    override val themeSectionTitle = "Tema Tampilan (4 Pilihan)"
    override val themeLavenderLight = "Lavender Cerah"
    override val themeSageLight = "Sage Segar"
    override val themeMidnightDark = "Lavender Malam"
    override val themeForestDark = "Hutan Tenang"
    override val lightTag = "Terang"
    override val darkTag = "Gelap"
    override val splashTagline = "Hari sekolahmu, tertata rapi."
    override val welcomeHeadline = "Selamat Datang!"
    override val welcomeSubtitle = "ATUR HARI SEKOLAHMU"
    override val welcomeFeature1Title = "Jadwal & Persiapan Besok"
    override val welcomeFeature1Desc = "Cek seragam, piket, jadwal ganjil/genap, dan pengingat malam."
    override val welcomeFeature2Title = "Tugas & Kelompok per Mapel"
    override val welcomeFeature2Desc = "Kelola tugas individu, kelompok, anggota, dan status pengumpulan."
    override val welcomeFeature3Title = "Ruang Belajar Lengkap"
    override val welcomeFeature3Desc = "Pomodoro, Sticky Note, Kamus Inggris, Kalkulator & Tabel Periodik."
    override val welcomeContinue = "Mulai"
    override val welcomeThemeSwitchHint = "Pilih tema & bahasa"
    override val authModeLogin = "Masuk"
    override val authModeRegister = "Masuk"
    override val authLoginTitle = "Masuk"
    override val authLoginSubtitle = "Masuk ke ruang belajar Classify"
    override val authRegisterTitle = "Buat Akun Siswa"
    override val authRegisterSubtitle = "Simpan profil akunmu secara aman di perangkat ini."
    override val authGreetingPreview: (String) -> String = { name -> "Sapaan beranda: Halo, $name!" }
    override val authFullNameLabel = "Nama Siswa"
    override val authFullNamePlaceholder = "Contoh: Budi Santoso"
    override val authClassLabel = "Kelas"
    override val authClassPlaceholder = "Contoh: XI IPA 2"
    override val authEmailLabel = "Email Siswa"
    override val authEmailPlaceholder = "nama@sekolah.sch.id"
    override val authPasswordLabel = "Kata Sandi"
    override val authPasswordPlaceholder = "Minimal 6 karakter"
    override val authConfirmPasswordLabel = "Konfirmasi Kata Sandi"
    override val authConfirmPasswordPlaceholder = "Ulangi kata sandi"
    override val authShowPassword = "Lihat kata sandi"
    override val authHidePassword = "Sembunyikan kata sandi"
    override val authLoginButton = "Masuk ke Beranda"
    override val authRegisterButton = "Daftar & Masuk"
    override val authSwitchToRegister = "Belum punya akun? Buat Akun"
    override val authSwitchToLogin = "Sudah punya akun? Masuk"
    override val authHighlightNight = "Pengingat Malam"
    override val authHighlightLocal = "Enkripsi Lokal Aman"
    override val authErrEmailRequired = "Email wajib diisi."
    override val authErrEmailInvalid = "Format email tidak valid."
    override val authErrPasswordRequired = "Kata sandi wajib diisi."
    override val authErrPasswordMin = "Kata sandi minimal 6 karakter."
    override val authErrNameRequired = "Nama siswa wajib diisi."
    override val authErrClassRequired = "Kelas wajib diisi."
    override val authErrPasswordMismatch = "Konfirmasi kata sandi tidak cocok."
    override val authErrAccountNotFound = "Email belum terdaftar. Pilih tab 'Buat Akun' untuk mendaftar."
    override val authErrWrongPassword = "Kata sandi salah. Silakan periksa kembali."
    override val authErrEmailExists = "Email ini sudah terdaftar. Silakan gunakan tab 'Masuk'."
    override val authSupabaseProfileMissing = "Akun ini belum tertaut ke profil siswa aktif."
    override val authSupabaseAccessDenied = "Akses ke data sekolah ditolak. Periksa izin authenticated dan kebijakan RLS Supabase."
    override val authSupabaseSyncFailed = "Data sekolah gagal dimuat dari Supabase. Coba lagi sebentar lagi."
    override val authBackToWelcome = "Kembali ke Selamat Datang"
    override val helloUser: (String) -> String = { name -> "Halo, $name!" }
    override val weekLabel: (String) -> String = { parity -> "Minggu $parity" }
    override val remindersButtonDesc = "Pengingat Malam & Notifikasi"
    override val settingsButtonDesc = "Personalisasi & Pengaturan"
    override val todayShortTab: (String) -> String = { d -> "Hari Ini ($d)" }
    override val tomorrowShortTab: (String) -> String = { d -> "Besok ($d)" }
    override val todaySummaryPill = "Ringkasan Hari Ini"
    override val tomorrowPrepPill = "Persiapan Besok"
    override val noLessonScheduled = "Tidak ada pelajaran terjadwal"
    override val entryBreakFormat: (String, String) -> String = { entry, brk -> "Masuk $entry • Istirahat $brk" }
    override val seeAcademicDetails = "Lihat rincian jam sekolah di tab Akademik"
    override val uniformLabel = "Seragam"
    override val picketLabel = "Piket Kelas"
    override val tasksThisWeekTitle = "Tugas Minggu Ini"
    override val activeCount: (Int) -> String = { n -> "$n Aktif" }
    override val pendingTasksSub: (Int) -> String = { n -> "$n belum selesai" }
    override val nearestExamTitle = "Ujian Terdekat"
    override val examSafe = "Aman"
    override val noExamYet = "Belum ada ujian"
    override val attendanceTitle = "Kehadiran"
    override val daysRecorded: (Int) -> String = { n -> "$n hari tercatat" }
    override val classCashTitle = "Uang Kas Kelas"
    override val paidOff = "Lunas"
    override val dueBillsCount: (Int) -> String = { n -> "$n Tagihan" }
    override val allCashPaid = "Semua kas terbayar"
    override val scheduleTodayTitle = "Jadwal Pelajaran Hari Ini"
    override val scheduleTomorrowTitle = "Jadwal Pelajaran Besok"
    override val seeAll = "Lihat Semua"
    override val noLessonsOnDay: (String) -> String = { d -> "Tidak ada jam pelajaran pada hari $d." }
    override val subjectTeacherFallback = "Guru Mapel"
    override val classroomFallback = "Kelas"
    override val pendingTasksHeader = "Tugas Belum Selesai"
    override val submitAction = "Kumpulkan"
    override val allTasksDoneMsg = "Mantap! Semua tugas sudah dikumpulkan."
    override val stickyNotesQuickTitle = "Sticky Note Belajar"
    override val stickyNotesQuickEmpty = "Belum ada sticky note. Catat pengingat cepat di Ruang Belajar."
    override val openStudySpace = "Buka Ruang Belajar"
    override val extracurricularHeader = "Jadwal Ekstrakurikuler"
    override val seeSchedule = "Lihat Jadwal"
    override val markDoneDesc = "Tandai selesai"
    override val academicTitle = "Akademik & Jadwal"
    override val schoolDataPill = "Data Sekolah"
    override val acadTabSchedule = "Jadwal"
    override val acadTabGrades = "Nilai"
    override val acadTabExams = "Ujian"
    override val acadTabAttendance = "Absensi"
    override val weekPatternLabel = "Pola Minggu"
    override val weekOdd = "Ganjil"
    override val weekEven = "Genap"
    override val weekAll = "Semua"
    override val prepForDayTitle: (String) -> String = { d -> "Perlengkapan $d" }
    override val editBagChecklistDesc = "Atur checklist tas"
    override val bagContentsLabel = "Isi Tas"
    override val scheduleForDayHeader: (String) -> String = { d -> "Jadwal Pelajaran ($d)" }
    override val noScheduleToday = "Belum ada jadwal pelajaran pada hari ini."
    override val bagEditorTitle: (String) -> String = { d -> "Isi Tas $d" }
    override val bagEditorFieldLabel = "Perlengkapan di tas (1 per baris)"
    override val reportAverageLabel = "Rata-Rata Nilai Rapor"
    override val reportAverageDesc: (Int) -> String = { n -> "Penilaian Guru dari $n mata pelajaran (Kuis, UTS, Tugas)" }
    override val gradeQuizLabel = "Kuis"
    override val gradeMidtermLabel = "UTS"
    override val gradeTaskLabel = "Tugas"
    override val subjectGradesHeader = "Daftar Nilai Mata Pelajaran"
    override val examsAndTopicsHeader = "Jadwal Ujian & Persiapan Materi"
    override val calendarAndHolidaysHeader = "Kalender Akademik & Hari Libur"
    override val syncHolidaysBtn = "Sinkronkan Hari Libur Nasional (API)"
    override val syncingHolidays = "Mengambil jadwal hari libur Indonesia..."
    override val syncHolidaysSuccess: (Int) -> String = { n -> "Berhasil menyinkronkan $n hari libur nasional Indonesia." }
    override val syncHolidaysError = "Gagal mengambil data hari libur. Periksa koneksi internet lalu coba lagi."
    override val attendanceSummaryTitle = "Ringkasan Kehadiran"
    override val attendanceTeacherDesc: (Int) -> String = { n -> "Tercatat oleh wali kelas ($n hari sekolah)" }
    override val attendanceHistoryHeader = "Riwayat Kehadiran"
    override val attPresent = "Hadir"
    override val attSick = "Sakit"
    override val attPermit = "Izin"
    override val attAbsent = "Alpa"
    override val evExam = "Ujian"
    override val evHoliday = "Hari Libur Nasional"
    override val evAnnouncement = "Pengumuman"
    override val evActivity = "Kegiatan Sekolah"
    override val tasksTitle = "Tugas & Kegiatan"
    override val tasksProgressLabel = "Progres Pengumpulan"
    override val tasksCompletedRatio: (Int, Int) -> String = { done, total -> "$done / $total Tugas Selesai" }
    override val tasksProgressDesc = "Pantau tugas individu, tugas kelompok dari guru, dan jadwal ekskul."
    override val taskTabAll = "Semua"
    override val taskTabIndividual = "Individu"
    override val taskTabGroup = "Kelompok"
    override val teacherGroupAssignmentsHeader = "Tugas Kelompok dari Guru"
    override val taskTabEkskul = "Ekskul"
    override val taskTypeIndividual = "Individu"
    override val taskTypeGroup = "Kelompok"
    override val statusTodo = "Belum Dikerjakan"
    override val statusInProgress = "Sedang Dikerjakan"
    override val statusSubmitted = "Sudah Dikumpulkan"
    override val noTasksInCategory = "Belum ada tugas di kategori ini."
    override val duePrefix: (String) -> String = { d -> "Tenggat $d" }
    override val groupMembersPrefix: (String) -> String = { m -> "Anggota Kelompok: $m" }
    override val startWorkingBtn = "Mulai Kerjakan"
    override val submitTaskBtn = "Kumpulkan Tugas"
    override val submittedWaitingGrade = "Sudah Dikumpulkan • Menunggu Nilai Guru"
    override val statusGraded = "Sudah Dinilai"
    override val assignmentSubmitError = "Tugas belum berhasil dikirim. Periksa koneksi lalu coba lagi."
    override val submitTaskDialogTitle = "Kumpulkan Tugas"
    override val submitTaskNoteLabel = "Jawaban / tautan pengumpulan"
    override val submitTaskNoteHint = "Tulis jawaban atau tautan yang dapat dibuka guru."
    override val submitTaskAnswerRequired = "Jawaban / tautan pengumpulan wajib diisi sebelum mengumpulkan."
    override val submitConfirmBtn = "Kirim & Kumpulkan"
    override val coachPrefix: (String) -> String = { c -> "Pembina: $c" }
    override val groupManagerHeader = "Pengumpulan Tugas Kelompok per Mapel"
    override val groupSubjectFilterLabel = "Filter Mata Pelajaran"
    override val groupAddBtn = "+ Tugas Kelompok"
    override val groupEmptyTitle = "Belum ada pengumpulan tugas kelompok"
    override val groupEmptyDesc = "Tambahkan tugas kelompok baru dan atur anggota serta kelompok khusus untuk mata pelajaran ini."
    override val groupFormAddTitle = "Tambah Pengumpulan Kelompok"
    override val groupFormEditTitle = "Ubah Tugas Kelompok"
    override val groupSubjectLabel = "Mata Pelajaran"
    override val groupCustomSubjectLabel = "Nama Mata Pelajaran Lainnya"
    override val groupNameLabel = "Nama Kelompok"
    override val groupNamePlaceholder = "Contoh: Kelompok 2 - Hukum Newton"
    override val groupMembersLabel = "Anggota Kelompok"
    override val groupMembersPlaceholder = "Contoh: Raka, Sinta, Dika (pisahkan koma)"
    override val groupTaskTitleLabel = "Judul Tugas"
    override val groupTaskDescLabel = "Deskripsi / Kebutuhan Pengumpulan"
    override val groupDueDateLabel = "Tenggat Waktu (YYYY-MM-DD)"
    override val groupStatusLabel = "Status Pengumpulan"
    override val groupSubmissionNoteLabel = "Catatan / Link Pengumpulan"
    override val groupSavingProgress = "Menyimpan pengumpulan kelompok..."
    override val groupDeleteConfirmTitle = "Hapus Pengumpulan Kelompok?"
    override val groupDeleteConfirmDesc: (String, String) -> String = { title, subj -> "Tugas \"$title\" pada mata pelajaran $subj akan dihapus permanen." }
    override val studyTitle = "Ruang Belajar"
    override val studyTabFocus = "Fokus"
    override val studyTabEbooks = "E-Book"
    override val studyTabNotes = "Catatan"
    override val studyTabSticky = "Sticky Note"
    override val studyTabFlashcards = "Hafalan"
    override val studyTabTools = "Alat"
    override val pomodoroBadge = "Timer Pomodoro"
    override val pomodoroSessionsDone: (Int) -> String = { n -> "$n sesi selesai" }
    override val pomodoroFocus = "Fokus"
    override val pomodoroShortBreak = "Istirahat"
    override val pomodoroLongBreak = "Istirahat Panjang"
    override val pomodoroPause = "Jeda"
    override val pomodoroStart = "Mulai Fokus"
    override val pomodoroTipTitle = "Tips Belajar Efektif"
    override val pomodoroTipBody = "Fokus penuh selama 25 menit tanpa gangguan, lalu istirahat 5 menit. Gunakan Sticky Note dan Kartu Hafalan untuk merangkum poin penting."
    override val ebookShelfHeader: (Int) -> String = { n -> "Rak Buku Digital ($n)" }
    override val addEbookBtn = "+ Tambah E-Book"
    override val deleteBookDesc = "Hapus buku"
    override val ebookPagesRead: (Int, Int) -> String = { cur, tot -> "Halaman dibaca: $cur / $tot" }
    override val saveProgress = "Simpan Progres"
    override val addEbookDialogTitle = "Tambah E-Book ke Rak"
    override val bookTitleLabel = "Judul Buku"
    override val subjectLabel = "Mata Pelajaran"
    override val authorLabel = "Penulis / Penerbit"
    override val totalPagesLabel = "Total Halaman"
    override val summaryLabel = "Daftar Bab / Ringkasan"
    override val attachPdfOptional = "Pilih File PDF (Opsional)"
    override val pdfAttached = "PDF Terlampir"
    override val notesHeader = "Catatan & Foto Papan Tulis"
    override val addNoteBtn = "+ Buat Catatan"
    override val deleteNoteDesc = "Hapus catatan"
    override val notesDialogTitle = "Catatan & Foto Papan Tulis"
    override val noteTitleLabel = "Judul Catatan"
    override val noteContentLabel = "Isi Catatan"
    override val attachWhiteboardPhoto = "Lampirkan Foto Papan Tulis"
    override val changePhoto = "Foto Terpilih (Ganti)"
    override val stickyHeader: (Int) -> String = { n -> "Sticky Note Belajar ($n)" }
    override val stickyAddBtn = "+ Sticky Note"
    override val stickyEmptyTitle = "Belum ada Sticky Note"
    override val stickyEmptyDesc = "Buat catatan tempel warna pastel untuk rumus cepat, target harian, atau pengingat belajar."
    override val stickyDialogAddTitle = "Buat Sticky Note"
    override val stickyDialogEditTitle = "Ubah Sticky Note"
    override val stickyTitleLabel = "Judul Singkat"
    override val stickyContentLabel = "Isi Catatan Tempel"
    override val stickyColorLabel = "Warna Pastel"
    override val stickyColorLavender = "Lavender"
    override val stickyColorMint = "Mint"
    override val stickyColorButter = "Kuning Lembut"
    override val stickyColorPeach = "Persik"
    override val stickyMoveUp = "Geser naik"
    override val stickyMoveDown = "Geser turun"
    override val flashcardsHeader: (Int) -> String = { n -> "Kartu Hafalan ($n)" }
    override val addFlashcardBtn = "+ Tambah Kartu"
    override val masteredLabel = "Hafal"
    override val reviewLabel = "Perlu Ulang"
    override val answerLabel = "Jawaban:"
    override val questionLabel = "Pertanyaan:"
    override val tapToFlip = "Ketuk kartu untuk balik"
    override val repeatBtn = "Ulangi"
    override val markMasteredBtn = "Tandai Hafal"
    override val addFlashcardDialogTitle = "Buat Kartu Hafalan"
    override val questionInputLabel = "Pertanyaan / Istilah"
    override val answerInputLabel = "Jawaban / Penjelasan"
    override val dictTitle = "Kamus Istilah Inggris (API)"
    override val dictSubtitle = "Cari definisi, fonetik, contoh kalimat, dan sinonim kata bahasa Inggris."
    override val dictPlaceholder = "Masukkan kata bahasa Inggris (mis. velocity)"
    override val dictSearchBtn = "Cari"
    override val dictNotFound = "Kata tidak ditemukan di kamus."
    override val dictNetworkError = "Gagal terhubung ke API Kamus. Periksa koneksi internet."
    override val dictSynonymsPrefix = "Sinonim: "
    override val calculatorTitle = "Kalkulator Pelajar"
    override val periodicTitle = "Tabel Periodik Unsur"
    override val periodicSubtitle = "Ketuk unsur untuk detail lengkap, ubah catatan, atau tambah unsur kustom."
    override val periodicSearchPlaceholder = "Cari nama, simbol, atau nomor atom..."
    override val periodicCategoryFilterLabel = "Golongan Unsur"
    override val periodicAddElementBtn = "+ Unsur"
    override val periodicEditElementBtn = "Ubah Unsur"
    override val periodicResetBtn = "Reset Default"
    override val periodicAtomicMass = "Massa Atom"
    override val periodicGroupLabel = "Golongan"
    override val periodicPeriodLabel = "Periode"
    override val periodicCategoryLabel = "Kategori"
    override val periodicNotesLabel = "Catatan Belajar Pribadi"
    override val periodicNoNotes = "Belum ada catatan pribadi untuk unsur ini."
    override val periodicEditDialogTitle = "Ubah Detail Unsur"
    override val periodicAddDialogTitle = "Tambah Unsur Kustom"
    override val periodicNumberLabel = "Nomor Atom"
    override val periodicSymbolLabel = "Simbol Kimia"
    override val periodicNameLabel = "Nama Unsur"
    override val periodicLanthanideLabel = "Lantanida (58–71)"
    override val periodicActinideLabel = "Aktinida (90–103)"
    override val periodicCustomRowLabel = "Unsur Kustom"
    override val periodicScrollHint = "Geser tabel ke samping • Ketuk unsur untuk detail"
    override val financeTitle = "Keuangan Pribadi"
    override val recordBtn = "Catat"
    override val goalBtn = "Target"
    override val allowanceBalance = "Saldo Uang Jajan"
    override val classCashBalanceLabel = "Saldo Uang Kas"
    override val myPaidCashLabel = "Kas Saya Terbayar"
    override val savingsBalanceLabel = "Saldo Tabungan"
    override val savingsTargetTotalLabel = "Total Target"
    override val savingsRemainingLabel = "Sisa Target"
    override val incomeLabel = "Pemasukan"
    override val expenseLabel = "Pengeluaran"
    override val finTabAllowance = "Uang Jajan"
    override val finTabClassCash = "Uang Kas"
    override val finTabSavings = "Tabungan"
    override val txHistoryHeader = "Riwayat Pemasukan & Pengeluaran"
    override val classCashHeader = "Pembayaran Uang Kas Besok"
    override val paidOnDate: (String) -> String = { d -> "Dibayar $d" }
    override val nominalLabel: (String) -> String = { amt -> "Nominal $amt" }
    override val payCashBtn = "Bayar Sekarang"
    override val cashHistoryHeader = "Riwayat Pembayaran Kas"
    override val cashPaymentFailed = "Pembayaran kas gagal disimpan. Coba lagi."
    override val weeklyCashScheduleTitle = "Kas Tetapan Mingguan"
    override val weeklyCashScheduleDesc = "Iuran wajib kelas yang perlu dibayar setiap minggunya."
    override val weeklyCashAmountPerWeek = "Rp 3.000 / minggu"
    override val weeklyCashFixedShort = "Tetapan Rp 3.000/mg"
    override val tomorrowCashTitle = "Mau Bayar Kas Berapa Ribu Besok?"
    override val tomorrowCashSubtitle = "Pilih atau isi nominal dalam ribuan rupiah untuk disiapkan dan dibayar besok."
    override val tomorrowCashInputLabel = "Nominal Bayar Besok (Ribuan / Rp)"
    override val tomorrowCashThousandsPreview: (Int, String) -> String = { rb, formatted -> "$rb ribu • $formatted" }
    override val tomorrowCashSetBtn = "Simpan untuk Besok"
    override val tomorrowCashPayNowBtn = "Bayar Kas Sekarang"
    override val tomorrowCashValidationErr = "Masukkan nominal minimal Rp 1.000 agar valid."
    override val setTomorrowCashShort = "Atur Besok"
    override val tomorrowCashPlannedSub = "Rencana bayar besok"
    override val setTomorrowCashBtn = "Atur Bayar Besok"
    override val classCashTotalLabel = "Total Kas Kelas"
    override val savingsGoalHeader = "Target Tabungan"
    override val progressAchieved: (Int) -> String = { pct -> "$pct% tercapai" }
    override val depositBtn = "+ Nabung"
    override val addTxDialogTitle = "Catat Transaksi"
    override val descriptionLabel = "Keterangan"
    override val amountRpLabel = "Nominal (Rp)"
    override val newGoalDialogTitle = "Target Tabungan Baru"
    override val goalNameLabel = "Nama Target"
    override val goalTargetRpLabel = "Target (Rp)"
    override val depositDialogTitle: (String) -> String = { t -> "Nabung: $t" }
    override val depositAmountLabel = "Jumlah Setoran (Rp)"
    override val depositConfirmBtn = "Setor"
    override val feedbackTitle = "Valid Feedback"
    override val feedbackSubtitle = "Kirim masukan & evaluasi tervalidasi untuk membantu pengembangan Classify."
    override val feedbackCardTitle = "Valid Feedback & Masukan"
    override val feedbackCardDesc = "Beri rating dan ulasan tervalidasi langsung dari ruang belajarmu."
    override val feedbackOpenBtn = "Beri Feedback"
    override val feedbackBadgeValidated = "Tervalidasi"
    override val feedbackCategoryLabel = "Kategori Masukan"
    override val feedbackRatingLabel = "Penilaian Bintang (1–5)"
    override val feedbackMessageLabel = "Pesan Masukan"
    override val feedbackMessagePlaceholder = "Tulis pengalaman atau saranmu (minimal 10 karakter)..."
    override val feedbackSubmitBtn = "Kirim Valid Feedback"
    override val feedbackValidationReady = "Valid • Siap dikirim & disimpan"
    override val feedbackValidationHint: (Int) -> String = { len -> "Butuh ${10 - len} karakter lagi agar feedback valid" }
    override val feedbackHistoryHeader = "Riwayat Feedback Tervalidasi"
    override val feedbackEmptyMsg = "Belum ada feedback tersimpan. Jadilah yang pertama memberi ulasan valid!"
    override val feedbackErrRating = "Pilih penilaian bintang 1 hingga 5 terlebih dahulu."
    override val feedbackErrCategory = "Pilih kategori feedback terlebih dahulu."
    override val feedbackErrMinLength = "Isi pesan feedback minimal 10 karakter agar valid."
    override val feedbackSubmittedBanner = "Feedback valid berhasil dikirim & tersimpan!"
    override val feedbackDeletedBanner = "Riwayat feedback dihapus."
    override val tomorrowCashSavedBanner: (String) -> String = { amt -> "Rencana bayar kas besok ($amt) berhasil disimpan!" }
    override val tomorrowCashPaidBanner: (String) -> String = { amt -> "Pembayaran uang kas $amt berhasil dicatat!" }
    override val feedbackTxRecorded = "Transaksi keuangan berhasil dicatat!"
    override val feedbackSavingsDeposited: (String) -> String = { amt -> "Setoran tabungan $amt berhasil ditambahkan!" }
    override val feedbackTaskSubmitted = "Tugas berhasil dikumpulkan!"
    override val feedbackPeriodicSaved: (String) -> String = { sym -> "Detail unsur $sym berhasil disimpan!" }
    override val feedbackPeriodicReset = "Tabel periodik dikembalikan ke 118 unsur standar."
    override val feedbackBagSaved = "Checklist tas sekolah berhasil diperbarui!"
    override val refreshSuccessBanner = "Data sekolah & akun berhasil diperbarui!"
    override val refreshLocalBanner = "Data halaman berhasil disegarkan!"
    override val refreshErrorBanner = "Gagal menyegarkan data. Periksa koneksi internet Anda."
    override val refreshSessionExpiredBanner = "Sesi masuk berakhir. Silakan masuk kembali."
    override val remindersTitle = "Pengingat & Persiapan"
    override val nightReminderTitle = "Pengingat Malam"
    override val nightReminderSub = "Persiapan sekolah besok"
    override val nightPreviewTitle: (String) -> String = { d -> "Preview Malam Ini ($d):" }
    override val noSubjectsTomorrow = "Tidak ada"
    override val subjectsTomorrowPrefix: (String) -> String = { s -> "• Mapel besok: $s" }
    override val pendingTasksCountLine: (Int) -> String = { n -> "• Tugas belum selesai: $n tugas" }
    override val toggleTaskDeadline = "Pengingat Tenggat Tugas"
    override val toggleExamReminder = "Pengingat Ujian"
    override val toggleCashReminder = "Pengingat Pembayaran Uang Kas"
    override val enablePushNotificationsBtn = "Aktifkan Notifikasi Push"
    override val pushNotificationsEnabledToast = "Notifikasi push diaktifkan untuk perangkat ini."
    override val pushNotificationsPermissionDeniedToast = "Izin notifikasi diperlukan untuk menerima push."
    override val pushNotificationsSetupMissingToast = "Konfigurasi Firebase untuk aplikasi ini belum tersedia."
    override val sendPrepNotifBtn = "Kirim Notifikasi Persiapan Besok"
    override val notifPermissionDeniedToast = "Izin notifikasi ditolak; ringkasan tampil di dalam aplikasi."
    override val notifSentToast = "Notifikasi persiapan besok dikirim!"
    override val settingsTitle = "Personalisasi & Pengaturan"
    override val nicknameTitle = "Nama Panggilan"
    override val nicknameUpdatedToast = "Nama diperbarui"
    override val languageSectionTitle = "Bahasa Aplikasi"
    override val languageComboLabel = "Pilih Bahasa"
    override val time24hTitle = "Format Waktu 24 Jam"
    override val time24hSub = "Tampilkan jam seperti 14:30 vs 2:30 PM"
    override val saturdaySchoolTitle = "Hari Sekolah sampai Sabtu"
    override val saturdaySchoolSub = "Aktifkan jika sekolah masuk hari Sabtu"
    override val widgetPreviewTitle = "Preview Widget HP"
    override val widgetLabel = "Widget Classify"
    override val widgetTomorrowPrefix: (String) -> String = { d -> "Besok: $d" }
    override val backupSectionTitle = "Cadangkan Data Lokal"
    override val backupSectionDesc = "Simpan cadangan JSON jadwal, tugas, nilai, dan catatanmu secara offline."
    override val copyJsonBtn = "Salin JSON"
    override val jsonCopiedToast = "Cadangan JSON disalin ke clipboard!"
    override val exportShareBtn = "Ekspor / Bagikan"
    override val activeAccountTitle = "Akun Aktif"
    override val logoutBtn = "Keluar"
    override val deleteAccountBtn = "Hapus Akun"
    override val deleteAccountTitle = "Hapus Akun Permanen?"
    override val deleteAccountWarning = "Tindakan ini tidak dapat dibatalkan."
    override val deleteAccountConsequences = "Menghapus akun akan menghapus kredensial akun lokal, profil, sticky note, pengumpulan tugas kelompok, catatan belajar, flashcard, serta riwayat keuangan pribadi dari perangkat ini."
    override val deleteAccountConfirmBtn = "Ya, Hapus Akun"
    override val deleteAccountDoneToast = "Akun dan data pribadi berhasil dihapus."
}

private object EnglishStrings : AppStrings {
    override val lang = AppLanguage.EN
    override val appName = "Classify"
    override val studentCompanion = "Student Study Companion"
    override val studentMode = "Student Mode"
    override val defaultStudentName = "Student"
    override val cancel = "Cancel"
    override val save = "Save"
    override val delete = "Delete"
    override val edit = "Edit"
    override val close = "Close"
    override val confirm = "Confirm"
    override val add = "Add"
    override val all = "All"
    override val search = "Search"
    override val reset = "Reset"
    override val refreshContentDesc = "Refresh data"
    override val loading = "Loading..."
    override val emptyNoData = "No data available yet."
    override val generalSubject = "General"
    override val navDashboard = "Home"
    override val navAcademic = "Academic"
    override val navAnnouncements = "News"
    override val navTasks = "Tasks"
    override val navStudy = "Study"
    override val navFinance = "Finance"
    override val announcementsTitle = "Announcements"
    override val announcementsSubtitle = "Updates from your teachers and school."
    override val announcementsEmptyTitle = "No announcements yet"
    override val announcementsEmptyMessage = "Announcements from your teachers will appear here."
    override val announcementsLoading = "Loading announcements…"
    override val themeSectionTitle = "Display Theme (4 Themes)"
    override val themeLavenderLight = "Lavender Light"
    override val themeSageLight = "Sage Breeze"
    override val themeMidnightDark = "Midnight Lavender"
    override val themeForestDark = "Forest Slate"
    override val lightTag = "Light"
    override val darkTag = "Dark"
    override val splashTagline = "Your school day, sorted."
    override val welcomeHeadline = "Welcome!"
    override val welcomeSubtitle = "ORGANIZE YOUR SCHOOL DAY"
    override val welcomeFeature1Title = "Schedules & Tomorrow Prep"
    override val welcomeFeature1Desc = "Check uniforms, duty rosters, odd/even weeks, and night reminders."
    override val welcomeFeature2Title = "Tasks & Subject Groups"
    override val welcomeFeature2Desc = "Track individual and group submissions per subject effortlessly."
    override val welcomeFeature3Title = "Complete Study Space"
    override val welcomeFeature3Desc = "Pomodoro timer, Sticky Notes, English Dictionary, Calculator & Periodic Table."
    override val welcomeContinue = "Get Started"
    override val welcomeThemeSwitchHint = "Choose theme & language"
    override val authModeLogin = "Sign In"
    override val authModeRegister = "Sign In"
    override val authLoginTitle = "Sign In"
    override val authLoginSubtitle = "Sign in to your Classify workspace"
    override val authRegisterTitle = "Create Student Account"
    override val authRegisterSubtitle = "Store your local student profile securely on this device."
    override val authGreetingPreview: (String) -> String = { name -> "Home greeting: Hello, $name!" }
    override val authFullNameLabel = "Student Name"
    override val authFullNamePlaceholder = "Example: Budi Santoso"
    override val authClassLabel = "Class"
    override val authClassPlaceholder = "Example: Grade 11 Science 2"
    override val authEmailLabel = "Student Email"
    override val authEmailPlaceholder = "name@school.edu"
    override val authPasswordLabel = "Password"
    override val authPasswordPlaceholder = "Minimum 6 characters"
    override val authConfirmPasswordLabel = "Confirm Password"
    override val authConfirmPasswordPlaceholder = "Re-enter password"
    override val authShowPassword = "Show password"
    override val authHidePassword = "Hide password"
    override val authLoginButton = "Sign In to Home"
    override val authRegisterButton = "Register & Sign In"
    override val authSwitchToRegister = "Don't have an account? Create Account"
    override val authSwitchToLogin = "Already have an account? Sign In"
    override val authHighlightNight = "Night Reminders"
    override val authHighlightLocal = "Secure Local Hash"
    override val authErrEmailRequired = "Email is required."
    override val authErrEmailInvalid = "Please enter a valid email address."
    override val authErrPasswordRequired = "Password is required."
    override val authErrPasswordMin = "Password must be at least 6 characters."
    override val authErrNameRequired = "Student name is required."
    override val authErrClassRequired = "Class is required."
    override val authErrPasswordMismatch = "Password confirmation does not match."
    override val authErrAccountNotFound = "No local account found for this email. Switch to 'Create Account' to register."
    override val authErrWrongPassword = "Incorrect password. Please try again."
    override val authErrEmailExists = "This email is already registered. Please switch to 'Sign In'."
    override val authSupabaseProfileMissing = "This account is not linked to an active student profile."
    override val authSupabaseAccessDenied = "Access to school data was denied. Check the Supabase authenticated role and RLS policies."
    override val authSupabaseSyncFailed = "Could not load school data from Supabase. Try again shortly."
    override val authBackToWelcome = "Back to Welcome"
    override val helloUser: (String) -> String = { name -> "Hello, $name!" }
    override val weekLabel: (String) -> String = { parity -> "$parity Week" }
    override val remindersButtonDesc = "Night Reminders & Alerts"
    override val settingsButtonDesc = "Personalization & Settings"
    override val todayShortTab: (String) -> String = { d -> "Today ($d)" }
    override val tomorrowShortTab: (String) -> String = { d -> "Tomorrow ($d)" }
    override val todaySummaryPill = "Today's Summary"
    override val tomorrowPrepPill = "Tomorrow Prep"
    override val noLessonScheduled = "No classes scheduled"
    override val entryBreakFormat: (String, String) -> String = { entry, brk -> "Starts $entry • Breaks $brk" }
    override val seeAcademicDetails = "View full school hours in Academic tab"
    override val uniformLabel = "Uniform"
    override val picketLabel = "Class Duty"
    override val tasksThisWeekTitle = "Tasks This Week"
    override val activeCount: (Int) -> String = { n -> "$n Active" }
    override val pendingTasksSub: (Int) -> String = { n -> "$n unfinished" }
    override val nearestExamTitle = "Next Exam"
    override val examSafe = "Clear"
    override val noExamYet = "No upcoming exam"
    override val attendanceTitle = "Attendance"
    override val daysRecorded: (Int) -> String = { n -> "$n days logged" }
    override val classCashTitle = "Class Cash"
    override val paidOff = "Paid"
    override val dueBillsCount: (Int) -> String = { n -> "$n Due" }
    override val allCashPaid = "All dues settled"
    override val scheduleTodayTitle = "Today's Class Schedule"
    override val scheduleTomorrowTitle = "Tomorrow's Class Schedule"
    override val seeAll = "See All"
    override val noLessonsOnDay: (String) -> String = { d -> "No scheduled classes on $d." }
    override val subjectTeacherFallback = "Subject Teacher"
    override val classroomFallback = "Classroom"
    override val pendingTasksHeader = "Unfinished Tasks"
    override val submitAction = "Submit"
    override val allTasksDoneMsg = "Great job! All tasks have been submitted."
    override val stickyNotesQuickTitle = "Study Sticky Notes"
    override val stickyNotesQuickEmpty = "No sticky notes yet. Pin quick reminders in Study Space."
    override val openStudySpace = "Open Study Space"
    override val extracurricularHeader = "Extracurricular Schedule"
    override val seeSchedule = "View Schedule"
    override val markDoneDesc = "Mark complete"
    override val academicTitle = "Academic & Schedule"
    override val schoolDataPill = "School Data"
    override val acadTabSchedule = "Schedule"
    override val acadTabGrades = "Grades"
    override val acadTabExams = "Exams"
    override val acadTabAttendance = "Attendance"
    override val weekPatternLabel = "Week Rotation"
    override val weekOdd = "Odd"
    override val weekEven = "Even"
    override val weekAll = "All"
    override val prepForDayTitle: (String) -> String = { d -> "$d Preparation" }
    override val editBagChecklistDesc = "Edit bag checklist"
    override val bagContentsLabel = "Bag Items"
    override val scheduleForDayHeader: (String) -> String = { d -> "Class Schedule ($d)" }
    override val noScheduleToday = "No classes scheduled for this day."
    override val bagEditorTitle: (String) -> String = { d -> "$d Bag Checklist" }
    override val bagEditorFieldLabel = "Items to pack (1 per line)"
    override val reportAverageLabel = "Report Grade Average"
    override val reportAverageDesc: (Int) -> String = { n -> "Teacher scores across $n subjects (Quiz, Midterm, Task)" }
    override val gradeQuizLabel = "Quiz"
    override val gradeMidtermLabel = "Midterm"
    override val gradeTaskLabel = "Task"
    override val subjectGradesHeader = "Subject Grades"
    override val examsAndTopicsHeader = "Exam Schedule & Study Checklist"
    override val calendarAndHolidaysHeader = "Academic Calendar & Holidays"
    override val syncHolidaysBtn = "Sync National Holidays (API)"
    override val syncingHolidays = "Fetching Indonesian national holidays..."
    override val syncHolidaysSuccess: (Int) -> String = { n -> "Synced $n Indonesian national holidays." }
    override val syncHolidaysError = "Failed to fetch holidays. Check your internet connection and retry."
    override val attendanceSummaryTitle = "Attendance Summary"
    override val attendanceTeacherDesc: (Int) -> String = { n -> "Recorded by homeroom teacher ($n school days)" }
    override val attendanceHistoryHeader = "Attendance History"
    override val attPresent = "Present"
    override val attSick = "Sick"
    override val attPermit = "Excused"
    override val attAbsent = "Absent"
    override val evExam = "Exam"
    override val evHoliday = "National Holiday"
    override val evAnnouncement = "Announcement"
    override val evActivity = "School Event"
    override val tasksTitle = "Tasks & Activities"
    override val tasksProgressLabel = "Submission Progress"
    override val tasksCompletedRatio: (Int, Int) -> String = { done, total -> "$done / $total Tasks Done" }
    override val tasksProgressDesc = "Track individual work, teacher-assigned group tasks, and club schedules."
    override val taskTabAll = "All"
    override val taskTabIndividual = "Individual"
    override val taskTabGroup = "Group"
    override val teacherGroupAssignmentsHeader = "Teacher-assigned group tasks"
    override val taskTabEkskul = "Clubs"
    override val taskTypeIndividual = "Individual"
    override val taskTypeGroup = "Group"
    override val statusTodo = "Not Started"
    override val statusInProgress = "In Progress"
    override val statusSubmitted = "Submitted"
    override val noTasksInCategory = "No tasks in this category yet."
    override val duePrefix: (String) -> String = { d -> "Due $d" }
    override val groupMembersPrefix: (String) -> String = { m -> "Group Members: $m" }
    override val startWorkingBtn = "Start Working"
    override val submitTaskBtn = "Submit Task"
    override val submittedWaitingGrade = "Submitted • Awaiting Teacher Grade"
    override val statusGraded = "Graded"
    override val assignmentSubmitError = "The assignment was not submitted. Check your connection and try again."
    override val submitTaskDialogTitle = "Submit Task"
    override val submitTaskNoteLabel = "Answer / submission link"
    override val submitTaskNoteHint = "Write your answer or paste a link your teacher can open."
    override val submitTaskAnswerRequired = "Answer or submission link is required before submitting."
    override val submitConfirmBtn = "Send & Submit"
    override val coachPrefix: (String) -> String = { c -> "Coach: $c" }
    override val groupManagerHeader = "Group Task Submissions by Subject"
    override val groupSubjectFilterLabel = "Filter by Subject"
    override val groupAddBtn = "+ Group Task"
    override val groupEmptyTitle = "No group submissions yet"
    override val groupEmptyDesc = "Create a group submission and customize members and details specifically for this subject."
    override val groupFormAddTitle = "New Group Submission"
    override val groupFormEditTitle = "Edit Group Submission"
    override val groupSubjectLabel = "Subject"
    override val groupCustomSubjectLabel = "Custom Subject Name"
    override val groupNameLabel = "Group Name"
    override val groupNamePlaceholder = "Example: Group 2 - Newton Laws"
    override val groupMembersLabel = "Group Members"
    override val groupMembersPlaceholder = "Example: Raka, Sinta, Dika (comma separated)"
    override val groupTaskTitleLabel = "Task Title"
    override val groupTaskDescLabel = "Description / Requirements"
    override val groupDueDateLabel = "Deadline (YYYY-MM-DD)"
    override val groupStatusLabel = "Submission Status"
    override val groupSubmissionNoteLabel = "Submission Note / Link"
    override val groupSavingProgress = "Saving group submission..."
    override val groupDeleteConfirmTitle = "Delete Group Submission?"
    override val groupDeleteConfirmDesc: (String, String) -> String = { title, subj -> "\"$title\" in $subj will be permanently deleted." }
    override val studyTitle = "Study Space"
    override val studyTabFocus = "Focus"
    override val studyTabEbooks = "E-Books"
    override val studyTabNotes = "Notes"
    override val studyTabSticky = "Sticky Notes"
    override val studyTabFlashcards = "Flashcards"
    override val studyTabTools = "Tools"
    override val pomodoroBadge = "Pomodoro Timer"
    override val pomodoroSessionsDone: (Int) -> String = { n -> "$n sessions done" }
    override val pomodoroFocus = "Focus"
    override val pomodoroShortBreak = "Break"
    override val pomodoroLongBreak = "Long Break"
    override val pomodoroPause = "Pause"
    override val pomodoroStart = "Start Focus"
    override val pomodoroTipTitle = "Effective Study Tips"
    override val pomodoroTipBody = "Stay fully focused for 25 minutes without distractions, then take a 5-minute break. Use Sticky Notes and Flashcards to lock in key formulas."
    override val ebookShelfHeader: (Int) -> String = { n -> "Digital Bookshelf ($n)" }
    override val addEbookBtn = "+ Add E-Book"
    override val deleteBookDesc = "Delete book"
    override val ebookPagesRead: (Int, Int) -> String = { cur, tot -> "Pages read: $cur / $tot" }
    override val saveProgress = "Save Progress"
    override val addEbookDialogTitle = "Add E-Book to Shelf"
    override val bookTitleLabel = "Book Title"
    override val subjectLabel = "Subject"
    override val authorLabel = "Author / Publisher"
    override val totalPagesLabel = "Total Pages"
    override val summaryLabel = "Chapters / Summary"
    override val attachPdfOptional = "Attach PDF File (Optional)"
    override val pdfAttached = "PDF Attached"
    override val notesHeader = "Digital Notes & Whiteboard Photos"
    override val addNoteBtn = "+ New Note"
    override val deleteNoteDesc = "Delete note"
    override val notesDialogTitle = "Digital Note & Whiteboard Photo"
    override val noteTitleLabel = "Note Title"
    override val noteContentLabel = "Note Content"
    override val attachWhiteboardPhoto = "Attach Whiteboard Photo"
    override val changePhoto = "Photo Selected (Change)"
    override val stickyHeader: (Int) -> String = { n -> "Study Sticky Notes ($n)" }
    override val stickyAddBtn = "+ Sticky Note"
    override val stickyEmptyTitle = "No Sticky Notes yet"
    override val stickyEmptyDesc = "Create pastel sticky notes for quick formulas, daily study goals, or reminders."
    override val stickyDialogAddTitle = "New Sticky Note"
    override val stickyDialogEditTitle = "Edit Sticky Note"
    override val stickyTitleLabel = "Short Title"
    override val stickyContentLabel = "Note Content"
    override val stickyColorLabel = "Pastel Color"
    override val stickyColorLavender = "Lavender"
    override val stickyColorMint = "Mint"
    override val stickyColorButter = "Soft Butter"
    override val stickyColorPeach = "Peach"
    override val stickyMoveUp = "Move up"
    override val stickyMoveDown = "Move down"
    override val flashcardsHeader: (Int) -> String = { n -> "Study Flashcards ($n)" }
    override val addFlashcardBtn = "+ Add Card"
    override val masteredLabel = "Mastered"
    override val reviewLabel = "Needs Review"
    override val answerLabel = "Answer:"
    override val questionLabel = "Question:"
    override val tapToFlip = "Tap card to flip"
    override val repeatBtn = "Review Again"
    override val markMasteredBtn = "Mark Mastered"
    override val addFlashcardDialogTitle = "Create Flashcard"
    override val questionInputLabel = "Question / Term"
    override val answerInputLabel = "Answer / Explanation"
    override val dictTitle = "English Study Dictionary (API)"
    override val dictSubtitle = "Look up definitions, phonetics, examples, and synonyms for English study terms."
    override val dictPlaceholder = "Enter an English word (e.g. velocity)"
    override val dictSearchBtn = "Look Up"
    override val dictNotFound = "Word not found in dictionary."
    override val dictNetworkError = "Unable to connect to Dictionary API. Please check your internet connection."
    override val dictSynonymsPrefix = "Synonyms: "
    override val calculatorTitle = "Student Calculator"
    override val periodicTitle = "Periodic Table of Elements"
    override val periodicSubtitle = "Tap an element for full details, edit study notes, or add custom elements."
    override val periodicSearchPlaceholder = "Search name, symbol, or atomic number..."
    override val periodicCategoryFilterLabel = "Element Category"
    override val periodicAddElementBtn = "+ Element"
    override val periodicEditElementBtn = "Edit Element"
    override val periodicResetBtn = "Reset Defaults"
    override val periodicAtomicMass = "Atomic Mass"
    override val periodicGroupLabel = "Group"
    override val periodicPeriodLabel = "Period"
    override val periodicCategoryLabel = "Category"
    override val periodicNotesLabel = "Personal Study Notes"
    override val periodicNoNotes = "No personal notes for this element yet."
    override val periodicEditDialogTitle = "Edit Element Details"
    override val periodicAddDialogTitle = "Add Custom Element"
    override val periodicNumberLabel = "Atomic Number"
    override val periodicSymbolLabel = "Chemical Symbol"
    override val periodicNameLabel = "Element Name"
    override val periodicLanthanideLabel = "Lanthanides (58–71)"
    override val periodicActinideLabel = "Actinides (90–103)"
    override val periodicCustomRowLabel = "Custom Elements"
    override val periodicScrollHint = "Scroll horizontally • Tap any element for details"
    override val financeTitle = "Personal Finance"
    override val recordBtn = "Record"
    override val goalBtn = "Goal"
    override val allowanceBalance = "Allowance Balance"
    override val classCashBalanceLabel = "Class Cash Balance"
    override val myPaidCashLabel = "My Paid Cash"
    override val savingsBalanceLabel = "Savings Balance"
    override val savingsTargetTotalLabel = "Total Target"
    override val savingsRemainingLabel = "Remaining"
    override val incomeLabel = "Income"
    override val expenseLabel = "Expenses"
    override val finTabAllowance = "Allowance"
    override val finTabClassCash = "Class Cash"
    override val finTabSavings = "Savings"
    override val txHistoryHeader = "Income & Expense History"
    override val classCashHeader = "Tomorrow's Class Cash Payment"
    override val paidOnDate: (String) -> String = { d -> "Paid $d" }
    override val nominalLabel: (String) -> String = { amt -> "Amount $amt" }
    override val payCashBtn = "Pay Now"
    override val cashHistoryHeader = "Cash Payment History"
    override val cashPaymentFailed = "Cash payment could not be saved. Try again."
    override val weeklyCashScheduleTitle = "Fixed Weekly Class Cash"
    override val weeklyCashScheduleDesc = "Standard weekly class contribution due every week."
    override val weeklyCashAmountPerWeek = "Rp 3.000 / week"
    override val weeklyCashFixedShort = "Weekly fee Rp 3.000/wk"
    override val tomorrowCashTitle = "How Many Thousand for Tomorrow?"
    override val tomorrowCashSubtitle = "Pick or enter the amount in thousands of Rupiah you want to pay tomorrow."
    override val tomorrowCashInputLabel = "Tomorrow Payment (Rp)"
    override val tomorrowCashThousandsPreview: (Int, String) -> String = { rb, formatted -> "${rb}k • $formatted" }
    override val tomorrowCashSetBtn = "Save for Tomorrow"
    override val tomorrowCashPayNowBtn = "Pay Cash Now"
    override val tomorrowCashValidationErr = "Enter a valid amount of at least Rp 1.000."
    override val setTomorrowCashShort = "Set Tomorrow"
    override val tomorrowCashPlannedSub = "Planned for tomorrow"
    override val setTomorrowCashBtn = "Set Tomorrow Pay"
    override val classCashTotalLabel = "Class Cash Total"
    override val savingsGoalHeader = "Savings Goals"
    override val progressAchieved: (Int) -> String = { pct -> "$pct% achieved" }
    override val depositBtn = "+ Deposit"
    override val addTxDialogTitle = "Record Transaction"
    override val descriptionLabel = "Description"
    override val amountRpLabel = "Amount (Rp)"
    override val newGoalDialogTitle = "New Savings Goal"
    override val goalNameLabel = "Goal Name"
    override val goalTargetRpLabel = "Target (Rp)"
    override val depositDialogTitle: (String) -> String = { t -> "Deposit: $t" }
    override val depositAmountLabel = "Deposit Amount (Rp)"
    override val depositConfirmBtn = "Deposit"
    override val feedbackTitle = "Valid Feedback"
    override val feedbackSubtitle = "Submit validated ratings and suggestions to improve Classify."
    override val feedbackCardTitle = "Valid Feedback & Review"
    override val feedbackCardDesc = "Share a verified rating and message directly from your workspace."
    override val feedbackOpenBtn = "Give Feedback"
    override val feedbackBadgeValidated = "Validated"
    override val feedbackCategoryLabel = "Feedback Category"
    override val feedbackRatingLabel = "Star Rating (1–5)"
    override val feedbackMessageLabel = "Feedback Message"
    override val feedbackMessagePlaceholder = "Write your experience or suggestion (min. 10 characters)..."
    override val feedbackSubmitBtn = "Send Valid Feedback"
    override val feedbackValidationReady = "Valid • Ready to send & save"
    override val feedbackValidationHint: (Int) -> String = { len -> "${10 - len} more characters needed for valid feedback" }
    override val feedbackHistoryHeader = "Validated Feedback History"
    override val feedbackEmptyMsg = "No validated feedback yet. Be the first to share a verified review!"
    override val feedbackErrRating = "Please select a 1 to 5 star rating first."
    override val feedbackErrCategory = "Please select a feedback category first."
    override val feedbackErrMinLength = "Feedback message must be at least 10 characters to be valid."
    override val feedbackSubmittedBanner = "Valid feedback submitted & saved!"
    override val feedbackDeletedBanner = "Feedback entry removed."
    override val tomorrowCashSavedBanner: (String) -> String = { amt -> "Tomorrow's class cash plan ($amt) saved!" }
    override val tomorrowCashPaidBanner: (String) -> String = { amt -> "Class cash payment of $amt recorded!" }
    override val feedbackTxRecorded = "Transaction recorded!"
    override val feedbackSavingsDeposited: (String) -> String = { amt -> "Savings deposit of $amt added!" }
    override val feedbackTaskSubmitted = "Task marked as submitted!"
    override val feedbackPeriodicSaved: (String) -> String = { sym -> "Element $sym details saved!" }
    override val feedbackPeriodicReset = "Periodic table reset to 118 standard elements."
    override val feedbackBagSaved = "School bag checklist updated!"
    override val refreshSuccessBanner = "School & account data refreshed!"
    override val refreshLocalBanner = "Page data refreshed!"
    override val refreshErrorBanner = "Could not refresh data. Check your internet connection."
    override val refreshSessionExpiredBanner = "Session expired. Please sign in again."
    override val remindersTitle = "Reminders & Preparation"
    override val nightReminderTitle = "Night Reminder"
    override val nightReminderSub = "Tomorrow's school prep"
    override val nightPreviewTitle: (String) -> String = { d -> "Tonight's Preview ($d):" }
    override val noSubjectsTomorrow = "None"
    override val subjectsTomorrowPrefix: (String) -> String = { s -> "• Tomorrow's subjects: $s" }
    override val pendingTasksCountLine: (Int) -> String = { n -> "• Pending tasks: $n tasks" }
    override val toggleTaskDeadline = "Task Deadline Alerts"
    override val toggleExamReminder = "Exam Reminders"
    override val toggleCashReminder = "Class Cash Reminders"
    override val enablePushNotificationsBtn = "Enable Push Notifications"
    override val pushNotificationsEnabledToast = "Push notifications enabled for this device."
    override val pushNotificationsPermissionDeniedToast = "Notification permission is needed for push alerts."
    override val pushNotificationsSetupMissingToast = "Firebase is not configured for this app yet."
    override val sendPrepNotifBtn = "Send Tomorrow Prep Notification"
    override val notifPermissionDeniedToast = "Notification permission denied; preview remains inside the app."
    override val notifSentToast = "Tomorrow prep notification sent!"
    override val settingsTitle = "Personalization & Settings"
    override val nicknameTitle = "Nickname"
    override val nicknameUpdatedToast = "Nickname updated"
    override val languageSectionTitle = "App Language"
    override val languageComboLabel = "Select Language"
    override val time24hTitle = "24-Hour Time Format"
    override val time24hSub = "Display times like 14:30 vs 2:30 PM"
    override val saturdaySchoolTitle = "Include Saturday Classes"
    override val saturdaySchoolSub = "Enable if school runs on Saturdays"
    override val widgetPreviewTitle = "Home Widget Preview"
    override val widgetLabel = "Classify Widget"
    override val widgetTomorrowPrefix: (String) -> String = { d -> "Tomorrow: $d" }
    override val backupSectionTitle = "Local Data Backup"
    override val backupSectionDesc = "Save an offline JSON backup of your schedules, tasks, grades, and notes."
    override val copyJsonBtn = "Copy JSON"
    override val jsonCopiedToast = "JSON backup copied to clipboard!"
    override val exportShareBtn = "Export / Share"
    override val activeAccountTitle = "Active Account"
    override val logoutBtn = "Sign Out"
    override val deleteAccountBtn = "Delete Account"
    override val deleteAccountTitle = "Permanently Delete Account?"
    override val deleteAccountWarning = "This action cannot be undone."
    override val deleteAccountConsequences = "Deleting your account will permanently erase your local account credentials, profile, sticky notes, group task submissions, study notes, flashcards, and personal finance records on this device."
    override val deleteAccountConfirmBtn = "Yes, Delete Account"
    override val deleteAccountDoneToast = "Account and personal data deleted."
}

fun stringsFor(lang: AppLanguage): AppStrings = when (lang) {
    AppLanguage.ID -> IndonesianStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { stringsFor(AppLanguage.ID) }

object ClassifyStrings {
    val current: AppStrings
        @Composable
        get() = LocalAppStrings.current
}
