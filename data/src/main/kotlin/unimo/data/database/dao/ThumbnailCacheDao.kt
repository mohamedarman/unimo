package unimo.data.database.dao

import unimo.data.database.entities.ThumbnailCacheEntity
import unimo.domain.FileRef
import java.time.Instant

// ThumbnailCache DAO - bounded, evictable thumbnail metadata cache (CA-6, CA-8)
// Never stores file content, only metadata and file references
interface ThumbnailCacheDao {

    // Get thumbnail metadata for a file
    fun getByFileRef(ref: FileRef): ThumbnailCacheEntity?

    // Get thumbnails for an account
    fun getByAccount(accountId: Long): List<ThumbnailCacheEntity>

    // Insert or update thumbnail metadata
    fun insertOrUpdate(entity: ThumbnailCacheEntity): Int

    // Evict thumbnails older than a timestamp
    fun evictOlderThan(cutoff: Instant): Int

    // Clear all thumbnails for an account (on disconnect)
    fun clearByAccount(accountId: Long): Int

    // Clear all thumbnails
    fun clearAll(): Int

    // Count thumbnails for an account
    fun countByAccount(accountId: Long): Long
}