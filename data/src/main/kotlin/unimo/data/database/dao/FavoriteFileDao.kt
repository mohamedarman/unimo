package unimo.data.database.dao

import unimo.data.database.entities.FavoriteFileEntity
import unimo.domain.FileRef
import unimo.domain.LocalAccountId

// FavoriteFile DAO - starred files per account
interface FavoriteFileDao {

    // Get starred files for an account
    fun getByAccount(accountId: Long): List<FavoriteFileEntity>

    // Toggle star status for a file
    fun toggleStar(ref: FileRef, accountId: Long, starred: Boolean): Int

    // Check if a file is starred
    fun isStarred(ref: FileRef, accountId: Long): Boolean

    // Remove a specific favorite
    fun remove(ref: FileRef, accountId: Long): Int

    // Clear all favorites for an account
    fun clearByAccount(accountId: Long): Int

    // Get total count of starred files for an account
    fun countByAccount(accountId: Long): Long
}