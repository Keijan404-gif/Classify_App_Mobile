package com.example.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.data.DateUtils
import com.example.ui.StudentUiState
import com.example.ui.components.ClassifyComboBox
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.ClassifyThemeOption
import com.example.ui.theme.NightCardBottom
import com.example.ui.theme.NightCardTop
import com.example.ui.theme.SoftInkLight
import com.example.ui.theme.WarningInkDark
import com.google.firebase.messaging.FirebaseMessaging
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersSheet(
    uiState: StudentUiState,
    onDismiss: () -> Unit,
    onUpdateEveningReminder: (Boolean, Int, Int) -> Unit,
    onUpdateAlertToggles: (Boolean, Boolean, Boolean) -> Unit,
) {
    val strings = ClassifyStrings.current
    val lang = uiState.prefs.language
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var enabled by remember(uiState.prefs) { mutableStateOf(uiState.prefs.eveningReminderEnabled) }
    var hour by remember(uiState.prefs) { mutableIntStateOf(uiState.prefs.eveningReminderHour) }
    var minute by remember(uiState.prefs) { mutableIntStateOf(uiState.prefs.eveningReminderMinute) }

    var taskToggle by remember(uiState.prefs) { mutableStateOf(uiState.prefs.taskReminderEnabled) }
    var examToggle by remember(uiState.prefs) { mutableStateOf(uiState.prefs.examReminderEnabled) }
    var cashToggle by remember(uiState.prefs) { mutableStateOf(uiState.prefs.cashReminderEnabled) }

    val tomorrowDay = DateUtils.tomorrowSchoolDay(uiState.prefs.includeSaturdaySchool)
    val tomorrowPrep = uiState.prepForDay(tomorrowDay)
    val tomorrowLessons = uiState.scheduleForDay(tomorrowDay)

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            postEveningPrepNotification(context, uiState, tomorrowDay, strings)
        } else {
            Toast.makeText(context, strings.notifPermissionDeniedToast, Toast.LENGTH_SHORT).show()
        }
    }
    val pushPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enableFirebasePushNotifications(context, strings)
        } else {
            Toast.makeText(context, strings.pushNotificationsPermissionDeniedToast, Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.remindersTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = strings.close) }
            }

            // Night Reminder Hero Card (Calm soft dark gradient, zero #000000/#FFFFFF)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(NightCardTop, NightCardBottom)))
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.NightsStay, contentDescription = null, tint = WarningInkDark)
                            Column {
                                Text(strings.nightReminderTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SoftInkLight)
                                Text(strings.nightReminderSub, style = MaterialTheme.typography.labelMedium, color = SoftInkLight.copy(alpha = 0.74f))
                            }
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = {
                                enabled = it
                                onUpdateEveningReminder(it, hour, minute)
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = DateUtils.formatTimeForDisplay(
                            String.format(Locale.US, "%02d:%02d", hour, minute),
                            uiState.prefs.use24HourFormat,
                        ),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = SoftInkLight,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val presets = listOf(18 to 30, 19 to 0, 19 to 30, 20 to 0, 21 to 0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        presets.forEach { (h, m) ->
                            val isSel = hour == h && minute == m
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        hour = h; minute = m
                                        onUpdateEveningReminder(enabled, h, m)
                                    },
                                color = if (isSel) WarningInkDark else SoftInkLight.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", h, m),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) NightCardBottom else SoftInkLight,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftInkLight.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.nightPreviewTitle(DateUtils.dayName(tomorrowDay, lang)), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = WarningInkDark)
                            Text("• ${strings.uniformLabel}: ${tomorrowPrep?.uniform ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = SoftInkLight)
                            Text("• ${strings.picketLabel}: ${tomorrowPrep?.picketDuty ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = SoftInkLight)
                            Text(
                                strings.subjectsTomorrowPrefix(tomorrowLessons.joinToString { it.subject }.ifEmpty { strings.noSubjectsTomorrow }),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftInkLight,
                            )
                            Text(strings.pendingTasksCountLine(uiState.pendingTasks.size), style = MaterialTheme.typography.bodyMedium, color = SoftInkLight)
                            if (cashToggle) {
                                val cashPreview = if (uiState.prefs.tomorrowCashPlanAmount > 0L) {
                                    "• ${strings.tomorrowCashPlannedSub}: ${DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)}"
                                } else {
                                    "• ${strings.weeklyCashScheduleTitle}: ${strings.weeklyCashAmountPerWeek}"
                                }
                                Text(cashPreview, style = MaterialTheme.typography.bodyMedium, color = SoftInkLight)
                            }
                        }
                    }
                }
            }

            StudentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.toggleTaskDeadline, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = taskToggle, onCheckedChange = {
                        taskToggle = it
                        onUpdateAlertToggles(taskToggle, examToggle, cashToggle)
                    })
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.toggleExamReminder, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = examToggle, onCheckedChange = {
                        examToggle = it
                        onUpdateAlertToggles(taskToggle, examToggle, cashToggle)
                    })
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.toggleCashReminder, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = cashToggle, onCheckedChange = {
                        cashToggle = it
                        onUpdateAlertToggles(taskToggle, examToggle, cashToggle)
                    })
                }
            }

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        pushPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        enableFirebasePushNotifications(context, strings)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9999.dp),
            ) {
                Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.enablePushNotificationsBtn, modifier = Modifier.padding(vertical = 4.dp))
            }

            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        postEveningPrepNotification(context, uiState, tomorrowDay, strings)
                    }
                },
                shape = RoundedCornerShape(9999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_evening_notification_btn"),
            ) {
                Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.sendPrepNotifBtn, modifier = Modifier.padding(vertical = 4.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun enableFirebasePushNotifications(context: Context, strings: AppStrings) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(
                    context.getString(com.example.R.string.push_notifications_channel_id),
                    context.getString(com.example.R.string.app_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }
        val messaging = FirebaseMessaging.getInstance()
        messaging.setAutoInitEnabled(true)
        messaging.register()
            .addOnSuccessListener {
                Toast.makeText(context, strings.pushNotificationsEnabledToast, Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, strings.pushNotificationsSetupMissingToast, Toast.LENGTH_LONG).show()
            }
    } catch (_: IllegalStateException) {
        Toast.makeText(context, strings.pushNotificationsSetupMissingToast, Toast.LENGTH_LONG).show()
    }
}

private fun postEveningPrepNotification(
    context: Context,
    state: StudentUiState,
    tomorrowDay: Int,
    strings: AppStrings,
) {
    val channelId = "student_evening_prep"
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(channelId, strings.nightReminderTitle, NotificationManager.IMPORTANCE_DEFAULT)
        nm.createNotificationChannel(channel)
    }
    val prep = state.prepForDay(tomorrowDay)
    val dayLabel = DateUtils.dayName(tomorrowDay, strings.lang)
    val summary = "${dayLabel}: ${strings.uniformLabel} ${prep?.uniform ?: "-"}, ${strings.picketLabel} ${prep?.picketDuty ?: "-"}. ${strings.pendingTasksCountLine(state.pendingTasks.size)}"
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(strings.nightReminderSub)
        .setContentText(summary)
        .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
        .setAutoCancel(true)
        .build()
    nm.notify(1001, notification)
    Toast.makeText(context, strings.notifSentToast, Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizationSheet(
    uiState: StudentUiState,
    onDismiss: () -> Unit,
    onSetUserName: (String) -> Unit,
    onSetThemeOption: (ClassifyThemeOption) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetIncludeSaturday: (Boolean) -> Unit,
    exportBackupJson: () -> String,
    onOpenFeedback: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameDraft by remember(uiState.prefs.userName) { mutableStateOf(uiState.prefs.userName) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = strings.close) }
            }

            // Nickname
            StudentCard {
                Text(strings.nicknameTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onSetUserName(nameDraft)
                            Toast.makeText(context, strings.nicknameUpdatedToast, Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(9999.dp),
                    ) { Text(strings.save) }
                }
            }

            // App Language Combo Box
            StudentCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.languageSectionTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                ClassifyComboBox(
                    label = strings.languageComboLabel,
                    selectedItem = uiState.prefs.language,
                    items = AppLanguage.entries,
                    itemLabel = { it.displayName },
                    onSelect = onSetLanguage,
                    leadingIcon = Icons.Outlined.Language,
                    testTag = "settings_language_combobox",
                )
            }

            // 4 Pastel Themes (2 Light, 2 Dark)
            StudentCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.themeSectionTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val rows = ClassifyThemeOption.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { option ->
                                val selected = uiState.prefs.themeOption == option
                                val label = when (option) {
                                    ClassifyThemeOption.PASTEL_LAVENDER_LIGHT -> strings.themeLavenderLight
                                    ClassifyThemeOption.SAGE_MINT_LIGHT -> strings.themeSageLight
                                    ClassifyThemeOption.MIDNIGHT_LAVENDER_DARK -> strings.themeMidnightDark
                                    ClassifyThemeOption.FOREST_SLATE_DARK -> strings.themeForestDark
                                }
                                val modeTag = if (option.isDark) strings.darkTag else strings.lightTag
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSetThemeOption(option) }
                                        .testTag("theme_option_${option.name.lowercase()}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(listOf(option.swatchPrimary, option.swatchSecondary))
                                                )
                                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = modeTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // School Days & 24h Format
            StudentCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.time24hTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(strings.time24hSub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = uiState.prefs.use24HourFormat, onCheckedChange = onSetUse24Hour)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.saturdaySchoolTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(strings.saturdaySchoolSub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = uiState.prefs.includeSaturdaySchool, onCheckedChange = onSetIncludeSaturday)
                }
            }

            // Home Widget Preview
            StudentCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.widgetPreviewTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val tomorrowDay = DateUtils.tomorrowSchoolDay(uiState.prefs.includeSaturdaySchool)
                val prep = uiState.prepForDay(tomorrowDay)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.widgetLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            StatusPill(text = strings.activeCount(uiState.pendingTasks.size))
                        }
                        Text(strings.widgetTomorrowPrefix(DateUtils.dayName(tomorrowDay, uiState.prefs.language)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${strings.uniformLabel}: ${prep?.uniform ?: "-"} • ${strings.picketLabel}: ${prep?.picketDuty ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Local Backup
            StudentCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.backupSectionTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    strings.backupSectionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val json = exportBackupJson()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Classify Backup", json))
                            Toast.makeText(context, strings.jsonCopiedToast, Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(9999.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(strings.copyJsonBtn)
                    }
                    Button(
                        onClick = {
                            val json = exportBackupJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Classify Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.exportShareBtn))
                        },
                        shape = RoundedCornerShape(9999.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(strings.exportShareBtn)
                    }
                }
            }

            // Valid Feedback & Suggestions
            StudentCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.RateReview, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(strings.feedbackCardTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.feedbackCardDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenFeedback,
                    shape = RoundedCornerShape(9999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_feedback_btn"),
                ) {
                    Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.feedbackOpenBtn, fontWeight = FontWeight.SemiBold)
                }
            }

            // Active Account, Sign Out & Delete Account
            StudentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.activeAccountTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val classSuffix = uiState.prefs.studentClass.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                        Text(
                            text = "${uiState.prefs.userName}$classSuffix",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (uiState.prefs.loggedInEmail.isNotBlank()) {
                            Text(
                                text = uiState.prefs.loggedInEmail,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(9999.dp),
                        modifier = Modifier.testTag("logout_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.logoutBtn)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = true },
                    enabled = !uiState.isDeletingAccount,
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.dangerInk),
                    border = BorderStroke(1.dp, tokens.dangerInk.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button"),
                ) {
                    if (uiState.isDeletingAccount) {
                        CircularProgressIndicator(
                            color = tokens.dangerInk,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.deleteAccountBtn, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isDeletingAccount) showDeleteConfirmDialog = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = tokens.dangerInk,
                    modifier = Modifier.size(30.dp),
                )
            },
            title = {
                Text(strings.deleteAccountTitle, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.deleteAccountWarning,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tokens.dangerInk,
                    )
                    Text(
                        text = strings.deleteAccountConsequences,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAccount()
                        showDeleteConfirmDialog = false
                        Toast.makeText(context, strings.deleteAccountDoneToast, Toast.LENGTH_LONG).show()
                    },
                    enabled = !uiState.isDeletingAccount,
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.dangerInk,
                        contentColor = tokens.cardSurface,
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button"),
                ) {
                    if (uiState.isDeletingAccount) {
                        CircularProgressIndicator(
                            color = tokens.cardSurface,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Text(strings.deleteAccountConfirmBtn, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false },
                    enabled = !uiState.isDeletingAccount,
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
