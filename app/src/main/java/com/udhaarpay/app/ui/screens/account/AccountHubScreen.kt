package com.udhaarpay.app.ui.screens.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.navigation.UdhaarRoutes

private data class AccountItem(
    val title: String,
    val subtitle: String,
    val icon: @Composable () -> Unit,
    val route: String,
)

@Composable
fun AccountHubScreen(
    onNavigate: (String) -> Unit,
) {
    val items = remember {
        listOf(
            AccountItem(
                title = "Bank accounts",
                subtitle = "Add, remove, and manage balances",
                icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null) },
                route = UdhaarRoutes.BankAccounts,
            ),
            AccountItem(
                title = "Credit cards",
                subtitle = "Linked cards and card controls",
                icon = { Icon(Icons.Outlined.CreditCard, contentDescription = null) },
                route = UdhaarRoutes.CreditCards,
            ),
            AccountItem(
                title = "Wallets",
                subtitle = "Multiple wallets and defaults",
                icon = { Icon(Icons.Outlined.Wallet, contentDescription = null) },
                route = UdhaarRoutes.Wallets,
            ),
            AccountItem(
                title = "Debt tracker",
                subtitle = "Money given / taken and settlements",
                icon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
                route = UdhaarRoutes.Debt,
            ),
            AccountItem(
                title = "Expense tracking",
                subtitle = "Categories, analytics, budgets",
                icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
                route = UdhaarRoutes.Expenses,
            ),
            AccountItem(
                title = "Savings goals",
                subtitle = "Targets, automation and progress",
                icon = { Icon(Icons.Outlined.Savings, contentDescription = null) },
                route = UdhaarRoutes.Savings,
            ),
            AccountItem(
                title = "Offers & rewards",
                subtitle = "Cashbacks, referrals, rewards",
                icon = { Icon(Icons.Outlined.LocalOffer, contentDescription = null) },
                route = UdhaarRoutes.Offers,
            ),
            AccountItem(
                title = "Reminders",
                subtitle = "Bills due, card payments, renewals",
                icon = { Icon(Icons.Outlined.NotificationsNone, contentDescription = null) },
                route = UdhaarRoutes.Reminders,
            ),
            AccountItem(
                title = "Support",
                subtitle = "FAQs and chat assistance",
                icon = { Icon(Icons.Outlined.HelpOutline, contentDescription = null) },
                route = UdhaarRoutes.Support,
            ),
            AccountItem(
                title = "Profile",
                subtitle = "Personal info and KYC (mock)",
                icon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null) },
                route = UdhaarRoutes.Profile,
            ),
        )
    }

    UdhaarResponsiveLayout { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items) { item ->
                AccountRow(item = item, onClick = { onNavigate(item.route) })
            }
        }
    }
}

@Composable
private fun AccountRow(
    item: AccountItem,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.surfaceVariant.copy(alpha = 0.82f),
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    item.icon()
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text("›", style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceVariant)
        }
    }
}
