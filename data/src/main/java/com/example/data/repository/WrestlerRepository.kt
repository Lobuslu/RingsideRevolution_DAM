package com.example.ringsiderevolution.data.repository

import kotlinx.coroutines.flow.firstOrNull
import com.example.ringsiderevolution.data.dao.WrestlerDAO
import com.example.ringsiderevolution.data.entities.Wrestler
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import com.example.ringsiderevolution.utils.Constants
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para operaciones de luchadores
 * Coordina datos entre Room (local) y Firebase (remoto)
 */
@Singleton
class WrestlerRepository @Inject constructor(
    private val wrestlerDAO: WrestlerDAO,
    private val firestoreService: FirebaseFirestoreService
) {

    // ===== CONSULTAS BÁSICAS =====

    /**
     * Obtener luchador por ID
     */
    suspend fun getWrestlerById(wrestlerId: String): Wrestler? {
        // Primero buscar en local
        val localWrestler = wrestlerDAO.getWrestlerById(wrestlerId)
        if (localWrestler != null) {
            return localWrestler
        }

        // Si no está local, buscar en Firebase
        return firestoreService.getWrestlerById(wrestlerId).fold(
            onSuccess = { remoteWrestler ->
                remoteWrestler?.let {
                    wrestlerDAO.insertWrestler(it)
                    it
                }
            },
            onFailure = { null }
        )
    }

    /**
     * Obtener luchador por ID (Flow reactivo)
     */
    fun getWrestlerByIdFlow(wrestlerId: String): Flow<Wrestler?> {
        return wrestlerDAO.getWrestlerByIdFlow(wrestlerId)
    }

    /**
     * Obtener todos los luchadores activos
     */
    fun getAllActiveWrestlers(): Flow<List<Wrestler>> {
        return wrestlerDAO.getAllActiveWrestlers()
    }

    /**
     * Obtener todos los luchadores (incluidos inactivos)
     */
    fun getAllWrestlers(): Flow<List<Wrestler>> {
        return wrestlerDAO.getAllWrestlers()
    }

    // ===== CONSULTAS POR EMPRESA =====

    /**
     * Obtener luchadores de una empresa
     */
    fun getWrestlersByCompany(companyId: String): Flow<List<Wrestler>> {
        return wrestlerDAO.getWrestlersByCompany(companyId)
    }

    /**
     * Obtener luchadores de WWE por marca
     */
    fun getWWEWrestlersByBrand(brand: String): Flow<List<Wrestler>> {
        return wrestlerDAO.getWWEWrestlersByBrand(brand)
    }

    // ===== BÚSQUEDAS =====

    /**
     * Buscar luchadores por nombre
     */
    fun searchWrestlersByName(query: String): Flow<List<Wrestler>> {
        return wrestlerDAO.searchWrestlersByName(query)
    }

    /**
     * Buscar luchadores por nombre real
     */
    fun searchWrestlersByRealName(query: String): Flow<List<Wrestler>> {
        return wrestlerDAO.searchWrestlersByRealName(query)
    }

    /**
     * Búsqueda general de luchadores
     */
    fun searchWrestlers(query: String): Flow<List<Wrestler>> {
        return wrestlerDAO.searchWrestlers(query)
    }

    /**
     * Buscar luchadores remotos
     */
    suspend fun searchWrestlersRemote(query: String): Result<List<Wrestler>> {
        return firestoreService.searchWrestlers(query).fold(
            onSuccess = { wrestlers ->
                // Guardar resultados en local para cache
                wrestlers.forEach { wrestler ->
                    wrestlerDAO.insertWrestler(wrestler)
                }
                Result.success(wrestlers)
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }

    // ===== OPERACIONES DE MODIFICACIÓN =====

    /**
     * Crear nuevo luchador
     */
    suspend fun createWrestler(wrestler: Wrestler): Result<String> {
        return try {
            val wrestlerWithTimestamp = wrestler.copy(
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Guardar en Firebase
            firestoreService.saveWrestler(wrestlerWithTimestamp).getOrThrow()

            // Guardar en local
            wrestlerDAO.insertWrestler(wrestlerWithTimestamp)

            Result.success(wrestlerWithTimestamp.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar luchador
     */
    suspend fun updateWrestler(wrestler: Wrestler): Result<Unit> {
        return try {
            val updatedWrestler = wrestler.copy(updatedAt = System.currentTimeMillis())

            // Actualizar en Firebase
            firestoreService.saveWrestler(updatedWrestler).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateWrestler(updatedWrestler)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar imagen del luchador
     */
    suspend fun updateWrestlerImage(wrestlerId: String, imageUrl: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateWrestler(wrestlerId, mapOf(
                "imageUrl" to imageUrl,
                "updatedAt" to timestamp
            ) as Map<String, Any>
            ).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateWrestlerImage(wrestlerId, imageUrl, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar biografía del luchador
     */
    suspend fun updateWrestlerBiography(wrestlerId: String, biography: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateWrestler(wrestlerId, mapOf(
                "biography" to biography,
                "updatedAt" to timestamp
            ) as Map<String, Any>
            ).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateWrestlerBiography(wrestlerId, biography, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar marca del luchador de WWE
     */
    suspend fun updateWrestlerBrand(wrestlerId: String, brand: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateWrestler(wrestlerId, mapOf(
                "brand" to brand,
                "updatedAt" to timestamp
            ) as Map<String, Any>
            ).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateWrestlerBrand(wrestlerId, brand, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar estado activo del luchador
     */
    suspend fun updateWrestlerActiveStatus(wrestlerId: String, isActive: Boolean): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateWrestler(wrestlerId, mapOf(
                "isActive" to isActive,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateWrestlerActiveStatus(wrestlerId, isActive, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== SEGUIDORES =====

    /**
     * Incrementar contador de seguidores
     */
    suspend fun followWrestler(wrestlerId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Incrementar en local
            wrestlerDAO.incrementFollowersCount(wrestlerId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_WRESTLERS,
                wrestlerId,
                Constants.FIELD_FOLLOWERS_COUNT,
                1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decrementar contador de seguidores
     */
    suspend fun unfollowWrestler(wrestlerId: String): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Decrementar en local
            wrestlerDAO.decrementFollowersCount(wrestlerId, timestamp)

            // Actualizar en Firebase
            firestoreService.incrementField(
                Constants.COLLECTION_WRESTLERS,
                wrestlerId,
                Constants.FIELD_FOLLOWERS_COUNT,
                -1.0
            ).getOrThrow()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar contador de seguidores (sincronización)
     */
    suspend fun updateFollowersCount(wrestlerId: String, count: Int): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Actualizar en Firebase
            firestoreService.updateWrestler(wrestlerId, mapOf(
                "followersCount" to count,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            wrestlerDAO.updateFollowersCount(wrestlerId, count, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== ESTADÍSTICAS =====

    /**
     * Contar luchadores por empresa
     */
    suspend fun getWrestlersCountByCompany(companyId: String): Int {
        return wrestlerDAO.getWrestlersCountByCompany(companyId)
    }

    /**
     * Contar luchadores de WWE por marca
     */
    suspend fun getWWEWrestlersCountByBrand(brand: String): Int {
        return wrestlerDAO.getWWEWrestlersCountByBrand(brand)
    }

    /**
     * Obtener total de luchadores activos
     */
    suspend fun getTotalActiveWrestlersCount(): Int {
        return wrestlerDAO.getTotalActiveWrestlersCount()
    }

    /**
     * Obtener luchadores más seguidos
     */
    fun getMostFollowedWrestlers(limit: Int = 10): Flow<List<Wrestler>> {
        return wrestlerDAO.getMostFollowedWrestlers(limit)
    }

    /**
     * Obtener luchadores más recientes
     */
    fun getNewestWrestlers(limit: Int = 10): Flow<List<Wrestler>> {
        return wrestlerDAO.getNewestWrestlers(limit)
    }

    /**
     * Obtener estadísticas de luchadores
     */
    suspend fun getWrestlerStats(): WrestlerStats {
        return WrestlerStats(
            totalWrestlers = getTotalActiveWrestlersCount(),
            wweWrestlers = getWrestlersCountByCompany(Constants.COMPANY_WWE),
            aewWrestlers = getWrestlersCountByCompany(Constants.COMPANY_AEW),
            cmllWrestlers = getWrestlersCountByCompany(Constants.COMPANY_CMLL),
            aaaWrestlers = getWrestlersCountByCompany(Constants.COMPANY_AAA)
        )
    }

    // ===== SINCRONIZACIÓN =====

    /**
     * Sincronizar luchadores con Firebase
     */
    suspend fun syncWrestlers(): Result<Unit> {
        return try {
            // Sincronizar por empresa para ser más eficiente
            val companies = listOf(
                Constants.COMPANY_WWE,
                Constants.COMPANY_AEW,
                Constants.COMPANY_CMLL,
                Constants.COMPANY_AAA
            )

            companies.forEach { companyId ->
                syncWrestlersByCompany(companyId).getOrThrow()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincronizar luchadores por empresa
     */
    suspend fun syncWrestlersByCompany(companyId: String): Result<Unit> {
        return try {
            // Obtener luchadores de la empresa desde Firebase
            val remoteWrestlers = firestoreService.getWrestlersByCompany(companyId).getOrThrow()

            // Guardar en local
            remoteWrestlers.forEach { wrestler ->
                wrestlerDAO.insertWrestler(wrestler)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincronizar luchadores de WWE por marca
     */
    suspend fun syncWWEWrestlersByBrand(brand: String): Result<Unit> {
        return try {
            // Obtener luchadores de WWE por marca desde Firebase
            val remoteWrestlers = firestoreService.getWWEWrestlersByBrand(brand).getOrThrow()

            // Guardar en local
            remoteWrestlers.forEach { wrestler ->
                wrestlerDAO.insertWrestler(wrestler)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Eliminar luchadores inactivos
     */
    suspend fun deleteInactiveWrestlers(): Result<Unit> {
        return try {
            wrestlerDAO.deleteInactiveWrestlers()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Eliminar luchador
     */
    suspend fun deleteWrestler(wrestlerId: String): Result<Unit> {
        return try {
            // Eliminar de Firebase
            firestoreService.deleteWrestler(wrestlerId).getOrThrow()

            // Eliminar de local
            wrestlerDAO.deleteWrestlerById(wrestlerId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== UTILIDADES =====

    /**
     * Verificar si un luchador existe
     */
    suspend fun wrestlerExists(wrestlerId: String): Boolean {
        return getWrestlerById(wrestlerId) != null
    }

    /**
     * Obtener luchadores por múltiples empresas
     */
    suspend fun getWrestlersByCompanies(companyIds: List<String>): List<Wrestler> {
        return companyIds.flatMap { companyId ->
            wrestlerDAO.getWrestlersByCompany(companyId).firstOrNull() ?: emptyList()
        }
    }

    /**
     * Validar datos del luchador
     */
    fun validateWrestlerData(wrestler: Wrestler): List<String> {
        val errors = mutableListOf<String>()

        if (wrestler.name.isBlank()) {
            errors.add("El nombre del luchador es requerido")
        }

        if (wrestler.companyId.isBlank()) {
            errors.add("La empresa es requerida")
        }

        if (wrestler.isWWEWrestler() && wrestler.brand.isNullOrBlank()) {
            errors.add("La marca es requerida para luchadores de WWE")
        }

        return errors
    }

    /**
     * Obtener luchadores destacados (con más seguidores y perfiles completos)
     */
    fun getFeaturedWrestlers(limit: Int = 5): Flow<List<Wrestler>> {
        // Esta función combinaría criterios como followers, perfil completo, etc.
        return getMostFollowedWrestlers(limit)
    }
}

/**
 * Data class para estadísticas de luchadores
 */
data class WrestlerStats(
    val totalWrestlers: Int,
    val wweWrestlers: Int,
    val aewWrestlers: Int,
    val cmllWrestlers: Int,
    val aaaWrestlers: Int
)