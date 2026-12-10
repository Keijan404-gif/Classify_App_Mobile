package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.SavingsGoalEntity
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
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.MonoCodeStyle

@Composable
fun FinanceScreen(
    uiState: StudentUiState,
    initialSubTab: Int = 0,
    navTrigger: Int = 0,
    onAddTransaction: (String, Long, Boolean, String) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onSetTomorrowCashPlan: (Long) -> Unit,
    onPayCustomClassCash: (Long, String) -> Unit,
    onAddSavingsGoal: (String, Long) -> Unit,
    onDepositSavings: (SavingsGoalEntity, Long) -> Unit,
    onDeleteSavingsGoal: (Long) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    var subTab by remember { mutableIntStateOf(initialSubTab) }
    LaunchedEffect(navTrigger, initialSubTab) {
        subTab = initialSubTab
    }
    var showTxDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var depositTarget by remember { mutableStateOf<SavingsGoalEntity?>(null) }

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
                        text = strings.financeTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (subTab != 1) {
                        Button(
                            onClick = {
                                if (subTab == 0) showTxDialog = true else showGoalDialog = true
                            },
                            shape = RoundedCornerShape(9999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("finance_add_btn"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (subTab == 0) strings.recordBtn else strings.goalBtn)
                        }
                    }
                    ClassifyRefreshButton(
                        isRefreshing = uiState.isRefreshing,
                        onClick = onRefresh,
                        testTag = "finance_refresh_btn",
                    )
                }

                SegmentedPillBar(
                    options = listOf(strings.finTabAllowance, strings.finTabClassCash, strings.finTabSavings),
                    selectedIndex = subTab,
                    onSelect = { subTab = it },
                    testTagPrefix = "finance_subtab",
                )
            }

            AnimatedContent(
                targetState = subTab,
                transitionSpec = { classifySubTabTransition(targetState >= initialState) },
                modifier = Modifier.weight(1f),
                label = "financeSubTabTransition",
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
                    item(key = "fin_hero_allowance") {
                        ClassifyPastelCard(
                            tone = PastelTone.PRIMARY_PASTEL,
                            modifier = Modifier.testTag("finance_hero_allowance"),
                        ) {
                            Text(strings.allowanceBalance, style = MaterialTheme.typography.labelLarge, color = heroSub)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = DateUtils.formatRupiah(uiState.allowanceBalance),
                                style = MaterialTheme.typography.displaySmall.merge(MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.incomeLabel, style = MaterialTheme.typography.labelSmall, color = heroSub)
                                    Text(
                                        DateUtils.formatRupiah(uiState.allowanceIncome),
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.successInk,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.expenseLabel, style = MaterialTheme.typography.labelSmall, color = heroSub)
                                    Text(
                                        DateUtils.formatRupiah(uiState.allowanceExpense),
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                }
                            }
                        }
                    }

                    item { SectionHeaderRow(title = strings.txHistoryHeader) }
                    if (uiState.allowanceTransactions.isEmpty()) {
                        item {
                            StudentCard {
                                Text(
                                    text = strings.emptyNoData,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.allowanceTransactions, key = { "tx_${it.id}" }) { tx ->
                            StudentCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularIconBadge(
                                        icon = if (tx.isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                                        tint = if (tx.isIncome) tokens.successInk else tokens.dangerInk,
                                        containerColor = if (tx.isIncome) tokens.successBg else tokens.dangerBg,
                                        size = 40.dp,
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp),
                                    ) {
                                        Text(tx.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${tx.category} • ${DateUtils.formatFullDate(tx.dateKey, lang)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = (if (tx.isIncome) "+ " else "- ") + DateUtils.formatRupiah(tx.amount),
                                        style = MonoCodeStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tx.isIncome) tokens.successInk else tokens.dangerInk,
                                    )
                                    if (tx.sourceId == null) {
                                        IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(key = "fin_hero_cash") {
                        ClassifyPastelCard(
                            tone = PastelTone.SECONDARY_PASTEL,
                            modifier = Modifier.testTag("finance_hero_cash"),
                        ) {
                            Text(strings.classCashBalanceLabel, style = MaterialTheme.typography.labelLarge, color = heroSub)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = DateUtils.formatRupiah(uiState.classCashBalance),
                                style = MaterialTheme.typography.displaySmall.merge(MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.myPaidCashLabel, style = MaterialTheme.typography.labelSmall, color = heroSub)
                                    Text(
                                        DateUtils.formatRupiah(uiState.studentCashPaidTotal),
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.successInk,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val hasPlan = uiState.prefs.tomorrowCashPlanAmount > 0L
                                    Text(
                                        text = if (hasPlan) strings.tomorrowCashPlannedSub else strings.weeklyCashScheduleTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroSub,
                                    )
                                    Text(
                                        text = if (hasPlan) {
                                            DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)
                                        } else {
                                            strings.weeklyCashAmountPerWeek
                                        },
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "cash_weekly_summary") {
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
                                            text = strings.weeklyCashAmountPerWeek,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = tokens.infoInk,
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = strings.classCashTotalLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = DateUtils.formatRupiah(uiState.classCashBalance),
                                        style = MonoCodeStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.successInk,
                                    )
                                }
                            }
                            if (uiState.prefs.tomorrowCashPlanAmount > 0L) {
                                Spacer(modifier = Modifier.height(10.dp))
                                StatusPill(
                                    text = "${strings.tomorrowCashPlannedSub}: ${DateUtils.formatRupiah(uiState.prefs.tomorrowCashPlanAmount)}",
                                    icon = Icons.Outlined.EventAvailable,
                                    containerColor = tokens.successBg,
                                    contentColor = tokens.successInk,
                                )
                            }
                        }
                    }

                    item(key = "tomorrow_cash_planner") {
                        var amountText by remember(uiState.prefs.tomorrowCashPlanAmount) {
                            mutableStateOf(
                                if (uiState.prefs.tomorrowCashPlanAmount > 0L) {
                                    uiState.prefs.tomorrowCashPlanAmount.toString()
                                } else {
                                    "3000"
                                },
                            )
                        }
                        var noteText by remember { mutableStateOf("") }
                        val parsedAmount = amountText.toLongOrNull() ?: 0L
                        val isValidAmount = parsedAmount >= 1000L
                        val presets = listOf(1000L, 2000L, 3000L, 5000L, 10000L)

                        StudentCard {
                            Text(
                                text = strings.tomorrowCashTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.tomorrowCashSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                presets.forEach { preset ->
                                    val isSel = parsedAmount == preset
                                    val rb = (preset / 1000L).toInt()
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { amountText = preset.toString() },
                                        label = {
                                            Text(
                                                text = if (lang == AppLanguage.EN) "${rb}k" else "$rb rb",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        },
                                        shape = RoundedCornerShape(9999.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("cash_preset_$rb"),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val next = (parsedAmount - 1000L).coerceAtLeast(1000L)
                                        amountText = next.toString()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                    modifier = Modifier.testTag("cash_minus_1k_btn"),
                                ) {
                                    Text("-1 rb", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(7) },
                                    label = { Text(strings.tomorrowCashInputLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tomorrow_cash_amount_input"),
                                )
                                OutlinedButton(
                                    onClick = {
                                        val next = (parsedAmount + 1000L).coerceAtMost(500000L)
                                        amountText = next.toString()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                    modifier = Modifier.testTag("cash_plus_1k_btn"),
                                ) {
                                    Text("+1 rb", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isValidAmount) {
                                    strings.tomorrowCashThousandsPreview(
                                        (parsedAmount / 1000L).toInt(),
                                        DateUtils.formatRupiah(parsedAmount),
                                    )
                                } else {
                                    strings.tomorrowCashValidationErr
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isValidAmount) tokens.successInk else tokens.dangerInk,
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text(strings.descriptionLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onSetTomorrowCashPlan(parsedAmount) },
                                    enabled = isValidAmount,
                                    shape = RoundedCornerShape(9999.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_tomorrow_cash_btn"),
                                ) {
                                    Text(strings.tomorrowCashSetBtn, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        onPayCustomClassCash(parsedAmount, noteText)
                                        noteText = ""
                                    },
                                    enabled = isValidAmount,
                                    shape = RoundedCornerShape(9999.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pay_custom_cash_btn"),
                                ) {
                                    Text(strings.tomorrowCashPayNowBtn, maxLines = 1)
                                }
                            }
                        }
                    }

                    val kasHistory = uiState.classCashTransactions
                    item { SectionHeaderRow(title = strings.cashHistoryHeader) }
                    if (kasHistory.isEmpty()) {
                        item {
                            StudentCard {
                                Text(
                                    text = strings.emptyNoData,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(kasHistory, key = { "kashist_${it.id}" }) { tx ->
                            ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = heroInk)
                                        Text(DateUtils.formatFullDate(tx.dateKey, lang), style = MaterialTheme.typography.labelMedium, color = heroSub)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(DateUtils.formatRupiah(tx.amount), style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = tokens.successInk)
                                        if (tx.sourceId == null) {
                                            IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = strings.delete,
                                                    tint = heroSub,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item(key = "fin_hero_savings") {
                        ClassifyPastelCard(
                            tone = PastelTone.PRIMARY_PASTEL,
                            modifier = Modifier.testTag("finance_hero_savings"),
                        ) {
                            Text(strings.savingsBalanceLabel, style = MaterialTheme.typography.labelLarge, color = heroSub)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = DateUtils.formatRupiah(uiState.savingsBalance),
                                style = MaterialTheme.typography.displaySmall.merge(MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.savingsTargetTotalLabel, style = MaterialTheme.typography.labelSmall, color = heroSub)
                                    Text(
                                        DateUtils.formatRupiah(uiState.savingsTargetTotal),
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = heroInk,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.savingsRemainingLabel, style = MaterialTheme.typography.labelSmall, color = heroSub)
                                    Text(
                                        DateUtils.formatRupiah(uiState.savingsRemainingTotal),
                                        style = MaterialTheme.typography.titleMedium.merge(MonoCodeStyle),
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.successInk,
                                    )
                                }
                            }
                        }
                    }

                    item { SectionHeaderRow(title = strings.savingsGoalHeader) }
                    if (uiState.savingsGoals.isEmpty()) {
                        item {
                            StudentCard {
                                Text(
                                    text = strings.emptyNoData,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(uiState.savingsGoals, key = { "goal_${it.id}" }) { goal ->
                            val progress = if (goal.targetAmount > 0) (goal.savedAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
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
                                            icon = Icons.Outlined.Savings,
                                            tint = tokens.warningInk,
                                            containerColor = tokens.warningBg,
                                            size = 42.dp,
                                        )
                                        Column {
                                            Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${DateUtils.formatRupiah(goal.savedAmount)} / ${DateUtils.formatRupiah(goal.targetAmount)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteSavingsGoal(goal.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.delete, tint = tokens.dangerInk)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(9999.dp)),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(strings.progressAchieved((progress * 100).toInt()), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Button(
                                        onClick = { depositTarget = goal },
                                        shape = RoundedCornerShape(9999.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    ) {
                                        Text(strings.depositBtn)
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

    if (showTxDialog) {
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var isIncome by remember { mutableStateOf(false) }
        val incomeCats = if (lang == AppLanguage.EN) listOf("Allowance", "Gift", "Other") else listOf("Uang Saku", "Hadiah", "Lainnya")
        val expenseCats = if (lang == AppLanguage.EN) listOf("Canteen", "Transport", "Stationery", "Snack") else listOf("Kantin", "Transport", "Alat Tulis", "Jajan")
        val cats = if (isIncome) incomeCats else expenseCats
        var category by remember(isIncome, lang) { mutableStateOf(cats.first()) }

        AlertDialog(
            onDismissRequest = { showTxDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(strings.addTxDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isIncome, onClick = { isIncome = false }, label = { Text(strings.expenseLabel) })
                        FilterChip(selected = isIncome, onClick = { isIncome = true }, label = { Text(strings.incomeLabel) })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.descriptionLabel) }, singleLine = true)
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.amountRpLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    ClassifyComboBox(
                        label = if (lang == AppLanguage.EN) "Category" else "Kategori",
                        selectedItem = category,
                        items = cats,
                        itemLabel = { it },
                        onSelect = { category = it },
                        leadingIcon = Icons.Outlined.Category,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && amt > 0) {
                        onAddTransaction(title, amt, isIncome, category)
                        showTxDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showTxDialog = false }) { Text(strings.cancel) } },
        )
    }

    if (showGoalDialog) {
        var title by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(strings.newGoalDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.goalNameLabel) }, singleLine = true)
                    OutlinedTextField(value = targetStr, onValueChange = { targetStr = it.filter { c -> c.isDigit() } }, label = { Text(strings.goalTargetRpLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = targetStr.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && target > 0) {
                        onAddSavingsGoal(title, target)
                        showGoalDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showGoalDialog = false }) { Text(strings.cancel) } },
        )
    }

    depositTarget?.let { goal ->
        var amountStr by remember { mutableStateOf("20000") }
        AlertDialog(
            onDismissRequest = { depositTarget = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(strings.depositDialogTitle(goal.title)) },
            text = {
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                    label = { Text(strings.depositAmountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (amt > 0) {
                        onDepositSavings(goal, amt)
                        depositTarget = null
                    }
                }) { Text(strings.depositConfirmBtn) }
            },
            dismissButton = { TextButton(onClick = { depositTarget = null }) { Text(strings.cancel) } },
        )
    }
}
