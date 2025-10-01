package com.example.features.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ui.components.RingsideCard
import com.example.ui.components.RingsideElevatedCard
import components.RingsideButton
import components.RingsideOutlinedButton
import components.LoadingState
import components.ErrorState

/**
 * Pantalla principal del panel de administrador
 * Dashboard con estadísticas y acciones de gestión
 */
@Composable
fun AdminScreen(
    onNavigateToUsers: () -> Unit,
    onNavigateToAddWrestler: () -> Unit,
    onNavigateToAddEvent: () -> Unit,
    onNavigateToManageWrestlers: () -> Unit,
    onNavigateToManageEvents: () -> Unit,
    onNavigateToComments: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel() // ✅ CORREGIDO: hiltViewModel() en lugar de viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadAdminData()
    }

    when {
        uiState.isLoading -> {
            LoadingState(message = "Cargando panel de administrador...")
        }

        uiState.error != null -> {
            ErrorState(
                message = uiState.error!!,
                onRetry = { viewModel.loadAdminData() }
            )
        }

        else -> {
            AdminContent(
                uiState = uiState,
                onNavigateToUsers = onNavigateToUsers,
                onNavigateToAddWrestler = onNavigateToAddWrestler,
                onNavigateToAddEvent = onNavigateToAddEvent,
                onNavigateToManageWrestlers = onNavigateToManageWrestlers,
                onNavigateToManageEvents = onNavigateToManageEvents,
                onNavigateToComments = onNavigateToComments,
                onNavigateBack = onNavigateBack,
                onRefresh = viewModel::refresh
            )
        }
    }
}

