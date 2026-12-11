package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class WeekType(val label: String) {
    ALL("Semua"),
    GANJIL("Ganjil"),
    GENAP("Genap");

    companion object {
        fun fromName(name: String): WeekType = entries.firstOrNull { it.name == name } ?: ALL
    }
}

enum class TaskType(val label: String) {
    INDIVIDU("Individu"),
    KELOMPOK("Kelompok");

    companion object {
        fun fromName(name: String): TaskType = entries.firstOrNull { it.name == name } ?: INDIVIDU
    }
}

enum class SubmissionStatus(val label: String) {
    BELUM("Belum Dikerjakan"),
    PROSES("Sedang Dikerjakan"),
    DIKUMPULKAN("Sudah Dikumpulkan"),
    DINILAI("Sudah Dinilai");

    companion object {
        fun fromName(name: String): SubmissionStatus =
            entries.firstOrNull { it.name == name } ?: BELUM
    }
}

enum class TaskPriority(val label: String) {
    HIGH("Tinggi"),
    MEDIUM("Sedang"),
    LOW("Rendah");

    companion object {
        fun fromName(name: String): TaskPriority =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class AttendanceStatus(val label: String) {
    HADIR("Hadir"),
    SAKIT("Sakit"),
    IZIN("Izin"),
    ALPA("Alpa");

    companion object {
        fun fromName(name: String): AttendanceStatus =
            entries.firstOrNull { it.name == name } ?: HADIR
    }
}

enum class AcademicEventType(val label: String) {
    UJIAN("Ujian"),
    LIBUR("Hari Libur Nasional"),
    PENGUMUMAN("Pengumuman"),
    KEGIATAN("Kegiatan Sekolah");

    companion object {
        fun fromName(name: String): AcademicEventType =
            entries.firstOrNull { it.name == name } ?: KEGIATAN
    }
}

enum class StickyNoteTone {
    LAVENDER,
    MINT,
    BUTTER,
    PEACH;

    companion object {
        fun fromName(name: String): StickyNoteTone =
            entries.firstOrNull { it.name == name } ?: LAVENDER
    }
}

@Entity(tableName = "schedule_items")
data class ScheduleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayOfWeek: Int,
    val weekType: String = WeekType.ALL.name,
    val subject: String,
    val teacher: String = "",
    val room: String = "",
    val startTime: String = "07:00",
    val endTime: String = "08:30",
)

@Entity(tableName = "day_prep")
data class DayPrepEntity(
    @PrimaryKey val dayOfWeek: Int,
    val uniform: String,
    val picketDuty: String,
    val entryTime: String,
    val breakTimes: String,
    val bagChecklist: String,
    val sourceId: String? = null,
)

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val uhScore: Double = 0.0,
    val utsScore: Double = 0.0,
    val uasScore: Double = 0.0,
) {
    val average: Double
        get() = (uhScore + utsScore + uasScore) / 3.0
}

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val examType: String = "UTS",
    val dateKey: String,
    val startTime: String = "08:00",
    val topicsRaw: String = "",
)

@Entity(tableName = "academic_events")
data class AcademicEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val dateKey: String,
    val eventType: String = AcademicEventType.KEGIATAN.name,
    val notes: String = "",
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val status: String = AttendanceStatus.HADIR.name,
    val notes: String = "",
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String = "Umum",
    val notes: String = "",
    val taskType: String = TaskType.INDIVIDU.name,
    val groupMembers: String = "",
    val submissionStatus: String = SubmissionStatus.BELUM.name,
    val priority: String = TaskPriority.MEDIUM.name,
    val dueDateKey: String,
    val dueTime: String = "23:59",
    val isCompleted: Boolean = false,
    val remoteAssignmentId: String? = null,
    val submissionAnswer: String = "",
    val groupName: String = "",
    val representativeName: String = "",
    val submittedByCurrentUser: Boolean = false,
    val allowResubmission: Boolean = false,
    val submissionSubmittedAt: String? = null,
    val teacherScore: Double? = null,
    val assignmentMaxScore: Double? = null,
    val teacherFeedback: String = "",
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("taskId")],
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val taskId: Long,
    val title: String,
    val isDone: Boolean = false,
)

data class TaskWithSubtasks(
    @Embedded val task: TaskEntity,
    @Relation(parentColumn = "id", entityColumn = "taskId")
    val subtasks: List<SubtaskEntity>,
) {
    val taskTypeEnum: TaskType get() = TaskType.fromName(task.taskType)
    val statusEnum: SubmissionStatus get() = SubmissionStatus.fromName(task.submissionStatus)
}

@Entity(tableName = "extracurriculars")
data class ExtracurricularEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val dayOfWeek: Int,
    val timeRange: String,
    val location: String,
    val coach: String = "",
    val dateKey: String? = null,
)

@Entity(
    tableName = "finance_transactions",
    indices = [Index(value = ["sourceId"], unique = true)],
)
data class FinanceTxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Long,
    val isIncome: Boolean,
    val category: String,
    val dateKey: String,
    val sourceId: String? = null,
)

@Entity(tableName = "cash_dues")
data class CashDueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val amount: Long,
    val isPaid: Boolean = false,
    val paidDateKey: String? = null,
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetAmount: Long,
    val savedAmount: Long = 0L,
)

@Entity(tableName = "ebooks")
data class EBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val author: String,
    val totalPages: Int,
    val currentPage: Int = 1,
    val summary: String,
    val fileUri: String? = null,
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val content: String,
    val photoUri: String? = null,
    val createdDateKey: String,
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val question: String,
    val answer: String,
    val mastered: Boolean = false,
)

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val studentClass: String = "",
    val email: String,
    val passwordHash: String,
    val createdAtDateKey: String,
)

@Entity(tableName = "sticky_notes")
data class StickyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val colorTone: String = StickyNoteTone.LAVENDER.name,
    val sortOrder: Int = 0,
    val updatedAtKey: String,
)

@Entity(
    tableName = "group_submissions",
    indices = [Index(value = ["subject"])],
)
data class GroupSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val taskTitle: String,
    val description: String = "",
    val groupName: String,
    val members: String,
    val dueDateKey: String,
    val status: String = SubmissionStatus.BELUM.name,
    val submissionNote: String = "",
    val updatedAtKey: String,
) {
    val statusEnum: SubmissionStatus get() = SubmissionStatus.fromName(status)
}

@Entity(tableName = "periodic_elements")
data class PeriodicElementEntity(
    @PrimaryKey val atomicNumber: Int,
    val symbol: String,
    val nameId: String,
    val nameEn: String,
    val atomicMass: String,
    val category: String,
    val groupNum: Int = 1,
    val periodNum: Int = 1,
    val notes: String = "",
    val isCustom: Boolean = false,
)

@Entity(tableName = "user_feedback")
data class FeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val authorName: String,
    val authorEmail: String,
    val studentClass: String,
    val category: String,
    val rating: Int,
    val message: String,
    val isValidated: Boolean = true,
    val createdDateKey: String,
)
