package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

internal data class SupabaseStudentWorkspace(
    val fullName: String,
    val email: String,
    val className: String,
    val schedules: List<ScheduleItemEntity>,
    val exams: List<ExamEntity>,
    val grades: List<GradeEntity>,
    val attendance: List<AttendanceEntity>,
    val tasks: List<TaskEntity>,
    val dayPreps: List<DayPrepEntity>,
    val extracurriculars: List<ExtracurricularEntity>,
    val agendaEvents: List<AcademicEventEntity>,
    val payments: List<FinanceTxEntity>,
    val classCashTotal: Long = 0L,
    val teacherMaterials: List<StudentLearningMaterial> = emptyList(),
    val assignmentAttachments: List<StudentAssignmentAttachment> = emptyList(),
)

data class StudentLearningMaterial(
    val id: String,
    val className: String,
    val subject: String,
    val title: String,
    val summary: String,
    val kind: String,
    val originalFileName: String,
    val contentType: String,
    val sizeBytes: Long,
    val storagePath: String,
)

data class StudentAssignmentAttachment(
    val assignmentId: String,
    val originalFileName: String,
    val contentType: String,
    val sizeBytes: Long,
    val storagePath: String,
)

internal data class SupabaseStudentSignIn(
    val workspace: SupabaseStudentWorkspace,
    val refreshToken: String,
)

