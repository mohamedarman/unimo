package unimo.data.database.dao

import unimo.data.database.entities.AuditEventEntity
import unimo.domain.FileRef
import java.time.Instant

// AuditEvent DAO - local record of sensitive actions (disconnect, delete)
// Bounded retention, local, cleared with app data (DR-07)
interface AuditEventDao {

    // Insert an audit event
    fun insert(event: AuditEventEntity): Int

    // Get audit events for an account
    fun getByAccount(accountId: Long, limit: Int): List<AuditEventEntity>

    // Get recent audit events globally
    fun getRecent(limit: Int): List<AuditEventEntity>

    // Clear events older than a date
    fun clearOlderThan(cutoff: Instant): Int

    // Clear all events for an account (on disconnect)
    fun clearByAccount(accountId: Long): Int

    // Clear all events
    fun clearAll(): Int
}