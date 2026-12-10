package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    // Schedule & DayPrep
    @Query("SELECT * FROM schedule_items ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeSchedule(): Flow<List<ScheduleItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleItem(item: ScheduleItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleItems(items: List<ScheduleItemEntity>)

    @Query("DELETE FROM schedule_items")
    suspend fun deleteAllScheduleItems()

    @Query("DELETE FROM schedule_items WHERE id = :id")
    suspend fun deleteScheduleItem(id: Long)

    @Query("SELECT * FROM day_prep ORDER BY dayOfWeek ASC")
    fun observeDayPreps(): Flow<List<DayPrepEntity>>

    @Query("SELECT * FROM day_prep ORDER BY dayOfWeek ASC")
    suspend fun getAllDayPrepsOnce(): List<DayPrepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayPrep(prep: DayPrepEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayPreps(preps: List<DayPrepEntity>)

    @Query("DELETE FROM day_prep")
    suspend fun deleteAllDayPreps()

    // Grades
    @Query("SELECT * FROM grades ORDER BY subject ASC")
    fun observeGrades(): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrade(grade: GradeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrades(grades: List<GradeEntity>)

    @Query("DELETE FROM grades")
    suspend fun deleteAllGrades()

    @Query("DELETE FROM grades WHERE id = :id")
    suspend fun deleteGrade(id: Long)

    // Exams
    @Query("SELECT * FROM exams ORDER BY dateKey ASC, startTime ASC")
    fun observeExams(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExam(exam: ExamEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<ExamEntity>)

    @Query("DELETE FROM exams")
    suspend fun deleteAllExams()

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteExam(id: Long)

    // Academic Events
    @Query("SELECT * FROM academic_events ORDER BY dateKey ASC")
    fun observeAcademicEvents(): Flow<List<AcademicEventEntity>>

    @Query("SELECT * FROM academic_events")
    suspend fun getAllAcademicEventsOnce(): List<AcademicEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicEvent(event: AcademicEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicEvents(events: List<AcademicEventEntity>)

    @Query("DELETE FROM academic_events")
    suspend fun deleteAllAcademicEvents()

    @Query("DELETE FROM academic_events WHERE id = :id")
    suspend fun deleteAcademicEvent(id: Long)

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY dateKey DESC")
    fun observeAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(entry: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(entries: List<AttendanceEntity>)

    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()

    // Tasks & Subtasks
    @Transaction
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDateKey ASC, dueTime ASC, id DESC")
    fun observeTasks(): Flow<List<TaskWithSubtasks>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query("UPDATE tasks SET isCompleted = :completed, submissionStatus = :status WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: Long, completed: Boolean, status: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtasks(subtasks: List<SubtaskEntity>)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksForTask(taskId: Long)

    @Query("UPDATE subtasks SET isDone = :done WHERE id = :subtaskId")
    suspend fun setSubtaskDone(subtaskId: Long, done: Boolean)

    // Group Task Submissions (Per-Subject Isolated)
    @Query("SELECT * FROM group_submissions ORDER BY dueDateKey ASC, id DESC")
    fun observeGroupSubmissions(): Flow<List<GroupSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroupSubmission(item: GroupSubmissionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupSubmissions(items: List<GroupSubmissionEntity>)

    @Query("DELETE FROM group_submissions WHERE id = :id")
    suspend fun deleteGroupSubmission(id: Long)

    @Query("DELETE FROM group_submissions")
    suspend fun deleteAllGroupSubmissions()

    @Query("SELECT COUNT(*) FROM group_submissions")
    suspend fun getGroupSubmissionCount(): Int

    @Query("SELECT * FROM group_submissions")
    suspend fun getAllGroupSubmissionsOnce(): List<GroupSubmissionEntity>

    // Extracurriculars
    @Query("SELECT * FROM extracurriculars ORDER BY CASE WHEN dateKey IS NULL THEN 1 ELSE 0 END ASC, dateKey ASC, dayOfWeek ASC")
    fun observeExtracurriculars(): Flow<List<ExtracurricularEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtracurricular(item: ExtracurricularEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtracurriculars(items: List<ExtracurricularEntity>)

    @Query("DELETE FROM extracurriculars WHERE id = :id")
    suspend fun deleteExtracurricular(id: Long)

    @Query("DELETE FROM extracurriculars")
    suspend fun deleteAllExtracurriculars()

    // Finance, Cash Dues, Savings
    @Query("SELECT * FROM finance_transactions ORDER BY dateKey DESC, id DESC")
    fun observeFinanceTx(): Flow<List<FinanceTxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceTx(tx: FinanceTxEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceTxList(list: List<FinanceTxEntity>)

    @Query("DELETE FROM finance_transactions WHERE id = :id")
    suspend fun deleteFinanceTx(id: Long)

    @Query("DELETE FROM finance_transactions")
    suspend fun deleteAllFinanceTx()

    @Query("DELETE FROM finance_transactions WHERE category = 'Uang Kas'")
    suspend fun deleteAllClassCashTransactions()

    @Query("SELECT * FROM cash_dues ORDER BY id ASC")
    fun observeCashDues(): Flow<List<CashDueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCashDue(due: CashDueEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashDues(dues: List<CashDueEntity>)

    @Query("SELECT * FROM savings_goals ORDER BY id DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoals(goals: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoal(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAllSavingsGoals()

    // Study Space: EBooks, Notes, Flashcards, Sticky Notes, Periodic Elements
    @Query("SELECT * FROM ebooks ORDER BY id DESC")
    fun observeEBooks(): Flow<List<EBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEBook(book: EBookEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEBooks(books: List<EBookEntity>)

    @Query("DELETE FROM ebooks WHERE id = :id")
    suspend fun deleteEBook(id: Long)

    @Query("SELECT * FROM study_notes ORDER BY id DESC")
    fun observeStudyNotes(): Flow<List<StudyNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyNote(note: StudyNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyNotes(notes: List<StudyNoteEntity>)

    @Query("DELETE FROM study_notes WHERE id = :id")
    suspend fun deleteStudyNote(id: Long)

    @Query("DELETE FROM study_notes")
    suspend fun deleteAllStudyNotes()

    @Query("SELECT * FROM flashcards ORDER BY id DESC")
    fun observeFlashcards(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcard(card: FlashcardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(cards: List<FlashcardEntity>)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteFlashcard(id: Long)

    @Query("DELETE FROM flashcards")
    suspend fun deleteAllFlashcards()

    // Sticky Notes
    @Query("SELECT * FROM sticky_notes ORDER BY sortOrder ASC, id DESC")
    fun observeStickyNotes(): Flow<List<StickyNoteEntity>>

    @Query("SELECT * FROM sticky_notes ORDER BY sortOrder ASC, id DESC")
    suspend fun getStickyNotesOnce(): List<StickyNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStickyNote(note: StickyNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStickyNotes(notes: List<StickyNoteEntity>)

    @Query("DELETE FROM sticky_notes WHERE id = :id")
    suspend fun deleteStickyNote(id: Long)

    @Query("DELETE FROM sticky_notes")
    suspend fun deleteAllStickyNotes()

    @Query("SELECT COUNT(*) FROM sticky_notes")
    suspend fun getStickyNoteCount(): Int

    // Periodic Table Elements
    @Query("SELECT * FROM periodic_elements ORDER BY atomicNumber ASC")
    fun observePeriodicElements(): Flow<List<PeriodicElementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPeriodicElement(element: PeriodicElementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeriodicElements(elements: List<PeriodicElementEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPeriodicElementsIgnore(elements: List<PeriodicElementEntity>)

    @Query("DELETE FROM periodic_elements WHERE atomicNumber = :atomicNumber")
    suspend fun deletePeriodicElement(atomicNumber: Int)

    @Query("DELETE FROM periodic_elements")
    suspend fun clearPeriodicElements()

    @Query("SELECT COUNT(*) FROM periodic_elements")
    suspend fun getPeriodicElementCount(): Int

    @Query("SELECT COUNT(*) FROM day_prep")
    suspend fun getDayPrepCount(): Int

    // Validated User Feedback
    @Query("SELECT * FROM user_feedback ORDER BY id DESC")
    fun observeFeedback(): Flow<List<FeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(item: FeedbackEntity): Long

    @Query("DELETE FROM user_feedback WHERE id = :id")
    suspend fun deleteFeedback(id: Long)

    @Query("DELETE FROM user_feedback")
    suspend fun deleteAllFeedback()

    @Transaction
    suspend fun replaceSchoolData(
        schedules: List<ScheduleItemEntity>,
        exams: List<ExamEntity>,
        grades: List<GradeEntity>,
        attendance: List<AttendanceEntity>,
        tasks: List<TaskEntity>,
        dayPreps: List<DayPrepEntity>,
        extracurriculars: List<ExtracurricularEntity>,
        agendaEvents: List<AcademicEventEntity>,
        payments: List<FinanceTxEntity>,
    ) {
        deleteAllScheduleItems()
        insertScheduleItems(schedules)
        deleteAllExams()
        insertExams(exams)
        deleteAllGrades()
        insertGrades(grades)
        deleteAllAttendance()
        insertAttendanceList(attendance)
        deleteAllTasks()
        insertTasks(tasks)
        deleteAllExtracurriculars()
        insertExtracurriculars(extracurriculars)
        val defaultGroupSubmissions = StudentDatabase.defaultGroupSubmissions()
        val customGroupSubmissions = getAllGroupSubmissionsOnce().filterNot { current ->
            defaultGroupSubmissions.any { sample ->
                current.subject == sample.subject &&
                    current.taskTitle == sample.taskTitle &&
                    current.description == sample.description &&
                    current.groupName == sample.groupName &&
                    current.members == sample.members
            }
        }
        deleteAllGroupSubmissions()
        insertGroupSubmissions(customGroupSubmissions)
        val seedPreps = StudentDatabase.defaultDayPreps().toSet()
        val currentPreps = getAllDayPrepsOnce()
        val localCustomPreps = currentPreps.filter { prep ->
            prep.sourceId == null && prep !in seedPreps
        }
        val currentPrepsByDay = currentPreps.associateBy(DayPrepEntity::dayOfWeek)
        val remoteByDay = dayPreps.associateBy(DayPrepEntity::dayOfWeek)
        val updatedPreps = dayPreps.map { remotePrep ->
            val existingPrep = currentPrepsByDay[remotePrep.dayOfWeek]
                ?.takeUnless { it in seedPreps }
            if (existingPrep == null) {
                remotePrep
            } else {
                remotePrep.copy(
                    entryTime = remotePrep.entryTime.ifBlank {
                        if (existingPrep.sourceId == null) existingPrep.entryTime else ""
                    },
                    breakTimes = existingPrep.breakTimes,
                    bagChecklist = existingPrep.bagChecklist,
                )
            }
        }
        val preservedCustomPreps = localCustomPreps.filter { it.dayOfWeek !in remoteByDay }
        deleteAllDayPreps()
        insertDayPreps(updatedPreps + preservedCustomPreps)
        val publicHolidays = getAllAcademicEventsOnce().filter { event ->
            event.eventType == AcademicEventType.LIBUR.name &&
                event.notes.contains("Nager.Date Public Holidays (ID)", ignoreCase = true)
        }
        deleteAllAcademicEvents()
        insertAcademicEvents(publicHolidays + agendaEvents)
        deleteAllClassCashTransactions()
        insertFinanceTxList(payments)
    }

    // User Accounts & Account Deletion
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity): Long

    @androidx.room.Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findUserByEmail(email: String): UserAccountEntity?

    @Query("DELETE FROM user_accounts WHERE LOWER(email) = LOWER(:email)")
    suspend fun deleteUserByEmail(email: String)

    @Query("DELETE FROM user_accounts")
    suspend fun deleteAllUsers()

    @Transaction
    suspend fun deleteAccountAndPersonalData(email: String) {
        if (email.isNotBlank()) {
            deleteUserByEmail(email)
        } else {
            deleteAllUsers()
        }
        deleteAllStickyNotes()
        deleteAllGroupSubmissions()
        deleteAllStudyNotes()
        deleteAllFlashcards()
        deleteAllFinanceTx()
        deleteAllSavingsGoals()
        deleteAllFeedback()
    }
}
