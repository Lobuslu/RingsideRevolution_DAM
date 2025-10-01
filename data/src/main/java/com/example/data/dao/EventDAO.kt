package com.example.ringsiderevolution.data.dao

import androidx.room.*
import com.example.ringsiderevolution.data.entities.Event
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos de eventos
 */
@Dao
interface EventDAO {

    // ===== OPERACIONES BÁSICAS =====
    /**
     * Inserta un nuevo evento
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)

    /**
     * Inserta múltiples eventos
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<Event>)

    /**
     * Actualiza un evento existente
     */
    @Update
    suspend fun updateEvent(event: Event)

    /**
     * Elimina un evento
     */
    @Delete
    suspend fun deleteEvent(event: Event)

    // ===== CONSULTAS INDIVIDUALES =====
    /**
     * Obtiene un evento por ID
     */
    @Query("SELECT * FROM events WHERE id = :eventId")
    suspend fun getEventById(eventId: String): Event?

    /**
     * Obtiene un evento como Flow (reactivo)
     */
    @Query("SELECT * FROM events WHERE id = :eventId")
    fun getEventByIdFlow(eventId: String): Flow<Event?>

    // ===== CONSULTAS POR ESTADO =====
    /**
     * Obtiene eventos próximos ordenados por fecha
     */
    @Query("SELECT * FROM events WHERE status = 'UPCOMING' ORDER BY date ASC")
    fun getUpcomingEvents(): Flow<List<Event>>

    /**
     * Obtiene eventos en vivo
     */
    @Query("SELECT * FROM events WHERE status = 'LIVE' ORDER BY date DESC")
    fun getLiveEvents(): Flow<List<Event>>

    /**
     * Obtiene eventos terminados ordenados por fecha (más recientes primero)
     */
    @Query("SELECT * FROM events WHERE status = 'FINISHED' ORDER BY date DESC")
    fun getFinishedEvents(): Flow<List<Event>>

    // ===== CONSULTAS POR EMPRESA =====
    /**
     * Obtiene eventos de una empresa específica
     */
    @Query("SELECT * FROM events WHERE companyId = :companyId ORDER BY date DESC")
    fun getEventsByCompany(companyId: String): Flow<List<Event>>

    /**
     * Obtiene eventos próximos de una empresa
     */
    @Query("SELECT * FROM events WHERE companyId = :companyId AND status = 'UPCOMING' ORDER BY date ASC")
    fun getUpcomingEventsByCompany(companyId: String): Flow<List<Event>>

    /**
     * Obtiene eventos de WWE por marca
     */
    @Query("SELECT * FROM events WHERE companyId = 'WWE' AND brand = :brand ORDER BY date DESC")
    fun getWWEEventsByBrand(brand: String): Flow<List<Event>>

    // ===== CONSULTAS PRINCIPALES =====
    /**
     * Obtiene todos los eventos ordenados por fecha
     */
    @Query("SELECT * FROM events ORDER BY date DESC")
    fun getAllEvents(): Flow<List<Event>>

    /**
     * Obtiene eventos principales (main events)
     */
    @Query("SELECT * FROM events WHERE isMainEvent = 1 ORDER BY date DESC")
    fun getMainEvents(): Flow<List<Event>>

    /**
     * Obtiene próximos eventos principales
     */
    @Query("SELECT * FROM events WHERE isMainEvent = 1 AND status = 'UPCOMING' ORDER BY date ASC")
    fun getUpcomingMainEvents(): Flow<List<Event>>

