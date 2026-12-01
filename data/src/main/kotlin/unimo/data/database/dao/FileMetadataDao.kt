package unimo.data.database.dao

import unimo.data.database.entities.FileMetadataEntity
import unimo.domain.FileRef
import unimo.domain.CloudFile
import unimo.domain.LocalAccountId
import unimo.domain.ProviderFileId
import unimo.domain.SyncState
import unimo.domain.Capability
import java.time.Instant

// FileMetadata DAO - account isolation critical (I-4, I-6)
// Every query is account-scoped. UNIQUE(accountId, fileId) enforces FI-07.
// (Rules.md §26: M1..M16 isolation matrix)
interface FileMetadataDao {

    // Get all files for an account (paginated in repository)
    fun getAllByAccount(accountId: Long): List<FileMetadataEntity>

    // Get a single file by accountId + fileId (opaque)
    fun getByAccountAndFileId(accountId: Long, fileId: String): FileMetadataEntity?

    // Get file by FileRef - enforces FI-07: same provider file with two accounts = two distinct rows
    fun getByFileRef(ref: FileRef): FileMetadataEntity?

    // Get files with FRESH sync state only
    fun getFreshByAccount(accountId: Long): List<FileMetadataEntity>

    // Get files needing refresh (STALE or UNREACHABLE)
    fun getStaleByAccount(accountId: Long): List<FileMetadataEntity>

    // Get trashed files for an account
    fun getTrashedByAccount(accountId: Long): List<FileMetadataEntity>

    // Insert or replace a file metadata row
    fun insertOrReplace(entity: FileMetadataEntity): Int

    // Batch insert/replace files for an account (used after sync)
    fun batchInsert(entities: List<FileMetadataEntity>): Int

    // Delete a file by accountId + fileId
    fun deleteByAccountAndFileId(accountId: Long, fileId: String): Int

    // Update sync state for a file
    fun updateSyncState(accountId: Long, fileId: String, syncState: String): Int

    // Update fetchedAt timestamp
    fun updateFetchedAt(accountId: Long, fileId: String, fetchedAt: Instant): Int

    // Count total files for an account
    fun countByAccount(accountId: Long): Long

    // Get all file IDs for an account (for clearance on disconnect)
    fun getFileIdsByAccount(accountId: Long): List<String>

    // Check if a file exists for an account
    fun existsByAccountAndFileId(accountId: Long, fileId: String): Boolean

    // Get files modified after a given time
    fun getModifiedAfter(accountId: Long, after: Instant): List<FileMetadataEntity>

    // Get recently modified files (last N)
    fun getRecentlyModified(accountId: Long, limit: Int): List<FileMetadataEntity>
}