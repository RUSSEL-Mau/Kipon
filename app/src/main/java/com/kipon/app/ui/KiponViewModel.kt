package com.kipon.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kipon.app.KiponApplication
import com.kipon.app.data.ai.GeminiClient
import com.kipon.app.data.ai.ImageOptimizer
import com.kipon.app.data.engine.BudgetEngine
import com.kipon.app.data.engine.DailyBudgetBreakdown
import com.kipon.app.data.engine.SeasonEngine
import com.kipon.app.data.engine.SeasonId
import com.kipon.app.data.model.BudgetAlertLog
import com.kipon.app.data.model.BudgetCycle
import com.kipon.app.data.model.ChatMessage
import com.kipon.app.data.model.ExpenseCategory
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.QuickPreset
import com.kipon.app.data.model.ReceiptScanRecord
import com.kipon.app.data.model.RecoveryAccountInfo
import com.kipon.app.data.model.SaverSpot
import com.kipon.app.data.model.SeedData
import com.kipon.app.data.model.SmartCycleBrief
import com.kipon.app.data.model.SplitBill
import com.kipon.app.data.model.SplitParticipant
import com.kipon.app.data.model.SpotCategory
import com.kipon.app.data.model.SpotComment
import com.kipon.app.data.model.UserAccount
import com.kipon.app.data.model.UserLocation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class KiponUiState(
    val isDark: Boolean = true,
    val liveDate: LocalDate = LocalDate.now(),
    val location: UserLocation = SeedData.DEFAULT_LOCATION,
    val seasonId: SeasonId = SeasonEngine.detectAutomaticSeason(LocalDate.now(), SeedData.DEFAULT_LOCATION.latitude),
    val cycle: BudgetCycle = SeedData.DEFAULT_CYCLE,
    val expenses: List<ExpenseEntry> = emptyList(),
    val presets: List<QuickPreset> = emptyList(),
    val splits: List<SplitBill> = emptyList(),
    val alerts: List<BudgetAlertLog> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val receiptScans: List<ReceiptScanRecord> = emptyList(),
    val saverSpots: List<SaverSpot> = emptyList(),
    val spotComments: List<SpotComment> = emptyList(),
    val currentUser: UserAccount? = null,
    val registeredUsers: List<UserAccount> = emptyList(),
    val reducedMotion: Boolean = false,
    val hideBalances: Boolean = false,
    val breakdown: DailyBudgetBreakdown = BudgetEngine.compute(SeedData.DEFAULT_CYCLE, emptyList()),
    val dailyBurnRate: Double = 0.0,
    val projectedCycleFinish: Double = 0.0,
    val pendingSplitTotal: Double = 0.0,
    val pendingParticipantsCount: Int = 0,
    val apiKey: String = "",
    val forceDemoMode: Boolean = false
) {
    val isLiveAiActive: Boolean
        get() = apiKey.isNotBlank() && !forceDemoMode
}

class KiponViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as KiponApplication).repository
    private val gemini = GeminiClient()

    private val _activeToast = MutableStateFlow<String?>(null)
    val activeToast: StateFlow<String?> = _activeToast.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isScanningReceipt = MutableStateFlow(false)
    val isScanningReceipt: StateFlow<Boolean> = _isScanningReceipt.asStateFlow()

    private val _lastScanPreview = MutableStateFlow<ReceiptScanRecord?>(null)
    val lastScanPreview: StateFlow<ReceiptScanRecord?> = _lastScanPreview.asStateFlow()

    private val _smartBrief = MutableStateFlow<SmartCycleBrief?>(null)
    val smartBrief: StateFlow<SmartCycleBrief?> = _smartBrief.asStateFlow()

    private val _isBriefLoading = MutableStateFlow(false)
    val isBriefLoading: StateFlow<Boolean> = _isBriefLoading.asStateFlow()

    private val _connectionStatus = MutableStateFlow<String?>(null)
    val connectionStatus: StateFlow<String?> = _connectionStatus.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    private val _liveDate = MutableStateFlow(LocalDate.now())

    private val coreDataFlow = combine(
        repo.isDark,
        repo.userLocation,
        repo.budgetCycle,
        repo.expenses,
        repo.presets
    ) { isDark, loc, cycle, expenses, presets ->
        CoreTuple(isDark, loc, cycle, expenses, presets)
    }

    private val secondaryDataFlow = combine(
        repo.splits,
        repo.alerts,
        repo.chatMessages,
        repo.receiptScans,
        repo.apiKey,
        repo.forceDemoMode,
        repo.saverSpots,
        repo.currentUser,
        repo.registeredUsers,
        repo.spotComments,
        repo.reducedMotion,
        repo.hideBalances
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        SecondaryTuple(
            splits = arr[0] as List<SplitBill>,
            alerts = arr[1] as List<BudgetAlertLog>,
            chats = arr[2] as List<ChatMessage>,
            scans = arr[3] as List<ReceiptScanRecord>,
            apiKey = arr[4] as String,
            forceDemo = arr[5] as Boolean,
            spots = arr[6] as List<SaverSpot>,
            currentUser = arr[7] as UserAccount?,
            registeredUsers = arr[8] as List<UserAccount>,
            comments = arr[9] as List<SpotComment>,
            reducedMotion = arr[10] as Boolean,
            hideBalances = arr[11] as Boolean
        )
    }

    val uiState: StateFlow<KiponUiState> = combine(coreDataFlow, secondaryDataFlow, _liveDate) { core, sec, today ->
        val season = SeasonEngine.detectAutomaticSeason(today, core.loc.latitude)
        val breakdown = BudgetEngine.compute(core.cycle, core.expenses, core.cycle.strategyId, today)
        val burn = breakdown.totalSpentCycle / max(1, core.cycle.currentDayIndex)
        val projected = breakdown.netAllowance - burn * max(1, core.cycle.cycleDays)
        val pendingSplits = sec.splits.filter { it.paidByMe }
        val pendingTotal = pendingSplits.sumOf { s -> s.participants.filter { !it.settled }.sumOf { it.share } }
        val pendingCount = pendingSplits.sumOf { s -> s.participants.count { !it.settled } }

        KiponUiState(
            isDark = core.isDark,
            liveDate = today,
            location = core.loc,
            seasonId = season,
            cycle = core.cycle,
            expenses = core.expenses,
            presets = core.presets,
            splits = sec.splits,
            alerts = sec.alerts,
            chatMessages = sec.chats,
            receiptScans = sec.scans,
            saverSpots = sec.spots,
            spotComments = sec.comments,
            currentUser = sec.currentUser,
            registeredUsers = sec.registeredUsers,
            reducedMotion = sec.reducedMotion,
            hideBalances = sec.hideBalances,
            breakdown = breakdown,
            dailyBurnRate = burn,
            projectedCycleFinish = projected,
            pendingSplitTotal = pendingTotal,
            pendingParticipantsCount = pendingCount,
            apiKey = sec.apiKey,
            forceDemoMode = sec.forceDemo
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KiponUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val now = LocalDate.now()
                if (_liveDate.value != now) {
                    _liveDate.value = now
                }
            }
        }
    }

    fun clearToast() {
        _activeToast.value = null
    }

    fun showToast(message: String) {
        _activeToast.value = message
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repo.setDarkMode(!uiState.value.isDark)
        }
    }

    fun setDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            repo.setDarkMode(isDark)
        }
    }

    fun updateLocation(location: UserLocation) {
        viewModelScope.launch {
            repo.updateLocation(location)
            val newSeason = SeasonEngine.detectAutomaticSeason(LocalDate.now(), location.latitude)
            showToast("Location set to ${location.formatCompact()} · ${newSeason.displayName}")
        }
    }

    fun resetLocationAuto() {
        updateLocation(SeasonEngine.detectLocationFromTimezone())
    }

    fun updateCycle(cycle: BudgetCycle) {
        viewModelScope.launch {
            repo.updateCycle(cycle)
        }
    }

    fun saveExpense(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        note: String?,
        existingId: String? = null
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val cleanAmount = (amount * 100.0).roundToInt() / 100.0
            if (existingId != null) {
                val existing = state.expenses.firstOrNull { it.id == existingId }
                val updated = ExpenseEntry(
                    id = existingId,
                    title = title.trim(),
                    amount = cleanAmount,
                    category = category,
                    timestampMillis = existing?.timestampMillis ?: System.currentTimeMillis(),
                    note = note?.trim()?.takeIf { it.isNotEmpty() }
                )
                repo.upsertExpense(updated)
                showToast("Updated ${updated.title}")
                return@launch
            }

            val entry = ExpenseEntry(
                id = "exp-${UUID.randomUUID()}",
                title = title.trim(),
                amount = cleanAmount,
                category = category,
                timestampMillis = System.currentTimeMillis(),
                note = note?.trim()?.takeIf { it.isNotEmpty() }
            )
            repo.upsertExpense(entry)
            val nextList = listOf(entry) + state.expenses
            val nextBreakdown = BudgetEngine.compute(state.cycle, nextList)
            val alerts = BudgetEngine.evaluateExpenseAlerts(state.cycle, entry, nextBreakdown)
            repo.addAlerts(alerts)
            showToast(
                alerts.firstOrNull()?.message
                    ?: "Logged ${entry.title} (${state.cycle.currencySymbol}${String.format(Locale.US, "%.2f", entry.amount)})"
            )
        }
    }

    fun tapPreset(preset: QuickPreset) {
        saveExpense(
            title = preset.label,
            amount = preset.amount,
            category = preset.category,
            note = "Quick Everyday Tap"
        )
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            repo.deleteExpense(id)
            showToast("Expense removed")
        }
    }

    fun addPreset(label: String, amount: Double, category: ExpenseCategory) {
        viewModelScope.launch {
            val clean = (amount * 100.0).roundToInt() / 100.0
            repo.addPreset(
                QuickPreset(
                    id = "pre-${UUID.randomUUID()}",
                    label = label.trim(),
                    amount = clean,
                    category = category
                )
            )
            showToast("Added preset \"$label\"")
        }
    }

    fun deletePreset(id: String) {
        viewModelScope.launch {
            repo.deletePreset(id)
        }
    }

    fun createSplit(title: String, totalAmount: Double, friendNames: List<String>, includeMe: Boolean) {
        viewModelScope.launch {
            val state = uiState.value
            val headCount = if (includeMe) friendNames.size + 1 else friendNames.size
            if (headCount <= 0) return@launch
            val perPerson = ((totalAmount / headCount) * 100.0).roundToInt() / 100.0
            val split = SplitBill(
                id = "spl-${UUID.randomUUID()}",
                title = title.trim(),
                totalAmount = (totalAmount * 100.0).roundToInt() / 100.0,
                paidByMe = true,
                createdAtMillis = System.currentTimeMillis(),
                participants = friendNames.mapIndexed { idx, name ->
                    SplitParticipant(
                        id = "part-${System.currentTimeMillis()}-$idx",
                        name = name.trim(),
                        share = perPerson,
                        settled = false
                    )
                }
            )
            repo.upsertSplit(split)
            val alerts = BudgetEngine.evaluateSplitAlert(state.cycle, split.title, "created", split.totalAmount)
            repo.addAlerts(alerts)
            showToast(alerts.firstOrNull()?.message ?: "Created group split \"${split.title}\"")
        }
    }

    fun toggleSplitParticipant(splitId: String, participantId: String) {
        viewModelScope.launch {
            val state = uiState.value
            val target = state.splits.firstOrNull { it.id == splitId } ?: return@launch
            var newlySettledShare = 0.0
            val updatedParticipants = target.participants.map { p ->
                if (p.id == participantId) {
                    val nextSettled = !p.settled
                    if (nextSettled) newlySettledShare = p.share
                    p.copy(settled = nextSettled)
                } else p
            }
            repo.upsertSplit(target.copy(participants = updatedParticipants))
            if (newlySettledShare > 0.0) {
                val alerts = BudgetEngine.evaluateSplitAlert(state.cycle, target.title, "settled", newlySettledShare)
                repo.addAlerts(alerts)
                alerts.firstOrNull()?.let { showToast(it.message) }
            }
        }
    }

    fun deleteSplit(splitId: String) {
        viewModelScope.launch {
            repo.deleteSplit(splitId)
            showToast("Split deleted")
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repo.resetToSampleData()
            _smartBrief.value = null
            _lastScanPreview.value = null
            showToast("Sample Kipon data restored")
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repo.saveApiKey(key)
            _connectionStatus.value = if (key.isBlank()) {
                "API key cleared — Demo Mode active until a key is added."
            } else {
                "Gemini API key saved securely on-device."
            }
        }
    }

    fun setForceDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            repo.setForceDemoMode(enabled)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            repo.setReducedMotion(enabled)
            showToast(if (enabled) "Reduced Motion enabled" else "Seasonal motion restored")
        }
    }

    fun setHideBalances(enabled: Boolean) {
        viewModelScope.launch {
            repo.setHideBalances(enabled)
            showToast(if (enabled) "Privacy Mode enabled — balances masked" else "Balances visible")
        }
    }

    fun testGeminiConnection(overrideKey: String? = null) {
        val custom = overrideKey?.trim().orEmpty()
        val key = custom.ifEmpty { uiState.value.apiKey.trim() }
        if (key.isBlank()) {
            _connectionStatus.value = "No API key configured yet."
            return
        }
        viewModelScope.launch {
            if (custom.isNotEmpty()) {
                repo.saveApiKey(custom)
            }
            _isTestingConnection.value = true
            _connectionStatus.value = "Testing connection to Gemini API..."
            val res = gemini.testConnection(key)
            _isTestingConnection.value = false
            _connectionStatus.value = res.fold(
                onSuccess = { "Connected! Live Gemini AI is ready." },
                onFailure = { "Connection failed: ${it.message ?: "Check key & internet"}" }
            )
        }
    }

    // Track A: Conversational AI
    fun sendChatQuestion(rawQuestion: String, replaceMessageId: String? = null) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _isChatLoading.value) return

        viewModelScope.launch {
            _isChatLoading.value = true
            val state = uiState.value

            if (replaceMessageId != null) {
                repo.deleteChatMessage(replaceMessageId)
            } else {
                val userMsg = ChatMessage(
                    id = "u-${UUID.randomUUID()}",
                    isUser = true,
                    text = question,
                    timestampMillis = System.currentTimeMillis()
                )
                repo.upsertChatMessage(userMsg)
            }

            val result = gemini.askCopilot(
                apiKey = state.apiKey,
                forceDemoMode = state.forceDemoMode,
                question = question,
                history = state.chatMessages,
                cycle = state.cycle,
                breakdown = state.breakdown,
                expenses = state.expenses,
                splits = state.splits
            )

            val replyBody = if (result.errorNote != null) {
                "${result.text}\n\n_${result.errorNote}_"
            } else result.text

            val assistantMsg = ChatMessage(
                id = "a-${UUID.randomUUID()}",
                isUser = false,
                text = replyBody,
                timestampMillis = System.currentTimeMillis() + 1,
                isDemoModeResponse = result.isDemoMode,
                retryQuestion = if (result.isDemoMode) question else null
            )
            repo.upsertChatMessage(assistantMsg)
            _isChatLoading.value = false
        }
    }

    fun resetChat() {
        viewModelScope.launch {
            repo.resetChat()
            showToast("Started a fresh Kipon AI chat")
        }
    }

    // Track B: Multimodal Receipt / Meal Vision Scan
    fun scanReceiptImage(uri: Uri, onExtracted: ((ReceiptScanRecord) -> Unit)? = null) {
        viewModelScope.launch {
            _isScanningReceipt.value = true
            val state = uiState.value
            val base64 = ImageOptimizer.prepareJpegBase64(getApplication(), uri)
            if (base64 == null) {
                _isScanningReceipt.value = false
                showToast("Could not read selected image. Try another photo.")
                return@launch
            }

            val result = gemini.scanReceiptOrMeal(
                apiKey = state.apiKey,
                forceDemoMode = state.forceDemoMode,
                jpegBase64 = base64,
                cycle = state.cycle,
                breakdown = state.breakdown
            )

            val record = ReceiptScanRecord(
                id = "scan-${UUID.randomUUID()}",
                merchantOrTitle = result.scan.merchantOrTitle.ifBlank { "Scanned Expense" },
                amount = max(0.0, result.scan.amount),
                category = ExpenseCategory.fromString(result.scan.category),
                note = result.scan.note,
                budgetAdvice = result.scan.budgetAdvice,
                confidence = result.scan.confidence,
                isDemoMode = result.isDemoMode,
                timestampMillis = System.currentTimeMillis(),
                imageUri = uri.toString()
            )
            repo.addReceiptScan(record)
            _lastScanPreview.value = record
            _isScanningReceipt.value = false
            result.errorNote?.let { showToast(it) }
            onExtracted?.invoke(record)
        }
    }

    fun clearScanPreview() {
        _lastScanPreview.value = null
    }

    // Track C: Embedded Process AI Smart Cycle Brief
    fun generateSmartCycleBrief() {
        if (_isBriefLoading.value) return
        viewModelScope.launch {
            _isBriefLoading.value = true
            val state = uiState.value
            _smartBrief.value = gemini.generateSmartCycleBrief(
                apiKey = state.apiKey,
                forceDemoMode = state.forceDemoMode,
                cycle = state.cycle,
                breakdown = state.breakdown,
                expenses = state.expenses,
                splits = state.splits
            )
            _isBriefLoading.value = false
        }
    }

    // Authentication & Password Recovery
    fun loginUser(email: String, password: String, onResult: (Result<UserAccount>) -> Unit) {
        viewModelScope.launch {
            val res = repo.loginUser(email, password)
            res.onSuccess { user -> showToast("Welcome back, ${user.fullName}!") }
            onResult(res)
        }
    }

    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String,
        onResult: (Result<UserAccount>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.registerUser(fullName, email, password, securityQuestion, securityAnswer)
            res.onSuccess { user -> showToast("Account created! Signed in as ${user.fullName}.") }
            onResult(res)
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            repo.logoutUser()
            showToast("Signed out")
        }
    }

    fun lookupRecoveryAccount(email: String, onResult: (Result<RecoveryAccountInfo>) -> Unit) {
        viewModelScope.launch {
            onResult(repo.lookupUserForRecovery(email))
        }
    }

    fun verifyRecoveryAnswer(email: String, answer: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(repo.verifySecurityAnswer(email, answer))
        }
    }

    fun resetPassword(email: String, newPassword: String, onResult: (Result<UserAccount>) -> Unit) {
        viewModelScope.launch {
            val res = repo.resetPassword(email, newPassword)
            res.onSuccess { user -> showToast("Password updated! Signed in as ${user.fullName}.") }
            onResult(res)
        }
    }

    fun postSaverSpot(
        title: String,
        category: SpotCategory,
        locationLabel: String,
        latitude: Double,
        longitude: Double,
        usualPrice: Double,
        spotPrice: Double,
        tips: String,
        photoUri: Uri?
    ) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null) {
                showToast("Sign in first to post a Saver Spot.")
                return@launch
            }
            val savedPhotoPath = photoUri?.let { uri ->
                ImageOptimizer.saveSpotPhoto(getApplication(), uri)
            }
            val spot = SaverSpot(
                id = "spot-${UUID.randomUUID()}",
                title = title.trim(),
                category = category,
                locationLabel = locationLabel.trim(),
                latitude = latitude,
                longitude = longitude,
                usualPrice = (usualPrice * 100.0).roundToInt() / 100.0,
                spotPrice = (spotPrice * 100.0).roundToInt() / 100.0,
                tips = tips.trim(),
                authorName = user.fullName,
                authorUserId = user.id,
                photoUri = savedPhotoPath,
                isVerifiedDeal = user.isAdmin,
                helpfulCount = 1,
                isHelpfulByMe = true,
                createdAtMillis = System.currentTimeMillis()
            )
            repo.upsertSaverSpot(spot)
            showToast("Posted \"${spot.title}\" to Saver Spots!")
        }
    }

    fun toggleSpotHelpful(spotId: String) {
        viewModelScope.launch {
            val spot = uiState.value.saverSpots.firstOrNull { it.id == spotId } ?: return@launch
            val nextVoted = !spot.isHelpfulByMe
            val nextCount = (spot.helpfulCount + if (nextVoted) 1 else -1).coerceAtLeast(0)
            repo.upsertSaverSpot(spot.copy(isHelpfulByMe = nextVoted, helpfulCount = nextCount))
        }
    }

    fun toggleSpotVerified(spotId: String) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null || !user.isAdmin) {
                showToast("Admin access required to verify deals.")
                return@launch
            }
            val spot = uiState.value.saverSpots.firstOrNull { it.id == spotId } ?: return@launch
            val next = !spot.isVerifiedDeal
            repo.upsertSaverSpot(spot.copy(isVerifiedDeal = next))
            showToast(if (next) "Marked \"${spot.title}\" as Verified Deal" else "Removed Verified badge")
        }
    }

    fun deleteSaverSpot(spotId: String) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            val spot = uiState.value.saverSpots.firstOrNull { it.id == spotId } ?: return@launch
            val allowed = user != null && (user.isAdmin || spot.authorUserId == user.id)
            if (!allowed) {
                showToast("Only the account that posted this spot (or Admin) can remove it.")
                return@launch
            }
            repo.deleteSaverSpot(spotId)
            showToast("Spot removed")
        }
    }

    fun postSpotComment(spotId: String, rawText: String) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null) {
                showToast("Sign in first to post a comment.")
                return@launch
            }
            val clean = rawText.trim()
            if (clean.isEmpty()) return@launch
            val comment = SpotComment(
                id = "cmt-${UUID.randomUUID()}",
                spotId = spotId,
                authorUserId = user.id,
                authorName = user.fullName,
                authorIsAdmin = user.isAdmin,
                text = clean,
                createdAtMillis = System.currentTimeMillis()
            )
            repo.addSpotComment(comment)
            showToast("Comment posted")
        }
    }

    fun deleteSpotComment(commentId: String) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            val comment = uiState.value.spotComments.firstOrNull { it.id == commentId } ?: return@launch
            val allowed = user != null && (user.isAdmin || comment.authorUserId == user.id)
            if (!allowed) {
                showToast("Only the author or Admin can delete this comment.")
                return@launch
            }
            repo.deleteSpotComment(commentId)
            showToast("Comment deleted")
        }
    }

    fun updateUserProfile(
        fullName: String,
        bio: String,
        schoolOrCity: String,
        avatarUri: Uri?,
        onResult: (Result<UserAccount>) -> Unit
    ) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null) {
                onResult(Result.failure(IllegalStateException("Sign in first.")))
                return@launch
            }
            val savedPath = avatarUri?.let { uri ->
                ImageOptimizer.saveSpotPhoto(getApplication(), uri, maxLongestEdge = 512)
            }
            val res = repo.updateUserProfile(user.id, fullName, bio, schoolOrCity, savedPath)
            res.onSuccess { showToast("Profile updated!") }
            onResult(res)
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null) {
                onResult(Result.failure(IllegalStateException("Sign in first.")))
                return@launch
            }
            val res = repo.changePassword(user.id, currentPassword, newPassword)
            res.onSuccess { showToast("Password changed successfully!") }
            onResult(res)
        }
    }

    fun updateSecurityQuestion(
        question: String,
        answer: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val user = uiState.value.currentUser
            if (user == null) {
                onResult(Result.failure(IllegalStateException("Sign in first.")))
                return@launch
            }
            val res = repo.updateSecurityQuestion(user.id, question, answer)
            res.onSuccess { showToast("Recovery question updated!") }
            onResult(res)
        }
    }

    fun buildCsvExport(expenses: List<ExpenseEntry>, currencySymbol: String): String {
        val sb = StringBuilder()
        sb.appendLine("Title,Category,Amount ($currencySymbol),Date,Note")
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        for (e in expenses) {
            val safeTitle = e.title.replace("\"", "\"\"")
            val safeNote = (e.note ?: "").replace("\"", "\"\"")
            val dateStr = fmt.format(java.util.Date(e.timestampMillis))
            sb.appendLine("\"$safeTitle\",\"${e.category.label}\",${String.format(Locale.US, "%.2f", e.amount)},\"$dateStr\",\"$safeNote\"")
        }
        return sb.toString()
    }
}

private data class CoreTuple(
    val isDark: Boolean,
    val loc: UserLocation,
    val cycle: BudgetCycle,
    val expenses: List<ExpenseEntry>,
    val presets: List<QuickPreset>
)

private data class SecondaryTuple(
    val splits: List<SplitBill>,
    val alerts: List<BudgetAlertLog>,
    val chats: List<ChatMessage>,
    val scans: List<ReceiptScanRecord>,
    val apiKey: String,
    val forceDemo: Boolean,
    val spots: List<SaverSpot>,
    val currentUser: UserAccount?,
    val registeredUsers: List<UserAccount>,
    val comments: List<SpotComment>,
    val reducedMotion: Boolean,
    val hideBalances: Boolean
)
