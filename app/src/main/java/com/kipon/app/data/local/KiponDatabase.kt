package com.kipon.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kipon.app.data.model.AlertLevel
import com.kipon.app.data.model.BudgetAlertLog
import com.kipon.app.data.model.ChatMessage
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.QuickPreset
import com.kipon.app.data.model.ReceiptScanRecord
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SplitBill
import com.kipon.app.data.model.SplitParticipant
import com.kipon.app.data.model.SpotCategory
import com.kipon.app.data.model.SpotComment
import com.kipon.app.data.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val roomJson = Json { ignoreUnknownKeys = true }

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val timestampMillis: Long,
    val note: String?
) {
    fun toModel() = ExpenseEntry(
        id = id,
        title = title,
        amount = amount,
        category = ExpenseCategory.fromString(category),
        timestampMillis = timestampMillis,
        note = note
    )

    companion object {
        fun fromModel(m: ExpenseEntry) = ExpenseEntity(
            id = m.id,
            title = m.title,
            amount = m.amount,
            category = m.category.label,
            timestampMillis = m.timestampMillis,
            note = m.note
        )
    }
}

@Entity(tableName = "quick_presets")
data class QuickPresetEntity(
    @PrimaryKey val id: String,
    val label: String,
    val amount: Double,
    val category: String
) {
    fun toModel() = QuickPreset(
        id = id,
        label = label,
        amount = amount,
        category = ExpenseCategory.fromString(category)
    )

    companion object {
        fun fromModel(m: QuickPreset) = QuickPresetEntity(
            id = m.id,
            label = m.label,
            amount = m.amount,
            category = m.category.label
        )
    }
}

@Entity(tableName = "split_bills")
data class SplitBillEntity(
    @PrimaryKey val id: String,
    val title: String,
    val totalAmount: Double,
    val paidByMe: Boolean,
    val createdAtMillis: Long,
    val participantsJson: String
) {
    fun toModel(): SplitBill {
        val parts = runCatching {
            roomJson.decodeFromString<List<SplitParticipant>>(participantsJson)
        }.getOrDefault(emptyList())
        return SplitBill(
            id = id,
            title = title,
            totalAmount = totalAmount,
            paidByMe = paidByMe,
            createdAtMillis = createdAtMillis,
            participants = parts
        )
    }

    companion object {
        fun fromModel(m: SplitBill) = SplitBillEntity(
            id = m.id,
            title = m.title,
            totalAmount = m.totalAmount,
            paidByMe = m.paidByMe,
            createdAtMillis = m.createdAtMillis,
            participantsJson = roomJson.encodeToString(m.participants)
        )
    }
}

