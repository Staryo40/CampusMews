package com.staryo.campusmews.common.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalCampusColors = staticCompositionLocalOf { CampusColors() }
private val LocalCampusShapes = staticCompositionLocalOf { CampusShapes() }
private val LocalCampusType = staticCompositionLocalOf<CampusType> { error("CampusType is only available inside CampusTheme") }
private val LocalReducedMotion = staticCompositionLocalOf { false }

object CampusTheme {
    val colors: CampusColors
        @Composable @ReadOnlyComposable
        get() = LocalCampusColors.current

    val shapes: CampusShapes
        @Composable @ReadOnlyComposable
        get() = LocalCampusShapes.current

    val type: CampusType
        @Composable @ReadOnlyComposable
        get() = LocalCampusType.current

    val reducedMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

@Composable
fun CampusTheme(
    reducedMotion: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit,
) {
    val colors = CampusColors()
    val shapes = CampusShapes()
    val type = campusType()

    CompositionLocalProvider(
        LocalCampusColors provides colors,
        LocalCampusShapes provides shapes,
        LocalCampusType provides type,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = materialColorsOf(colors),
            typography = materialTypographyOf(type),
            shapes = Shapes(small = shapes.control, medium = shapes.card, large = shapes.card, extraLarge = shapes.sheet),
            content = content,
        )
    }
}

private fun materialColorsOf(colors: CampusColors) =
    lightColorScheme(
        primary = colors.terraDeep,
        onPrimary = Color.White,
        secondary = colors.sage,
        onSecondary = colors.ink,
        tertiary = colors.blue,
        onTertiary = Color.White,
        background = colors.paper,
        onBackground = colors.ink,
        surface = colors.card,
        onSurface = colors.ink,
        surfaceVariant = colors.paper,
        onSurfaceVariant = colors.soft,
        surfaceContainerLow = colors.paper,
        surfaceContainer = colors.card,
        surfaceContainerHigh = colors.card,
        outline = colors.ink,
        outlineVariant = colors.line,
        error = colors.terraDeep,
        onError = Color.White,
        inverseSurface = colors.ink,
        inverseOnSurface = colors.card,
        scrim = colors.ink,
    )

private fun materialTypographyOf(type: CampusType) =
    Typography(
        displayLarge = type.display,
        headlineLarge = type.title,
        headlineMedium = type.heading,
        titleLarge = type.subheading,
        titleMedium = type.bodyStrong,
        bodyLarge = type.body,
        bodyMedium = type.bodySmall,
        labelLarge = type.bodyStrong,
        labelMedium = type.label,
        labelSmall = type.caption,
    )
