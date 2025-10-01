package com.example.ringsiderevolution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.features.admin.AdminScreen
import com.example.features.admin.comments.CommentsManagementScreen
import com.example.features.admin.events.AddEventScreen
import com.example.features.admin.users.UsersManagementScreen
import com.example.features.admin.wrestlers.AddWrestlerScreen
import com.example.features.auth.AuthScreen
import com.example.features.companies.CompaniesScreen
import com.example.features.events.EventDetailScreen
import com.example.features.profile.ProfileScreen
import com.example.features.splash.SplashScreen
import com.example.features.wrestler.WrestlerDetailScreen
import com.example.ui.navigation.Routes
import com.example.ui.theme.RingsideRevolutionTheme
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import navigation.RingsideNavigation

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RingsideRevolutionTheme {
                MainContent()
            }
        }
    }
}

@Composable
private fun MainContent() {
    val navController = rememberNavController()

    // Obtenemos la ruta actual para saber en que pantalla estamos
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val shouldShowBottomBar = currentRoute in listOf(
        Routes.HOME,
        Routes.PROFILE,
        "search",
        "schedule",
        "notifications"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (shouldShowBottomBar) {
                RingsideNavigation(
                    navController = navController,
                    isAdmin = false // TODO: Hacer dinámico basado en el usuario actual
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH, // Correcto, siempre iniciamos en Splash.
            modifier = Modifier.padding(paddingValues)
        ) {

            composable(Routes.SPLASH) {
                SplashScreen(
                    onNavigateToLogin = {
                        // Aquí está la lógica de sesión que pediste.
                        // Comprueba directamente si hay un usuario en Firebase.
                        val currentUser = FirebaseAuth.getInstance().currentUser
                        val destination = if (currentUser != null) {
                            // Si hay usuario, vamos al Home.
                            Routes.HOME
                        } else {
                            // Si no, vamos a la pantalla de autenticación.
                            Routes.AUTH
                        }
                        navController.navigate(destination) {
                            // Borramos la pantalla de Splash del historial de navegación.
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            // Auth Screen - Punto de entrada directo
            composable(Routes.AUTH) {
                AuthScreen(
                    onNavigateToHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
                )
            }

            // Home - CompaniesScreen
            composable(Routes.HOME) {
                CompaniesScreen(
                    onNavigateToEvent = { eventId ->
                        navController.navigate("event/$eventId")
                    },
                    onNavigateToWrestler = { wrestlerId ->
                        navController.navigate("wrestler/$wrestlerId")
                    }
                )
            }

            // Profile Screen
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onNavigateToAuth = {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onNavigateToComments = {
                    },
                    onNavigateToAdmin = {
                        navController.navigate(Routes.ADMIN_DASHBOARD)
                    }
                )
            }

            // ========== RUTAS DE ADMINISTRACIÓN ==========
            composable(Routes.ADMIN_DASHBOARD) {
                AdminScreen(
                    onNavigateToUsers = { navController.navigate(Routes.ADMIN_USERS) },
                    onNavigateToAddWrestler = { navController.navigate(Routes.ADMIN_WRESTLERS) },
                    onNavigateToAddEvent = { navController.navigate(Routes.ADMIN_EVENTS) },
                    onNavigateToManageWrestlers = { navController.navigate(Routes.ADMIN_WRESTLERS) },
                    onNavigateToManageEvents = { navController.navigate(Routes.ADMIN_EVENTS) },
                    onNavigateToComments = { navController.navigate(Routes.ADMIN_COMMENTS) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_EVENTS) {
                AddEventScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onEventCreated = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_WRESTLERS) {
                AddWrestlerScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onWrestlerCreated = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_USERS) {
                UsersManagementScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(Routes.ADMIN_COMMENTS) {
                CommentsManagementScreen(onNavigateBack = { navController.popBackStack() })
            }

            // Pantallas temporales del bottom navigation
            composable("search") {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(contentAlignment = Alignment.Center) { Text("Búsqueda - En desarrollo") }
                }
            }

            composable("schedule") {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(contentAlignment = Alignment.Center) { Text("Horarios - En desarrollo") }
                }
            }

            composable("notifications") {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(contentAlignment = Alignment.Center) { Text("Notificaciones - En desarrollo") }
                }
            }

            // Rutas con parámetros
            composable(
                route = "event/{eventId}",
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
                EventDetailScreen(
                    eventId = eventId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "wrestler/{wrestlerId}",
                arguments = listOf(navArgument("wrestlerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val wrestlerId = backStackEntry.arguments?.getString("wrestlerId") ?: ""
                WrestlerDetailScreen(
                    wrestlerId = wrestlerId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}