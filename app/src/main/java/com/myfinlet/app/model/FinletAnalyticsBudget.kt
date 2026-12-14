package com.myfinlet.app.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

data class CategoryBudget(
    val categoryTag: String,
    val monthlyLimitIdr: Long
)

data class FinletSnapshot(
    val cards: List<FinletCard>,
    val transactions: List<FinletTransaction>,
    val budgets: List<CategoryBudget>,
    val streakCount: Int,
    val jpyToIdrRate: Long,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val startTab: String = "Home",
    val customCategories: List<String> = emptyList()
)

object DefaultBudgetsProvider {
    fun defaultBudgets(): List<CategoryBudget> = listOf(
        CategoryBudget("Makanan", 2_500_000L),
        CategoryBudget("Transport", 1_200_000L),
        CategoryBudget("Tagihan", 2_000_000L),
        CategoryBudget("Belanja", 2_000_000L),
        CategoryBudget("Umum", 1_500_000L)
    )

    fun defaultCategories(): List<String> = listOf(
        "Makanan",
        "Transport",
        "Tagihan",
        "Belanja",
        "Tabungan",
        "Umum"
    )
}

object FinletJsonCodec {
    fun encodeCards(cards: List<FinletCard>): String {
        val arr = JSONArray()
        cards.forEach { card ->
            val obj = JSONObject().apply {
                put("id", card.id)
                put("bankOrProvider", card.bankOrProvider)
                put("cardName", card.cardName)
                put("subtitle", card.subtitle)
                put("category", card.category.name)
                put("currency", card.currency.name)
                put("availableBalance", card.availableBalance)
                put("creditLimit", card.creditLimit)
                put("primaryColor", card.primaryColor.value.toLong())
                put("secondaryColor", card.secondaryColor.value.toLong())
                put("textColor", card.textColor.value.toLong())
                put("isCash", card.isCash)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeCards(json: String?): List<FinletCard>? {
        if (json.isNullOrBlank()) return null
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val category = runCatching {
                        CardCategory.valueOf(obj.optString("category", CardCategory.DEBIT.name))
                    }.getOrDefault(CardCategory.DEBIT)
                    val currency = runCatching {
                        CurrencyCode.valueOf(obj.optString("currency", CurrencyCode.IDR.name))
                    }.getOrDefault(CurrencyCode.IDR)

                    add(
                        FinletCard(
                            id = obj.optString("id", "card_$i"),
                            bankOrProvider = obj.optString("bankOrProvider", "Bank"),
                            cardName = obj.optString("cardName", "Kartu"),
                            subtitle = obj.optString("subtitle", ""),
                            category = category,
                            currency = currency,
                            availableBalance = obj.optLong("availableBalance", 0L),
                            creditLimit = obj.optLong("creditLimit", 0L),
                            primaryColor = Color(obj.optLong("primaryColor", 0xFF1F2430L).toULong()),
                            secondaryColor = Color(obj.optLong("secondaryColor", 0xFF374151L).toULong()),
                            textColor = Color(obj.optLong("textColor", 0xFFFFFFFFL).toULong()),
                            isCash = obj.optBoolean("isCash", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeTransactions(transactions: List<FinletTransaction>): String {
        val arr = JSONArray()
        transactions.forEach { tx ->
            val obj = JSONObject().apply {
                put("id", tx.id)
                put("title", tx.title)
                put("amount", tx.amount)
                put("currency", tx.currency.name)
                put("type", tx.type.name)
                put("sourceCardId", tx.sourceCardId)
                put("sourceCardLabel", tx.sourceCardLabel)
                put("targetCardId", tx.targetCardId ?: JSONObject.NULL)
                put("targetCardLabel", tx.targetCardLabel ?: JSONObject.NULL)
                put("categoryTag", tx.categoryTag)
                put("timestampLabel", tx.timestampLabel)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeTransactions(json: String?): List<FinletTransaction>? {
        if (json.isNullOrBlank()) return null
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val currency = runCatching {
                        CurrencyCode.valueOf(obj.optString("currency", CurrencyCode.IDR.name))
                    }.getOrDefault(CurrencyCode.IDR)
                    val type = runCatching {
                        TransactionType.valueOf(obj.optString("type", TransactionType.PENGELUARAN.name))
                    }.getOrDefault(TransactionType.PENGELUARAN)

                    add(
                        FinletTransaction(
                            id = obj.optString("id", "tx_$i"),
                            title = obj.optString("title", "Transaksi"),
                            amount = obj.optLong("amount", 0L),
                            currency = currency,
                            type = type,
                            sourceCardId = obj.optString("sourceCardId", ""),
                            sourceCardLabel = obj.optString("sourceCardLabel", ""),
                            targetCardId = obj.optString("targetCardId").takeIf { it.isNotBlank() && it != "null" },
                            targetCardLabel = obj.optString("targetCardLabel").takeIf { it.isNotBlank() && it != "null" },
                            categoryTag = obj.optString("categoryTag", "Umum"),
                            timestampLabel = obj.optString("timestampLabel", "Hari ini")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeBudgets(budgets: List<CategoryBudget>): String {
        val arr = JSONArray()
        budgets.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("categoryTag", b.categoryTag)
                    put("monthlyLimitIdr", b.monthlyLimitIdr)
                }
            )
        }
        return arr.toString()
    }

    fun decodeBudgets(json: String?): List<CategoryBudget>? {
        if (json.isNullOrBlank()) return null
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        CategoryBudget(
                            categoryTag = obj.optString("categoryTag", "Umum"),
                            monthlyLimitIdr = obj.optLong("monthlyLimitIdr", 1_000_000L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStringList(json: String?): List<String>? {
        if (json.isNullOrBlank()) return null
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeSnapshot(snapshot: FinletSnapshot): String {
        return JSONObject().apply {
            put("cards", JSONArray(encodeCards(snapshot.cards)))
            put("transactions", JSONArray(encodeTransactions(snapshot.transactions)))
            put("budgets", JSONArray(encodeBudgets(snapshot.budgets)))
            put("streakCount", snapshot.streakCount)
            put("jpyToIdrRate", snapshot.jpyToIdrRate)
            put("appLockEnabled", snapshot.appLockEnabled)
            put("appLockPin", snapshot.appLockPin)
            put("startTab", snapshot.startTab)
            put("customCategories", JSONArray(encodeStringList(snapshot.customCategories)))
        }.toString(2)
    }

    fun decodeSnapshot(raw: String?): FinletSnapshot? {
        if (raw.isNullOrBlank()) return null
        return try {
            val root = JSONObject(raw)
            val cards = decodeCards(root.optJSONArray("cards")?.toString()) ?: emptyList()
            val txs = decodeTransactions(root.optJSONArray("transactions")?.toString()) ?: emptyList()
            val budgets = decodeBudgets(root.optJSONArray("budgets")?.toString())
                ?: DefaultBudgetsProvider.defaultBudgets()
            val cats = decodeStringList(root.optJSONArray("customCategories")?.toString())
                ?: DefaultBudgetsProvider.defaultCategories()

            FinletSnapshot(
                cards = cards,
                transactions = txs,
                budgets = budgets,
                streakCount = root.optInt("streakCount", 0).coerceAtLeast(0),
                jpyToIdrRate = root.optLong("jpyToIdrRate", 105L).coerceAtLeast(1L),
                appLockEnabled = root.optBoolean("appLockEnabled", false),
                appLockPin = root.optString("appLockPin", ""),
                startTab = root.optString("startTab", "Home"),
                customCategories = cats
            )
        } catch (_: Exception) {
            null
        }
    }
} 
