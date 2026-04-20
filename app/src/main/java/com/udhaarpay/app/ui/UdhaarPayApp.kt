package com.udhaarpay.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.udhaarpay.app.ui.components.UdhaarBackground
import com.udhaarpay.app.ui.navigation.UdhaarRoutes
import com.udhaarpay.app.ui.navigation.bottomDestinations
import com.udhaarpay.app.ui.screens.account.AccountHubScreen
import com.udhaarpay.app.ui.screens.bankaccounts.BankAccountScreen
import com.udhaarpay.app.ui.screens.browser.InAppBrowserScreen
import com.udhaarpay.app.ui.screens.creditcards.CreditCardScreen
import com.udhaarpay.app.ui.screens.debt.DebtScreen
import com.udhaarpay.app.ui.screens.expenses.ExpenseScreen
import com.udhaarpay.app.ui.screens.home.HomeScreen
import com.udhaarpay.app.ui.screens.insurance.InsuranceScreen
import com.udhaarpay.app.ui.screens.investments.InvestHubScreen
import com.udhaarpay.app.ui.screens.nfc.NFCPaymentScreen
import com.udhaarpay.app.ui.screens.offers.OffersScreen
import com.udhaarpay.app.ui.screens.payments.PaymentsHubScreen
import com.udhaarpay.app.ui.screens.profile.ProfileScreen
import com.udhaarpay.app.ui.screens.reminders.RemindersScreen
import com.udhaarpay.app.ui.screens.savings.SavingsGoalsScreen
import com.udhaarpay.app.ui.screens.scanpay.ScanPayScreen
import com.udhaarpay.app.ui.screens.support.SupportScreen
import com.udhaarpay.app.ui.screens.transactions.TransactionsScreen
import com.udhaarpay.app.ui.screens.wallet.WalletManagementScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UdhaarPayApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val isTopLevel = bottomDestinations.any { it.route == currentDestination?.route }

    val browserTitle = backStackEntry?.arguments?.getString("title")?.takeIf { it.isNotBlank() }
    val title =
        when {
            currentDestination?.route?.startsWith(UdhaarRoutes.Browser) == true -> browserTitle ?: "Browser"
            else ->
                when (currentDestination?.route) {
                    UdhaarRoutes.Home -> "Home"
                    UdhaarRoutes.Payments -> "Payments"
                    UdhaarRoutes.Tickets -> "Tickets"
                    UdhaarRoutes.Invest -> "Invest"
                    UdhaarRoutes.Account -> "Account"
                    UdhaarRoutes.Transactions -> "Transactions"
                    UdhaarRoutes.Wallets -> "Wallets"
                    UdhaarRoutes.BankAccounts -> "Bank accounts"
                    UdhaarRoutes.CreditCards -> "Cards"
                    UdhaarRoutes.Debt -> "Debt tracker"
                    UdhaarRoutes.Expenses -> "Expenses"
                    UdhaarRoutes.Savings -> "Savings"
                    UdhaarRoutes.Profile -> "Profile"
                    UdhaarRoutes.Insurance -> "Insurance"
                    UdhaarRoutes.Offers -> "Offers"
                    UdhaarRoutes.Reminders -> "Reminders"
                    UdhaarRoutes.Support -> "Support"
                    UdhaarRoutes.ScanPay -> "Scan & Pay"
                    UdhaarRoutes.NfcPay -> "NFC Pay"
                    else -> "UdhaarPay"
                }
        }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (!isTopLevel) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        bottomBar = {
            if (isTopLevel) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                ) {
                    bottomDestinations.forEach { destination ->
                        val selected =
                            currentDestination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(UdhaarRoutes.Home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(destination.icon, contentDescription = destination.label)
                            },
                            label = { Text(destination.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        UdhaarBackground {
            NavHost(
                navController = navController,
                startDestination = UdhaarRoutes.Home,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(UdhaarRoutes.Home) {
                    HomeScreen(
                        onNavigate = navController::navigate,
                    )
                }
                composable(UdhaarRoutes.Payments) {
                    PaymentsHubScreen(onNavigate = navController::navigate)
                }
                composable(UdhaarRoutes.Tickets) {
                    // Tickets screen added in Step 4 (for now: placeholder hub)
                    com.udhaarpay.app.ui.screens.tickets.TicketsHubScreen(onNavigate = navController::navigate)
                }
                composable(UdhaarRoutes.Invest) {
                    InvestHubScreen(onNavigate = navController::navigate)
                }
                composable(UdhaarRoutes.Account) {
                    AccountHubScreen(onNavigate = navController::navigate)
                }

                composable(UdhaarRoutes.Transactions) { TransactionsScreen() }
                composable(UdhaarRoutes.Wallets) { WalletManagementScreen() }
                composable(UdhaarRoutes.BankAccounts) { BankAccountScreen() }
                composable(UdhaarRoutes.CreditCards) { CreditCardScreen() }
                composable(UdhaarRoutes.Debt) { DebtScreen() }
                composable(UdhaarRoutes.Expenses) { ExpenseScreen() }
                composable(UdhaarRoutes.Savings) { SavingsGoalsScreen() }
                composable(UdhaarRoutes.Profile) { ProfileScreen() }
                composable(UdhaarRoutes.Insurance) { InsuranceScreen() }
                composable(UdhaarRoutes.Offers) { OffersScreen() }
                composable(UdhaarRoutes.Reminders) { RemindersScreen() }
                composable(UdhaarRoutes.Support) { SupportScreen() }
                composable(UdhaarRoutes.ScanPay) { ScanPayScreen() }
                composable(UdhaarRoutes.NfcPay) {
                    NFCPaymentScreen(onBack = { navController.popBackStack() })
                }

                composable(
                    route = "${UdhaarRoutes.Browser}?title={title}&url={url}",
                    arguments = listOf(
                        navArgument("title") { defaultValue = "Browser" },
                        navArgument("url") { defaultValue = "" },
                    ),
                ) { entry ->
                    InAppBrowserScreen(
                        title = entry.arguments?.getString("title").orEmpty(),
                        url = entry.arguments?.getString("url").orEmpty(),
                        onClose = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
