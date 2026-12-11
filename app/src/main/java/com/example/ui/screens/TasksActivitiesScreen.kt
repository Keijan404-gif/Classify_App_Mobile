package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.StudentAssignmentAttachment
import com.example.data.SubmissionStatus
import com.example.data.SubtaskEntity
import com.example.data.TaskEntity
import com.example.data.TaskType
import com.example.data.TaskWithSubtasks
import com.example.ui.StudentUiState
import com.example.ui.components.CircularIconBadge
import com.example.ui.components.ClassifyPastelCard
import com.example.ui.components.ClassifyPullToRefreshBox
import com.example.ui.components.ClassifyRefreshButton
import com.example.ui.components.PastelTone
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.components.classifySubTabTransition
import com.example.ui.components.pastelCardSubtitleColor
import com.example.ui.components.pastelCardTitleColor
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme

private fun SubmissionStatus.localizedLabel(s: AppStrings): String = when (this) {
    SubmissionStatus.BELUM -> s.statusTodo
    SubmissionStatus.PROSES -> s.statusInProgress
    SubmissionStatus.DIKUMPULKAN -> s.statusSubmitted
    SubmissionStatus.DINILAI -> s.statusGraded
}

@Composable
private fun AssignmentTaskCard(
    item: TaskWithSubtasks,
    uiState: StudentUiState,
    onToggleTaskComplete: (TaskEntity) -> Unit,
    onUpdateSubmissionStatus: (TaskEntity, SubmissionStatus) -> Unit,
    onSubmit: (TaskWithSubtasks) -> Unit,
    onToggleSubtaskDone: (SubtaskEntity) -> Unit,
    onOpenAssignmentAttachment: (StudentAssignmentAttachment) -> Unit,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language
    val task = item.task
    val (statusBg, statusFg) = when (item.statusEnum) {
        SubmissionStatus.DIKUMPULKAN, SubmissionStatus.DINILAI -> tokens.successBg to tokens.successInk
        SubmissionStatus.PROSES -> tokens.warningBg to tokens.warningInk
        SubmissionStatus.BELUM -> tokens.infoBg to tokens.infoInk
    }
    val dueFormatted = "${DateUtils.formatFullDate(task.dueDateKey, lang)} • ${DateUtils.formatTimeForDisplay(task.dueTime, uiState.prefs.use24HourFormat)}"
    val deadlineInk = if (task.isCompleted) tokens.successInk else tokens.warningInk
    val attachment = uiState.assignmentAttachments.firstOrNull {
        it.assignmentId == task.remoteAssignmentId
    }

    StudentCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPill(
                text = if (item.taskTypeEnum == TaskType.KELOMPOK) strings.taskTypeGroup else strings.taskTypeIndividual,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                icon = if (item.taskTypeEnum == TaskType.KELOMPOK) Icons.Outlined.Group else Icons.Outlined.Person,
            )
            StatusPill(
                text = item.statusEnum.localizedLabel(strings),
                containerColor = statusBg,
                contentColor = statusFg,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = strings.markDoneDesc,
                tint = if (task.isCompleted) tokens.successInk else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (item.statusEnum != SubmissionStatus.DIKUMPULKAN &&
                            item.statusEnum != SubmissionStatus.DINILAI &&
                            (task.submissionAnswer.isBlank() || !task.remoteAssignmentId.isNullOrBlank())
                        ) {
                            onSubmit(item)
                        } else {
                            onToggleTaskComplete(task)
                        }
                    },
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 23.sp),
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                )
                Text(
                    text = task.subject,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (task.isCompleted) tokens.successBg else tokens.warningBg,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = deadlineInk,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = strings.duePrefix(dueFormatted),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = deadlineInk,
                )
            }
        }

        if (task.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = task.notes,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (task.taskType == TaskType.KELOMPOK.name && task.remoteAssignmentId?.isNotBlank() == true && task.groupName.isBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (strings.lang == AppLanguage.ID) "Guru belum menempatkan Anda ke kelompok untuk tugas ini." else "Your teacher has not assigned you to a group for this assignment yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        } else if (task.groupName.isNotBlank() || task.groupMembers.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (task.groupName.isNotBlank()) {
                    Text("${strings.groupNameLabel}: ${task.groupName}", style = MaterialTheme.typography.bodySmall)
                }
                if (task.groupMembers.isNotBlank()) {
                    Text(
                        text = strings.groupMembersPrefix(task.groupMembers),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (task.taskType == TaskType.KELOMPOK.name && task.representativeName.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (task.submittedByCurrentUser) {
                    if (strings.lang == AppLanguage.ID) "Dikumpulkan oleh Anda" else "Submitted by you"
                } else {
                    if (strings.lang == AppLanguage.ID) "Dikumpulkan oleh ${task.representativeName}" else "Submitted by ${task.representativeName}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (item.subtasks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item.subtasks.forEach { subtask ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleSubtaskDone(subtask) }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (subtask.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (subtask.isDone) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = subtask.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (subtask.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            )
                        }
                    }
                }
            }
        }

        if (attachment != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { onOpenAssignmentAttachment(attachment) }) {
                Text(if (lang == AppLanguage.EN) "Open assignment file" else "Buka lampiran tugas")
            }
            Text(
                text = attachment.originalFileName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (task.submissionAnswer.isNotBlank() || task.teacherScore != null || task.teacherFeedback.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (task.submissionAnswer.isNotBlank()) {
                        Text(
                            "${strings.submitTaskNoteLabel}: ${task.submissionAnswer}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    task.teacherScore?.let { score ->
                        val maximum = task.assignmentMaxScore?.let { " / $it" }.orEmpty()
                        Text(
                            "${strings.statusGraded}: $score$maximum",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (task.teacherFeedback.isNotBlank()) {
                        Text(task.teacherFeedback, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.statusEnum == SubmissionStatus.BELUM) {
                OutlinedButton(
                    onClick = { onUpdateSubmissionStatus(task, SubmissionStatus.PROSES) },
                    shape = RoundedCornerShape(9999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(strings.startWorkingBtn, style = MaterialTheme.typography.labelMedium)
                }
            }
            val canResubmit = task.allowResubmission && item.statusEnum == SubmissionStatus.DIKUMPULKAN
            val isUnassignedManagedGroup = task.taskType == TaskType.KELOMPOK.name &&
                task.remoteAssignmentId?.isNotBlank() == true && task.groupName.isBlank()
            if ((item.statusEnum != SubmissionStatus.DIKUMPULKAN && item.statusEnum != SubmissionStatus.DINILAI || canResubmit) && !isUnassignedManagedGroup) {
                Button(
                    onClick = { onSubmit(item) },
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("submit_task_${task.id}"),
                ) {
                    Text(strings.submitTaskBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                StatusPill(
                    text = if (item.statusEnum == SubmissionStatus.DINILAI) strings.statusGraded else strings.submittedWaitingGrade,
                    containerColor = tokens.successBg,
                    contentColor = tokens.successInk,
                )
            }
        }
    }
}

@Composable
fun TasksActivitiesScreen(
    uiState: StudentUiState,
    onToggleTaskComplete: (TaskEntity) -> Unit,
    onUpdateSubmissionStatus: (TaskEntity, SubmissionStatus) -> Unit,
    onSubmitTask: (TaskEntity, String, String, String, (Boolean) -> Unit) -> Unit,
    onToggleSubtaskDone: (SubtaskEntity) -> Unit,
    onRefresh: () -> Unit,
    onOpenAssignmentAttachment: (StudentAssignmentAttachment) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    // 0: All, 1: Individual, 2: Group (teacher-assigned), 3: Clubs
    var subTab by remember { mutableIntStateOf(0) }
    var submittingTask by remember { mutableStateOf<TaskWithSubtasks?>(null) }

    val heroInk = pastelCardTitleColor()
    val heroSub = pastelCardSubtitleColor()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackgroundBrush),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.tasksTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(
                        text = strings.activeCount(uiState.pendingTasks.size),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    ClassifyRefreshButton(
                        isRefreshing = uiState.isRefreshing,
                        onClick = onRefresh,
                        testTag = "tasks_refresh_btn",
                    )
                }

                SegmentedPillBar(
                    options = listOf(
                        strings.taskTabAll,
                        strings.taskTabIndividual,
                        strings.taskTabGroup,
                        strings.taskTabEkskul,
                    ),
                    selectedIndex = subTab,
                    onSelect = { subTab = it },
                    testTagPrefix = "tasks_subtab",
                )
            }

            AnimatedContent(
                targetState = subTab,
                transitionSpec = { classifySubTabTransition(targetState >= initialState) },
                modifier = Modifier.weight(1f),
                label = "tasksSubTabTransition",
            ) { activeSubTab ->
                val filteredTasks = when (activeSubTab) {
                    1 -> uiState.tasks.filter { it.taskTypeEnum == TaskType.INDIVIDU }
                    2 -> uiState.tasks.filter { it.taskTypeEnum == TaskType.KELOMPOK }
                    else -> uiState.tasks
                }

                ClassifyPullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                    item(key = "tasks_hero_banner") {
                        val totalCount = uiState.tasks.size
                        val submittedCount = uiState.tasks.count { it.statusEnum == SubmissionStatus.DIKUMPULKAN || it.statusEnum == SubmissionStatus.DINILAI }
                        ClassifyPastelCard(tone = PastelTone.PRIMARY_PASTEL) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = strings.tasksProgressLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = heroSub,
                                    )
                                    Text(
                                        text = strings.tasksCompletedRatio(submittedCount, totalCount),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                    Text(
                                        text = strings.tasksProgressDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = heroSub,
                                    )
                                }
                                CircularIconBadge(
                                    icon = Icons.Outlined.AssignmentTurnedIn,
                                    tint = tokens.successInk,
                                    containerColor = tokens.chipOnHero,
                                    size = 48.dp,
                                )
                            }
                        }
                    }

                    when (activeSubTab) {
                3 -> {
                    item { SectionHeaderRow(title = strings.extracurricularHeader) }
                    items(uiState.extracurriculars, key = { "ekskul_${it.id}" }) { eks ->
                        val eventDateLabel = eks.dateKey?.let { DateUtils.formatFullDate(it, lang) }
                            ?: DateUtils.dayName(eks.dayOfWeek, lang)
                        val eventDetails = listOf(
                            eks.location,
                            eks.coach.takeIf { it.isNotBlank() }?.let { strings.coachPrefix(it) }.orEmpty(),
                        ).filter { it.isNotBlank() }.joinToString(" • ")
                        ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularIconBadge(
                                    icon = Icons.Outlined.SportsBasketball,
                                    tint = tokens.successInk,
                                    containerColor = tokens.chipOnHero,
                                    size = 48.dp,
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = eks.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                    Text(
                                        text = "$eventDateLabel • ${eks.timeRange}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.successInk,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (eventDetails.isNotEmpty()) {
                                        Text(
                                            text = eventDetails,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = heroSub,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (activeSubTab == 2 && filteredTasks.isNotEmpty()) {
                        item(key = "teacher_group_assignments_header") {
                            SectionHeaderRow(title = strings.teacherGroupAssignmentsHeader)
                        }
                    }
                    if (filteredTasks.isEmpty()) {
                        item {
                            StudentCard {
                                Text(strings.noTasksInCategory, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.task.id }) { item ->
                            AssignmentTaskCard(
                                item = item,
                                uiState = uiState,
                                onToggleTaskComplete = onToggleTaskComplete,
                                onUpdateSubmissionStatus = onUpdateSubmissionStatus,
                                onSubmit = { submittingTask = it },
                                onToggleSubtaskDone = onToggleSubtaskDone,
                                onOpenAssignmentAttachment = onOpenAssignmentAttachment,
                            )
                        }
                    }
                }
            }

                    item { Spacer(modifier = Modifier.height(104.dp)) }
                    }
                }
            }
        }
    }

    // Student Task Submission Dialog (Individual & Group)
    submittingTask?.let { target ->
        var submissionNote by remember(target) { mutableStateOf(target.task.submissionAnswer) }
        var groupName by remember(target) { mutableStateOf(target.task.groupName) }
        var groupMembers by remember(target) { mutableStateOf(target.task.groupMembers) }
        val isTeacherManagedGroup = target.task.taskType == TaskType.KELOMPOK.name && target.task.remoteAssignmentId?.isNotBlank() == true
        var isSubmitting by remember(target) { mutableStateOf(false) }
        var submitError by remember(target) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) submittingTask = null },
            title = { Text(strings.submitTaskDialogTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${target.task.title} (${target.task.subject})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedTextField(
                        value = submissionNote,
                        onValueChange = {
                            if (it.length <= 10_000) {
                                submissionNote = it
                                if (it.isNotBlank()) submitError = ""
                            }
                        },
                        label = { Text(strings.submitTaskNoteLabel) },
                        placeholder = { Text(strings.submitTaskNoteHint) },
                        isError = submitError.isNotBlank() && submissionNote.isBlank(),
                        supportingText = {
                            if (submissionNote.isBlank()) {
                                Text(strings.submitTaskAnswerRequired)
                            }
                        },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_task_answer_input"),
                    )
                    if (target.taskTypeEnum == TaskType.KELOMPOK) {
                        if (isTeacherManagedGroup) {
                            if (target.task.groupName.isBlank()) {
                                Text(
                                    text = if (strings.lang == AppLanguage.ID) "Guru belum menempatkan Anda ke kelompok untuk tugas ini." else "Your teacher has not assigned you to a group for this assignment yet.",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            } else {
                                Text("${strings.groupNameLabel}: ${target.task.groupName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                if (target.task.groupMembers.isNotBlank()) Text(strings.groupMembersPrefix(target.task.groupMembers), style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            OutlinedTextField(
                                value = groupName,
                                onValueChange = { if (it.length <= 120) groupName = it },
                                label = { Text(strings.groupNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = groupMembers,
                                onValueChange = { if (it.length <= 1_000) groupMembers = it },
                                label = { Text(strings.groupMembersLabel) },
                                placeholder = { Text(strings.groupMembersPrefix("Alya, Budi")) },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    if (submitError.isNotBlank()) {
                        Text(submitError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        if (submissionNote.isBlank()) {
                            submitError = strings.submitTaskAnswerRequired
                            return@Button
                        }
                        isSubmitting = true
                        submitError = ""
                        onSubmitTask(target.task, submissionNote, groupName, groupMembers) { success ->
                            isSubmitting = false
                            if (success) submittingTask = null else submitError = strings.assignmentSubmitError
                        }
                    },
                    enabled = !isSubmitting && submissionNote.isNotBlank() &&
                        (target.taskTypeEnum != TaskType.KELOMPOK || if (isTeacherManagedGroup) target.task.groupName.isNotBlank() else (groupName.isNotBlank() && groupMembers.isNotBlank())),
                    shape = RoundedCornerShape(9999.dp),
                    modifier = Modifier.testTag("submit_task_confirm_btn"),
                ) {
                    Text(if (isSubmitting) strings.loading else strings.submitConfirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isSubmitting) submittingTask = null }, enabled = !isSubmitting) { Text(strings.cancel) }
            },
        )
    }
}
