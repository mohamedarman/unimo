package unimo.domain

import unimo.domain.capabilities.Capability

// FileRef is the only accepted currency for provider operations, deep links, and cache keys.
// (FI-01, FI-07, Rules.md §7, §14)
//
// FileRef = (provider : ProviderId, accountId : LocalAccountId, fileId : ProviderFileId)
//

value class ProviderId(val value: String) {
    companion object {
        const val GOOGLE_DRIVE = ProviderId("com.google.drive")
    }
}

value class LocalAccountId(val value: String) {
    companion object {
        fun create(email: String): LocalAccountId = LocalAccountId(email.toLowerCase())
    }
}

value class ProviderFileId(val value: String) {
    companion object {
        fun create(id: String): ProviderFileId = ProviderFileId(id)
    }
}

// The canonical file identity: (provider, accountId, fileId)
// (FI-01, FI-07, §14.1)
value class FileRef(
    val provider: ProviderId,
    val accountId: LocalAccountId,
    val fileId: ProviderFileId
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FileRef) return false
        return provider == other.provider &&
            accountId == other.accountId &&
            fileId == other.fileId
    }

    override fun hashCode(): Int = java.util.Objects.hash(provider, accountId, fileId)
}