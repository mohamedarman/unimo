package unimo.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import unimo.domain.LocalAccountId
import unimo.domain.ProviderId
import java.time.Instant

// ConnectedAccount entity - one authorized Google Account (DR-01, §15.1)
// account_id is a Long in the DB, not a LocalAccountId value class.
// Value classes exist for call site safety in the domain layer only.
// (D-1.14: columns are primitives, not domain value classes)
@Entity(tableName = "connected_account")
data class ConnectedAccountEntity(

    @PrimaryKey
    @ColumnInfo(name = "account_id")
    val accountId: Long,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "display_name")
    val displayName: String?,

    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?,

    @ColumnInfo(name = "granted_scopes")
    val grantedScopes: String?,  // JSON string set

    @ColumnInfo(name = "connection_status")
    val connectionStatus: String,  // "connected", "needs_reauth", "revoked", "error", "policy_blocked"

    @ColumnInfo(name = "last_sync")
    val lastSync: Instant?,

    @ColumnInfo(name = "storage_used")
    val storageUsed: Long,

    @ColumnInfo(name = "storage_quota")
    val storageQuota: Long,

    @ColumnInfo(name = "storage_limit")
    val storageLimit: Long?
)