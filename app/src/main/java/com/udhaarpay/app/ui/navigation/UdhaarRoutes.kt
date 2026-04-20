package com.udhaarpay.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

object UdhaarRoutes {
    const val Home = "home"
    const val Payments = "payments"
    const val Tickets = "tickets"
    const val Invest = "invest"
    const val Account = "account"
    const val Browser = "browser"

    // Secondary routes
    const val Transactions = "transactions"
    const val Wallets = "wallets"
    const val BankAccounts = "bank_accounts"
    const val CreditCards = "credit_cards"
    const val Debt = "debt"
    const val Expenses = "expenses"
    const val Profile = "profile"
    const val Insurance = "insurance"
    const val Offers = "offers"
    const val Reminders = "reminders"
    const val Support = "support"
    const val ScanPay = "scan_pay"
    const val NfcPay = "nfc_pay"
    const val Savings = "savings"
}

data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

val bottomDestinations = listOf(
    BottomDestination(UdhaarRoutes.Home, "Home", Icons.Outlined.Home),
    BottomDestination(UdhaarRoutes.Payments, "Payments", Icons.Outlined.Payments),
    BottomDestination(UdhaarRoutes.Tickets, "Tickets", Icons.Outlined.ReceiptLong),
    BottomDestination(UdhaarRoutes.Invest, "Invest", Icons.Outlined.TrendingUp),
    BottomDestination(UdhaarRoutes.Account, "Account", Icons.Outlined.AccountBalance),
)
