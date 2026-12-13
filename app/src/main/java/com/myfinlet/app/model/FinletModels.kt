package com.myfinlet.app.model

import androidx.compose.ui.graphics.Color

enum class CardCategory(val title: String) {
    SEMUA("Semua Kartu"),
    KREDIT("Kredit"),
    DEBIT("Debit"),
    LAINNYA("Lainnya")
}

enum class CurrencyCode(val symbol: String, val label: String) {
    IDR("Rp", "Rupiah Indonesia"),
    JPY("¥", "Yen Jepang")
}

data class FinletCard(
    val id: String,
    val bankOrProvider: String,
    val cardName: String,
    val subtitle: String = "",
    val category: CardCategory,
    val currency: CurrencyCode = CurrencyCode.IDR,
    val availableBalance: Long,
    val creditLimit: Long = 0L,
    val primaryColor: Color,
    val secondaryColor: Color,
    val textColor: Color = Color.White,
    val isCash: Boolean = false
) {
    val usedAmount: Long
        get() = if (creditLimit > 0L) (creditLimit - availableBalance).coerceAtLeast(0L) else 0L
}

object DemoDataProvider {
    fun getDemoCards(): List<FinletCard> = listOf(
        // --- KREDIT (7 Kartu) ---
        FinletCard(
            id = "kr_bca_black",
            bankOrProvider = "BCA",
            cardName = "BCA Card Black",
            subtitle = "BLACK",
            category = CardCategory.KREDIT,
            availableBalance = 29_741_900L,
            creditLimit = 35_000_000L,
            primaryColor = Color(0xFF1C1E22),
            secondaryColor = Color(0xFF3A3F47)
        ),
        FinletCard(
            id = "kr_dbs_livefresh",
            bankOrProvider = "digibank by DBS",
            cardName = "Live Fresh",
            subtitle = "VISA PLATINUM",
            category = CardCategory.KREDIT,
            availableBalance = 11_297_300L,
            creditLimit = 15_000_000L,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFFEF4444),
            textColor = Color(0xFF111315)
        ),
        FinletCard(
            id = "kr_danamon",
            bankOrProvider = "Danamon",
            cardName = "Danamon JCB Precious",
            subtitle = "JCB",
            category = CardCategory.KREDIT,
            availableBalance = 8_978_300L,
            creditLimit = 12_000_000L,
            primaryColor = Color(0xFF14181D),
            secondaryColor = Color(0xFF2B323B)
        ),
        FinletCard(
            id = "kr_ocbc",
            bankOrProvider = "OCBC",
            cardName = "OCBC Premier Banking",
            subtitle = "PREMIER BANKING",
            category = CardCategory.KREDIT,
            availableBalance = 20_498_700L,
            creditLimit = 25_000_000L,
            primaryColor = Color(0xFFC2B299),
            secondaryColor = Color(0xFF8C7B62),
            textColor = Color(0xFF1A1815)
        ),
        FinletCard(
            id = "kr_bri_prioritas",
            bankOrProvider = "BRI",
            cardName = "BRI Prioritas Visa Infinite",
            subtitle = "PRIORITAS",
            category = CardCategory.KREDIT,
            availableBalance = 13_403_624L,
            creditLimit = 20_000_000L,
            primaryColor = Color(0xFF3B2818),
            secondaryColor = Color(0xFF6B4C30)
        ),
        FinletCard(
            id = "kr_mandiri_bonvoy",
            bankOrProvider = "Mandiri",
            cardName = "Marriott Bonvoy",
            subtitle = "WORLD",
            category = CardCategory.KREDIT,
            availableBalance = 10_539_802L,
            creditLimit = 12_500_000L,
            primaryColor = Color(0xFF0A2E6E),
            secondaryColor = Color(0xFF1D4ED8)
        ),
        FinletCard(
            id = "kr_mandiri_prioritas",
            bankOrProvider = "Mandiri",
            cardName = "Mandiri Prioritas World",
            subtitle = "WORLD CREDIT",
            category = CardCategory.KREDIT,
            availableBalance = 10_539_803L,
            creditLimit = 12_500_000L,
            primaryColor = Color(0xFF0F1115),
            secondaryColor = Color(0xFF272B33)
        ),