    // ===== BÚSQUEDAS =====
    /**
     * Busca eventos por nombre
     */
    @Query("SELECT * FROM events WHERE name LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchEventsByName(query: String): Flow<List<Event>>

    /**
     * Busca eventos por ubicación
     */
    @Query("SELECT * FROM events WHERE location LIKE '%' || :query || '%' OR venue LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchEventsByLocation(query: String): Flow<List<Event>>

    /**
     * Búsqueda general de eventos
     */
    @Query("""
        SELECT * FROM events 
        WHERE name LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%' 
        OR location LIKE '%' || :query || '%'
        ORDER BY date DESC
    """)
    fun searchEvents(query: String): Flow<List<Event>>

    // ===== CONSULTAS POR FECHA =====
    /**
     * Obtiene eventos de hoy
     */
    @Query("SELECT * FROM events WHERE date BETWEEN :startOfDay AND :endOfDay ORDER BY date ASC")
    fun getTodayEvents(startOfDay: Long, endOfDay: Long): Flow<List<Event>>

    /**
     * Obtiene eventos de esta semana
     */
    @Query("SELECT * FROM events WHERE date BETWEEN :startOfWeek AND :endOfWeek ORDER BY date ASC")
    fun getThisWeekEvents(startOfWeek: Long, endOfWeek: Long): Flow<List<Event>>

    /**
     * Obtiene eventos después de una fecha
     */
    @Query("SELECT * FROM events WHERE date >= :timestamp ORDER BY date ASC")
    fun getEventsAfter(timestamp: Long): Flow<List<Event>>

    // ===== OPERACIONES ESPECÍFICAS =====
    /**
     * Actualiza el estado de un evento
     */
    @Query("UPDATE events SET status = :status, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun updateEventStatus(eventId: String, status: String, timestamp: Long)

    /**
     * Actualiza el poster de un evento
     */
    @Query("UPDATE events SET posterUrl = :posterUrl, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun updateEventPoster(eventId: String, posterUrl: String?, timestamp: Long)

    /**
     * Incrementa el contador de comentarios
     */
    @Query("UPDATE events SET commentsCount = commentsCount + 1, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun incrementCommentsCount(eventId: String, timestamp: Long)

    /**
     * Decrementa el contador de comentarios
     */
    @Query("UPDATE events SET commentsCount = commentsCount - 1, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun decrementCommentsCount(eventId: String, timestamp: Long)

    /**
     * Actualiza el contador de comentarios
     */
    @Query("UPDATE events SET commentsCount = :count, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun updateCommentsCount(eventId: String, count: Int, timestamp: Long)

    /**
     * Marca/desmarca evento como principal
     */
    @Query("UPDATE events SET isMainEvent = :isMainEvent, updatedAt = :timestamp WHERE id = :eventId")
    suspend fun updateMainEventStatus(eventId: String, isMainEvent: Boolean, timestamp: Long)

    // ===== CONSULTAS ESTADÍSTICAS =====
    /**
     * Cuenta eventos por empresa
     */
    @Query("SELECT COUNT(*) FROM events WHERE companyId = :companyId")
    suspend fun getEventsCountByCompany(companyId: String): Int

    /**
     * Cuenta eventos por estado
     */
    @Query("SELECT COUNT(*) FROM events WHERE status = :status")
    suspend fun getEventsCountByStatus(status: String): Int

    /**
     * Obtiene eventos más comentados
     */
    @Query("SELECT * FROM events ORDER BY commentsCount DESC LIMIT :limit")
    fun getMostCommentedEvents(limit: Int = 10): Flow<List<Event>>

    /**
     * Obtiene eventos recientes
     */
    @Query("SELECT * FROM events ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentEvents(limit: Int = 10): Flow<List<Event>>

    /**
     * Cuenta total de eventos
     */
    @Query("SELECT COUNT(*) FROM events")
    suspend fun getTotalEventsCount(): Int

    /**
     * Cuenta eventos próximos
     */
    @Query("SELECT COUNT(*) FROM events WHERE status = 'UPCOMING'")
    suspend fun getUpcomingEventsCount(): Int

    // ===== OPERACIONES DE LIMPIEZA =====
    /**
     * Elimina eventos antiguos (más de X días)
     */
    @Query("DELETE FROM events WHERE status = 'FINISHED' AND date < :cutoffDate")
    suspend fun deleteOldEvents(cutoffDate: Long)

    /**
     * Elimina eventos de una empresa
     */
    @Query("DELETE FROM events WHERE companyId = :companyId")
    suspend fun deleteEventsByCompany(companyId: String)

    /**
     * Elimina evento por ID
     */
    @Query("DELETE FROM events WHERE id = :eventId")
    suspend fun deleteEventById(eventId: String)
}