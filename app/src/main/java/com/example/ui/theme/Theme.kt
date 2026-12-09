package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ClassifyThemeOption(
    val isDark: Boolean,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
) {
    PASTEL_LAVENDER_LIGHT(
        isDark = false,
        swatchPrimary = LavenderPastelA,
        swatchSecondary = LavenderPrimary,
    ),
    SAGE_MINT_LIGHT(
        isDark = false,
        swatchPrimary = SagePastelA,
        swatchSecondary = SagePrimary,
    ),
    MIDNIGHT_LAVENDER_DARK(
        isDark = true,
        swatchPrimary = MidnightPastelA,
        swatchSecondary = MidnightPrimary,
    ),
    FOREST_SLATE_DARK(
        isDark = true,
        swatchPrimary = ForestPastelA,
        swatchSecondary = ForestPrimary,
    );

    companion object {
        fun fromName(name: String): ClassifyThemeOption =
            entries.firstOrNull { it.name == name } ?: PASTEL_LAVENDER_LIGHT
    }
}

@Immutable
data class ClassifyThemeTokens(
    val option: ClassifyThemeOption,
    val isDark: Boolean,
    val pageBgTop: Color,
    val pageBgBottom: Color,
    val cardSurface: Color,
    val pastelCardA: Color,
    val pastelCardB: Color,
    val pastelMotifA: Color,
    val pastelMotifB: Color,
    val heroText: Color,
    val heroSubText: Color,
    val chipOnHero: Color,
    val chipTextOnHero: Color,
    val successInk: Color,
    val successBg: Color,
    val warningInk: Color,
    val warningBg: Color,
    val dangerInk: Color,
    val dangerBg: Color,
    val infoInk: Color,
    val infoBg: Color,
    val stickyLavender: Color,
    val stickyMint: Color,
    val stickyButter: Color,
    val stickyPeach: Color,
    val shadowTint: Color,
) {
    val pageBackgroundBrush: Brush
        get() = Brush.verticalGradient(colors = listOf(pageBgTop, pageBgBottom))

    val heroGradientBrush: Brush
        get() = Brush.linearGradient(colors = listOf(pastelCardA, pastelCardB))
}

val LocalClassifyTokens = staticCompositionLocalOf {
    tokensFor(ClassifyThemeOption.PASTEL_LAVENDER_LIGHT)
}

object ClassifyTheme {
    val tokens: ClassifyThemeTokens
        @Composable
        get() = LocalClassifyTokens.current
}

