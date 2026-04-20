package com.udhaarpay.app.ui.screens.debt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.BankAccount
import com.udhaarpay.app.data.local.entities.CreditCard as CreditCardEntity
import com.udhaarpay.app.data.local.entities.Debt
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.data.local.entities.WalletAccount
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.DebtViewModel
import com.udhaarpay.app.ui.viewmodel.MoneyAccountRef
import com.udhaarpay.app.ui.viewmodel.MoneyHubViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private enum class MoneyTab { Overview, Spending, Lending }
private enum class DebtTab { Given, Taken }

private data class CategoryUi(
    val name: String,
    val icon: ImageVector,
    val color: Color,
)

private data class ReminderUi(
    val title: String,
    val subtitle: String,
    val color: Color,
)

private const val RupeeSymbol: String = "\u20B9"

@Composable
fun DebtScreen(
    debtViewModel: DebtViewModel = hiltViewModel(),
    moneyViewModel: MoneyHubViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme

    val accounts by moneyViewModel.bankAccounts.collectAsState()
    val wallets by moneyViewModel.wallets.collectAsState()
    val cards by moneyViewModel.cards.collectAsState()
    val cash by moneyViewModel.cash.collectAsState()
    val expenses by moneyViewModel.expenses.collectAsState()
    val debts by moneyViewModel.debts.collectAsState()
    val lastError by moneyViewModel.lastError.collectAsState()

    var tab by remember { mutableStateOf(MoneyTab.Overview) }
    var debtTab by remember { mutableStateOf(DebtTab.Given) }
    var showAddEntry by remember { mutableStateOf(false) }
    var showAddDebt by remember { mutableStateOf(false) }
    var showCashEdit by remember { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val monthKey = remember(today) { "%04d-%02d".format(today.year, today.monthValue) }

    val categories = remember {
        listOf(
            CategoryUi("Housing & Utilities", Icons.Outlined.Bolt, Color(0xFFFB7185)),
            CategoryUi("Transportation", Icons.Outlined.LocalTaxi, Color(0xFF60A5FA)),
            CategoryUi("Food & Daily Living", Icons.Outlined.Fastfood, Color(0xFF22C55E)),
            CategoryUi("Shopping & Lifestyle", Icons.Outlined.LocalMall, Color(0xFFF59E0B)),
            CategoryUi("Health & Wellness", Icons.Outlined.MedicalServices, Color(0xFF34D399)),
            CategoryUi("Savings & Debt", Icons.Outlined.Savings, Color(0xFFA78BFA)),
            CategoryUi("Miscellaneous", Icons.Outlined.ReceiptLong, Color(0xFF94A3B8)),
        )
    }

    val assetsTotal = remember(accounts, wallets, cash) {
        accounts.sumOf { it.balance } + wallets.sumOf { it.balance } + (cash?.balance ?: 0.0)
    }
    val cardDueTotal = remember(cards) { cards.sumOf { it.balance } }
    val netTotal = remember(assetsTotal, cardDueTotal) { assetsTotal - cardDueTotal }

    val monthSpending = remember(expenses, monthKey) {
        expenses.filter { it.month == monthKey && it.direction.equals("DEBIT", ignoreCase = true) }
    }
    val monthSpendingTotal = remember(monthSpending) { monthSpending.sumOf { it.amount } }
    val budget = 25_000.0
    val budgetProgress = remember(monthSpendingTotal) { (monthSpendingTotal / budget).toFloat().coerceIn(0f, 1.3f) }

    val reminders = remember(colors, monthSpendingTotal, assetsTotal, cards, debts, today) {
        buildList {
            if (monthSpendingTotal > budget) {
                add(
                    ReminderUi(
                        title = "Budget exceeded",
                        subtitle = "Spent $RupeeSymbol${monthSpendingTotal.toLong()} / $RupeeSymbol${budget.toLong()} this month.",
                        color = colors.error,
                    ),
                )
            }

            val lowThreshold = 2_000.0
            if (assetsTotal < lowThreshold) {
                add(
                    ReminderUi(
                        title = "Low balance",
                        subtitle = "Available funds are below $RupeeSymbol${lowThreshold.toLong()}.",
                        color = colors.error,
                    ),
                )
            }

            cards.forEach { card ->
                val due = nextDueDate(today, card.dueDayOfMonth.coerceIn(1, 28))
                val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, due)
                if (daysLeft in 0..7) {
                    add(
                        ReminderUi(
                            title = "Card due soon",
                            subtitle = "${card.title()} due on $due (in $daysLeft days).",
                            color = colors.tertiary,
                        ),
                    )
                }
            }

            debts
                .filter { it.status.equals("pending", ignoreCase = true) && it.dueDate != null }
                .sortedBy { it.dueDate }
                .take(3)
                .forEach { debt ->
                    val dueLocal =
                        Instant.ofEpochMilli(debt.dueDate!!).atZone(ZoneId.systemDefault()).toLocalDate()
                    val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, dueLocal)
                    val (title, subtitle, color) =
                        when {
                            daysLeft < 0 -> Triple(
                                "Debt overdue",
                                "${debt.personName} â€¢ $RupeeSymbol${debt.amount.toLong()} overdue since $dueLocal",
                                colors.error,
                            )

                            daysLeft in 0..3 -> Triple(
                                "Debt due soon",
                                "${debt.personName} â€¢ $RupeeSymbol${debt.amount.toLong()} due on $dueLocal",
                                colors.tertiary,
                            )

                            else -> Triple(
                                "Upcoming debt",
                                "${debt.personName} â€¢ $RupeeSymbol${debt.amount.toLong()} due on $dueLocal",
                                colors.secondary,
                            )
                        }
                    add(ReminderUi(title = title, subtitle = subtitle, color = color))
                }
        }.take(6)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        UdhaarResponsiveLayout { contentModifier ->
            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ScrollableTabRow(
                    selectedTabIndex = tab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    edgePadding = 0.dp,
                ) {
                    Tab(
                        selected = tab == MoneyTab.Overview,
                        onClick = { tab = MoneyTab.Overview },
                        text = { Text("Overview", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    Tab(
                        selected = tab == MoneyTab.Spending,
                        onClick = { tab = MoneyTab.Spending },
                        text = { Text("Spending", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                    Tab(
                        selected = tab == MoneyTab.Lending,
                        onClick = { tab = MoneyTab.Lending },
                        text = { Text("Lending", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }

                when (tab) {
                    MoneyTab.Overview -> {
                        BalancesCard(
                            assetsTotal = assetsTotal,
                            cardDueTotal = cardDueTotal,
                            netTotal = netTotal,
                            bankTotal = accounts.sumOf { it.balance },
                            walletTotal = wallets.sumOf { it.balance },
                            cashTotal = cash?.balance ?: 0.0,
                            onEditCash = { showCashEdit = true },
                        )
                        RemindersCard(reminders = reminders)
                        SpendingSummaryCard(total = monthSpendingTotal, budget = budget, progress = budgetProgress)
                    }

                    MoneyTab.Spending -> {
                        SpendingAnalytics(categories = categories, expenses = monthSpending)
                        SpendingList(categories = categories, expenses = monthSpending.sortedByDescending { it.date }.take(40))
                    }

                    MoneyTab.Lending -> {
                        LendingTracker(
                            debts = debts,
                            selectedTab = debtTab,
                            onTabChange = { debtTab = it },
                            onAdd = { showAddDebt = true },
                            onSettle = { debtViewModel.markSettled(it) },
                            onDelete = { debtViewModel.deleteDebt(it) },
                        )
                    }
                }

                Spacer(Modifier.height(90.dp))
            }
        }

        FloatingActionButton(
            onClick = {
                when (tab) {
                    MoneyTab.Lending -> showAddDebt = true
                    else -> showAddEntry = true
                }
            },
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add")
        }
    }

    if (showAddEntry) {
        AddMoneyEntryDialog(
            categories = categories,
            bankAccounts = accounts,
            wallets = wallets,
            cards = cards,
            cashBalance = cash?.balance ?: 0.0,
            onDismiss = { showAddEntry = false },
            onAdd = { amount, direction, category, subCategory, accountRef, desc ->
                moneyViewModel.addMoneyEntry(
                    amount = amount,
                    direction = direction,
                    category = category,
                    subCategory = subCategory,
                    account = accountRef,
                    description = desc,
                )
                showAddEntry = false
            },
        )
    }

    if (showAddDebt) {
        AddDebtDialog(
            type = if (debtTab == DebtTab.Given) "given" else "taken",
            onDismiss = { showAddDebt = false },
            onAdd = { person, amount, reason, dueDate ->
                debtViewModel.addDebt(personName = person, amount = amount, type = if (debtTab == DebtTab.Given) "given" else "taken", reason = reason, dueDate = dueDate)
                showAddDebt = false
            },
        )
    }

    if (showCashEdit) {
        EditCashDialog(
            current = cash?.balance ?: 0.0,
            onDismiss = { showCashEdit = false },
            onSave = { newBalance ->
                moneyViewModel.setCashBalance(newBalance)
                showCashEdit = false
            },
        )
    }

    if (lastError != null) {
        AlertDialog(
            onDismissRequest = { moneyViewModel.clearError() },
            confirmButton = { TextButton(onClick = { moneyViewModel.clearError() }) { Text("OK") } },
            title = { Text("Couldn't complete") },
            text = { Text(lastError ?: "") },
        )
    }
}

@Composable
private fun BalancesCard(
    assetsTotal: Double,
    cardDueTotal: Double,
    netTotal: Double,
    bankTotal: Double,
    walletTotal: Double,
    cashTotal: Double,
    onEditCash: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Money hub", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = colors.primary)
        }

        Spacer(Modifier.height(12.dp))

        Text("Net available", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text("$RupeeSymbol${netTotal.toLong()}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            BalanceStat(
                icon = Icons.Outlined.AccountBalance,
                label = "Bank",
                value = "$RupeeSymbol${bankTotal.toLong()}",
                tint = colors.primary,
                modifier = Modifier.weight(1f),
            )
            BalanceStat(
                icon = Icons.Outlined.Wallet,
                label = "Wallet",
                value = "$RupeeSymbol${walletTotal.toLong()}",
                tint = colors.tertiary,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            BalanceStat(
                icon = Icons.Outlined.Wallet,
                label = "Cash",
                value = "$RupeeSymbol${cashTotal.toLong()}",
                tint = colors.secondary,
                modifier = Modifier.weight(1f),
                trailing = {
                    IconButton(onClick = onEditCash) {
                        Icon(Icons.Outlined.Add, contentDescription = "Edit cash")
                    }
                },
            )
            BalanceStat(
                icon = Icons.Outlined.CreditCard,
                label = "Card due",
                value = "$RupeeSymbol${cardDueTotal.toLong()}",
                tint = colors.error,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "Assets (Bank + Wallet + Cash): $RupeeSymbol${assetsTotal.toLong()}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun BalanceStat(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 0.dp,
        color = colors.surface.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(tint.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            if (trailing != null) trailing()
        }
    }
}

@Composable
private fun RemindersCard(reminders: List<ReminderUi>) {
    val colors = MaterialTheme.colorScheme
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Reminders", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = colors.tertiary)
        }

        Spacer(Modifier.height(12.dp))

        if (reminders.isEmpty()) {
            Text("No alerts right now. You're on track.", color = colors.onSurfaceVariant)
            return@UdhaarCard
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reminders) { reminder ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = reminder.color.copy(alpha = 0.14f),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(reminder.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(reminder.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingSummaryCard(total: Double, budget: Double, progress: Float) {
    val colors = MaterialTheme.colorScheme
    val clamped = progress.coerceIn(0f, 1f)
    val isOver = progress > 1f
    val accent = if (isOver) colors.error else colors.primary

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Monthly spending", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "$RupeeSymbol${total.toLong()} / $RupeeSymbol${budget.toLong()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOver) colors.error else colors.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isOver) "You've crossed your budget. Consider slowing down." else "You're within budget. Keep it up.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Canvas(modifier = Modifier.size(74.dp)) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                val diameter = size.minDimension
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = colors.onSurface.copy(alpha = 0.08f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
            }
        }
    }
}

@Composable
private fun SpendingAnalytics(
    categories: List<CategoryUi>,
    expenses: List<Expense>,
) {
    val colors = MaterialTheme.colorScheme
    val totalsByCategory = remember(categories, expenses) {
        categories.associate { cat ->
            cat.name to expenses.filter { it.category == cat.name }.sumOf { it.amount }
        }
    }
    val grandTotal = remember(totalsByCategory) { totalsByCategory.values.sum() }
    val sorted = remember(totalsByCategory) { totalsByCategory.entries.sortedByDescending { it.value }.filter { it.value > 0.0 } }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Expense tracker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text("This month", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

        Spacer(Modifier.height(14.dp))

        if (grandTotal <= 0.0) {
            Text("No expenses recorded for this month.", color = colors.onSurfaceVariant)
            return@UdhaarCard
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            DonutChart(
                segments = sorted.mapNotNull { entry ->
                    val category = categories.firstOrNull { it.name == entry.key } ?: return@mapNotNull null
                    val fraction = (entry.value / grandTotal).toFloat().coerceIn(0f, 1f)
                    category.color to fraction
                },
                modifier = Modifier.size(96.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sorted.take(4).forEach { entry ->
                    val category = categories.firstOrNull { it.name == entry.key } ?: return@forEach
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(category.color, CircleShape),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(category.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "$RupeeSymbol${entry.value.toLong()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(categories) { category ->
                val amount = totalsByCategory[category.name] ?: 0.0
                FilterChip(
                    selected = amount > 0.0,
                    onClick = {},
                    label = { Text("${category.name} $RupeeSymbol${amount.toLong()}") },
                    leadingIcon = {
                        Icon(category.icon, contentDescription = null, tint = category.color)
                    },
                )
            }
        }
    }
}

@Composable
private fun DonutChart(
    segments: List<Pair<Color, Float>>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.18f, cap = StrokeCap.Round)
        var start = -90f

        if (segments.isEmpty()) {
            drawArc(
                color = colors.onSurface.copy(alpha = 0.10f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke,
            )
            return@Canvas
        }

        segments.forEach { (color, fraction) ->
            val sweep = 360f * fraction.coerceIn(0f, 1f)
            if (sweep <= 0.5f) return@forEach
            drawArc(color = color, startAngle = start, sweepAngle = sweep, useCenter = false, style = stroke)
            start += sweep
        }
    }
}

@Composable
private fun SpendingList(
    categories: List<CategoryUi>,
    expenses: List<Expense>,
) {
    val colors = MaterialTheme.colorScheme

    if (expenses.isEmpty()) {
        UdhaarCard(modifier = Modifier.fillMaxWidth()) {
            Text("No transactions yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Add a debit entry to see it here.", color = colors.onSurfaceVariant)
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(expenses) { expense ->
            val cat = categories.firstOrNull { it.name == expense.category } ?: categories.last()
            UdhaarCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp, shadowElevation = 6.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(cat.color.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(cat.icon, contentDescription = null, tint = cat.color, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(expense.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        val line =
                            buildString {
                                append(expense.accountName.ifBlank { expense.account })
                                if (expense.description.isNotBlank()) {
                                    append(" â€¢ ")
                                    append(expense.description)
                                }
                            }
                        Text(line, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "$RupeeSymbol${expense.amount.toLong()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        val dateText =
                            Instant.ofEpochMilli(expense.date).atZone(ZoneId.systemDefault()).toLocalDate().toString()
                        Text(dateText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LendingTracker(
    debts: List<Debt>,
    selectedTab: DebtTab,
    onTabChange: (DebtTab) -> Unit,
    onAdd: () -> Unit,
    onSettle: (Debt) -> Unit,
    onDelete: (Debt) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val selectedType = if (selectedTab == DebtTab.Given) "given" else "taken"
    val filtered =
        remember(debts, selectedType) {
            debts.filter { it.type.equals(selectedType, ignoreCase = true) }
                .sortedWith(
                    compareBy<Debt> { it.status.equals("settled", ignoreCase = true) }
                        .thenByDescending { it.date },
                )
        }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Lending & borrowing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onAdd) { Text("Add") }
        }

        Spacer(Modifier.height(12.dp))

        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = colors.surface.copy(alpha = 0.25f),
            edgePadding = 0.dp,
        ) {
            Tab(
                selected = selectedTab == DebtTab.Given,
                onClick = { onTabChange(DebtTab.Given) },
                text = { Text("Given", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
            Tab(
                selected = selectedTab == DebtTab.Taken,
                onClick = { onTabChange(DebtTab.Taken) },
                text = { Text("Taken", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Text(
                if (selectedTab == DebtTab.Given) "No money lent out yet." else "No money borrowed yet.",
                color = colors.onSurfaceVariant,
            )
            return@UdhaarCard
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            filtered.take(12).forEach { debt ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.surface.copy(alpha = 0.35f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(debt.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "$RupeeSymbol${debt.amount.toLong()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedTab == DebtTab.Given) colors.secondary else colors.primary,
                            )
                        }

                        if (debt.reason.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(debt.reason, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }

                        Spacer(Modifier.height(10.dp))

                        val dueText =
                            debt.dueDate?.let {
                                val dueLocal = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                                "Due: $dueLocal"
                            } ?: "No due date"

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (debt.status.equals("settled", ignoreCase = true)) "Settled" else "Pending",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (debt.status.equals("settled", ignoreCase = true)) colors.secondary else colors.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(dueText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.weight(1f))
                            if (!debt.status.equals("settled", ignoreCase = true)) {
                                TextButton(onClick = { onSettle(debt) }) { Text("Settle") }
                            }
                            TextButton(onClick = { onDelete(debt) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMoneyEntryDialog(
    categories: List<CategoryUi>,
    bankAccounts: List<BankAccount>,
    wallets: List<WalletAccount>,
    cards: List<CreditCardEntity>,
    cashBalance: Double,
    onDismiss: () -> Unit,
    onAdd: (
        amount: Double,
        direction: String,
        category: String,
        subCategory: String?,
        accountRef: MoneyAccountRef,
        description: String,
    ) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var amountText by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf("DEBIT") }
    var category by remember { mutableStateOf(categories.firstOrNull()?.name ?: "Miscellaneous") }
    var subCategory by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val initialAccount =
        remember(bankAccounts, wallets, cards) {
            when {
                bankAccounts.isNotEmpty() -> MoneyAccountRef.Bank(bankAccounts.first().accountId)
                wallets.isNotEmpty() -> MoneyAccountRef.Wallet(wallets.first().walletId)
                else -> MoneyAccountRef.Cash
            }
        }
    var accountRef by remember { mutableStateOf<MoneyAccountRef>(initialAccount) }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = amount > 0.0 && category.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        amount,
                        direction,
                        category,
                        subCategory.trim().ifBlank { null },
                        accountRef,
                        description.trim(),
                    )
                },
                enabled = canSave,
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount ($RupeeSymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = direction == "DEBIT",
                        onClick = { direction = "DEBIT" },
                        label = { Text("Debit") },
                    )
                    FilterChip(
                        selected = direction == "CREDIT",
                        onClick = { direction = "CREDIT" },
                        label = { Text("Credit") },
                    )
                }

                Text("Category", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(categories) { item ->
                        FilterChip(
                            selected = category == item.name,
                            onClick = { category = item.name },
                            label = { Text(item.name) },
                            leadingIcon = { Icon(item.icon, contentDescription = null, tint = item.color) },
                        )
                    }
                }

                OutlinedTextField(
                    value = subCategory,
                    onValueChange = { subCategory = it },
                    label = { Text("Sub-category (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Pay from", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(bankAccounts) { acct ->
                        FilterChip(
                            selected = accountRef is MoneyAccountRef.Bank && (accountRef as MoneyAccountRef.Bank).accountId == acct.accountId,
                            onClick = { accountRef = MoneyAccountRef.Bank(acct.accountId) },
                            label = { Text(acct.displayName()) },
                            leadingIcon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null) },
                        )
                    }
                    items(wallets) { wallet ->
                        FilterChip(
                            selected = accountRef is MoneyAccountRef.Wallet && (accountRef as MoneyAccountRef.Wallet).walletId == wallet.walletId,
                            onClick = { accountRef = MoneyAccountRef.Wallet(wallet.walletId) },
                            label = { Text(wallet.name) },
                            leadingIcon = { Icon(Icons.Outlined.Wallet, contentDescription = null) },
                        )
                    }
                    item {
                        FilterChip(
                            selected = accountRef == MoneyAccountRef.Cash,
                            onClick = { accountRef = MoneyAccountRef.Cash },
                            label = { Text("Cash ($RupeeSymbol${cashBalance.toLong()})") },
                            leadingIcon = { Icon(Icons.Outlined.Wallet, contentDescription = null) },
                        )
                    }
                    items(cards) { card ->
                        FilterChip(
                            selected = accountRef is MoneyAccountRef.Card && (accountRef as MoneyAccountRef.Card).cardId == card.cardId,
                            onClick = { accountRef = MoneyAccountRef.Card(card.cardId) },
                            label = { Text(card.title()) },
                            leadingIcon = { Icon(Icons.Outlined.CreditCard, contentDescription = null) },
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (!canSave) {
                    Text("Enter an amount to continue.", style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
            }
        },
    )
}

@Composable
private fun AddDebtDialog(
    type: String,
    onDismiss: () -> Unit,
    onAdd: (personName: String, amount: Double, reason: String, dueDate: Long?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var person by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var dueDateText by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val dueDate = remember(dueDateText) { parseLocalDateToEpochMillisOrNull(dueDateText) }
    val canSave = person.isNotBlank() && amount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onAdd(person.trim(), amount, reason.trim(), dueDate) },
                enabled = canSave,
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (type.equals("given", ignoreCase = true)) "Money given" else "Money taken") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = person,
                    onValueChange = { person = it },
                    label = { Text("Person") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount ($RupeeSymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dueDateText,
                    onValueChange = { dueDateText = it },
                    label = { Text("Due date (YYYY-MM-DD, optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (dueDateText.isNotBlank() && dueDate == null) {
                    Text("Invalid date format. Use YYYY-MM-DD.", style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
            }
        },
    )
}

@Composable
private fun EditCashDialog(
    current: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    var text by remember { mutableStateOf(current.toLong().toString()) }
    val value = text.toDoubleOrNull() ?: current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onSave(value.coerceAtLeast(0.0)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Cash balance") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Cash ($RupeeSymbol)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    )
}

private fun nextDueDate(today: LocalDate, dueDayOfMonth: Int): LocalDate {
    val safeDay = dueDayOfMonth.coerceIn(1, 28)
    val thisMonth = today.withDayOfMonth(safeDay)
    return if (!thisMonth.isBefore(today)) thisMonth else today.plusMonths(1).withDayOfMonth(safeDay)
}

private fun parseLocalDateToEpochMillisOrNull(text: String): Long? {
    val trimmed = text.trim()
    if (trimmed.isBlank()) return null
    return runCatching {
        val date = LocalDate.parse(trimmed)
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrNull()
}
