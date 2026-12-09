package com.example.ui.components

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ClassifyTheme
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

val CircleRevealExpandEase = CubicBezierEasing(0.18f, 0.90f, 0.22f, 1.0f)
val CircleRevealCollapseEase = CubicBezierEasing(0.24f, 0.86f, 0.30f, 1.0f)

const val CIRCLE_REVEAL_EXPAND_MS = 660
const val CIRCLE_REVEAL_COLLAPSE_MS = 580

private class CircularPortalShape(
    private val progress: Float,
    private val originNormalized: Offset,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (progress >= 0.999f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        val cx = size.width * originNormalized.x
        val cy = size.height * originNormalized.y
        val maxRadius = maxOf(
            hypot(cx, cy),
            hypot(size.width - cx, cy),
            hypot(cx, size.height - cy),
            hypot(size.width - cx, size.height - cy),
        )
        val radius = (maxRadius * progress.coerceIn(0f, 1f)).coerceAtLeast(1f)
        val path = Path().apply {
            addOval(
                Rect(
                    left = cx - radius,
                    top = cy - radius,
                    right = cx + radius,
                    bottom = cy + radius,
                ),
            )
        }
        return Outline.Generic(path)
    }
}

@Composable
fun CircleRevealStageContainer(
    stageOrdinal: Int,
    currentOrdinal: Int,
    targetOrdinal: Int,
    itemTransition: Transition<EnterExitState>,
    originNormalized: Offset,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = ClassifyTheme.tokens
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val scrimColor = MaterialTheme.colorScheme.scrim

    val isTopPortal = when {
        currentOrdinal == targetOrdinal -> true
        targetOrdinal > currentOrdinal -> stageOrdinal == targetOrdinal
        else -> stageOrdinal == currentOrdinal
    }

    val circleProgress by itemTransition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(durationMillis = CIRCLE_REVEAL_EXPAND_MS, easing = CircleRevealExpandEase)
            } else {
                tween(durationMillis = CIRCLE_REVEAL_COLLAPSE_MS, easing = CircleRevealCollapseEase)
            }
        },
        label = "circlePortalProgress",
    ) { state ->
        if (!isTopPortal || state == EnterExitState.Visible) 1f else 0f
    }

    val underlayScale by itemTransition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(durationMillis = CIRCLE_REVEAL_COLLAPSE_MS, easing = CircleRevealCollapseEase)
            } else {
                tween(durationMillis = CIRCLE_REVEAL_EXPAND_MS, easing = CircleRevealExpandEase)
            }
        },
        label = "circleUnderlayScale",
    ) { state ->
        if (isTopPortal || state == EnterExitState.Visible) 1f else 0.93f
    }

    val underlayDimAlpha by itemTransition.animateFloat(
        transitionSpec = {
            if (targetState == EnterExitState.Visible) {
                tween(durationMillis = CIRCLE_REVEAL_COLLAPSE_MS, easing = CircleRevealCollapseEase)
            } else {
                tween(durationMillis = CIRCLE_REVEAL_EXPAND_MS, easing = CircleRevealExpandEase)
            }
        },
        label = "circleUnderlayDim",
    ) { state ->
        if (isTopPortal || state == EnterExitState.Visible) 0f else 0.16f
    }

    val haloColor = tokens.pastelCardA
    val isPortalActive = isTopPortal && circleProgress in 0.012f..0.988f

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                drawContent()
                if (isPortalActive) {
                    val cx = size.width * originNormalized.x
                    val cy = size.height * originNormalized.y
                    val maxRadius = maxOf(
                        hypot(cx, cy),
                        hypot(size.width - cx, cy),
                        hypot(cx, size.height - cy),
                        hypot(size.width - cx, size.height - cy),
                    )
                    val radius = (maxRadius * circleProgress).coerceAtLeast(1f)
                    val waveAlpha = sin(circleProgress * PI.toFloat()).coerceIn(0f, 1f)

                    drawCircle(
                        color = haloColor.copy(alpha = 0.44f * waveAlpha),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 24.dp.toPx()),
                    )
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.68f * waveAlpha),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.5.dp.toPx()),
                    )
                    drawCircle(
                        color = onPrimaryColor.copy(alpha = 0.48f * waveAlpha),
                        radius = (radius - 2.dp.toPx()).coerceAtLeast(1f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isTopPortal && circleProgress < 0.999f) {
                        Modifier.clip(CircularPortalShape(circleProgress, originNormalized))
                    } else {
                        Modifier
                    },
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = if (isTopPortal) {
                            if (circleProgress < 0.999f) 0.96f + 0.04f * circleProgress else 1f
                        } else {
                            underlayScale
                        }
                        scaleX = s
                        scaleY = s
                    },
            ) {
                content()
                if (!isTopPortal && underlayDimAlpha > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(scrimColor.copy(alpha = underlayDimAlpha)),
                    )
                }
            }
        }
    }
}
