package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkshopRepository(
    private val toolDao: ToolDao,
    private val employeeDao: EmployeeDao,
    private val loanDao: LoanDao
) {
    val allTools: Flow<List<ToolEntity>> = toolDao.getAllTools()
    val availableTools: Flow<List<ToolEntity>> = toolDao.getAvailableTools()
    val allEmployees: Flow<List<EmployeeEntity>> = employeeDao.getAllEmployees()

    val allLoansWithDetails: Flow<List<LoanWithDetails>> =
        loanDao.getAllLoansWithDetailsRaw().map { rawList ->
            rawList.map { it.toLoanWithDetails() }
        }

    suspend fun insertTool(tool: ToolEntity): Long = toolDao.insertTool(tool)
    suspend fun updateTool(tool: ToolEntity) = toolDao.updateTool(tool)
    suspend fun deleteTool(tool: ToolEntity) = toolDao.deleteTool(tool)

    suspend fun insertEmployee(employee: EmployeeEntity): Long = employeeDao.insertEmployee(employee)

    suspend fun createLoan(toolId: Long, employeeId: Long, expectedReturnTimeMillis: Long, notes: String): Boolean {
        val tool = toolDao.getToolById(toolId) ?: return false
        if (tool.status != ToolStatus.AVAILABLE) return false

        // 1. Create loan record
        val loan = LoanEntity(
            toolId = toolId,
            employeeId = employeeId,
            loanDate = System.currentTimeMillis(),
            expectedReturnDate = expectedReturnTimeMillis,
            status = LoanStatus.ACTIVE,
            notes = notes
        )
        loanDao.insertLoan(loan)

        // 2. Mark tool as LOANED
        toolDao.updateTool(tool.copy(status = ToolStatus.LOANED))
        return true
    }

    suspend fun returnLoan(loanId: Long): Boolean {
        val loan = loanDao.getLoanById(loanId) ?: return false
        if (loan.status != LoanStatus.ACTIVE) return false

        // 1. Update loan record as RETURNED
        loanDao.updateLoan(
            loan.copy(
                returnDate = System.currentTimeMillis(),
                status = LoanStatus.RETURNED
            )
        )

        // 2. Mark tool as AVAILABLE
        val tool = toolDao.getToolById(loan.toolId)
        if (tool != null) {
            toolDao.updateTool(tool.copy(status = ToolStatus.AVAILABLE))
        }
        return true
    }

    suspend fun updateToolStatus(toolId: Long, newStatus: ToolStatus): Boolean {
        val tool = toolDao.getToolById(toolId) ?: return false
        toolDao.updateTool(tool.copy(status = newStatus))
        return true
    }
}
