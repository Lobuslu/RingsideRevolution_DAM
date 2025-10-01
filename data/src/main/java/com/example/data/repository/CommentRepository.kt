package com.example.ringsiderevolution.data.repository

import com.example.ringsiderevolution.data.dao.CommentDAO
import com.example.ringsiderevolution.data.entities.Comment
import com.example.ringsiderevolution.data.entities.User
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import com.example.ringsiderevolution.utils.Constants
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para operaciones de comentarios
 * Coordina datos entre Room (local) y Firebase (remoto)
 */
@Singleton
class CommentRepository @Inject constructor(
    private val commentDAO: CommentDAO,
    private val firestoreService: FirebaseFirestoreService
) {

    // ===== CONSULTAS BÁSICAS =====

    /**
     * Obtener comentario por ID
     */
    suspend fun getCommentById(commentId: String): Comment? {
        // Primero buscar en local
        val localComment = commentDAO.getCommentById(commentId)
        if (localComment != null) {
            return localComment
        }
        // Si no está local, buscar en Firebase
        return null
    }

    /**
     * Obtener comentario por ID (Flow reactivo)
     */
    fun getCommentByIdFlow(commentId: String): Flow<Comment?> {
        return commentDAO.getCommentByIdFlow(commentId)
    }

    /**
     * Obtener todos los comentarios
     */
    fun getAllComments(): Flow<List<Comment>> {
        return commentDAO.getAllComments()
    }

    /**
     * Obtener todos los comentarios (versión suspend)
     */
    suspend fun getAllCommentsList(): List<Comment> {
        return commentDAO.getAllCommentsList()
    }

    // ===== CONSULTAS POR EVENTO =====

    /**
     * Obtener todos los comentarios de un evento
     */
    fun getCommentsByEvent(eventId: String): Flow<List<Comment>> {
        return commentDAO.getCommentsByEvent(eventId)
    }

    /**
     * Obtener comentarios principales de un evento (no respuestas)
     */
    fun getMainCommentsByEvent(eventId: String): Flow<List<Comment>> {
        return commentDAO.getMainCommentsByEvent(eventId)
    }

    /**
     * Obtener respuestas de un comentario específico
     */
    fun getRepliesByComment(commentId: String): Flow<List<Comment>> {
        return commentDAO.getRepliesByComment(commentId)
    }

    /**
     * Cargar comentarios de un evento desde Firebase
     */
    suspend fun loadCommentsByEventFromRemote(eventId: String): Result<Unit> {
        return firestoreService.getCommentsByEvent(eventId).fold(
            onSuccess = { comments ->
                // Guardar en local para cache
                comments.forEach { comment ->
                    commentDAO.insertComment(comment)
                }
                Result.success(Unit)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    // ===== CONSULTAS POR USUARIO =====

    /**
     * Obtener todos los comentarios de un usuario
     */
    fun getCommentsByUser(userId: String): Flow<List<Comment>> {
        return commentDAO.getCommentsByUser(userId)
    }

    /**
     * Obtener comentarios de un usuario por evento específico
     */
    fun getUserCommentsByEvent(userId: String, eventId: String): Flow<List<Comment>> {
        return commentDAO.getUserCommentsByEvent(userId, eventId)
    }

    /**
     * Obtener comentarios de un usuario filtrados por empresa
     */
    fun getUserCommentsByCompany(userId: String, companyId: String): Flow<List<Comment>> {
        return commentDAO.getUserCommentsByCompany(userId, companyId)
    }

    // ===== OPERACIONES DE CREACIÓN =====

    /**
     * Crear nuevo comentario
     */
    suspend fun createComment(
        userId: String,
        eventId: String,
        content: String,
        userDisplayName: String,
        userProfileImageUrl: String? = null,
        parentCommentId: String? = null
    ): Result<String> {
        return try {
            // Validar contenido
            if (content.trim().isBlank() || content.length > Constants.MAX_COMMENT_LENGTH) {
                return Result.failure(Exception("Contenido del comentario inválido"))
            }

            val commentId = generateCommentId()
            val comment = Comment(
                id = commentId,
                userId = userId,
                eventId = eventId,
                content = content.trim(),
                userDisplayName = userDisplayName,
                userProfileImageUrl = userProfileImageUrl,
                parentCommentId = parentCommentId,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Guardar en Firebase
            firestoreService.saveComment(comment).getOrThrow()

            // Guardar en local
            commentDAO.insertComment(comment)

            // Si es una respuesta, incrementar contador del comentario padre
            parentCommentId?.let {
                incrementRepliesCount(it)
            }

            Result.success(commentId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Crear respuesta a un comentario
     */
    suspend fun replyToComment(
        userId: String,
        parentCommentId: String,
        content: String,
        userDisplayName: String,
        userProfileImageUrl: String? = null
    ): Result<String> {
        // Obtener el comentario padre para extraer eventId
        val parentComment = getCommentById(parentCommentId)
            ?: return Result.failure(Exception("Comentario padre no encontrado"))

        return createComment(
            userId = userId,
            eventId = parentComment.eventId,
            content = content,
            userDisplayName = userDisplayName,
            userProfileImageUrl = userProfileImageUrl,
            parentCommentId = parentCommentId
        )
    }

    // ===== OPERACIONES DE MODIFICACIÓN =====

    /**
     * Actualizar contenido del comentario
     */
    suspend fun updateCommentContent(commentId: String, content: String, userId: String): Result<Unit> {
        return try {
            // Verificar permisos
            val comment = getCommentById(commentId)
            if (comment?.userId != userId) {
                return Result.failure(Exception("Sin permisos para editar este comentario"))
            }

            if (!comment.canBeEdited()) {
                return Result.failure(Exception("Ya no se puede editar este comentario"))
            }

            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateComment(commentId, mapOf(
                "content" to content.trim(),
                "isEdited" to true,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            commentDAO.updateCommentContent(commentId, content.trim(), timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== LIKES =====

    /**
     * Dar like a un comentario
     */
    suspend fun likeComment(commentId: String, userId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Incrementar en local
            commentDAO.incrementLikesCount(commentId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_COMMENTS,
                commentId,
                Constants.FIELD_LIKES_COUNT,
                1.0
            ).getOrThrow()

            // TODO: Guardar relación user-like en tabla separada para evitar likes duplicados

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Quitar like de un comentario
     */
    suspend fun unlikeComment(commentId: String, userId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Decrementar en local
            commentDAO.decrementLikesCount(commentId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_COMMENTS,
                commentId,
                Constants.FIELD_LIKES_COUNT,
                -1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== RESPUESTAS =====

    /**
     * Incrementar contador de respuestas
     */
    private suspend fun incrementRepliesCount(commentId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Incrementar en local
            commentDAO.incrementRepliesCount(commentId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_COMMENTS,
                commentId,
                Constants.FIELD_REPLIES_COUNT,
                1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decrementar contador de respuestas
     */
    private suspend fun decrementRepliesCount(commentId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Decrementar en local
            commentDAO.decrementRepliesCount(commentId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_COMMENTS,
                commentId,
                Constants.FIELD_REPLIES_COUNT,
                -1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== MODERACIÓN =====

    /**
     * Reportar comentario
     */
    suspend fun reportComment(commentId: String, reporterId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Marcar como reportado en Firebase
            firestoreService.updateComment(commentId, mapOf(
                "isReported" to true,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Marcar como reportado en local
            commentDAO.reportComment(commentId, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Moderar comentario (solo admin)
     */
    suspend fun moderateComment(commentId: String, moderatorId: String, user: User): Result<Unit> {
        return try {
            // Verificar permisos de admin
            if (!user.canModerate()) {
                return Result.failure(Exception("Sin permisos de moderación"))
            }

            val timestamp = System.currentTimeMillis()

            // Marcar como moderado en Firebase
            firestoreService.updateComment(commentId, mapOf(
                "isModerated" to true,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Marcar como moderado en local
            commentDAO.moderateComment(commentId, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtener comentarios reportados que necesitan moderación
     */
    fun getReportedComments(): Flow<List<Comment>> {
        return commentDAO.getReportedComments()
    }

    /**
     * Obtener todos los comentarios reportados
     */
    fun getAllReportedComments(): Flow<List<Comment>> {
        return commentDAO.getAllReportedComments()
    }

    // ===== BÚSQUEDAS =====

    /**
     * Buscar comentarios por contenido
     */
    fun searchCommentsByContent(query: String): Flow<List<Comment>> {
        return commentDAO.searchCommentsByContent(query)
    }

    /**
     * Buscar comentarios por nombre de usuario
     */
    fun searchCommentsByUser(query: String): Flow<List<Comment>> {
        return commentDAO.searchCommentsByUser(query)
    }

    // ===== ESTADÍSTICAS =====

    /**
     * Contar comentarios por evento
     */
    suspend fun getCommentsCountByEvent(eventId: String): Int {
        return commentDAO.getCommentsCountByEvent(eventId)
    }

    /**
     * Contar comentarios por usuario
     */
    suspend fun getCommentsCountByUser(userId: String): Int {
        return commentDAO.getCommentsCountByUser(userId)
    }

    /**
     * Contar comentarios reportados sin moderar
     */
    suspend fun getUnmoderatedReportsCount(): Int {
        return commentDAO.getUnmoderatedReportsCount()
    }

    /**
     * Obtener comentarios más populares
     */
    fun getMostLikedComments(limit: Int = 10): Flow<List<Comment>> {
        return commentDAO.getMostLikedComments(limit)
    }

    /**
     * Obtener comentarios más recientes
     */
    fun getRecentComments(limit: Int = 10): Flow<List<Comment>> {
        return commentDAO.getRecentComments(limit)
    }

    /**
     * Obtener comentarios más activos (más respuestas)
     */
    fun getMostActiveComments(limit: Int = 10): Flow<List<Comment>> {
        return commentDAO.getMostActiveComments(limit)
    }

    // ===== CONSULTAS POR FECHA =====

    /**
     * Obtener comentarios de hoy
     */
    fun getTodayComments(): Flow<List<Comment>> {
        val currentTime = System.currentTimeMillis()
        val startOfDay = currentTime - (currentTime % (24 * 60 * 60 * 1000))
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000) - 1
        return commentDAO.getTodayComments(startOfDay, endOfDay)
    }

    /**
     * Obtener comentarios después de una fecha
     */
    fun getCommentsAfter(timestamp: Long): Flow<List<Comment>> {
        return commentDAO.getCommentsAfter(timestamp)
    }

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Eliminar comentario
     */
    suspend fun deleteComment(commentId: String, userId: String, user: User): Result<Unit> {
        return try {
            val comment = getCommentById(commentId)

            // Verificar permisos (dueño del comentario o admin)
            if (comment?.userId != userId && !user.canModerate()) {
                return Result.failure(Exception("Sin permisos para eliminar este comentario"))
            }

            // Eliminar de Firebase
            firestoreService.deleteComment(commentId).getOrThrow()

            // Eliminar de local (incluyendo respuestas)
            commentDAO.deleteCommentAndReplies(commentId)

            // Si era una respuesta, decrementar contador del padre
            comment?.parentCommentId?.let {
                decrementRepliesCount(it)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar comentarios antiguos
     */
    suspend fun deleteOldComments(daysOld: Int = 90): Result<Unit> {
        return try {
            val cutoffDate = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
            commentDAO.deleteOldComments(cutoffDate)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar comentarios de un usuario (para cuando se elimina cuenta)
     */
    suspend fun deleteCommentsByUser(userId: String): Result<Unit> {
        return try {
            commentDAO.deleteCommentsByUser(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== THREADING =====

    /**
     * Obtener thread completo de un comentario
     */
    fun getCommentThread(commentId: String): Flow<List<Comment>> {
        return commentDAO.getCommentThread(commentId)
    }

    /**
     * Contar total de comentarios en un thread
     */
    suspend fun getCommentThreadCount(commentId: String): Int {
        return commentDAO.getCommentThreadCount(commentId)
    }

    // ===== SINCRONIZACIÓN =====

    /**
     * Sincronizar comentarios de un evento
     */
    suspend fun syncCommentsForEvent(eventId: String): Result<Unit> {
        return loadCommentsByEventFromRemote(eventId)
    }

    // ===== UTILIDADES PRIVADAS =====

    /**
     * Generar ID único para comentario
     */
    private fun generateCommentId(): String {
        return "comment_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }

    /**
     * Validar contenido del comentario
     */
    fun validateCommentContent(content: String): List<String> {
        val errors = mutableListOf<String>()

        if (content.trim().isBlank()) {
            errors.add("El comentario no puede estar vacío")
        }

        if (content.length > Constants.MAX_COMMENT_LENGTH) {
            errors.add("El comentario es demasiado largo (máximo ${Constants.MAX_COMMENT_LENGTH} caracteres)")
        }

        return errors
    }

    /**
     * Verificar si un usuario puede comentar en un evento
     */
    suspend fun canUserCommentOnEvent(userId: String, eventId: String, user: User): Boolean {
        return user.canComment() && eventId.isNotBlank()
    }
}