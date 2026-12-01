package unimo.domain

// OAuth token set - access token, refresh token, expiry
// (DR-03: tokens live in platform secure storage — never in Room, never in SharedPreferences, never in logs)
// (ST-1, ST-2: tokens stored using platform secure storage, Keystore-backed)
data class TokenSet(
    val accessToken: String,
    val refreshToken: String,
    val expiry: Instant? // null if no expiry / session-style token
)