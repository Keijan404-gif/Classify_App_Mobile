package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.FeedbackBannerState
import com.example.ui.MainTab
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme

val ClassifyEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

fun classifySubTabTransition(forward: Boolean): ContentTransform {
    return (slideInHorizontally(animationSpec = tween(300, easing = ClassifyEase)) { fullWidth ->
        if (forward) (fullWidth * 0.16f).toInt() else -(fullWidth * 0.16f).toInt()
    } + fadeIn(tween(260, easing = ClassifyEase))) togetherWith
        (slideOutHorizontally(animationSpec = tween(220, easing = ClassifyEase)) { fullWidth ->
            if (forward) -(fullWidth * 0.12f).toInt() else (fullWidth * 0.12f).toInt()
        } + fadeOut(tween(180, easing = ClassifyEase)))
}

enum class PastelTone {
    PRIMARY_PASTEL,
    SECONDARY_PASTEL,
}

/**
 * Custom vector-drawn Classify Open Book Logo adapting seamlessly to all 4 themes.
 */
@Composable
fun ClassifyBookLogo(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    badgeMode: Boolean = true,
) {
    val tokens = ClassifyTheme.tokens
    val primary = MaterialTheme.colorScheme.primary
    val container = if (badgeMode) tokens.cardSurface else Color.Transparent
    val leftPage = tokens.pastelCardA
    val rightPage = tokens.pastelCardB

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.28f),
        color = container,
        border = if (badgeMode) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.18f),
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val strokeW = (w * 0.08f).coerceAtLeast(2.dp.toPx())

            // Left book page fill
            val leftPath = Path().apply {
                moveTo(cx, h * 0.22f)
                quadraticTo(cx * 0.55f, h * 0.12f, w * 0.08f, h * 0.20f)
                lineTo(w * 0.08f, h * 0.80f)
                quadraticTo(cx * 0.55f, h * 0.72f, cx, h * 0.84f)
                close()
            }
            drawPath(path = leftPath, color = leftPage)
            drawPath(
                path = leftPath,
                color = primary,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Right book page fill
            val rightPath = Path().apply {
                moveTo(cx, h * 0.22f)
                quadraticTo(w - cx * 0.55f, h * 0.12f, w * 0.92f, h * 0.20f)
                lineTo(w * 0.92f, h * 0.80f)
                quadraticTo(w - cx * 0.55f, h * 0.72f, cx, h * 0.84f)
                close()
            }
            drawPath(path = rightPath, color = rightPage)
            drawPath(
                path = rightPath,
                color = primary,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            // Bookmark ribbon accent at center top
            val ribbonPath = Path().apply {
                moveTo(cx - w * 0.07f, h * 0.16f)
                lineTo(cx + w * 0.07f, h * 0.16f)
                lineTo(cx + w * 0.07f, h * 0.44f)
                lineTo(cx, h * 0.36f)
                lineTo(cx - w * 0.07f, h * 0.44f)
                close()
            }
            drawPath(path = ribbonPath, color = primary)

            // Page lines on left and right
            val lineStroke = (strokeW * 0.7f).coerceAtLeast(1.5.dp.toPx())
            drawLine(
                color = primary.copy(alpha = 0.65f),
                start = Offset(w * 0.20f, h * 0.40f),
                end = Offset(cx - w * 0.10f, h * 0.38f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = primary.copy(alpha = 0.65f),
                start = Offset(w * 0.20f, h * 0.56f),
                end = Offset(cx - w * 0.10f, h * 0.54f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = primary.copy(alpha = 0.65f),
                start = Offset(cx + w * 0.10f, h * 0.54f),
                end = Offset(w * 0.80f, h * 0.56f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Theme-aware Material 3 Combo Box component for selecting structured options.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ClassifyComboBox(
    label: String,
    selectedItem: T,
    items: List<T>,
    itemLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String = "classify_combobox",
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = itemLabel(selectedItem),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = if (leadingIcon != null) {
                { Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            } else {
                null
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                DropdownMenuItem(
                    text = {
                        Text(
                            text = itemLabel(item),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun StudentCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "cardPressScale",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick,
                        )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content,
        )
    }
}

/**
 * Signature Classify pastel card with subtle smooth gradient and line-art book motif.
 */
@Composable
fun ClassifyPastelCard(
    tone: PastelTone,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = ClassifyTheme.tokens
    val brush: Brush = when (tone) {
        PastelTone.PRIMARY_PASTEL -> Brush.linearGradient(
            listOf(
                tokens.pastelCardA.copy(alpha = 0.86f),
                tokens.pastelCardB.copy(alpha = 0.45f),
            ),
        )
        PastelTone.SECONDARY_PASTEL -> Brush.linearGradient(
            listOf(
                tokens.pastelCardB,
                tokens.pastelCardA.copy(alpha = 0.35f),
            ),
        )
    }
    val motifColor = when (tone) {
        PastelTone.PRIMARY_PASTEL -> tokens.pastelMotifA
        PastelTone.SECONDARY_PASTEL -> tokens.pastelMotifB
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "pastelPressScale",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick,
                        )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = Stroke(width = 2.dp.toPx())
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = motifColor,
                    topLeft = Offset(w - 110.dp.toPx(), h - 78.dp.toPx()),
                    size = Size(52.dp.toPx(), 64.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = stroke,
                )
                drawRoundRect(
                    color = motifColor,
                    topLeft = Offset(w - 58.dp.toPx(), h - 78.dp.toPx()),
                    size = Size(52.dp.toPx(), 64.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = stroke,
                )
                drawCircle(
                    color = motifColor,
                    radius = 44.dp.toPx(),
                    center = Offset(w - 20.dp.toPx(), 16.dp.toPx()),
                    style = stroke,
                )
            }
            Column(
                modifier = Modifier.padding(18.dp),
                content = content,
            )
        }
    }
}

@Composable
fun pastelCardTitleColor(): Color = ClassifyTheme.tokens.heroText

@Composable
fun pastelCardSubtitleColor(): Color = ClassifyTheme.tokens.heroSubText

@Composable
fun CircularIconBadge(
    icon: ImageVector,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    size: Dp = 42.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    icon: ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(9999.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    badgeCount: Int = 0,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun ClassifyRefreshButton(
    isRefreshing: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val strings = ClassifyStrings.current
    val rotationAngle = if (isRefreshing) {
        val transition = rememberInfiniteTransition(label = "refreshButtonSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refreshSpinAngle",
        )
        angle
    } else {
        0f
    }

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = !isRefreshing, onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = if (isRefreshing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRefreshing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = strings.refreshContentDesc,
                tint = if (isRefreshing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = rotationAngle },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassifyPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        content = content,
    )
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onActionClick != null) {
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(onClick = onActionClick),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
fun SegmentedPillBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    testTagPrefix: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                val pillBg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(220, easing = ClassifyEase),
                    label = "segBg",
                )
                val pillText by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(220, easing = ClassifyEase),
                    label = "segText",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9999.dp))
                        .background(pillBg)
                        .clickable { onSelect(idx) }
                        .padding(vertical = 10.dp, horizontal = 4.dp)
                        .testTag("${testTagPrefix}_$idx"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = pillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    accentSoft: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StudentCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircularIconBadge(
                icon = icon,
                tint = accentColor,
                containerColor = accentSoft,
                size = 38.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Floating Pill Bottom Navigation Bar integrated tightly with the active Classify theme.
 */
@Composable
fun ClassifyFloatingNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(9999.dp),
                    ambientColor = tokens.shadowTint,
                    spotColor = tokens.shadowTint,
                ),
            shape = RoundedCornerShape(9999.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val label = tab.localizedLabel(strings)
                    val (selectedIcon, unselectedIcon) = when (tab) {
                        MainTab.DASHBOARD -> Icons.Rounded.Home to Icons.Outlined.Home
                        MainTab.ACADEMIC -> Icons.Rounded.School to Icons.Outlined.School
                        MainTab.ANNOUNCEMENTS -> Icons.Rounded.Notifications to Icons.Outlined.Notifications
                        MainTab.TASKS -> Icons.AutoMirrored.Rounded.Assignment to Icons.AutoMirrored.Outlined.Assignment
                        MainTab.STUDY -> Icons.AutoMirrored.Rounded.MenuBook to Icons.AutoMirrored.Outlined.MenuBook
                        MainTab.FINANCE -> Icons.Rounded.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet
                    }
                    val itemBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = tween(240, easing = ClassifyEase),
                        label = "navPillBg",
                    )
                    val itemContentColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(240, easing = ClassifyEase),
                        label = "navPillContent",
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1f else 0.96f,
                        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                        label = "navPillScale",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .scale(scale)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(itemBg)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("bottom_nav_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = label,
                                tint = itemContentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = itemContentColor,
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

@Composable
fun TabSkeletonScreen(
    tab: MainTab,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "skeletonShimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlightColor = MaterialTheme.colorScheme.surface
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shift - 320f, 0f),
        end = Offset(shift, 320f),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClassifyTheme.tokens.pageBackgroundBrush),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(brush = shimmerBrush, width = 200.dp, height = 34.dp, radius = 10.dp)
                    SkeletonBlock(brush = shimmerBrush, width = 165.dp, height = 16.dp, radius = 8.dp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(brush = shimmerBrush, width = 44.dp, height = 44.dp, radius = 22.dp)
                    if (tab == MainTab.DASHBOARD) {
                        SkeletonBlock(brush = shimmerBrush, width = 44.dp, height = 44.dp, radius = 22.dp)
                    }
                }
            }
            SkeletonBlock(brush = shimmerBrush, height = 44.dp, radius = 22.dp, fillMaxWidth = true)
            SkeletonBlock(
                brush = shimmerBrush,
                height = if (tab == MainTab.STUDY) 210.dp else 156.dp,
                radius = 24.dp,
                fillMaxWidth = true,
            )
            if (tab == MainTab.DASHBOARD) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBlock(brush = shimmerBrush, height = 92.dp, radius = 24.dp, modifier = Modifier.weight(1f))
                    SkeletonBlock(brush = shimmerBrush, height = 92.dp, radius = 24.dp, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBlock(brush = shimmerBrush, height = 92.dp, radius = 24.dp, modifier = Modifier.weight(1f))
                    SkeletonBlock(brush = shimmerBrush, height = 92.dp, radius = 24.dp, modifier = Modifier.weight(1f))
                }
            }
            repeat(3) {
                SkeletonBlock(brush = shimmerBrush, height = 92.dp, radius = 24.dp, fillMaxWidth = true)
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    brush: Brush,
    height: Dp,
    radius: Dp,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    fillMaxWidth: Boolean = false,
) {
    val sizedModifier = when {
        width != null -> modifier.width(width).height(height)
        fillMaxWidth -> modifier.fillMaxWidth().height(height)
        else -> modifier.height(height)
    }
    Box(
        modifier = sizedModifier
            .clip(RoundedCornerShape(radius))
            .background(brush),
    )
}

@Composable
fun ClassifyFeedbackBanner(
    banner: FeedbackBannerState?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ClassifyTheme.tokens
    val strings = ClassifyStrings.current
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(animationSpec = tween(260, easing = ClassifyEase)) { -it } +
            fadeIn(tween(220, easing = ClassifyEase)),
        exit = slideOutVertically(animationSpec = tween(220, easing = ClassifyEase)) { -it } +
            fadeOut(tween(180, easing = ClassifyEase)),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        if (banner != null) {
            val containerBg = if (banner.isError) tokens.dangerBg else tokens.successBg
            val ink = if (banner.isError) tokens.dangerInk else tokens.successInk
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = tokens.shadowTint,
                            spotColor = tokens.shadowTint,
                        )
                        .testTag("classify_feedback_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = containerBg,
                    border = BorderStroke(1.dp, ink.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (banner.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = ink,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = banner.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ink,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("feedback_banner_close"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.close,
                                tint = ink,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

