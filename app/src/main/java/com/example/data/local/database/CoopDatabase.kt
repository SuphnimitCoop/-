package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.CoopDao
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.StaffNotificationEntity
import com.example.data.local.entity.TransactionLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MemberEntity::class,
        LoanContractEntity::class,
        TransactionLogEntity::class,
        StaffNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CoopDatabase : RoomDatabase() {

    abstract fun coopDao(): CoopDao

    companion object {
        @Volatile
        private var INSTANCE: CoopDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): CoopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CoopDatabase::class.java,
                    "supphanimit_coop_db"
                )
                    .addCallback(CoopDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class CoopDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.coopDao())
                }
            }
        }

        suspend fun populateInitialData(dao: CoopDao) {
            // Initial Cooperative Members
            val initialMembers = listOf(
                MemberEntity(
                    memberCode = "MB-001",
                    fullName = "สมชาย มีทรัพย์ (Somchai)",
                    phone = "081-234-5678",
                    farmType = "EGG",
                    totalAnimals = 500,
                    mortalityCount = 12,
                    feedBagsUsed = 8,
                    cumulativeYield = 145.0, // Trays
                    groupAvgYield = 120.0,
                    supplyCost = 250.0,
                    excessSavings = 1250.0
                ),
                MemberEntity(
                    memberCode = "MB-002",
                    fullName = "สมศรี ใจดี (Somsri)",
                    phone = "089-876-5432",
                    farmType = "EGG",
                    totalAnimals = 400,
                    mortalityCount = 28, // High mortality risk! > 5%
                    feedBagsUsed = 6,
                    cumulativeYield = 95.0, // Below average
                    groupAvgYield = 120.0,
                    supplyCost = 300.0,
                    excessSavings = 0.0
                ),
                MemberEntity(
                    memberCode = "MB-003",
                    fullName = "บุญชู มั่นคง (Boonchu)",
                    phone = "086-555-1234",
                    farmType = "SWINE",
                    totalAnimals = 30,
                    mortalityCount = 1,
                    feedBagsUsed = 12,
                    cumulativeYield = 920.0, // kg
                    groupAvgYield = 850.0,
                    supplyCost = 500.0,
                    excessSavings = 3400.0
                ),
                MemberEntity(
                    memberCode = "MB-004",
                    fullName = "ประเสริฐ รุ่งเรือง (Prasert)",
                    phone = "082-999-8877",
                    farmType = "SWINE",
                    totalAnimals = 25,
                    mortalityCount = 3,
                    feedBagsUsed = 10,
                    cumulativeYield = 650.0, // Below break-even risk
                    groupAvgYield = 850.0,
                    supplyCost = 450.0,
                    excessSavings = 0.0
                )
            )
            dao.insertMembers(initialMembers)

            // Initial Loan Contracts
            val initialContracts = listOf(
                LoanContractEntity(
                    contractNo = "CN-2024-001",
                    memberCode = "MB-001",
                    contractDate = "2024-01-10",
                    overdueInterest = 120.0,
                    penaltyFee = 50.0,
                    currentInterest = 180.0,
                    principal = 12000.0,
                    status = "Active"
                ),
                LoanContractEntity(
                    contractNo = "CN-2024-015",
                    memberCode = "MB-001",
                    contractDate = "2024-06-20",
                    overdueInterest = 0.0,
                    penaltyFee = 0.0,
                    currentInterest = 90.0,
                    principal = 8000.0,
                    status = "Active"
                ),
                LoanContractEntity(
                    contractNo = "CN-2024-002",
                    memberCode = "MB-002",
                    contractDate = "2024-02-15",
                    overdueInterest = 350.0,
                    penaltyFee = 150.0,
                    currentInterest = 220.0,
                    principal = 15000.0,
                    status = "Active"
                ),
                LoanContractEntity(
                    contractNo = "CN-2024-008",
                    memberCode = "MB-003",
                    contractDate = "2024-03-01",
                    overdueInterest = 0.0,
                    penaltyFee = 0.0,
                    currentInterest = 310.0,
                    principal = 25000.0,
                    status = "Active"
                ),
                LoanContractEntity(
                    contractNo = "CN-2024-012",
                    memberCode = "MB-004",
                    contractDate = "2024-04-12",
                    overdueInterest = 420.0,
                    penaltyFee = 200.0,
                    currentInterest = 280.0,
                    principal = 18000.0,
                    status = "Active"
                )
            )
            dao.insertLoanContracts(initialContracts)

            // Initial Notifications
            val initialNotifications = listOf(
                StaffNotificationEntity(
                    memberCode = "MB-002",
                    memberName = "สมศรี ใจดี (Somsri)",
                    alertType = "HIGH_RISK",
                    message = "อัตราการตายของไก่ไข่สูงเกินเกณฑ์ (7.0%) และผลผลิตต่ำกว่าจุดคุ้มทุน ควรเข้าตรวจเยี่ยมฟาร์ม",
                    formattedDate = "2026-08-04 08:30"
                ),
                StaffNotificationEntity(
                    memberCode = "MB-004",
                    memberName = "ประเสริฐ รุ่งเรือง (Prasert)",
                    alertType = "BELOW_BREAKEVEN",
                    message = "ประมาณการรายได้สุกรขุนต่ำกว่าจุดคุ้มทุน (ต้นทุนอาหาร 5,430 บาท)",
                    formattedDate = "2026-08-05 09:15"
                ),
                StaffNotificationEntity(
                    memberCode = "MB-001",
                    memberName = "สมชาย มีทรัพย์ (Somchai)",
                    alertType = "HIGH_PERFORMER",
                    message = "สมาชิกจัดอยู่ในกลุ่ม High Performer (Tier 1) เกิดยอดเงินสะสมออมทรัพย์ 1,250 บาท",
                    formattedDate = "2026-08-05 14:00"
                )
            )
            dao.insertNotifications(initialNotifications)
        }
    }
}
