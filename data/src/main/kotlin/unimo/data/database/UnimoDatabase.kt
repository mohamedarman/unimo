package unimo.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import unimo.domain.FileRef
import unimo.domain.CloudFile
import unimo.domain.CloudAccountInfo
import unimo.domain.SyncState
import unimo.domain.StorageUsage
import unimo.domain.Capability
import unimo.domain.CapabilitySet
import unimo.domain.SearchQuery
import unimo.domain.LocalAccountId
import unimo.domain.ProviderFileId
import unimo.domain.ProviderId
import unimo.domain.ConnectedAccount
import unimo.domain.PendingOperation
import unimo.domain.RecentFile
import unimo.domain.FavoriteFile
import unimo.domain.AuditEvent
import unimo.domain.AnalyticsEvent
import unimo.domain.UserSettings
import unimo.domain.ThumbnailCache
import unimo.domain.FileMetadata
import unimo.domain.CachedFile
import unimo.domain.CachedFolder

// Database version - increment when schema changes require migration
@Database(entities = [
    ConnectedAccount::class,
    CachedFile::class,
    PendingOperation::class,
    RecentFile::class,
    FavoriteFile::class,
    AuditEvent::class,
    UserSettings::class,
    ThumbnailCache::class,
    FileMetadata::class
], version = 1, exportSchema = false)
abstract class UnimoDatabase : RoomDatabase() {

    abstract fun connectedAccountDao(): ConnectedAccountDao
    abstract fun fileMetadataDao(): FileMetadataDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun recentFileDao(): RecentFileDao
    abstract fun favoriteFileDao(): FavoriteFileDao
    abstract fun auditEventDao(): AuditEventDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun thumbnailCacheDao(): ThumbnailCacheDao

    // Singleton database instance
    @Volatile
    private var INSTANCE: UnimoDatabase? = null

    companion object {
        fun getInstance(context: Context): UnimoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnimoDatabase::class.java,
                    "unimo-database"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        fun destroyInstance() {
            INSTANCE = null
        }
    }
}