internal class SupabaseStudentApi(
    private val sessionStore: SupabaseSessionStore,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(25, TimeUnit.SECONDS)
        .build(),
) {
    private val refreshMutex = Mutex()

    private data class RefreshedSession(
        val accessToken: String,
        val refreshToken: String,
        val userId: String,
    )

    suspend fun signInAndLoadWorkspace(email: String, password: String): SupabaseStudentSignIn {
        val authUrl = "${SupabaseConfig.baseUrl.trimEnd('/')}/auth/v1/token?grant_type=password".toHttpUrl()
        val authRequest = Request.Builder()
            .url(authUrl)
            .header("apikey", SupabaseConfig.publishableKey)
            .post(jsonBody(JSONObject().put("email", email).put("password", password)))
            .build()
        val auth = executeObject(authRequest)
        val accessToken = auth.optString("access_token")
        if (accessToken.isBlank()) throw SupabaseStudentApiException(0, "", "Missing Supabase access token")
        val userId = auth.optJSONObject("user")?.optString("id").orEmpty()
        if (userId.isBlank()) throw SupabaseStudentApiException(0, "", "Missing Supabase user id")
        val refreshToken = auth.optString("refresh_token")
        if (refreshToken.isBlank()) throw SupabaseStudentApiException(0, "", "Missing Supabase refresh token")

        return SupabaseStudentSignIn(
            workspace = loadAuthenticatedWorkspace(accessToken, userId, email),
            refreshToken = refreshToken,
        )
    }

    suspend fun refreshAndLoadWorkspace(email: String): SupabaseStudentSignIn {
        val session = refreshSession()
        return SupabaseStudentSignIn(
            workspace = loadAuthenticatedWorkspace(session.accessToken, session.userId, email),
            refreshToken = session.refreshToken,
        )
    }

    suspend fun refreshStudentLearningMaterials(): List<StudentLearningMaterial> {
        val session = refreshSession()
        return loadStudentLearningMaterials(session.accessToken)
    }

    suspend fun registerCashPayment(amount: Long, note: String, requestId: String): FinanceTxEntity {
        val session = refreshSession()
        val request = Request.Builder()
            .url("${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_mobile_register_cash_payment".toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer ${session.accessToken}")
            .post(
                jsonBody(
                    JSONObject()
                        .put("p_amount", amount)
                        .put("p_request_id", requestId)
                        .put("p_note", note.trim()),
                ),
            )
            .build()
        val payment = parseCashPayment(executeObject(request))
            ?: throw SupabaseStudentApiException(
                0,
                "cash_payment_invalid_response",
                "Supabase did not return the recorded cash payment",
            )
        return payment
    }

    suspend fun submitAssignment(
        assignmentId: String,
        answer: String,
        groupName: String,
        groupMembers: String,
    ) {
        val session = refreshSession()
        val request = Request.Builder()
            .url("${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_mobile_submit_assignment".toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer ${session.accessToken}")
            .post(
                jsonBody(
                    JSONObject()
                        .put("p_assignment_id", assignmentId)
                        .put("p_answer", answer.trim())
                        .put("p_group_name", groupName.trim().ifBlank { JSONObject.NULL })
                        .put("p_group_members", groupMembers.trim().ifBlank { JSONObject.NULL }),
                ),
            )
            .build()
        executeObject(request)
    }

    suspend fun registerPushDevice(installationId: String) {
        if (installationId.isBlank()) return
        val session = refreshSession()
        val request = Request.Builder()
            .url("${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_register_push_device".toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer ${session.accessToken}")
            .post(jsonBody(JSONObject().put("p_fcm_token", installationId)))
            .build()
        executeSuccess(request)
    }

    suspend fun unregisterPushDevice(installationId: String) {
        if (installationId.isBlank()) return
        val session = refreshSession()
        val request = Request.Builder()
            .url("${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_unregister_push_device".toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer ${session.accessToken}")
            .post(jsonBody(JSONObject().put("p_fcm_token", installationId)))
            .build()
        executeSuccess(request)
    }

    suspend fun createSignedLearningMaterialUrl(storagePath: String): String {
        return createSignedStorageUrl("classify-learning-materials", storagePath)
    }

    suspend fun createSignedAssignmentAttachmentUrl(storagePath: String): String {
        return createSignedStorageUrl("classify-assignment-attachments", storagePath)
    }

    private suspend fun createSignedStorageUrl(bucketId: String, storagePath: String): String {
        require(storagePath.isNotBlank() && !storagePath.contains("..")) { "This material file path is invalid." }
        val session = refreshSession()
        val builder = SupabaseConfig.baseUrl.trimEnd('/').toHttpUrl().newBuilder()
            .addPathSegment("storage")
            .addPathSegment("v1")
            .addPathSegment("object")
            .addPathSegment("sign")
            .addPathSegment(bucketId)
        storagePath.split('/').forEach { segment -> builder.addPathSegment(segment) }
        val request = Request.Builder()
            .url(builder.build())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer ${session.accessToken}")
            .post(jsonBody(JSONObject().put("expiresIn", 3600)))
            .build()
        val response = executeObject(request)
        val signedUrl = response.optString("signedURL").ifBlank { response.optString("signedUrl") }
        if (signedUrl.isBlank()) {
            throw SupabaseStudentApiException(0, "storage_signed_url_missing", "Supabase did not return a file link")
        }
        return if (signedUrl.startsWith("http://") || signedUrl.startsWith("https://")) {
            signedUrl
        } else {
            SupabaseConfig.baseUrl.trimEnd('/') + "/" + signedUrl.trimStart('/')
        }
    }

    private suspend fun refreshSession(): RefreshedSession = refreshMutex.withLock {
        val currentRefreshToken = sessionStore.readRefreshToken() ?: throw SupabaseSessionMissingException()
        val authUrl = "${SupabaseConfig.baseUrl.trimEnd('/')}/auth/v1/token?grant_type=refresh_token".toHttpUrl()
        val authRequest = Request.Builder()
            .url(authUrl)
            .header("apikey", SupabaseConfig.publishableKey)
            .post(jsonBody(JSONObject().put("refresh_token", currentRefreshToken)))
            .build()
        val auth = try {
            executeObject(authRequest)
        } catch (error: SupabaseStudentApiException) {
            if (error.statusCode in 400..499) {
                sessionStore.clear()
                throw SupabaseSessionExpiredException()
            }
            throw error
        }
        val accessToken = auth.optString("access_token")
        val userId = auth.optJSONObject("user")?.optString("id").orEmpty()
        if (accessToken.isBlank() || userId.isBlank()) {
            sessionStore.clear()
            throw SupabaseSessionExpiredException()
        }
        val refreshedToken = auth.optString("refresh_token").ifBlank { currentRefreshToken }
        sessionStore.saveRefreshToken(refreshedToken)
        RefreshedSession(accessToken, refreshedToken, userId)
    }

    fun saveRefreshToken(refreshToken: String) = sessionStore.saveRefreshToken(refreshToken)

    fun clearSession() = sessionStore.clear()

    private suspend fun loadAuthenticatedWorkspace(
        accessToken: String,
        userId: String,
        email: String,
    ): SupabaseStudentWorkspace {
        val workspaceUrl = "${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_mobile_student_workspace".toHttpUrl()
        val workspaceRequest = Request.Builder()
            .url(workspaceUrl)
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer $accessToken")
            .post(jsonBody(JSONObject()))
            .build()
        val workspace = try {
            executeObject(workspaceRequest)
        } catch (error: SupabaseStudentApiException) {
            if (error.errorCode != "PGRST202") throw error
            val fallback = loadFromExistingTables(accessToken, userId, email)
            return fallback.copy(
                agendaEvents = (fallback.agendaEvents + loadStudentAnnouncements(accessToken))
                    .distinctBy { listOf(it.title, it.dateKey, it.notes).joinToString("|") },
                teacherMaterials = loadStudentLearningMaterials(accessToken),
            )
        }
        val studentAssignments = loadStudentAssignments(accessToken)
        if (studentAssignments != null) {
            workspace.put("assignments", studentAssignments)
        } else {
            val legacyAssignments = workspace.optJSONArray("assignments")
            if (legacyAssignments != null) {
                for (index in 0 until legacyAssignments.length()) {
                    legacyAssignments.optJSONObject(index)?.let { assignment ->
                        if (assignment.isNull("workMode")) assignment.put("workMode", "individual")
                    }
                }
            }
        }
        val parsedWorkspace = parseWorkspace(workspace, email)
        return parsedWorkspace.copy(
            agendaEvents = (parsedWorkspace.agendaEvents + loadStudentAnnouncements(accessToken))
                .distinctBy { listOf(it.title, it.dateKey, it.notes).joinToString("|") },
            teacherMaterials = loadStudentLearningMaterials(accessToken),
            assignmentAttachments = studentAssignments?.let(::parseAssignmentAttachments) ?: emptyList(),
        )
    }

    private suspend fun loadStudentAnnouncements(accessToken: String): List<AcademicEventEntity> {
        val request = Request.Builder()
            .url((SupabaseConfig.baseUrl.trimEnd('/') + "/rest/v1/rpc/classify_mobile_student_announcements").toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer " + accessToken)
            .post(jsonBody(JSONObject()))
            .build()
        val response = try {
            executeObject(request)
        } catch (error: SupabaseStudentApiException) {
            if (error.errorCode == "PGRST202" || error.statusCode == 404) return emptyList()
            throw error
        }
        return response.arrayObjects("announcements").mapNotNull { announcement ->
            val description = listOf(announcement.optString("className"), announcement.optString("message"))
                .map(String::trim)
                .filter(String::isNotEmpty)
                .joinToString(" • ")
            parseAgendaEvent(
                JSONObject()
                    .put("title", announcement.optString("title"))
                    .put("startsAt", announcement.optString("createdAt"))
                    .put("eventType", "announcement")
                    .put("description", description),
            )
        }
    }

    private suspend fun loadStudentLearningMaterials(accessToken: String): List<StudentLearningMaterial> {
        val request = Request.Builder()
            .url((SupabaseConfig.baseUrl.trimEnd('/') + "/rest/v1/rpc/classify_mobile_student_learning_materials").toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer $accessToken")
            .post(jsonBody(JSONObject()))
            .build()
        val response = try {
            executeObject(request)
        } catch (error: SupabaseStudentApiException) {
            if (error.errorCode == "PGRST202" || error.statusCode == 404) return emptyList()
            throw error
        }
        return response.arrayObjects("materials").mapNotNull { row ->
            val storagePath = row.optString("storagePath").trim()
            val id = row.optString("id").trim()
            val title = row.optString("title").trim()
            if (storagePath.isBlank() || id.isBlank() || title.isBlank()) return@mapNotNull null
            StudentLearningMaterial(
                id = id,
                className = row.optString("className").trim(),
                subject = row.optString("subject").trim(),
                title = title,
                summary = row.optString("summary").trim(),
                kind = row.optString("kind").trim(),
                originalFileName = row.optString("originalFileName").trim(),
                contentType = row.optString("contentType").trim(),
                sizeBytes = row.optLong("sizeBytes"),
                storagePath = storagePath,
            )
        }
    }

    private fun parseAssignmentAttachments(assignments: JSONArray): List<StudentAssignmentAttachment> =
        (0 until assignments.length()).mapNotNull { index ->
            val assignment = assignments.optJSONObject(index) ?: return@mapNotNull null
            val attachment = assignment.optJSONObject("attachment") ?: return@mapNotNull null
            val assignmentId = assignment.optString("id").trim()
            val storagePath = attachment.optString("storagePath").trim()
            if (assignmentId.isBlank() || storagePath.isBlank()) return@mapNotNull null
            StudentAssignmentAttachment(
                assignmentId = assignmentId,
                originalFileName = attachment.optString("originalFileName").trim(),
                contentType = attachment.optString("contentType").trim(),
                sizeBytes = attachment.optLong("sizeBytes"),
                storagePath = storagePath,
            )
        }

    private suspend fun loadStudentAssignments(accessToken: String): JSONArray? {
        val request = Request.Builder()
            .url("${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/rpc/classify_mobile_student_assignments".toHttpUrl())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer $accessToken")
            .post(jsonBody(JSONObject()))
            .build()
        val response = try {
            executeObject(request)
        } catch (error: SupabaseStudentApiException) {
            if (error.errorCode == "PGRST202" || error.statusCode == 404) return null
            throw error
        }
        return response.optJSONArray("assignments") ?: JSONArray()
    }

    private suspend fun loadFromExistingTables(
        accessToken: String,
        userId: String,
        email: String,
    ): SupabaseStudentWorkspace {
        val profile = getRows(
            table = "pengguna",
            token = accessToken,
            query = mapOf(
                "select" to "id,school_id,nama,email,role,status",
                "auth_uid" to "eq.$userId",
                "limit" to "1",
            ),
        ).firstOrNull() ?: throw SupabaseStudentApiException(
            0,
            "student_profile_not_found",
            "No student profile is linked to this sign-in",
        )
        val role = profile.optString("role").lowercase(Locale.ROOT)
        if (role !in setOf("siswa", "student") || profile.optString("status") != "active") {
            throw SupabaseStudentApiException(0, "student_profile_not_found", "No active student profile is linked")
        }

        val schoolId = profile.optString("school_id")
        val studentId = profile.optString("id")
        val membership = getRows(
            table = "pengguna_kelas",
            token = accessToken,
            query = mapOf(
                "select" to "kelas_id",
                "school_id" to "eq.$schoolId",
                "pengguna_id" to "eq.$studentId",
                "peran" to "eq.siswa",
                "is_primary" to "eq.true",
                "limit" to "1",
            ),
        ).firstOrNull()
        val classId = membership?.optString("kelas_id").orEmpty()
        val className = if (classId.isBlank()) "" else {
            getRows(
                table = "kelas",
                token = accessToken,
                query = mapOf(
                    "select" to "id,nama_kelas",
                    "school_id" to "eq.$schoolId",
                    "id" to "eq.$classId",
                    "status" to "eq.active",
                    "limit" to "1",
                ),
            ).firstOrNull()?.optString("nama_kelas").orEmpty()
        }
        val extracurriculars = loadExtracurriculars(accessToken, schoolId, classId)
        val agendaEvents = loadAgendaEvents(accessToken, schoolId, classId)
        val payments = loadCashPayments(accessToken, schoolId, studentId)

        if (classId.isBlank()) {
            val dayPreps = loadDayPreps(accessToken, schoolId, classId)
            return SupabaseStudentWorkspace(
                fullName = profile.optString("nama"),
                email = profile.optString("email").ifBlank { email },
                className = className,
                schedules = emptyList(),
                exams = emptyList(),
                grades = emptyList(),
                attendance = emptyList(),
                tasks = emptyList(),
                dayPreps = dayPreps,
                extracurriculars = extracurriculars,
                agendaEvents = agendaEvents,
                payments = payments,
            )
        }

        val baseClassQuery = mapOf(
            "school_id" to "eq.$schoolId",
            "kelas_id" to "eq.$classId",
        )
        val subjects = getRows(
            table = "mata_pelajaran",
            token = accessToken,
            query = mapOf(
                "select" to "id,nama_mapel",
                "school_id" to "eq.$schoolId",
                "status" to "eq.active",
            ),
        ).associate { it.optString("id") to it.optString("nama_mapel") }

        val schedules = getRows(
            table = "jadwal",
            token = accessToken,
            query = baseClassQuery + mapOf(
                "select" to "id,mapel_id,hari,waktu_mulai,waktu_selesai,lokasi,status",
                "status" to "eq.active",
            ),
        ).mapNotNull { row ->
            row.put("subject", subjects[row.optString("mapel_id")].orEmpty())
            row.put("teacher", "")
            row.put("room", row.optString("lokasi"))
            row.put("day", row.optString("hari"))
            row.put("startTime", row.optString("waktu_mulai"))
            row.put("endTime", row.optString("waktu_selesai"))
            parseSchedule(row)
        }
        val dayPreps = loadDayPreps(accessToken, schoolId, classId)

        val remoteAssignments = loadStudentAssignments(accessToken)
        val assignments = remoteAssignments?.let { rows ->
            (0 until rows.length()).mapNotNull { rows.optJSONObject(it) }
        } ?: getRows(
            table = "tugas",
            token = accessToken,
            query = baseClassQuery + mapOf(
                "select" to "id,judul_tugas,deskripsi,jenis,mapel_id,tanggal_deadline,status",
                "status" to "eq.active",
            ),
        ).map { row ->
            row.put("title", row.optString("judul_tugas"))
            row.put("description", row.optString("deskripsi"))
            row.put("kind", row.optString("jenis"))
            row.put("workMode", "individual")
            row.put("subject", subjects[row.optString("mapel_id")].orEmpty())
            row.put("dueAt", row.optString("tanggal_deadline"))
            row
        }

        val gradeRows = getRows(
            table = "nilai",
            token = accessToken,
            query = mapOf(
                "select" to "id,kelas_id,mapel_id,nama_penilaian,skor,skor_maksimal,tanggal_nilai,catatan,status",
                "school_id" to "eq.$schoolId",
                "siswa_id" to "eq.$studentId",
                "kelas_id" to "eq.$classId",
                "status" to "eq.active",
            ),
        ).map { row ->
            row.put("subject", subjects[row.optString("mapel_id")].orEmpty())
            row.put("assessmentName", row.optString("nama_penilaian"))
            row.put("score", row.opt("skor"))
            row.put("maxScore", row.opt("skor_maksimal"))
            row.put("recordedAt", row.optString("tanggal_nilai"))
            row.put("note", row.optString("catatan"))
            row
        }

        val attendanceRows = getRows(
            table = "kehadiran",
            token = accessToken,
            query = mapOf(
                "select" to "id,tanggal,status_kehadiran,keterangan,data_tambahan,updated_at",
                "school_id" to "eq.$schoolId",
                "siswa_id" to "eq.$studentId",
                "kelas_id" to "eq.$classId",
            ),
        ).map { row ->
            val details = row.optJSONObject("data_tambahan")
            row.put("date", row.optString("tanggal"))
            row.put("status", details?.optString("app_status").orEmpty().ifBlank { row.optString("status_kehadiran") })
            row.put("note", details?.optString("note").orEmpty().ifBlank { row.optString("keterangan") })
            row
        }

        return SupabaseStudentWorkspace(
            fullName = profile.optString("nama"),
            email = profile.optString("email").ifBlank { email },
            className = className,
            schedules = schedules,
            exams = assignments.mapNotNull(::parseExam),
            grades = gradeRows.groupGrades(),
            attendance = attendanceRows.mapNotNull(::parseAttendance),
            tasks = assignments.filterNot(::isExamAssignment).mapNotNull(::parseTask),
            dayPreps = dayPreps,
            extracurriculars = extracurriculars,
            agendaEvents = agendaEvents,
            payments = payments,
            assignmentAttachments = remoteAssignments?.let(::parseAssignmentAttachments) ?: emptyList(),
        )
    }

    private fun parseWorkspace(workspace: JSONObject, email: String): SupabaseStudentWorkspace {
        val profile = workspace.optJSONObject("profile")
            ?: throw SupabaseStudentApiException(0, "student_profile_not_found", "Student profile is missing")

        return SupabaseStudentWorkspace(
            fullName = profile.optString("fullName").ifBlank { profile.optString("name") },
            email = profile.optString("email").ifBlank { email },
            className = profile.optString("className"),
            schedules = workspace.arrayObjects("schedules").mapNotNull(::parseSchedule),
            exams = workspace.arrayObjects("assignments").mapNotNull(::parseExam),
            grades = workspace.arrayObjects("grades").groupGrades(),
            attendance = workspace.arrayObjects("attendance").mapNotNull(::parseAttendance),
            tasks = workspace.arrayObjects("assignments")
                .filterNot(::isExamAssignment)
                .mapNotNull(::parseTask),
            dayPreps = workspace.arrayObjects("dayPreps").mapNotNull(::parseDayPrep),
            extracurriculars = workspace.arrayObjects("extracurriculars").mapNotNull(::parseExtracurricular),
            agendaEvents = workspace.arrayObjects("agendaEvents").mapNotNull(::parseAgendaEvent),
            payments = workspace.arrayObjects("payments").mapNotNull(::parseCashPayment),
            classCashTotal = workspace.optLong("classCashTotal", 0L),
        )
    }

    private suspend fun loadAgendaEvents(
        accessToken: String,
        schoolId: String,
        classId: String,
    ): List<AcademicEventEntity> {
        val classFilter = if (classId.isBlank()) {
            "(class_id.is.null)"
        } else {
            "(class_id.is.null,class_id.eq.$classId)"
        }
        return getRows(
            table = "agenda",
            token = accessToken,
            query = mapOf(
                "select" to "id,title,event_type,location,description,starts_at,ends_at",
                "school_id" to "eq.$schoolId",
                "status" to "eq.active",
                "or" to classFilter,
                "order" to "starts_at.asc",
            ),
        ).mapNotNull(::parseAgendaEvent)
    }

    private suspend fun loadCashPayments(
        accessToken: String,
        schoolId: String,
        studentId: String,
    ): List<FinanceTxEntity> = getRows(
        table = "pembayaran",
        token = accessToken,
        query = mapOf(
            "select" to "id,jenis_pembayaran,jumlah,tanggal_bayar,status,catatan,created_at",
            "school_id" to "eq.$schoolId",
            "siswa_id" to "eq.$studentId",
            "status" to "eq.lunas",
            "order" to "tanggal_bayar.desc",
        ),
    ).mapNotNull(::parseCashPayment)

    private suspend fun loadDayPreps(
        accessToken: String,
        schoolId: String,
        classId: String,
    ): List<DayPrepEntity> {
        val uniforms = getRows(
            table = "seragam",
            token = accessToken,
            query = mapOf(
                "select" to "day,name,description,notes",
                "school_id" to "eq.$schoolId",
                "status" to "eq.active",
            ),
        )
        val classFilter = if (classId.isBlank()) {
            "(class_id.is.null)"
        } else {
            "(class_id.is.null,class_id.eq.$classId)"
        }
        val picketRosters = getRows(
            table = "jadwal_piket",
            token = accessToken,
            query = mapOf(
                "select" to "day_of_week,student_names,notes,class_id",
                "school_id" to "eq.$schoolId",
                "status" to "eq.active",
                "or" to classFilter,
            ),
        )
        val uniformsByDay = uniforms.mapNotNull { row ->
            parseSchoolDay(row.optString("day"))?.let { it to row }
        }.groupBy({ it.first }, { it.second })
        val rostersByDay = picketRosters.mapNotNull { row ->
            parseSchoolDay(row.optString("day_of_week"))?.let { it to row }
        }.groupBy({ it.first }, { it.second })
        val days = (uniformsByDay.keys + rostersByDay.keys).distinct().sorted()

        return days.map { day ->
            val uniform = uniformsByDay[day].orEmpty().firstOrNull()
            val roster = rostersByDay[day].orEmpty().firstOrNull()
            val uniformText = listOf(
                uniform?.optString("name").orEmpty(),
                uniform?.optString("description").orEmpty(),
                uniform?.optString("notes").orEmpty(),
            ).map { it.trim() }.filter { it.isNotBlank() && it != "null" }.distinct().joinToString(" • ")
            val picketText = listOf(
                roster?.optString("notes").orEmpty(),
                roster?.optString("student_names").orEmpty(),
            ).map { it.trim() }.filter { it.isNotBlank() && it != "null" }.distinct().joinToString("\n")
            DayPrepEntity(
                dayOfWeek = day,
                uniform = uniformText,
                picketDuty = picketText,
                entryTime = "",
                breakTimes = "",
                bagChecklist = "",
                sourceId = "supabase-school-prep:$day",
            )
        }
    }

    private suspend fun loadExtracurriculars(
        accessToken: String,
        schoolId: String,
        classId: String,
    ): List<ExtracurricularEntity> {
        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }.format(Date())
        val classFilter = if (classId.isBlank()) {
            "(class_id.is.null)"
        } else {
            "(class_id.is.null,class_id.eq.$classId)"
        }
        return getRows(
            table = "agenda",
            token = accessToken,
            query = mapOf(
                "select" to "id,title,location,starts_at,ends_at,class_id,status",
                "school_id" to "eq.$schoolId",
                "event_type" to "ilike.Ekstrakurikuler",
                "status" to "eq.active",
                "starts_at" to "gte.$now",
                "or" to classFilter,
                "order" to "starts_at.asc",
            ),
        ).mapNotNull(::parseExtracurricular)
    }

    private suspend fun getRows(
        table: String,
        token: String,
        query: Map<String, String>,
    ): List<JSONObject> {
        val urlBuilder = "${SupabaseConfig.baseUrl.trimEnd('/')}/rest/v1/$table".toHttpUrl().newBuilder()
        query.forEach { (name, value) -> urlBuilder.addQueryParameter(name, value) }
        val request = Request.Builder()
            .url(urlBuilder.build())
            .header("apikey", SupabaseConfig.publishableKey)
            .header("Authorization", "Bearer $token")
            .get()
            .build()
        return executeArray(request)
    }

    private suspend fun executeArray(request: Request): List<JSONObject> = withContext(Dispatchers.IO) {
        client.newCall(request).execute().use { response ->
            val responseText = response.body?.string().orEmpty()
            val rows = try {
                if (responseText.isBlank()) JSONArray() else JSONArray(responseText)
            } catch (_: JSONException) {
                JSONArray()
            }
            if (!response.isSuccessful) {
                val error = try { JSONObject(responseText) } catch (_: JSONException) { JSONObject() }
                throw SupabaseStudentApiException(
                    statusCode = response.code,
                    errorCode = error.optString("code"),
                    serverMessage = error.optString("message", response.message),
                )
            }
            (0 until rows.length()).mapNotNull(rows::optJSONObject)
        }
    }

    private suspend fun executeObject(request: Request): JSONObject = withContext(Dispatchers.IO) {
        client.newCall(request).execute().use { response ->
            val responseText = response.body?.string().orEmpty()
            val payload = try {
                if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
            } catch (_: JSONException) {
                JSONObject()
            }
            if (!response.isSuccessful) {
                throw SupabaseStudentApiException(
                    statusCode = response.code,
                    errorCode = payload.optString("code"),
                    serverMessage = payload.optString("message", response.message),
                )
            }
            payload
        }
    }

    private suspend fun executeSuccess(request: Request) = withContext(Dispatchers.IO) {
        client.newCall(request).execute().use { response ->
            val responseText = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val payload = try { JSONObject(responseText) } catch (_: JSONException) { JSONObject() }
                throw SupabaseStudentApiException(
                    statusCode = response.code,
                    errorCode = payload.optString("code"),
                    serverMessage = payload.optString("message", response.message),
                )
            }
        }
    }

    private fun jsonBody(json: JSONObject) =
        json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

    private fun JSONObject.arrayObjects(key: String): List<JSONObject> {
        val array = optJSONArray(key) ?: JSONArray()
        return (0 until array.length()).mapNotNull(array::optJSONObject)
    }

    private fun parseSchedule(row: JSONObject): ScheduleItemEntity? {
        val subject = row.optString("subject").trim()
        val day = parseSchoolDay(row.optString("day"))
        if (subject.isEmpty() || day == null) return null
        return ScheduleItemEntity(
            dayOfWeek = day,
            subject = subject,
            teacher = row.optString("teacher"),
            room = row.optString("room"),
            startTime = row.optString("startTime").take(5).ifBlank { "07:00" },
            endTime = row.optString("endTime").take(5).ifBlank { "08:30" },
        )
    }

    private fun parseExtracurricular(row: JSONObject): ExtracurricularEntity? {
        val name = row.optString("title").trim()
        val startsAt = row.optString("startsAt").ifBlank { row.optString("starts_at") }
        if (name.isEmpty()) return null
        val start = parseTimestamp(startsAt) ?: return null
        val end = parseTimestamp(row.optString("endsAt").ifBlank { row.optString("ends_at") })
        val startTime = start.toDisplayTime()
        val endTime = end?.toDisplayTime()
        val timeRange = if (endTime.isNullOrBlank()) startTime else "$startTime - $endTime"
        val dateKey = DateUtils.formatCalendarKey(start)
        val dayOfWeek = ((start.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
        val location = row.optString("location").takeUnless { it == "null" }.orEmpty()
        val coach = row.optString("coach").takeUnless { it == "null" }.orEmpty()

        return ExtracurricularEntity(
            name = name,
            dayOfWeek = dayOfWeek,
            timeRange = timeRange,
            location = location,
            coach = coach,
            dateKey = dateKey,
        )
    }

    private fun parseAgendaEvent(row: JSONObject): AcademicEventEntity? {
        val title = row.optString("title").trim()
        val rawDate = row.optString("startsAt")
            .ifBlank { row.optString("starts_at") }
            .ifBlank { row.optString("date") }
        val dateKey = parseTimestamp(rawDate)?.let(DateUtils::formatCalendarKey)
            ?: rawDate.take(10)
        if (title.isEmpty() || dateKey.isBlank()) return null

        val sourceType = row.optString("eventType").ifBlank { row.optString("event_type") }.trim()
        val normalizedType = sourceType.lowercase(Locale.ROOT)
        val eventType = when {
            "libur" in normalizedType || "holiday" in normalizedType -> AcademicEventType.LIBUR.name
            "ujian" in normalizedType || "akademik" in normalizedType || "exam" in normalizedType -> AcademicEventType.UJIAN.name
            else -> AcademicEventType.KEGIATAN.name
        }
        val notes = listOf(
            sourceType,
            row.optString("location").trim(),
            row.optString("description").trim(),
        ).filter { it.isNotBlank() && it != "null" }.distinct().joinToString(" • ")

        return AcademicEventEntity(
            title = title,
            dateKey = dateKey,
            eventType = eventType,
            notes = notes,
        )
    }

    private fun parseDayPrep(row: JSONObject): DayPrepEntity? {
        val day = parseSchoolDay(row.optString("day")) ?: return null
        val uniform = listOf(
            row.optString("uniform"),
            row.optString("uniformDescription"),
            row.optString("uniformNotes"),
        ).map { it.trim() }.filter { it.isNotBlank() && it != "null" }.distinct().joinToString(" • ")
        val picketDuty = listOf(
            row.optString("picketDuty"),
            row.optString("studentNames"),
        ).map { it.trim() }.filter { it.isNotBlank() && it != "null" }.distinct().joinToString("\n")
        return DayPrepEntity(
            dayOfWeek = day,
            uniform = uniform,
            picketDuty = picketDuty,
            entryTime = "",
            breakTimes = "",
            bagChecklist = "",
            sourceId = "supabase-school-prep:$day",
        )
    }

    private fun parseCashPayment(row: JSONObject): FinanceTxEntity? {
        val status = row.optString("status").trim().lowercase(Locale.ROOT)
        if (status !in setOf("lunas", "paid", "settled")) return null

        val paymentType = row.optString("paymentType")
            .ifBlank { row.optString("jenis_pembayaran") }
            .ifBlank { row.optString("jenisPembayaran") }
            .trim()
        val note = row.optString("note").ifBlank { row.optString("catatan") }.trim()
        val isCashPayment = paymentType.contains("kas", ignoreCase = true) ||
            paymentType.contains("class cash", ignoreCase = true) ||
            note.contains("kas", ignoreCase = true) ||
            note.contains("cash", ignoreCase = true) ||
            note.contains("iuran kelas", ignoreCase = true)
        if (!isCashPayment) return null

        val amount = row.optLong("amount", row.optLong("jumlah", 0L))
        val remoteId = row.optString("id").trim()
        if (amount <= 0L || remoteId.isBlank()) return null

        val rawDate = row.optString("date")
            .ifBlank { row.optString("tanggal_bayar") }
            .ifBlank { row.optString("created_at") }
        val dateKey = parseTimestamp(rawDate)?.let(DateUtils::formatCalendarKey)
            ?: rawDate.take(10)
        if (dateKey.isBlank()) return null

        val title = row.optString("title").trim().takeUnless { it.isBlank() || it == "null" }
            ?: note.takeUnless { it.isBlank() || it == "null" }
            ?: "Bayar Uang Kas"
        return FinanceTxEntity(
            title = title,
            amount = amount,
            isIncome = false,
            category = "Uang Kas",
            dateKey = dateKey,
            sourceId = "supabase-payment:$remoteId",
        )
    }

    private fun parseTimestamp(raw: String): Calendar? {
        if (raw.isBlank() || raw == "null") return null
        val withoutFraction = raw.trim()
            .replace(' ', 'T')
            .replace(Regex("\\.\\d+(?=Z|[+-]\\d{2}:?\\d{2}$)"), "")
        val normalized = withoutFraction.replace(Regex("([+-]\\d{2})$")) { match ->
            "${match.groupValues[1]}:00"
        }
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
            isLenient = false
        }
        val parsed = runCatching { formatter.parse(normalized) }.getOrNull() ?: return null
        return Calendar.getInstance().apply { time = parsed }
    }

    private fun Calendar.toDisplayTime(): String = String.format(
        Locale.US,
        "%02d:%02d",
        get(Calendar.HOUR_OF_DAY),
        get(Calendar.MINUTE),
    )

    private fun parseAttendance(row: JSONObject): AttendanceEntity? {
        val dateKey = row.optString("date").take(10)
        val status = when (row.optString("status").trim().lowercase(Locale.ROOT)) {
            "hadir", "present" -> AttendanceStatus.HADIR.name
            "sakit", "sick" -> AttendanceStatus.SAKIT.name
            "izin", "permission", "dispensasi", "dispensation", "excused" -> AttendanceStatus.IZIN.name
            "alpa", "absent" -> AttendanceStatus.ALPA.name
            else -> return null
        }
        if (dateKey.isBlank()) return null
        return AttendanceEntity(
            dateKey = dateKey,
            status = status,
            notes = row.optString("note"),
        )
    }

    private fun parseTask(row: JSONObject): TaskEntity? {
        val title = row.optString("title").trim()
        if (title.isEmpty()) return null
        val kind = when (row.optString("workMode").ifBlank { row.optString("kind") }.trim().lowercase(Locale.ROOT)) {
            "kelompok", "group" -> TaskType.KELOMPOK.name
            else -> TaskType.INDIVIDU.name
        }
        val deadline = row.optString("dueAt")
        val submissionStatus = when (row.optString("submissionStatus").lowercase(Locale.ROOT)) {
            "graded" -> SubmissionStatus.DINILAI
            "submitted" -> SubmissionStatus.DIKUMPULKAN
            else -> SubmissionStatus.BELUM
        }
        return TaskEntity(
            title = title,
            subject = row.optString("subject").ifBlank { "Umum" },
            notes = row.optString("description"),
            taskType = kind,
            groupMembers = row.optString("groupMembers"),
            submissionStatus = submissionStatus.name,
            isCompleted = submissionStatus == SubmissionStatus.DIKUMPULKAN || submissionStatus == SubmissionStatus.DINILAI,
            dueDateKey = deadline.take(10).ifBlank { DateUtils.todayKey() },
            dueTime = deadline.drop(11).take(5).ifBlank { "23:59" },
            remoteAssignmentId = row.optString("id").takeIf { it.isNotBlank() && !row.isNull("workMode") },
            submissionAnswer = row.optString("answer"),
            groupName = row.optString("groupName"),
            teacherScore = row.optDouble("score").takeUnless { row.isNull("score") },
            assignmentMaxScore = row.optDouble("maxScore").takeUnless { row.isNull("maxScore") },
            teacherFeedback = row.optString("feedback"),
        )
    }

    private fun isExamAssignment(row: JSONObject): Boolean =
        row.optString("kind").ifBlank { row.optString("jenis") }
            .trim()
            .lowercase(Locale.ROOT) in setOf("ujian", "exam", "test", "ulangan")

    private fun parseExam(row: JSONObject): ExamEntity? {
        if (!isExamAssignment(row)) return null
        val title = row.optString("title").trim()
        val subject = row.optString("subject").trim()
        val dueAt = row.optString("dueAt").ifBlank { row.optString("tanggal_deadline") }
        val examDate = parseTimestamp(dueAt) ?: return null
        if (title.isEmpty()) return null

        return ExamEntity(
            title = title,
            subject = subject.ifBlank { "Umum" },
            examType = "UJIAN",
            dateKey = DateUtils.formatCalendarKey(examDate),
            startTime = examDate.toDisplayTime(),
        )
    }

    private fun List<JSONObject>.groupGrades(): List<GradeEntity> {
        data class Score(val component: String, val value: Double)

        return mapNotNull { row ->
            val subject = row.optString("subject").trim()
            val rawScore = row.optDouble("score", Double.NaN)
            val maxScore = row.optDouble("maxScore", 100.0)
            if (subject.isEmpty() || rawScore.isNaN() || maxScore <= 0.0) return@mapNotNull null
            val name = row.optString("assessmentName").lowercase(Locale.ROOT)
            val component = when {
                "uas" in name || "final" in name || "ujian akhir" in name -> "uas"
                "uts" in name || "midterm" in name || "ujian tengah" in name -> "uts"
                else -> "uh"
            }
            subject to Score(component, (rawScore * 100.0 / maxScore).coerceIn(0.0, 100.0))
        }.groupBy({ it.first }, { it.second }).map { (subject, scores) ->
            fun average(component: String) = scores.filter { it.component == component }
                .map { it.value }
                .takeIf { it.isNotEmpty() }
                ?.average() ?: 0.0
            GradeEntity(
                subject = subject,
                uhScore = average("uh"),
                utsScore = average("uts"),
                uasScore = average("uas"),
            )
        }
    }

    private fun parseSchoolDay(value: String): Int? {
        val dayText = value.trim().lowercase(Locale.ROOT)
        dayText.toIntOrNull()?.let { numeric ->
            return when (numeric) {
                0 -> 7
                in 1..7 -> numeric
                else -> null
            }
        }
        return when (dayText) {
            "senin", "monday" -> 1
            "selasa", "tuesday" -> 2
            "rabu", "wednesday" -> 3
            "kamis", "thursday" -> 4
            "jumat", "jum'at", "friday" -> 5
            "sabtu", "saturday" -> 6
            "minggu", "sunday" -> 7
            else -> null
        }
    }
}

internal class SupabaseStudentApiException(
    val statusCode: Int,
    val errorCode: String,
    val serverMessage: String,
) : IOException(serverMessage)

internal class SupabaseSessionMissingException : IOException()

internal class SupabaseSessionExpiredException : IOException()