        // --- DEBIT (5 Kartu) ---
        FinletCard(
            id = "db_bca_prioritas",
            bankOrProvider = "BCA",
            cardName = "Platinum Debit Prioritas",
            subtitle = "PRIORITAS",
            category = CardCategory.DEBIT,
            availableBalance = 50_049_358L,
            primaryColor = Color(0xFF1E2229),
            secondaryColor = Color(0xFF374151)
        ),
        FinletCard(
            id = "db_gopay",
            bankOrProvider = "GoPay",
            cardName = "GoPay Saldo",
            subtitle = "E-WALLET",
            category = CardCategory.DEBIT,
            availableBalance = 1_062_500L,
            primaryColor = Color(0xFF00AED6),
            secondaryColor = Color(0xFF0284C7)
        ),
        FinletCard(
            id = "db_mandiri",
            bankOrProvider = "Mandiri",
            cardName = "Mandiri Debit Platinum",
            subtitle = "DEBIT",
            category = CardCategory.DEBIT,
            availableBalance = 18_287_705L,
            primaryColor = Color(0xFF525866),
            secondaryColor = Color(0xFF8A92A6)
        ),
        FinletCard(
            id = "db_ocbc",
            bankOrProvider = "OCBC",
            cardName = "OCBC Nyala Debit",
            subtitle = "DEBIT",
            category = CardCategory.DEBIT,
            availableBalance = 3_956_043L,
            primaryColor = Color(0xFF18181B),
            secondaryColor = Color(0xFF3F3F46)
        ),
        FinletCard(
            id = "db_dbs_jpy",
            bankOrProvider = "DBS",
            cardName = "DBS Multi-Currency (JPY)",
            subtitle = "VISA PLATINUM",
            category = CardCategory.DEBIT,
            currency = CurrencyCode.JPY,
            availableBalance = 14_660L,
            primaryColor = Color(0xFF111827),
            secondaryColor = Color(0xFF374151)
        ),

        // --- LAINNYA (4 Akun) ---
        FinletCard(
            id = "ln_dompet_idr",
            bankOrProvider = "Dompet",
            cardName = "Tunai Rupiah",
            subtitle = "Tunai",
            category = CardCategory.LAINNYA,
            availableBalance = 1_143_000L,
            primaryColor = Color(0xFF285943),
            secondaryColor = Color(0xFF3B7A5E),
            isCash = true
        ),
        FinletCard(
            id = "ln_cimb_kta",
            bankOrProvider = "CIMB Niaga",
            cardName = "KTA Xtra Dana",
            subtitle = "Pinjaman Pribadi",
            category = CardCategory.LAINNYA,
            availableBalance = 8_650_000L,
            creditLimit = 18_000_000L,
            primaryColor = Color(0xFF232528),
            secondaryColor = Color(0xFF3B3E44)
        ),
        FinletCard(
            id = "ln_yen_tunai",
            bankOrProvider = "Yen",
            cardName = "Tunai Yen",
            subtitle = "Tunai",
            category = CardCategory.LAINNYA,
            currency = CurrencyCode.JPY,
            availableBalance = 16_010L,
            primaryColor = Color(0xFF1E293B),
            secondaryColor = Color(0xFF334155),
            isCash = true
        ),
        FinletCard(
            id = "ln_spaylater",
            bankOrProvider = "SPayLater",
            cardName = "SPayLater",
            subtitle = "PAYLATER · CUSTOM ART",
            category = CardCategory.LAINNYA,
            availableBalance = 7_134_000L,
            creditLimit = 20_000_000L,
            primaryColor = Color(0xFFEA580C),
            secondaryColor = Color(0xFFF97316)
        )
    )
} 
