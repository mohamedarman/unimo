package unimo.data.database.dao

import unimo.data.database.entities.UserSettingsEntity
import java.time.Instant

// UserSettings DAO - device-local preferences (singleton)
interface UserSettingsDao {

    // Get the singleton settings instance
    fun get(): UserSettingsEntity?

    // Upsert the settings
    fun upsert(entity: UserSettingsEntity): Int

    // Update theme preference
    fun setTheme(theme: String): Int

    // Set grid density
    fun setGridDensity(density: Float): Int

    // Update last seen version
    fun setLastVersion(version: String): Int

    // Update cache TTL preference
    fun setCacheTtlMs(ttl: Long): Int

    // Clear all user settings (on uninstall or explicit reset)
    fun clearAll(): Int
}