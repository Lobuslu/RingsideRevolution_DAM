package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Colores principales de la aplicación
 */
object AppColors {
    // Light Theme
    object Light {
        val primary = Color(0xFFD32F2F)
        val onPrimary = Color(0xFFFFFFFF)
        val primaryContainer = Color(0xFFFFDAD6)
        val onPrimaryContainer = Color(0xFF410002)

        val secondary = Color(0xFF1976D2)
        val onSecondary = Color(0xFFFFFFFF)
        val secondaryContainer = Color(0xFFD1E4FF)
        val onSecondaryContainer = Color(0xFF001D36)

        val tertiary = Color(0xFFFBC02D)
        val onTertiary = Color(0xFF000000)
        val tertiaryContainer = Color(0xFFFFECB3)
        val onTertiaryContainer = Color(0xFF3E2723)

        val background = Color(0xFFFFFBFE)
        val onBackground = Color(0xFF1C1B1F)
        val surface = Color(0xFFFFFBFE)
        val onSurface = Color(0xFF1C1B1F)
        val surfaceVariant = Color(0xFFE7E0EC)
        val onSurfaceVariant = Color(0xFF49454F)

        val error = Color(0xFFB3261E)
        val onError = Color(0xFFFFFFFF)
        val errorContainer = Color(0xFFF9DEDC)
        val onErrorContainer = Color(0xFF410E0B)

        val outline = Color(0xFF79747E)
    }

    // Dark Theme
    object Dark {
        val primary = Color(0xFFFFB4AB)
        val onPrimary = Color(0xFF690005)
        val primaryContainer = Color(0xFF93000A)
        val onPrimaryContainer = Color(0xFFFFDAD6)

        val secondary = Color(0xFF9ECAFF)
        val onSecondary = Color(0xFF003258)
        val secondaryContainer = Color(0xFF00497D)
        val onSecondaryContainer = Color(0xFFD1E4FF)

        val tertiary = Color(0xFFFFD54F)
        val onTertiary = Color(0xFF4E342E)
        val tertiaryContainer = Color(0xFF6D4C41)
        val onTertiaryContainer = Color(0xFFFFECB3)

        val background = Color(0xFF1C1B1F)
        val onBackground = Color(0xFFE6E1E5)
        val surface = Color(0xFF1C1B1F)
        val onSurface = Color(0xFFE6E1E5)
        val surfaceVariant = Color(0xFF49454F)
        val onSurfaceVariant = Color(0xFFCAC4D0)

        val error = Color(0xFFF2B8B5)
        val onError = Color(0xFF601410)
        val errorContainer = Color(0xFF8C1D18)
        val onErrorContainer = Color(0xFFF9DEDC)

        val outline = Color(0xFF938F99)
    }
}

/**
 * Colores por empresa de lucha libre
 */
object CompanyColors {
    val wwe = Color(0xFFD32F2F)
    val aew = Color(0xFF000000)
    val cmll = Color(0xFF1976D2)
    val aaa = Color(0xFFFBC02D)
}

/**
 * Colores de estados
 */
object StateColors {
    val success = Color(0xFF4CAF50)
    val warning = Color(0xFFFF9800)
    val info = Color(0xFF2196F3)
}

/**
 * Escala de grises
 */
object GrayScale {
    val gray50 = Color(0xFFFAFAFA)
    val gray100 = Color(0xFFF5F5F5)
    val gray200 = Color(0xFFEEEEEE)
    val gray300 = Color(0xFFE0E0E0)
    val gray400 = Color(0xFFBDBDBD)
    val gray500 = Color(0xFF9E9E9E)
    val gray600 = Color(0xFF757575)
    val gray700 = Color(0xFF616161)
    val gray800 = Color(0xFF424242)
    val gray900 = Color(0xFF212121)
}