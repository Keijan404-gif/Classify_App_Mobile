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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.GroupSubmissionEntity
import com.example.data.SubmissionStatus
import com.example.data.SubtaskEntity
import com.example.data.TaskEntity
import com.example.data.TaskType
import com.example.data.TaskWithSubtasks
import com.example.ui.StudentUiState
import com.example.ui.components.CircularIconBadge
import com.example.ui.components.ClassifyComboBox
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
fun TasksActivitiesScreen(
    uiState: StudentUiState,
    onToggleTaskComplete: (TaskEntity) -> Unit,
    onUpdateSubmissionStatus: (TaskEntity, SubmissionStatus) -> Unit,
    onSubmitTask: (TaskEntity, String, String, String, (Boolean) -> Unit) -> Unit,
    onToggleSubtaskDone: (SubtaskEntity) -> Unit,
    onSaveGroupSubmission: (GroupSubmissionEntity, () -> Unit) -> Unit,
    onUpdateGroupStatus: (GroupSubmissionEntity, SubmissionStatus) -> Unit,
    onDeleteGroupSubmission: (Long) -> Unit,
    onRefresh: () -> Unit,
    onOpenAssignmentAttachment: (StudentAssignmentAttachment) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    // 0: All, 1: Individual, 2: Group (per-subject isolated), 3: Clubs
    var subTab by remember { mutableIntStateOf(0) }
    var submittingTask by remember { mutableStateOf<TaskWithSubtasks?>(null) }

    // Per-subject group submission manager state
    var selectedSubjectFilter by remember { mutableStateOf(strings.all) }
    var showGroupFormDialog by remember { mutableStateOf(false) }
    var editingGroupItem by remember { mutableStateOf<GroupSubmissionEntity?>(null) }
    var deletingGroupItem by remember { mutableStateOf<GroupSubmissionEntity?>(null) }

    val allLabel = strings.all
    val subjectFilterOptions = remember(uiState.knownSubjects, allLabel) {
        listOf(allLabel) + uiState.knownSubjects
    }
    val activeSubjectFilter = if (selectedSubjectFilter in subjectFilterOptions) {
        selectedSubjectFilter
    } else {
        allLabel
    }

    val filteredGroupSubmissions = remember(uiState.groupSubmissions, activeSubjectFilter, allLabel) {
        if (activeSubjectFilter == allLabel) {
            uiState.groupSubmissions
        } else {
            uiState.groupSubmissions.filter {
                it.subject.equals(activeSubjectFilter, ignoreCase = true)
            }
        }
    }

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
                        text = strings.activeCount(uiState.pendingTasks.size + uiState.pendingGroupCount),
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
                        val totalCount = uiState.tasks.size + uiState.groupSubmissions.size
                        val submittedCount = uiState.tasks.count { it.statusEnum == SubmissionStatus.DIKUMPULKAN || it.statusEnum == SubmissionStatus.DINILAI } +
                            uiState.groupSubmissions.count { it.statusEnum == SubmissionStatus.DIKUMPULKAN }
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

                2 -> {
                    // Subject-Isolated Group Task Submissions Manager
                    item(key = "group_manager_header") {
                        SectionHeaderRow(
                            title = strings.groupManagerHeader,
                            actionLabel = strings.groupAddBtn,
                            onActionClick = {
                                editingGroupItem = null
                                showGroupFormDialog = true
                            },
                        )
                    }

                    item(key = "group_subject_filter") {
                        ClassifyComboBox(
                            label = strings.groupSubjectFilterLabel,
                            selectedItem = activeSubjectFilter,
                            items = subjectFilterOptions,
                            itemLabel = { it },
                            onSelect = { selectedSubjectFilter = it },
                            leadingIcon = Icons.AutoMirrored.Outlined.MenuBook,
                            testTag = "group_subject_filter_combo",
                        )
                    }

                    if (filteredGroupSubmissions.isEmpty()) {
                        item(key = "group_empty_state") {
                            StudentCard {
                                Text(
                                    text = strings.groupEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.groupEmptyDesc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        editingGroupItem = null
                                        showGroupFormDialog = true
                                    },
                                    shape = RoundedCornerShape(9999.dp),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.groupAddBtn.removePrefix("+ "))
                                }
                            }
                        }
                    } else {
                        items(filteredGroupSubmissions, key = { "grp_${it.id}" }) { grp ->
                            val (statusBg, statusFg) = when (grp.statusEnum) {
                                SubmissionStatus.DIKUMPULKAN -> tokens.successBg to tokens.successInk
                                SubmissionStatus.DINILAI -> tokens.successBg to tokens.successInk
                                SubmissionStatus.PROSES -> tokens.warningBg to tokens.warningInk
                                SubmissionStatus.BELUM -> tokens.infoBg to tokens.infoInk
                            }
                            StudentCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StatusPill(
                                        text = grp.subject,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        icon = Icons.Outlined.Group,
                                    )
                                    StatusPill(
                                        text = grp.statusEnum.localizedLabel(strings),
                                        containerColor = statusBg,
                                        contentColor = statusFg,
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = grp.taskTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(lineHeight = 23.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = grp.groupName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (grp.statusEnum == SubmissionStatus.DIKUMPULKAN || grp.statusEnum == SubmissionStatus.DINILAI) tokens.successBg else tokens.warningBg,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        val deadlineInk = if (grp.statusEnum == SubmissionStatus.DIKUMPULKAN || grp.statusEnum == SubmissionStatus.DINILAI) tokens.successInk else tokens.warningInk
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarToday,
                                            contentDescription = null,
                                            tint = deadlineInk,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = strings.duePrefix(DateUtils.formatFullDate(grp.dueDateKey, lang)),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = deadlineInk,
                                        )
                                    }
                                }

                                if (grp.members.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = strings.groupMembersPrefix(grp.members),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (grp.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = grp.description,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (grp.submissionNote.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "${strings.groupSubmissionNoteLabel}: ${grp.submissionNote}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    when (grp.statusEnum) {
                                        SubmissionStatus.BELUM -> {
                                            OutlinedButton(
                                                onClick = { onUpdateGroupStatus(grp, SubmissionStatus.PROSES) },
                                                shape = RoundedCornerShape(9999.dp),
                                            ) {
                                                Text(strings.startWorkingBtn, style = MaterialTheme.typography.labelMedium)
                                            }
                                            Button(
                                                onClick = { onUpdateGroupStatus(grp, SubmissionStatus.DIKUMPULKAN) },
                                                shape = RoundedCornerShape(9999.dp),
                                            ) {
                                                Text(strings.submitTaskBtn, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        SubmissionStatus.PROSES -> {
                                            Button(
                                                onClick = { onUpdateGroupStatus(grp, SubmissionStatus.DIKUMPULKAN) },
                                                shape = RoundedCornerShape(9999.dp),
                                            ) {
                                                Text(strings.submitTaskBtn, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        SubmissionStatus.DIKUMPULKAN -> {
                                            OutlinedButton(
                                                onClick = { onUpdateGroupStatus(grp, SubmissionStatus.PROSES) },
                                                shape = RoundedCornerShape(9999.dp),
                                            ) {
                                                Text(strings.statusInProgress, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        SubmissionStatus.DINILAI -> Text(strings.statusGraded, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = {
                                            editingGroupItem = grp
                                            showGroupFormDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_group_${grp.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = strings.edit,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(
                                        onClick = { deletingGroupItem = grp },
                                        modifier = Modifier.testTag("delete_group_${grp.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = tokens.dangerInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (filteredTasks.isEmpty()) {
                        item {
                            StudentCard {
                                Text(strings.noTasksInCategory, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.task.id }) { item ->
                            val (statusBg, statusFg) = when (item.statusEnum) {
                                SubmissionStatus.DIKUMPULKAN -> tokens.successBg to tokens.successInk
                                SubmissionStatus.DINILAI -> tokens.successBg to tokens.successInk
                                SubmissionStatus.PROSES -> tokens.warningBg to tokens.warningInk
                                SubmissionStatus.BELUM -> tokens.infoBg to tokens.infoInk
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
                                        imageVector = if (item.task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = strings.markDoneDesc,
                                        tint = if (item.task.isCompleted) tokens.successInk else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .clickable { onToggleTaskComplete(item.task) },
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = item.task.title,
                                            style = MaterialTheme.typography.titleMedium.copy(lineHeight = 23.sp),
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (item.task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        )
                                        Text(
                                            text = item.task.subject,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val dueFormatted = "${DateUtils.formatFullDate(item.task.dueDateKey, lang)} • ${DateUtils.formatTimeForDisplay(item.task.dueTime, uiState.prefs.use24HourFormat)}"
                                val deadlineInk = if (item.task.isCompleted) tokens.successInk else tokens.warningInk
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (item.task.isCompleted) tokens.successBg else tokens.warningBg,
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

                                if (item.task.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = item.task.notes,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                val assignmentAttachment = uiState.assignmentAttachments.firstOrNull {
                                    it.assignmentId == item.task.remoteAssignmentId
                                }
                                if (assignmentAttachment != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { onOpenAssignmentAttachment(assignmentAttachment) }) {
                                        Text(if (lang == AppLanguage.EN) "Open assignment file" else "Buka lampiran tugas")
                                    }
                                    Text(
                                        text = assignmentAttachment.originalFileName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (item.taskTypeEnum == TaskType.KELOMPOK && item.task.groupMembers.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = strings.groupMembersPrefix(item.task.groupMembers),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                if (item.task.groupName.isNotBlank() || item.task.teacherScore != null || item.task.teacherFeedback.isNotBlank()) {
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
                                            if (item.task.groupName.isNotBlank()) {
                                                Text("${strings.groupNameLabel}: ${item.task.groupName}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            item.task.teacherScore?.let { score ->
                                                val maximum = item.task.assignmentMaxScore?.let { " / $it" }.orEmpty()
                                                Text("${strings.statusGraded}: $score$maximum", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            }
                                            if (item.task.teacherFeedback.isNotBlank()) {
                                                Text(item.task.teacherFeedback, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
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
                                            item.subtasks.forEach { st ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable { onToggleSubtaskDone(st) }
                                                        .padding(vertical = 4.dp, horizontal = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = if (st.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = null,
                                                        tint = if (st.isDone) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                    Text(
                                                        text = st.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        textDecoration = if (st.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                                    )
                                                }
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
                                            onClick = { onUpdateSubmissionStatus(item.task, SubmissionStatus.PROSES) },
                                            shape = RoundedCornerShape(9999.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        ) {
                                            Text(strings.startWorkingBtn, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    if (item.statusEnum != SubmissionStatus.DIKUMPULKAN && item.statusEnum != SubmissionStatus.DINILAI) {
                                        Button(
                                            onClick = { submittingTask = item },
                                            shape = RoundedCornerShape(9999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                            ),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("submit_task_${item.task.id}"),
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
                    }
                }
            }

                    item { Spacer(modifier = Modifier.height(104.dp)) }
                    }
                }
            }
        }
    }

    // Student Individual Task Submission Dialog
    submittingTask?.let { target ->
        var submissionNote by remember(target) { mutableStateOf(target.task.submissionAnswer) }
        var groupName by remember(target) { mutableStateOf(target.task.groupName) }
        var groupMembers by remember(target) { mutableStateOf(target.task.groupMembers) }
        var isSubmitting by remember(target) { mutableStateOf(false) }
        var submitError by remember(target) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) submittingTask = null },
            title = { Text(strings.submitTaskDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${target.task.title} (${target.task.subject})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedTextField(
                        value = submissionNote,
                        onValueChange = { if (it.length <= 10_000) submissionNote = it },
                        label = { Text(strings.submitTaskNoteLabel) },
                        placeholder = { Text(strings.submitTaskNoteHint) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (target.taskTypeEnum == TaskType.KELOMPOK) {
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
                    if (submitError.isNotBlank()) {
                        Text(submitError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        isSubmitting = true
                        submitError = ""
                        onSubmitTask(target.task, submissionNote, groupName, groupMembers) { success ->
                            isSubmitting = false
                            if (success) submittingTask = null else submitError = strings.assignmentSubmitError
                        }
                    },
                    enabled = !isSubmitting && submissionNote.isNotBlank() &&
                        (target.taskTypeEnum != TaskType.KELOMPOK || (groupName.isNotBlank() && groupMembers.isNotBlank())),
                    shape = RoundedCornerShape(9999.dp),
                ) {
                    Text(if (isSubmitting) strings.loading else strings.submitConfirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!isSubmitting) submittingTask = null }, enabled = !isSubmitting) { Text(strings.cancel) }
            },
        )
    }

    // Group Submission Add / Edit Dialog (Subject-Isolated)
    if (showGroupFormDialog) {
        val editing = editingGroupItem
        val customMarker = "__CUSTOM__"
        val baseSubjects = remember(uiState.knownSubjects) {
            (uiState.knownSubjects + listOf("Matematika Wajib", "Fisika", "Kimia", "Biologi", "Bahasa Inggris")).distinct().sorted()
        }
        val initialSubject = editing?.subject
            ?: if (activeSubjectFilter != allLabel) activeSubjectFilter else (baseSubjects.firstOrNull() ?: strings.generalSubject)

        var selectedSubject by remember(editing) {
            mutableStateOf(if (initialSubject in baseSubjects) initialSubject else customMarker)
        }
        var customSubjectText by remember(editing) {
            mutableStateOf(if (initialSubject in baseSubjects) "" else initialSubject)
        }
        var groupName by remember(editing) { mutableStateOf(editing?.groupName ?: "") }
        var members by remember(editing) { mutableStateOf(editing?.members ?: "") }
        var taskTitle by remember(editing) { mutableStateOf(editing?.taskTitle ?: "") }
        var taskDesc by remember(editing) { mutableStateOf(editing?.description ?: "") }
        var dueDate by remember(editing) { mutableStateOf(editing?.dueDateKey ?: DateUtils.offsetDaysKey(DateUtils.todayKey(), 3)) }
        var selectedStatus by remember(editing) { mutableStateOf(editing?.statusEnum ?: SubmissionStatus.BELUM) }
        var submissionNote by remember(editing) { mutableStateOf(editing?.submissionNote ?: "") }

        val subjectComboItems = baseSubjects + customMarker
        val resolvedSubject = if (selectedSubject == customMarker) customSubjectText.trim() else selectedSubject
        val canSave = resolvedSubject.isNotBlank() && groupName.isNotBlank() && taskTitle.isNotBlank() && !uiState.isSavingGroup

        AlertDialog(
            onDismissRequest = { if (!uiState.isSavingGroup) showGroupFormDialog = false },
            title = {
                Text(if (editing == null) strings.groupFormAddTitle else strings.groupFormEditTitle)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ClassifyComboBox(
                        label = strings.groupSubjectLabel,
                        selectedItem = selectedSubject,
                        items = subjectComboItems,
                        itemLabel = { if (it == customMarker) strings.groupCustomSubjectLabel else it },
                        onSelect = { selectedSubject = it },
                        testTag = "group_form_subject_combo",
                    )
                    if (selectedSubject == customMarker) {
                        OutlinedTextField(
                            value = customSubjectText,
                            onValueChange = { customSubjectText = it },
                            label = { Text(strings.groupCustomSubjectLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text(strings.groupNameLabel) },
                        placeholder = { Text(strings.groupNamePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = members,
                        onValueChange = { members = it },
                        label = { Text(strings.groupMembersLabel) },
                        placeholder = { Text(strings.groupMembersPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text(strings.groupTaskTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = taskDesc,
                        onValueChange = { taskDesc = it },
                        label = { Text(strings.groupTaskDescLabel) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text(strings.groupDueDateLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ClassifyComboBox(
                        label = strings.groupStatusLabel,
                        selectedItem = selectedStatus,
                        items = SubmissionStatus.entries.filterNot { it == SubmissionStatus.DINILAI },
                        itemLabel = { it.localizedLabel(strings) },
                        onSelect = { selectedStatus = it },
                        testTag = "group_form_status_combo",
                    )
                    OutlinedTextField(
                        value = submissionNote,
                        onValueChange = { submissionNote = it },
                        label = { Text(strings.groupSubmissionNoteLabel) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (uiState.isSavingGroup) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                            Text(
                                text = strings.groupSavingProgress,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = canSave,
                    onClick = {
                        val entity = GroupSubmissionEntity(
                            id = editing?.id ?: 0L,
                            subject = resolvedSubject,
                            taskTitle = taskTitle.trim(),
                            description = taskDesc.trim(),
                            groupName = groupName.trim(),
                            members = members.trim(),
                            dueDateKey = dueDate.trim().ifBlank { DateUtils.todayKey() },
                            status = selectedStatus.name,
                            submissionNote = submissionNote.trim(),
                            updatedAtKey = DateUtils.todayKey(),
                        )
                        onSaveGroupSubmission(entity) {
                            showGroupFormDialog = false
                            editingGroupItem = null
                        }
                    },
                    shape = RoundedCornerShape(9999.dp),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSavingGroup,
                    onClick = {
                        showGroupFormDialog = false
                        editingGroupItem = null
                    },
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }

    // Group Submission Delete Confirmation Dialog
    deletingGroupItem?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingGroupItem = null },
            title = { Text(strings.groupDeleteConfirmTitle) },
            text = {
                Text(strings.groupDeleteConfirmDesc(target.taskTitle, target.subject))
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGroupSubmission(target.id)
                        deletingGroupItem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.dangerInk,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    shape = RoundedCornerShape(9999.dp),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGroupItem = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
