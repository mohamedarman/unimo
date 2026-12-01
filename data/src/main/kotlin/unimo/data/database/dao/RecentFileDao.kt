package unimo.data.database.dao

import unimo.data.database.entities.RecentFileEntity
import unimo.domain.LocalAccountId
import java.time.Instant

// RecentFile DAO - recently accessed file references
interface RecentFileDao {

    // Get recent files for an account
    fun getByAccount(accountId: Long, limit: Int): List<RecentFileEntity>

    // Add a recently accessed file reference
    fun add(ref: FileRef, accountId: Long, fetchedAt: Instant): Int

    // Remove a specific recent entry
    fun remove(ref: FileRef, accountId: Long): Int

    // Clear all recent files for an account
    fun clearByAccount(accountId: Long): Int

    // Clear all recent files across all accounts
    fun clearAll(): Int

    // Get most recent across all accounts
    fun getRecentGlobal(limit: Int): List<RecentFileEntity>

    // Update access time for a file reference
    fun touch(ref: FileRef, accountId: Long, fetchedAt: Instant): Int
}