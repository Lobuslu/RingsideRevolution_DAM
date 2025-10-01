package com.example.features.admin.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.RingsideButton
import components.RingsideOutlinedButton
import components.LoadingState
import components.ErrorState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventScreen(
    onNavigateBack: () -> Unit,
    onEventCreated: () -> Unit,
    viewModel: AddEventViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Mostrar SnackBar para éxito
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onEventCreated()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Agregar Evento",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Crea un nuevo evento de lucha libre",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isLoading) {
            LoadingState(message = "Creando evento...")
        } else {
            EventForm(
                uiState = uiState,
                onEventNameChange = viewModel::updateEventName,
                onCompanyChange = viewModel::updateCompany,
                onBrandChange = viewModel::updateBrand,
                onDateChange = viewModel::updateDate,
                onLocationChange = viewModel::updateLocation,
                onVenueChange = viewModel::updateVenue,
                onDescriptionChange = viewModel::updateDescription,
                onStatusChange = viewModel::updateStatus,
                onCreateEvent = viewModel::createEvent,
                onClearError = viewModel::clearError
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class) // ← AGREGAR ESTA LÍNEA
@Composable
private fun EventForm(
    uiState: AddEventUiState,
    onEventNameChange: (String) -> Unit,
    onCompanyChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onLocationChange: (String) -> Unit,
    onVenueChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onCreateEvent: () -> Unit,
    onClearError: () -> Unit
) {
    val companies = listOf("WWE", "AEW", "CMLL", "AAA")
    val wwebrands = listOf("Raw", "SmackDown", "NXT")
    val eventStatuses = listOf("UPCOMING", "LIVE", "FINISHED")

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nombre del evento
            OutlinedTextField(
                value = uiState.eventName,
                onValueChange = onEventNameChange,
                label = { Text("Nombre del Evento *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uiState.eventNameError != null,
                placeholder = { Text("ej. Monday Night Raw") }
            )

            uiState.eventNameError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Empresa
            var companyExpanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = companyExpanded,
                onExpandedChange = { companyExpanded = !companyExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.company,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Empresa *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = companyExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    isError = uiState.companyError != null
                )

                ExposedDropdownMenu(
                    expanded = companyExpanded,
                    onDismissRequest = { companyExpanded = false }
                ) {
                    companies.forEach { company ->
                        DropdownMenuItem(
                            text = { Text(company) },
                            onClick = {
                                onCompanyChange(company)
                                companyExpanded = false
                            }
                        )
                    }
                }
            }

            uiState.companyError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Marca (solo para WWE)
            if (uiState.company == "WWE") {
                var brandExpanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = brandExpanded,
                    onExpandedChange = { brandExpanded = !brandExpanded }
                ) {
                    OutlinedTextField(
                        value = uiState.brand ?: "",
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Marca") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = brandExpanded,
                        onDismissRequest = { brandExpanded = false }
                    ) {
                        wwebrands.forEach { brand ->
                            DropdownMenuItem(
                                text = { Text(brand) },
                                onClick = {
                                    onBrandChange(brand)
                                    brandExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Fecha del evento
            OutlinedTextField(
                value = if (uiState.date > 0) {
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(uiState.date))
                } else "",
                onValueChange = { },
                label = { Text("Fecha y Hora *") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                isError = uiState.dateError != null,
                trailingIcon = {
                    IconButton(onClick = {
                        // TODO: Implementar DateTimePicker
                        // Por ahora usar fecha actual + 1 día
                        onDateChange(System.currentTimeMillis() + 86400000)
                    }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar fecha")
                    }
                },
                placeholder = { Text("Selecciona fecha y hora") }
            )

            uiState.dateError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Ubicación
            OutlinedTextField(
                value = uiState.location,
                onValueChange = onLocationChange,
                label = { Text("Ubicación") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. Los Angeles, CA") }
            )

            // Venue/Arena
            OutlinedTextField(
                value = uiState.venue,
                onValueChange = onVenueChange,
                label = { Text("Arena/Venue") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. Staples Center") }
            )

            // Estado
            var statusExpanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = !statusExpanded }
            ) {
                OutlinedTextField(
                    value = when (uiState.status) {
                        "UPCOMING" -> "Próximo"
                        "LIVE" -> "En Vivo"
                        "FINISHED" -> "Terminado"
                        else -> uiState.status
                    },
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Estado *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    eventStatuses.forEach { status ->
                        DropdownMenuItem(
                            text = {
                                Text(when (status) {
                                    "UPCOMING" -> "Próximo"
                                    "LIVE" -> "En Vivo"
                                    "FINISHED" -> "Terminado"
                                    else -> status
                                })
                            },
                            onClick = {
                                onStatusChange(status)
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            // Descripción
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Describe el evento, cartelera principal, etc.") }
            )

            // Mostrar error general si existe
            uiState.error?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                LaunchedEffect(error) {
                    kotlinx.coroutines.delay(5000)
                    onClearError()
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RingsideOutlinedButton(
                    text = "Cancelar",
                    onClick = { /* Navegar atrás o limpiar formulario */ },
                    modifier = Modifier.weight(1f)
                )

                RingsideButton(
                    text = "Crear Evento",
                    onClick = onCreateEvent,
                    enabled = uiState.isFormValid && !uiState.isLoading,
                    modifier = Modifier.weight(1f)
                )
            }

            // Nota informativa
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Los campos marcados con * son obligatorios. El evento será visible para todos los usuarios una vez creado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}