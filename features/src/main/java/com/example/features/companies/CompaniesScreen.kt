package com.example.features.companies


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ringsiderevolution.utils.Constants
import com.example.ui.components.RingsideCard
import com.example.ui.components.RingsideElevatedCard
import com.example.ui.components.RingsideOutlinedCard
import components.LoadingState
import components.ErrorState
import com.example.ui.components.RingsideTextField

/**
 * Pantalla de empresas de lucha libre con contenido específico por empresa
 */
@Composable
fun CompaniesScreen(
    onNavigateToEvent: (String) -> Unit,
    onNavigateToWrestler: (String) -> Unit,
    viewModel: CompaniesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCompany by viewModel.selectedCompany.collectAsStateWithLifecycle()
    val selectedWWEBrand by viewModel.selectedWWEBrand.collectAsStateWithLifecycle()
    val companyOrder by viewModel.companyOrder.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // ViewModel ya carga datos automáticamente en init
    }

    when {
        uiState.isLoading -> {
            LoadingState(message = "Cargando empresas...")
        }

        uiState.error != null -> {
            ErrorState(
                message = uiState.error!!,
                onRetry = { viewModel.refreshCurrentCompany() }
            )
        }

        else -> {
            CompaniesContent(
                uiState = uiState,
                selectedCompany = selectedCompany,
                selectedWWEBrand = selectedWWEBrand,
                companyOrder = companyOrder,
                searchQuery = searchQuery,
                onSearchQueryChange = {
                    searchQuery = it
                    viewModel.searchWrestlers(it)
                },
                onCompanySelected = viewModel::selectCompany,
                onWWEBrandSelected = viewModel::selectWWEBrand,
                onNavigateToEvent = onNavigateToEvent,
                onNavigateToWrestler = onNavigateToWrestler,
                onRefresh = viewModel::refreshCurrentCompany,
                onLoadMoreEvents = viewModel::loadMorePastEvents,
                onShowFilterDialog = { showFilterDialog = true },
                isWWESelected = viewModel.isWWESelected()
            )
        }
    }

    // Dialog para reordenar empresas
    if (showFilterDialog) {
        CompanyReorderDialog(
            currentOrder = companyOrder,
            onOrderChanged = { newOrder ->
                viewModel.reorderCompanies(newOrder)
                showFilterDialog = false
            },
            onDismiss = { showFilterDialog = false }
        )
    }
}

