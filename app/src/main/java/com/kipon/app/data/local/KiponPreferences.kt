package com.kipon.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kipon.app.BuildConfig
import com.kipon.app.data.model.BudgetCycle
import com.kipon.app.data.model.BudgetStrategyId
import com.kipon.app.data.model.NotificationChannelId
import com.kipon.app.data.model.ObserverId
import com.kipon.app.data.model.SeedData
import com.kipon.app.data.model.UserLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kiponDataStore: DataStore<Preferences> by preferencesDataStore(name = "kipon_prefs")

class KiponPreferences(private val context: Context) {

    private object Keys {
        val SEEDED = booleanPreferencesKey("seeded_v1")
        val IS_DARK = booleanPreferencesKey("is_dark_mode")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val TOTAL_ALLOWANCE = doublePreferencesKey("total_allowance")
        val FIXED_BILLS = doublePreferencesKey("fixed_bills")
        val SAVINGS_TARGET = doublePreferencesKey("savings_target")
        val CYCLE_DAYS = intPreferencesKey("cycle_days")
        val CURRENT_DAY_INDEX = intPreferencesKey("current_day_index")
        val STRATEGY_ID = stringPreferencesKey("strategy_id")
        val NOTIFICATION_CHANNEL = stringPreferencesKey("notification_channel")
        val OBSERVERS = stringSetPreferencesKey("subscribed_observers")

        val LOC_COUNTRY_CODE = stringPreferencesKey("loc_country_code")
        val LOC_COUNTRY_NAME = stringPreferencesKey("loc_country_name")
        val LOC_STATE_NAME = stringPreferencesKey("loc_state_name")
        val LOC_CITY_NAME = stringPreferencesKey("loc_city_name")
        val LOC_LAT = doublePreferencesKey("loc_lat")
        val LOC_LON = doublePreferencesKey("loc_lon")

        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val FORCE_DEMO_MODE = booleanPreferencesKey("force_demo_mode")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
    }

    val isDarkFlow: Flow<Boolean> = context.kiponDataStore.data.map { prefs ->
        prefs[Keys.IS_DARK] ?: true
    }

    val budgetCycleFlow: Flow<BudgetCycle> = context.kiponDataStore.data.map { prefs ->
        val default = SeedData.DEFAULT_CYCLE
        val obsStrings = prefs[Keys.OBSERVERS]
        val observers = obsStrings?.mapNotNull { ObserverId.fromKey(it) }?.toSet()
            ?: default.subscribedObservers
        BudgetCycle(
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: default.currencySymbol,
            totalAllowance = prefs[Keys.TOTAL_ALLOWANCE] ?: default.totalAllowance,
            fixedBills = prefs[Keys.FIXED_BILLS] ?: default.fixedBills,
            savingsTarget = prefs[Keys.SAVINGS_TARGET] ?: default.savingsTarget,
            cycleDays = prefs[Keys.CYCLE_DAYS] ?: default.cycleDays,
            currentDayIndex = prefs[Keys.CURRENT_DAY_INDEX] ?: default.currentDayIndex,
            strategyId = BudgetStrategyId.fromKey(prefs[Keys.STRATEGY_ID] ?: default.strategyId.key),
            notificationChannel = NotificationChannelId.fromKey(
                prefs[Keys.NOTIFICATION_CHANNEL] ?: default.notificationChannel.key
            ),
            subscribedObservers = observers
        )
    }

    val locationFlow: Flow<UserLocation> = context.kiponDataStore.data.map { prefs ->
        val default = SeedData.DEFAULT_LOCATION
        UserLocation(
            countryCode = prefs[Keys.LOC_COUNTRY_CODE] ?: default.countryCode,
            countryName = prefs[Keys.LOC_COUNTRY_NAME] ?: default.countryName,
            stateName = prefs[Keys.LOC_STATE_NAME] ?: default.stateName,
            cityName = prefs[Keys.LOC_CITY_NAME] ?: default.cityName,
            latitude = prefs[Keys.LOC_LAT] ?: default.latitude,
            longitude = prefs[Keys.LOC_LON] ?: default.longitude
        )
    }

    val apiKeyFlow: Flow<String> = context.kiponDataStore.data.map { prefs ->
        val saved = prefs[Keys.GEMINI_API_KEY]?.trim().orEmpty()
        saved.ifEmpty { BuildConfig.GEMINI_API_KEY.trim() }
    }

    val forceDemoModeFlow: Flow<Boolean> = context.kiponDataStore.data.map { prefs ->
        prefs[Keys.FORCE_DEMO_MODE] ?: false
    }

    val loggedInUserIdFlow: Flow<String?> = context.kiponDataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it.isNotBlank() }
    }

    val reducedMotionFlow: Flow<Boolean> = context.kiponDataStore.data.map { prefs ->
        prefs[Keys.REDUCED_MOTION] ?: false
    }

    val hideBalancesFlow: Flow<Boolean> = context.kiponDataStore.data.map { prefs ->
        prefs[Keys.HIDE_BALANCES] ?: false
    }

    suspend fun isSeeded(): Boolean = context.kiponDataStore.data.first()[Keys.SEEDED] ?: false

    suspend fun markSeeded() {
        context.kiponDataStore.edit { it[Keys.SEEDED] = true }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.kiponDataStore.edit { it[Keys.IS_DARK] = isDark }
    }

    suspend fun saveCycle(cycle: BudgetCycle) {
        context.kiponDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = cycle.currencySymbol
            prefs[Keys.TOTAL_ALLOWANCE] = cycle.totalAllowance
            prefs[Keys.FIXED_BILLS] = cycle.fixedBills
            prefs[Keys.SAVINGS_TARGET] = cycle.savingsTarget
            prefs[Keys.CYCLE_DAYS] = cycle.cycleDays
            prefs[Keys.CURRENT_DAY_INDEX] = cycle.currentDayIndex
            prefs[Keys.STRATEGY_ID] = cycle.strategyId.key
            prefs[Keys.NOTIFICATION_CHANNEL] = cycle.notificationChannel.key
            prefs[Keys.OBSERVERS] = cycle.subscribedObservers.map { it.key }.toSet()
        }
    }

    suspend fun saveLocation(loc: UserLocation) {
        context.kiponDataStore.edit { prefs ->
            prefs[Keys.LOC_COUNTRY_CODE] = loc.countryCode
            prefs[Keys.LOC_COUNTRY_NAME] = loc.countryName
            prefs[Keys.LOC_STATE_NAME] = loc.stateName
            prefs[Keys.LOC_CITY_NAME] = loc.cityName
            prefs[Keys.LOC_LAT] = loc.latitude
            prefs[Keys.LOC_LON] = loc.longitude
        }
    }

    suspend fun saveApiKey(key: String) {
        context.kiponDataStore.edit { it[Keys.GEMINI_API_KEY] = key.trim() }
    }

    suspend fun setForceDemoMode(enabled: Boolean) {
        context.kiponDataStore.edit { it[Keys.FORCE_DEMO_MODE] = enabled }
    }

    suspend fun setLoggedInUserId(userId: String?) {
        context.kiponDataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.kiponDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setHideBalances(enabled: Boolean) {
        context.kiponDataStore.edit { it[Keys.HIDE_BALANCES] = enabled }
    }
}
