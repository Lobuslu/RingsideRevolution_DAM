package com.example.ui.navigation

import com.example.ringsiderevolution.utils.Constants

/**
 * Objeto que contiene todas las rutas de navegación de la aplicación
 */
object Routes {

    // ===== RUTAS PRINCIPALES =====
    const val SPLASH = Constants.ROUTE_SPLASH
    const val AUTH = Constants.ROUTE_AUTH
    const val LOGIN = Constants.ROUTE_LOGIN
    const val REGISTER = Constants.ROUTE_REGISTER
    const val HOME = Constants.ROUTE_HOME
    const val PROFILE = Constants.ROUTE_PROFILE


    // ===== RUTAS CON PARÁMETROS =====
    const val COMPANY = Constants.ROUTE_COMPANY
    const val WRESTLER_DETAIL = Constants.ROUTE_WRESTLER_DETAIL
    const val EVENT_DETAIL = Constants.ROUTE_EVENT_DETAIL

    // ===== RUTAS ESPECÍFICAS DE EMPRESA =====
    const val COMPANY_WWE = "company/WWE"
    const val COMPANY_AEW = "company/AEW"
    const val COMPANY_CMLL = "company/CMLL"
    const val COMPANY_AAA = "company/AAA"

    // ===== RUTAS DE ADMIN =====
    const val ADMIN_DASHBOARD = "admin/dashboard"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_WRESTLERS = "admin/wrestlers"
    const val ADMIN_EVENTS = "admin/events"
    const val ADMIN_COMMENTS = "admin/comments"

    // ===== FUNCIONES HELPER PARA NAVEGACIÓN =====

    /**
     * Crea ruta de empresa con parámetro
     */
    fun createCompanyRoute(companyName: String): String {
        return "company/$companyName"
    }

    /**
     * Crea ruta de luchador con parámetro
     */
    fun createWrestlerRoute(wrestlerId: String): String {
        return "wrestler/$wrestlerId"
    }

    /**
     * Crea ruta de evento con parámetro
     */
    fun createEventRoute(eventId: String): String {
        return "event/$eventId"
    }

    /**
     * Verifica si una ruta requiere autenticación
     */
    fun requiresAuthentication(route: String): Boolean {
        return when {
            route.startsWith("admin/") -> true
            route == PROFILE -> true
            else -> false
        }
    }

    /**
     * Verifica si una ruta requiere privilegios de admin
     */
    fun requiresAdminPrivileges(route: String): Boolean {
        return route.startsWith("admin/")
    }

    /**
     * Obtiene la ruta base sin parámetros
     */
    fun getBaseRoute(route: String): String {
        return route.split("/").firstOrNull() ?: route
    }
}

/**
 * Clase sellada para representar destinos de navegación con sus argumentos
 */
sealed class NavigationDestination(
    val route: String,
    val arguments: List<String> = emptyList()
) {
    object Splash : NavigationDestination(Routes.SPLASH)
    object Auth : NavigationDestination(Routes.AUTH)
    object Login : NavigationDestination(Routes.LOGIN)
    object Register : NavigationDestination(Routes.REGISTER)
    object Home : NavigationDestination(Routes.HOME)
    object Profile : NavigationDestination(Routes.PROFILE)

    object Company : NavigationDestination(
        route = Routes.COMPANY,
        arguments = listOf(Constants.ARG_COMPANY_NAME)
    )

    object WrestlerDetail : NavigationDestination(
        route = Routes.WRESTLER_DETAIL,
        arguments = listOf(Constants.ARG_WRESTLER_ID)
    )

    object EventDetail : NavigationDestination(
        route = Routes.EVENT_DETAIL,
        arguments = listOf(Constants.ARG_EVENT_ID)
    )

    // Admin routes
    object AdminDashboard : NavigationDestination(Routes.ADMIN_DASHBOARD)
    object AdminUsers : NavigationDestination(Routes.ADMIN_USERS)
    object AdminWrestlers : NavigationDestination(Routes.ADMIN_WRESTLERS)
    object AdminEvents : NavigationDestination(Routes.ADMIN_EVENTS)
    object AdminComments : NavigationDestination(Routes.ADMIN_COMMENTS)
}

