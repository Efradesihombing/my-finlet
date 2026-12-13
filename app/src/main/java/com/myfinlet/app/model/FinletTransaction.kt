package com.myfinlet.app.model

enum class TransactionType(val label: String) {
    PENGELUARAN("Pengeluaran"),
    PEMASUKAN("Pemasukan"),
    TRANSFER("Transfer")
}

data class FinletTransaction(
    val id: String,
    val title: String,
    val amount: Long,
    val currency: CurrencyCode = CurrencyCode.IDR,
    val type: TransactionType,
    val sourceCardId: String,
    val sourceCardLabel: String,
    val targetCardId: String? = null,
    val targetCardLabel: String? = null,
    val categoryTag: String = "Umum",
    val timestampLabel: String = "Hari ini"
)

object DemoTransactionProvider {
    fun getDemoTransactions(cards: List<FinletCard>): List<FinletTransaction> {
        val firstCard = cards.firstOrNull()
        val secondCard = cards.getOrNull(1) ?: firstCard
        return if (firstCard != null) {
            listOf(
                FinletTransaction(
                    id = "tx_demo_1",
                    title = "Kopi & Sarapan",
                    amount = 48_000L,
                    currency = firstCard.currency,
                    type = TransactionType.PENGELUARAN,
                    sourceCardId = firstCard.id,
                    sourceCardLabel = "${firstCard.bankOrProvider} · ${firstCard.cardName}",
                    categoryTag = "Makanan",
                    timestampLabel = "Hari ini"
                ),
                FinletTransaction(
                    id = "tx_demo_2",
                    title = "Gaji / Pemasukan Bulanan",
                    amount = 3_500_000L,
                    currency = secondCard?.currency ?: CurrencyCode.IDR,
                    type = TransactionType.PEMASUKAN,
                    sourceCardId = secondCard?.id ?: firstCard.id,
                    sourceCardLabel = "${secondCard?.bankOrProvider ?: firstCard.bankOrProvider} · ${secondCard?.cardName ?: firstCard.cardName}",
                    categoryTag = "Pendapatan",
                    timestampLabel = "Kemarin"
                )
            )
        } else {
            emptyList()
        }
    }
} 
