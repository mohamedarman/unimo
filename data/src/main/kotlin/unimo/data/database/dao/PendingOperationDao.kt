package unimo.data.database.dao

import unimo.data.database.entities.PendingOperationEntity
import unimo.domain.AppError
import unimo.domain.OperationType
import java.time.Instant

// PendingOperation DAO - per-account operation tracking
// Every operation is account-scoped (I-4)
// operation and state are strings, not enum ordinals (D-1.14)
interface PendingOperationDao {

    // Get pending operations for an account
    fun getByAccount(accountId: Long): List<PendingOperationEntity>

    // Get a specific operation
    fun getById(operationId: String): PendingOperationEntity?

    // Get uncertain operations that need reconciliation
    fun getUncertainByAccount(accountId: Long): List<PendingOperationEntity>

    // Get in-progress operations
    fun getInProgressByAccount(accountId: Long): List<PendingOperationEntity>

    // Insert or replace an operation
    fun insertOrReplace(entity: PendingOperationEntity): Int

    // Update operation status and progress
    fun updateStatus(
        operationId: String,
        status: String,
        progress: Int,
        errorCode: String?,
        errorMessage: String?
    ): Int

    // Mark operation as certain (provider confirmed)
    fun markCertain(operationId: String): Int

    // Cancel an operation
    fun cancel(operationId: String): Int

    // Delete completed/old operations
    fun cleanupOlderThan(cutoff: Instant): Int

    // Count operations by type for an account
    fun countByType(accountId: Long, operationType: String): Long
}