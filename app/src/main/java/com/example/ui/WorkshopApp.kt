package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Outbound
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EmployeeEntity
import com.example.data.LoanStatus
import com.example.data.LoanWithDetails
import com.example.data.ToolEntity
import com.example.data.ToolStatus
import com.example.ui.theme.OnSafetyOrangeContainer
import com.example.ui.theme.OnStatusAvailable
import com.example.ui.theme.OnStatusLoaned
import com.example.ui.theme.OnStatusMaintenance
import com.example.ui.theme.SafetyOrangeContainer
import com.example.ui.theme.SafetyOrangePrimary
import com.example.ui.theme.StatusAvailable
import com.example.ui.theme.StatusAvailableContainer
import com.example.ui.theme.StatusLoaned
import com.example.ui.theme.StatusLoanedContainer
import com.example.ui.theme.StatusMaintenance
import com.example.ui.theme.StatusMaintenanceContainer
import com.example.ui.theme.SteelSecondary
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopApp(viewModel: WorkshopViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tools by viewModel.filteredTools.collectAsStateWithLifecycle()
    val allToolsList by viewModel.allTools.collectAsStateWithLifecycle()
    val availableToolsList by viewModel.availableTools.collectAsStateWithLifecycle()
    val employeesList by viewModel.allEmployees.collectAsStateWithLifecycle()
    val loansList by viewModel.allLoansWithDetails.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            WorkshopTopBar(
                searchQuery = uiState.searchQuery,
                onSearchChange = { viewModel.setSearchQuery(it) }
            )
        },
        bottomBar = {
            WorkshopBottomNavigation(
                selectedTab = uiState.selectedTab,
                onTabSelected = { viewModel.setTab(it) }
            )
        },
        floatingActionButton = {
            if (uiState.selectedTab == NavigationTab.INVENTORY) {
                FloatingActionButton(
                    onClick = { viewModel.openAddToolDialog() },
                    containerColor = SafetyOrangeContainer,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_tool_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Registrar Herramienta")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                NavigationTab.DASHBOARD -> DashboardScreen(
                    tools = allToolsList,
                    loans = loansList,
                    onNavigateToLoans = { viewModel.setTab(NavigationTab.LOANS) },
                    onNavigateToInventory = { viewModel.setTab(NavigationTab.INVENTORY) },
                    onQuickReturn = { loanId -> viewModel.returnLoan(loanId) },
                    onOpenAddLoan = { viewModel.openAddLoanDialog() },
                    onOpenAddTool = { viewModel.openAddToolDialog() }
                )
                NavigationTab.INVENTORY -> InventoryScreen(
                    tools = tools,
                    selectedCategory = uiState.selectedCategory,
                    selectedStatus = uiState.selectedStatus,
                    onCategorySelect = { viewModel.setSelectedCategory(it) },
                    onStatusSelect = { viewModel.setSelectedStatus(it) },
                    onToolClick = { viewModel.selectToolForDetail(it) }
                )
                NavigationTab.LOANS -> LoansScreen(
                    loans = loansList,
                    availableTools = availableToolsList,
                    employees = employeesList,
                    onQuickReturn = { loanId -> viewModel.returnLoan(loanId) },
                    onAuthorizeLoan = { toolId, empId, hours, notes ->
                        viewModel.createLoan(toolId, empId, hours, notes)
                    },
                    onOpenAddEmployee = { viewModel.openAddEmployeeDialog() }
                )
                NavigationTab.EMPLOYEES -> EmployeesScreen(
                    employees = employeesList,
                    loans = loansList,
                    onAddEmployeeClick = { viewModel.openAddEmployeeDialog() }
                )
            }
        }
    }

    // Modal Dialogs
    if (uiState.showAddToolDialog) {
        AddToolDialog(
            onDismiss = { viewModel.closeAddToolDialog() },
            onConfirm = { name, brand, cat, serial, desc, loc ->
                viewModel.addTool(name, brand, cat, serial, desc, loc)
            }
        )
    }

    if (uiState.showAddLoanDialog) {
        AddLoanDialog(
            availableTools = availableToolsList,
            employees = employeesList,
            onDismiss = { viewModel.closeAddLoanDialog() },
            onConfirm = { toolId, empId, hours, notes ->
                viewModel.createLoan(toolId, empId, hours, notes)
            }
        )
    }

    if (uiState.showAddEmployeeDialog) {
        AddEmployeeDialog(
            onDismiss = { viewModel.closeAddEmployeeDialog() },
            onConfirm = { name, role, code, phone ->
                viewModel.addEmployee(name, role, code, phone)
            }
        )
    }

    uiState.selectedToolForDetail?.let { tool ->
        ToolDetailDialog(
            tool = tool,
            activeLoan = loansList.find { it.tool.id == tool.id && it.loan.status == LoanStatus.ACTIVE },
            onDismiss = { viewModel.selectToolForDetail(null) },
            onLoanClick = {
                viewModel.selectToolForDetail(null)
                viewModel.openAddLoanDialog()
            },
            onReturnClick = { loanId ->
                viewModel.returnLoan(loanId)
                viewModel.selectToolForDetail(null)
            },
            onSetStatus = { status -> viewModel.setToolStatus(tool.id, status) },
            onDeleteTool = { viewModel.deleteTool(tool) }
        )
    }
}

