package com.nopalarip.kasflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AllInbox
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Memetakan 29 nama icon dari `CategoryIcons` ke `Icons.Rounded.*`.
 */
object CategoryIconMapper {
    private val map: Map<String, ImageVector> = mapOf(
        "Briefcase" to Icons.Rounded.Work,
        "Layers" to Icons.Rounded.Layers,
        "BarChart" to Icons.Rounded.BarChart,
        "Gift" to Icons.Rounded.CardGiftcard,
        "ShoppingBag" to Icons.Rounded.ShoppingBag,
        "Home" to Icons.Rounded.Home,
        "Coffee" to Icons.Rounded.LocalCafe,
        "Car" to Icons.Rounded.DirectionsCar,
        "CreditCard" to Icons.Rounded.CreditCard,
        "ReceiptText" to Icons.AutoMirrored.Rounded.ReceiptLong,
        "Tag" to Icons.Rounded.LocalOffer,
        "Wallet" to Icons.Rounded.AccountBalanceWallet,
        "Heart" to Icons.Rounded.Favorite,
        "Smartphone" to Icons.Rounded.Smartphone,
        "Plane" to Icons.Rounded.Flight,
        "Shirt" to Icons.Rounded.Checkroom,
        "Music" to Icons.Rounded.MusicNote,
        "GraduationCap" to Icons.Rounded.School,
        "Utensils" to Icons.Rounded.Restaurant,
        "PiggyBank" to Icons.Rounded.Savings,
        "Landmark" to Icons.Rounded.AccountBalance,
        "HeartHandshake" to Icons.Rounded.VolunteerActivism,
        "Package" to Icons.Rounded.Inventory2,
        "Box" to Icons.Rounded.AllInbox,
        "Archive" to Icons.Rounded.Archive,
        "AlertTriangle" to Icons.Rounded.WarningAmber,
        "Siren" to Icons.Rounded.NotificationsActive,
        "Stethoscope" to Icons.Rounded.MedicalServices,
        "Pill" to Icons.Rounded.Medication,
    )

    fun resolve(iconName: String): ImageVector = map[iconName] ?: Icons.Rounded.LocalCafe
}
