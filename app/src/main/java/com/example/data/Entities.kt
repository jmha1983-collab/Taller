package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ToolStatus {
    AVAILABLE,
    LOANED,
    MAINTENANCE
}

enum class LoanStatus {
    ACTIVE,
    RETURNED,
    OVERDUE
}

@Entity(tableName = "tools")
data class ToolEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serialNumber: String,
    val name: String,
    val brand: String,
    val category: String, // e.g. "Eléctricas", "Manuales", "Diagnóstico", "Neumáticas", "Especialidad"
    val description: String,
    val status: ToolStatus = ToolStatus.AVAILABLE,
    val location: String = "Estante A1",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val name: String,
    val role: String, // e.g. "Técnico Senior", "Mecánico General", "Diagnosticador", "Especialista Frenos"
    val department: String = "Taller Principal",
    val phone: String = ""
)

@Entity(
    tableName = "loans",
    foreignKeys = [
        ForeignKey(
            entity = ToolEntity::class,
            parentColumns = ["id"],
            childColumns = ["toolId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("toolId"), Index("employeeId")]
)
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val toolId: Long,
    val employeeId: Long,
    val loanDate: Long = System.currentTimeMillis(),
    val expectedReturnDate: Long = System.currentTimeMillis() + 28800000L, // +8 hours
    val returnDate: Long? = null,
    val status: LoanStatus = LoanStatus.ACTIVE,
    val notes: String = ""
)

data class LoanWithDetails(
    val loan: LoanEntity,
    val tool: ToolEntity,
    val employee: EmployeeEntity
)
