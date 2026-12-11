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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.StickyNoteTone
import com.example.data.TaskEntity
import com.example.data.TaskType
import com.example.data.WeekType
import com.example.ui.MainTab
import com.example.ui.StudentUiState
import com.example.ui.components.CircularIconBadge
import com.example.ui.components.ClassifyPastelCard
import com.example.ui.components.ClassifyPullToRefreshBox
import com.example.ui.components.ClassifyRefreshButton
import com.example.ui.components.MetricTile
import com.example.ui.components.PastelTone
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.components.TopBarIconButton
import com.example.ui.components.classifySubTabTransition
import com.example.ui.components.pastelCardSubtitleColor
import com.example.ui.components.pastelCardTitleColor
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.MonoCodeStyle

@Composable
fun DashboardScreen(
    uiState: StudentUiState,
    onNavigateTab: (MainTab) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenClassCash: () -> Unit,
    onOpenFeedback: () -> Unit,
    onToggleTaskComplete: (TaskEntity) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    // 0 = Today, 1 = Tomorrow
    var dayModeIndex by remember { mutableIntStateOf(0) }
    val todayDay = DateUtils.todaySchoolDay()
    val tomorrowDay = DateUtils.tomorrowSchoolDay(uiState.prefs.includeSaturdaySchool)
    val activeDay = if (dayModeIndex == 0) todayDay else tomorrowDay
    val activeDateKey = if (dayModeIndex == 0) DateUtils.todayKey() else DateUtils.tomorrowKey()
    val dayLessons = uiState.scheduleForDay(activeDay)

    val weekTasks = uiState.pendingTasks.filter { DateUtils.daysUntil(it.task.dueDateKey) in 0..7 }
    val nearestExam = uiState.exams.firstOrNull { DateUtils.daysUntil(it.dateKey) >= 0 }
    val todayEkskul = uiState.extracurriculars.filter { item ->
        item.dateKey?.let { it == activeDateKey } ?: (item.dayOfWeek == activeDay)
    }

    val heroInk = pastelCardTitleColor()
    val heroSub = pastelCardSubtitleColor()
    val parityText = when (uiState.prefs.activeWeekParity) {
        WeekType.GANJIL -> strings.weekOdd
        WeekType.GENAP -> strings.weekEven
        WeekType.ALL -> strings.weekAll
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackgroundBrush),
        contentAlignment = Alignment.TopCenter,
    ) {
        ClassifyPullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "dash_topbar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = strings.helloUser(uiState.prefs.userName),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 32.sp,
                                    lineHeight = 38.sp,
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            val classPrefix = uiState.prefs.studentClass.takeIf { it.isNotBlank() }?.let { "$it • " } ?: ""
                            Text(
                                text = "$classPrefix${DateUtils.formatFullDate(DateUtils.todayKey(), lang)} • ${strings.weekLabel(parityText)}",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ClassifyRefreshButton(
                                isRefreshing = uiState.isRefreshing,
                                onClick = onRefresh,
                                testTag = "dashboard_refresh_btn",
                            )
                            TopBarIconButton(
                                icon = Icons.Outlined.Notifications,
                                contentDescription = strings.remindersButtonDesc,
                                onClick = onOpenReminders,
                                testTag = "open_reminders_button",
                                badgeCount = uiState.pendingTasks.size,
                            )
                            TopBarIconButton(
                                icon = Icons.Outlined.Settings,
                                contentDescription = strings.settingsButtonDesc,
                                onClick = onOpenSettings,
                                testTag = "open_settings_button",
                            )
                        }
                    }
                }

            item(key = "day_switcher") {
                SegmentedPillBar(
                    options = listOf(
                        strings.todayShortTab(DateUtils.shortDayName(todayDay, lang)),
                        strings.tomorrowShortTab(DateUtils.shortDayName(tomorrowDay, lang)),
                    ),
                    selectedIndex = dayModeIndex,
                    onSelect = { dayModeIndex = it },
                    testTagPrefix = "dash_day_tab",
                )
            }

            item(key = "hero_day_card") {
                ClassifyPastelCard(tone = PastelTone.PRIMARY_PASTEL) {
                    AnimatedContent(
                        targetState = dayModeIndex,
                        transitionSpec = { classifySubTabTransition(targetState >= initialState) },
                        label = "dashboardHeroDayTransition",
                    ) { modeIdx ->
                        val animDay = if (modeIdx == 0) todayDay else tomorrowDay
                        val animPrep = uiState.prepForDay(animDay)
                        val animLessons = uiState.scheduleForDay(animDay)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = if (modeIdx == 0) strings.todaySummaryPill else strings.tomorrowPrepPill,
                                    containerColor = tokens.chipOnHero,
                                    contentColor = tokens.chipTextOnHero,
                                    icon = if (modeIdx == 0) Icons.Outlined.School else Icons.Outlined.NightsStay,
                                )
                                StatusPill(
                                    text = DateUtils.dayName(animDay, lang),
                                    containerColor = tokens.chipOnHero.copy(alpha = 0.78f),
                                    contentColor = tokens.chipTextOnHero,
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val firstLesson = animLessons.firstOrNull()
                            Text(
                                text = firstLesson?.subject ?: strings.noLessonScheduled,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (animPrep != null && (animPrep.entryTime.isNotBlank() || animPrep.breakTimes.isNotBlank())) {
                                    strings.entryBreakFormat(
                                        DateUtils.formatTimeForDisplay(animPrep.entryTime, uiState.prefs.use24HourFormat),
                                        animPrep.breakTimes,
                                    )
                                } else {
                                    strings.seeAcademicDetails
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = heroSub,
                            )

                            if (animPrep != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(18.dp),
                                        color = tokens.cardSurface.copy(alpha = 0.90f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            CircularIconBadge(
                                                icon = Icons.Outlined.Checkroom,
                                                tint = MaterialTheme.colorScheme.primary,
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                size = 34.dp,
                                            )
                                            Column {
                                                Text(strings.uniformLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(animPrep.uniform, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(18.dp),
                                        color = tokens.cardSurface.copy(alpha = 0.90f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            CircularIconBadge(
                                                icon = Icons.Outlined.CleaningServices,
                                                tint = tokens.successInk,
                                                containerColor = tokens.successBg,
                                                size = 34.dp,
                                            )
                                            Column {
                                                Text(strings.picketLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(animPrep.picketDuty, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(9999.dp),
                                    color = tokens.cardSurface.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .clickable { onOpenClassCash() },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = tokens.infoInk,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        val cashSummary = if (uiState.prefs.tomorrowCashPlanAmount > 0L) {
                                            "${strings.weeklyCashFixedShort} • ${strings.tomorrowCashPlannedSub}: ${DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)}"
                                        } else {
                                            strings.weeklyCashAmountPerWeek
                                        }
                                        Text(
                                            text = cashSummary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2x2 Summary Metrics
            item(key = "summary_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            title = strings.tasksThisWeekTitle,
                            value = strings.activeCount(weekTasks.size),
                            subtitle = strings.pendingTasksSub(uiState.pendingTasks.size),
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            accentColor = MaterialTheme.colorScheme.primary,
                            accentSoft = MaterialTheme.colorScheme.primaryContainer,
                            onClick = { onNavigateTab(MainTab.TASKS) },
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            title = strings.nearestExamTitle,
                            value = nearestExam?.let { DateUtils.formatCountdown(it.dateKey, lang) } ?: strings.examSafe,
                            subtitle = nearestExam?.subject ?: strings.noExamYet,
                            icon = Icons.Outlined.Schedule,
                            accentColor = tokens.dangerInk,
                            accentSoft = tokens.dangerBg,
                            onClick = { onNavigateTab(MainTab.ACADEMIC) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            title = strings.attendanceTitle,
                            value = "${uiState.attendancePresentRate}%",
                            subtitle = strings.daysRecorded(uiState.attendance.size),
                            icon = Icons.Outlined.EventAvailable,
                            accentColor = tokens.successInk,
                            accentSoft = tokens.successBg,
                            onClick = { onNavigateTab(MainTab.ACADEMIC) },
                            modifier = Modifier.weight(1f),
                        )
                        val hasTomorrowCash = uiState.prefs.tomorrowCashPlanAmount > 0L
                        MetricTile(
                            title = strings.classCashTitle,
                            value = if (hasTomorrowCash) {
                                DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)
                            } else {
                                strings.setTomorrowCashShort
                            },
                            subtitle = if (hasTomorrowCash) {
                                strings.tomorrowCashPlannedSub
                            } else {
                                strings.weeklyCashFixedShort
                            },
                            icon = Icons.Outlined.AccountBalanceWallet,
                            accentColor = tokens.infoInk,
                            accentSoft = tokens.infoBg,
                            onClick = onOpenClassCash,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Quick Sticky Notes Preview
            item(key = "dash_sticky_header") {
                SectionHeaderRow(
                    title = strings.stickyNotesQuickTitle,
                    actionLabel = strings.openStudySpace,
                    onActionClick = { onNavigateTab(MainTab.STUDY) },
                )
            }

            if (uiState.stickyNotes.isEmpty()) {
                item(key = "dash_sticky_empty") {
                    StudentCard(onClick = { onNavigateTab(MainTab.STUDY) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularIconBadge(
                                icon = Icons.AutoMirrored.Outlined.StickyNote2,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                size = 38.dp,
                            )
                            Text(
                                text = strings.stickyNotesQuickEmpty,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                item(key = "dash_sticky_preview_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        uiState.stickyNotes.take(2).forEach { note ->
                            val bg = when (StickyNoteTone.fromName(note.colorTone)) {
                                StickyNoteTone.LAVENDER -> tokens.stickyLavender
                                StickyNoteTone.MINT -> tokens.stickyMint
                                StickyNoteTone.BUTTER -> tokens.stickyButter
                                StickyNoteTone.PEACH -> tokens.stickyPeach
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onNavigateTab(MainTab.STUDY) },
                                shape = RoundedCornerShape(20.dp),
                                color = bg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.heroText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = note.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.heroSubText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (uiState.stickyNotes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Schedule Today / Tomorrow
            item(key = "dash_schedule_header") {
                SectionHeaderRow(
                    title = if (dayModeIndex == 0) strings.scheduleTodayTitle else strings.scheduleTomorrowTitle,
                    actionLabel = strings.seeAll,
                    onActionClick = { onNavigateTab(MainTab.ACADEMIC) },
                )
            }

            if (dayLessons.isEmpty()) {
                item(key = "dash_no_lessons") {
                    StudentCard {
                        Text(
                            text = strings.noLessonsOnDay(DateUtils.dayName(activeDay, lang)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(dayLessons, key = { "dash_lesson_${it.id}" }) { lesson ->
                    StudentCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lesson.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${lesson.teacher.ifEmpty { strings.subjectTeacherFallback }} • ${lesson.room.ifEmpty { strings.classroomFallback }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(9999.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = "${DateUtils.formatTimeForDisplay(lesson.startTime, uiState.prefs.use24HourFormat)} - ${DateUtils.formatTimeForDisplay(lesson.endTime, uiState.prefs.use24HourFormat)}",
                                    style = MonoCodeStyle,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Pending Tasks
            item(key = "dash_pending_tasks_header") {
                SectionHeaderRow(
                    title = strings.pendingTasksHeader,
                    actionLabel = strings.submitAction,
                    onActionClick = { onNavigateTab(MainTab.TASKS) },
                )
            }

            if (uiState.pendingTasks.isEmpty()) {
                item(key = "dash_all_tasks_done") {
                    ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularIconBadge(icon = Icons.Outlined.CheckCircle, tint = tokens.successInk, containerColor = tokens.cardSurface, size = 38.dp)
                            Text(strings.allTasksDoneMsg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = heroInk)
                        }
                    }
                }
            } else {
                items(uiState.pendingTasks.take(3), key = { "dash_task_${it.task.id}" }) { item ->
                    val typeLabel = if (item.taskTypeEnum == TaskType.KELOMPOK) strings.taskTypeGroup else strings.taskTypeIndividual
                    StudentCard(onClick = { onNavigateTab(MainTab.TASKS) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (item.task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = strings.markDoneDesc,
                                tint = if (item.task.isCompleted) tokens.successInk else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (!item.task.isCompleted && (item.task.submissionAnswer.isBlank() || !item.task.remoteAssignmentId.isNullOrBlank())) {
                                            onNavigateTab(MainTab.TASKS)
                                        } else {
                                            onToggleTaskComplete(item.task)
                                        }
                                    },
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = item.task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${item.task.subject} • $typeLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StatusPill(
                                text = DateUtils.formatShortDate(item.task.dueDateKey, lang),
                                containerColor = tokens.warningBg,
                                contentColor = tokens.warningInk,
                            )
                        }
                    }
                }
            }

            if (todayEkskul.isNotEmpty() || uiState.extracurriculars.isNotEmpty()) {
                item(key = "dash_ekskul_header") {
                    SectionHeaderRow(
                        title = strings.extracurricularHeader,
                        actionLabel = strings.seeSchedule,
                        onActionClick = { onNavigateTab(MainTab.TASKS) },
                    )
                }
                val shownEkskul = if (todayEkskul.isNotEmpty()) todayEkskul else uiState.extracurriculars.take(2)
                items(shownEkskul, key = { "dash_ekskul_${it.id}" }) { eks ->
                    val eventDateLabel = eks.dateKey?.let { DateUtils.formatFullDate(it, lang) }
                        ?: DateUtils.dayName(eks.dayOfWeek, lang)
                    ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularIconBadge(
                                icon = Icons.Outlined.SportsBasketball,
                                tint = tokens.successInk,
                                containerColor = tokens.cardSurface,
                                size = 42.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(eks.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = heroInk)
                                Text(
                                    listOf(eventDateLabel, eks.timeRange, eks.location)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = heroSub,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "dash_valid_feedback_card") {
                StudentCard(
                    modifier = Modifier.testTag("dashboard_feedback_card"),
                    onClick = onOpenFeedback,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularIconBadge(
                            icon = Icons.Outlined.RateReview,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            size = 44.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.feedbackCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = strings.feedbackCardDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        StatusPill(
                            text = strings.feedbackOpenBtn,
                            icon = Icons.Outlined.Verified,
                            containerColor = tokens.successBg,
                            contentColor = tokens.successInk,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(104.dp)) }
        }
        }
    }
}
