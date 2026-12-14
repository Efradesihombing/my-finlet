package com.myfinlet.app.data

import android.content.Context
import com.myfinlet.app.model.*

class FinletLocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("my_finlet_local_v1", Context.MODE_PRIVATE)

    fun loadSnapshot(): FinletSnapshot? {
        val decodedCards = FinletJsonCodec.decodeCards(prefs.getString(KEY_CARDS, null)) ?: return null
        val decodedTx = FinletJsonCodec.decodeTransactions(prefs.getString(KEY_TX, null))
            ?: emptyList()
        val decodedBudgets = FinletJsonCodec.decodeBudgets(prefs.getString(KEY_BUDGETS, null))
            ?: DefaultBudgetsProvider.defaultBudgets()
        val decodedCats = FinletJsonCodec.decodeStringList(prefs.getString(KEY_CATEGORIES, null))
            ?: DefaultBudgetsProvider.defaultCategories()
        val streak = prefs.getInt(KEY_STREAK, 0)
        val rate = prefs.getLong(KEY_JPY_RATE, 105L).coerceAtLeast(1L)
        val lockEnabled = prefs.getBoolean(KEY_LOCK_ENABLED, false)
        val lockPin = prefs.getString(KEY_LOCK_PIN, "").orEmpty()
        val startTab = prefs.getString(KEY_START_TAB, "Home").orEmpty().ifBlank { "Home" }

        return FinletSnapshot(
            cards = decodedCards,
            transactions = decodedTx,
            budgets = decodedBudgets,
            streakCount = streak,
            jpyToIdrRate = rate,
            appLockEnabled = lockEnabled,
            appLockPin = lockPin,
            startTab = startTab,
            customCategories = decodedCats
        )
    }

    fun saveSnapshot(
        cards: List<FinletCard>,
        transactions: List<FinletTransaction>,
        budgets: List<CategoryBudget>,
        streakCount: Int,
        jpyToIdrRate: Long,
        appLockEnabled: Boolean = false,
        appLockPin: String = "",
        startTab: String = "Home",
        customCategories: List<String> = DefaultBudgetsProvider.defaultCategories()
    ) {
        prefs.edit()
            .putString(KEY_CARDS, FinletJsonCodec.encodeCards(cards))
            .putString(KEY_TX, FinletJsonCodec.encodeTransactions(transactions))
            .putString(KEY_BUDGETS, FinletJsonCodec.encodeBudgets(budgets))
            .putString(KEY_CATEGORIES, FinletJsonCodec.encodeStringList(customCategories))
            .putInt(KEY_STREAK, streakCount)
            .putLong(KEY_JPY_RATE, jpyToIdrRate.coerceAtLeast(1L))
            .putBoolean(KEY_LOCK_ENABLED, appLockEnabled)
            .putString(KEY_LOCK_PIN, appLockPin)
            .putString(KEY_START_TAB, startTab)
            .apply()
    }

    fun resetToDemo() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_CARDS = "cards_json"
        private const val KEY_TX = "transactions_json"
        private const val KEY_BUDGETS = "budgets_json"
        private const val KEY_CATEGORIES = "categories_json"
        private const val KEY_STREAK = "streak_count"
        private const val KEY_JPY_RATE = "jpy_to_idr_rate"
        private const val KEY_LOCK_ENABLED = "app_lock_enabled"
        private const val KEY_LOCK_PIN = "app_lock_pin"
        private const val KEY_START_TAB = "start_tab"
    }
} 
