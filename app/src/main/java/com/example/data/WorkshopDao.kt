package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ToolDao {
    @Query("SELECT * FROM tools ORDER BY name ASC")
    fun getAllTools(): Flow<List<ToolEntity>>

    @Query("SELECT * FROM tools WHERE status = 'AVAILABLE' ORDER BY name ASC")
    fun getAvailableTools(): Flow<List<ToolEntity>>

    @Query("SELECT * FROM tools WHERE id = :id")
    suspend fun getToolById(id: Long): ToolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTool(tool: ToolEntity): Long

    @Update
    suspend fun updateTool(tool: ToolEntity)

    @Delete
    suspend fun deleteTool(tool: ToolEntity)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Long): EmployeeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity): Long

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity)
}

@Dao
interface LoanDao {
    @Query("""
        SELECT loans.*, 
               tools.id AS tool_id, tools.serialNumber AS tool_serialNumber, tools.name AS tool_name, tools.brand AS tool_brand, tools.category AS tool_category, tools.description AS tool_description, tools.status AS tool_status, tools.location AS tool_location, tools.imageUrl AS tool_imageUrl, tools.createdAt AS tool_createdAt,
               employees.id AS emp_id, employees.employeeCode AS emp_employeeCode, employees.name AS emp_name, employees.role AS emp_role, employees.department AS emp_department, employees.phone AS emp_phone
        FROM loans
        INNER JOIN tools ON loans.toolId = tools.id
        INNER JOIN employees ON loans.employeeId = employees.id
        ORDER BY loans.loanDate DESC
    """)
    fun getAllLoansWithDetailsRaw(): Flow<List<RawLoanWithDetails>>

    @Query("SELECT * FROM loans WHERE status = 'ACTIVE' ORDER BY loanDate DESC")
    fun getActiveLoans(): Flow<List<LoanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoan(loan: LoanEntity): Long

    @Update
    suspend fun updateLoan(loan: LoanEntity)

    @Query("SELECT * FROM loans WHERE id = :id")
    suspend fun getLoanById(id: Long): LoanEntity?
}

data class RawLoanWithDetails(
    val id: Long,
    val toolId: Long,
    val employeeId: Long,
    val loanDate: Long,
    val expectedReturnDate: Long,
    val returnDate: Long?,
    val status: LoanStatus,
    val notes: String,

    val tool_id: Long,
    val tool_serialNumber: String,
    val tool_name: String,
    val tool_brand: String,
    val tool_category: String,
    val tool_description: String,
    val tool_status: ToolStatus,
    val tool_location: String,
    val tool_imageUrl: String,
    val tool_createdAt: Long,

    val emp_id: Long,
    val emp_employeeCode: String,
    val emp_name: String,
    val emp_role: String,
    val emp_department: String,
    val emp_phone: String
) {
    fun toLoanWithDetails(): LoanWithDetails {
        return LoanWithDetails(
            loan = LoanEntity(
                id = id,
                toolId = toolId,
                employeeId = employeeId,
                loanDate = loanDate,
                expectedReturnDate = expectedReturnDate,
                returnDate = returnDate,
                status = status,
                notes = notes
            ),
            tool = ToolEntity(
                id = tool_id,
                serialNumber = tool_serialNumber,
                name = tool_name,
                brand = tool_brand,
                category = tool_category,
                description = tool_description,
                status = tool_status,
                location = tool_location,
                imageUrl = tool_imageUrl,
                createdAt = tool_createdAt
            ),
            employee = EmployeeEntity(
                id = emp_id,
                employeeCode = emp_employeeCode,
                name = emp_name,
                role = emp_role,
                department = emp_department,
                phone = emp_phone
            )
        )
    }
}
