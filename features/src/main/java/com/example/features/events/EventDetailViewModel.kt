package com.example.features.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringsiderevolution.data.repository.EventRepository
import com.example.ringsiderevolution.data.repository.WrestlerRepository
import com.example.ringsiderevolution.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val wrestlerRepository: WrestlerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    fun loadEvent(eventId: String) {
        viewModelScope.launch {
            println("🔄 EventDetailViewModel - Iniciando carga del evento: $eventId")
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val event = withTimeout(5000) {
                    eventRepository.getEventByIdFlow(eventId).first()
                }

                println("📦 EventDetailViewModel - Evento obtenido: $event")

                if (event != null) {
                    // Cargar luchadores participantes
                    val participatingWrestlers = loadParticipatingWrestlers(event.companyId, event.brand)

                    // Convertir a EventDetail - ✅ CORREGIDO: quitar followersCount
                    val eventDetail = EventDetail(
                        id = event.id,
                        name = event.name,
                        description = event.description,
                        location = event.location ?: "Ubicación no especificada",
                        venue = event.venue,
                        date = event.date,
                        status = event.status,
                        companyId = event.companyId,
                        brand = event.brand,
                        isMainEvent = event.isMainEvent,
                        commentsCount = event.commentsCount, // ✅ Usar commentsCount que sí existe
                        participatingWrestlers = participatingWrestlers
                    )

                    _uiState.value = _uiState.value.copy(
                        event = eventDetail,
                        isLoading = false,
                        error = null
                    )
                    println("✅ EventDetailViewModel - Evento cargado exitosamente")
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Evento no encontrado en la base de datos",
                        isLoading = false,
                        event = null
                    )
                    println("❌ EventDetailViewModel - Evento no encontrado")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al cargar evento: ${e.message}",
                    isLoading = false,
                    event = null
                )
                println("💥 EventDetailViewModel - Error: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private suspend fun loadParticipatingWrestlers(companyId: String, brand: String?): List<EventWrestler> {
        return try {
            val allWrestlers = withTimeout(3000) {
                wrestlerRepository.getAllWrestlers().first()
            }

            val filteredWrestlers = allWrestlers.filter { wrestler ->
                wrestler.companyId == companyId &&
                        (brand == null || wrestler.brand == brand || wrestler.brand.isNullOrBlank())
            }.take(6)

            filteredWrestlers.map { wrestler ->
                EventWrestler(
                    id = wrestler.id,
                    name = wrestler.name,
                    brand = wrestler.brand,
                    isChampion = !wrestler.championships.isNullOrBlank()
                )
            }
        } catch (e: Exception) {
            println("⚠️ EventDetailViewModel - Error cargando luchadores: ${e.message}")
            // Si falla, mostrar luchadores de ejemplo
            getExampleWrestlers(companyId, brand)
        }
    }

    private fun getExampleWrestlers(companyId: String, brand: String?): List<EventWrestler> {
        return when (companyId) {
            "WWE" -> when (brand) {
                "Raw" -> listOf(
                    EventWrestler("1", "Drew McIntyre", "Raw", true),
                    EventWrestler("2", "Seth Rollins", "Raw", false),
                    EventWrestler("3", "Cody Rhodes", "Raw", false)
                )
                "SmackDown" -> listOf(
                    EventWrestler("4", "Roman Reigns", "SmackDown", true),
                    EventWrestler("5", "Kevin Owens", "SmackDown", false),
                    EventWrestler("6", "LA Knight", "SmackDown", false)
                )
                "NXT" -> listOf(
                    EventWrestler("7", "Trick Williams", "NXT", true),
                    EventWrestler("8", "Ilja Dragunov", "NXT", false)
                )
                else -> listOf(
                    EventWrestler("9", "John Cena", "WWE", false),
                    EventWrestler("10", "The Undertaker", "WWE", false)
                )
            }
            "AEW" -> listOf(
                EventWrestler("11", "CM Punk", "AEW", true),
                EventWrestler("12", "Jon Moxley", "AEW", false),
                EventWrestler("13", "Orange Cassidy", "AEW", false)
            )
            "CMLL" -> listOf(
                EventWrestler("14", "Místico", "CMLL", true),
                EventWrestler("15", "Volador Jr.", "CMLL", false)
            )
            "AAA" -> listOf(
                EventWrestler("16", "Fénix", "AAA", true),
                EventWrestler("17", "Pentagón Jr.", "AAA", false)
            )
            else -> emptyList()
        }
    }

    fun followEvent(eventId: String) {
        viewModelScope.launch {
            try {
                _uiState.value.event?.let { currentEvent ->
                    _uiState.value = _uiState.value.copy(
                        event = currentEvent.copy(
                            commentsCount = currentEvent.commentsCount + 1 // ✅ Usar commentsCount
                        ),
                        message = "Siguiendo evento: ${currentEvent.name}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al seguir evento: ${e.message}"
                )
            }
        }
    }

    fun shareEvent(eventId: String) {
        viewModelScope.launch {
            try {
                _uiState.value.event?.let { event ->
                    val shareText = "¡Mira este evento de ${event.companyId}!\n\n" +
                            "${event.name}\n" +
                            "📅 ${DateUtils.formatTimestampDateTime(event.date)}\n" +
                            "📍 ${event.location}\n\n" +
                            "#RingsideRevolution #${event.companyId}"

                    _uiState.value = _uiState.value.copy(
                        message = "Compartiendo evento...",
                        shareText = shareText
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al compartir evento: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null, shareText = null)
    }
}

data class EventDetailUiState(
    val event: EventDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val shareText: String? = null
)