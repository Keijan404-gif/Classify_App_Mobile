package com.example.data

import android.util.Patterns
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

sealed interface AuthResult {
    data class Success(
        val firstName: String,
        val studentClass: String,
        val email: String,
        val classCashTotal: Long = 0L,
    ) : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface SupabaseStartupSyncResult {
    data class Synced(val classCashTotal: Long) : SupabaseStartupSyncResult
    data object NeedsSignIn : SupabaseStartupSyncResult
    data object Unavailable : SupabaseStartupSyncResult
}

sealed interface SupabaseMaterialSyncResult {
    data object Synced : SupabaseMaterialSyncResult
    data object NeedsSignIn : SupabaseMaterialSyncResult
    data object Unavailable : SupabaseMaterialSyncResult
}

sealed interface HolidaySyncResult {
    data class Success(val addedCount: Int) : HolidaySyncResult
    data class Error(val message: String) : HolidaySyncResult
}

sealed interface DictionaryLookupResult {
    data class Success(val data: DictionarySearchResult) : DictionaryLookupResult
    data object NotFound : DictionaryLookupResult
    data class Error(val message: String) : DictionaryLookupResult
}

sealed interface FeedbackSubmitResult {
    data object Success : FeedbackSubmitResult
    data class Error(val message: String) : FeedbackSubmitResult
}

class StudentRepository internal constructor(
    private val dao: StudentDao,
    private val sessionStore: SupabaseSessionStore,
) {
    private val supabaseStudentApi = SupabaseStudentApi(sessionStore)
    private val _teacherMaterials = MutableStateFlow<List<StudentLearningMaterial>>(emptyList())
    val teacherMaterials: StateFlow<List<StudentLearningMaterial>> = _teacherMaterials
    private val _assignmentAttachments = MutableStateFlow<List<StudentAssignmentAttachment>>(emptyList())
    val assignmentAttachments: StateFlow<List<StudentAssignmentAttachment>> = _assignmentAttachments

    val scheduleItems: Flow<List<ScheduleItemEntity>> = dao.observeSchedule()
    val dayPreps: Flow<List<DayPrepEntity>> = dao.observeDayPreps()
    val grades: Flow<List<GradeEntity>> = dao.observeGrades()
    val exams: Flow<List<ExamEntity>> = dao.observeExams()
    val academicEvents: Flow<List<AcademicEventEntity>> = dao.observeAcademicEvents()
    val attendance: Flow<List<AttendanceEntity>> = dao.observeAttendance()
    val tasks: Flow<List<TaskWithSubtasks>> = dao.observeTasks()
    val groupSubmissions: Flow<List<GroupSubmissionEntity>> = dao.observeGroupSubmissions()
    val extracurriculars: Flow<List<ExtracurricularEntity>> = dao.observeExtracurriculars()
    val financeTx: Flow<List<FinanceTxEntity>> = dao.observeFinanceTx()
    val cashDues: Flow<List<CashDueEntity>> = dao.observeCashDues()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()
    val ebooks: Flow<List<EBookEntity>> = dao.observeEBooks()
    val studyNotes: Flow<List<StudyNoteEntity>> = dao.observeStudyNotes()
    val flashcards: Flow<List<FlashcardEntity>> = dao.observeFlashcards()
    val stickyNotes: Flow<List<StickyNoteEntity>> = dao.observeStickyNotes()
    val periodicElements: Flow<List<PeriodicElementEntity>> = dao.observePeriodicElements()
    val userFeedback: Flow<List<FeedbackEntity>> = dao.observeFeedback()

    suspend fun upsertDayPrep(prep: DayPrepEntity) = dao.upsertDayPrep(prep)
    suspend fun upsertExam(exam: ExamEntity) = dao.upsertExam(exam)

    suspend fun syncSupabaseWorkspace(email: String): SupabaseStartupSyncResult {
        return try {
            val signIn = supabaseStudentApi.refreshAndLoadWorkspace(email)
            val workspace = signIn.workspace
            if (workspace.fullName.isBlank()) return SupabaseStartupSyncResult.NeedsSignIn
            _teacherMaterials.value = workspace.teacherMaterials
            _assignmentAttachments.value = workspace.assignmentAttachments
            dao.replaceSchoolData(
                schedules = workspace.schedules,
                exams = workspace.exams,
                grades = workspace.grades,
                attendance = workspace.attendance,
                tasks = workspace.tasks,
                dayPreps = workspace.dayPreps,
                extracurriculars = workspace.extracurriculars,
                agendaEvents = workspace.agendaEvents,
                payments = workspace.payments,
            )
            supabaseStudentApi.saveRefreshToken(signIn.refreshToken)
            runCatching { registerStoredPushDevice() }
            SupabaseStartupSyncResult.Synced(workspace.classCashTotal)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SupabaseSessionMissingException) {
            SupabaseStartupSyncResult.NeedsSignIn
        } catch (_: SupabaseSessionExpiredException) {
            SupabaseStartupSyncResult.NeedsSignIn
        } catch (error: SupabaseStudentApiException) {
            if (error.errorCode == "PGRST202" || error.statusCode == 404) {
                SupabaseStartupSyncResult.Unavailable
            } else if (error.statusCode in 400..499 || error.errorCode in setOf("P0001", "42501")) {
                SupabaseStartupSyncResult.NeedsSignIn
            } else {
                SupabaseStartupSyncResult.Unavailable
            }
        } catch (_: Exception) {
            SupabaseStartupSyncResult.Unavailable
        }
    }

    suspend fun refreshSupabaseTeacherMaterials(): SupabaseMaterialSyncResult {
        return try {
            _teacherMaterials.value = supabaseStudentApi.refreshStudentLearningMaterials()
            SupabaseMaterialSyncResult.Synced
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SupabaseSessionMissingException) {
            SupabaseMaterialSyncResult.NeedsSignIn
        } catch (_: SupabaseSessionExpiredException) {
            SupabaseMaterialSyncResult.NeedsSignIn
        } catch (error: SupabaseStudentApiException) {
            if (error.statusCode in 400..499 || error.errorCode in setOf("P0001", "42501")) {
                SupabaseMaterialSyncResult.NeedsSignIn
            } else {
                SupabaseMaterialSyncResult.Unavailable
            }
        } catch (_: Exception) {
            SupabaseMaterialSyncResult.Unavailable
        }
    }

    suspend fun clearSupabaseSession() {
        sessionStore.readPushInstallationId()?.let { installationId ->
            runCatching { supabaseStudentApi.unregisterPushDevice(installationId) }
        }
        supabaseStudentApi.clearSession()
        _teacherMaterials.value = emptyList()
        _assignmentAttachments.value = emptyList()
    }

    suspend fun createSignedTeacherMaterialUrl(storagePath: String): String =
        supabaseStudentApi.createSignedLearningMaterialUrl(storagePath)

    suspend fun createSignedAssignmentAttachmentUrl(storagePath: String): String =
        supabaseStudentApi.createSignedAssignmentAttachmentUrl(storagePath)

    private suspend fun registerStoredPushDevice() {
        sessionStore.readPushInstallationId()?.let { installationId ->
            runCatching { supabaseStudentApi.registerPushDevice(installationId) }
        }
    }

    // Tasks
    suspend fun toggleTaskComplete(task: TaskEntity) {
        if (!task.remoteAssignmentId.isNullOrBlank()) return
        val nextDone = !task.isCompleted
        if (nextDone && task.submissionAnswer.isBlank()) return
        val nextStatus = if (nextDone) SubmissionStatus.DIKUMPULKAN.name else SubmissionStatus.BELUM.name
        dao.updateTaskCompletion(task.id, nextDone, nextStatus)
    }

    suspend fun updateSubmissionStatus(task: TaskEntity, status: SubmissionStatus) {
        val nextDone = status == SubmissionStatus.DIKUMPULKAN || status == SubmissionStatus.DINILAI
        dao.updateTaskCompletion(task.id, nextDone, status.name)
    }

    suspend fun submitTask(task: TaskEntity, answer: String, groupName: String, groupMembers: String) {
        val cleanAnswer = answer.trim()
        require(cleanAnswer.isNotEmpty()) { "Write an answer before submitting." }
        require(cleanAnswer.length <= 10_000) { "The answer is too long." }

        var representativeName = task.representativeName
        var submissionSubmittedAt = task.submissionSubmittedAt
        val isManagedRemoteGroup = !task.remoteAssignmentId.isNullOrBlank() && task.taskType == TaskType.KELOMPOK.name
        task.remoteAssignmentId?.takeIf(String::isNotBlank)?.let { assignmentId ->
            check(SupabaseConfig.isConfigured) { "Supabase is not configured." }
            val result = supabaseStudentApi.submitAssignment(
                assignmentId = assignmentId,
                answer = cleanAnswer,
                groupName = if (isManagedRemoteGroup) task.groupName else groupName,
                groupMembers = if (isManagedRemoteGroup) task.groupMembers else groupMembers,
            )
            representativeName = result.optString("representativeName").ifBlank { representativeName }
            submissionSubmittedAt = result.optString("submittedAt").takeIf { it.isNotBlank() && it != "null" }
        }

        dao.updateTask(
            task.copy(
                submissionStatus = SubmissionStatus.DIKUMPULKAN.name,
                isCompleted = true,
                submissionAnswer = cleanAnswer,
                groupName = if (isManagedRemoteGroup) task.groupName else groupName.trim(),
                groupMembers = if (isManagedRemoteGroup) task.groupMembers else groupMembers.trim(),
                representativeName = representativeName,
                submittedByCurrentUser = task.remoteAssignmentId?.isNotBlank() == true,
                submissionSubmittedAt = submissionSubmittedAt,
                teacherScore = null,
                teacherFeedback = "",
            ),
        )
    }

    suspend fun toggleSubtaskDone(subtask: SubtaskEntity) =
        dao.setSubtaskDone(subtask.id, !subtask.isDone)

    // Group Task Submissions (Per-Subject)
    suspend fun upsertGroupSubmission(item: GroupSubmissionEntity) =
        dao.upsertGroupSubmission(item)

    suspend fun deleteGroupSubmission(id: Long) =
        dao.deleteGroupSubmission(id)

    // Finance
    suspend fun addFinanceTx(tx: FinanceTxEntity) = dao.insertFinanceTx(tx)
    suspend fun deleteFinanceTx(id: Long) = dao.deleteFinanceTx(id)

    suspend fun payCashDue(due: CashDueEntity) {
        if (due.isPaid) return
        val today = DateUtils.todayKey()
        val payment = if (SupabaseConfig.isConfigured) {
            val requestId = UUID.nameUUIDFromBytes(
                "classify-cash-due:${due.id}:${due.label}:${due.amount}".toByteArray(Charsets.UTF_8),
            ).toString()
            supabaseStudentApi.registerCashPayment(
                amount = due.amount,
                note = "Bayar ${due.label}",
                requestId = requestId,
            )
        } else {
            FinanceTxEntity(
                title = "Bayar ${due.label}",
                amount = due.amount,
                isIncome = false,
                category = "Uang Kas",
                dateKey = today,
            )
        }
        dao.upsertCashDue(due.copy(isPaid = true, paidDateKey = today))
        dao.insertFinanceTx(payment)
    }

    suspend fun payCustomClassCash(amount: Long, note: String) {
        if (amount <= 0L) return
        val today = DateUtils.todayKey()
        val title = note.trim().ifEmpty { "Bayar Uang Kas Kelas" }
        val payment = if (SupabaseConfig.isConfigured) {
            supabaseStudentApi.registerCashPayment(
                amount = amount,
                note = title,
                requestId = UUID.randomUUID().toString(),
            )
        } else {
            FinanceTxEntity(
                title = title,
                amount = amount,
                isIncome = false,
                category = "Uang Kas",
                dateKey = today,
            )
        }
        dao.insertFinanceTx(payment)
    }

    // Validated User Feedback
    suspend fun submitValidatedFeedback(
        authorName: String,
        authorEmail: String,
        studentClass: String,
        category: String,
        rating: Int,
        message: String,
        strings: AppStrings,
    ): FeedbackSubmitResult {
        val cleanCategory = category.trim()
        val cleanMessage = message.trim()
        if (rating !in 1..5) return FeedbackSubmitResult.Error(strings.feedbackErrRating)
        if (cleanCategory.isEmpty()) return FeedbackSubmitResult.Error(strings.feedbackErrCategory)
        if (cleanMessage.length < 10) return FeedbackSubmitResult.Error(strings.feedbackErrMinLength)
        dao.insertFeedback(
            FeedbackEntity(
                authorName = authorName.trim().ifEmpty { strings.defaultStudentName },
                authorEmail = authorEmail.trim(),
                studentClass = studentClass.trim(),
                category = cleanCategory,
                rating = rating,
                message = cleanMessage,
                isValidated = true,
                createdDateKey = DateUtils.todayKey(),
            )
        )
        return FeedbackSubmitResult.Success
    }

    suspend fun deleteFeedback(id: Long) = dao.deleteFeedback(id)

    suspend fun addSavingsGoal(title: String, target: Long) =
        dao.upsertSavingsGoal(SavingsGoalEntity(title = title, targetAmount = target, savedAmount = 0L))

    suspend fun depositSavings(goal: SavingsGoalEntity, amount: Long) {
        if (amount <= 0) return
        dao.upsertSavingsGoal(goal.copy(savedAmount = goal.savedAmount + amount))
        dao.insertFinanceTx(
            FinanceTxEntity(
                title = "Tabungan: ${goal.title}",
                amount = amount,
                isIncome = false,
                category = "Tabungan",
                dateKey = DateUtils.todayKey(),
            )
        )
    }

    suspend fun deleteSavingsGoal(id: Long) = dao.deleteSavingsGoal(id)

    // Study Space: E-Books, Notes, Flashcards
    suspend fun upsertEBook(book: EBookEntity) = dao.upsertEBook(book)
    suspend fun deleteEBook(id: Long) = dao.deleteEBook(id)

    suspend fun upsertStudyNote(note: StudyNoteEntity) = dao.upsertStudyNote(note)
    suspend fun deleteStudyNote(id: Long) = dao.deleteStudyNote(id)

    suspend fun upsertFlashcard(card: FlashcardEntity) = dao.upsertFlashcard(card)
    suspend fun deleteFlashcard(id: Long) = dao.deleteFlashcard(id)

    // Sticky Notes (Create, Edit, Reorder, Delete)
    suspend fun upsertStickyNote(
        id: Long?,
        title: String,
        content: String,
        tone: StickyNoteTone,
    ) {
        val current = dao.getStickyNotesOnce()
        val existing = current.firstOrNull { it.id == id }
        val order = existing?.sortOrder ?: ((current.maxOfOrNull { it.sortOrder } ?: -1) + 1)
        dao.upsertStickyNote(
            StickyNoteEntity(
                id = id ?: 0L,
                title = title.trim(),
                content = content.trim(),
                colorTone = tone.name,
                sortOrder = order,
                updatedAtKey = DateUtils.todayKey(),
            )
        )
    }

    suspend fun moveStickyNote(noteId: Long, moveUp: Boolean) {
        val list = dao.getStickyNotesOnce().toMutableList()
        val index = list.indexOfFirst { it.id == noteId }
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in list.indices) return
        val moved = list.removeAt(index)
        list.add(targetIndex, moved)
        val updated = list.mapIndexed { idx, item -> item.copy(sortOrder = idx) }
        dao.insertStickyNotes(updated)
    }

