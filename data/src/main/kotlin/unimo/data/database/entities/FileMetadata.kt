package unimo.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import unimo.domain.FileRef
import unimo.domain.CloudFile
import unimo.domain.Capability
import unimo.domain.SyncState
import unimo.domain.LocalAccountId
import unimo.domain.ProviderFileId
import unimo.domain.ProviderId
import unimo.domain.StorageUsage
import java.time.Instant

// Cached file metadata - account-scoped advisory cache (CA-1, DR-01)
// Uses surrogate local_id primary key; UNIQUE(account_id, file_id) enforces FI-07.
// (D-1.14: surrogate key + separate natural key index)
@Entity(
    tableName = "file_metadata",
    indices = [Index(columns = ["account_id", "file_id"], unique = true)]
)
data class FileMetadataEntity(

    @PrimaryKey @ColumnInfo(name = "local_id")
    val localId: Long,

    @ColumnInfo(name = "account_id")
    val accountId: Long,

    @ColumnInfo(name = "file_id")
    val fileId: String,  // opaque ProviderFileId

    @ColumnInfo(name = "name")
    val name: String,  // treated as sensitive; excluded from telemetry (LG-3, SEC-10)

    @ColumnInfo(name = "mime_type")
    val mimeType: String?,

    @ColumnInfo(name = "size_bytes")
    val sizeBytes: Long?,  // null for Google-native docs

    @ColumnInfo(name = "parent_file_id")
    val parentFileId: String?,  // opaque; null at root

    @ColumnInfo(name = "is_folder")
    val isFolder: Boolean,  // derived from MIME, stored for query efficiency

    @ColumnInfo(name = "created_time")
    val createdTime: Instant?,

    @ColumnInfo(name = "modified_time")
    val modifiedTime: Instant,

    @ColumnInfo(name = "web_view_link")
    val webViewLink: String?,  // for Docs/Sheets/Slides external open

    @ColumnInfo(name = "thumbnail_link")
    val thumbnailLink: String?,  // ephemeral; never durable URL (CA-5)

    @ColumnInfo(name = "capabilities")
    val capabilities: String,  // JSON set of Capability

    @ColumnInfo(name = "trashed")
    val trashed: Boolean,

    @ColumnInfo(name = "owned_by_me")
    val ownedByMe: Boolean?,

    @ColumnInfo(name = "shared")
    val shared: Boolean?,

    @ColumnInfo(name = "starred")
    val starred: Boolean?,

    @ColumnInfo(name = "drive_id")
    val driveId: String?,  // shared drives out of MVP scope

    @ColumnInfo(name = "md5_checksum")
    val md5Checksum: String?,  // only if integrity checking needed

    @ColumnInfo(name = "fetched_at")
    val fetchedAt: Instant,  // drives staleness

    @ColumnInfo(name = "sync_state")
    val syncState: String  // FRESH / STALE / REFRESHING / UNREACHABLE / REMOVED
)