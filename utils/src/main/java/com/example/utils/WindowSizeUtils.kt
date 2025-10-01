package com.example.ringsiderevolution.utils

import android.content.res.Resources
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Utilidades para diseño responsivo sin dependencias de Compose
 */
object WindowSizeUtils {

    /**
     * Determina si el dispositivo actual es una tablet
     */
    fun isTablet(): Boolean {
        val displayMetrics = Resources.getSystem().displayMetrics
        val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
        return screenWidthDp >= 600
    }

    /**
     * Retorna el padding de contenido apropiado
     */
    fun getContentPadding(): Dp {
        return if (isTablet()) 24.dp else 16.dp
    }

    /**
     * Retorna el espaciado apropiado entre cards
     */
    fun getCardSpacing(): Dp {
        return if (isTablet()) 12.dp else 8.dp
    }

    /**
     * Retorna el ancho apropiado para cards de luchador
     */
    fun getWrestlerCardWidth(): Dp {
        return if (isTablet()) 160.dp else 140.dp
    }
}