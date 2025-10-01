package com.example.ringsiderevolution.data.repository

import com.example.ringsiderevolution.data.dao.EventDAO
import com.example.ringsiderevolution.data.entities.Event
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import com.example.ringsiderevolution.utils.Constants
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para operaciones de eventos
 * Coordina datos entre Room (local) y Firebase (remoto)
 */
@Singleton
class EventRepository @Inject constructor(
    private val eventDAO: EventDAO,
    private val firestoreService: FirebaseFirestoreService
) {

    // ===== CONSULTAS BÁSICAS =====

    /**
     * Obtener evento por ID
     */
    suspend fun getEventById(eventId: String): Event? {
        // Primero buscar en local
        val localEvent = eventDAO.getEventById(eventId)
        if (localEvent != null) {
            return localEvent
        }

        // Si no está local, buscar en Firebase
        return firestoreService.getEventById(eventId).fold(
            onSuccess = { remoteEvent ->
                remoteEvent?.let {
                    eventDAO.insertEvent(it)
                    it
                }
            },
            onFailure = { null }
        )
    }

    /**
     * Obtener evento por ID (Flow reactivo)
     */
    fun getEventByIdFlow(eventId: String): Flow<Event?> {
        return eventDAO.getEventByIdFlow(eventId)
    }

    /**
     * Obtener todos los eventos
     */
    fun getAllEvents(): Flow<List<Event>> {
        return eventDAO.getAllEvents()
    }

    // ===== CONSULTAS POR ESTADO =====

    /**
     * Obtener eventos próximos
     */
    fun getUpcomingEvents(): Flow<List<Event>> {
        return eventDAO.getUpcomingEvents()
    }

    /**
     * Obtener eventos en vivo
     */
    fun getLiveEvents(): Flow<List<Event>> {
        return eventDAO.getLiveEvents()
    }

    /**
     * Obtener eventos terminados
     */
    fun getFinishedEvents(): Flow<List<Event>> {
        return eventDAO.getFinishedEvents()
    }

    // ===== CONSULTAS POR EMPRESA =====

    /**
     * Obtener eventos de una empresa específica
     */
    fun getEventsByCompany(companyId: String): Flow<List<Event>> {
        return eventDAO.getEventsByCompany(companyId)
    }

    /**
     * Obtener eventos próximos de una empresa
     */
    fun getUpcomingEventsByCompany(companyId: String): Flow<List<Event>> {
        return eventDAO.getUpcomingEventsByCompany(companyId)
    }

    /**
     * Obtener eventos de WWE por marca
     */
    fun getWWEEventsByBrand(brand: String): Flow<List<Event>> {
        return eventDAO.getWWEEventsByBrand(brand)
    }

    // ===== EVENTOS PRINCIPALES =====

    /**
     * Obtener eventos principales (main events)
     */
    fun getMainEvents(): Flow<List<Event>> {
        return eventDAO.getMainEvents()
    }

    /**
     * Obtener próximos eventos principales
     */
    fun getUpcomingMainEvents(): Flow<List<Event>> {
        return eventDAO.getUpcomingMainEvents()
    }

    // ===== BÚSQUEDAS =====

    /**
     * Buscar eventos por nombre
     */
    fun searchEventsByName(query: String): Flow<List<Event>> {
        return eventDAO.searchEventsByName(query)
    }

    /**
     * Buscar eventos por ubicación
     */
    fun searchEventsByLocation(query: String): Flow<List<Event>> {
        return eventDAO.searchEventsByLocation(query)
    }

    /**
     * Búsqueda general de eventos
     */
    fun searchEvents(query: String): Flow<List<Event>> {
        return eventDAO.searchEvents(query)
    }

    // ===== CONSULTAS POR FECHA =====

    /**
     * Obtener eventos de hoy
     */
    fun getTodayEvents(): Flow<List<Event>> {
        val currentTime = System.currentTimeMillis()
        val startOfDay = currentTime - (currentTime % (24 * 60 * 60 * 1000))
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000) - 1
        return eventDAO.getTodayEvents(startOfDay, endOfDay)
    }

    /**
     * Obtener eventos de esta semana
     */
    fun getThisWeekEvents(): Flow<List<Event>> {
        val currentTime = System.currentTimeMillis()
        val dayOfWeek = (currentTime / (24 * 60 * 60 * 1000)) % 7
        val startOfWeek = currentTime - (dayOfWeek * 24 * 60 * 60 * 1000)
        val endOfWeek = startOfWeek + (7 * 24 * 60 * 60 * 1000) - 1
        return eventDAO.getThisWeekEvents(startOfWeek, endOfWeek)
    }

    /**
     * Obtener eventos después de una fecha
     */
    fun getEventsAfter(timestamp: Long): Flow<List<Event>> {
        return eventDAO.getEventsAfter(timestamp)
    }

    // ===== OPERACIONES DE MODIFICACIÓN =====

    /**
     * Crear nuevo evento
     */
    suspend fun createEvent(event: Event): Result<String> {
        return try {
            val eventWithTimestamp = event.copy(
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Guardar en Firebase
            firestoreService.saveEvent(eventWithTimestamp).getOrThrow()

            // Guardar en local
            eventDAO.insertEvent(eventWithTimestamp)

            Result.success(eventWithTimestamp.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar evento
     */
    suspend fun updateEvent(event: Event): Result<Unit> {
        return try {
            val updatedEvent = event.copy(updatedAt = System.currentTimeMillis())

            // Actualizar en Firebase
            firestoreService.saveEvent(updatedEvent).getOrThrow()

            // Actualizar en local
            eventDAO.updateEvent(updatedEvent)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar estado del evento
     */
    suspend fun updateEventStatus(eventId: String, status: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateEvent(eventId, mapOf(
                "status" to status,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            eventDAO.updateEventStatus(eventId, status, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar poster del evento
     */
    suspend fun updateEventPoster(eventId: String, posterUrl: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateEvent(eventId, mapOf(
                "posterUrl" to posterUrl,
                "updatedAt" to timestamp
            ) as Map<String, Any>
            ).getOrThrow()

            // Actualizar en local
            eventDAO.updateEventPoster(eventId, posterUrl, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marcar/desmarcar evento como principal
     */
    suspend fun updateMainEventStatus(eventId: String, isMainEvent: Boolean): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateEvent(eventId, mapOf(
                "isMainEvent" to isMainEvent,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            eventDAO.updateMainEventStatus(eventId, isMainEvent, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== COMENTARIOS =====

    /**
     * Incrementar contador de comentarios
     */
    suspend fun incrementCommentsCount(eventId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Incrementar en local
            eventDAO.incrementCommentsCount(eventId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_EVENTS,
                eventId,
                Constants.FIELD_COMMENTS_COUNT,
                1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decrementar contador de comentarios
     */
    suspend fun decrementCommentsCount(eventId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Decrementar en local
            eventDAO.decrementCommentsCount(eventId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_EVENTS,
                eventId,
                Constants.FIELD_COMMENTS_COUNT,
                -1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== ESTADÍSTICAS =====

    /**
     * Obtener estadísticas de eventos
     */
    suspend fun getEventStats(): EventStats {
        return EventStats(
            totalEvents = eventDAO.getTotalEventsCount(),
            upcomingEvents = eventDAO.getUpcomingEventsCount(),
            liveEvents = eventDAO.getEventsCountByStatus(Constants.EVENT_STATUS_LIVE),
            finishedEvents = eventDAO.getEventsCountByStatus(Constants.EVENT_STATUS_FINISHED)
        )
    }

    /**
     * Contar eventos por empresa
     */
    suspend fun getEventsCountByCompany(companyId: String): Int {
        return eventDAO.getEventsCountByCompany(companyId)
    }

    /**
     * Obtener eventos más comentados
     */
    fun getMostCommentedEvents(limit: Int = 10): Flow<List<Event>> {
        return eventDAO.getMostCommentedEvents(limit)
    }

    /**
     * Obtener eventos recientes
     */
    fun getRecentEvents(limit: Int = 10): Flow<List<Event>> {
        return eventDAO.getRecentEvents(limit)
    }

    // ===== SINCRONIZACIÓN =====

    /**
     * Sincronizar eventos con Firebase
     */
    suspend fun syncEvents(): Result<Unit> {
        return try {
            // Obtener eventos próximos de Firebase
            val upcomingEvents = firestoreService.getEventsByStatus(Constants.EVENT_STATUS_UPCOMING).getOrThrow()
            val liveEvents = firestoreService.getEventsByStatus(Constants.EVENT_STATUS_LIVE).getOrThrow()

            // Combinar y guardar en local
            (upcomingEvents + liveEvents).forEach { event ->
                eventDAO.insertEvent(event)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincronizar eventos por empresa
     */
    suspend fun syncEventsByCompany(companyId: String): Result<Unit> {
        return try {
            // Obtener eventos de la empresa desde Firebase
            val remoteEvents = firestoreService.getEventsByCompany(companyId).getOrThrow()

            // Guardar en local
            remoteEvents.forEach { event ->
                eventDAO.insertEvent(event)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Eliminar eventos antiguos
     */
    suspend fun deleteOldEvents(daysOld: Int = 30): Result<Unit> {
        return try {
            val cutoffDate = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
            eventDAO.deleteOldEvents(cutoffDate)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar evento por ID
     */
    suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            // Eliminar de Firebase
            firestoreService.deleteEvent(eventId).getOrThrow()

            // Eliminar de local
            eventDAO.deleteEventById(eventId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== UTILIDADES =====

    /**
     * Verificar si un evento puede recibir comentarios
     */
    suspend fun canEventReceiveComments(eventId: String): Boolean {
        val event = getEventById(eventId) ?: return false
        return event.canComment()
    }

    /**
     * Obtener eventos por múltiples estados
     */
    fun getEventsByStatuses(statuses: List<String>): Flow<List<Event>> {
        // Esta función podría implementarse en el DAO si se necesita
        return if (statuses.contains(Constants.EVENT_STATUS_UPCOMING)) {
            getUpcomingEvents()
        } else {
            getAllEvents()
        }
    }
}

/**
 * Data class para estadísticas de eventos
 */
data class EventStats(
    val totalEvents: Int,
    val upcomingEvents: Int,
    val liveEvents: Int,
    val finishedEvents: Int
)