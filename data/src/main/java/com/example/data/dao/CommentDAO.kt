package com.example.ringsiderevolution.data.dao

import androidx.room.*
import com.example.ringsiderevolution.data.entities.Comment
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos de comentarios
 */
@Dao
interface CommentDAO {

    // ===== OPERACIONES BÁSICAS =====

    /**
     * Inserta un nuevo comentario
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    /**
     * Inserta múltiples comentarios
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<Comment>)

    /**
     * Actualiza un comentario existente
     */
    @Update
    suspend fun updateComment(comment: Comment)

    /**
     * Elimina un comentario
     */
    @Delete
    suspend fun deleteComment(comment: Comment)

    // ===== CONSULTAS INDIVIDUALES =====

    /**
     * Obtiene un comentario por ID
     */
    @Query("SELECT * FROM comments WHERE id = :commentId")
    suspend fun getCommentById(commentId: String): Comment?

    /**
     * Obtiene un comentario como Flow (reactivo)
     */
    @Query("SELECT * FROM comments WHERE id = :commentId")
    fun getCommentByIdFlow(commentId: String): Flow<Comment?>

    // ===== CONSULTAS GENERALES =====

    /**
     * Obtiene todos los comentarios (Flow)
     */
    @Query("SELECT * FROM comments ORDER BY createdAt DESC")
    fun getAllComments(): Flow<List<Comment>>

    /**
     * Obtiene todos los comentarios (suspend)
     */
    @Query("SELECT * FROM comments ORDER BY createdAt DESC")
    suspend fun getAllCommentsList(): List<Comment>

    // ===== CONSULTAS POR EVENTO =====

    /**
     * Obtiene todos los comentarios de un evento ordenados por fecha
     */
    @Query("SELECT * FROM comments WHERE eventId = :eventId ORDER BY createdAt DESC")
    fun getCommentsByEvent(eventId: String): Flow<List<Comment>>

    /**
     * Obtiene comentarios principales de un evento (no respuestas)
     */
    @Query("SELECT * FROM comments WHERE eventId = :eventId AND parentCommentId IS NULL ORDER BY createdAt DESC")
    fun getMainCommentsByEvent(eventId: String): Flow<List<Comment>>

    /**
     * Obtiene respuestas de un comentario específico
     */
    @Query("SELECT * FROM comments WHERE parentCommentId = :commentId ORDER BY createdAt ASC")
    fun getRepliesByComment(commentId: String): Flow<List<Comment>>

    // ===== CONSULTAS POR USUARIO =====

    /**
     * Obtiene todos los comentarios de un usuario
     */
    @Query("SELECT * FROM comments WHERE userId = :userId ORDER BY createdAt DESC")
    fun getCommentsByUser(userId: String): Flow<List<Comment>>

    /**
     * Obtiene comentarios de un usuario por evento específico
     */
    @Query("SELECT * FROM comments WHERE userId = :userId AND eventId = :eventId ORDER BY createdAt DESC")
    fun getUserCommentsByEvent(userId: String, eventId: String): Flow<List<Comment>>

    /**
     * Obtiene comentarios de un usuario filtrados por empresa
     */
    @Query("""
        SELECT c.* FROM comments c
        INNER JOIN events e ON c.eventId = e.id
        WHERE c.userId = :userId AND e.companyId = :companyId
        ORDER BY c.createdAt DESC
    """)
    fun getUserCommentsByCompany(userId: String, companyId: String): Flow<List<Comment>>

    // ===== OPERACIONES DE MODERACIÓN =====

    /**
     * Obtiene comentarios reportados que necesitan moderación
     */
    @Query("SELECT * FROM comments WHERE isReported = 1 AND isModerated = 0 ORDER BY createdAt DESC")
    fun getReportedComments(): Flow<List<Comment>>

    /**
     * Obtiene todos los comentarios reportados
     */
    @Query("SELECT * FROM comments WHERE isReported = 1 ORDER BY createdAt DESC")
    fun getAllReportedComments(): Flow<List<Comment>>

