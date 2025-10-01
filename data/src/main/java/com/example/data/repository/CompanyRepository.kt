package com.example.ringsiderevolution.data.repository

import com.example.ringsiderevolution.data.dao.CompanyDAO
import com.example.ringsiderevolution.data.entities.Company
import com.example.ringsiderevolution.data.firebase.FirebaseFirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository para operaciones de empresas
 * Coordina datos entre Room (local) y Firebase (remoto)
 */
@Singleton
class CompanyRepository @Inject constructor(
    private val companyDAO: CompanyDAO,
    private val firestoreService: FirebaseFirestoreService
) {

    // ===== INICIALIZACIÓN =====

    /**
     * Inicializa las empresas predeterminadas si no existen
     */
    suspend fun initializeDefaultCompanies(): Result<Unit> {
        return try {
            // Verificar si ya hay empresas en local
            val localCount = companyDAO.getTotalCompaniesCount()
            if (localCount == 0) {
                // Insertar empresas predeterminadas
                val defaultCompanies = Company.getDefaultCompanies()
                companyDAO.insertCompanies(defaultCompanies)

                // También guardarlas en Firebase
                defaultCompanies.forEach { company ->
                    firestoreService.saveCompany(company)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== CONSULTAS BÁSICAS =====

    /**
     * Obtener empresa por ID
     */
    suspend fun getCompanyById(companyId: String): Company? {
        // Primero buscar en local
        val localCompany = companyDAO.getCompanyById(companyId)
        if (localCompany != null) {
            return localCompany
        }

        // Si no está local, buscar en Firebase
        return firestoreService.getCompanyById(companyId).fold(
            onSuccess = { remoteCompany ->
                remoteCompany?.let {
                    companyDAO.insertCompany(it)
                    it
                }
            },
            onFailure = { null }
        )
    }

    /**
     * Obtener empresa por ID (Flow reactivo)
     */
    fun getCompanyByIdFlow(companyId: String): Flow<Company?> {
        return companyDAO.getCompanyByIdFlow(companyId)
    }

    /**
     * Obtener todas las empresas activas
     */
    fun getActiveCompanies(): Flow<List<Company>> {
        return companyDAO.getActiveCompanies()
    }

    /**
     * Obtener todas las empresas (incluidas inactivas)
     */
    fun getAllCompanies(): Flow<List<Company>> {
        return companyDAO.getAllCompanies()
    }

    /**
     * Obtener empresas ordenadas por fecha de creación
     */
    fun getCompaniesByCreationDate(): Flow<List<Company>> {
        return companyDAO.getCompaniesByCreationDate()
    }

    // ===== BÚSQUEDAS =====

    /**
     * Buscar empresas por nombre
     */
    fun searchCompaniesByName(query: String): Flow<List<Company>> {
        return companyDAO.searchCompaniesByName(query)
    }

    /**
     * Buscar empresas por descripción
     */
    fun searchCompaniesByDescription(query: String): Flow<List<Company>> {
        return companyDAO.searchCompaniesByDescription(query)
    }

    /**
     * Búsqueda general de empresas
     */
    fun searchCompanies(query: String): Flow<List<Company>> {
        return companyDAO.searchCompanies(query)
    }

    // ===== OPERACIONES DE MODIFICACIÓN =====

    /**
     * Insertar o actualizar empresa
     */
    suspend fun saveCompany(company: Company): Result<Unit> {
        return try {
            // Guardar en Firebase
            firestoreService.saveCompany(company).getOrThrow()

            // Guardar en local
            companyDAO.insertCompany(company)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar empresa
     */
    suspend fun updateCompany(company: Company): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()
            val updatedCompany = company.copy(updatedAt = timestamp)

            // Actualizar en Firebase
            firestoreService.saveCompany(updatedCompany).getOrThrow()

            // Actualizar en local
            companyDAO.updateCompany(updatedCompany)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar logo de empresa - CORREGIDO
     */
    suspend fun updateCompanyLogo(companyId: String, logoUrl: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Construir map dinámicamente para manejar nullable
            val updates = mutableMapOf<String, Any>("updatedAt" to timestamp)
            logoUrl?.let { updates["logoUrl"] = it }

            firestoreService.updateCompany(companyId, updates).getOrThrow()

            // Actualizar en local
            companyDAO.updateCompanyLogo(companyId, logoUrl, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualizar descripción de empresa - CORREGIDO
     */
    suspend fun updateCompanyDescription(companyId: String, description: String?): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            // Construir map dinámicamente para manejar nullable
            val updates = mutableMapOf<String, Any>("updatedAt" to timestamp)
            description?.let { updates["description"] = it }

            firestoreService.updateCompany(companyId, updates).getOrThrow()

            // Actualizar en local
            companyDAO.updateCompanyDescription(companyId, description, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Activar/desactivar empresa (solo admin) - CORREGIDO
     */
    suspend fun updateCompanyActiveStatus(companyId: String, isActive: Boolean): Result<Unit> {
        return try {
            val timestamp = System.currentTimeMillis()

            firestoreService.updateCompany(companyId, mapOf<String, Any>(
                "isActive" to isActive,
                "updatedAt" to timestamp
            )).getOrThrow()

            // Actualizar en local
            companyDAO.updateCompanyActiveStatus(companyId, isActive, timestamp)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== VERIFICACIONES =====

    /**
     * Verificar si una empresa existe
     */
    suspend fun companyExists(companyId: String): Boolean {
        return companyDAO.companyExists(companyId)
    }

    /**
     * Verificar si una empresa está activa
     */
    suspend fun isCompanyActive(companyId: String): Boolean {
        return companyDAO.isCompanyActive(companyId)
    }

    /**
     * Verificar si una empresa tiene logo
     */
    suspend fun companyHasLogo(companyId: String): Boolean {
        return companyDAO.companyHasLogo(companyId)
    }

    // ===== ESTADÍSTICAS =====

    /**
     * Obtener estadísticas de empresas
     */
    suspend fun getCompanyStats(): CompanyStats {
        return CompanyStats(
            totalCompanies = companyDAO.getTotalCompaniesCount(),
            activeCompanies = companyDAO.getActiveCompaniesCount(),
            inactiveCompanies = companyDAO.getInactiveCompaniesCount()
        )
    }

    /**
     * Obtener empresas más recientes
     */
    fun getNewestCompanies(limit: Int = 5): Flow<List<Company>> {
        return companyDAO.getNewestCompanies(limit)
    }

    /**
     * Obtener empresas más antiguas
     */
    fun getOldestCompanies(limit: Int = 5): Flow<List<Company>> {
        return companyDAO.getOldestCompanies(limit)
    }

    // ===== SINCRONIZACIÓN =====

    /**
     * Sincronizar empresas con Firebase
     */
    suspend fun syncCompanies(): Result<Unit> {
        return try {
            // Obtener empresas de Firebase
            val remoteCompanies = firestoreService.getActiveCompanies().getOrThrow()

            // Guardar en local
            remoteCompanies.forEach { company ->
                companyDAO.insertCompany(company)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== OPERACIONES DE LIMPIEZA =====

    /**
     * Eliminar empresas inactivas (solo admin)
     */
    suspend fun deleteInactiveCompanies(): Result<Unit> {
        return try {
            companyDAO.deleteInactiveCompanies()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== UTILIDADES =====

    /**
     * Validar ID de empresa
     */
    fun isValidCompanyId(companyId: String): Boolean {
        return companyId.isNotBlank() && companyId.length >= 2
    }

    /**
     * Obtener empresa por defecto si no existe
     */
    suspend fun getCompanyOrDefault(companyId: String): Company {
        return getCompanyById(companyId) ?: Company.getDefaultCompanies().first()
    }
}

/**
 * Data class para estadísticas de empresas
 */
data class CompanyStats(
    val totalCompanies: Int,
    val activeCompanies: Int,
    val inactiveCompanies: Int
)