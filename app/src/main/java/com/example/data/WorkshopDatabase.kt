package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ToolEntity::class, EmployeeEntity::class, LoanEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WorkshopDatabase : RoomDatabase() {
    abstract fun toolDao(): ToolDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun loanDao(): LoanDao

    companion object {
        @Volatile
        private var INSTANCE: WorkshopDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): WorkshopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WorkshopDatabase::class.java,
                    "workshop_database"
                )
                    .addCallback(WorkshopDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class WorkshopDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.toolDao(), database.employeeDao(), database.loanDao())
                }
            }
        }

        suspend fun populateDatabase(toolDao: ToolDao, employeeDao: EmployeeDao, loanDao: LoanDao) {
            // Seed Employees
            val emp1Id = employeeDao.insertEmployee(
                EmployeeEntity(
                    employeeCode = "EMP-101",
                    name = "Juan Pérez",
                    role = "Técnico Senior",
                    department = "Bahía 1 - Motor",
                    phone = "555-0192"
                )
            )
            val emp2Id = employeeDao.insertEmployee(
                EmployeeEntity(
                    employeeCode = "EMP-102",
                    name = "Marcos Davis",
                    role = "Mecánico General",
                    department = "Bahía 3 - Suspensión",
                    phone = "555-0184"
                )
            )
            val emp3Id = employeeDao.insertEmployee(
                EmployeeEntity(
                    employeeCode = "EMP-103",
                    name = "Alex Johnson",
                    role = "Especialista Eléctrico",
                    department = "Bahía 2 - Diagnóstico",
                    phone = "555-0177"
                )
            )
            val emp4Id = employeeDao.insertEmployee(
                EmployeeEntity(
                    employeeCode = "EMP-104",
                    name = "Roberto Chen",
                    role = "Mecánico Junior",
                    department = "Mantenimiento Rápido",
                    phone = "555-0163"
                )
            )

            // Seed Tools
            val tool1Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-1042",
                    name = "M18 FUEL Impact Wrench 1/2\"",
                    brand = "Milwaukee",
                    category = "Eléctricas",
                    description = "Llave de impacto de alto torque 1/2 pulgada con anillo de fricción.",
                    status = ToolStatus.AVAILABLE,
                    location = "Estante A1"
                )
            )
            val tool2Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-0891",
                    name = "20V MAX XR Hammer Drill",
                    brand = "DeWalt",
                    category = "Eléctricas",
                    description = "Taladro percutor inalámbrico con batería de 5.0Ah.",
                    status = ToolStatus.LOANED,
                    location = "Estante A2"
                )
            )
            val tool3Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-1102",
                    name = "Amoladora Angular 4-1/2\"",
                    brand = "Makita",
                    category = "Eléctricas",
                    description = "Esmeriladora angular de 7.5 AMP con cable reforzado.",
                    status = ToolStatus.AVAILABLE,
                    location = "Estante B1"
                )
            )
            val tool4Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-0551",
                    name = "Escáner Térmico Diagnóstico",
                    brand = "Snap-On",
                    category = "Diagnóstico",
                    description = "Cámara de visión térmica para inspección de circuitos y fugas.",
                    status = ToolStatus.MAINTENANCE,
                    location = "Mesa de Calibración"
                )
            )
            val tool5Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-2030",
                    name = "Torquímetro Digital 1/2\"",
                    brand = "Snap-On",
                    category = "Manuales",
                    description = "Torquímetro de precisión 12.5–250 ft-lb con alarma audible.",
                    status = ToolStatus.LOANED,
                    location = "Armario de Precisión"
                )
            )
            val tool6Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-3011",
                    name = "Multímetro Automotriz Fluke 87V",
                    brand = "Fluke",
                    category = "Diagnóstico",
                    description = "Multímetro industrial con lecturas de frecuencia y temperatura.",
                    status = ToolStatus.AVAILABLE,
                    location = "Estante C2"
                )
            )
            val tool7Id = toolDao.insertTool(
                ToolEntity(
                    serialNumber = "T-4099",
                    name = "Compresor de Resortes de Amortiguador",
                    brand = "OEM Tools",
                    category = "Especialidad",
                    description = "Prensa hidráulica de resortes de suspensión de alta presión.",
                    status = ToolStatus.AVAILABLE,
                    location = "Zona Suspensión"
                )
            )

            // Seed Active Loans
            val now = System.currentTimeMillis()
            loanDao.insertLoan(
                LoanEntity(
                    toolId = tool2Id,
                    employeeId = emp1Id,
                    loanDate = now - 7200000L, // 2h ago
                    expectedReturnDate = now + 14400000L, // 4h left
                    status = LoanStatus.ACTIVE,
                    notes = "Préstamo para reparación de motor en Bahía 1"
                )
            )
            loanDao.insertLoan(
                LoanEntity(
                    toolId = tool5Id,
                    employeeId = emp3Id,
                    loanDate = now - 18000000L, // 5h ago
                    expectedReturnDate = now - 3600000L, // Overdue by 1h
                    status = LoanStatus.ACTIVE,
                    notes = "Ajuste de culata en camioneta Ford"
                )
            )
        }
    }
}
