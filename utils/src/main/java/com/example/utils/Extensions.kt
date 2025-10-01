package com.example.ringsiderevolution.utils

import android.os.Build
import androidx.navigation.NavController
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date

/**
 * Extensiones básicas para Kotlin
 */

// ===== EXTENSIONES DE STRING =====

/**
 * Verifica si la cadena es un email válido
 */
fun String.isValidEmail(): Boolean {
    return if (this.isBlank()) {
        false
    } else {
        this.contains("@") && this.contains(".")
    }
}

/**
 * Verifica si la cadena es una contraseña válida
 */
fun String.isValidPassword(): Boolean {
    return this.length >= Constants.MIN_PASSWORD_LENGTH
}

/**
 * Verifica si la cadena es un comentario válido
 */
fun String.isValidComment(): Boolean {
    val trimmed = this.trim()
    return trimmed.isNotBlank() && trimmed.length <= Constants.MAX_COMMENT_LENGTH
}

/**
 * Retorna la cadena o placeholder si es vacía
 */
fun String?.orPlaceholder(placeholder: String = "N/A"): String {
    return if (this.isNullOrBlank()) placeholder else this
}

// ===== EXTENSIONES DE FECHA (CORREGIDAS) =====

/**
 * Convierte LocalDateTime a timestamp (API 26+)
 */
fun LocalDateTime.toTimestamp(): Long? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        this.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    } else {
        null
    }
}

/**
 * Formatea LocalDateTime para mostrar (API 26+)
 */
fun LocalDateTime.toDisplayString(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val timestamp = this.toTimestamp()
        if (timestamp != null) {
            DateUtils.formatTimestampForDisplay(timestamp)
        } else {
            "Fecha no disponible"
        }
    } else {
        "Fecha no disponible"
    }
}

/**
 * Formatea LocalDateTime con hora (API 26+)
 */
fun LocalDateTime.toFullDisplayString(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val timestamp = this.toTimestamp()
        if (timestamp != null) {
            DateUtils.formatTimestampDateTime(timestamp)
        } else {
            "Fecha no disponible"
        }
    } else {
        "Fecha no disponible"
    }
}

// ===== EXTENSIONES DE TIMESTAMP (NUEVAS - MÁS ÚTILES) =====

/**
 * Formatea timestamp para mostrar
 */
fun Long.toDisplayString(): String {
    return DateUtils.formatTimestampForDisplay(this)
}

/**
 * Formatea timestamp con fecha y hora
 */
fun Long.toFullDisplayString(): String {
    return DateUtils.formatTimestampDateTime(this)
}

/**
 * Formatea timestamp como tiempo relativo
 */
fun Long.toRelativeString(): String {
    return DateUtils.getRelativeTime(this)
}

/**
 * Verifica si el timestamp es futuro
 */
fun Long.isFuture(): Boolean {
    return DateUtils.isFutureTimestamp(this)
}

/**
 * Verifica si el timestamp es de hoy
 */
fun Long.isToday(): Boolean {
    return DateUtils.isTodayTimestamp(this)
}

// ===== EXTENSIONES DE DATE =====

/**
 * Formatea Date para mostrar
 */
fun Date.toDisplayString(): String {
    return DateUtils.formatDateForDisplay(this)
}

/**
 * Formatea Date con hora
 */
fun Date.toFullDisplayString(): String {
    return DateUtils.formatDateTime(this)
}

/**
 * Convierte Date a timestamp
 */
fun Date.toTimestamp(): Long {
    return DateUtils.dateToTimestamp(this)
}

// ===== EXTENSIONES DE NAVEGACIÓN =====

/**
 * Navega a detalle de luchador
 */
fun NavController.navigateToWrestler(wrestlerId: String) {
    this.navigate("wrestler/$wrestlerId")
}

/**
 * Navega a detalle de evento
 */
fun NavController.navigateToEvent(eventId: String) {
    this.navigate("event/$eventId")
}

/**
 * Navega a empresa
 */
fun NavController.navigateToCompany(companyName: String) {
    this.navigate("company/$companyName")
}