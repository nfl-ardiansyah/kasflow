package com.nopalarip.kasflow.domain.model

/**
 * Daftar 29 nama icon yang parity dengan `remaster/src/lib/iconMap.js`.
 */
object CategoryIcons {
    const val DEFAULT_ICON = "Coffee"
    const val DEFAULT_COLOR_HEX = "#94A3B8"

    val availableNames: List<String> = listOf(
        "Briefcase",
        "Layers",
        "BarChart",
        "Gift",
        "ShoppingBag",
        "Home",
        "Coffee",
        "Car",
        "CreditCard",
        "ReceiptText",
        "Tag",
        "Wallet",
        "Heart",
        "Smartphone",
        "Plane",
        "Shirt",
        "Music",
        "GraduationCap",
        "Utensils",
        "PiggyBank",
        "Landmark",
        "HeartHandshake",
        "Package",
        "Box",
        "Archive",
        "AlertTriangle",
        "Siren",
        "Stethoscope",
        "Pill",
    )

    fun isSupported(iconName: String): Boolean = iconName in availableNames
}
