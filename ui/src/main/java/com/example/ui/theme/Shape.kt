package com.example.ui.theme


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Formas y redondeos de la aplicación
 */
val Shapes = Shapes(
    // Extra Small - Para chips pequeños, badges
    extraSmall = RoundedCornerShape(4.dp),
    // Small - Para botones pequeños, cards compactos
    small = RoundedCornerShape(8.dp),
    // Medium - Para botones, cards, text fields (default)
    medium = RoundedCornerShape(12.dp),
    // Large - Para dialogs, bottom sheets
    large = RoundedCornerShape(16.dp),
    // Extra Large - Para componentes destacados
    extraLarge = RoundedCornerShape(24.dp)
)