@Composable
private fun AdminContent(
    uiState: AdminUiState,
    onNavigateToUsers: () -> Unit,
    onNavigateToAddWrestler: () -> Unit,
    onNavigateToAddEvent: () -> Unit,
    onNavigateToManageWrestlers: () -> Unit,
    onNavigateToManageEvents: () -> Unit,
    onNavigateToComments: () -> Unit,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header del panel
        item {
            AdminHeader(onNavigateBack = onNavigateBack)
        }

        // Estadísticas generales
        item {
            AdminStatsSection(stats = uiState.generalStats)
        }

        // Acciones rápidas principales
        item {
            QuickActionsSection(
                onNavigateToAddEvent = onNavigateToAddEvent,
                onNavigateToAddWrestler = onNavigateToAddWrestler,
                onNavigateToManageEvents = onNavigateToManageEvents,
                onNavigateToManageWrestlers = onNavigateToManageWrestlers
            )
        }

        // Acciones de gestión
        item {
            ManagementActionsSection(
                onNavigateToUsers = onNavigateToUsers,
                onNavigateToComments = onNavigateToComments
            )
        }

        // Actividad reciente
        item {
            RecentActivitySection(
                recentUsers = uiState.recentUsers,
                recentComments = uiState.recentComments,
                onNavigateToUsers = onNavigateToUsers,
                onNavigateToComments = onNavigateToComments
            )
        }

        // Comentarios reportados
        if (uiState.reportedComments.isNotEmpty()) {
            item {
                ReportedCommentsSection(
                    reportedComments = uiState.reportedComments,
                    onNavigateToComments = onNavigateToComments
                )
            }
        }

        // Controles del sistema
        item {
            SystemControlsSection(onRefresh = onRefresh)
        }

        // Espaciado para bottom navigation
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun AdminHeader(onNavigateBack: () -> Unit) {
    RingsideElevatedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("← Volver")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Panel de Administrador",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Gestión de Ringside Revolution",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "ADMIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatsSection(stats: AdminGeneralStats?) {
    RingsideCard {
        Column {
            Text(
                text = "Estadísticas Generales",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (stats != null) {
                // Primera fila de stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AdminStatItem(
                        value = stats.totalUsers.toString(),
                        label = "Usuarios",
                        color = Color(0xFF2196F3)
                    )

                    AdminStatItem(
                        value = stats.totalWrestlers.toString(),
                        label = "Luchadores",
                        color = Color(0xFF4CAF50)
                    )

                    AdminStatItem(
                        value = stats.totalEvents.toString(),
                        label = "Eventos",
                        color = Color(0xFFFF9800)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Segunda fila de stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AdminStatItem(
                        value = stats.totalComments.toString(),
                        label = "Comentarios",
                        color = Color(0xFF9C27B0)
                    )

                    AdminStatItem(
                        value = stats.reportedComments.toString(),
                        label = "Reportados",
                        color = Color(0xFFF44336)
                    )

                    AdminStatItem(
                        value = stats.activeCompanies.toString(),
                        label = "Empresas",
                        color = Color(0xFF607D8B)
                    )
                }
            } else {
                // Loading skeleton
                repeat(2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) {
                            AdminStatItemSkeleton()
                        }
                    }
                    if (it == 0) Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AdminStatItem(
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AdminStatItemSkeleton() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .width(60.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        )
    }
}

@Composable
private fun QuickActionsSection(
    onNavigateToAddEvent: () -> Unit,
    onNavigateToAddWrestler: () -> Unit,
    onNavigateToManageEvents: () -> Unit,
    onNavigateToManageWrestlers: () -> Unit
) {
    RingsideCard {
        Column {
            Text(
                text = "Agregar Contenido",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RingsideButton(
                    text = "Agregar Evento",
                    onClick = onNavigateToAddEvent,
                    modifier = Modifier.weight(1f)
                )

                RingsideButton(
                    text = "Agregar Luchador",
                    onClick = onNavigateToAddWrestler,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RingsideOutlinedButton(
                    text = "Gestionar Eventos",
                    onClick = onNavigateToManageEvents,
                    modifier = Modifier.weight(1f)
                )

                RingsideOutlinedButton(
                    text = "Gestionar Luchadores",
                    onClick = onNavigateToManageWrestlers,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ManagementActionsSection(
    onNavigateToUsers: () -> Unit,
    onNavigateToComments: () -> Unit
) {
    RingsideCard {
        Column {
            Text(
                text = "Gestión y Moderación",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    title = "Gestionar Usuarios",
                    onClick = onNavigateToUsers,
                    modifier = Modifier.weight(1f)
                )

                QuickActionButton(
                    title = "Moderar Comentarios",
                    onClick = onNavigateToComments,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = ButtonDefaults.outlinedButtonBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = title.take(1),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentActivitySection(
    recentUsers: List<AdminUser>,
    recentComments: List<AdminComment>,
    onNavigateToUsers: () -> Unit,
    onNavigateToComments: () -> Unit
) {
    RingsideCard {
        Column {
            Text(
                text = "Actividad Reciente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Usuarios recientes
            if (recentUsers.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nuevos Usuarios",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )

                    TextButton(onClick = onNavigateToUsers) {
                        Text("Ver todos")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentUsers.take(5)) { user ->
                        RecentUserItem(user = user)
                    }
                }
            }

            if (recentUsers.isNotEmpty() && recentComments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Comentarios recientes
            if (recentComments.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comentarios Recientes",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )

                    TextButton(onClick = onNavigateToComments) {
                        Text("Ver todos")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                recentComments.take(3).forEach { comment ->
                    RecentCommentItem(comment = comment)
                    if (comment != recentComments.take(3).last()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentUserItem(user: AdminUser) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .width(80.dp)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = user.displayName,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RecentCommentItem(comment: AdminComment) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.Comment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = comment.userDisplayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReportedCommentsSection(
    reportedComments: List<AdminComment>,
    onNavigateToComments: () -> Unit
) {
    RingsideCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Comentarios Reportados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${reportedComments.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            reportedComments.take(2).forEach { comment ->
                ReportedCommentItem(comment = comment)
                if (comment != reportedComments.take(2).last()) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (reportedComments.size > 2) {
                Spacer(modifier = Modifier.height(12.dp))

                RingsideButton(
                    text = "Ver todos los reportes (${reportedComments.size})",
                    onClick = onNavigateToComments,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ReportedCommentItem(comment: AdminComment) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comment.userDisplayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )

                Surface(
                    color = MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "REPORTADO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SystemControlsSection(onRefresh: () -> Unit) {
    RingsideCard {
        Column {
            Text(
                text = "Controles del Sistema",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RingsideOutlinedButton(
                    text = "Actualizar Datos",
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f)
                )

                RingsideOutlinedButton(
                    text = "Sincronizar",
                    onClick = { /* TODO: Implementar sincronización */ },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}