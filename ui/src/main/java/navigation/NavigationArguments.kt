package com.example.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.ringsiderevolution.utils.Constants

/**
 * Argumentos de navegación para todas las rutas parametrizadas
 */
object NavigationArguments {

    // ===== ARGUMENTOS DE EMPRESA =====
    val companyArguments = listOf(
        navArgument(Constants.ARG_COMPANY_NAME) {
            type = NavType.StringType
            defaultValue = ""
            nullable = false
        }
    )

    // ===== ARGUMENTOS DE LUCHADOR =====
    val wrestlerArguments = listOf(
        navArgument(Constants.ARG_WRESTLER_ID) {
            type = NavType.StringType
            defaultValue = ""
            nullable = false
        }
    )

    // ===== ARGUMENTOS DE EVENTO =====
    val eventArguments = listOf(
        navArgument(Constants.ARG_EVENT_ID) {
            type = NavType.StringType
            defaultValue = ""
            nullable = false
        }
    )

    // ===== ARGUMENTOS COMBINADOS =====
    val wrestlerWithCompanyArguments = listOf(
        navArgument(Constants.ARG_WRESTLER_ID) {
            type = NavType.StringType
            nullable = false
        },
        navArgument(Constants.ARG_COMPANY_NAME) {
            type = NavType.StringType
            nullable = false
        }
    )

    val eventWithCompanyArguments = listOf(
        navArgument(Constants.ARG_EVENT_ID) {
            type = NavType.StringType
            nullable = false
        },
        navArgument(Constants.ARG_COMPANY_NAME) {
            type = NavType.StringType
            nullable = false
        }
    )

    // ===== ARGUMENTOS OPCIONALES =====
    val optionalStringArgument = { name: String, defaultValue: String? ->
        navArgument(name) {
            type = NavType.StringType
            this.defaultValue = defaultValue
            nullable = true
        }
    }

    val optionalBooleanArgument = { name: String, defaultValue: Boolean ->
        navArgument(name) {
            type = NavType.BoolType
            this.defaultValue = defaultValue
            nullable = false
        }
    }

    val optionalIntArgument = { name: String, defaultValue: Int ->
        navArgument(name) {
            type = NavType.IntType
            this.defaultValue = defaultValue
            nullable = false
        }
    }

    // ===== FUNCIONES HELPER =====

    /**
     * Valida que un argumento de empresa sea válido
     */
    fun isValidCompanyName(companyName: String?): Boolean {
        return companyName in listOf(
            Constants.COMPANY_WWE,
            Constants.COMPANY_AEW,
            Constants.COMPANY_CMLL,
            Constants.COMPANY_AAA
        )
    }

    /**
     * Valida que un ID no esté vacío
     */
    fun isValidId(id: String?): Boolean {
        return !id.isNullOrBlank()
    }

    /**
     * Obtiene el nombre de empresa con valor por defecto
     */
    fun getCompanyNameOrDefault(companyName: String?): String {
        return if (isValidCompanyName(companyName)) {
            companyName!!
        } else {
            Constants.COMPANY_WWE // Default a WWE
        }
    }

    /**
     * Argumentos para rutas de búsqueda
     */
    val searchArguments = listOf(
        navArgument("query") {
            type = NavType.StringType
            defaultValue = ""
            nullable = false
        },
        navArgument("type") {
            type = NavType.StringType
            defaultValue = "all"
            nullable = false
        }
    )

    /**
     * Argumentos para filtros de eventos
     */
    val eventFilterArguments = listOf(
        navArgument("company") {
            type = NavType.StringType
            defaultValue = "all"
            nullable = false
        },
        navArgument("status") {
            type = NavType.StringType
            defaultValue = "all"
            nullable = false
        },
        navArgument("date") {
            type = NavType.StringType
            defaultValue = "all"
            nullable = false
        }
    )

    /**
     * Argumentos para configuración de usuario
     */
    val userSettingsArguments = listOf(
        navArgument("section") {
            type = NavType.StringType
            defaultValue = "general"
            nullable = false
        }
    )
}

/**
 * Extensiones para extraer argumentos de BackStackEntry de manera segura
 */
fun androidx.navigation.NavBackStackEntry.getStringArg(key: String, defaultValue: String = ""): String {
    return arguments?.getString(key) ?: defaultValue
}

fun androidx.navigation.NavBackStackEntry.getBooleanArg(key: String, defaultValue: Boolean = false): Boolean {
    return arguments?.getBoolean(key) ?: defaultValue
}

fun androidx.navigation.NavBackStackEntry.getIntArg(key: String, defaultValue: Int = 0): Int {
    return arguments?.getInt(key) ?: defaultValue
}

/**
 * Validaciones específicas para argumentos de navegación
 */
object NavigationValidation {

    fun validateWrestlerId(wrestlerId: String?): Boolean {
        return !wrestlerId.isNullOrBlank() && wrestlerId.length >= 3
    }

    fun validateEventId(eventId: String?): Boolean {
        return !eventId.isNullOrBlank() && eventId.length >= 3
    }

    fun validateCompanyName(companyName: String?): Boolean {
        return NavigationArguments.isValidCompanyName(companyName)
    }

    fun sanitizeSearchQuery(query: String?): String {
        return query?.trim()?.take(100) ?: ""
    }
}