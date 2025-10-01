package com.example.ringsiderevolution.utils

/**
 * Utilidades para manejo de imágenes y gestión de placeholders
 * Proporciona funciones para carga de imágenes, placeholders y logos de empresas
 */

/**
 * Retorna el recurso de placeholder apropiado basado en el tipo de imagen
 */
object ImageUtils {

    // IDs de recursos de placeholder (estos se definirán en el módulo ui)
    private const val PLACEHOLDER_WRESTLER = "placeholder_wrestler"
    private const val PLACEHOLDER_EVENT = "placeholder_event"
    private const val PLACEHOLDER_PROFILE = "placeholder_profile"
    private const val PLACEHOLDER_NEWS = "placeholder_news"

    /**
     * Retorna la URL de placeholder para imágenes de luchadores
     * Se usa cuando la URL de imagen del luchador es null o vacía
     */
    fun getWrestlerPlaceholder(): String {
        return PLACEHOLDER_WRESTLER
    }

    /**
     * Retorna la URL de placeholder para imágenes de eventos
     * Se usa cuando la URL del poster del evento es null o vacía
     */
    fun getEventPlaceholder(): String {
        return PLACEHOLDER_EVENT
    }

    /**
     * Retorna la URL de placeholder para imágenes de perfil de usuario
     * Se usa cuando el usuario no ha subido una foto de perfil
     */
    fun getProfilePlaceholder(): String {
        return PLACEHOLDER_PROFILE
    }

    /**
     * Retorna la URL de placeholder para imágenes de noticias
     * Se usa cuando el artículo de noticia no tiene imagen
     */
    fun getNewsPlaceholder(): String {
        return PLACEHOLDER_NEWS
    }

    /**
     * Retorna el nombre del recurso del logo de empresa basado en la empresa
     */
    fun getCompanyLogoResource(company: String): String {
        return when (company.uppercase()) {
            Constants.COMPANY_WWE -> "logo_wwe"
            Constants.COMPANY_AEW -> "logo_aew"
            Constants.COMPANY_CMLL -> "logo_cmll"
            Constants.COMPANY_AAA -> "logo_aaa"
            else -> "logo_placeholder"
        }
    }

    /**
     * Retorna el nombre del recurso del logo de marca de WWE
     */
    fun getWWEBrandLogoResource(brand: String): String {
        return when (brand.uppercase()) {
            Constants.WWE_RAW -> "raw_logo"
            Constants.WWE_SMACKDOWN -> "smackdown_logo"
            Constants.WWE_NXT -> "nxt_logo"
            else -> "logo_wwe"
        }
    }

    /**
     * Valida si una cadena URL es una URL de imagen válida
     * @param url la URL a validar
     * @return true si la URL parece ser una URL de imagen válida
     */
    fun isValidImageUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false

        val validExtensions = listOf(".jpg", ".jpeg", ".png", ".webp", ".gif")
        val lowerUrl = url.lowercase()

        return validExtensions.any { lowerUrl.contains(it) } ||
                lowerUrl.startsWith("https://") ||
                lowerUrl.startsWith("http://")
    }

    /**
     * Retorna la URL de imagen apropiada o placeholder
     * @param imageUrl la URL de imagen original (puede ser null)
     * @param placeholderType el tipo de placeholder a usar
     * @return URL de imagen válida o placeholder
     */
    fun getImageUrlOrPlaceholder(imageUrl: String?, placeholderType: PlaceholderType): String {
        return if (isValidImageUrl(imageUrl)) {
            imageUrl!!
        } else {
            when (placeholderType) {
                PlaceholderType.WRESTLER -> getWrestlerPlaceholder()
                PlaceholderType.EVENT -> getEventPlaceholder()
                PlaceholderType.PROFILE -> getProfilePlaceholder()
                PlaceholderType.NEWS -> getNewsPlaceholder()
            }
        }
    }

    /**
     * Genera URL de Firebase Storage para imágenes de luchadores
     * @param wrestlerId identificador único del luchador
     * @param fileName nombre del archivo de imagen
     * @return URL completa de Firebase Storage
     */
    fun getWrestlerImageUrl(wrestlerId: String, fileName: String): String {
        return "${Constants.STORAGE_WRESTLERS}$wrestlerId/$fileName"
    }

    /**
     * Genera URL de Firebase Storage para imágenes de eventos
     * @param eventId identificador único del evento
     * @param fileName nombre del archivo de imagen
     * @return URL completa de Firebase Storage
     */
    fun getEventImageUrl(eventId: String, fileName: String): String {
        return "${Constants.STORAGE_EVENTS}$eventId/$fileName"
    }

    /**
     * Genera URL de Firebase Storage para imágenes de noticias
     * @param newsId identificador único de la noticia
     * @param fileName nombre del archivo de imagen
     * @return URL completa de Firebase Storage
     */
    fun getNewsImageUrl(newsId: String, fileName: String): String {
        return "${Constants.STORAGE_NEWS}$newsId/$fileName"
    }

    /**
     * Genera URL de Firebase Storage para imágenes de perfil
     * @param userId identificador único del usuario
     * @param fileName nombre del archivo de imagen
     * @return URL completa de Firebase Storage
     */
    fun getProfileImageUrl(userId: String, fileName: String): String {
        return "${Constants.STORAGE_PROFILES}$userId/$fileName"
    }

    /**
     * Extrae el nombre del archivo de una URL de imagen completa
     * @param url URL de imagen completa
     * @return nombre del archivo o null si la extracción falla
     */
    fun extractFileNameFromUrl(url: String): String? {
        return try {
            url.substringAfterLast("/").substringBefore("?")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Verifica si la imagen debe ser cacheada basado en la URL
     * @param url URL de la imagen
     * @return true si la imagen debe ser cacheada
     */
    fun shouldCacheImage(url: String): Boolean {
        // No cachear placeholders, cachear todo lo demás
        return !url.startsWith("placeholder_")
    }
}

/**
 * Enum para diferentes tipos de imágenes placeholder
 */
enum class PlaceholderType {
    WRESTLER,
    EVENT,
    PROFILE,
    NEWS
}