@Composable
private fun CompaniesContent(
    uiState: CompaniesUiState,
    selectedCompany: String,
    selectedWWEBrand: String,
    companyOrder: List<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCompanySelected: (String) -> Unit,
    onWWEBrandSelected: (String) -> Unit,
    onNavigateToEvent: (String) -> Unit,
    onNavigateToWrestler: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMoreEvents: () -> Unit,
    onShowFilterDialog: () -> Unit,
    isWWESelected: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header con navegación de empresas
        item {
            CompanyNavigationSection(
                companyOrder = companyOrder,
                selectedCompany = selectedCompany,
                onCompanySelected = onCompanySelected,
                onShowFilterDialog = onShowFilterDialog
            )
        }

        // Navegación de marcas WWE si está seleccionada
        if (isWWESelected) {
            item {
                WWEBrandNavigation(
                    selectedBrand = selectedWWEBrand,
                    onBrandSelected = onWWEBrandSelected
                )
            }
        }

        // Información de la empresa
        if (uiState.currentCompanyInfo != null) {
            item {
                CompanyInfoSection(
                    companyInfo = uiState.currentCompanyInfo,
                    onRefresh = onRefresh
                )
            }
        }

        // Eventos en vivo
        if (uiState.liveEvents.isNotEmpty()) {
            item {
                LiveEventsSection(
                    liveEvents = uiState.liveEvents,
                    onNavigateToEvent = onNavigateToEvent
                )
            }
        }

        // Noticias y trending
        item {
            NewsAndTrendingSection(
                news = uiState.news,
                trending = uiState.trending
            )
        }

        // Eventos próximos
        if (uiState.upcomingEvents.isNotEmpty()) {
            item {
                EventsSection(
                    title = "Próximos Eventos",
                    events = uiState.upcomingEvents,
                    onNavigateToEvent = onNavigateToEvent,
                    showStatus = true
                )
            }
        }

        // Roster de luchadores
        item {
            WrestlersSection(
                wrestlers = uiState.wrestlers,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onNavigateToWrestler = onNavigateToWrestler,
                selectedCompany = selectedCompany,
                selectedBrand = if (isWWESelected) selectedWWEBrand else null
            )
        }

        // Archivo de eventos
        if (uiState.pastEvents.isNotEmpty()) {
            item {
                EventsSection(
                    title = "Archivo de Eventos",
                    events = uiState.pastEvents,
                    onNavigateToEvent = onNavigateToEvent,
                    showStatus = false,
                    onLoadMore = onLoadMoreEvents
                )
            }
        }

        // Espaciado para bottom navigation
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun CompanyNavigationSection(
    companyOrder: List<String>,
    selectedCompany: String,
    onCompanySelected: (String) -> Unit,
    onShowFilterDialog: () -> Unit
) {
    RingsideElevatedCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Empresas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                IconButton(onClick = onShowFilterDialog) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Reordenar empresas"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(companyOrder) { company ->
                    CompanyTab(
                        company = company,
                        isSelected = company == selectedCompany,
                        onSelected = onCompanySelected
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyTab(
    company: String,
    isSelected: Boolean,
    onSelected: (String) -> Unit
) {
    val companyColor = when (company) {
        Constants.COMPANY_WWE -> Color(0xFFFFD700)
        Constants.COMPANY_AEW -> Color(0xFFFFFF00)
        Constants.COMPANY_CMLL -> Color(0xFF0000FF)
        Constants.COMPANY_AAA -> Color(0xFFFF0000)
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        onClick = { onSelected(company) },
        modifier = Modifier.width(100.dp),
        color = if (isSelected) {
            companyColor.copy(alpha = 0.2f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            BorderStroke(2.dp, companyColor)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = companyColor.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = company,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun WWEBrandNavigation(
    selectedBrand: String,
    onBrandSelected: (String) -> Unit
) {
    RingsideCard {
        Column {
            Text(
                text = "Marcas WWE",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(Constants.WWE_RAW, Constants.WWE_SMACKDOWN, Constants.WWE_NXT).forEach { brand ->
                    FilterChip(
                        onClick = { onBrandSelected(brand) },
                        label = {
                            Text(
                                text = when(brand) {
                                    Constants.WWE_RAW -> "Raw"
                                    Constants.WWE_SMACKDOWN -> "SmackDown"
                                    Constants.WWE_NXT -> "NXT"
                                    else -> brand
                                }
                            )
                        },
                        selected = brand == selectedBrand,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyInfoSection(
    companyInfo: CompanyInfo,
    onRefresh: () -> Unit
) {
    RingsideElevatedCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo placeholder
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Text(
                    text = companyInfo.name.take(1),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.wrapContentSize()
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = companyInfo.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = companyInfo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar"
                )
            }
        }
    }
}

@Composable
private fun LiveEventsSection(
    liveEvents: List<CompanyEvent>,
    onNavigateToEvent: (String) -> Unit
) {
    Column {
        Text(
            text = "🔴 EN VIVO",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Red,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(liveEvents) { event ->
                LiveEventCard(
                    event = event,
                    onClick = { onNavigateToEvent(event.id) }
                )
            }
        }
    }
}

@Composable
private fun LiveEventCard(
    event: CompanyEvent,
    onClick: () -> Unit
) {
    RingsideElevatedCard(
        onClick = onClick,
        modifier = Modifier.width(280.dp)
    ) {
        Column {
            Surface(
                color = Color.Red,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(
                    text = "🔴 EN VIVO",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = event.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NewsAndTrendingSection(
    news: List<CompanyNews>,
    trending: List<TrendingTopic>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Noticias
        if (news.isNotEmpty()) {
            RingsideCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Noticias",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                news.take(3).forEach { newsItem ->
                    NewsItem(news = newsItem)
                    if (newsItem != news.take(3).last()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Trending
        if (trending.isNotEmpty()) {
            RingsideCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Trending",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                trending.take(3).forEach { trendingItem ->
                    TrendingItem(trending = trendingItem)
                    if (trendingItem != trending.take(3).last()) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsItem(news: CompanyNews) {
    Column {
        Text(
            text = news.title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = news.timeAgo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TrendingItem(trending: TrendingTopic) {
    Column {
        Text(
            text = trending.hashtag,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = trending.mentions,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EventsSection(
    title: String,
    events: List<CompanyEvent>,
    onNavigateToEvent: (String) -> Unit,
    showStatus: Boolean,
    onLoadMore: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (onLoadMore != null) {
                TextButton(onClick = onLoadMore) {
                    Text("Cargar más")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(events) { event ->
                EventCard(
                    event = event,
                    showStatus = showStatus,
                    onClick = { onNavigateToEvent(event.id) }
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: CompanyEvent,
    showStatus: Boolean,
    onClick: () -> Unit
) {
    RingsideOutlinedCard(
        onClick = onClick,
        modifier = Modifier.width(240.dp)
    ) {
        Column {
            if (showStatus && event.status == Constants.EVENT_STATUS_UPCOMING) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "PRÓXIMO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = event.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.location,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (event.brand != null) {
                Text(
                    text = event.brand,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun WrestlersSection(
    wrestlers: List<CompanyWrestler>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigateToWrestler: (String) -> Unit,
    selectedCompany: String,
    selectedBrand: String?
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Roster",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (selectedBrand != null) {
                    Text(
                        text = selectedBrand,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "${wrestlers.size} luchadores",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        RingsideTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = "Buscar luchadores",
            placeholder = "Nombre del luchador...",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(wrestlers) { wrestler ->
                WrestlerCard(
                    wrestler = wrestler,
                    onClick = { onNavigateToWrestler(wrestler.id) }
                )
            }
        }
    }
}

@Composable
private fun WrestlerCard(
    wrestler: CompanyWrestler,
    onClick: () -> Unit
) {
    RingsideCard(
        onClick = onClick,
        modifier = Modifier.width(120.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier.size(80.dp)
            ) {
                Text(
                    text = wrestler.name.take(2).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.wrapContentSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = wrestler.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (wrestler.isChampion) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = Color(0xFFFFD700),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "🏆",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyReorderDialog(
    currentOrder: List<String>,
    onOrderChanged: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var tempOrder by remember { mutableStateOf(currentOrder) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reordenar Empresas") },
        text = {
            Column {
                Text("Arrastra para reordenar:")
                Spacer(modifier = Modifier.height(16.dp))

                tempOrder.forEachIndexed { index, company ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(company, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onOrderChanged(tempOrder) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}