package unimo.domain

// AppError is the ONE error type that normalises every failure.
// (ER-1, ER-2, ER-3)
// One value, three renderings: user message, developer log, analytics code.
// Copy lives in one mapping, never scattered through the UI.

// User-facing message shown in the UI
sealed class UserMessage(val format: String, val params: Any? = null) {
    override fun toString(): String = when (this) {
        is NoInternet -> "You're offline. Showing saved information from ${params?.let { it.toString() }}."
        is OAuthCancelled -> "Account connection cancelled."
        is OAuthDenied -> "You chose not to share access. The app can't show files from this account."
        is TokenExpiredRefreshFailed -> "${params?.let { it.toString() }} needs to be connected again."
        is RateLimited -> "Google is limiting requests. Results may be partial."
        is FileNotFound -> "${params?.let { it.toString() }} no longer exists."
        is PermissionDenied -> "You don't have permission to do this."
        is QuotaExceeded -> "${params?.let { it.toString() }} doesn't have enough space."
        is UploadFailed -> "Upload didn't finish."
        is DownloadFailed -> "Download didn't finish."
        is InsufficientDeviceStorage -> "Not enough space on this device."
        is UnsupportedFileType -> "Can't preview this type in the app."
        is ProviderUnavailable -> "Google Drive is having problems. Try again shortly."
        is PartialAccountFailure -> "${params?.let { it.toString() }} could not be loaded. Showing results from the others."
        is AccountRemovedExternal -> "This file is no longer in ${params?.let { it.toString() }}."
        is WorkspacePolicyBlock -> "Your organisation may have blocked this app."
        is LargeFileInterrupted -> "Transfer stopped at ${params?.let { it.toString() }}%."
        is SearchResultsCapped -> "Showing the first N results. Narrow your search to see more."
        is UnknownError -> "Something went wrong."
        is FileTooLargeToPreview -> "${params?.let { it.toString() }} is too large to preview."
        is DocumentProviderUnavailable -> "Cloud files can't be shown in the system picker right now."
        -> "Something went wrong."
    }
}

// Developer-visible log message (DEBUG level, compiled out of release builds LG-5)
sealed class DevMessage {
    data class NoInternet(val time: String) : DevMessage()
    data class OAuthCancelled : DevMessage()
    data class OAuthDenied : DevMessage()
    data class TokenExpiredRefreshFailed(val accountId: String, val cause: String?) : DevMessage()
    data class RateLimited(val retryAfter: String?, val accounts: String?) : DevMessage()
    data class FileNotFound(val fileId: String, val accountId: String) : DevMessage()
    data class PermissionDenied(val fileId: String, val accountId: String, val grantedScopes: String?, val requiredScopes: String?) : DevMessage()
    data class QuotaExceeded(val accountId: String, val needed: Long, val available: Long) : DevMessage()
    data class UploadFailed(val operationId: String, val cause: String?) : DevMessage()
    data class DownloadFailed(val operationId: String, val cause: String?) : DevMessage()
    data class InsufficientDeviceStorage(val needed: Long, val available: Long) : DevMessage()
    data class UnsupportedFileType(val mimeType: String) : DevMessage()
    data class ProviderUnavailable(val statusCode: Int, val reason: String?) : DevMessage()
    data class PartialAccountFailure(val accountId: String, val cause: String?) : DevMessage()
    data class AccountRemovedExternal(val accountId: String) : DevMessage()
    data class WorkspacePolicyBlock(val policyId: String?) : DevMessage()
    data class LargeFileInterrupted(val percent: Int, val operation: String) : DevMessage()
    data class SearchResultsCapped(val providerCap: Int, val current: Int) : DevMessage()
    data class UnknownError(val correlationId: String, val raw: String?) : DevMessage()
    data class FileTooLargeToPreview(val required: Long, val available: Long) : DevMessage()
    data class DocumentProviderUnavailable(val cause: String?) : DevMessage()
}

// Analytics code (sent to analytics, never PII, enumerated types only AN-01..AN-05)
sealed class AnalyticsCode {
    object NoInternet : AnalyticsCode()
    object OAuthCancelled : AnalyticsCode()
    object OAuthDenied : AnalyticsCode()
    data class RateLimited(val attempt: Int) : AnalyticsCode()
    data class UploadFailed(val sizeBucket: String, val attempt: Int) : AnalyticsCode()
    data class DownloadFailed(val sizeBucket: String, val durationBucket: String) : AnalyticsCode()
    data class InsufficientDeviceStorage(val needed: Long, val available: Long) : AnalyticsCode()
    data class ProviderUnavailable(val statusCode: Int) : AnalyticsCode()
    data class PartialAccountFailure(val accountCountBucket: String) : AnalyticsCode()
    object WorkspacePolicyBlock : AnalyticsCode()
    data class LargeFileInterrupted(val percent: Int) : AnalyticsCode()
    data class SearchResultsCapped(val cap: Int) : AnalyticsCode()
    object AccountRemovedExternal : AnalyticsCode()
    object UnknownError : AnalyticsCode()
    data class FileTooLargeToPreview(val required: Long, val available: Long) : AnalyticsCode()
}

