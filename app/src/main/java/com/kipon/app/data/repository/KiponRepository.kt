package com.kipon.app.data.repository

import com.kipon.app.data.engine.AuthSecurity
import com.kipon.app.data.local.AlertLogEntity
import com.kipon.app.data.local.ChatMessageEntity
import com.kipon.app.data.local.ExpenseEntity
import com.kipon.app.data.local.KiponDao
import com.kipon.app.data.local.KiponPreferences
import com.kipon.app.data.local.QuickPresetEntity
import com.kipon.app.data.local.ReceiptScanEntity
import com.kipon.app.data.local.SaverSpotEntity
import com.kipon.app.data.local.SplitBillEntity
import com.kipon.app.data.local.SpotCommentEntity
import com.kipon.app.data.local.UserAccountEntity
import com.kipon.app.data.model.BudgetAlertLog
import com.kipon.app.data.model.BudgetCycle
import com.kipon.app.data.model.ChatMessage
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.QuickPreset
import com.kipon.app.data.model.ReceiptScanRecord
import com.kipon.app.data.model.RecoveryAccountInfo
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SeedData
import com.kipon.app.data.model.SplitBill
import com.kipon.app.data.model.SpotComment
import com.kipon.app.data.model.UserAccount
import com.kipon.app.data.model.UserLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class KiponRepository(
    private val dao: KiponDao,
    private val prefs: KiponPreferences
) {
    val isDark: Flow<Boolean> = prefs.isDarkFlow
    val budgetCycle: Flow<BudgetCycle> = prefs.budgetCycleFlow
    val userLocation: Flow<UserLocation> = prefs.locationFlow
    val apiKey: Flow<String> = prefs.apiKeyFlow
    val forceDemoMode: Flow<Boolean> = prefs.forceDemoModeFlow
    val reducedMotion: Flow<Boolean> = prefs.reducedMotionFlow
    val hideBalances: Flow<Boolean> = prefs.hideBalancesFlow

    val expenses: Flow<List<ExpenseEntry>> = dao.observeExpenses().map { list -> list.map { it.toModel() } }
    val presets: Flow<List<QuickPreset>> = dao.observePresets().map { list -> list.map { it.toModel() } }
    val splits: Flow<List<SplitBill>> = dao.observeSplits().map { list -> list.map { it.toModel() } }
    val alerts: Flow<List<BudgetAlertLog>> = dao.observeAlerts().map { list -> list.map { it.toModel() } }
    val chatMessages: Flow<List<ChatMessage>> = dao.observeChatMessages().map { list -> list.map { it.toModel() } }
    val receiptScans: Flow<List<ReceiptScanRecord>> = dao.observeReceiptScans().map { list -> list.map { it.toModel() } }
    val saverSpots: Flow<List<SaverSpot>> = dao.observeSaverSpots().map { list -> list.map { it.toModel() } }
    val spotComments: Flow<List<SpotComment>> = dao.observeSpotComments().map { list -> list.map { it.toModel() } }
    val registeredUsers: Flow<List<UserAccount>> = dao.observeUsers().map { list -> list.map { it.toModel() } }

    val currentUser: Flow<UserAccount?> = combine(
        prefs.loggedInUserIdFlow,
        dao.observeUsers()
    ) { activeId, users ->
        if (activeId.isNullOrBlank()) null
        else users.firstOrNull { it.id == activeId }?.toModel()
    }

    suspend fun ensureSeeded() {
        if (!prefs.isSeeded()) {
            resetToSampleData()
            prefs.markSeeded()
        } else if (dao.countSaverSpots() == 0) {
            dao.upsertSaverSpots(SeedData.defaultSaverSpots().map(SaverSpotEntity::fromModel))
        }
        if (dao.countSpotComments() == 0) {
            dao.upsertSpotComments(SeedData.defaultSpotComments().map(SpotCommentEntity::fromModel))
        }
        ensureDefaultAccountsExist()
    }

    private suspend fun ensureDefaultAccountsExist() {
        // 1. Always ensure official Admin account exists with admin privileges
        val adminEmail = ADMIN_EMAIL
        val existingAdmin = dao.findUserByEmail(adminEmail)
        if (existingAdmin == null) {
            val salt = AuthSecurity.generateSaltHex()
            dao.upsertUser(
                UserAccountEntity(
                    id = "usr-admin-russel",
                    fullName = "Russel Toroctocon",
                    email = adminEmail,
                    passwordSalt = salt,
                    passwordHash = AuthSecurity.hashSecret("Admin@Kipon2026", salt),
                    securityQuestion = AuthSecurity.SECURITY_QUESTIONS[1],
                    securityAnswerHash = AuthSecurity.hashSecret(AuthSecurity.normalizeAnswer("dorsu"), salt),
                    createdAtMillis = System.currentTimeMillis() - 10_000L,
                    isAdmin = true,
                    bio = "Kipon Admin · Community Moderator",
                    schoolOrCity = "DOrSU · Mati City"
                )
            )
        } else if (!existingAdmin.isAdmin) {
            dao.upsertUser(existingAdmin.copy(isAdmin = true))
        }

        // 2. Ensure demo student account exists for non-admin testing
        if (dao.findUserByEmail("student@kipon.app") == null) {
            val salt = AuthSecurity.generateSaltHex()
            dao.upsertUser(
                UserAccountEntity(
                    id = "usr-demo-student",
                    fullName = "Demo Student",
                    email = "student@kipon.app",
                    passwordSalt = salt,
                    passwordHash = AuthSecurity.hashSecret("kipon2026", salt),
                    securityQuestion = AuthSecurity.SECURITY_QUESTIONS.first(),
                    securityAnswerHash = AuthSecurity.hashSecret(AuthSecurity.normalizeAnswer("tapsilog"), salt),
                    createdAtMillis = System.currentTimeMillis(),
                    isAdmin = false
                )
            )
        }
    }

    companion object {
        const val ADMIN_EMAIL = "russel.toroctocon@dorsu.edu.ph"
    }

    suspend fun resetToSampleData() {
        prefs.saveCycle(SeedData.DEFAULT_CYCLE)
        dao.clearExpenses()
        dao.upsertExpenses(SeedData.defaultExpenses().map(ExpenseEntity::fromModel))
        dao.clearPresets()
        dao.upsertPresets(SeedData.DEFAULT_PRESETS.map(QuickPresetEntity::fromModel))
        dao.clearSplits()
        dao.upsertSplits(SeedData.defaultSplits().map(SplitBillEntity::fromModel))
        dao.clearAlerts()
        dao.insertAlerts(SeedData.defaultAlerts().map(AlertLogEntity::fromModel))
        dao.clearChatMessages()
        dao.upsertChatMessage(ChatMessageEntity.fromModel(SeedData.defaultWelcomeMessage()))
        dao.clearSaverSpots()
        dao.upsertSaverSpots(SeedData.defaultSaverSpots().map(SaverSpotEntity::fromModel))
        dao.clearSpotComments()
        dao.upsertSpotComments(SeedData.defaultSpotComments().map(SpotCommentEntity::fromModel))
    }

    suspend fun setDarkMode(isDark: Boolean) = prefs.setDarkMode(isDark)
    suspend fun setReducedMotion(enabled: Boolean) = prefs.setReducedMotion(enabled)
    suspend fun setHideBalances(enabled: Boolean) = prefs.setHideBalances(enabled)
    suspend fun updateCycle(cycle: BudgetCycle) = prefs.saveCycle(cycle)
    suspend fun updateLocation(location: UserLocation) = prefs.saveLocation(location)
    suspend fun saveApiKey(key: String) = prefs.saveApiKey(key)
    suspend fun setForceDemoMode(enabled: Boolean) = prefs.setForceDemoMode(enabled)

    suspend fun upsertExpense(entry: ExpenseEntry) = dao.upsertExpense(ExpenseEntity.fromModel(entry))
    suspend fun deleteExpense(id: String) = dao.deleteExpense(id)

    suspend fun addPreset(preset: QuickPreset) = dao.upsertPreset(QuickPresetEntity.fromModel(preset))
    suspend fun deletePreset(id: String) = dao.deletePreset(id)

    suspend fun upsertSplit(split: SplitBill) = dao.upsertSplit(SplitBillEntity.fromModel(split))
    suspend fun deleteSplit(id: String) = dao.deleteSplit(id)

    suspend fun addAlerts(logs: List<BudgetAlertLog>) {
        if (logs.isNotEmpty()) {
            dao.insertAlerts(logs.map(AlertLogEntity::fromModel))
        }
    }

    suspend fun upsertChatMessage(message: ChatMessage) = dao.upsertChatMessage(ChatMessageEntity.fromModel(message))
    suspend fun deleteChatMessage(id: String) = dao.deleteChatMessage(id)
    suspend fun resetChat() {
        dao.clearChatMessages()
        dao.upsertChatMessage(ChatMessageEntity.fromModel(SeedData.defaultWelcomeMessage()))
    }

    suspend fun addReceiptScan(record: ReceiptScanRecord) = dao.insertReceiptScan(ReceiptScanEntity.fromModel(record))

    suspend fun upsertSaverSpot(spot: SaverSpot) = dao.upsertSaverSpot(SaverSpotEntity.fromModel(spot))
    suspend fun deleteSaverSpot(id: String) {
        dao.deleteSaverSpot(id)
        dao.deleteCommentsForSpot(id)
    }

    suspend fun addSpotComment(comment: SpotComment) = dao.upsertSpotComment(SpotCommentEntity.fromModel(comment))
    suspend fun deleteSpotComment(id: String) = dao.deleteSpotComment(id)

    suspend fun updateUserProfile(
        userId: String,
        fullName: String,
        bio: String,
        schoolOrCity: String,
        avatarPhotoPath: String?
    ): Result<UserAccount> {
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        }
        val entity = dao.findUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        val updated = entity.copy(
            fullName = cleanName,
            bio = bio.trim(),
            schoolOrCity = schoolOrCity.trim(),
            avatarPhotoPath = avatarPhotoPath ?: entity.avatarPhotoPath
        )
        dao.upsertUser(updated)
        return Result.success(updated.toModel())
    }

    suspend fun changePassword(
        userId: String,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val entity = dao.findUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        if (!AuthSecurity.verifySecret(currentPassword, entity.passwordSalt, entity.passwordHash)) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        val updated = entity.copy(
            passwordHash = AuthSecurity.hashSecret(newPassword, entity.passwordSalt)
        )
        dao.upsertUser(updated)
        return Result.success(Unit)
    }

    suspend fun updateSecurityQuestion(
        userId: String,
        question: String,
        answer: String
    ): Result<Unit> {
        val cleanAns = AuthSecurity.normalizeAnswer(answer)
        if (cleanAns.length < 2) {
            return Result.failure(IllegalArgumentException("Enter a valid recovery answer (at least 2 characters)."))
        }
        val entity = dao.findUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        val updated = entity.copy(
            securityQuestion = question.ifBlank { AuthSecurity.SECURITY_QUESTIONS.first() },
            securityAnswerHash = AuthSecurity.hashSecret(cleanAns, entity.passwordSalt)
        )
        dao.upsertUser(updated)
        return Result.success(Unit)
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String
    ): Result<UserAccount> {
        val cleanName = fullName.trim()
        val cleanEmail = AuthSecurity.normalizeEmail(email)
        val cleanAnswer = AuthSecurity.normalizeAnswer(securityAnswer)

        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (!AuthSecurity.isValidEmail(cleanEmail)) return Result.failure(IllegalArgumentException("Enter a valid email address."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        if (cleanAnswer.length < 2) return Result.failure(IllegalArgumentException("Please answer your security question for password recovery."))

        if (dao.findUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists. Try signing in or reset your password."))
        }

        val salt = AuthSecurity.generateSaltHex()
        val entity = UserAccountEntity(
            id = "usr-${UUID.randomUUID()}",
            fullName = cleanName,
            email = cleanEmail,
            passwordSalt = salt,
            passwordHash = AuthSecurity.hashSecret(password, salt),
            securityQuestion = securityQuestion.ifBlank { AuthSecurity.SECURITY_QUESTIONS.first() },
            securityAnswerHash = AuthSecurity.hashSecret(cleanAnswer, salt),
            createdAtMillis = System.currentTimeMillis(),
            isAdmin = cleanEmail.equals(ADMIN_EMAIL, ignoreCase = true)
        )
        dao.upsertUser(entity)
        prefs.setLoggedInUserId(entity.id)
        return Result.success(entity.toModel())
    }

    suspend fun loginUser(email: String, password: String): Result<UserAccount> {
        val cleanEmail = AuthSecurity.normalizeEmail(email)
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both your email and password."))
        }
        val entity = dao.findUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for that email. Create an account first."))
        if (!AuthSecurity.verifySecret(password, entity.passwordSalt, entity.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Use Forgot Password if you need to reset it."))
        }
        prefs.setLoggedInUserId(entity.id)
        return Result.success(entity.toModel())
    }

    suspend fun logoutUser() {
        prefs.setLoggedInUserId(null)
    }

    suspend fun lookupUserForRecovery(email: String): Result<RecoveryAccountInfo> {
        val cleanEmail = AuthSecurity.normalizeEmail(email)
        if (!AuthSecurity.isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter the email address linked to your account."))
        }
        val entity = dao.findUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No Kipon account found for $cleanEmail."))
        return Result.success(
            RecoveryAccountInfo(
                userId = entity.id,
                fullName = entity.fullName,
                email = entity.email,
                securityQuestion = entity.securityQuestion
            )
        )
    }

    suspend fun verifySecurityAnswer(email: String, answer: String): Boolean {
        val entity = dao.findUserByEmail(AuthSecurity.normalizeEmail(email)) ?: return false
        return AuthSecurity.verifySecret(
            AuthSecurity.normalizeAnswer(answer),
            entity.passwordSalt,
            entity.securityAnswerHash
        )
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<UserAccount> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val entity = dao.findUserByEmail(AuthSecurity.normalizeEmail(email))
            ?: return Result.failure(IllegalArgumentException("Account not found."))
        val updated = entity.copy(
            passwordHash = AuthSecurity.hashSecret(newPassword, entity.passwordSalt)
        )
        dao.upsertUser(updated)
        prefs.setLoggedInUserId(updated.id)
        return Result.success(updated.toModel())
    }
}