@Composable
fun WorkshopTopBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    var isSearching by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PrecisionManufacturing,
                        contentDescription = null,
                        tint = SafetyOrangePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "WORKSHOP PRO",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = SafetyOrangePrimary
                    )
                }

                IconButton(onClick = { isSearching = !isSearching }) {
                    Icon(
                        imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = SteelSecondary
                    )
                }
            }

            AnimatedVisibility(visible = isSearching) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Buscar herramienta, marca o N/S...", color = SteelSecondary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("search_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafetyOrangePrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = SurfaceContainerHigh,
                        unfocusedContainerColor = SurfaceContainerHigh
                    )
                )
            }
        }
    }
}

@Composable
fun WorkshopBottomNavigation(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = selectedTab == NavigationTab.DASHBOARD,
            onClick = { onTabSelected(NavigationTab.DASHBOARD) },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Panel") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnSafetyOrangeContainer,
                selectedTextColor = SafetyOrangePrimary,
                indicatorColor = SafetyOrangeContainer,
                unselectedIconColor = SteelSecondary,
                unselectedTextColor = SteelSecondary
            ),
            modifier = Modifier.testTag("tab_dashboard")
        )
        NavigationBarItem(
            selected = selectedTab == NavigationTab.INVENTORY,
            onClick = { onTabSelected(NavigationTab.INVENTORY) },
            icon = { Icon(Icons.Default.Construction, contentDescription = null) },
            label = { Text("Inventario") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnSafetyOrangeContainer,
                selectedTextColor = SafetyOrangePrimary,
                indicatorColor = SafetyOrangeContainer,
                unselectedIconColor = SteelSecondary,
                unselectedTextColor = SteelSecondary
            ),
            modifier = Modifier.testTag("tab_inventory")
        )
        NavigationBarItem(
            selected = selectedTab == NavigationTab.LOANS,
            onClick = { onTabSelected(NavigationTab.LOANS) },
            icon = { Icon(Icons.Default.Handyman, contentDescription = null) },
            label = { Text("Préstamos") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnSafetyOrangeContainer,
                selectedTextColor = SafetyOrangePrimary,
                indicatorColor = SafetyOrangeContainer,
                unselectedIconColor = SteelSecondary,
                unselectedTextColor = SteelSecondary
            ),
            modifier = Modifier.testTag("tab_loans")
        )
        NavigationBarItem(
            selected = selectedTab == NavigationTab.EMPLOYEES,
            onClick = { onTabSelected(NavigationTab.EMPLOYEES) },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Empleados") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = OnSafetyOrangeContainer,
                selectedTextColor = SafetyOrangePrimary,
                indicatorColor = SafetyOrangeContainer,
                unselectedIconColor = SteelSecondary,
                unselectedTextColor = SteelSecondary
            ),
            modifier = Modifier.testTag("tab_employees")
        )
    }
}

