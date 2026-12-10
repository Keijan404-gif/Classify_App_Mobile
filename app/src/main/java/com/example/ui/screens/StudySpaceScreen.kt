package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DateUtils
import com.example.data.EBookEntity
import com.example.data.FlashcardEntity
import com.example.data.PeriodicElementEntity
import com.example.data.StickyNoteEntity
import com.example.data.StickyNoteTone
import com.example.data.StudentLearningMaterial
import com.example.ui.PomodoroMode
import com.example.ui.StudentUiState
import com.example.ui.components.ClassifyComboBox
import com.example.ui.components.ClassifyEase
import com.example.ui.components.ClassifyPastelCard
import com.example.ui.components.ClassifyPullToRefreshBox
import com.example.ui.components.ClassifyRefreshButton
import com.example.ui.components.PastelTone
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.components.classifySubTabTransition
import com.example.ui.components.pastelCardSubtitleColor
import com.example.ui.components.pastelCardTitleColor
import com.example.ui.theme.AppStrings
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.ClassifyThemeTokens
import com.example.ui.theme.MonoCodeStyle
import java.util.Locale

@Composable
fun StudySpaceScreen(
    uiState: StudentUiState,
    onSelectPomodoroMode: (PomodoroMode) -> Unit,
    onTogglePomodoroRun: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSaveEBook: (EBookEntity) -> Unit,
    onDeleteEBook: (Long) -> Unit,
    onOpenTeacherMaterial: (StudentLearningMaterial) -> Unit,
    onSaveNote: (String, String, String, String?) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onSaveStickyNote: (Long?, String, String, StickyNoteTone) -> Unit,
    onMoveStickyNote: (Long, Boolean) -> Unit,
    onDeleteStickyNote: (Long) -> Unit,
    onSaveFlashcard: (String, String, String) -> Unit,
    onSetFlashcardMastered: (FlashcardEntity, Boolean) -> Unit,
    onDeleteFlashcard: (Long) -> Unit,
    onLookupDictionary: (String) -> Unit,
    onSavePeriodicElement: (PeriodicElementEntity) -> Unit,
    onResetPeriodicTable: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language

    // 0: Focus, 1: E-Books, 2: Notes, 3: Sticky Notes, 4: Flashcards, 5: Tools
    var subTab by remember { mutableIntStateOf(0) }
    var readingBook by remember { mutableStateOf<EBookEntity?>(null) }
    var showAddBookDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var showStickyDialog by remember { mutableStateOf(false) }
    var editingStickyNote by remember { mutableStateOf<StickyNoteEntity?>(null) }
    var flippedCardIds by remember { mutableStateOf(setOf<Long>()) }

    val subTabs = listOf(
        strings.studyTabFocus,
        strings.studyTabEbooks,
        strings.studyTabNotes,
        strings.studyTabSticky,
        strings.studyTabFlashcards,
        strings.studyTabTools,
    )

    val subjectOptions = remember(uiState.knownSubjects, strings.generalSubject) {
        (uiState.knownSubjects + listOf(strings.generalSubject, "Matematika Wajib", "Fisika", "Kimia", "Biologi", "Bahasa Inggris")).distinct()
    }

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
                        text = strings.studyTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    ClassifyRefreshButton(
                        isRefreshing = uiState.isRefreshing,
                        onClick = onRefresh,
                        testTag = "study_refresh_btn",
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        itemsIndexed(subTabs) { idx, label ->
                            val selected = idx == subTab
                            val pillBg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = tween(220, easing = ClassifyEase),
                                label = "studyTabBg",
                            )
                            val pillText by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(220, easing = ClassifyEase),
                                label = "studyTabText",
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(pillBg)
                                    .clickable { subTab = idx }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("study_subtab_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = pillText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = subTab,
                transitionSpec = { classifySubTabTransition(targetState >= initialState) },
                modifier = Modifier.weight(1f),
                label = "studySubTabTransition",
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
                    item(key = "pomodoro_card") {
                        val mins = uiState.pomodoro.remainingSeconds / 60
                        val secs = uiState.pomodoro.remainingSeconds % 60
                        val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
                        val heroInk = pastelCardTitleColor()
                        val heroSub = pastelCardSubtitleColor()

                        ClassifyPastelCard(tone = PastelTone.SECONDARY_PASTEL) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = strings.pomodoroBadge,
                                    containerColor = tokens.chipOnHero,
                                    contentColor = tokens.chipTextOnHero,
                                )
                                Text(
                                    text = strings.pomodoroSessionsDone(uiState.pomodoro.completedSessions),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = heroSub,
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PomodoroMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = uiState.pomodoro.mode == mode,
                                        onClick = { onSelectPomodoroMode(mode) },
                                        label = { Text(mode.localizedLabel(strings)) },
                                        shape = RoundedCornerShape(9999.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = formatted,
                                style = MaterialTheme.typography.displaySmall.merge(
                                    MonoCodeStyle.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize)
                                ),
                                fontWeight = FontWeight.Bold,
                                color = heroInk,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = onTogglePomodoroRun,
                                    shape = RoundedCornerShape(9999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pomodoro_toggle_btn"),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.pomodoro.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (uiState.pomodoro.isRunning) strings.pomodoroPause else strings.pomodoroStart,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onResetPomodoro,
                                    shape = RoundedCornerShape(9999.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = heroInk),
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = strings.reset)
                                }
                            }
                        }
                    }

                    item {
                        StudentCard {
                            Text(strings.pomodoroTipTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.pomodoroTipBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                1 -> {
                    item(key = "teacher_materials_header") {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.EN) "Materials from your teachers" else "Materi dari guru",
                        )
                    }
                    if (uiState.teacherMaterials.isEmpty()) {
                        item(key = "teacher_materials_empty") {
                            StudentCard {
                                Text(
                                    text = if (lang == AppLanguage.EN) "No class materials have been shared yet." else "Belum ada materi kelas yang dibagikan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    items(uiState.teacherMaterials, key = { "teacher_material_${it.id}" }) { material ->
                        StudentCard {
                            Text(material.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = listOf(material.subject, material.className).filter(String::isNotBlank).joinToString(" • "),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (material.summary.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(material.summary, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = material.originalFileName.ifBlank { material.kind.uppercase(Locale.ROOT) },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { onOpenTeacherMaterial(material) }) {
                                Text(if (lang == AppLanguage.EN) "Open file" else "Buka file")
                            }
                        }
                    }
                    item {
                        SectionHeaderRow(
                            title = strings.ebookShelfHeader(uiState.ebooks.size),
                            actionLabel = strings.addEbookBtn,
                            onActionClick = { showAddBookDialog = true },
                        )
                    }
                    items(uiState.ebooks, key = { "book_${it.id}" }) { book ->
                        val ratio = if (book.totalPages > 0) (book.currentPage.toFloat() / book.totalPages.toFloat()).coerceIn(0f, 1f) else 0f
                        StudentCard(onClick = { readingBook = book }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${book.subject} • ${book.author}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onDeleteEBook(book.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteBookDesc, tint = tokens.dangerInk)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }
                    }
                }

                2 -> {
                    item {
                        SectionHeaderRow(
                            title = strings.notesHeader,
                            actionLabel = strings.addNoteBtn,
                            onActionClick = { showAddNoteDialog = true },
                        )
                    }
                    items(uiState.notes, key = { "note_${it.id}" }) { note ->
                        StudentCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(
                                        text = "${note.subject} • ${DateUtils.formatDisplayDate(note.createdDateKey, lang)}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.deleteNoteDesc, tint = tokens.dangerInk)
                                }
                            }
                            if (note.content.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(note.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!note.photoUri.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AsyncImage(
                                    model = note.photoUri,
                                    contentDescription = note.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                    }
                }

                3 -> {
                    // Persistent Sticky Notes (Create, Edit, Move/Reorder, Delete)
                    item(key = "sticky_header") {
                        SectionHeaderRow(
                            title = strings.stickyHeader(uiState.stickyNotes.size),
                            actionLabel = strings.stickyAddBtn,
                            onActionClick = {
                                editingStickyNote = null
                                showStickyDialog = true
                            },
                        )
                    }
                    if (uiState.stickyNotes.isEmpty()) {
                        item(key = "sticky_empty") {
                            StudentCard {
                                Text(strings.stickyEmptyTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(strings.stickyEmptyDesc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        itemsIndexed(uiState.stickyNotes, key = { _, n -> "sticky_${n.id}" }) { idx, note ->
                            val tone = StickyNoteTone.fromName(note.colorTone)
                            val cardBg = when (tone) {
                                StickyNoteTone.LAVENDER -> tokens.stickyLavender
                                StickyNoteTone.MINT -> tokens.stickyMint
                                StickyNoteTone.BUTTER -> tokens.stickyButter
                                StickyNoteTone.PEACH -> tokens.stickyPeach
                            }
                            val toneLabel = when (tone) {
                                StickyNoteTone.LAVENDER -> strings.stickyColorLavender
                                StickyNoteTone.MINT -> strings.stickyColorMint
                                StickyNoteTone.BUTTER -> strings.stickyColorButter
                                StickyNoteTone.PEACH -> strings.stickyColorPeach
                            }
                            StudentCard(containerColor = cardBg) {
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
                                            imageVector = Icons.AutoMirrored.Outlined.StickyNote2,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.heroText,
                                        )
                                    }
                                    StatusPill(
                                        text = toneLabel,
                                        containerColor = tokens.chipOnHero,
                                        contentColor = tokens.chipTextOnHero,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.heroSubText,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = DateUtils.formatDisplayDate(note.updatedAtKey, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.heroSubText,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(
                                            onClick = { onMoveStickyNote(note.id, true) },
                                            enabled = idx > 0,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ArrowUpward,
                                                contentDescription = strings.stickyMoveUp,
                                                tint = if (idx > 0) tokens.heroText else tokens.heroSubText.copy(alpha = 0.35f),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onMoveStickyNote(note.id, false) },
                                            enabled = idx < uiState.stickyNotes.lastIndex,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ArrowDownward,
                                                contentDescription = strings.stickyMoveDown,
                                                tint = if (idx < uiState.stickyNotes.lastIndex) tokens.heroText else tokens.heroSubText.copy(alpha = 0.35f),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingStickyNote = note
                                                showStickyDialog = true
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = strings.edit,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(onClick = { onDeleteStickyNote(note.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = strings.delete,
                                                tint = tokens.dangerInk,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        SectionHeaderRow(
                            title = strings.flashcardsHeader(uiState.flashcards.size),
                            actionLabel = strings.addFlashcardBtn,
                            onActionClick = { showAddCardDialog = true },
                        )
                    }
                    items(uiState.flashcards, key = { "card_${it.id}" }) { card ->
                        val isFlipped = card.id in flippedCardIds
                        StudentCard(
                            onClick = {
                                flippedCardIds = if (isFlipped) flippedCardIds - card.id else flippedCardIds + card.id
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = card.subject,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    icon = Icons.Outlined.Style,
                                )
                                StatusPill(
                                    text = if (card.mastered) strings.masteredLabel else strings.reviewLabel,
                                    containerColor = if (card.mastered) tokens.successBg else tokens.warningBg,
                                    contentColor = if (card.mastered) tokens.successInk else tokens.warningInk,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isFlipped) strings.answerLabel else strings.questionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (isFlipped) card.answer else card.question,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.tapToFlip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { onSetFlashcardMastered(card, !card.mastered) }) {
                                        Text(if (card.mastered) strings.repeatBtn else strings.markMasteredBtn)
                                    }
                                    IconButton(onClick = { onDeleteFlashcard(card.id) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.delete,
                                            tint = tokens.dangerInk,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    item(key = "calc_panel") {
                        StudentCalculatorPanel(strings = strings, tokens = tokens)
                    }
                    item(key = "dictionary_api_panel") {
                        DictionaryToolCard(
                            uiState = uiState,
                            strings = strings,
                            tokens = tokens,
                            onLookupDictionary = onLookupDictionary,
                        )
                    }
                    item(key = "periodic_panel") {
                        PeriodicTablePanel(
                            elements = uiState.periodicElements,
                            language = lang,
                            strings = strings,
                            tokens = tokens,
                            onSaveElement = onSavePeriodicElement,
                            onResetTable = onResetPeriodicTable,
                        )
                    }
                }
            }

                    item { Spacer(modifier = Modifier.height(104.dp)) }
                    }
                }
            }
        }
    }

    // E-Book Reader Dialog
    readingBook?.let { book ->
        var pageDraft by remember(book) { mutableIntStateOf(book.currentPage) }
        AlertDialog(
            onDismissRequest = { readingBook = null },
            title = { Text(book.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${book.subject} • ${book.author}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(book.summary, style = MaterialTheme.typography.bodyMedium)
                    Text(strings.ebookPagesRead(pageDraft, book.totalPages), fontWeight = FontWeight.Bold)
                    Slider(
                        value = pageDraft.toFloat(),
                        onValueChange = { pageDraft = it.toInt().coerceIn(1, book.totalPages.coerceAtLeast(1)) },
                        valueRange = 1f..(book.totalPages.coerceAtLeast(1)).toFloat(),
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveEBook(book.copy(currentPage = pageDraft))
                    readingBook = null
                }) { Text(strings.saveProgress) }
            },
            dismissButton = { TextButton(onClick = { readingBook = null }) { Text(strings.close) } },
        )
    }

    // Add E-Book Dialog
    if (showAddBookDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(subjectOptions.firstOrNull() ?: strings.generalSubject) }
        var author by remember { mutableStateOf("") }
        var pages by remember { mutableStateOf("120") }
        var summary by remember { mutableStateOf("") }
        var fileUri by remember { mutableStateOf<String?>(null) }
        val docLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) fileUri = uri.toString()
        }
        AlertDialog(
            onDismissRequest = { showAddBookDialog = false },
            title = { Text(strings.addEbookDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.bookTitleLabel) }, singleLine = true)
                    ClassifyComboBox(
                        label = strings.subjectLabel,
                        selectedItem = subject,
                        items = subjectOptions,
                        itemLabel = { it },
                        onSelect = { subject = it },
                        testTag = "ebook_subject_combo",
                    )
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text(strings.authorLabel) }, singleLine = true)
                    OutlinedTextField(value = pages, onValueChange = { pages = it.filter { c -> c.isDigit() } }, label = { Text(strings.totalPagesLabel) }, singleLine = true)
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text(strings.summaryLabel) }, minLines = 2)
                    OutlinedButton(onClick = { docLauncher.launch(arrayOf("application/pdf")) }) {
                        Text(if (fileUri == null) strings.attachPdfOptional else strings.pdfAttached)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveEBook(
                            EBookEntity(
                                title = title.trim(),
                                subject = subject.ifEmpty { strings.generalSubject },
                                author = author.ifEmpty { strings.studentMode },
                                totalPages = (pages.toIntOrNull() ?: 100).coerceAtLeast(1),
                                currentPage = 1,
                                summary = summary.ifEmpty { strings.emptyNoData },
                                fileUri = fileUri,
                            )
                        )
                        showAddBookDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddBookDialog = false }) { Text(strings.cancel) } },
        )
    }

    // Add Study Note Dialog
    if (showAddNoteDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(subjectOptions.firstOrNull() ?: strings.generalSubject) }
        var content by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<String?>(null) }
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) photoUri = uri.toString()
        }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text(strings.notesDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.noteTitleLabel) }, singleLine = true)
                    ClassifyComboBox(
                        label = strings.subjectLabel,
                        selectedItem = subject,
                        items = subjectOptions,
                        itemLabel = { it },
                        onSelect = { subject = it },
                        testTag = "note_subject_combo",
                    )
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text(strings.noteContentLabel) }, minLines = 3)
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.testTag("pick_whiteboard_photo_btn"),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoUri == null) strings.attachWhiteboardPhoto else strings.changePhoto)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveNote(title, subject, content, photoUri)
                        showAddNoteDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddNoteDialog = false }) { Text(strings.cancel) } },
        )
    }

    // Add / Edit Sticky Note Dialog
    if (showStickyDialog) {
        val editing = editingStickyNote
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var content by remember(editing) { mutableStateOf(editing?.content ?: "") }
        var tone by remember(editing) { mutableStateOf(editing?.let { StickyNoteTone.fromName(it.colorTone) } ?: StickyNoteTone.LAVENDER) }

        AlertDialog(
            onDismissRequest = { showStickyDialog = false },
            title = { Text(if (editing == null) strings.stickyDialogAddTitle else strings.stickyDialogEditTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.stickyTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(strings.stickyContentLabel) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = strings.stickyColorLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StickyNoteTone.entries.forEach { option ->
                            val swatch = when (option) {
                                StickyNoteTone.LAVENDER -> tokens.stickyLavender
                                StickyNoteTone.MINT -> tokens.stickyMint
                                StickyNoteTone.BUTTER -> tokens.stickyButter
                                StickyNoteTone.PEACH -> tokens.stickyPeach
                            }
                            val selected = tone == option
                            Surface(
                                shape = CircleShape,
                                color = swatch,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { tone = option },
                            ) {}
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    onClick = {
                        onSaveStickyNote(editing?.id, title, content, tone)
                        showStickyDialog = false
                        editingStickyNote = null
                    },
                    shape = RoundedCornerShape(9999.dp),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showStickyDialog = false
                    editingStickyNote = null
                }) { Text(strings.cancel) }
            },
        )
    }

    // Add Flashcard Dialog
    if (showAddCardDialog) {
        var subject by remember { mutableStateOf(subjectOptions.firstOrNull() ?: strings.generalSubject) }
        var question by remember { mutableStateOf("") }
        var answer by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCardDialog = false },
            title = { Text(strings.addFlashcardDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClassifyComboBox(
                        label = strings.subjectLabel,
                        selectedItem = subject,
                        items = subjectOptions,
                        itemLabel = { it },
                        onSelect = { subject = it },
                        testTag = "flashcard_subject_combo",
                    )
                    OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text(strings.questionInputLabel) }, minLines = 2)
                    OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text(strings.answerInputLabel) }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (question.isNotBlank() && answer.isNotBlank()) {
                        onSaveFlashcard(subject, question, answer)
                        showAddCardDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddCardDialog = false }) { Text(strings.cancel) } },
        )
    }
}