@Entity(tableName = "alert_logs")
data class AlertLogEntity(
    @PrimaryKey val id: String,
    val timestampMillis: Long,
    val level: String,
    val channelName: String,
    val observerName: String,
    val message: String
) {
    fun toModel() = BudgetAlertLog(
        id = id,
        timestampMillis = timestampMillis,
        level = AlertLevel.fromKey(level),
        channelName = channelName,
        observerName = observerName,
        message = message
    )

    companion object {
        fun fromModel(m: BudgetAlertLog) = AlertLogEntity(
            id = m.id,
            timestampMillis = m.timestampMillis,
            level = m.level.key,
            channelName = m.channelName,
            observerName = m.observerName,
            message = m.message
        )
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long,
    val isDemoModeResponse: Boolean,
    val retryQuestion: String?
) {
    fun toModel() = ChatMessage(
        id = id,
        isUser = isUser,
        text = text,
        timestampMillis = timestampMillis,
        isDemoModeResponse = isDemoModeResponse,
        retryQuestion = retryQuestion
    )

    companion object {
        fun fromModel(m: ChatMessage) = ChatMessageEntity(
            id = m.id,
            isUser = m.isUser,
            text = m.text,
            timestampMillis = m.timestampMillis,
            isDemoModeResponse = m.isDemoModeResponse,
            retryQuestion = m.retryQuestion
        )
    }
}

@Entity(tableName = "receipt_scans")
data class ReceiptScanEntity(
    @PrimaryKey val id: String,
    val merchantOrTitle: String,
    val amount: Double,
    val category: String,
    val note: String,
    val budgetAdvice: String,
    val confidence: String,
    val isDemoMode: Boolean,
    val timestampMillis: Long,
    val imageUri: String?
) {
    fun toModel() = ReceiptScanRecord(
        id = id,
        merchantOrTitle = merchantOrTitle,
        amount = amount,
        category = ExpenseCategory.fromString(category),
        note = note,
        budgetAdvice = budgetAdvice,
        confidence = confidence,
        isDemoMode = isDemoMode,
        timestampMillis = timestampMillis,
        imageUri = imageUri
    )

    companion object {
        fun fromModel(m: ReceiptScanRecord) = ReceiptScanEntity(
            id = m.id,
            merchantOrTitle = m.merchantOrTitle,
            amount = m.amount,
            category = m.category.label,
            note = m.note,
            budgetAdvice = m.budgetAdvice,
            confidence = m.confidence,
            isDemoMode = m.isDemoMode,
            timestampMillis = m.timestampMillis,
            imageUri = m.imageUri
        )
    }
}

@Entity(tableName = "saver_spots")
data class SaverSpotEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val usualPrice: Double,
    val spotPrice: Double,
    val tips: String,
    val authorName: String,
    val authorUserId: String? = null,
    val photoUri: String? = null,
    val isVerifiedDeal: Boolean,
    val helpfulCount: Int,
    val isHelpfulByMe: Boolean,
    val createdAtMillis: Long
) {
    fun toModel() = SaverSpot(
        id = id,
        title = title,
        category = SpotCategory.fromString(category),
        locationLabel = locationLabel,
        latitude = latitude,
        longitude = longitude,
        usualPrice = usualPrice,
        spotPrice = spotPrice,
        tips = tips,
        authorName = authorName,
        authorUserId = authorUserId,
        photoUri = photoUri,
        isVerifiedDeal = isVerifiedDeal,
        helpfulCount = helpfulCount,
        isHelpfulByMe = isHelpfulByMe,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromModel(m: SaverSpot) = SaverSpotEntity(
            id = m.id,
            title = m.title,
            category = m.category.label,
            locationLabel = m.locationLabel,
            latitude = m.latitude,
            longitude = m.longitude,
            usualPrice = m.usualPrice,
            spotPrice = m.spotPrice,
            tips = m.tips,
            authorName = m.authorName,
            authorUserId = m.authorUserId,
            photoUri = m.photoUri,
            isVerifiedDeal = m.isVerifiedDeal,
            helpfulCount = m.helpfulCount,
            isHelpfulByMe = m.isHelpfulByMe,
            createdAtMillis = m.createdAtMillis
        )
    }
}

@Entity(tableName = "users")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val passwordSalt: String,
    val passwordHash: String,
    val securityQuestion: String,
    val securityAnswerHash: String,
    val createdAtMillis: Long,
    val isAdmin: Boolean = false,
    val bio: String = "",
    val schoolOrCity: String = "",
    val avatarPhotoPath: String? = null
) {
    fun toModel() = UserAccount(
        id = id,
        fullName = fullName,
        email = email,
        securityQuestion = securityQuestion,
        createdAtMillis = createdAtMillis,
        isAdmin = isAdmin,
        bio = bio,
        schoolOrCity = schoolOrCity,
        avatarPhotoPath = avatarPhotoPath
    )
}

@Entity(tableName = "spot_comments")
data class SpotCommentEntity(
    @PrimaryKey val id: String,
    val spotId: String,
    val authorUserId: String,
    val authorName: String,
    val authorIsAdmin: Boolean = false,
    val text: String,
    val createdAtMillis: Long
) {
    fun toModel() = SpotComment(
        id = id,
        spotId = spotId,
        authorUserId = authorUserId,
        authorName = authorName,
        authorIsAdmin = authorIsAdmin,
        text = text,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromModel(m: SpotComment) = SpotCommentEntity(
            id = m.id,
            spotId = m.spotId,
            authorUserId = m.authorUserId,
            authorName = m.authorName,
            authorIsAdmin = m.authorIsAdmin,
            text = m.text,
            createdAtMillis = m.createdAtMillis
        )
    }
}