    suspend fun deleteStickyNote(id: Long) = dao.deleteStickyNote(id)

    // Periodic Table (Editable & Customizable)
    suspend fun upsertPeriodicElement(element: PeriodicElementEntity) =
        dao.upsertPeriodicElement(element)

    suspend fun resetPeriodicTableToDefault() {
        dao.clearPeriodicElements()
        dao.insertPeriodicElements(StudentDatabase.defaultPeriodicElements())
    }

    // Secure Local Login-Only Auth (PBKDF2WithHmacSHA256 + random salt)
    suspend fun loginWithEmail(
        studentName: String,
        studentClass: String,
        email: String,
        password: String,
        confirmPassword: String,
        strings: AppStrings,
    ): AuthResult {
        if (SupabaseConfig.isConfigured) {
            val cleanEmail = email.trim()
            if (cleanEmail.isEmpty()) return AuthResult.Error(strings.authErrEmailRequired)
            if (!isValidEmail(cleanEmail)) return AuthResult.Error(strings.authErrEmailInvalid)
            if (password.isEmpty()) return AuthResult.Error(strings.authErrPasswordRequired)

            return try {
                val signIn = supabaseStudentApi.signInAndLoadWorkspace(cleanEmail, password)
                val workspace = signIn.workspace
                if (workspace.fullName.isBlank()) {
                    return AuthResult.Error(strings.authSupabaseProfileMissing)
                }
                _teacherMaterials.value = workspace.teacherMaterials
                _assignmentAttachments.value = workspace.assignmentAttachments
                dao.replaceSchoolData(
                    schedules = workspace.schedules,
                    exams = workspace.exams,
                    grades = workspace.grades,
                    attendance = workspace.attendance,
                    tasks = workspace.tasks,
                    dayPreps = workspace.dayPreps,
                    extracurriculars = workspace.extracurriculars,
                    agendaEvents = workspace.agendaEvents,
                    payments = workspace.payments,
                )
                supabaseStudentApi.saveRefreshToken(signIn.refreshToken)
                runCatching { registerStoredPushDevice() }
                AuthResult.Success(
                    firstName = extractFirstName(workspace.fullName),
                    studentClass = workspace.className,
                    email = workspace.email,
                    classCashTotal = workspace.classCashTotal,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: SupabaseStudentApiException) {
                val message = when {
                    error.errorCode == "invalid_credentials" ||
                        (error.statusCode == 400 && error.serverMessage.contains("credentials", ignoreCase = true)) ->
                        strings.authErrWrongPassword
                    error.errorCode == "student_profile_not_found" || error.errorCode == "P0001" ->
                        strings.authSupabaseProfileMissing
                    error.errorCode == "42501" -> strings.authSupabaseAccessDenied
                    else -> strings.authSupabaseSyncFailed
                }
                AuthResult.Error(message)
            } catch (_: Exception) {
                AuthResult.Error(strings.authSupabaseSyncFailed)
            }
        }

        val cleanName = studentName.trim()
        val cleanClass = studentClass.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty()) return AuthResult.Error(strings.authErrNameRequired)
        if (cleanClass.isEmpty()) return AuthResult.Error(strings.authErrClassRequired)
        if (cleanEmail.isEmpty()) return AuthResult.Error(strings.authErrEmailRequired)
        if (!isValidEmail(cleanEmail)) return AuthResult.Error(strings.authErrEmailInvalid)
        if (password.isEmpty()) return AuthResult.Error(strings.authErrPasswordRequired)
        if (password.length < 6) return AuthResult.Error(strings.authErrPasswordMin)
        if (confirmPassword != password) return AuthResult.Error(strings.authErrPasswordMismatch)

        val account = dao.findUserByEmail(cleanEmail)
        val firstName = extractFirstName(cleanName)
        if (account == null) {
            val saltedHash = createSaltedPasswordHash(password)
            dao.insertUser(
                UserAccountEntity(
                    fullName = cleanName,
                    studentClass = cleanClass,
                    email = cleanEmail,
                    passwordHash = saltedHash,
                    createdAtDateKey = DateUtils.todayKey(),
                )
            )
            return AuthResult.Success(firstName = firstName, studentClass = cleanClass, email = cleanEmail)
        }

        if (!verifyPasswordHash(password, account.passwordHash)) {
            return AuthResult.Error(strings.authErrWrongPassword)
        }
        dao.updateUser(account.copy(fullName = cleanName, studentClass = cleanClass))
        return AuthResult.Success(
            firstName = firstName,
            studentClass = cleanClass,
            email = account.email,
        )
    }

