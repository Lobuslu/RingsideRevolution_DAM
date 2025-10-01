package com.example.ringsiderevolution.utils

import android.os.Build
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Utilidades para manejo de fechas compatible con todas las versiones de Android
 * Integrado con Firebase Firestore (timestamps Long)
 */
object DateUtils {

    // Formatos de fecha
    private const val DISPLAY_FORMAT = "dd/MM/yyyy"
    private const val FULL_FORMAT = "dd/MM/yyyy HH:mm"
    private const val TIME_FORMAT = "HH:mm"
    private const val ISO_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"

    // Para API < 26
    private val displayFormatLegacy = SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault())
    private val fullFormatLegacy = SimpleDateFormat(FULL_FORMAT, Locale.getDefault())
    private val timeFormatLegacy = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
    private val isoFormatLegacy = SimpleDateFormat(ISO_FORMAT, Locale.getDefault())

    // Para API >= 26
    private val displayFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        DateTimeFormatter.ofPattern(DISPLAY_FORMAT, Locale.getDefault())
    } else null

    private val fullFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        DateTimeFormatter.ofPattern(FULL_FORMAT, Locale.getDefault())
    } else null

    private val timeFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        DateTimeFormatter.ofPattern(TIME_FORMAT, Locale.getDefault())
    } else null

    /**
     * Obtiene el timestamp actual en milisegundos (compatible con Firebase)
     */
    fun getCurrentTimestamp(): Long = System.currentTimeMillis()

    /**
     * Convierte timestamp a Date
     */
    fun timestampToDate(timestamp: Long): Date = Date(timestamp)

    /**
     * Convierte Date a timestamp
     */
    fun dateToTimestamp(date: Date): Long = date.time

    /**
     * Formatea timestamp para mostrar (dd/MM/yyyy)
     */
    fun formatTimestampForDisplay(timestamp: Long): String {
        val date = Date(timestamp)
        return displayFormatLegacy.format(date)
    }

    /**
     * Formatea timestamp con hora (dd/MM/yyyy HH:mm)
     */
    fun formatTimestampDateTime(timestamp: Long): String {
        val date = Date(timestamp)
        return fullFormatLegacy.format(date)
    }

    /**
     * Formatea timestamp solo hora (HH:mm)
     */
    fun formatTimestampTime(timestamp: Long): String {
        val date = Date(timestamp)
        return timeFormatLegacy.format(date)
    }

    /**
     * Formatea Date para mostrar (dd/MM/yyyy)
     */
    fun formatDateForDisplay(date: Date): String {
        return displayFormatLegacy.format(date)
    }

    /**
     * Formatea Date con hora (dd/MM/yyyy HH:mm)
     */
    fun formatDateTime(date: Date): String {
        return fullFormatLegacy.format(date)
    }

    /**
     * Formatea solo la hora (HH:mm)
     */
    fun formatTime(date: Date): String {
        return timeFormatLegacy.format(date)
    }

    /**
     * Verifica si un timestamp está en el futuro
     */
    fun isFutureTimestamp(timestamp: Long): Boolean {
        return timestamp > getCurrentTimestamp()
    }

    /**
     * Verifica si un timestamp es de hoy
     */
    fun isTodayTimestamp(timestamp: Long): Boolean {
        val today = Calendar.getInstance()
        val targetDate = Calendar.getInstance().apply { timeInMillis = timestamp }

        return today.get(Calendar.YEAR) == targetDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == targetDate.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Verifica si una fecha está en el futuro
     */
    fun isFutureDate(date: Date): Boolean {
        return date.after(Date())
    }

    /**
     * Verifica si una fecha es hoy
     */
    fun isToday(date: Date): Boolean {
        return isTodayTimestamp(date.time)
    }

    /**
     * Parsea string de fecha (dd/MM/yyyy) a Date
     */
    fun parseDisplayDate(dateString: String): Date? {
        return try {
            displayFormatLegacy.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parsea string de fecha y hora (dd/MM/yyyy HH:mm) a Date
     */
    fun parseDateTime(dateTimeString: String): Date? {
        return try {
            fullFormatLegacy.parse(dateTimeString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Crea timestamp para una fecha específica
     */
    fun createTimestamp(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1) // Calendar.MONTH is 0-based
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /**
     * Obtiene el inicio del día para un timestamp
     */
    fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /**
     * Obtiene el fin del día para un timestamp
     */
    fun getEndOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return calendar.timeInMillis
    }

    /**
     * Calcula la diferencia en días entre dos timestamps
     */
    fun daysBetween(startTimestamp: Long, endTimestamp: Long): Long {
        val diff = endTimestamp - startTimestamp
        return diff / (24 * 60 * 60 * 1000)
    }

    /**
     * Formatea tiempo relativo (ej: "hace 2 horas")
     */
    fun getRelativeTime(timestamp: Long): String {
        val now = getCurrentTimestamp()
        val diff = now - timestamp

        return when {
            diff < 60_000 -> "Ahora"
            diff < 3_600_000 -> "${diff / 60_000} min"
            diff < 86_400_000 -> "${diff / 3_600_000} h"
            diff < 604_800_000 -> "${diff / 86_400_000} días"
            else -> formatTimestampForDisplay(timestamp)
        }
    }

    // FUNCIONES PARA LocalDateTime (API 26+) - Opcional para compatibilidad futura

    /**
     * Convierte LocalDateTime a timestamp (API 26+)
     */
    fun localDateTimeToTimestamp(localDateTime: LocalDateTime): Long? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } else {
            null
        }
    }

    /**
     * Convierte timestamp a LocalDateTime (API 26+)
     */
    fun timestampToLocalDateTime(timestamp: Long): LocalDateTime? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
            )
        } else {
            null
        }
    }

    /**
     * Formatea LocalDateTime para mostrar (API 26+)
     */
    fun formatLocalDateTimeForDisplay(localDateTime: LocalDateTime): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && displayFormat != null) {
            localDateTime.format(displayFormat)
        } else {
            null
        }
    }
}