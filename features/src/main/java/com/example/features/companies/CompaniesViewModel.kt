package com.example.features.companies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.CompanyRepository
import com.example.ringsiderevolution.data.repository.EventRepository
import com.example.ringsiderevolution.data.repository.WrestlerRepository
import com.example.ringsiderevolution.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

@HiltViewModel
class CompaniesViewModel @Inject constructor(
    private val companyRepository: CompanyRepository,
    private val eventRepository: EventRepository,
    private val wrestlerRepository: WrestlerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompaniesUiState())
    val uiState: StateFlow<CompaniesUiState> = _uiState.asStateFlow()

    private val _selectedCompany = MutableStateFlow(Constants.COMPANY_WWE)
    val selectedCompany: StateFlow<String> = _selectedCompany.asStateFlow()

    private val _selectedWWEBrand = MutableStateFlow(Constants.WWE_RAW)
    val selectedWWEBrand: StateFlow<String> = _selectedWWEBrand.asStateFlow()

    private val _companyOrder = MutableStateFlow(
        listOf(Constants.COMPANY_WWE, Constants.COMPANY_AEW, Constants.COMPANY_CMLL, Constants.COMPANY_AAA)
    )
    val companyOrder: StateFlow<List<String>> = _companyOrder.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // PRIMERO: Sincronizar con Firebase antes de cargar datos
                eventRepository.syncEvents()
                wrestlerRepository.syncWrestlers()

                // LUEGO: Cargar datos desde Room
                loadAllEvents()
                loadAllWrestlers()
                loadCompanyInfo(_selectedCompany.value)

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar datos: ${e.message}"
                )
            }
        }
    }

    // ===== CARGAR EVENTOS =====

    private suspend fun loadAllEvents() {
        try {
            // Usar timeout para evitar bloqueos infinitos
            val events = withTimeout(10000) {
                eventRepository.getAllEvents().first()
            }

            // Si no hay eventos después de sincronizar, mostrar vacío
            if (events.isEmpty()) {
                _uiState.value = _uiState.value.copy(
                    upcomingEvents = emptyList(),
                    liveEvents = emptyList(),
                    pastEvents = emptyList()
                )
                return
            }

            val currentCompany = _selectedCompany.value
            val filteredEvents = events.filter { event ->
                event.companyId == currentCompany
            }

            // Separar eventos por estado
            val now = System.currentTimeMillis()
            val upcoming = filteredEvents.filter {
                it.status == "UPCOMING" && it.date > now
            }.sortedBy { it.date }

            val live = filteredEvents.filter {
                it.status == "LIVE"
            }

            val past = filteredEvents.filter {
                it.status == "FINISHED" && it.date <= now
            }.sortedByDescending { it.date }

            // Convertir a CompanyEvent
            val upcomingEvents = upcoming.map { event ->
                CompanyEvent(
                    id = event.id,
                    name = event.name,
                    location = event.location ?: "Ubicación TBD",
                    venue = event.venue,
                    date = event.date,
                    status = event.status,
                    brand = event.brand,
                    companyId = event.companyId,
                    description = event.description
                )
            }

            val liveEvents = live.map { event ->
                CompanyEvent(
                    id = event.id,
                    name = event.name,
                    location = event.location ?: "Ubicación TBD",
                    venue = event.venue,
                    date = event.date,
                    status = event.status,
                    brand = event.brand,
                    companyId = event.companyId,
                    description = event.description
                )
            }

            val pastEvents = past.take(10).map { event ->
                CompanyEvent(
                    id = event.id,
                    name = event.name,
                    location = event.location ?: "Ubicación TBD",
                    venue = event.venue,
                    date = event.date,
                    status = event.status,
                    brand = event.brand,
                    companyId = event.companyId,
                    description = event.description
                )
            }

            _uiState.value = _uiState.value.copy(
                upcomingEvents = upcomingEvents,
                liveEvents = liveEvents,
                pastEvents = pastEvents
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Error al cargar eventos: ${e.message}",
                isLoading = false
            )
        }
    }

    // ===== CARGAR LUCHADORES =====

    private suspend fun loadAllWrestlers() {
        try {
            val wrestlers = withTimeout(10000) {
                wrestlerRepository.getAllWrestlers().first()
            }

            if (wrestlers.isEmpty()) {
                _uiState.value = _uiState.value.copy(wrestlers = emptyList())
                return
            }

            val currentCompany = _selectedCompany.value
            val currentBrand = if (currentCompany == Constants.COMPANY_WWE) {
                _selectedWWEBrand.value
            } else null

            val filteredWrestlers = wrestlers.filter { wrestler ->
                wrestler.companyId == currentCompany &&
                        (currentBrand == null || wrestler.brand == currentBrand)
            }

            val companyWrestlers = filteredWrestlers.map { wrestler ->
                CompanyWrestler(
                    id = wrestler.id,
                    name = wrestler.name,
                    imageUrl = wrestler.imageUrl,
                    company = wrestler.companyId,
                    brand = wrestler.brand,
                    isChampion = !wrestler.championships.isNullOrBlank()
                )
            }

            _uiState.value = _uiState.value.copy(wrestlers = companyWrestlers)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Error al cargar luchadores: ${e.message}",
                isLoading = false
            )
        }
    }

    // ===== MÉTODOS DE NAVEGACIÓN =====

    fun selectCompany(companyId: String) {
        _selectedCompany.value = companyId
        viewModelScope.launch {
            loadCompanyInfo(companyId)
            loadAllEvents() // Recargar eventos para la nueva empresa
            loadAllWrestlers() // Recargar luchadores para la nueva empresa
        }
    }

    fun selectWWEBrand(brand: String) {
        _selectedWWEBrand.value = brand
        viewModelScope.launch {
            loadAllWrestlers() // Recargar luchadores para la nueva marca
        }
    }

    fun isWWESelected(): Boolean {
        return _selectedCompany.value == Constants.COMPANY_WWE
    }

    fun reorderCompanies(newOrder: List<String>) {
        _companyOrder.value = newOrder
    }

    fun refreshCurrentCompany() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                // Resincronizar con Firebase
                eventRepository.syncEvents()
                wrestlerRepository.syncWrestlers()

                loadAllEvents()
                loadAllWrestlers()
                loadCompanyInfo(_selectedCompany.value)
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al actualizar: ${e.message}"
                )
            }
        }
    }

    fun searchWrestlers(query: String) {
        val currentWrestlers = _uiState.value.wrestlers
        if (query.isBlank()) {
            // Si la búsqueda está vacía, recargar todos los luchadores
            viewModelScope.launch {
                loadAllWrestlers()
            }
        } else {
            // Filtrar luchadores localmente
            val filteredWrestlers = currentWrestlers.filter { wrestler ->
                wrestler.name.contains(query, ignoreCase = true)
            }
            _uiState.value = _uiState.value.copy(wrestlers = filteredWrestlers)
        }
    }

    fun loadMorePastEvents() {
        // TODO: Implementar paginación de eventos pasados
        viewModelScope.launch {
            try {
                // Por ahora, solo mostrar más eventos existentes
                val currentPastEvents = _uiState.value.pastEvents
                // Lógica para cargar más eventos...
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al cargar más eventos: ${e.message}"
                )
            }
        }
    }

    // ===== INFORMACIÓN DE EMPRESA =====

    private suspend fun loadCompanyInfo(companyId: String) {
        try {
            // Usar información predefinida si no existe en la BD
            val companyInfo = when (companyId) {
                Constants.COMPANY_WWE -> CompanyInfo(
                    id = "WWE",
                    name = "WWE",
                    displayName = "World Wrestling Entertainment",
                    description = "La empresa de entretenimiento deportivo más grande del mundo",
                    logoUrl = null,
                    websiteUrl = "https://www.wwe.com",
                    isActive = true
                )
                Constants.COMPANY_AEW -> CompanyInfo(
                    id = "AEW",
                    name = "AEW",
                    displayName = "All Elite Wrestling",
                    description = "Promoción de lucha libre profesional americana",
                    logoUrl = null,
                    websiteUrl = "https://www.allelitewrestling.com",
                    isActive = true
                )
                Constants.COMPANY_CMLL -> CompanyInfo(
                    id = "CMLL",
                    name = "CMLL",
                    displayName = "Consejo Mundial de Lucha Libre",
                    description = "La empresa de lucha libre más antigua del mundo",
                    logoUrl = null,
                    websiteUrl = "https://www.cmll.com",
                    isActive = true
                )
                Constants.COMPANY_AAA -> CompanyInfo(
                    id = "AAA",
                    name = "AAA",
                    displayName = "Lucha Libre AAA Worldwide",
                    description = "Promoción mexicana de lucha libre",
                    logoUrl = null,
                    websiteUrl = "https://www.luchalibreaaa.com",
                    isActive = true
                )
                else -> null
            }

            _uiState.value = _uiState.value.copy(currentCompanyInfo = companyInfo)
        } catch (e: Exception) {
            // No crítico si falla
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

// ===== DATA CLASSES (sin cambios) =====

data class CompaniesUiState(
    val currentCompanyInfo: CompanyInfo? = null,
    val liveEvents: List<CompanyEvent> = emptyList(),
    val news: List<CompanyNews> = emptyList(),
    val trending: List<TrendingTopic> = emptyList(),
    val upcomingEvents: List<CompanyEvent> = emptyList(),
    val wrestlers: List<CompanyWrestler> = emptyList(),
    val pastEvents: List<CompanyEvent> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class CompanyInfo(
    val id: String,
    val name: String,
    val displayName: String,
    val description: String,
    val logoUrl: String?,
    val websiteUrl: String?,
    val isActive: Boolean
)

data class CompanyEvent(
    val id: String,
    val name: String,
    val location: String,
    val venue: String? = null,
    val date: Long,
    val status: String,
    val brand: String?,
    val companyId: String,
    val description: String? = null
)

data class CompanyNews(
    val id: String,
    val title: String,
    val timeAgo: String
)

data class TrendingTopic(
    val hashtag: String,
    val mentions: String
)

data class CompanyWrestler(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val company: String,
    val brand: String?,
    val isChampion: Boolean
)