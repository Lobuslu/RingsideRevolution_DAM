package navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.ui.navigation.BottomNavItem
import com.example.ui.navigation.BottomNavigationItems
import com.example.ui.navigation.getLocalizedTitle

/**
 * Bottom Navigation Bar principal de Ringside Revolution
 * Implementa la navegación entre las pantallas principales
 */
@Composable
fun RingsideNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determinar que items mostrar según el tipo de usuario
    val navigationItems = if (isAdmin) {
        BottomNavigationItems.adminItems
    } else {
        BottomNavigationItems.items
    }

    // Solo mostrar navegacion en rutas apropiadas
    if (BottomNavigationItems.shouldShowBottomNav(currentDestination?.route)) {
        NavigationBar(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            navigationItems.forEach { item ->
                RingsideNavigationBarItem(
                    item = item,
                    currentDestination = currentDestination,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            // Evitar múltiples copias de la misma pantalla
                            launchSingleTop = true
                            // Restaurar estado cuando volvemos a una pantalla previamente visitada
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

/**
 * Item individual de la barra de navegación
 */
@Composable
private fun RowScope.RingsideNavigationBarItem(
    item: BottomNavItem,
    currentDestination: NavDestination?,
    onClick: () -> Unit
) {
    val selected = currentDestination?.hierarchy?.any {
        it.route?.startsWith(item.route.split("/").first()) == true
    } == true

    NavigationBarItem(
        icon = {
            NavigationIcon(
                item = item,
                selected = selected
            )
        },
        label = {
            Text(
                text = item.getLocalizedTitle(),
                style = MaterialTheme.typography.labelSmall
            )
        },
        selected = selected,
        onClick = onClick,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
        )
    )
}

/**
 * Icono de navegación con soporte para badges y estados
 */
@Composable
private fun NavigationIcon(
    item: BottomNavItem,
    selected: Boolean
) {
    Box {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.icon,
            contentDescription = item.getLocalizedTitle()
        )

        // Badge para notificaciones
        if (item.badgeCount != null && item.badgeCount > 0) {
            Badge(
                modifier = Modifier.offset(x = 12.dp, y = (-4).dp),
                containerColor = Color.Red,
                contentColor = Color.White
            ) {
                Text(
                    text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        } else if (item.hasNews) {
            Badge(
                modifier = Modifier.offset(x = 12.dp, y = (-4).dp),
                containerColor = Color.Red
            )
        }
    }
}

/**
 * Navigation Rail para tablets en orientación landscape
 */
@Composable
fun RingsideNavigationRail(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigationItems = if (isAdmin) {
        BottomNavigationItems.adminItems
    } else {
        BottomNavigationItems.items
    }

    if (BottomNavigationItems.shouldShowBottomNav(currentDestination?.route)) {
        NavigationRail(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Spacer(modifier = Modifier.weight(1f))

            navigationItems.forEach { item ->
                val selected = currentDestination?.hierarchy?.any {
                    it.route?.startsWith(item.route.split("/").first()) == true
                } == true

                NavigationRailItem(
                    icon = {
                        NavigationIcon(
                            item = item,
                            selected = selected
                        )
                    },
                    label = {
                        Text(
                            text = item.getLocalizedTitle(),
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Navigation Drawer para pantallas más grandes o navegación avanzada
 */
@Composable
fun RingsideNavigationDrawer(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
    onCloseDrawer: () -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigationItems = if (isAdmin) {
        BottomNavigationItems.adminItems
    } else {
        BottomNavigationItems.items
    }

    ModalDrawerSheet(
        modifier = modifier,
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = if (isAdmin) "Panel Admin" else "Ringside Revolution",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Items de navegación
            navigationItems.forEach { item ->
                val selected = currentDestination?.hierarchy?.any {
                    it.route?.startsWith(item.route.split("/").first()) == true
                } == true

                NavigationDrawerItem(
                    icon = {
                        NavigationIcon(
                            item = item,
                            selected = selected
                        )
                    },
                    label = {
                        Text(item.getLocalizedTitle())
                    },
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        onCloseDrawer()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    }
}

/**
 * Componente de navegación adaptativa que cambia según el tamaño de pantalla
 */
@Composable
fun AdaptiveRingsideNavigation(
    navController: NavHostController,
    isAdmin: Boolean = false,
    windowSizeClass: WindowSizeClass = WindowSizeClass.Compact
) {
    when (windowSizeClass) {
        WindowSizeClass.Compact -> {
            RingsideNavigation(
                navController = navController,
                isAdmin = isAdmin
            )
        }
        WindowSizeClass.Medium -> {
            RingsideNavigationRail(
                navController = navController,
                isAdmin = isAdmin
            )
        }
        WindowSizeClass.Expanded -> {
            PermanentDrawerSheet {
                RingsideNavigationDrawer(
                    navController = navController,
                    isAdmin = isAdmin
                )
            }
        }
    }
}

/**
 * Clases de tamaño de ventana para navegación adaptativa
 */
enum class WindowSizeClass {
    Compact,
    Medium,
    Expanded
}

/**
 * Determina la clase de tamaño basada en el ancho de pantalla
 */
@Composable
fun calculateWindowSizeClass(): WindowSizeClass {
    val windowSize = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    return when {
        windowSize < 600 -> WindowSizeClass.Compact
        windowSize < 840 -> WindowSizeClass.Medium
        else -> WindowSizeClass.Expanded
    }
}