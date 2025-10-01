package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Esquema de colores para tema claro
 */
private val LightColorScheme = lightColorScheme(
    primary = AppColors.Light.primary,
    onPrimary = AppColors.Light.onPrimary,
    primaryContainer = AppColors.Light.primaryContainer,
    onPrimaryContainer = AppColors.Light.onPrimaryContainer,

    secondary = AppColors.Light.secondary,
    onSecondary = AppColors.Light.onSecondary,
    secondaryContainer = AppColors.Light.secondaryContainer,
    onSecondaryContainer = AppColors.Light.onSecondaryContainer,

    tertiary = AppColors.Light.tertiary,
    onTertiary = AppColors.Light.onTertiary,
    tertiaryContainer = AppColors.Light.tertiaryContainer,
    onTertiaryContainer = AppColors.Light.onTertiaryContainer,

    error = AppColors.Light.error,
    onError = AppColors.Light.onError,
    errorContainer = AppColors.Light.errorContainer,
    onErrorContainer = AppColors.Light.onErrorContainer,

    background = AppColors.Light.background,
    onBackground = AppColors.Light.onBackground,

    surface = AppColors.Light.surface,
    onSurface = AppColors.Light.onSurface,
    surfaceVariant = AppColors.Light.surfaceVariant,
    onSurfaceVariant = AppColors.Light.onSurfaceVariant,

    outline = AppColors.Light.outline
)

/**
 * Esquema de colores para tema oscuro
 */
private val DarkColorScheme = darkColorScheme(
    primary = AppColors.Dark.primary,
    onPrimary = AppColors.Dark.onPrimary,
    primaryContainer = AppColors.Dark.primaryContainer,
    onPrimaryContainer = AppColors.Dark.onPrimaryContainer,

    secondary = AppColors.Dark.secondary,
    onSecondary = AppColors.Dark.onSecondary,
    secondaryContainer = AppColors.Dark.secondaryContainer,
    onSecondaryContainer = AppColors.Dark.onSecondaryContainer,

    tertiary = AppColors.Dark.tertiary,
    onTertiary = AppColors.Dark.onTertiary,
    tertiaryContainer = AppColors.Dark.tertiaryContainer,
    onTertiaryContainer = AppColors.Dark.onTertiaryContainer,

    error = AppColors.Dark.error,
    onError = AppColors.Dark.onError,
    errorContainer = AppColors.Dark.errorContainer,
    onErrorContainer = AppColors.Dark.onErrorContainer,

    background = AppColors.Dark.background,
    onBackground = AppColors.Dark.onBackground,

    surface = AppColors.Dark.surface,
    onSurface = AppColors.Dark.onSurface,
    surfaceVariant = AppColors.Dark.surfaceVariant,
    onSurfaceVariant = AppColors.Dark.onSurfaceVariant,

    outline = AppColors.Dark.outline
)

/**
 * Tema principal de la aplicación Ringside Revolution
 *
 * @param darkTheme Si debe usar tema oscuro (por defecto sigue el sistema)
 * @param dynamicColor Si debe usar colores dinámicos del sistema (Android 12+)
 * @param content Contenido de la aplicación
 */
@Composable
fun RingsideRevolutionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            activity?.let { act ->
                val window = act.window
                window.statusBarColor = colorScheme.primary.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}