package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.AcademicEventType
import com.example.data.AttendanceStatus
import com.example.data.DateUtils
import com.example.data.DayPrepEntity
import com.example.data.ExamEntity
import com.example.data.WeekType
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
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.MonoCodeStyle
import java.util.Locale

@Composable
fun AcademicScreen(
    uiState: StudentUiState,
    onSetWeekParity: (WeekType) -> Unit,
    onUpdateDayPrep: (DayPrepEntity) -> Unit,
    onToggleExamTopic: (ExamEntity, Int) -> Unit,
    onSyncHolidays: () -> Unit,
    onOpenClassCash: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    // 0: Schedule, 1: Grades, 2: Exams & Calendar, 3: Attendance
    var subTab by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(DateUtils.todaySchoolDay()) }
    var editingPrepBag by remember { mutableStateOf<DayPrepEntity?>(null) }

    val availableDays = if (uiState.prefs.includeSaturdaySchool) (1..6).toList() else (1..5).toList()
    val activeDay = if (selectedDay in availableDays) selectedDay else 1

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
                        text = strings.academicTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(
                        text = strings.schoolDataPill,
                        icon = Icons.Outlined.Sync,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    ClassifyRefreshButton(
                        isRefreshing = uiState.isRefreshing,
                        onClick = onRefresh,
                        testTag = "academic_refresh_btn",
                    )
                }

                SegmentedPillBar(
                    options = listOf(
                        strings.acadTabSchedule,
                        strings.acadTabGrades,
                        strings.acadTabExams,
                        strings.acadTabAttendance,
                    ),
                    selectedIndex = subTab,
                    onSelect = { subTab = it },
                    testTagPrefix = "academic_subtab",
                )
            }

            AnimatedContent(
                targetState = subTab,
                transitionSpec = { classifySubTabTransition(targetState >= initialState) },
                modifier = Modifier.weight(1f),
                label = "academicSubTabTransition",
            ) { activeSubTab ->
                ClassifyPullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                    when (activeSubTab) {
                0 -> {
                    item(key = "parity_toggle") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(strings.weekPatternLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(WeekType.GANJIL, WeekType.GENAP).forEach { parity ->
                                    val selected = uiState.prefs.activeWeekParity == parity
                                    val label = if (parity == WeekType.GANJIL) strings.weekOdd else strings.weekEven
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSetWeekParity(parity) },
                                        label = { Text(strings.weekLabel(label)) },
                                        shape = RoundedCornerShape(9999.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.testTag("parity_${parity.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }

                    item(key = "day_pills") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableDays) { day ->
                                val selected = day == activeDay
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedDay = day },
                                    label = { Text(DateUtils.shortDayName(day, lang)) },
                                    shape = RoundedCornerShape(9999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("acad_day_$day"),
                                )
                            }
                        }
                    }

                    val prep = uiState.prepForDay(activeDay)
                    if (prep != null) {
                        item(key = "day_prep_card") {
                            ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = strings.prepForDayTitle(DateUtils.dayName(activeDay, lang)),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                    IconButton(onClick = { editingPrepBag = prep }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = strings.editBagChecklistDesc, tint = heroInk)
                                    }
                                }
                                if (prep.uniform.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Checkroom, contentDescription = null, modifier = Modifier.size(18.dp), tint = tokens.successInk)
                                        Text("${strings.uniformLabel}: ${prep.uniform}", style = MaterialTheme.typography.bodyMedium, color = heroInk)
                                    }
                                }
                                if (prep.picketDuty.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp), tint = tokens.successInk)
                                        Text("${strings.picketLabel}: ${prep.picketDuty}", style = MaterialTheme.typography.bodyMedium, color = heroInk)
                                    }
                                }
                                if (prep.bagChecklist.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Outlined.Backpack, contentDescription = null, modifier = Modifier.size(18.dp), tint = tokens.successInk)
                                        Text("${strings.bagContentsLabel}: ${prep.bagChecklist.lines().joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = heroSub)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "weekly_cash_schedule_card") {
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    CircularIconBadge(
                                        icon = Icons.Outlined.AccountBalanceWallet,
                                        tint = tokens.infoInk,
                                        containerColor = tokens.infoBg,
                                        size = 40.dp,
                                    )
                                    Column {
                                        Text(
                                            text = strings.weeklyCashScheduleTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = strings.weeklyCashScheduleDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                StatusPill(
                                    text = strings.weeklyCashAmountPerWeek,
                                    containerColor = tokens.infoBg,
                                    contentColor = tokens.infoInk,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val plannedText = if (uiState.prefs.tomorrowCashPlanAmount > 0L) {
                                    "${strings.tomorrowCashPlannedSub}: ${DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)}"
                                } else {
                                    strings.tomorrowCashSubtitle
                                }
                                Text(
                                    text = plannedText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (uiState.prefs.tomorrowCashPlanAmount > 0L) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                )
                                Button(
                                    onClick = onOpenClassCash,
                                    shape = RoundedCornerShape(9999.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("schedule_open_class_cash_btn"),
                                ) {
                                    Text(strings.setTomorrowCashBtn, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    item(key = "lessons_header") {
                        SectionHeaderRow(title = strings.scheduleForDayHeader(DateUtils.dayName(activeDay, lang)))
                    }

                    val dayLessons = uiState.scheduleForDay(activeDay)
                    if (dayLessons.isEmpty()) {
                        item {
                            StudentCard {
                                Text(strings.noScheduleToday, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(dayLessons, key = { it.id }) { item ->
                            val weekLabel = when (WeekType.fromName(item.weekType)) {
                                WeekType.GANJIL -> strings.weekOdd
                                WeekType.GENAP -> strings.weekEven
                                WeekType.ALL -> ""
                            }
                            StudentCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(item.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (weekLabel.isNotEmpty()) {
                                                StatusPill(text = weekLabel, containerColor = tokens.warningBg, contentColor = tokens.warningInk)
                                            }
                                        }
                                        Text(
                                            text = "${item.room} • ${item.teacher}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(9999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Text(
                                            text = "${DateUtils.formatTimeForDisplay(item.startTime, uiState.prefs.use24HourFormat)} - ${DateUtils.formatTimeForDisplay(item.endTime, uiState.prefs.use24HourFormat)}",
                                            style = MonoCodeStyle,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(key = "grade_hero") {
                        ClassifyPastelCard(tone = PastelTone.PRIMARY_PASTEL) {
                            Text(strings.reportAverageLabel, style = MaterialTheme.typography.labelLarge, color = heroSub)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", uiState.gradeAverage),
                                style = MaterialTheme.typography.displaySmall.merge(MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.reportAverageDesc(uiState.grades.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = heroSub,
                            )
                        }
                    }

                    item(key = "grades_header") {
                        SectionHeaderRow(title = strings.subjectGradesHeader)
                    }

                    items(uiState.grades, key = { it.id }) { grade ->
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(grade.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatusPill(text = "${strings.gradeQuizLabel} ${grade.uhScore.toInt()}", containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                        StatusPill(text = "${strings.gradeMidtermLabel} ${grade.utsScore.toInt()}", containerColor = tokens.warningBg, contentColor = tokens.warningInk)
                                        StatusPill(text = "${strings.gradeTaskLabel} ${grade.uasScore.toInt()}", containerColor = tokens.successBg, contentColor = tokens.successInk)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f", grade.average),
                                        style = MonoCodeStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item(key = "exams_header") {
                        SectionHeaderRow(title = strings.examsAndTopicsHeader)
                    }

                    items(uiState.exams, key = { "exam_${it.id}" }) { exam ->
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${exam.subject} • ${DateUtils.formatFullDate(exam.dateKey, lang)} (${DateUtils.formatTimeForDisplay(exam.startTime, uiState.prefs.use24HourFormat)})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StatusPill(
                                    text = DateUtils.formatCountdown(exam.dateKey, lang),
                                    containerColor = tokens.warningBg,
                                    contentColor = tokens.warningInk,
                                )
                            }

                            val topicLines = exam.topicsRaw.lines().filter { it.isNotBlank() }
                            if (topicLines.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                topicLines.forEachIndexed { idx, line ->
                                    val done = line.startsWith("1|")
                                    val topicName = line.removePrefix("1|").removePrefix("0|")
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onToggleExamTopic(exam, idx) }
                                            .padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (done) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = topicName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "calendar_events_header") {
                        SectionHeaderRow(title = strings.calendarAndHolidaysHeader)
                    }

                    // Nager.Date Public Holidays API Sync Control
                    item(key = "holiday_sync_card") {
                        StudentCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onSyncHolidays,
                                    enabled = !uiState.holidaySync.isLoading,
                                    shape = RoundedCornerShape(9999.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sync_holidays_api_btn"),
                                ) {
                                    if (uiState.holidaySync.isLoading) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.syncingHolidays)
                                    } else {
                                        Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(strings.syncHolidaysBtn, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                AnimatedVisibility(visible = uiState.holidaySync.feedbackMessage != null) {
                                    val msg = uiState.holidaySync.feedbackMessage.orEmpty()
                                    val isErr = uiState.holidaySync.isError
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isErr) tokens.dangerBg else tokens.successBg,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isErr) tokens.dangerInk else tokens.successInk,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(uiState.events, key = { "ev_${it.id}" }) { ev ->
                        val typeEnum = AcademicEventType.fromName(ev.eventType)
                        val (bg, fg, typeLabel) = when (typeEnum) {
                            AcademicEventType.LIBUR -> Triple(tokens.dangerBg, tokens.dangerInk, strings.evHoliday)
                            AcademicEventType.UJIAN -> Triple(tokens.warningBg, tokens.warningInk, strings.evExam)
                            AcademicEventType.PENGUMUMAN -> Triple(tokens.infoBg, tokens.infoInk, strings.evAnnouncement)
                            AcademicEventType.KEGIATAN -> Triple(tokens.infoBg, tokens.infoInk, strings.evActivity)
                        }
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularIconBadge(
                                    icon = Icons.Outlined.CalendarMonth,
                                    tint = fg,
                                    containerColor = bg,
                                    size = 42.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${DateUtils.formatFullDate(ev.dateKey, lang)} • $typeLabel", style = MaterialTheme.typography.labelMedium, color = fg)
                                    if (ev.notes.isNotBlank()) {
                                        Text(ev.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item(key = "attendance_summary") {
                        ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                            Text(strings.attendanceSummaryTitle, style = MaterialTheme.typography.labelLarge, color = heroSub)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.attendancePresentRate}%",
                                style = MaterialTheme.typography.displaySmall.merge(MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Text(
                                text = strings.attendanceTeacherDesc(uiState.attendance.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = heroSub,
                            )
                        }
                    }

                    item(key = "att_hist_header") {
                        SectionHeaderRow(title = strings.attendanceHistoryHeader)
                    }

                    items(uiState.attendance, key = { "att_${it.id}" }) { att ->
                        val st = AttendanceStatus.fromName(att.status)
                        val (bg, fg, label) = when (st) {
                            AttendanceStatus.HADIR -> Triple(tokens.successBg, tokens.successInk, strings.attPresent)
                            AttendanceStatus.SAKIT -> Triple(tokens.warningBg, tokens.warningInk, strings.attSick)
                            AttendanceStatus.IZIN -> Triple(tokens.infoBg, tokens.infoInk, strings.attPermit)
                            AttendanceStatus.ALPA -> Triple(tokens.dangerBg, tokens.dangerInk, strings.attAbsent)
                        }
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(DateUtils.formatFullDate(att.dateKey, lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(att.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(text = label, containerColor = bg, contentColor = fg)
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

    editingPrepBag?.let { current ->
        var bag by remember(current) { mutableStateOf(current.bagChecklist) }
        AlertDialog(
            onDismissRequest = { editingPrepBag = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(strings.bagEditorTitle(DateUtils.dayName(current.dayOfWeek, lang))) },
            text = {
                OutlinedTextField(
                    value = bag,
                    onValueChange = { bag = it },
                    label = { Text(strings.bagEditorFieldLabel) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateDayPrep(current.copy(bagChecklist = bag))
                    editingPrepBag = null
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { editingPrepBag = null }) { Text(strings.cancel) } },
        )
    }
}
