package unimo.core

import unimo.domain.CloudProvider
import unimo.domain.FileRef
import unimo.domain.LocalAccountId
import unimo.domain.ProviderId
import unimo.domain.ProviderFileId
import unimo.data.repository.AccountRepository
import unimo.data.repository.FileRepository
import unimo.data.google.GoogleDriveProvider
import unimo.data.cache.TokenStore
import javax.inject.Inject
import javax.inject.Singleton

// Hand-written AppContainer - no codegen, no DI framework (AI_RULES.md §31)
// Singleton scope: application-level container for cross-cutting services.
// All dependencies are resolved statically; tests can substitute by
// providing alternate implementations of the same interfaces.

@Singleton
class AppContainer @Inject constructor(
    private val cloudProvider: CloudProvider,
    private val accountRepository: AccountRepository,
    private val fileRepository: FileRepository,
    private val tokenStore: TokenStore
) {
    // Factory for new use cases - each use case receives only the dependencies it needs
    // (L-1, L-2: domain layer knows nothing of Android/framework types)

    fun getCloudProvider(): CloudProvider = cloudProvider

    fun getAccountRepository(): AccountRepository = accountRepository

    fun getFileRepository(): FileRepository = fileRepository

    fun getTokenStore(): TokenStore = tokenStore

    // Resolve auth token for a given account, never from ambient state
    // (I-2: token resolved from accountId alone, inside auth client)
    suspend fun resolveToken(accountId: LocalAccountId): String {
        return tokenStore.getToken(accountId) ?: throw IllegalStateException(
            "No token for account $accountId. Account may be disconnected."
        )
    }

    // Create a FileRef from components - visible at call sites so FI-05 is explicit
    fun fileRef(provider: ProviderId = ProviderId.GOOGLE_DRIVE,
                accountId: LocalAccountId,
                fileId: ProviderFileId): FileRef = FileRef(provider, accountId, fileId)
}