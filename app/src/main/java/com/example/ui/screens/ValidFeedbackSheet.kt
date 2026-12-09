package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.ui.StudentUiState
import com.example.ui.components.ClassifyComboBox
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentCard
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidFeedbackSheet(
    uiState: StudentUiState,
    onDismiss: () -> Unit,
    onSubmitFeedback: (category: String, rating: Int, message: String, onSuccess: () -> Unit) -> Unit,
    onClearError: () -> Unit,
    onDeleteFeedback: (Long) -> Unit,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val lang = uiState.prefs.language
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val categories = remember(lang) {
        if (lang == AppLanguage.EN) {
            listOf("UI & Design", "Schedule & Class Cash", "Tasks & Groups", "Study Space", "Bug / Suggestion")
        } else {
            listOf("Tampilan & UI", "Jadwal & Uang Kas", "Tugas & Kelompok", "Ruang Belajar", "Bug / Saran")
        }
    }

    var selectedCategory by remember(categories) { mutableStateOf(categories.first()) }
    var rating by remember { mutableIntStateOf(5) }
    var message by remember { mutableStateOf("") }

    val trimmedLength = message.trim().length
    val isMessageValid = trimmedLength >= 10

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.RateReview, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(strings.feedbackTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(strings.feedbackSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close)
                }
            }

            StudentCard {
                Text(
                    text = strings.feedbackRatingLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { star ->
                        val active = star <= rating
                        IconButton(
                            onClick = {
                                rating = star
                                onClearError()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("feedback_star_$star"),
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star",
                                tint = if (active) tokens.warningInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ClassifyComboBox(
                    label = strings.feedbackCategoryLabel,
                    selectedItem = selectedCategory,
                    items = categories,
                    itemLabel = { it },
                    onSelect = {
                        selectedCategory = it
                        onClearError()
                    },
                    testTag = "feedback_category_combo",
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        onClearError()
                    },
                    label = { Text(strings.feedbackMessageLabel) },
                    placeholder = { Text(strings.feedbackMessagePlaceholder) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isMessageValid) tokens.successInk else MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feedback_message_input"),
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (isMessageValid) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = if (isMessageValid) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isMessageValid) strings.feedbackValidationReady else strings.feedbackValidationHint(trimmedLength),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isMessageValid) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "$trimmedLength/10",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isMessageValid) tokens.successInk else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                uiState.feedbackForm.errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.dangerBg,
                        border = BorderStroke(1.dp, tokens.dangerInk.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.dangerInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onSubmitFeedback(selectedCategory, rating, message) {
                            message = ""
                        }
                    },
                    enabled = !uiState.feedbackForm.isSubmitting,
                    shape = RoundedCornerShape(9999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_valid_feedback_btn"),
                ) {
                    if (uiState.feedbackForm.isSubmitting) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.feedbackSubmitBtn, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Text(
                text = strings.feedbackHistoryHeader,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            if (uiState.userFeedback.isEmpty()) {
                StudentCard {
                    Text(
                        text = strings.feedbackEmptyMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                uiState.userFeedback.forEach { fb ->
                    StudentCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    text = strings.feedbackBadgeValidated,
                                    icon = Icons.Outlined.Verified,
                                    containerColor = tokens.successBg,
                                    contentColor = tokens.successInk,
                                )
                                StatusPill(
                                    text = fb.category,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            IconButton(onClick = { onDeleteFeedback(fb.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(fb.rating.coerceIn(1, 5)) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = tokens.warningInk,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fb.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        val classSuffix = fb.studentClass.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                        Text(
                            text = "${fb.authorName}$classSuffix • ${DateUtils.formatFullDate(fb.createdDateKey, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
