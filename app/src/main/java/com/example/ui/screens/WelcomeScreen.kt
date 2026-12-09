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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import com.example.ui.theme.ClassifyThemeOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun WelcomeScreen(
    activeTheme: ClassifyThemeOption,
    activeLanguage: AppLanguage,
    onSelectTheme: (ClassifyThemeOption) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    onContinueCenterInRoot: (Offset) -> Unit = {},
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val density = LocalDensity.current
    val continueCenter = remember { mutableStateOf<Offset?>(null) }

    val deckFan = remember { Animatable(0f) }
    val textReveal = remember { Animatable(0f) }
    val ctaReveal = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(80L)
            deckFan.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
            )
        }
        launch {
            delay(170L)
            textReveal.animateTo(1f, animationSpec = tween(380, easing = ClassifyEase))
        }
        launch {
            delay(260L)
            ctaReveal.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            )
        }
    }

    val floatAnim = rememberInfiniteTransition(label = "welcomeFloat")
    val bobOffset by floatAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobOffset",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.cardSurface),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Unobtrusive top controls for active Classify theme & ID/EN language
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClassifyThemeOption.entries.forEach { option ->
                        val selected = option == activeTheme
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(option.swatchPrimary)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape,
                                )
                                .clickable { onSelectTheme(option) }
                                .testTag("welcome_theme_${option.name.lowercase()}"),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == activeLanguage
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f))
                                    .clickable { onSelectLanguage(lang) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("welcome_lang_${lang.code.lowercase()}"),
                            ) {
                                Text(
                                    text = lang.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Center Layered Card-Stack Hero + Organic Pastel Blob + Floating Classify Book Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(318.dp),
                contentAlignment = Alignment.Center,
            ) {
                val fanProgress = deckFan.value
                val heroLiftPx = with(density) { 18.dp.toPx() }

                // Back stacked deck card 2 (soft pastel accent tilting right with gentle parallax)
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = tokens.pastelCardB.copy(alpha = if (tokens.isDark) 0.38f else 0.70f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.50f)),
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(254.dp)
                        .graphicsLayer {
                            rotationZ = 4.6f * fanProgress + bobOffset * 0.14f
                            translationX = (15.dp.toPx() * fanProgress) + bobOffset * 0.35f
                            translationY = (-12.dp.toPx() * fanProgress) - bobOffset * 0.25f
                            alpha = (0.35f + 0.65f * fanProgress).coerceIn(0f, 1f)
                        },
                ) {}

                // Middle stacked deck card 1 (soft lavender/mint tint tilting left with gentle parallax)
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.48f else 0.82f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.60f)),
                    modifier = Modifier
                        .fillMaxWidth(0.87f)
                        .height(262.dp)
                        .graphicsLayer {
                            rotationZ = -4.9f * fanProgress - bobOffset * 0.12f
                            translationX = (-15.dp.toPx() * fanProgress) - bobOffset * 0.3f
                            translationY = (-5.dp.toPx() * fanProgress) + bobOffset * 0.2f
                            alpha = (0.4f + 0.6f * fanProgress).coerceIn(0f, 1f)
                        },
                ) {}

                // Top elevated hero card holding the organic pastel illustration & floating books
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = tokens.cardSurface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth(0.91f)
                        .height(276.dp)
                        .graphicsLayer {
                            val s = 0.93f + 0.07f * fanProgress
                            scaleX = s
                            scaleY = s
                            translationY = (1f - fanProgress) * heroLiftPx
                        },
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val blobBrush = tokens.heroGradientBrush
                        val cloudBase = tokens.cardSurface
                        val cloudTint = tokens.pastelCardB.copy(alpha = 0.55f)
                        val motifStroke = tokens.pastelMotifA

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val blobPath = Path().apply {
                                moveTo(w * 0.14f, h * 0.54f)
                                cubicTo(w * 0.08f, h * 0.22f, w * 0.34f, h * 0.08f, w * 0.62f, h * 0.16f)
                                cubicTo(w * 0.90f, h * 0.24f, w * 0.96f, h * 0.56f, w * 0.80f, h * 0.78f)
                                cubicTo(w * 0.64f, h * 0.94f, w * 0.20f, h * 0.92f, w * 0.12f, h * 0.70f)
                                close()
                            }
                            drawPath(path = blobPath, brush = blobBrush)

                            drawCircle(
                                color = motifStroke,
                                radius = w * 0.14f,
                                center = Offset(w * 0.73f, h * 0.32f),
                                style = Stroke(width = 2.dp.toPx()),
                            )

                            drawCircle(color = cloudTint, radius = w * 0.15f, center = Offset(w * 0.24f, h * 0.82f))
                            drawCircle(color = cloudTint, radius = w * 0.20f, center = Offset(w * 0.48f, h * 0.80f))
                            drawCircle(color = cloudTint, radius = w * 0.16f, center = Offset(w * 0.74f, h * 0.83f))
                            drawCircle(color = cloudBase, radius = w * 0.17f, center = Offset(w * 0.22f, h * 0.89f))
                            drawCircle(color = cloudBase, radius = w * 0.22f, center = Offset(w * 0.49f, h * 0.88f))
                            drawCircle(color = cloudBase, radius = w * 0.18f, center = Offset(w * 0.76f, h * 0.89f))
                        }

                        // Floating Primary Classify Book Emblem
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(-22, bobOffset.roundToInt()) }
                                .shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(30.dp),
                                    ambientColor = tokens.shadowTint,
                                    spotColor = tokens.shadowTint,
                                ),
                        ) {
                            ClassifyBookLogo(size = 104.dp, badgeMode = true)
                        }

                        // Smaller secondary study badge floating gently to the lower-right
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 30.dp, top = 46.dp)
                                .offset { IntOffset(0, (-bobOffset * 0.65f).roundToInt()) },
                        ) {
                            ClassifyBookLogo(size = 52.dp, badgeMode = true)
                        }
                    }
                }

                // Floating pastel cloud accent overlapping bottom-left card edge
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-6).dp, y = 12.dp)
                        .size(width = 96.dp, height = 48.dp),
                ) {
                    val c = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.65f else 0.84f)
                    drawCircle(color = c, radius = size.height * 0.38f, center = Offset(size.width * 0.28f, size.height * 0.66f))
                    drawCircle(color = c, radius = size.height * 0.48f, center = Offset(size.width * 0.52f, size.height * 0.48f))
                    drawCircle(color = c, radius = size.height * 0.36f, center = Offset(size.width * 0.76f, size.height * 0.66f))
                }
            }

            // Minimal Centered Welcome Text + Pill Button
            val textRisePx = with(density) { 16.dp.toPx() }
            val ctaRisePx = with(density) { 20.dp.toPx() }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 18.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.graphicsLayer {
                        alpha = textReveal.value.coerceIn(0f, 1f)
                        translationY = (1f - textReveal.value) * textRisePx
                    },
                ) {
                    Text(
                        text = strings.welcomeHeadline,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        continueCenter.value?.let(onContinueCenterInRoot)
                        onContinue()
                    },
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .widthIn(min = 216.dp, max = 260.dp)
                        .height(54.dp)
                        .onGloballyPositioned { coords ->
                            continueCenter.value = coords.boundsInRoot().center
                        }
                        .graphicsLayer {
                            val s = 0.92f + 0.08f * ctaReveal.value
                            scaleX = s
                            scaleY = s
                            alpha = ctaReveal.value.coerceIn(0f, 1f)
                            translationY = (1f - ctaReveal.value) * ctaRisePx
                        }
                        .testTag("welcome_continue_button"),
                ) {
                    Text(
                        text = strings.welcomeContinue,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