// -----------------------------------------------------------------------------
// DASHBOARD SCREEN
// -----------------------------------------------------------------------------
@Composable
fun DashboardScreen(
    tools: List<ToolEntity>,
    loans: List<LoanWithDetails>,
    onNavigateToLoans: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onQuickReturn: (Long) -> Unit,
    onOpenAddLoan: () -> Unit,
    onOpenAddTool: () -> Unit
) {
    val totalCount = tools.size
    val activeLoans = loans.filter { it.loan.status == LoanStatus.ACTIVE }
    val loanedCount = activeLoans.size
    val maintenanceCount = tools.count { it.status == ToolStatus.MAINTENANCE }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Vista General",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Stat Cards Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "TOTAL HERRAMIENTAS",
                    value = totalCount.toString(),
                    icon = Icons.Default.Build,
                    color = SteelSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "EN PRÉSTAMO",
                    value = loanedCount.toString(),
                    icon = Icons.Default.Outbound,
                    color = SafetyOrangeContainer,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "MANTENIMIENTO",
                    value = maintenanceCount.toString(),
                    icon = Icons.Default.Warning,
                    color = StatusLoaned,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Action Buttons Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onOpenAddLoan,
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dashboard_btn_new_loan")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nuevo Préstamo", color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenAddTool,
                    shape = RoundedCornerShape(8.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(SteelSecondary)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dashboard_btn_add_tool")
                ) {
                    Icon(Icons.Default.BuildCircle, contentDescription = null, tint = SteelSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registrar Herramienta", color = SteelSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Recent Activity Feed
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Actividad Reciente",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onNavigateToLoans) {
                    Text("VER TODO", color = SafetyOrangePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (activeLoans.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay préstamos activos en este momento.", color = SteelSecondary)
                    }
                }
            }
        } else {
            items(activeLoans.take(5)) { loanItem ->
                ActiveLoanItemCard(
                    loanDetails = loanItem,
                    onQuickReturn = { onQuickReturn(loanItem.loan.id) }
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
fun ActiveLoanItemCard(
    loanDetails: LoanWithDetails,
    onQuickReturn: () -> Unit
) {
    val isOverdue = System.currentTimeMillis() > loanDetails.loan.expectedReturnDate

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
        shape = RoundedCornerShape(8.dp),
        border = if (isOverdue) androidx.compose.foundation.BorderStroke(1.dp, StatusLoaned) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SurfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Handyman,
                        contentDescription = null,
                        tint = SteelSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = loanDetails.tool.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Prestado a: ${loanDetails.employee.name} (${loanDetails.tool.serialNumber})",
                        style = MaterialTheme.typography.bodySmall,
                        color = SteelSecondary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                if (isOverdue) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = StatusLoaned, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("VENCIDO", color = StatusLoaned, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = SafetyOrangePrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Activo", color = SafetyOrangePrimary, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onQuickReturn,
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("btn_quick_return_${loanDetails.loan.id}")
                ) {
                    Text("Devolución", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// INVENTORY SCREEN
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    tools: List<ToolEntity>,
    selectedCategory: String,
    selectedStatus: String,
    onCategorySelect: (String) -> Unit,
    onStatusSelect: (String) -> Unit,
    onToolClick: (ToolEntity) -> Unit
) {
    val categories = listOf("Todas", "Eléctricas", "Manuales", "Diagnóstico", "Especialidad")
    val statuses = listOf("Todas", "Disponibles", "Prestadas", "Mantenimiento")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Inventario de Herramientas",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Filter Chips Bar: Categories
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategorySelect(cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SafetyOrangeContainer,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("filter_cat_$cat")
                )
            }
        }

        // Filter Chips Bar: Availability Status
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            items(statuses) { status ->
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = { onStatusSelect(status) },
                    label = { Text(status) },
                    leadingIcon = {
                        val iconVector = when (status) {
                            "Disponibles" -> Icons.Default.CheckCircle
                            "Prestadas" -> Icons.Default.Outbound
                            "Mantenimiento" -> Icons.Default.Warning
                            else -> Icons.Default.FilterList
                        }
                        Icon(iconVector, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SurfaceContainerHighest,
                        selectedLabelColor = SafetyOrangePrimary
                    ),
                    modifier = Modifier.testTag("filter_status_$status")
                )
            }
        }

        if (tools.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Construction,
                        contentDescription = null,
                        tint = SteelSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No se encontraron herramientas",
                        style = MaterialTheme.typography.titleMedium,
                        color = SteelSecondary
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(tools) { tool ->
                    ToolCardItem(
                        tool = tool,
                        onClick = { onToolClick(tool) }
                    )
                }
            }
        }
    }
}

@Composable
fun ToolCardItem(
    tool: ToolEntity,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("tool_card_${tool.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Status Badge Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tool.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SteelSecondary
                )
                StatusBadge(status = tool.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tool Name & Details
            Text(
                text = tool.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = SteelSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Serial Number & Location Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "N/S: ${tool.serialNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SafetyOrangePrimary,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = tool.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelSecondary
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: ToolStatus) {
    val bgColor: Color
    val textColor: Color
    val label: String

    when (status) {
        ToolStatus.AVAILABLE -> {
            bgColor = StatusAvailableContainer
            textColor = OnStatusAvailable
            label = "Disponible"
        }
        ToolStatus.LOANED -> {
            bgColor = StatusLoanedContainer
            textColor = OnStatusLoaned
            label = "Prestada"
        }
        ToolStatus.MAINTENANCE -> {
            bgColor = StatusMaintenanceContainer
            textColor = OnStatusMaintenance
            label = "Mantenimiento"
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
        )
    }
}

// -----------------------------------------------------------------------------
// LOANS SCREEN
// -----------------------------------------------------------------------------
@Composable
fun LoansScreen(
    loans: List<LoanWithDetails>,
    availableTools: List<ToolEntity>,
    employees: List<EmployeeEntity>,
    onQuickReturn: (Long) -> Unit,
    onAuthorizeLoan: (toolId: Long, employeeId: Long, durationHours: Int, notes: String) -> Unit,
    onOpenAddEmployee: () -> Unit
) {
    val activeLoans = loans.filter { it.loan.status == LoanStatus.ACTIVE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Gestión de Préstamos",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Section: Assign Loan Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Asignar Préstamo a Empleado",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SafetyOrangePrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    var selectedTool by remember { mutableStateOf<ToolEntity?>(null) }
                    var selectedEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
                    var hoursText by remember { mutableStateOf("8") }
                    var notesText by remember { mutableStateOf("") }

                    // Tool Selector
                    ToolDropdownSelector(
                        tools = availableTools,
                        selectedTool = selectedTool,
                        onToolSelected = { selectedTool = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Employee Selector
                    EmployeeDropdownSelector(
                        employees = employees,
                        selectedEmployee = selectedEmployee,
                        onEmployeeSelected = { selectedEmployee = it },
                        onAddEmployeeClick = onOpenAddEmployee
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { hoursText = it },
                            label = { Text("Horas de uso") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafetyOrangePrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )

                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Notas / Bahía") },
                            modifier = Modifier.weight(2f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafetyOrangePrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val tool = selectedTool
                            val emp = selectedEmployee
                            val hrs = hoursText.toIntOrNull() ?: 8
                            if (tool != null && emp != null) {
                                onAuthorizeLoan(tool.id, emp.id, hrs, notesText)
                                selectedTool = null
                                selectedEmployee = null
                                notesText = ""
                            }
                        },
                        enabled = selectedTool != null && selectedEmployee != null,
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_authorize_loan")
                    ) {
                        Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AUTORIZAR PRÉSTAMO", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: Active Loans
        item {
            Text(
                text = "Herramientas en Uso (${activeLoans.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (activeLoans.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay préstamos activos.", color = SteelSecondary)
                    }
                }
            }
        } else {
            items(activeLoans) { loanItem ->
                ActiveLoanItemCard(
                    loanDetails = loanItem,
                    onQuickReturn = { onQuickReturn(loanItem.loan.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolDropdownSelector(
    tools: List<ToolEntity>,
    selectedTool: ToolEntity?,
    onToolSelected: (ToolEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedTool?.let { "${it.brand} - ${it.name} (${it.serialNumber})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Seleccionar Herramienta Disponible") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SafetyOrangePrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (tools.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No hay herramientas disponibles") },
                    onClick = { expanded = false }
                )
            } else {
                tools.forEach { tool ->
                    DropdownMenuItem(
                        text = { Text("${tool.brand} - ${tool.name} [${tool.serialNumber}]") },
                        onClick = {
                            onToolSelected(tool)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDropdownSelector(
    employees: List<EmployeeEntity>,
    selectedEmployee: EmployeeEntity?,
    onEmployeeSelected: (EmployeeEntity) -> Unit,
    onAddEmployeeClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedEmployee?.let { "${it.name} (${it.role})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Asignar a Empleado / Técnico") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SafetyOrangePrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            employees.forEach { emp ->
                DropdownMenuItem(
                    text = { Text("${emp.name} (${emp.role}) - ${emp.employeeCode}") },
                    onClick = {
                        onEmployeeSelected(emp)
                        expanded = false
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("+ Registrar Nuevo Empleado", color = SafetyOrangePrimary, fontWeight = FontWeight.Bold) },
                onClick = {
                    expanded = false
                    onAddEmployeeClick()
                }
            )
        }
    }
}

// -----------------------------------------------------------------------------
// EMPLOYEES / PROFILE SCREEN
// -----------------------------------------------------------------------------
@Composable
fun EmployeesScreen(
    employees: List<EmployeeEntity>,
    loans: List<LoanWithDetails>,
    onAddEmployeeClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Personal y Técnicos",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Button(
                    onClick = onAddEmployeeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_add_employee")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo")
                }
            }
        }

        items(employees) { emp ->
            val empActiveLoans = loans.filter { it.employee.id == emp.id && it.loan.status == LoanStatus.ACTIVE }

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerHighest),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Badge, contentDescription = null, tint = SafetyOrangePrimary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = emp.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${emp.role} • ${emp.employeeCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelSecondary
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (empActiveLoans.isNotEmpty()) SafetyOrangeContainer else SurfaceContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${empActiveLoans.size} Prestadas",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    if (empActiveLoans.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Herramientas asignadas actualmente:",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelSecondary
                        )
                        empActiveLoans.forEach { l ->
                            Text(
                                text = "• ${l.tool.brand} ${l.tool.name} (${l.tool.serialNumber})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// DIALOGS
// -----------------------------------------------------------------------------
@Composable
fun AddToolDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, brand: String, category: String, serialNumber: String, description: String, location: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Eléctricas") }
    var serialNumber by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Estante A1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Registrar Nueva Herramienta", fontWeight = FontWeight.Bold, color = SafetyOrangePrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la Herramienta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_tool_input_name")
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Marca (ej: Milwaukee, DeWalt, Makita)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_tool_input_brand")
                )
                OutlinedTextField(
                    value = serialNumber,
                    onValueChange = { serialNumber = it },
                    label = { Text("Número de Serie / Código BAR") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { serialNumber = "SN-" + (1000..9999).random() }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear", tint = SafetyOrangePrimary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("add_tool_input_serial")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoría (Eléctricas, Manuales, Diagnóstico)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Ubicación en Taller") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción / Especificaciones") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, brand, category, serialNumber, description, location) },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer),
                modifier = Modifier.testTag("add_tool_save_btn")
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SteelSecondary)
            }
        },
        containerColor = SurfaceContainerHigh
    )
}

@Composable
fun AddLoanDialog(
    availableTools: List<ToolEntity>,
    employees: List<EmployeeEntity>,
    onDismiss: () -> Unit,
    onConfirm: (toolId: Long, employeeId: Long, durationHours: Int, notes: String) -> Unit
) {
    var selectedTool by remember { mutableStateOf<ToolEntity?>(availableTools.firstOrNull()) }
    var selectedEmployee by remember { mutableStateOf<EmployeeEntity?>(employees.firstOrNull()) }
    var durationHours by remember { mutableStateOf("8") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Préstamo de Herramienta", fontWeight = FontWeight.Bold, color = SafetyOrangePrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolDropdownSelector(
                    tools = availableTools,
                    selectedTool = selectedTool,
                    onToolSelected = { selectedTool = it }
                )
                EmployeeDropdownSelector(
                    employees = employees,
                    selectedEmployee = selectedEmployee,
                    onEmployeeSelected = { selectedEmployee = it },
                    onAddEmployeeClick = {}
                )
                OutlinedTextField(
                    value = durationHours,
                    onValueChange = { durationHours = it },
                    label = { Text("Duración estimada (Horas)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas / Motivo del préstamo") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tool = selectedTool
                    val emp = selectedEmployee
                    if (tool != null && emp != null) {
                        onConfirm(tool.id, emp.id, durationHours.toIntOrNull() ?: 8, notes)
                    }
                },
                enabled = selectedTool != null && selectedEmployee != null,
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer)
            ) {
                Text("Autorizar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SteelSecondary)
            }
        },
        containerColor = SurfaceContainerHigh
    )
}

@Composable
fun AddEmployeeDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, role: String, code: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Mecánico General") }
    var code by remember { mutableStateOf("EMP-${(100..999).random()}") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Técnico / Empleado", fontWeight = FontWeight.Bold, color = SafetyOrangePrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Puesto / Especialidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Código de Empleado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Teléfono de Contacto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, role, code, phone) },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer)
            ) {
                Text("Registrar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SteelSecondary)
            }
        },
        containerColor = SurfaceContainerHigh
    )
}

@Composable
fun ToolDetailDialog(
    tool: ToolEntity,
    activeLoan: LoanWithDetails?,
    onDismiss: () -> Unit,
    onLoanClick: () -> Unit,
    onReturnClick: (Long) -> Unit,
    onSetStatus: (ToolStatus) -> Unit,
    onDeleteTool: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = tool.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = SteelSecondary)
                Text(text = tool.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Estado actual:", style = MaterialTheme.typography.bodyMedium, color = SteelSecondary)
                    StatusBadge(status = tool.status)
                }

                Text(text = tool.description, style = MaterialTheme.typography.bodyMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "N/S: ${tool.serialNumber}", fontFamily = FontFamily.Monospace, color = SafetyOrangePrimary)
                    Text(text = "Ubicación: ${tool.location}", color = SteelSecondary)
                }

                activeLoan?.let { loan ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceContainer)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = "Préstamo Activo:", fontWeight = FontWeight.Bold, color = SafetyOrangePrimary)
                            Text(text = "Empleado: ${loan.employee.name} (${loan.employee.employeeCode})")
                            val df = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
                            Text(text = "Prestado: ${df.format(Date(loan.loan.loanDate))}", style = MaterialTheme.typography.bodySmall, color = SteelSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Actions
                Text(text = "Cambiar Estado:", style = MaterialTheme.typography.labelSmall, color = SteelSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSetStatus(ToolStatus.AVAILABLE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Disponible", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { onSetStatus(ToolStatus.MAINTENANCE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mantenimiento", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (activeLoan != null) {
                Button(
                    onClick = { onReturnClick(activeLoan.loan.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer)
                ) {
                    Icon(Icons.Default.KeyboardReturn, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Devolver a Inventario")
                }
            } else if (tool.status == ToolStatus.AVAILABLE) {
                Button(
                    onClick = onLoanClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrangeContainer)
                ) {
                    Icon(Icons.Default.Outbound, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prestar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDeleteTool) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = StatusLoaned)
                Spacer(modifier = Modifier.width(2.dp))
                Text("Eliminar", color = StatusLoaned)
            }
        },
        containerColor = SurfaceContainerHigh
    )
}
