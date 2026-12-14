package com.myfinlet.app.model

data class UserAccountProfile(
    val isLoggedIn: Boolean = false,
    val displayName: String = "Tamu my finlet",
    val emailOrHandle: String = "efrade@myfinlet.local",
    val isDemoAccount: Boolean = false
)

data class FinletNotificationItem(
    val id: String,
    val title: String,
    val detail: String,
    val timeLabel: String,
    val isRead: Boolean = false
)

object InitialNotificationProvider {
    fun defaultNotifications(): List<FinletNotificationItem> = listOf(
        FinletNotificationItem(
            id = "notif_welcome",
            title = "Selamat datang di my finlet",
            detail = "Mulai dengan menambah kartu di Card Studio atau aktifkan Akun Demo di Pengaturan.",
            timeLabel = "Baru saja",
            isRead = false
        ),
        FinletNotificationItem(
            id = "notif_budget",
            title = "Pantau Anggaran Bulanan",
            detail = "Setiap pengeluaran otomatis tercatat ke kategori anggaran di tab Budget.",
            timeLabel = "Hari ini",
            isRead = false
        )
    )
} 
