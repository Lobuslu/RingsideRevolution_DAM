package com.example.features.admin.wrestlers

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWrestlerScreen(
    onNavigateBack: () -> Unit,
    onWrestlerCreated: () -> Unit,
    viewModel: AddWrestlerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Mostrar SnackBar para éxito
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onWrestlerCreated()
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
                    text = "Agregar Luchador",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Crea un nuevo perfil de luchador",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isLoading) {
            LoadingState(message = "Creando luchador...")
        } else {
            WrestlerForm(
                uiState = uiState,
                onNameChange = viewModel::updateName,
                onRealNameChange = viewModel::updateRealName,
                onCompanyChange = viewModel::updateCompany,
                onBrandChange = viewModel::updateBrand,
                onHeightChange = viewModel::updateHeight,
                onWeightChange = viewModel::updateWeight,
                onBirthPlaceChange = viewModel::updateBirthPlace,
                onSpecialMoveChange = viewModel::updateSpecialMove,
                onBiographyChange = viewModel::updateBiography,
                onDebutDateChange = viewModel::updateDebutDate,
                onChampionshipsChange = viewModel::updateChampionships,
                onIsActiveChange = viewModel::updateIsActive,
                onCreateWrestler = viewModel::createWrestler,
                onClearError = viewModel::clearError
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class) // ← AGREGAR ESTA LÍNEA
@Composable
private fun WrestlerForm(
    uiState: AddWrestlerUiState,
    onNameChange: (String) -> Unit,
    onRealNameChange: (String) -> Unit,
    onCompanyChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onBirthPlaceChange: (String) -> Unit,
    onSpecialMoveChange: (String) -> Unit,
    onBiographyChange: (String) -> Unit,
    onDebutDateChange: (String) -> Unit,
    onChampionshipsChange: (String) -> Unit,
    onIsActiveChange: (Boolean) -> Unit,
    onCreateWrestler: () -> Unit,
    onClearError: () -> Unit
) {
    val companies = listOf("WWE", "AEW", "CMLL", "AAA")
    val wwebrands = listOf("Raw", "SmackDown", "NXT")

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Sección: Información Básica
            Text(
                text = "Información Básica",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            // Nombre del luchador
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text("Nombre del Luchador *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uiState.nameError != null,
                placeholder = { Text("ej. The Rock") }
            )

            uiState.nameError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Nombre real
            OutlinedTextField(
                value = uiState.realName,
                onValueChange = onRealNameChange,
                label = { Text("Nombre Real") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. Dwayne Johnson") }
            )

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

            Spacer(modifier = Modifier.height(8.dp))

            // Sección: Características Físicas
            Text(
                text = "Características Físicas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Altura
                OutlinedTextField(
                    value = uiState.height,
                    onValueChange = onHeightChange,
                    label = { Text("Altura") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("ej. 1.96m") }
                )

                // Peso
                OutlinedTextField(
                    value = uiState.weight,
                    onValueChange = onWeightChange,
                    label = { Text("Peso") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("ej. 118kg") }
                )
            }

            // Lugar de nacimiento
            OutlinedTextField(
                value = uiState.birthPlace,
                onValueChange = onBirthPlaceChange,
                label = { Text("Lugar de Nacimiento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. Hayward, California") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sección: Información de Carrera
            Text(
                text = "Información de Carrera",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            // Movimiento especial
            OutlinedTextField(
                value = uiState.specialMove,
                onValueChange = onSpecialMoveChange,
                label = { Text("Movimiento Especial") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. Rock Bottom, People's Elbow") }
            )

            // Fecha de debut
            OutlinedTextField(
                value = uiState.debutDate,
                onValueChange = onDebutDateChange,
                label = { Text("Fecha de Debut") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ej. 1996") }
            )

            // Campeonatos
            OutlinedTextField(
                value = uiState.championships,
                onValueChange = onChampionshipsChange,
                label = { Text("Campeonatos") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
                placeholder = { Text("ej. WWE Championship (10 veces), Royal Rumble Winner (2000)") }
            )

            // Biografía
            OutlinedTextField(
                value = uiState.biography,
                onValueChange = onBiographyChange,
                label = { Text("Biografía") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 6,
                placeholder = { Text("Describe la carrera y logros del luchador...") }
            )

            // Estado activo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Switch(
                    checked = uiState.isActive,
                    onCheckedChange = onIsActiveChange
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (uiState.isActive) "Luchador Activo" else "Luchador Retirado",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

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
                    text = "Crear Luchador",
                    onClick = onCreateWrestler,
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
                        text = "Los campos marcados con * son obligatorios. El luchador será visible para todos los usuarios una vez creado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}