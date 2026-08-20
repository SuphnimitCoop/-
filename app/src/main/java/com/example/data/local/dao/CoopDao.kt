package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.LoanContractEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.StaffNotificationEntity
import com.example.data.local.entity.TransactionLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoopDao {

    // Members
    @Query("SELECT * FROM tb_members ORDER BY fullName ASC")
    fun getAllMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM tb_members WHERE memberCode = :memberCode LIMIT 1")
    suspend fun getMemberByCode(memberCode: String): MemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<MemberEntity>)

    @Update
    suspend fun updateMember(member: MemberEntity)

    // Loan Contracts
    @Query("SELECT * FROM tb_loan_contracts WHERE memberCode = :memberCode AND status = 'Active' ORDER BY contractDate ASC, contractNo ASC")
    suspend fun getActiveContractsForMember(memberCode: String): List<LoanContractEntity>

    @Query("SELECT * FROM tb_loan_contracts WHERE memberCode = :memberCode ORDER BY contractDate ASC")
    fun getContractsForMemberFlow(memberCode: String): Flow<List<LoanContractEntity>>

    @Query("SELECT * FROM tb_loan_contracts ORDER BY memberCode ASC, contractDate ASC")
    fun getAllContractsFlow(): Flow<List<LoanContractEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoanContracts(contracts: List<LoanContractEntity>)

    @Update
    suspend fun updateLoanContract(contract: LoanContractEntity)

    @Update
    suspend fun updateLoanContracts(contracts: List<LoanContractEntity>)

    // Transaction Logs (Audit Trail & Idempotency)
    @Query("SELECT * FROM tb_transaction_log ORDER BY timestamp DESC")
    fun getAllTransactionLogs(): Flow<List<TransactionLogEntity>>

    @Query("SELECT * FROM tb_transaction_log WHERE saleId = :saleId LIMIT 1")
    suspend fun getTransactionLogBySaleId(saleId: String): TransactionLogEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactionLog(log: TransactionLogEntity)

    // Staff Notifications
    @Query("SELECT * FROM tb_staff_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<StaffNotificationEntity>>

    @Query("SELECT COUNT(*) FROM tb_staff_notifications WHERE isRead = 0")
    fun getUnreadNotificationCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: StaffNotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<StaffNotificationEntity>)

    @Query("UPDATE tb_staff_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Long)

    @Query("UPDATE tb_staff_notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()
}
