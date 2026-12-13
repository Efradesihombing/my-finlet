package com.myfinlet.app.data

import android.content.Context
import com.myfinlet.app.model.*

class FinletLocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("my_finlet_local_v1", Context.MODE_PRIVATE)

    fun loadSnapshot(): FinletSnapshot? {
        val decodedCards = FinletJsonCodec.decodeCards(prefs.getString(KEY_CARDS, null)) ?: return null
        val decodedTx = FinletJsonCodec.decodeTransactions(prefs.getString(KEY_TX, null))
            ?: DemoTransactionProvider.getDemoTransactions(decodedCards)
        val decodedBudgets = FinletJsonCodec.decodeBudgets(prefs.getString(KEY_BUDGETS, null))
            ?: DefaultBudgetsProvider.defaultBudgets()
        val streak = prefs.getInt(KEY_STREAK, 37)
        val rate = prefs.getLong(KEY_JPY_RATE, 105L).coerceAtLeast(1L)

        return FinletSnapshot(
            cards = decodedCards,
            transactions = decodedTx,
            budgets = decodedBudgets,
            streakCount = streak,
            jpyToIdrRate = rate
        )
    }

    fun saveSnapshot(
        cards: List<FinletCard>,
        transactions: List<FinletTransaction>,
        budgets: List<CategoryBudget>,
        streakCount: Int,
        jpyToIdrRate: Long
    ) {
        prefs.edit()
            .putString(KEY_CARDS, FinletJsonCodec.encodeCards(cards))
            .putString(KEY_TX, FinletJsonCodec.encodeTransactions(transactions))
            .putString(KEY_BUDGETS, FinletJsonCodec.encodeBudgets(budgets))
            .putInt(KEY_STREAK, streakCount)
            .putLong(KEY_JPY_RATE, jpyToIdrRate.coerceAtLeast(1L))
            .apply()
    }

    fun resetToDemo() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_CARDS = "cards_json"
        private const val KEY_TX = "transactions_json"
        private const val KEY_BUDGETS = "budgets_json"
        private const val KEY_STREAK = "streak_count"
        private const val KEY_JPY_RATE = "jpy_to_idr_rate"
    }
} 
