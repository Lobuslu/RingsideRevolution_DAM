package com.example.features.events

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ringsiderevolution.data.entities.Comment
import com.example.ui.components.*
import com.example.ringsiderevolution.utils.DateUtils
import components.ErrorState
import components.LoadingState
import components.SmallErrorMessage
import components.SmallLoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    eventId: String,
    onNavigateBack: () -> Unit,
    viewModel: EventDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(eventId) {
        viewModel.loadEvent(eventId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalles del Evento", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when {
                uiState.isLoading -> LoadingState(message = "Cargando evento...")
                uiState.error != null -> ErrorState(message = uiState.error!!, onRetry = { viewModel.loadEvent(eventId) })
                uiState.event != null -> EventDetailContent(
                    event = uiState.event!!,
                    onFollowEvent = { viewModel.followEvent(eventId) },
                    onShareEvent = { viewModel.shareEvent(eventId) }
                )
            }
        }
    }
}

@Composable
private fun EventDetailContent(
    event: EventDetail,
    onFollowEvent: () -> Unit,
    onShareEvent: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { EventHeaderSection(event = event) }
        item { EventInfoSection(event = event) }

        if (event.description?.isNotBlank() == true) {
            item { EventDescriptionSection(description = event.description) }
        }

        item { EventActionsSection(onFollowEvent = onFollowEvent, onShareEvent = onShareEvent) }

        if (event.participatingWrestlers.isNotEmpty()) {
            item { ParticipatingWrestlersSection(wrestlers = event.participatingWrestlers) }
        }

        item { CommentsSection(eventId = event.id) }
    }
}

@Composable
private fun EventHeaderSection(event: EventDetail) {
    RingsideElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = event.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.brand ?: event.companyId,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                color = when (event.status) {
                    "UPCOMING" -> MaterialTheme.colorScheme.primary
                    "LIVE" -> Color(0xFFE53935)
                    "FINISHED" -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = event.getStatusText(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun EventInfoSection(event: EventDetail) {
    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            InfoRow(icon = Icons.Default.DateRange, text = DateUtils.formatTimestampDateTime(event.date))
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.AddLocationAlt, text = event.location ?: "Ubicación no especificada")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.Business, text = event.venue ?: "Venue no especificado")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.Group, text = "${event.commentsCount} seguidores")
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun EventDescriptionSection(description: String) {
    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(text = "Descripción", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.2)
        }
    }
}

@Composable
private fun EventActionsSection(onFollowEvent: () -> Unit, onShareEvent: () -> Unit) {
    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ActionButton(icon = Icons.Default.Favorite, text = "Seguir", onClick = onFollowEvent)
            ActionButton(icon = Icons.Default.Share, text = "Compartir", onClick = onShareEvent)
        }
    }
}

@Composable
private fun ActionButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(imageVector = icon, contentDescription = text, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun ParticipatingWrestlersSection(wrestlers: List<EventWrestler>) {
    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(text = "Luchadores Participantes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(wrestlers) { wrestler -> WrestlerChip(wrestler = wrestler) }
            }
        }
    }
}

@Composable
private fun WrestlerChip(wrestler: EventWrestler) {
    RingsideCard(modifier = Modifier.width(120.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = wrestler.name.take(2).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = wrestler.name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (wrestler.isChampion) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(color = Color(0xFFFFD700), shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = "CAMPEÓN",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentsSection(eventId: String) {
    val commentViewModel: CommentViewModel = hiltViewModel()

    LaunchedEffect(eventId) {
        commentViewModel.loadCommentsForEvent(eventId)
    }

    val comments by commentViewModel.mainComments.collectAsStateWithLifecycle()
    val isLoading by commentViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by commentViewModel.errorMessage.collectAsStateWithLifecycle()

    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(text = "Comentarios (${comments.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> SmallLoadingIndicator(modifier = Modifier.height(100.dp))
                errorMessage != null -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    SmallErrorMessage(message = errorMessage ?: "Error al cargar comentarios", modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { commentViewModel.clearErrorMessage() }) { Text("Reintentar") }
                }
                else -> CommentList(
                    comments = comments,
                    onAddComment = { content -> commentViewModel.addComment(eventId, content) },
                    onLikeComment = { commentId -> commentViewModel.likeComment(commentId) }
                )
            }
        }
    }
}

@Composable
private fun CommentList(
    comments: List<Comment>,
    onAddComment: (String) -> Unit,
    onLikeComment: (String) -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        AddCommentBox(
            commentText = newCommentText,
            onCommentTextChange = { newCommentText = it },
            onAddComment = {
                if (newCommentText.isNotBlank()) {
                    onAddComment(newCommentText)
                    newCommentText = ""
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        val mainComments = comments.filter { it.isMainComment() }

        if (mainComments.isNotEmpty()) {
            // ✅ SOLUCIÓN: Usar LazyColumn con altura fija
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp), // ✅ Altura máxima fija
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mainComments, key = { it.id }) { comment ->
                    CommentItem(
                        comment = comment,
                        onLike = { onLikeComment(comment.id) }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay comentarios aún. ¡Sé el primero en comentar!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AddCommentBox(commentText: String, onCommentTextChange: (String) -> Unit, onAddComment: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Agregar comentario", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = onCommentTextChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe tu comentario...") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    maxLines = 3,
                    singleLine = false
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onAddComment, enabled = commentText.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Enviar comentario",
                        tint = if (commentText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItem(comment: Comment, onLike: () -> Unit) {
    RingsideCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = comment.userDisplayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(text = formatCommentDate(comment.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onLike() }) {
                    Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "Me gusta", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = comment.likesCount.toString(), style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
            if (comment.isEdited) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "(editado)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (comment.repliesCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${comment.repliesCount} ${if (comment.repliesCount == 1) "respuesta" else "respuestas"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun formatCommentDate(timestamp: Long): String {
    return DateUtils.formatTimestampDateTime(timestamp)
}

// Data classes optimizadas con la entidad real
data class EventDetail(
    val id: String,
    val name: String,
    val description: String?,
    val location: String?,
    val venue: String?,
    val date: Long,
    val status: String,
    val companyId: String,
    val brand: String?,
    val isMainEvent: Boolean = false,
    val commentsCount: Int = 0,
    val participatingWrestlers: List<EventWrestler> = emptyList()
) {
    // Usar el método real de la entidad Event
    fun getStatusText(): String = when (status) {
        "UPCOMING" -> "Próximo"
        "LIVE" -> "En Vivo"
        "FINISHED" -> "Terminado"
        else -> "Desconocido"
    }
}

data class EventWrestler(
    val id: String,
    val name: String,
    val brand: String?,
    val isChampion: Boolean = false
)