fun tokensFor(option: ClassifyThemeOption): ClassifyThemeTokens = when (option) {
    ClassifyThemeOption.PASTEL_LAVENDER_LIGHT -> ClassifyThemeTokens(
        option = option,
        isDark = false,
        pageBgTop = LavenderBgTop,
        pageBgBottom = LavenderBgBottom,
        cardSurface = LavenderSurface,
        pastelCardA = LavenderPastelA,
        pastelCardB = LavenderPastelB,
        pastelMotifA = LavenderAccent.copy(alpha = 0.42f),
        pastelMotifB = SageAccent.copy(alpha = 0.42f),
        heroText = SoftInkDark,
        heroSubText = SoftInkMutedLight,
        chipOnHero = SoftOffWhite.copy(alpha = 0.86f),
        chipTextOnHero = SoftInkDark,
        successInk = EmeraldSuccessLight,
        successBg = EmeraldSoftBgLight,
        warningInk = WarningInkLight,
        warningBg = WarningSoftBgLight,
        dangerInk = CoralDangerLight,
        dangerBg = CoralSoftBgLight,
        infoInk = InfoInkLight,
        infoBg = InfoSoftBgLight,
        stickyLavender = StickyLavenderLight,
        stickyMint = StickyMintLight,
        stickyButter = StickyButterLight,
        stickyPeach = StickyPeachLight,
        shadowTint = LavenderPrimary.copy(alpha = 0.14f),
    )

    ClassifyThemeOption.SAGE_MINT_LIGHT -> ClassifyThemeTokens(
        option = option,
        isDark = false,
        pageBgTop = SageBgTop,
        pageBgBottom = SageBgBottom,
        cardSurface = SageSurface,
        pastelCardA = SagePastelA,
        pastelCardB = SagePastelB,
        pastelMotifA = SageAccent.copy(alpha = 0.42f),
        pastelMotifB = LavenderAccent.copy(alpha = 0.36f),
        heroText = SoftInkDark,
        heroSubText = SoftInkMutedLight,
        chipOnHero = SoftOffWhiteAlt.copy(alpha = 0.86f),
        chipTextOnHero = SoftInkDark,
        successInk = EmeraldSuccessLight,
        successBg = EmeraldSoftBgLight,
        warningInk = WarningInkLight,
        warningBg = WarningSoftBgLight,
        dangerInk = CoralDangerLight,
        dangerBg = CoralSoftBgLight,
        infoInk = InfoInkLight,
        infoBg = InfoSoftBgLight,
        stickyLavender = StickyLavenderLight,
        stickyMint = StickyMintLight,
        stickyButter = StickyButterLight,
        stickyPeach = StickyPeachLight,
        shadowTint = SagePrimary.copy(alpha = 0.14f),
    )

    ClassifyThemeOption.MIDNIGHT_LAVENDER_DARK -> ClassifyThemeTokens(
        option = option,
        isDark = true,
        pageBgTop = MidnightBgTop,
        pageBgBottom = MidnightBgBottom,
        cardSurface = MidnightSurface,
        pastelCardA = MidnightPastelA,
        pastelCardB = MidnightPastelB,
        pastelMotifA = MidnightAccent.copy(alpha = 0.45f),
        pastelMotifB = ForestAccent.copy(alpha = 0.45f),
        heroText = SoftInkLight,
        heroSubText = SoftInkMutedDark,
        chipOnHero = MidnightSurfaceVariant.copy(alpha = 0.90f),
        chipTextOnHero = SoftInkLight,
        successInk = EmeraldSuccessDark,
        successBg = EmeraldSoftBgDark,
        warningInk = WarningInkDark,
        warningBg = WarningSoftBgDark,
        dangerInk = CoralDangerDark,
        dangerBg = CoralSoftBgDark,
        infoInk = InfoInkDark,
        infoBg = InfoSoftBgDark,
        stickyLavender = StickyLavenderDark,
        stickyMint = StickyMintDark,
        stickyButter = StickyButterDark,
        stickyPeach = StickyPeachDark,
        shadowTint = Color(0xFF0A0B10).copy(alpha = 0.38f),
    )

    ClassifyThemeOption.FOREST_SLATE_DARK -> ClassifyThemeTokens(
        option = option,
        isDark = true,
        pageBgTop = ForestBgTop,
        pageBgBottom = ForestBgBottom,
        cardSurface = ForestSurface,
        pastelCardA = ForestPastelA,
        pastelCardB = ForestPastelB,
        pastelMotifA = ForestAccent.copy(alpha = 0.45f),
        pastelMotifB = MidnightAccent.copy(alpha = 0.35f),
        heroText = SoftInkLight,
        heroSubText = SoftInkMutedDark,
        chipOnHero = ForestSurfaceVariant.copy(alpha = 0.90f),
        chipTextOnHero = SoftInkLight,
        successInk = EmeraldSuccessDark,
        successBg = EmeraldSoftBgDark,
        warningInk = WarningInkDark,
        warningBg = WarningSoftBgDark,
        dangerInk = CoralDangerDark,
        dangerBg = CoralSoftBgDark,
        infoInk = InfoInkDark,
        infoBg = InfoSoftBgDark,
        stickyLavender = StickyLavenderDark,
        stickyMint = StickyMintDark,
        stickyButter = StickyButterDark,
        stickyPeach = StickyPeachDark,
        shadowTint = Color(0xFF090E10).copy(alpha = 0.38f),
    )
}

val StudentShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ClassifyTheme(
    themeOption: ClassifyThemeOption = ClassifyThemeOption.PASTEL_LAVENDER_LIGHT,
    content: @Composable () -> Unit,
) {
    val tokens = tokensFor(themeOption)

    val colorScheme = when (themeOption) {
        ClassifyThemeOption.PASTEL_LAVENDER_LIGHT -> lightColorScheme(
            primary = LavenderPrimary,
            onPrimary = SoftOffWhite,
            primaryContainer = LavenderPastelA,
            onPrimaryContainer = SoftInkDark,
            secondary = LavenderSecondary,
            onSecondary = SoftOffWhite,
            secondaryContainer = LavenderTint,
            onSecondaryContainer = LavenderPrimary,
            tertiary = LavenderTertiary,
            onTertiary = SoftOffWhite,
            tertiaryContainer = LavenderPastelB,
            onTertiaryContainer = SoftInkDark,
            background = LavenderBgTop,
            onBackground = SoftInkDark,
            surface = LavenderSurface,
            onSurface = SoftInkDark,
            surfaceVariant = LavenderSurfaceVariant,
            onSurfaceVariant = SoftInkMutedLight,
            outline = LavenderBorder,
            outlineVariant = LavenderBorder,
            error = CoralDangerLight,
            onError = SoftOffWhite,
            errorContainer = CoralSoftBgLight,
            onErrorContainer = CoralDangerLight,
        )

        ClassifyThemeOption.SAGE_MINT_LIGHT -> lightColorScheme(
            primary = SagePrimary,
            onPrimary = SoftOffWhiteAlt,
            primaryContainer = SagePastelA,
            onPrimaryContainer = SoftInkDark,
            secondary = SageSecondary,
            onSecondary = SoftOffWhiteAlt,
            secondaryContainer = SagePastelB,
            onSecondaryContainer = SoftInkDark,
            tertiary = SageTertiary,
            onTertiary = SoftOffWhiteAlt,
            tertiaryContainer = WarningSoftBgLight,
            onTertiaryContainer = WarningInkLight,
            background = SageBgTop,
            onBackground = SoftInkDark,
            surface = SageSurface,
            onSurface = SoftInkDark,
            surfaceVariant = SageSurfaceVariant,
            onSurfaceVariant = SoftInkMutedLight,
            outline = SageBorder,
            outlineVariant = SageBorder,
            error = CoralDangerLight,
            onError = SoftOffWhiteAlt,
            errorContainer = CoralSoftBgLight,
            onErrorContainer = CoralDangerLight,
        )

        ClassifyThemeOption.MIDNIGHT_LAVENDER_DARK -> darkColorScheme(
            primary = MidnightPrimary,
            onPrimary = MidnightOnPrimary,
            primaryContainer = MidnightPastelA,
            onPrimaryContainer = SoftInkLight,
            secondary = MidnightSecondary,
            onSecondary = Color(0xFF132926),
            secondaryContainer = MidnightPastelB,
            onSecondaryContainer = SoftInkLight,
            tertiary = MidnightTertiary,
            onTertiary = Color(0xFF2D220E),
            tertiaryContainer = WarningSoftBgDark,
            onTertiaryContainer = WarningInkDark,
            background = MidnightBgTop,
            onBackground = SoftInkLight,
            surface = MidnightSurface,
            onSurface = SoftInkLight,
            surfaceVariant = MidnightSurfaceVariant,
            onSurfaceVariant = SoftInkMutedDark,
            outline = MidnightBorder,
            outlineVariant = MidnightBorder,
            error = CoralDangerDark,
            onError = Color(0xFF3A1417),
            errorContainer = CoralSoftBgDark,
            onErrorContainer = CoralDangerDark,
        )

        ClassifyThemeOption.FOREST_SLATE_DARK -> darkColorScheme(
            primary = ForestPrimary,
            onPrimary = ForestOnPrimary,
            primaryContainer = ForestPastelA,
            onPrimaryContainer = SoftInkLight,
            secondary = ForestSecondary,
            onSecondary = Color(0xFF1A2237),
            secondaryContainer = ForestPastelB,
            onSecondaryContainer = SoftInkLight,
            tertiary = ForestTertiary,
            onTertiary = Color(0xFF2D220E),
            tertiaryContainer = WarningSoftBgDark,
            onTertiaryContainer = WarningInkDark,
            background = ForestBgTop,
            onBackground = SoftInkLight,
            surface = ForestSurface,
            onSurface = SoftInkLight,
            surfaceVariant = ForestSurfaceVariant,
            onSurfaceVariant = SoftInkMutedDark,
            outline = ForestBorder,
            outlineVariant = ForestBorder,
            error = CoralDangerDark,
            onError = Color(0xFF3A1417),
            errorContainer = CoralSoftBgDark,
            onErrorContainer = CoralDangerDark,
        )
    }

    CompositionLocalProvider(LocalClassifyTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TaskFlowTypography,
            shapes = StudentShapes,
            content = content,
        )
    }
}
