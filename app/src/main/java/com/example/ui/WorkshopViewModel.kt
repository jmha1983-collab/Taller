package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.EmployeeEntity
import com.example.data.LoanStatus
import com.example.data.LoanWithDetails
import com.example.data.ToolEntity
import com.example.data.ToolStatus
import com.example.data.WorkshopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavigationTab {
    DASHBOARD,   // Vista General
    INVENTORY,   // Inventario
    LOANS,       // Préstamos
    EMPLOYEES    // Empleados / Perfil
}

data class InventoryUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Todas",
    val selectedStatus: String = "Todas",
    val selectedTab: NavigationTab = NavigationTab.DASHBOARD,
    val showAddToolDialog: Boolean = false,
    val showAddLoanDialog: Boolean = false,
    val showAddEmployeeDialog: Boolean = false,
    val selectedToolForDetail: ToolEntity? = null,
    val userMessage: String? = null
)

class WorkshopViewModel(private val repository: WorkshopRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState

    val allTools: StateFlow<List<ToolEntity>> = repository.allTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableTools: StateFlow<List<ToolEntity>> = repository.availableTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEmployees: StateFlow<List<EmployeeEntity>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLoansWithDetails: StateFlow<List<LoanWithDetails>> = repository.allLoansWithDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTools: StateFlow<List<ToolEntity>> = combine(
        repository.allTools,
        _uiState
    ) { tools, state ->
        tools.filter { tool ->
            val matchesSearch = state.searchQuery.isEmpty() ||
                    tool.name.contains(state.searchQuery, ignoreCase = true) ||
                    tool.brand.contains(state.searchQuery, ignoreCase = true) ||
                    tool.serialNumber.contains(state.searchQuery, ignoreCase = true)

            val matchesCategory = state.selectedCategory == "Todas" ||
                    tool.category.equals(state.selectedCategory, ignoreCase = true)

            val matchesStatus = when (state.selectedStatus) {
                "Disponibles" -> tool.status == ToolStatus.AVAILABLE
                "Prestadas" -> tool.status == ToolStatus.LOANED
                "Mantenimiento" -> tool.status == ToolStatus.MAINTENANCE
                else -> true
            }

            matchesSearch && matchesCategory && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setTab(tab: NavigationTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setSelectedCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun setSelectedStatus(status: String) {
        _uiState.value = _uiState.value.copy(selectedStatus = status)
    }

    fun openAddToolDialog() {
        _uiState.value = _uiState.value.copy(showAddToolDialog = true)
    }

    fun closeAddToolDialog() {
        _uiState.value = _uiState.value.copy(showAddToolDialog = false)
    }

    fun openAddLoanDialog() {
        _uiState.value = _uiState.value.copy(showAddLoanDialog = true)
    }

    fun closeAddLoanDialog() {
        _uiState.value = _uiState.value.copy(showAddLoanDialog = false)
    }

    fun openAddEmployeeDialog() {
        _uiState.value = _uiState.value.copy(showAddEmployeeDialog = true)
    }

    fun closeAddEmployeeDialog() {
        _uiState.value = _uiState.value.copy(showAddEmployeeDialog = false)
    }

    fun selectToolForDetail(tool: ToolEntity?) {
        _uiState.value = _uiState.value.copy(selectedToolForDetail = tool)
    }

    fun clearUserMessage() {
        _uiState.value = _uiState.value.copy(userMessage = null)
    }

    fun addTool(name: String, brand: String, category: String, serialNumber: String, description: String, location: String) {
        if (name.isBlank() || serialNumber.isBlank()) {
            _uiState.value = _uiState.value.copy(userMessage = "Por favor ingrese nombre y número de serie")
            return
        }

        viewModelScope.launch {
            val tool = ToolEntity(
                name = name.trim(),
                brand = if (brand.isBlank()) "Genérica" else brand.trim(),
                category = if (category.isBlank()) "Manuales" else category.trim(),
                serialNumber = serialNumber.trim().uppercase(),
                description = description.trim(),
                location = if (location.isBlank()) "Estante General" else location.trim(),
                status = ToolStatus.AVAILABLE
            )
            repository.insertTool(tool)
            _uiState.value = _uiState.value.copy(
                showAddToolDialog = false,
                userMessage = "Herramienta registrada exitosamente"
            )
        }
    }

    fun addEmployee(name: String, role: String, code: String, phone: String) {
        if (name.isBlank() || code.isBlank()) {
            _uiState.value = _uiState.value.copy(userMessage = "Por favor ingrese nombre y código de empleado")
            return
        }

        viewModelScope.launch {
            val emp = EmployeeEntity(
                name = name.trim(),
                role = if (role.isBlank()) "Mecánico" else role.trim(),
                employeeCode = code.trim().uppercase(),
                phone = phone.trim()
            )
            repository.insertEmployee(emp)
            _uiState.value = _uiState.value.copy(
                showAddEmployeeDialog = false,
                userMessage = "Empleado registrado con éxito"
            )
        }
    }

    fun createLoan(toolId: Long, employeeId: Long, durationHours: Int, notes: String) {
        viewModelScope.launch {
            val expectedReturn = System.currentTimeMillis() + (durationHours * 3600000L)
            val success = repository.createLoan(toolId, employeeId, expectedReturn, notes)
            if (success) {
                _uiState.value = _uiState.value.copy(
                    showAddLoanDialog = false,
                    selectedToolForDetail = null,
                    userMessage = "Préstamo autorizado con éxito"
                )
            } else {
                _uiState.value = _uiState.value.copy(userMessage = "No se pudo realizar el préstamo. Verifica disponibilidad.")
            }
        }
    }

    fun returnLoan(loanId: Long) {
        viewModelScope.launch {
            val success = repository.returnLoan(loanId)
            if (success) {
                _uiState.value = _uiState.value.copy(userMessage = "Herramienta devuelta al inventario")
            }
        }
    }

    fun setToolStatus(toolId: Long, newStatus: ToolStatus) {
        viewModelScope.launch {
            repository.updateToolStatus(toolId, newStatus)
            _uiState.value = _uiState.value.copy(
                selectedToolForDetail = null,
                userMessage = "Estado de herramienta actualizado"
            )
        }
    }

    fun deleteTool(tool: ToolEntity) {
        viewModelScope.launch {
            repository.deleteTool(tool)
            _uiState.value = _uiState.value.copy(
                selectedToolForDetail = null,
                userMessage = "Herramienta eliminada"
            )
        }
    }
}

class WorkshopViewModelFactory(private val repository: WorkshopRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkshopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkshopViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