@Composable
private fun DictionaryToolCard(
    uiState: StudentUiState,
    strings: AppStrings,
    tokens: ClassifyThemeTokens,
    onLookupDictionary: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val dictState = uiState.dictionary

    StudentCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = strings.dictTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.dictSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.dictPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { if (query.isNotBlank() && !dictState.isLoading) onLookupDictionary(query) },
                enabled = query.isNotBlank() && !dictState.isLoading,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.testTag("dictionary_search_btn"),
            ) {
                if (dictState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(Icons.Outlined.Search, contentDescription = strings.dictSearchBtn, modifier = Modifier.size(18.dp))
                }
            }
        }

        dictState.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tokens.dangerBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.dangerInk,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        dictState.result?.let { res ->
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = res.word,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (res.phonetic.isNotBlank()) {
                            StatusPill(
                                text = res.phonetic,
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    res.meanings.forEach { m ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            StatusPill(
                                text = m.partOfSpeech,
                                containerColor = tokens.infoBg,
                                contentColor = tokens.infoInk,
                            )
                            Text(
                                text = m.definition,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            m.example?.takeIf { it.isNotBlank() }?.let { ex ->
                                Text(
                                    text = "\"$ex\"",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (m.synonyms.isNotEmpty()) {
                                Text(
                                    text = strings.dictSynonymsPrefix + m.synonyms.joinToString(", "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
