package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Swipe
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PeriodicElementEntity
import com.example.ui.components.ClassifyComboBox
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.ClassifyThemeTokens
import com.example.ui.theme.MonoCodeStyle
import java.util.Locale
import kotlin.math.sqrt

@Composable
fun StudentCalculatorPanel(
    strings: AppStrings,
    tokens: ClassifyThemeTokens,
) {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }

    fun applyPending(currentVal: Double): Double {
        val prev = operand ?: return currentVal
        return when (pendingOp) {
            "+" -> prev + currentVal
            "-" -> prev - currentVal
            "×" -> prev * currentVal
            "÷" -> if (currentVal == 0.0) Double.NaN else prev / currentVal
            else -> currentVal
        }
    }

    fun formatRes(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return if (value % 1.0 == 0.0 && value in -1e12..1e12) value.toLong().toString()
        else String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
    }

    fun onKeyPress(key: String) {
        when (key) {
            "C" -> {
                display = "0"; operand = null; pendingOp = null; resetOnNext = false
            }
            "⌫" -> {
                display = if (display.length <= 1 || display == "Error") "0" else display.dropLast(1)
            }
            "√" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                display = if (v < 0) "Error" else formatRes(sqrt(v))
                resetOnNext = true
            }
            "x²" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                display = formatRes(v * v)
                resetOnNext = true
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                display = formatRes(v / 100.0)
                resetOnNext = true
            }
            "+", "-", "×", "÷" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                operand = if (operand != null && pendingOp != null && !resetOnNext) applyPending(v) else v
                pendingOp = key
                display = formatRes(operand ?: 0.0)
                resetOnNext = true
            }
            "=" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                if (operand != null && pendingOp != null) {
                    val res = applyPending(v)
                    display = formatRes(res)
                    operand = null
                    pendingOp = null
                    resetOnNext = true
                }
            }
            "." -> {
                if (resetOnNext) {
                    display = "0."
                    resetOnNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || display == "Error" || resetOnNext) {
                    resetOnNext = false
                    key
                } else {
                    display + key
                }
            }
        }
    }

    val rows = listOf(
        listOf("C", "√", "x²", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "="),
    )

    StudentCard {
        Text(strings.calculatorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.End,
            ) {
                val currentOperand = operand
                if (pendingOp != null && currentOperand != null) {
                    Text(
                        text = "${formatRes(currentOperand)} $pendingOp",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = display,
                    style = MaterialTheme.typography.headlineLarge.merge(
                        MonoCodeStyle.copy(fontSize = MaterialTheme.typography.headlineLarge.fontSize)
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val isOp = key in listOf("+", "-", "×", "÷", "√", "x²", "C")
                        Button(
                            onClick = { onKeyPress(key) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    key == "=" -> MaterialTheme.colorScheme.primary
                                    isOp -> tokens.warningBg
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = when {
                                    key == "=" -> MaterialTheme.colorScheme.onPrimary
                                    isOp -> tokens.warningInk
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(key, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodicTablePanel(
    elements: List<PeriodicElementEntity>,
    language: AppLanguage,
    strings: AppStrings,
    tokens: ClassifyThemeTokens,
    onSaveElement: (PeriodicElementEntity) -> Unit,
    onResetTable: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(strings.all) }
    var selectedAtomicNumber by remember { mutableStateOf<Int?>(null) }
    var showElementDialog by remember { mutableStateOf(false) }
    var editingElement by remember { mutableStateOf<PeriodicElementEntity?>(null) }

    val allLabel = strings.all
    val categories = remember(elements, allLabel) {
        listOf(allLabel) + elements.map { it.category }.distinct().sorted()
    }
    val activeCategory = if (selectedCategory in categories) selectedCategory else allLabel

    val filtered = remember(elements, query, activeCategory, allLabel) {
        val q = query.trim().lowercase()
        elements.filter { el ->
            val matchCat = activeCategory == allLabel || el.category == activeCategory
            val matchQ = q.isEmpty() ||
                el.nameId.lowercase().contains(q) ||
                el.nameEn.lowercase().contains(q) ||
                el.symbol.lowercase().contains(q) ||
                el.atomicNumber.toString() == q
            matchCat && matchQ
        }
    }

    val selectedElement = elements.firstOrNull { it.atomicNumber == selectedAtomicNumber }

    StudentCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = strings.periodicTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onResetTable,
                    shape = RoundedCornerShape(9999.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = strings.periodicResetBtn, modifier = Modifier.size(15.dp))
                }
                Button(
                    onClick = {
                        editingElement = null
                        showElementDialog = true
                    },
                    shape = RoundedCornerShape(9999.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("periodic_add_btn"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.periodicAddElementBtn.removePrefix("+ "), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.periodicSubtitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(strings.periodicSearchPlaceholder) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))

        ClassifyComboBox(
            label = strings.periodicCategoryFilterLabel,
            selectedItem = activeCategory,
            items = categories,
            itemLabel = { it },
            onSelect = { selectedCategory = it },
            testTag = "periodic_category_combo",
        )

        selectedElement?.let { el ->
            val elName = if (language == AppLanguage.EN) el.nameEn else el.nameId
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = el.atomicNumber.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = el.symbol,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = elName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.heroText,
                            )
                            Text(
                                text = "${strings.periodicAtomicMass}: ${el.atomicMass}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.heroSubText,
                            )
                            Text(
                                text = "${strings.periodicGroupLabel} ${el.groupNum} • ${strings.periodicPeriodLabel} ${el.periodNum}",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.heroSubText,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                editingElement = el
                                showElementDialog = true
                            },
                            shape = RoundedCornerShape(9999.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.edit, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPill(
                            text = "${strings.periodicCategoryLabel}: ${el.category}",
                            containerColor = tokens.chipOnHero,
                            contentColor = tokens.chipTextOnHero,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = strings.periodicNotesLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = el.notes.ifBlank { strings.periodicNoNotes },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val matchingNumbers = remember(filtered) { filtered.map { it.atomicNumber }.toSet() }
        val isFiltering = query.isNotBlank() || selectedCategory != allLabel

        val lanthanides = remember(elements) {
            elements.filter { it.atomicNumber in 58..71 }.sortedBy { it.atomicNumber }
        }
        val actinides = remember(elements) {
            elements.filter { it.atomicNumber in 90..103 }.sortedBy { it.atomicNumber }
        }
        val customElements = remember(elements) {
            elements.filter { it.atomicNumber > 118 }.sortedBy { it.atomicNumber }
        }
        val mainGridLookup = remember(elements) {
            elements
                .filter { it.atomicNumber in 1..118 && it.atomicNumber !in 58..71 && it.atomicNumber !in 90..103 }
                .associateBy { it.periodNum to it.groupNum }
        }

        val cellWidth = 56.dp
        val cellHeight = 60.dp
        val cellGap = 4.dp
        val boardBg = Color(0xFF1D1F25)
        val boardBorder = Color(0xFF343844)
        val boardInk = Color(0xFFA6AEBF)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Swipe,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = strings.periodicScrollHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("periodic_table_board"),
            shape = RoundedCornerShape(18.dp),
            color = boardBg,
            border = BorderStroke(1.dp, boardBorder),
        ) {
            Column(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(cellGap),
            ) {
                for (period in 1..7) {
                    Row(horizontalArrangement = Arrangement.spacedBy(cellGap)) {
                        for (group in 1..18) {
                            val el = mainGridLookup[period to group]
                            if (el == null) {
                                Spacer(modifier = Modifier.size(width = cellWidth, height = cellHeight))
                            } else {
                                PeriodicElementTile(
                                    element = el,
                                    language = language,
                                    isSelected = el.atomicNumber == selectedAtomicNumber,
                                    isDimmed = isFiltering && el.atomicNumber !in matchingNumbers,
                                    cellWidth = cellWidth,
                                    cellHeight = cellHeight,
                                    onClick = {
                                        selectedAtomicNumber =
                                            if (selectedAtomicNumber == el.atomicNumber) null else el.atomicNumber
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Lanthanide Series (58 Ce - 71 Lu aligned under columns 4..17)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(cellGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(width = cellWidth * 3 + cellGap * 2, height = cellHeight),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = strings.periodicLanthanideLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = boardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    lanthanides.forEach { el ->
                        PeriodicElementTile(
                            element = el,
                            language = language,
                            isSelected = el.atomicNumber == selectedAtomicNumber,
                            isDimmed = isFiltering && el.atomicNumber !in matchingNumbers,
                            cellWidth = cellWidth,
                            cellHeight = cellHeight,
                            onClick = {
                                selectedAtomicNumber =
                                    if (selectedAtomicNumber == el.atomicNumber) null else el.atomicNumber
                            },
                        )
                    }
                }

                // Actinide Series (90 Th - 103 Lr aligned under columns 4..17)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(cellGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.size(width = cellWidth * 3 + cellGap * 2, height = cellHeight),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = strings.periodicActinideLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = boardInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    actinides.forEach { el ->
                        PeriodicElementTile(
                            element = el,
                            language = language,
                            isSelected = el.atomicNumber == selectedAtomicNumber,
                            isDimmed = isFiltering && el.atomicNumber !in matchingNumbers,
                            cellWidth = cellWidth,
                            cellHeight = cellHeight,
                            onClick = {
                                selectedAtomicNumber =
                                    if (selectedAtomicNumber == el.atomicNumber) null else el.atomicNumber
                            },
                        )
                    }
                }

                if (customElements.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(cellGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(width = cellWidth * 3 + cellGap * 2, height = cellHeight),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = strings.periodicCustomRowLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = boardInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(end = 8.dp),
                            )
                        }
                        customElements.forEach { el ->
                            PeriodicElementTile(
                                element = el,
                                language = language,
                                isSelected = el.atomicNumber == selectedAtomicNumber,
                                isDimmed = isFiltering && el.atomicNumber !in matchingNumbers,
                                cellWidth = cellWidth,
                                cellHeight = cellHeight,
                                onClick = {
                                    selectedAtomicNumber =
                                        if (selectedAtomicNumber == el.atomicNumber) null else el.atomicNumber
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showElementDialog) {
        val editing = editingElement
        val nextSuggestedNumber = remember(elements) { (elements.maxOfOrNull { it.atomicNumber } ?: 118) + 1 }
        val categoryChoices = remember(elements) {
            (elements.map { it.category } + listOf(
                "Nonlogam", "Gas Mulia", "Logam Alkali", "Alkali Tanah",
                "Metaloid", "Halogen", "Logam", "Logam Transisi", "Aktinida"
            )).distinct().sorted()
        }

        var numberText by remember(editing) { mutableStateOf((editing?.atomicNumber ?: nextSuggestedNumber).toString()) }
        var symbolText by remember(editing) { mutableStateOf(editing?.symbol ?: "") }
        var nameText by remember(editing) {
            mutableStateOf(
                if (editing == null) ""
                else if (language == AppLanguage.EN) editing.nameEn else editing.nameId
            )
        }
        var massText by remember(editing) { mutableStateOf(editing?.atomicMass ?: "") }
        var category by remember(editing) { mutableStateOf(editing?.category ?: categoryChoices.first()) }
        var groupText by remember(editing) { mutableStateOf((editing?.groupNum ?: 1).toString()) }
        var periodText by remember(editing) { mutableStateOf((editing?.periodNum ?: 1).toString()) }
        var notesText by remember(editing) { mutableStateOf(editing?.notes ?: "") }

        val parsedNumber = numberText.toIntOrNull()
        val canSave = parsedNumber != null && parsedNumber > 0 && symbolText.isNotBlank() && nameText.isNotBlank()

        AlertDialog(
            onDismissRequest = { showElementDialog = false },
            title = {
                Text(if (editing == null) strings.periodicAddDialogTitle else strings.periodicEditDialogTitle)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = numberText,
                            onValueChange = { if (editing == null) numberText = it.filter { c -> c.isDigit() } },
                            readOnly = editing != null,
                            label = { Text(strings.periodicNumberLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = symbolText,
                            onValueChange = { symbolText = it.take(4) },
                            label = { Text(strings.periodicSymbolLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text(strings.periodicNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = massText,
                        onValueChange = { massText = it },
                        label = { Text(strings.periodicAtomicMass) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ClassifyComboBox(
                        label = strings.periodicCategoryLabel,
                        selectedItem = category,
                        items = categoryChoices,
                        itemLabel = { it },
                        onSelect = { category = it },
                        testTag = "periodic_edit_category_combo",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = groupText,
                            onValueChange = { groupText = it.filter { c -> c.isDigit() } },
                            label = { Text(strings.periodicGroupLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = periodText,
                            onValueChange = { periodText = it.filter { c -> c.isDigit() } },
                            label = { Text(strings.periodicPeriodLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(strings.periodicNotesLabel) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = canSave,
                    onClick = {
                        val validNumber = parsedNumber ?: return@Button
                        val cleanName = nameText.trim()
                        val updated = PeriodicElementEntity(
                            atomicNumber = validNumber,
                            symbol = symbolText.trim(),
                            nameId = if (editing != null && language == AppLanguage.EN) editing.nameId else cleanName,
                            nameEn = if (editing != null && language == AppLanguage.ID) editing.nameEn else cleanName,
                            atomicMass = massText.trim().ifBlank { "-" },
                            category = category,
                            groupNum = (groupText.toIntOrNull() ?: 1).coerceIn(1, 18),
                            periodNum = (periodText.toIntOrNull() ?: 1).coerceIn(1, 7),
                            notes = notesText.trim(),
                            isCustom = editing?.isCustom ?: true,
                        )
                        onSaveElement(updated)
                        selectedAtomicNumber = updated.atomicNumber
                        showElementDialog = false
                        editingElement = null
                    },
                    shape = RoundedCornerShape(9999.dp),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showElementDialog = false
                        editingElement = null
                    },
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun PeriodicElementTile(
    element: PeriodicElementEntity,
    language: AppLanguage,
    isSelected: Boolean,
    isDimmed: Boolean,
    cellWidth: Dp,
    cellHeight: Dp,
    onClick: () -> Unit,
) {
    val (tileBg, tileBorder) = periodicCellColors(element.category)
    val ink = Color(0xFFF3F5FA)
    val localizedName = if (language == AppLanguage.EN) element.nameEn else element.nameId

    Surface(
        modifier = Modifier
            .size(width = cellWidth, height = cellHeight)
            .alpha(if (isDimmed) 0.22f else 1f)
            .clip(RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .testTag("periodic_cell_${element.atomicNumber}"),
        shape = RoundedCornerShape(7.dp),
        color = tileBg,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFFF6E28A) else tileBorder,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            Text(
                text = element.atomicNumber.toString(),
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Medium,
                color = ink.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.TopStart),
            )
            Text(
                text = element.symbol,
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ink,
                modifier = Modifier.align(Alignment.Center),
            )
            Text(
                text = localizedName,
                fontSize = 8.sp,
                lineHeight = 9.sp,
                color = ink.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
            )
        }
    }
}

private fun periodicCellColors(category: String): Pair<Color, Color> = when (category) {
    "Logam Alkali" -> Color(0xFF1E5D64) to Color(0xFF3E8C94)
    "Alkali Tanah" -> Color(0xFF5D3440) to Color(0xFF915666)
    "Logam Transisi" -> Color(0xFF42436B) to Color(0xFF6B6DA3)
    "Logam" -> Color(0xFF285549) to Color(0xFF498776)
    "Metaloid" -> Color(0xFF5C4B1F) to Color(0xFF947B3A)
    "Nonlogam", "Halogen" -> Color(0xFF284B78) to Color(0xFF4D7BB5)
    "Gas Mulia" -> Color(0xFF613B47) to Color(0xFF946172)
    "Lantanida" -> Color(0xFF0E5C82) to Color(0xFF2C8AB8)
    "Aktinida" -> Color(0xFF6B4729) to Color(0xFFA07047)
    else -> Color(0xFF383F4B) to Color(0xFF646E80)
}

