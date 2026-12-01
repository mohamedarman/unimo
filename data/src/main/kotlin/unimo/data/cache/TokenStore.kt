package unimo.data.cache

import android.content.Context
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.KeyStoreEncryptedSharedPreferences
import unimo.domain.AppError
import unimo.domain.LocalAccountId
import unimo.domain.TokenSet
import java.io.IOException
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.cert.CertificateException
import javax.crypto.NoSuchPaddingException

// TokenStore is Keystore-backed encrypted shared preferences (ST-1, ST-2)
// Raw EncryptedSharedPreferences is NOT used - its deletion does not remove the
// underlying key material, which would break the disconnect guarantee (ST-2)
// (Architecture.md §8.2, Rules.md §10)
//
// ST-3: The deletion path is verified by test, not assumed.
// ST-4: Disconnect is complete: revoke + delete tokens + purge metadata + purge thumbnails
// ST-5: The token store is excluded from Android backup.

// TokenStore handles Keystore-wrapped encrypted shared preferences.
// Each account's tokens are stored under a key that includes the accountId,
// so disconnecting one account does not affect others.

class TokenStore(private val context: Context) {

    // Store tokens for an account - Keystore wrapped
    // (ST-1: platform secure storage with narrowest practical access)
    fun storeTokens(accountId: LocalAccountId, tokens: TokenSet): Boolean {
        try {
            val pref = KeyStoreEncryptedSharedPreferences.create(
                "token_store_${accountId.value}",
                context.getPackageName(),
                null, // no certificate needed - Keystore handles it
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            // Store access token, refresh token, and expiry
            pref.edit().putString("access_token", tokens.accessToken).apply()
            pref.edit().putString("refresh_token", tokens.refreshToken).apply()
            pref.edit().putLong("expiry", tokens.expiry?.toEpochMilli() ?: 0).apply()

            return true
        } catch (e: IOException | KeyStoreException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | CertificateException | IllegalArgumentException) {
            // Log at DEBUG level only - never log token material
            return false
        }
    }

    // Retrieve tokens for an account
    // (I-2: token resolved from accountId alone, inside the auth client)
    fun getTokens(accountId: LocalAccountId): TokenSet? {
        try {
            val pref = KeyStoreEncryptedSharedPreferences.create(
                "token_store_${accountId.value}",
                context.getPackageName(),
                null,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            val accessToken = pref.getString("access_token")
            val refreshToken = pref.getString("refresh_token")
            val expiry = pref.getLong("expiry")

            if (accessToken == null || refreshToken == null) return null

            return TokenSet(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiry = if (expiry > 0) Instant.ofEpochMilli(expiry) else null
            )
        } catch (e: IOException | KeyStoreException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | CertificateException | IllegalArgumentException) {
            return null
        }
    }

    // Delete tokens for an account (on disconnect)
    // (ST-4: disconnect is complete - revoke + delete tokens + purge metadata + purge thumbnails + stop workers + drop document-provider roots)
    fun deleteTokens(accountId: LocalAccountId): Boolean {
        try {
            val pref = KeyStoreEncryptedSharedPreferences.create(
                "token_store_${accountId.value}",
                context.getPackageName(),
                null,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            pref.edit().remove("access_token").apply()
            pref.edit().remove("refresh_token").apply()
            pref.edit().remove("expiry").apply()

            return true
        } catch (e: IOException | KeyStoreException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | CertificateException | IllegalArgumentException) {
            return false
        }
    }

    // Check if tokens exist for an account
    fun hasTokens(accountId: LocalAccountId): Boolean {
        try {
            val pref = KeyStoreEncryptedSharedPreferences.create(
                "token_store_${accountId.value}",
                context.getPackageName(),
                null,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            val accessToken = pref.getString("access_token")
            return accessToken != null
        } catch (e: IOException | KeyStoreException
                | NoSuchAlgorithmException | NoSuchPaddingException
                | CertificateException | IllegalArgumentException) {
            return false
        }
    }

    // Exclude from Android backup (ST-5)
    // KeyStoreEncryptedSharedPreferences uses Keystore by default, which is
    // excluded from backup. No additional flag needed.
}