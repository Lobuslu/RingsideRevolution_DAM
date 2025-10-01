package com.example.ringsiderevolution.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.ringsiderevolution.data.entities.Company

/**
 * DAO para operaciones de base de datos de empresas
 */
@Dao
interface CompanyDAO {

    // ===== OPERACIONES BÁSICAS =====
    /**
     * Inserta una nueva empresa
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: Company)

    /**
     * Inserta múltiples empresas
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanies(companies: List<Company>)

    /**
     * Actualiza una empresa existente
     */
    @Update
    suspend fun updateCompany(company: Company)

    /**
     * Elimina una empresa
     */
    @Delete
    suspend fun deleteCompany(company: Company)

    // ===== CONSULTAS INDIVIDUALES =====
    /**
     * Obtiene una empresa por ID
     */
    @Query("SELECT * FROM companies WHERE id = :companyId")
    suspend fun getCompanyById(companyId: String): Company?

    /**
     * Obtiene una empresa como Flow (reactivo)
     */
    @Query("SELECT * FROM companies WHERE id = :companyId")
    fun getCompanyByIdFlow(companyId: String): Flow<Company?>

    // ===== CONSULTAS DE LISTA =====
    /**
     * Obtiene todas las empresas activas
     */
    @Query("SELECT * FROM companies WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveCompanies(): Flow<List<Company>>

    /**
     * Obtiene todas las empresas (incluidas inactivas)
     */
    @Query("SELECT * FROM companies ORDER BY name ASC")
    fun getAllCompanies(): Flow<List<Company>>

    /**
     * Obtiene empresas ordenadas por fecha de creación
     */
    @Query("SELECT * FROM companies WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getCompaniesByCreationDate(): Flow<List<Company>>

    // ===== BÚSQUEDAS =====
    /**
     * Busca empresas por nombre
     */
    @Query("SELECT * FROM companies WHERE name LIKE '%' || :query || '%' AND isActive = 1 ORDER BY name ASC")
    fun searchCompaniesByName(query: String): Flow<List<Company>>

    /**
     * Busca empresas por descripción
     */
    @Query("SELECT * FROM companies WHERE description LIKE '%' || :query || '%' AND isActive = 1 ORDER BY name ASC")
    fun searchCompaniesByDescription(query: String): Flow<List<Company>>

    /**
     * Búsqueda general de empresas
     */
    @Query("""
        SELECT * FROM companies 
        WHERE (name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') 
        AND isActive = 1 
        ORDER BY name ASC
    """)
    fun searchCompanies(query: String): Flow<List<Company>>

    // ===== OPERACIONES ESPECÍFICAS =====
    /**
     * Actualiza el logo de una empresa
     */
    @Query("UPDATE companies SET logoUrl = :logoUrl, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun updateCompanyLogo(companyId: String, logoUrl: String?, timestamp: Long)

    /**
     * Actualiza la descripción de una empresa
     */
    @Query("UPDATE companies SET description = :description, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun updateCompanyDescription(companyId: String, description: String?, timestamp: Long)

    /**
     * Actualiza el sitio web de una empresa
     */
    @Query("UPDATE companies SET websiteUrl = :websiteUrl, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun updateCompanyWebsite(companyId: String, websiteUrl: String?, timestamp: Long)

    /**
     * Actualiza el estado activo de una empresa
     */
    @Query("UPDATE companies SET isActive = :isActive, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun updateCompanyActiveStatus(companyId: String, isActive: Boolean, timestamp: Long)

    /**
     * Desactiva una empresa (soft delete)
     */
    @Query("UPDATE companies SET isActive = 0, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun deactivateCompany(companyId: String, timestamp: Long)

    /**
     * Activa una empresa
     */
    @Query("UPDATE companies SET isActive = 1, updatedAt = :timestamp WHERE id = :companyId")
    suspend fun activateCompany(companyId: String, timestamp: Long)

    // ===== VERIFICACIONES =====
    /**
     * Verifica si una empresa existe
     */
    @Query("SELECT EXISTS(SELECT 1 FROM companies WHERE id = :companyId)")
    suspend fun companyExists(companyId: String): Boolean

    /**
     * Verifica si una empresa está activa
     */
    @Query("SELECT EXISTS(SELECT 1 FROM companies WHERE id = :companyId AND isActive = 1)")
    suspend fun isCompanyActive(companyId: String): Boolean

    /**
     * Verifica si una empresa tiene logo
     */
    @Query("SELECT EXISTS(SELECT 1 FROM companies WHERE id = :companyId AND logoUrl IS NOT NULL)")
    suspend fun companyHasLogo(companyId: String): Boolean

    // ===== CONSULTAS ESTADÍSTICAS =====
    /**
     * Cuenta el total de empresas
     */
    @Query("SELECT COUNT(*) FROM companies")
    suspend fun getTotalCompaniesCount(): Int

    /**
     * Cuenta empresas activas
     */
    @Query("SELECT COUNT(*) FROM companies WHERE isActive = 1")
    suspend fun getActiveCompaniesCount(): Int

    /**
     * Cuenta empresas inactivas
     */
    @Query("SELECT COUNT(*) FROM companies WHERE isActive = 0")
    suspend fun getInactiveCompaniesCount(): Int

    /**
     * Obtiene empresas más recientes
     */
    @Query("SELECT * FROM companies WHERE isActive = 1 ORDER BY createdAt DESC LIMIT :limit")
    fun getNewestCompanies(limit: Int = 5): Flow<List<Company>>

    /**
     * Obtiene empresas más antiguas
     */
    @Query("SELECT * FROM companies WHERE isActive = 1 ORDER BY createdAt ASC LIMIT :limit")
    fun getOldestCompanies(limit: Int = 5): Flow<List<Company>>

    // ===== OPERACIONES DE LIMPIEZA =====
    /**
     * Elimina empresas inactivas
     */
    @Query("DELETE FROM companies WHERE isActive = 0")
    suspend fun deleteInactiveCompanies()

    /**
     * Elimina empresa por ID
     */
    @Query("DELETE FROM companies WHERE id = :companyId")
    suspend fun deleteCompanyById(companyId: String)

    /**
     * Elimina todas las empresas (para pruebas)
     */
    @Query("DELETE FROM companies")
    suspend fun deleteAllCompanies()

    // ===== OPERACIONES DE INICIALIZACIÓN =====
    /**
     * Inserta las empresas predeterminadas si no existen
     */
    suspend fun insertDefaultCompaniesIfNeeded() {
        val existingCount = getTotalCompaniesCount()
        if (existingCount == 0) {
            val defaultCompanies = Company.getDefaultCompanies()
            insertCompanies(defaultCompanies)
        }
    }
}