package unimo.domain

import java.time.Instant

// Connected account - one authorized Google Account
// (MA-02: accounts are fully independent: no shared tokens, no shared cache namespace)
// (I-1..I-8: account isolation invariants)
// Used by the repository to represent account state

data class ConnectedAccount(
    val localId: LocalAccountId,     // derived from DB Long account_id
    val email: String,
    val displayName: String?,
    val avatarUrl: String?,
    val grantedScopes: Set<Capability.Set>,
    val connectionStatus: ConnectionStatus,
    val lastSync: Instant?,
    val storageUsed: Long,
    val storageQuota: Long,
    val storageLimit: Long?
)

enum class ConnectionStatus {
    CONNECTED,
    NEEDS_REAUTHORIZATION,
    REVOKED,
    ERROR,
    POLICY_BLOCKED
}