    suspend fun deleteAccountAndData(email: String) {
        dao.deleteAccountAndPersonalData(email.trim())
    }

    // Real API 1: Nager.Date Indonesian Public Holidays
    suspend fun syncIndonesianHolidays(year: Int, language: AppLanguage): HolidaySyncResult {
        return try {
            val remote = ClassifyNetworkClient.holidayApi.getPublicHolidays(year = year, countryCode = "ID")
            val existing = dao.getAllAcademicEventsOnce()
            val existingDates = existing.filter { it.eventType == AcademicEventType.LIBUR.name }
                .map { it.dateKey }
                .toSet()

            val toInsert = remote
                .filter { it.date.isNotBlank() && it.date !in existingDates }
                .map { dto ->
                    val title = if (language == AppLanguage.EN) {
                        dto.name.ifBlank { dto.localName }
                    } else {
                        dto.localName.ifBlank { dto.name }
                    }
                    AcademicEventEntity(
                        title = title,
                        dateKey = dto.date,
                        eventType = AcademicEventType.LIBUR.name,
                        notes = if (language == AppLanguage.EN) {
                            "Synced via Nager.Date Public Holidays (ID)"
                        } else {
                            "Disinkronkan dari Nager.Date Public Holidays (ID)"
                        },
                    )
                }
            if (toInsert.isNotEmpty()) {
                dao.insertAcademicEvents(toInsert)
            }
            HolidaySyncResult.Success(addedCount = toInsert.size)
        } catch (e: Exception) {
            HolidaySyncResult.Error(e.message ?: "Network error")
        }
    }

