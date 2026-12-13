package com.myfinlet.app.model

import androidx.compose.ui.graphics.Color

data class CardDesignPreset(
    val id: String,
    val bankOrProvider: String,
    val cardName: String,
    val subtitle: String,
    val defaultCategory: CardCategory,
    val defaultCurrency: CurrencyCode = CurrencyCode.IDR,
    val primaryColor: Color,
    val secondaryColor: Color,
    val textColor: Color = Color.White,
    val isCash: Boolean = false
) {
    fun toFinletCard(
        balance: Long,
        creditLimit: Long,
        category: CardCategory = defaultCategory,
        currency: CurrencyCode = defaultCurrency
    ): FinletCard = FinletCard(
        id = "${id}_${System.currentTimeMillis()}",
        bankOrProvider = bankOrProvider,
        cardName = cardName,
        subtitle = subtitle,
        category = category,
        currency = currency,
        availableBalance = balance,
        creditLimit = if (category == CardCategory.KREDIT || category == CardCategory.LAINNYA) creditLimit else 0L,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        textColor = textColor,
        isCash = isCash
    )
}

object CardStudioPresets {
    fun allPresets(): List<CardDesignPreset> = listOf(
        CardDesignPreset(
            id = "preset_bri_easycard",
            bankOrProvider = "BRI",
            cardName = "EasyCard",
            subtitle = "MASTERCARD",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFF00529C),
            secondaryColor = Color(0xFF0077E6)
        ),
        CardDesignPreset(
            id = "preset_bri_jcb",
            bankOrProvider = "BRI",
            cardName = "JCB Platinum",
            subtitle = "JCB PLATINUM",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFF14171D),
            secondaryColor = Color(0xFF991B1B)
        ),
        CardDesignPreset(
            id = "preset_bri_prioritas",
            bankOrProvider = "BRI",
            cardName = "Prioritas Visa Infinite",
            subtitle = "PRIORITAS",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFF3B2818),
            secondaryColor = Color(0xFF785536)
        ),
        CardDesignPreset(
            id = "preset_bca_black",
            bankOrProvider = "BCA",
            cardName = "BCA Card Black",
            subtitle = "BLACK",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFF1C1E22),
            secondaryColor = Color(0xFF3A3F47)
        ),
        CardDesignPreset(
            id = "preset_dbs_livefresh",
            bankOrProvider = "digibank by DBS",
            cardName = "Live Fresh",
            subtitle = "VISA PLATINUM",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFFEF4444),
            textColor = Color(0xFF111315)
        ),
        CardDesignPreset(
            id = "preset_mandiri_bonvoy",
            bankOrProvider = "Mandiri",
            cardName = "Marriott Bonvoy",
            subtitle = "WORLD",
            defaultCategory = CardCategory.KREDIT,
            primaryColor = Color(0xFF0A2E6E),
            secondaryColor = Color(0xFF1D4ED8)
        ),
        CardDesignPreset(
            id = "preset_bca_debit",
            bankOrProvider = "BCA",
            cardName = "Platinum Debit Prioritas",
            subtitle = "PRIORITAS",
            defaultCategory = CardCategory.DEBIT,
            primaryColor = Color(0xFF1E2229),
            secondaryColor = Color(0xFF374151)
        ),
        CardDesignPreset(
            id = "preset_gopay",
            bankOrProvider = "GoPay",
            cardName = "GoPay Saldo",
            subtitle = "E-WALLET",
            defaultCategory = CardCategory.DEBIT,
            primaryColor = Color(0xFF00AED6),
            secondaryColor = Color(0xFF0284C7)
        ),
        CardDesignPreset(
            id = "preset_dbs_jpy",
            bankOrProvider = "DBS",
            cardName = "Multi-Currency (JPY)",
            subtitle = "VISA PLATINUM",
            defaultCategory = CardCategory.DEBIT,
            defaultCurrency = CurrencyCode.JPY,
            primaryColor = Color(0xFF111827),
            secondaryColor = Color(0xFF374151)
        ),
        CardDesignPreset(
            id = "preset_spaylater",
            bankOrProvider = "SPayLater",
            cardName = "SPayLater",
            subtitle = "PAYLATER · CUSTOM ART",
            defaultCategory = CardCategory.LAINNYA,
            primaryColor = Color(0xFFEA580C),
            secondaryColor = Color(0xFFF97316)
        ),
        CardDesignPreset(
            id = "preset_dompet_tunai",
            bankOrProvider = "Dompet",
            cardName = "Tunai Rupiah",
            subtitle = "Tunai",
            defaultCategory = CardCategory.LAINNYA,
            primaryColor = Color(0xFF285943),
            secondaryColor = Color(0xFF3B7A5E),
            isCash = true
        )
    )
} 
