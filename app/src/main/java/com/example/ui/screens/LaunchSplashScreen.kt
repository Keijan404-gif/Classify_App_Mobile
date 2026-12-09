package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ClassifyBookLogo
import com.example.ui.components.ClassifyEase
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.InterFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LaunchSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    onLogoCenterInRoot: (Offset) -> Unit = {},
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val density = LocalDensity.current
    val logoCenter = remember { mutableStateOf<Offset?>(null) }

    val progress = remember { Animatable(0.05f) }
    val logoScale = remember { Animatable(0.68f) }
    val logoAlpha = remember { Animatable(0f) }
    val haloReveal = remember { Animatable(0f) }
    val orbReveal = remember { Animatable(0.88f) }
    val subtitleProgress = remember { Animatable(0f) }
    val barAlpha = remember { Animatable(0f) }

    val badgeReveals = remember { List(6) { Animatable(0f) } }
    val brandText = strings.appName
    val letterReveals = remember(brandText) { List(brandText.length) { Animatable(0f) } }

    LaunchedEffect(brandText) {
        // 1. Center icon springs in first (00:00 frame 1)
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(260, easing = ClassifyEase))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
            )
        }
        launch {
            orbReveal.animateTo(1f, animationSpec = tween(700, easing = ClassifyEase))
        }
        launch {
            delay(100L)
            haloReveal.animateTo(1f, animationSpec = tween(520, easing = ClassifyEase))
        }

        // 2. Orbiting study badges bloom sequentially (00:00 -> 00:01)
        badgeReveals.forEachIndexed { index, anim ->
            launch {
                delay(180L + index * 65L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow),
                )
            }
        }

        // 3. Letter-by-letter wave reveal for "Classify" matching the video (00:01)
        letterReveals.forEachIndexed { index, anim ->
            launch {
                delay(480L + index * 55L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
                )
            }
        }

        // 4. Tagline glides in smoothly below title
        launch {
            delay(480L + brandText.length * 55L + 90L)
            subtitleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = ClassifyEase),
            )
        }

        // 5. Bottom pill progress bar fades in early and fills smoothly (00:00 -> 00:02)
        launch {
            delay(120L)
            barAlpha.animateTo(1f, animationSpec = tween(260, easing = ClassifyEase))
        }

        delay(220L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1950, easing = ClassifyEase),
        )
        delay(180L)
        logoCenter.value?.let(onLogoCenterInRoot)
        onFinished()
    }

    val infinite = rememberInfiniteTransition(label = "splashAtmosphere")
    val floatSlow by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatSlow",
    )
    val floatAlt by infinite.animateFloat(
        initialValue = 6f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatAlt",
    )
    val haloPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = ClassifyEase),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloPulse",
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackgroundBrush)
            .testTag("launch_splash_screen"),
    ) {
        val wDp = maxWidth
        val hDp = maxHeight

        // Atmospheric Orbs, Outline Ring & Drifting Dots matching video composition with Classify theme tokens
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orbScale = orbReveal.value

            drawCircle(
                color = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.36f else 0.54f),
                radius = w * 0.42f * orbScale,
                center = Offset(w * 0.80f, h * 0.08f),
            )
            drawCircle(
                color = tokens.dangerBg.copy(alpha = if (tokens.isDark) 0.34f else 0.56f),
                radius = w * 0.14f * orbScale,
                center = Offset(w * 0.05f, h * 0.14f),
            )
            drawCircle(
                color = tokens.warningBg.copy(alpha = if (tokens.isDark) 0.38f else 0.66f),
                radius = w * 0.46f * orbScale,
                center = Offset(w * 0.24f, h * 0.90f),
            )
            drawCircle(
                color = tokens.pastelMotifB,
                radius = w * 0.24f * orbScale,
                center = Offset(w * 0.86f, h * 0.82f),
                style = Stroke(width = 8.dp.toPx()),
            )
            drawCircle(
                color = tokens.dangerInk.copy(alpha = 0.88f * logoAlpha.value),
                radius = 5.dp.toPx(),
                center = Offset(w * 0.37f, h * 0.09f + floatSlow * 1.4f),
            )
            drawCircle(
                color = tokens.warningInk.copy(alpha = 0.92f * logoAlpha.value),
                radius = 10.dp.toPx(),
                center = Offset(w * 0.89f, h * 0.22f + floatAlt * 1.2f),
            )
            drawCircle(
                color = primaryColor.copy(alpha = 0.76f * logoAlpha.value),
                radius = 6.dp.toPx(),
                center = Offset(w * 0.22f, h * 0.81f + floatSlow * 1.3f),
            )
        }

        // 6 Orbiting Floating Study Icon Badges popping sequentially
        SplashFloatingBadge(
            icon = Icons.Rounded.Star,
            tint = tokens.warningInk,
            glowColor = tokens.warningBg,
            rotation = -3f,
            revealProgress = badgeReveals[0].value,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 6.dp, y = hDp * 0.15f)
                .offset { IntOffset(0, floatSlow.roundToInt()) },
        )

        SplashFloatingBadge(
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            tint = primaryColor,
            glowColor = tokens.pastelCardA,
            rotation = -11f,
            revealProgress = badgeReveals[1].value,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = wDp * 0.14f, y = hDp * 0.23f)
                .offset { IntOffset(0, floatAlt.roundToInt()) },
        )

        SplashFloatingBadge(
            icon = Icons.Rounded.Edit,
            tint = tokens.dangerInk,
            glowColor = tokens.dangerBg,
            rotation = 12f,
            revealProgress = badgeReveals[2].value,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -wDp * 0.12f, y = hDp * 0.32f)
                .offset { IntOffset(0, floatSlow.roundToInt()) },
        )

        SplashFloatingBadge(
            icon = Icons.Rounded.Lightbulb,
            tint = tokens.warningInk,
            glowColor = tokens.warningBg,
            rotation = -8f,
            revealProgress = badgeReveals[3].value,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = wDp * 0.11f, y = -hDp * 0.31f)
                .offset { IntOffset(0, floatAlt.roundToInt()) },
        )

        SplashFloatingBadge(
            icon = Icons.Rounded.Calculate,
            tint = tokens.infoInk,
            glowColor = tokens.infoBg,
            rotation = 9f,
            revealProgress = badgeReveals[4].value,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = -wDp * 0.10f, y = -hDp * 0.24f)
                .offset { IntOffset(0, floatSlow.roundToInt()) },
        )

        SplashFloatingBadge(
            icon = Icons.Rounded.Science,
            tint = tokens.dangerInk,
            glowColor = tokens.dangerBg,
            rotation = -9f,
            revealProgress = badgeReveals[5].value,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = wDp * 0.13f, y = -hDp * 0.14f)
                .offset { IntOffset(0, floatAlt.roundToInt()) },
        )

        // Center Hero: Halo Ring + ClassifyBookLogo + Staggered Wave "Classify" + Tagline
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-14).dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value),
            ) {
                Surface(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(haloPulse)
                        .alpha(haloReveal.value),
                    shape = RoundedCornerShape(36.dp),
                    color = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.18f else 0.30f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = primaryColor.copy(alpha = 0.22f),
                    ),
                ) {}

                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            logoCenter.value = coords.boundsInRoot().center
                        }
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = primaryColor.copy(alpha = 0.32f),
                            spotColor = primaryColor.copy(alpha = 0.32f),
                        ),
                ) {
                    ClassifyBookLogo(size = 110.dp, badgeMode = true)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Letter-by-letter staggered wave animation matching video frame 00:01
            val letterRisePx = with(density) { 24.dp.toPx() }
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                brandText.forEachIndexed { index, ch ->
                    val t = letterReveals.getOrNull(index)?.value ?: 1f
                    val alphaClamped = t.coerceIn(0f, 1f)
                    val charScale = 0.68f + 0.32f * t
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = InterFontFamily,
                            fontSize = 34.sp,
                            lineHeight = 41.sp,
                            letterSpacing = (-0.5).sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        modifier = Modifier.graphicsLayer {
                            alpha = alphaClamped
                            translationY = (1f - t) * letterRisePx
                            scaleX = charScale
                            scaleY = charScale
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val subRisePx = with(density) { 10.dp.toPx() }
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                ),
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleProgress.value.coerceIn(0f, 1f)
                    translationY = (1f - subtitleProgress.value) * subRisePx
                },
            )
        }

        // Bottom Animated Progress Pill Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .alpha(barAlpha.value),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = progress.value.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(9999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.85f),
                                    primaryColor,
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun SplashFloatingBadge(
    icon: ImageVector,
    tint: Color,
    glowColor: Color,
    rotation: Float,
    revealProgress: Float,
    modifier: Modifier = Modifier,
) {
    val tokens = ClassifyTheme.tokens
    val safeAlpha = revealProgress.coerceIn(0f, 1f)
    val animScale = (0.35f + 0.65f * revealProgress).coerceAtLeast(0.01f)
    Box(
        modifier = modifier
            .size(64.dp)
            .scale(animScale)
            .alpha(safeAlpha)
            .rotate(rotation),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = if (tokens.isDark) 0.55f else 0.72f),
                            glowColor.copy(alpha = 0f),
                        ),
                    ),
                ),
        )
        Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(14.dp),
            color = tokens.cardSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
            shadowElevation = 4.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
