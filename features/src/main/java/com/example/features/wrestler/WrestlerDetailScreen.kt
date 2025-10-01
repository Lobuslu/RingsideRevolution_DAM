package com.example.features.wrestler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.LoadingState
import components.ErrorState
import components.RingsideButton
import components.RingsideOutlinedButton

@Composable
fun WrestlerDetailScreen(
    wrestlerId: String,
    onNavigateBack: () -> Unit,
    viewModel: WrestlerDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(wrestlerId) {
        viewModel.loadWrestler(wrestlerId)
    }

    when {
        uiState.isLoading -> {
            LoadingState(message = "Cargando luchador...")
        }

        uiState.error != null -> {
            ErrorState(
                message = uiState.error!!,
                onRetry = { viewModel.loadWrestler(wrestlerId) }
            )
        }

        uiState.wrestler != null -> {
            WrestlerDetailContent(
                wrestler = uiState.wrestler!!,
                onNavigateBack = onNavigateBack,
                onFollowToggle = { viewModel.toggleFollow() },
                isFollowing = uiState.isFollowing
            )
        }

        else -> {
            ErrorState(
                message = "Luchador no encontrado",
                onRetry = { onNavigateBack() }
            )
        }
    }
}

@Composable
private fun WrestlerDetailContent(
    wrestler: com.example.ringsiderevolution.data.entities.Wrestler,
    onNavigateBack: () -> Unit,
    onFollowToggle: () -> Unit,
    isFollowing: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header con foto y acciones
        WrestlerHeader(
            wrestler = wrestler,
            onNavigateBack = onNavigateBack,
            onFollowToggle = onFollowToggle,
            isFollowing = isFollowing
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Contenido principal
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Información básica
            BasicInfoCard(wrestler = wrestler)

            // Características físicas
            if (!wrestler.height.isNullOrBlank() || !wrestler.weight.isNullOrBlank()) {
                PhysicalStatsCard(wrestler = wrestler)
            }

            // Información de carrera
            CareerInfoCard(wrestler = wrestler)

            // Biografía
            if (!wrestler.biography.isNullOrBlank()) {
                BiographyCard(wrestler = wrestler)
            }

            // Campeonatos
            if (!wrestler.championships.isNullOrBlank()) {
                ChampionshipsCard(wrestler = wrestler)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun WrestlerHeader(
    wrestler: com.example.ringsiderevolution.data.entities.Wrestler,
    onNavigateBack: () -> Unit,
    onFollowToggle: () -> Unit,
    isFollowing: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large.copy(
            topStart = androidx.compose.foundation.shape.CornerSize(0.dp),
            topEnd = androidx.compose.foundation.shape.CornerSize(0.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Barra superior con botón de volver
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row {
                    IconButton(onClick = { /* TODO: Compartir */ }) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Compartir"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Foto del luchador
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                if (wrestler.hasImage()) {
                    // TODO: Implementar AsyncImage cuando tengas imágenes
                    Text(
                        text = wrestler.name.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = wrestler.name.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nombre del luchador
            Text(
                text = wrestler.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Nombre real (si existe)
            if (!wrestler.realName.isNullOrBlank()) {
                Text(
                    text = wrestler.realName!!,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Empresa y estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                // Empresa
                Surface(
                    color = getCompanyColor(wrestler.companyId),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = wrestler.companyId,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Marca (si existe)
                wrestler.brand?.let { brand ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = brand,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Estado activo/retirado
                Surface(
                    color = if (wrestler.isActive) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (wrestler.isActive) "Activo" else "Retirado",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botón de seguir
            RingsideButton(
                text = if (isFollowing) "Siguiendo" else "Seguir",
                onClick = onFollowToggle,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BasicInfoCard(wrestler: com.example.ringsiderevolution.data.entities.Wrestler) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Información Básica",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            wrestler.birthPlace?.let { birthPlace ->
                InfoRow(
                    icon = Icons.Default.LocationOn,
                    label = "Lugar de Nacimiento",
                    value = birthPlace
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            wrestler.debutDate?.let { debut ->
                InfoRow(
                    icon = Icons.Default.CalendarToday,
                    label = "Debut",
                    value = debut
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            wrestler.specialMove?.let { move ->
                InfoRow(
                    icon = Icons.Default.SportsMma,
                    label = "Movimiento Especial",
                    value = move
                )
            }
        }
    }
}

@Composable
private fun PhysicalStatsCard(wrestler: com.example.ringsiderevolution.data.entities.Wrestler) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Características Físicas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                wrestler.height?.let { height ->
                    StatItem(
                        icon = Icons.Default.Height,
                        label = "Altura",
                        value = height
                    )
                }

                wrestler.weight?.let { weight ->
                    StatItem(
                        icon = Icons.Default.FitnessCenter,
                        label = "Peso",
                        value = weight
                    )
                }
            }
        }
    }
}

@Composable
private fun CareerInfoCard(wrestler: com.example.ringsiderevolution.data.entities.Wrestler) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Información de Carrera",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Default.Business,
                label = "Empresa",
                value = wrestler.companyId
            )

            wrestler.brand?.let { brand ->
                Spacer(modifier = Modifier.height(8.dp))
                InfoRow(
                    icon = Icons.Default.Label,
                    label = "Marca",
                    value = brand
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(
                icon = Icons.Default.People,
                label = "Seguidores",
                value = "${wrestler.followersCount}"
            )
        }
    }
}

@Composable
private fun BiographyCard(wrestler: com.example.ringsiderevolution.data.entities.Wrestler) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Biografía",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = wrestler.biography!!,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
            )
        }
    }
}

@Composable
private fun ChampionshipsCard(wrestler: com.example.ringsiderevolution.data.entities.Wrestler) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFD700) // Dorado
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Campeonatos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = wrestler.championships!!,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun getCompanyColor(companyId: String): Color {
    return when (companyId) {
        "WWE" -> Color(0xFFFFD700) // Dorado
        "AEW" -> Color(0xFF000000) // Negro
        "CMLL" -> Color(0xFFFF0000) // Rojo
        "AAA" -> Color(0xFF0066CC) // Azul
        else -> Color(0xFF9E9E9E) // Gris
    }
}