// The single AppError value
sealed class AppError(
    val userMessage: UserMessage,
    val devMessage: DevMessage?,
    val analyticsCode: AnalyticsCode
) {
    companion object {
        // Authentication/authorization errors
        fun authenticationFailed(correlationId: String, raw: String?): AppError =
            AppError(
                UserMessage.UnknownError,
                DevMessage.UnknownError(correlationId, raw),
                AnalyticsCode.UnknownError
            )

        fun invalidGrant(accountId: LocalAccountId): AppError =
            AppError(
                UserMessage.TokenExpiredRefreshFailed accountId.value "",
                DevMessage.TokenExpiredRefreshFailed(accountId.value, "invalid_grant"),
                AnalyticsCode.UnknownError
            )

        fun reauthRequired(accountId: LocalAccountId): AppError =
            AppError(
                UserMessage.TokenExpiredRefreshFailed accountId.value "",
                DevMessage.TokenExpiredRefreshFailed(accountId.value, "reauth required"),
                AnalyticsCode.UnknownError
            )

        // Rate limit error
        fun rateLimited(retryAfter: String?, accounts: String?): AppError =
            AppError(
                UserMessage.RateLimited,
                DevMessage.RateLimited(retryAfter, accounts),
                AnalyticsCode.RateLimited(0)
            )

        // File not found
        fun fileNotFound(fileId: ProviderFileId, accountId: LocalAccountId): AppError =
            AppError(
                UserMessage.FileNotFound,
                DevMessage.FileNotFound(fileId.value, accountId.value),
                AnalyticsCode.UnknownError
            )

        // Permission denied (403 disambiguation ER-5)
        fun permissionDenied(
            fileId: ProviderFileId,
            accountId: LocalAccountId,
            grantedScopes: String?,
            requiredScopes: String?
        ): AppError =
            AppError(
                UserMessage.PermissionDenied,
                DevMessage.PermissionDenied(fileId.value, accountId.value, grantedScopes, requiredScopes),
                AnalyticsCode.UnknownError
            )

        // Quota exceeded on upload
        fun quotaExceeded(accountId: LocalAccountId, needed: Long, available: Long): AppError =
            AppError(
                UserMessage.QuotaExceeded,
                DevMessage.QuotaExceeded(accountId.value, needed, available),
                AnalyticsCode.UnknownError
            )

        // Upload failed
        fun uploadFailed(operationId: String, cause: String?): AppError =
            AppError(
                UserMessage.UploadFailed,
                DevMessage.UploadFailed(operationId, cause),
                AnalyticsCode.UploadFailed("unknown", 1)
            )

        // Download failed
        fun downloadFailed(operationId: String, cause: String?): AppError =
            AppError(
                UserMessage.DownloadFailed,
                DevMessage.DownloadFailed(operationId, cause),
                AnalyticsCode.DownloadFailed("unknown", 0)
            )

        // Insufficient device storage
        fun insufficientDeviceStorage(needed: Long, available: Long): AppError =
            AppError(
                UserMessage.InsufficientDeviceStorage,
                DevMessage.InsufficientDeviceStorage(needed, available),
                AnalyticsCode.InsufficientDeviceStorage
            )

        // Unsupported file type for preview
        fun unsupportedFileType(mimeType: String): AppError =
            AppError(
                UserMessage.UnsupportedFileType,
                DevMessage.UnsupportedFileType(mimeType),
                AnalyticsCode.UnknownError
            )

        // Provider unavailable (5xx)
        fun providerUnavailable(statusCode: Int, reason: String?): AppError =
            AppError(
                UserMessage.ProviderUnavailable,
                DevMessage.ProviderUnavailable(statusCode, reason),
                AnalyticsCode.ProviderUnavailable(statusCode)
            )

        // Partial account failure - some accounts succeeded, some failed
        fun partialAccountFailure(accountId: String, cause: String?): AppError =
            AppError(
                UserMessage.PartialAccountFailure,
                DevMessage.PartialAccountFailure(accountId, cause),
                AnalyticsCode.PartialAccountFailure("1-3")
            )

        // Account removed externally
        fun accountRemovedExternal(accountId: LocalAccountId): AppError =
            AppError(
                UserMessage.AccountRemovedExternal,
                DevMessage.AccountRemovedExternal(accountId.value),
                AnalyticsCode.AccountRemovedExternal
            )

        // Workspace policy block
        fun workspacePolicyBlock(): AppError =
            AppError(
                UserMessage.WorkspacePolicyBlock,
                DevMessage.WorkspacePolicyBlock(null),
                AnalyticsCode.WorkspacePolicyBlock
            )

        // Large file interrupted
        fun largeFileInterrupted(percent: Int, operation: String): AppError =
            AppError(
                UserMessage.LargeFileInterrupted,
                DevMessage.LargeFileInterrupted(percent, operation),
                AnalyticsCode.LargeFileInterrupted(percent)
            )

        // Search results capped by provider
        fun searchResultsCapped(providerCap: Int, current: Int): AppError =
            AppError(
                UserMessage.SearchResultsCapped,
                DevMessage.SearchResultsCapped(providerCap, current),
                AnalyticsCode.SearchResultsCapped(providerCap)
            )

        // Cancellation - not an error (ER-17, EH-07)
        fun cancelled(): AppError =
            AppError(
                UserMessage.OAuthCancelled,
                DevMessage.OAuthCancelled,
                AnalyticsCode.OAuthCancelled
            )
    }
}