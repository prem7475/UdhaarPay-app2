package com.udhaarpay.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.navigation.UdhaarRoutes
import com.udhaarpay.app.ui.viewmodel.HomeViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.LocalTime

private data class QuickAction(
    val title: String,
    val icon: @Composable () -> Unit,
    val route: String,
)

private data class RecentTxn(
    val title: String,
    val subtitle: String,
    val amount: String,
    val amountColor: Color,
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val profile by viewModel.profile.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()
    val todaySpending by viewModel.todaySpending.collectAsState()
    val recentActivity by viewModel.recentActivity.collectAsState()
    val greeting = remember {
        val hour = LocalTime.now().hour
        when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

    val quickActions = remember {
        listOf(
            QuickAction(
                title = "Send",
                icon = { Icon(Icons.Outlined.Send, contentDescription = null) },
                route = UdhaarRoutes.Payments,
            ),
            QuickAction(
                title = "Scan & Pay",
                icon = { Icon(Icons.Outlined.QrCodeScanner, contentDescription = null) },
                route = UdhaarRoutes.ScanPay,
            ),
            QuickAction(
                title = "Tickets",
                icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
                route = UdhaarRoutes.Tickets,
            ),
            QuickAction(
                title = "Invest",
                icon = { Icon(Icons.Outlined.TrendingUp, contentDescription = null) },
                route = UdhaarRoutes.Invest,
            ),
            QuickAction(
                title = "Insurance",
                icon = { Icon(Icons.Outlined.HealthAndSafety, contentDescription = null) },
                route = UdhaarRoutes.Insurance,
            ),
            QuickAction(
                title = "Cards",
                icon = { Icon(Icons.Outlined.CreditCard, contentDescription = null) },
                route = UdhaarRoutes.CreditCards,
            ),
            QuickAction(
                title = "Bills",
                icon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
                route = UdhaarRoutes.Payments,
            ),
            QuickAction(
                title = "Accounts",
                icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null) },
                route = UdhaarRoutes.BankAccounts,
            ),
        )
    }

    val name = (profile?.fullName ?: "User").trim().ifBlank { "User" }.split(" ").firstOrNull().orEmpty().ifBlank { "User" }

    UdhaarResponsiveLayout(verticalPadding = 14.dp) { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header(greeting = greeting, name = name) }

            item {
                BalanceHero(
                    balance = "₹" + walletBalance.toLong().toString(),
                    todaySpend = "₹" + todaySpending.toLong().toString(),
                    onNavigate = onNavigate,
                )
            }

            item {
                QuickActionsGrid(
                    actions = quickActions,
                    onClick = { onNavigate(it.route) },
                )
            }

            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Recent activity",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "View all",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                            modifier = Modifier.clickable { onNavigate(UdhaarRoutes.Transactions) },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    val mapped = recentActivity.map {
                        RecentTxn(
                            title = it.title,
                            subtitle = it.subtitle,
                            amount = "₹" + it.amount.toLong().toString(),
                            amountColor = if (it.isDebit) colors.error else colors.secondary,
                        )
                    }
                    mapped.forEachIndexed { index, txn ->
                        TransactionRow(txn)
                        if (index != mapped.lastIndex) {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = colors.outline.copy(alpha = 0.45f))
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }

            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Savings goals",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                            modifier = Modifier.clickable { onNavigate(UdhaarRoutes.Savings) },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GoalMiniRow(title = "Emergency fund", progressText = "₹18,500 / ₹50,000", progress = 0.37f)
                    Spacer(Modifier.height(10.dp))
                    GoalMiniRow(title = "Goa trip", progressText = "₹6,200 / ₹20,000", progress = 0.31f)
                }
            }

            item { ReceiveMoneyCard(upiId = "amit@udhaarpay") }
        }
    }
}

@Composable
private fun Header(greeting: String, name: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = colors.surfaceVariant.copy(alpha = 0.9f),
            tonalElevation = 2.dp,
            modifier = Modifier.size(44.dp),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colors.primary.copy(alpha = 0.35f),
                                colors.tertiary.copy(alpha = 0.2f),
                            ),
                        ),
                    ),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "$greeting,",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground.copy(alpha = 0.78f),
            )
            Text(
                name,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Surface(
            shape = CircleShape,
            color = colors.surfaceVariant.copy(alpha = 0.9f),
            modifier = Modifier.size(36.dp),
        ) {
            Box(Modifier.background(colors.primary.copy(alpha = 0.12f)))
        }
    }
}

@Composable
private fun BalanceHero(
    balance: String,
    todaySpend: String,
    onNavigate: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraLarge
    val gradient = Brush.linearGradient(
        listOf(
            colors.primary.copy(alpha = 0.95f),
            colors.primary.copy(alpha = 0.8f),
            colors.tertiary.copy(alpha = 0.35f),
        ),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 14.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(gradient)
                .padding(18.dp),
        ) {
            Text(
                "Total balance",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimary.copy(alpha = 0.82f),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                balance,
                style = MaterialTheme.typography.displaySmall,
                color = colors.onPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Today’s spending",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = 0.85f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    todaySpend,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                UdhaarGradientButton(
                    text = "Insights",
                    onClick = { onNavigate(UdhaarRoutes.Expenses) },
                )
            }
        }
    }
}

@Composable
private fun QuickActionsGrid(
    actions: List<QuickAction>,
    onClick: (QuickAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Quick actions",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        actions.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    QuickActionTile(
                        title = item.title,
                        icon = item.icon,
                        onClick = { onClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.surface.copy(alpha = 0.72f),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .padding(9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        icon()
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionRow(txn: RecentTxn) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = colors.surface.copy(alpha = 0.7f),
            modifier = Modifier.size(38.dp),
        ) {}
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                txn.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                txn.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            txn.amount,
            style = MaterialTheme.typography.titleMedium,
            color = txn.amountColor,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun GoalMiniRow(
    title: String,
    progressText: String,
    progress: Float,
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Text(
                progressText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(MaterialTheme.shapes.small)
                .background(colors.outline.copy(alpha = 0.35f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.primary, colors.tertiary.copy(alpha = 0.9f)),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun ReceiveMoneyCard(upiId: String) {
    val colors = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Receive money",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Your UPI ID",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                upiId,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            UdhaarGradientButton(
                text = "Copy",
                onClick = { clipboard.setText(AnnotatedString(upiId)) },
            )
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colors.surface.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "QR preview (mock)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
