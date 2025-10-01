package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class para representar un item de navegación inferior
 */
data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val hasNews: Boolean = false,
    val badgeCount: Int? = null
)

/**
 * Items de navegación inferior de la aplicación
 * Basado en las referencias de Wrestle Universe
 */
object BottomNavigationItems {

    val items = listOf(
        BottomNavItem(
            route = Routes.HOME,
            title = "Home",
            icon = Icons.Default.Home,
            selectedIcon = Icons.Filled.Home
        ),

        BottomNavItem(
            route = "search",
            title = "Search",
            icon = Icons.Default.Search,
            selectedIcon = Icons.Filled.Search
        ),

        BottomNavItem(
            route = "schedule",
            title = "Schedule",
            icon = Icons.Default.DateRange,
            selectedIcon = Icons.Filled.DateRange
        ),

        BottomNavItem(
            route = "notifications",
            title = "Notification",
            icon = Icons.Default.Notifications,
            selectedIcon = Icons.Filled.Notifications,
            hasNews = true // Puede mostrar badge de notificaciones
        ),

        BottomNavItem(
            route = Routes.PROFILE,
            title = "My Page",
            icon = Icons.Default.Person,
            selectedIcon = Icons.Filled.Person
        )
    )

    /**
     * Obtiene un item por ruta
     */
    fun getItemByRoute(route: String): BottomNavItem? {
        return items.find { it.route == route }
    }

    /**
     * Verifica si una ruta debe mostrar el bottom navigation
     */
    fun shouldShowBottomNav(currentRoute: String?): Boolean {
        return when (currentRoute) {
            Routes.SPLASH -> false
            Routes.AUTH -> false
            Routes.LOGIN -> false
            Routes.REGISTER -> false
            null -> false
            else -> {
                !currentRoute.startsWith("admin/") &&
                        !currentRoute.contains("fullscreen")
            }
        }
    }

    /**
     * Obtiene la ruta del home según el usuario
     */
    fun getHomeRoute(isAdmin: Boolean): String {
        return if (isAdmin) {
            Routes.ADMIN_DASHBOARD
        } else {
            Routes.HOME
        }
    }

    /**
     * Items específicos para admin
     */
    val adminItems = listOf(
        BottomNavItem(
            route = Routes.ADMIN_DASHBOARD,
            title = "Dashboard",
            icon = Icons.Default.Dashboard
        ),

        BottomNavItem(
            route = Routes.ADMIN_USERS,
            title = "Users",
            icon = Icons.Default.People
        ),

        BottomNavItem(
            route = Routes.ADMIN_WRESTLERS,
            title = "Wrestlers",
            icon = Icons.Default.SportsKabaddi
        ),

        BottomNavItem(
            route = Routes.ADMIN_EVENTS,
            title = "Events",
            icon = Icons.Default.Event
        ),

        BottomNavItem(
            route = Routes.ADMIN_COMMENTS,
            title = "Comments",
            icon = Icons.Default.Comment
        )
    )
}

/**
 * Extensión para obtener el título localizado
 */
fun BottomNavItem.getLocalizedTitle(): String {
    return when (this.title) {
        "Home" -> "Inicio"
        "Search" -> "Buscar"
        "Schedule" -> "Horarios"
        "Notification" -> "Notificaciones"
        "My Page" -> "Mi Página"
        "Dashboard" -> "Panel"
        "Users" -> "Usuarios"
        "Wrestlers" -> "Luchadores"
        "Events" -> "Eventos"
        "Comments" -> "Comentarios"
        else -> this.title
    }
}