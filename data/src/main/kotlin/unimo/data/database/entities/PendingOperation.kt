package unimo.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import unimo.domain.AppError
import unimo.domain.OperationType
import unimo.domain.TransferResult
import java.time.Instant

// Pending operation - upload/download/refresh state tracking
// operation and state are strings, not enum ordinals (D-1.14)
// (ERR-19: Large file interrupted - outcome uncertain, reconcile not retry)
@Entity(tableName = "pending_operation")
data class PendingOperationEntity(

    @PrimaryKey
    @ColumnInfo(name = "operation_id")
    val operationId: String,

    @ColumnInfo(name = "account_id")
    val accountId: Long,

    @ColumnInfo(name = "file_id")
    val fileId: String?,  // nullable: folder creation, root-level operations

    @ColumnInfo(name = "operation_type")
    val operationType: String,  // "UPLOAD", "DOWNLOAD", "RENAME", "MOVE", "TRASH", "CREATE_FOLDER"

    @ColumnInfo(name = "status")
    val status: String,  // "PENDING", "IN_PROGRESS", "COMPLETED", "CERTAIN", "UNCERTAIN", "CANCELED"

    @ColumnInfo(name = "progress")
    val progress: Int,  // 0-100

    @ColumnInfo(name = "error_code")
    val errorCode: String?,  // AppError analytics code, if failed

    @ColumnInfo(name = "error_message")
    val errorMessage: String?,  // user-visible message, if failed

    @ColumnInfo(name = "created_at")
    val createdAt: Instant,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Instant
)