@Dao
interface KiponDao {
    @Query("SELECT * FROM expenses ORDER BY timestampMillis DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(item: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpenses(items: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: String)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Query("SELECT * FROM quick_presets")
    fun observePresets(): Flow<List<QuickPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreset(item: QuickPresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPresets(items: List<QuickPresetEntity>)

    @Query("DELETE FROM quick_presets WHERE id = :id")
    suspend fun deletePreset(id: String)

    @Query("DELETE FROM quick_presets")
    suspend fun clearPresets()

    @Query("SELECT * FROM split_bills ORDER BY createdAtMillis DESC")
    fun observeSplits(): Flow<List<SplitBillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSplit(item: SplitBillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSplits(items: List<SplitBillEntity>)

    @Query("DELETE FROM split_bills WHERE id = :id")
    suspend fun deleteSplit(id: String)

    @Query("DELETE FROM split_bills")
    suspend fun clearSplits()

    @Query("SELECT * FROM alert_logs ORDER BY timestampMillis DESC LIMIT 40")
    fun observeAlerts(): Flow<List<AlertLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(items: List<AlertLogEntity>)

    @Query("DELETE FROM alert_logs")
    suspend fun clearAlerts()

    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatMessage(item: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteChatMessage(id: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatMessages()

    @Query("SELECT * FROM receipt_scans ORDER BY timestampMillis DESC LIMIT 20")
    fun observeReceiptScans(): Flow<List<ReceiptScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceiptScan(item: ReceiptScanEntity)

    @Query("DELETE FROM receipt_scans")
    suspend fun clearReceiptScans()

    @Query("SELECT * FROM saver_spots ORDER BY createdAtMillis DESC")
    fun observeSaverSpots(): Flow<List<SaverSpotEntity>>

    @Query("SELECT COUNT(*) FROM saver_spots")
    suspend fun countSaverSpots(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaverSpot(item: SaverSpotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaverSpots(items: List<SaverSpotEntity>)

    @Query("DELETE FROM saver_spots WHERE id = :id")
    suspend fun deleteSaverSpot(id: String)

    @Query("DELETE FROM saver_spots")
    suspend fun clearSaverSpots()

    @Query("SELECT * FROM users ORDER BY createdAtMillis ASC")
    fun observeUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findUserByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findUserById(id: String): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserAccountEntity)

    @Query("SELECT * FROM spot_comments ORDER BY createdAtMillis ASC")
    fun observeSpotComments(): Flow<List<SpotCommentEntity>>

    @Query("SELECT COUNT(*) FROM spot_comments")
    suspend fun countSpotComments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpotComment(comment: SpotCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpotComments(comments: List<SpotCommentEntity>)

    @Query("DELETE FROM spot_comments WHERE id = :id")
    suspend fun deleteSpotComment(id: String)

    @Query("DELETE FROM spot_comments WHERE spotId = :spotId")
    suspend fun deleteCommentsForSpot(spotId: String)

    @Query("DELETE FROM spot_comments")
    suspend fun clearSpotComments()
}

@Database(
    entities = [
        ExpenseEntity::class,
        QuickPresetEntity::class,
        SplitBillEntity::class,
        AlertLogEntity::class,
        ChatMessageEntity::class,
        ReceiptScanEntity::class,
        SaverSpotEntity::class,
        UserAccountEntity::class,
        SpotCommentEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class KiponDatabase : RoomDatabase() {
    abstract fun kiponDao(): KiponDao

    companion object {
        @Volatile
        private var INSTANCE: KiponDatabase? = null

        fun getInstance(context: Context): KiponDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KiponDatabase::class.java,
                    "kipon_local.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
