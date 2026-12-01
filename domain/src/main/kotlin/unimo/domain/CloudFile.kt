package unimo.domain

import unimo.domain.capabilities.Capability
import java.time.Instant

// Domain model for a cached file metadata record.
// (DR-01, FI-02, §14.2, §15.1)
// This is NOT user file content - it is advisory metadata.
// (CA-1, Rules.md §8)
// Never sent to provider; only domain fields.

data class CloudFile(
    val fileRef: FileRef,
    val name: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val parentFileId: ProviderFileId?,
    val isFolder: Boolean,
    val createdTime: Instant?,
    val modifiedTime: Instant,
    val webViewLink: String?,           // for Docs/Sheets/Slides external open
    val thumbnailLink: String?,         // ephemeral, never durable URL (CA-5)
    val capabilities: Set<Capability>,
    val trashed: Boolean,
    val ownedByMe: Boolean?,
    val shared: Boolean?,
    val starred: Boolean?,
    val syncState: SyncState,
    val fetchedAt: Instant
) {

    fun isTransient(): Boolean = syncState == SyncState.REMOVED || syncState == SyncState.UNREACHABLE

    fun isStale(thresholdMs: Long): Boolean {
        val age = Instant.now().toEpochMilli() - fetchedAt.toEpochMilli()
        return age > thresholdMs
    }
}

// Sync state for cached metadata (CA-1, DR-01)
enum class SyncState {
    FRESH,        // recently fetched, within TTL
    STALE,        // past TTL, still valid
    REFRESHING,   // in-flight refresh
    UNREACHABLE,  // cannot be reached
    REMOVED       // provider reports no longer exists (FI-04)
}