    // Real API 2: Free Dictionary API
    suspend fun lookupEnglishWord(rawWord: String): DictionaryLookupResult {
        val word = rawWord.trim().lowercase()
        if (word.isEmpty()) return DictionaryLookupResult.NotFound
        return try {
            val entries = ClassifyNetworkClient.dictionaryApi.lookupWord(word)
            val first = entries.firstOrNull() ?: return DictionaryLookupResult.NotFound
            val mappedMeanings = first.meanings.take(4).mapNotNull { meaning ->
                val topDef = meaning.definitions.firstOrNull() ?: return@mapNotNull null
                val syns = (meaning.synonyms + topDef.synonyms).distinct().take(5)
                DictionaryMeaningResult(
                    partOfSpeech = meaning.partOfSpeech,
                    definition = topDef.definition,
                    example = topDef.example,
                    synonyms = syns,
                )
            }
            if (mappedMeanings.isEmpty()) return DictionaryLookupResult.NotFound
            DictionaryLookupResult.Success(
                DictionarySearchResult(
                    word = first.word,
                    phonetic = first.phonetic.orEmpty(),
                    meanings = mappedMeanings,
                )
            )
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 404) DictionaryLookupResult.NotFound
            else DictionaryLookupResult.Error("HTTP ${e.code()}")
        } catch (e: Exception) {
            DictionaryLookupResult.Error(e.message ?: "Network error")
        }
    }

    companion object {
        const val WEEKLY_CLASS_CASH_FEE = 3000L
        private const val PBKDF2_ITERATIONS = 10_000
        private const val KEY_LENGTH_BITS = 256

        fun isValidEmail(email: String): Boolean =
            Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

        fun extractFirstName(rawName: String): String {
            val trimmed = rawName.trim()
            val candidate = if (trimmed.contains("@")) {
                trimmed.substringBefore("@").split(Regex("[._\\s]+")).firstOrNull()
            } else {
                trimmed.split(Regex("\\s+")).firstOrNull()
            }
            val first = candidate?.takeIf { it.isNotBlank() } ?: return "Pelajar"
            return first.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase() else ch.toString()
            }
        }

        fun createSaltedPasswordHash(password: String): String {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)
            val hash = pbkdf2(password, salt)
            return "${salt.toHex()}:${hash.toHex()}"
        }

        fun verifyPasswordHash(password: String, stored: String): Boolean {
            val parts = stored.split(":")
            if (parts.size != 2) return false
            val salt = parts[0].hexToBytesOrNull() ?: return false
            val expectedHash = parts[1].hexToBytesOrNull() ?: return false
            val actualHash = pbkdf2(password, salt)
            return MessageDigest.isEqual(expectedHash, actualHash)
        }

        private fun pbkdf2(password: String, salt: ByteArray): ByteArray {
            val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            return factory.generateSecret(spec).encoded
        }

        private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

        private fun String.hexToBytesOrNull(): ByteArray? {
            if (length % 2 != 0) return null
            return try {
                ByteArray(length / 2) { i ->
                    substring(i * 2, i * 2 + 2).toInt(16).toByte()
                }
            } catch (_: NumberFormatException) {
                null
            }
        }
    }
}
