package unimo.data.database.dao

import unimo.data.database.entities.ConnectedAccountEntity
import unimo.domain.LocalAccountId
import unimo.domain.ConnectedAccount
import unimo.domain.ProviderId
import java.time.Instant

// ConnectedAccount DAO - account isolation critical (I-1..I-8)
// Every query is account-scoped; no ambient "current account"
// (Rules.md §26: multi-account isolation matrix)
interface ConnectedAccountDao {

    // Get all connected accounts
    fun getAll(): List<ConnectedAccountEntity>

    // Get account by localId (DB Long)
    fun getByLocalId(localId: Long): ConnectedAccountEntity?

    // Get account by email-derived ID (for lookup by user email)
    fun getByEmail(email: String): ConnectedAccountEntity?

    // Check if any accounts are connected
    fun isAnyConnected(): Boolean

    // Get count of connected accounts
    fun count(): Int

    // Update connection status
    fun updateStatus(localId: Long, status: String): Int

    // Soft delete / disconnect - mark as revoked
    fun markDisconnected(localId: Long): Int

    // Save or update an account
    fun upsert(account: ConnectedAccountEntity): Int

    // Get recently synced accounts
    fun getRecentSyncs(limit: Int): List<ConnectedAccountEntity>
}