    /**
     * Marca un comentario como reportado
     */
    @Query("UPDATE comments SET isReported = 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun reportComment(commentId: String, timestamp: Long)

    /**
     * Marca un comentario como moderado
     */
    @Query("UPDATE comments SET isModerated = 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun moderateComment(commentId: String, timestamp: Long)

    /**
     * Desmarca un comentario como reportado
     */
    @Query("UPDATE comments SET isReported = 0, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun unreportComment(commentId: String, timestamp: Long)

    // ===== OPERACIONES DE CONTENIDO =====

    /**
     * Actualiza el contenido de un comentario
     */
    @Query("UPDATE comments SET content = :content, isEdited = 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun updateCommentContent(commentId: String, content: String, timestamp: Long)

    /**
     * Actualiza el contador de likes
     */
    @Query("UPDATE comments SET likesCount = :count, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun updateLikesCount(commentId: String, count: Int, timestamp: Long)

    /**
     * Incrementa el contador de likes
     */
    @Query("UPDATE comments SET likesCount = likesCount + 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun incrementLikesCount(commentId: String, timestamp: Long)

    /**
     * Decrementa el contador de likes
     */
    @Query("UPDATE comments SET likesCount = likesCount - 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun decrementLikesCount(commentId: String, timestamp: Long)

    /**
     * Actualiza el contador de respuestas
     */
    @Query("UPDATE comments SET repliesCount = :count, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun updateRepliesCount(commentId: String, count: Int, timestamp: Long)

    /**
     * Incrementa el contador de respuestas
     */
    @Query("UPDATE comments SET repliesCount = repliesCount + 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun incrementRepliesCount(commentId: String, timestamp: Long)

    /**
     * Decrementa el contador de respuestas
     */
    @Query("UPDATE comments SET repliesCount = repliesCount - 1, updatedAt = :timestamp WHERE id = :commentId")
    suspend fun decrementRepliesCount(commentId: String, timestamp: Long)

    // ===== BÚSQUEDAS =====

    /**
     * Busca comentarios por contenido
     */
    @Query("SELECT * FROM comments WHERE content LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchCommentsByContent(query: String): Flow<List<Comment>>

    /**
     * Busca comentarios por nombre de usuario
     */
    @Query("SELECT * FROM comments WHERE userDisplayName LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchCommentsByUser(query: String): Flow<List<Comment>>

    // ===== CONSULTAS ESTADÍSTICAS =====

    /**
     * Cuenta comentarios por evento
     */
    @Query("SELECT COUNT(*) FROM comments WHERE eventId = :eventId")
    suspend fun getCommentsCountByEvent(eventId: String): Int

    /**
     * Cuenta comentarios por usuario
     */
    @Query("SELECT COUNT(*) FROM comments WHERE userId = :userId")
    suspend fun getCommentsCountByUser(userId: String): Int

    /**
     * Cuenta comentarios reportados sin moderar
     */
    @Query("SELECT COUNT(*) FROM comments WHERE isReported = 1 AND isModerated = 0")
    suspend fun getUnmoderatedReportsCount(): Int

    /**
     * Obtiene comentarios más populares (más likes)
     */
    @Query("SELECT * FROM comments ORDER BY likesCount DESC LIMIT :limit")
    fun getMostLikedComments(limit: Int = 10): Flow<List<Comment>>

    /**
     * Obtiene comentarios más recientes
     */
    @Query("SELECT * FROM comments ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentComments(limit: Int = 10): Flow<List<Comment>>

    /**
     * Obtiene comentarios más activos (más respuestas)
     */
    @Query("SELECT * FROM comments WHERE parentCommentId IS NULL ORDER BY repliesCount DESC LIMIT :limit")
    fun getMostActiveComments(limit: Int = 10): Flow<List<Comment>>

    // ===== CONSULTAS POR FECHA =====

    /**
     * Obtiene comentarios de hoy
     */
    @Query("SELECT * FROM comments WHERE createdAt BETWEEN :startOfDay AND :endOfDay ORDER BY createdAt DESC")
    fun getTodayComments(startOfDay: Long, endOfDay: Long): Flow<List<Comment>>

    /**
     * Obtiene comentarios después de una fecha
     */
    @Query("SELECT * FROM comments WHERE createdAt >= :timestamp ORDER BY createdAt DESC")
    fun getCommentsAfter(timestamp: Long): Flow<List<Comment>>

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Elimina comentarios antiguos (más de X días)
     */
    @Query("DELETE FROM comments WHERE createdAt < :cutoffDate")
    suspend fun deleteOldComments(cutoffDate: Long)

    /**
     * Elimina comentarios de un usuario
     */
    @Query("DELETE FROM comments WHERE userId = :userId")
    suspend fun deleteCommentsByUser(userId: String)

    /**
     * Elimina comentarios de un evento
     */
    @Query("DELETE FROM comments WHERE eventId = :eventId")
    suspend fun deleteCommentsByEvent(eventId: String)

    /**
     * Elimina comentario por ID junto con sus respuestas
     */
    @Query("DELETE FROM comments WHERE id = :commentId OR parentCommentId = :commentId")
    suspend fun deleteCommentAndReplies(commentId: String)

    /**
     * Elimina comentarios reportados y moderados antiguos
     */
    @Query("DELETE FROM comments WHERE isReported = 1 AND isModerated = 1 AND updatedAt < :cutoffDate")
    suspend fun deleteOldModeratedComments(cutoffDate: Long)

    // ===== CONSULTAS ESPECÍFICAS PARA THREADING =====

    /**
     * Obtiene la cadena completa de respuestas para un comentario
     */
    @Query("""
        WITH RECURSIVE comment_thread AS (
            SELECT * FROM comments WHERE id = :commentId
            UNION ALL
            SELECT c.* FROM comments c
            INNER JOIN comment_thread ct ON c.parentCommentId = ct.id
        )
        SELECT * FROM comment_thread ORDER BY createdAt ASC
    """)
    fun getCommentThread(commentId: String): Flow<List<Comment>>

    /**
     * Cuenta el total de comentarios de un thread
     */
    @Query("""
        WITH RECURSIVE comment_thread AS (
            SELECT * FROM comments WHERE id = :commentId
            UNION ALL
            SELECT c.* FROM comments c
            INNER JOIN comment_thread ct ON c.parentCommentId = ct.id
        )
        SELECT COUNT(*) FROM comment_thread
    """)
    suspend fun getCommentThreadCount(commentId: String): Int
}