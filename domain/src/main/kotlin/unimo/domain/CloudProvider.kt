package unimo.domain

import unimo.domain.FileRef
import unimo.domain.CloudFile
import unimo.domain.CloudAccountInfo
import unimo.domain.SyncState
import unimo.domain.AppError
import unimo.domain.Capability
import java.time.Instant

// The provider-independent contract (PC-1..PC-7).
// Lives in :domain so both app and data layer depend on it,
// and neither depends on a concrete provider (Architecture.md §6.1, Rules.md §5).
//
// PC-1: Every operation requires an explicit accountId. No overload without it.
// PC-2: Every returned CloudFile carries the accountId it came from.
// PC-3: Implementations MUST NOT cache across accounts.
// PC-4: Implementations MUST NOT automatically retry non-idempotent operations.
// PC-5: All failures MUST be mapped to AppError. Raw provider exceptions MUST NOT escape.
// PC-6: The provider returns only domain models. No provider types cross into the domain.
// PC-7: The UI renders available actions from capabilities(), never from a hardcoded list.

interface CloudProvider {

    // Account information from the connected Google Account
    suspend fun accountInfo(accountId: LocalAccountId): CloudAccountInfo

    // Storage usage from About resource
    suspend fun usage(accountId: LocalAccountId): StorageUsage

    // List files with pagination, scoped to account
    suspend fun listFiles(
        accountId: LocalAccountId,
        parent: FileRef?,
        pageToken: String?
    ): FilePage

    // Search files, scoped to account
    suspend fun searchFiles(
        accountId: LocalAccountId,
        query: SearchQuery
    ): FilePage

    // Upload file from device to Google Drive
    // Requires drive scope (restricted). Cannot be done with drive.file.
    suspend fun upload(
        accountId: LocalAccountId,
        source: ContentSource,
        parent: FileRef?,
        progress: ProgressSink
    ): TransferResult

    // Download file from Google Drive to device
    // Streams directly; never buffers whole file (FI-08, §11)
    suspend fun download(
        accountId: LocalAccountId,
        ref: FileRef,
        destination: TransferDestination,
        progress: ProgressSink
    ): TransferResult

    // Rename file - requires drive scope, mutating operation
    suspend fun rename(
        accountId: LocalAccountId,
        ref: FileRef,
        newName: String
    ): CloudFile

    // Move file - requires drive scope, same-account only in MVP (N-05, MA-04)
    suspend fun move(
        accountId: LocalAccountId,
        ref: FileRef,
        newParent: FileRef
    ): CloudFile

    // Trash file - requires drive scope, mutating operation
    suspend fun trash(
        accountId: LocalAccountId,
        ref: FileRef
    )

    // Create folder - requires drive scope, mutating operation
    suspend fun createFolder(
        accountId: LocalAccountId,
        parent: FileRef?,
        name: String
    ): CloudFile

    // Revoke access for an account
    suspend fun revokeAccess(accountId: LocalAccountId)

    // Provider capabilities - determines which UI actions are available
    // (PC-7: UI renders from capabilities(), never hardcoded)
    suspend fun capabilities(accountId: LocalAccountId): Capability.Set

    // Non-idempotent operations must NOT be retried automatically (RT-1, RT-2)
    // Upload, rename, move, trash, createFolder are explicitly NOT retryable automatically
}

// File page with pagination support
data class FilePage(
    val files: List<CloudFile>,
    val nextPageToken: String?,
    val hasMore: Boolean
)

// Content source for uploads - SAF URI or content
sealed class ContentSource {
    data class SAFUri(val uri: String) : ContentSource() // Persistable URI from SAF
    data class FileFile(val file: java.io.File) : ContentSource() // Local file
}

// Transfer result - outcome of upload/download
sealed class TransferResult {
    object Success : TransferResult()
    data class Canceled : TransferResult()
    data class Failed(val error: AppError) : TransferResult()
    data class Uncertain : TransferResult() // Outcome unknown, reconcile needed
}

// Transfer destination - where to download to
sealed class TransferDestination {
    data class AppCache(val label: String) : TransferDestination() // App-managed temp
    data class DocumentTree(val treeUri: String) : TransferDestination() // User-selected tree
    data class FileFile(val file: java.io.File) : TransferDestination() // User-selected file
}

// Search query construct with escaping for adversarial input (SC-5)
data class SearchQuery(
    val term: String,
    val accountFilter: Set<LocalAccountId>? = null,
    val typeFilter: Set<String>? = null,
    val dateRange: (Instant?, Instant?)? = null,
    val folderFilter: ProviderFileId? = null
)

// Cloud account info from OAuth grant
data class CloudAccountInfo(
    val accountId: LocalAccountId,
    val email: String,
    val displayName: String?,
    val avatarUrl: String?,
    val grantedScopes: Set<Capability.Set>,
    val connectionStatus: ConnectionStatus,
    val lastSync: Instant?,
    val storageUsage: StorageUsage?
)

// Connection status of an account
enum class ConnectionStatus {
    CONNECTED,
    NEEDS_REAUTHORIZATION,
    REVOKED,
    ERROR,
    POLICY_BLOCKED
}

// Storage usage from Drive about.get
data class StorageUsage(
    val used: Long,
    val quota: Long,
    val storageLimit: Long?
)

// Capability set - determines which UI actions are available (PC-7)
// (TK-6: at most one refresh per operation; SM-7: caps across accounts)
typealias CapabilitySet = Set<Capability>

// Individual capability
enum class Capability {
    CAN_LIST_FILES,
    CAN_SEARCH,
    CAN_PREVIEW_IMAGE,
    CAN_PREVIEW_VIDEO,
    CAN_DOWNLOAD,
    CAN_UPLOAD,
    CAN_RENAME,
    CAN_MOVE,
    CAN_TRASH,
    CAN_CREATE_FOLDER,
    CAN_SHARE,
    CAN_WEB_VIEW_LINK,
    CAN_THUMBNAIL
}