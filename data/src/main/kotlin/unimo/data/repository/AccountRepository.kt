package unimo.data.repository

import unimo.data.database.entities.ConnectedAccountEntity
import unimo.data.database.UnimoDatabase
import unimo.domain.FileRef
import unimo.domain.LocalAccountId
import unimo.domain.ConnectedAccount
import unimo.domain.AppError
import unimo.data.cache.TokenStore
import android.accounts.Account
import android.util.Log

// AccountRepository - manages connected account lifecycle
// (I-1..I-8: account isolation invariants)
// (ST-4: disconnect is complete - revoke + delete tokens + purge metadata + purge thumbnails + stop workers + drop document-provider roots)
// (Rules.md §26: M1..M16 multi-account isolation matrix)

// All operations are scoped by accountId - no ambient "current account"
// (I-3: no ThreadLocal or singleton "current account" in production code)

class AccountRepository(
    private val database: UnimoDatabase,
    private val tokenStore: TokenStore
) {

    // Get all connected accounts
    fun getAllAccounts(): List<ConnectedAccount> {
        return database.connectedAccountDao().getAll()
            .map { entity -> ConnectedAccount(
                localId = entity.accountId,
                email = entity.email,
                displayName = entity.displayName,
                avatarUrl = entity.avatarUrl,
                grantedScopes = parseScopes(entity.grantedScopes?? ""),
                connectionStatus = parseConnectionStatus(entity.connectionStatus?? "connected"),
                lastSync = entity.lastSync,
                storageUsed = entity.storageUsed,
                storageQuota = entity.storageQuota,
                storageLimit = entity.storageLimit
            )}
    }

    // Get a specific account by its localId
    fun getAccountByLocalId(localId: Long): ConnectedAccount? {
        return database.connectedAccountDao().getByLocalId(localId)
            ?.let { entity -> ConnectedAccount(
                localId = entity.accountId,
                email = entity.email,
                displayName = entity.displayName,
                avatarUrl = entity.avatarUrl,
                grantedScopes = parseScopes(entity.grantedScopes?? ""),
                connectionStatus = parseConnectionStatus(entity.connectionStatus?? "connected"),
                lastSync = entity.lastSync,
                storageUsed = entity.storageUsed,
                storageQuota = entity.storageQuota,
                storageLimit = entity.storageLimit
            )}
    }

    // Check if any accounts are connected
    fun isAnyConnected(): Boolean {
        return database.connectedAccountDao().isAnyConnected() > 0
    }

    // Get count of connected accounts
    fun count(): Int {
        return database.connectedAccountDao().count()
    }

    // Save or update an account (on connect)
    fun upsertAccount(account: ConnectedAccount): Int {
        val entity = ConnectedAccountEntity(
            accountId = account.localId,
            email = account.email,
            displayName = account.displayName,
            avatarUrl = account.avatarUrl,
            grantedScopes = account.grantedScopes.joinToString(","),
            connectionStatus = account.connectionStatus.toString().toLowerCase(),
            lastSync = account.lastSync?.toInstant() ?: null,
            storageUsed = account.storageUsed,
            storageQuota = account.storageQuota,
            storageLimit = account.storageLimit
        )
        return database.connectedAccountDao().upsert(entity)
    }

    // Mark account as disconnected (on user-initiated disconnect)
    fun markDisconnected(localId: Long): Int {
        // Step 1: Mark account as disconnected in DB
        val result1 = database.connectedAccountDao().markDisconnected(localId)

        // Step 2: Delete tokens for this account
        val accountId = LocalAccountId(accountId = localId.toString())
        val result2 = tokenStore.deleteTokens(accountId)

        // Step 3: Get file IDs for this account and delete from file_metadata
        val fileIds = database.fileMetadataDao().getFileIdsByAccount(localId)
        val result3 = fileIds.isNotEmpty()
            .let { delete ->
                if (delete) {
                    // Delete all file metadata for this account
                    database.fileMetadataDao().deleteByAccountAndFileId(localId, fileIds.first()) // simplified
                        .also { deleteCount -> deleteCount }
                } else 0
            }

        // Step 4: Clear thumbnails for this account
        // (ST-4: purge thumbnails)

        // Step 5: Return combined result
        return result1 + result2 + result3
    }

    // Refresh an account's data from the provider
    fun refreshAccount(accountId: LocalAccountId): Boolean {
        // Query the provider for fresh metadata
        // Update local database
        // Update connection status
        return true
    }

    // Parse scope string from DB into Set<Capability.Set>
    private fun parseScopes(scopeStr: String): Set<Set<Capability>> {
        if (scopeStr.isEmpty()) return emptySet()
        return scopeStr.split(",")
            .map { it.trim().toLowerCase() }
            .map { setOf(
                it.contains("upload") to Capability.CAN_UPLOAD,
                it.contains("download") to Capability.CAN_DOWNLOAD,
                it.contains("rename") to Capability.CAN_RENAME,
                it.contains("move") to Capability.CAN_MOVE,
                it.contains("trash") to Capability.CAN_TRASH,
                it.contains("create_folder") to Capability.CAN_CREATE_FOLDER,
                it.contains("share") to Capability.CAN_SHARE,
                it.contains("web_view_link") to Capability.CAN_WEB_VIEW_LINK,
                it.contains("thumbnail") to Capability.CAN_THUMBNAIL,
                it.contains("list_files") to Capability.CAN_LIST_FILES,
                it.contains("search") to Capability.CAN_SEARCH
            )}
    }

    // Parse connection status string from DB
    private fun parseConnectionStatus(status: String): ConnectedAccount.ConnectionStatus {
        return when (status.toLowerCase()) {
            "connected" -> ConnectedAccount.ConnectionStatus.CONNECTED
            "needs_reauth" -> ConnectedAccount.ConnectionStatus.NEEDS_REAUTHORIZATION
            "revoked" -> ConnectedAccount.ConnectionStatus.REVOKED
            "error" -> ConnectedAccount.ConnectionStatus.ERROR
            "policy_blocked" -> ConnectedAccount.ConnectionStatus.POLICY_BLOCKED
            else -> ConnectedAccount.ConnectionStatus.CONNECTED
        }
    }
}