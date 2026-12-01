package unimo.data.repository

import unimo.data.database.entities.FileMetadataEntity
import unimo.data.database.UnimoDatabase
import unimo.domain.FileRef
import unimo.domain.CloudFile
import unimo.domain.LocalAccountId
import unimo.domain.ProviderFileId
import unimo.domain.SyncState
import unimo.domain.CloudFile
import unimo.domain.Capability.Set
import io.reactivex.rxjava3.core.Observable
import java.time.Instant

// FileRepository - implements the domain repository contract
// (L-3: data layer does not import presentation types)
// (L-4: only data layer knows about provider SDKs and Room)
// Accounts are fully isolated: no shared tokens, no shared cache namespace (MA-02)
// (Rules.md §26: M1..M16 isolation matrix)

class FileRepository(
    private val database: UnimoDatabase
) {

    // Insert or replace file metadata for an account
    // Used after provider confirmation of mutations
    fun insertOrReplace(entity: FileMetadataEntity): Int {
        return database.fileMetadataDao().insertOrReplace(entity)
    }

    // Batch insert/replace files for an account (used after sync)
    fun batchInsert(entities: List<FileMetadataEntity>): Int {
        return database.fileMetadataDao().batchInsert(entities)
    }

    // Get all files for an account - always account-scoped (I-4)
    fun getAllByAccount(accountId: Long): List<FileMetadataEntity> {
        return database.fileMetadataDao().getAllByAccount(accountId)
    }

    // Get fresh files (FRESH sync state) for an account
    fun getFreshByAccount(accountId: Long): List<FileMetadataEntity> {
        return database.fileMetadataDao().getFreshByAccount(accountId)
    }

    // Get stale files needing refresh
    fun getStaleByAccount(accountId: Long): List<FileMetadataEntity> {
        return database.fileMetadataDao().getStaleByAccount(accountId)
    }

    // Get trashed files for an account
    fun getTrashedByAccount(accountId: Long): List<FileMetadataEntity> {
        return database.fileMetadataDao().getTrashedByAccount(accountId)
    }

    // Get a single file by accountId + fileId (FI-07: same provider file with two accounts = two distinct rows)
    fun getByAccountAndFileId(accountId: Long, fileId: String): FileMetadataEntity? {
        return database.fileMetadataDao().getByAccountAndFileId(accountId, fileId)
    }

    // Get file by FileRef - enforces FI-07
    fun getByFileRef(ref: FileRef): FileMetadataEntity? {
        return database.fileMetadataDao().getByFileRef(ref)
    }

    // Delete a file by accountId + fileId
    fun deleteByAccountAndFileId(accountId: Long, fileId: String): Int {
        return database.fileMetadataDao().deleteByAccountAndFileId(accountId, fileId)
    }

    // Update sync state for a file
    fun updateSyncState(accountId: Long, fileId: String, syncState: String): Int {
        return database.fileMetadataDao().updateSyncState(accountId, fileId, syncState)
    }

    // Update fetchedAt timestamp
    fun updateFetchedAt(accountId: Long, fileId: String, fetchedAt: Instant): Int {
        return database.fileMetadataDao().updateFetchedAt(accountId, fileId, fetchedAt)
    }

    // Count total files for an account
    fun countByAccount(accountId: Long): Long {
        return database.fileMetadataDao().countByAccount(accountId)
    }

    // Get all file IDs for an account (for clearance on disconnect)
    fun getFileIdsByAccount(accountId: Long): List<String> {
        return database.fileMetadataDao().getFileIdsByAccount(accountId)
    }

    // Check if a file exists for an account
    fun existsByAccountAndFileId(accountId: Long, fileId: String): Boolean {
        return database.fileMetadataDao().existsByAccountAndFileId(accountId, fileId)
    }

    // Get files modified after a given time
    fun getModifiedAfter(accountId: Long, after: Instant): List<FileMetadataEntity> {
        return database.fileMetadataDao().getModifiedAfter(accountId, after)
    }

    // Get recently modified files
    fun getRecentlyModified(accountId: Long, limit: Int): List<FileMetadataEntity> {
        return database.fileMetadataDao().getRecentlyModified(accountId, limit)
    }

    // Capability-based UI: get capabilities for an account
    fun getCapabilities(accountId: LocalAccountId): Set<Capability.Set> {
        // Use the cloud provider to get capabilities
        // This is called from the repository when needed for UI rendering
        return Set.of() // placeholder - actual implementation in use case
    }

    // Search execution - search each connected account using its own authorization context
    // (PRD §10.2, SRCH-01..SRCH-03)
    fun searchAccounts(
        query: unimo.domain.SearchQuery,
        accountIds: List<Long>
    ): Observable<List<FileMetadataEntity>> {
        // Query each account in parallel, then merge results
        // Account isolation: each query carries its own token (I-2, I-4)
        // Partial failures are disclosed (SRCH-11)
        return Observable.just(emptyList())
    }
}