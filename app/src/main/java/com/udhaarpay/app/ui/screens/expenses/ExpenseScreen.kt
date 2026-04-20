package com.udhaarpay.app.ui.screens.expenses

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.ExpenseViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private data class CategoryUi(
    val name: String,
    val icon: ImageVector,
    val color: Color,
)

@Composable
fun ExpenseScreen(
    viewModel: ExpenseViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val expenses by viewModel.expenses.collectAsState()
    val spendingExpenses = remember(expenses) { expenses.filter { !it.direction.equals("CREDIT", ignoreCase = true) } }

    val categories = remember {
        listOf(
            CategoryUi("Transportation", Icons.Outlined.LocalTaxi, Color(0xFF60A5FA)),
            CategoryUi("Food", Icons.Outlined.Fastfood, Color(0xFF22C55E)),
            CategoryUi("Travel", Icons.Outlined.Flight, Color(0xFF38BDF8)),
            CategoryUi("Entertainment", Icons.Outlined.Movie, Color(0xFFA78BFA)),
            CategoryUi("Shopping", Icons.Outlined.LocalMall, Color(0xFFF59E0B)),
            CategoryUi("Utilities", Icons.Outlined.Bolt, Color(0xFFFB7185)),
            CategoryUi("Health", Icons.Outlined.MedicalServices, Color(0xFF34D399)),
            CategoryUi("Education", Icons.Outlined.School, Color(0xFFF472B6)),
            CategoryUi("Salary", Icons.Outlined.Payments, Color(0xFF2DD4BF)),
            CategoryUi("Other", Icons.Outlined.ReceiptLong, Color(0xFF94A3B8)),
        )
    }

    val monthLabel = remember {
        DateTimeFormatter.ofPattern("MMMM yyyy").format(java.time.LocalDate.now())
    }
    val total by remember(spendingExpenses) { derivedStateOf { spendingExpenses.sumOf { it.amount } } }
    val budget = 25_000.0
    val budgetProgress by remember(total) {
        derivedStateOf { (total / budget).toFloat().coerceIn(0f, 1.2f) }
    }

    var showAdd by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        UdhaarResponsiveLayout { contentModifier ->
            LazyColumn(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Column(Modifier.weight(1f)) {
                                Text("Spending", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(monthLabel, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                            }
                            Text("₹${total.toLong()}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(12.dp))
                        BudgetBar(progress = budgetProgress, label = "Budget ₹${budget.toLong()}")
                    }
                }

                item {
                    AnalyticsCard(
                        categories = categories,
                        expenses = spendingExpenses,
                    )
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("All entries", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Add",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary,
                            modifier = Modifier.clickable { showAdd = true },
                        )
                    }
                }

                items(spendingExpenses.sortedByDescending { it.date }) { expense ->
                    val ui = categories.firstOrNull { it.name.equals(expense.category, ignoreCase = true) } ?: categories.last()
                    ExpenseRow(expense = expense, category = ui, onDelete = { viewModel.deleteExpense(expense) })
                }

                item { Spacer(Modifier.height(90.dp)) }
            }
        }

        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add expense")
        }
    }

    if (showAdd) {
        AddExpenseDialog(
            categories = categories,
            onDismiss = { showAdd = false },
            onAdd = { amount, category, account, accountName, description ->
                viewModel.addExpense(
                    amount = amount,
                    category = category,
                    subCategory = null,
                    account = account,
                    accountName = accountName,
                    description = description,
                )
                showAdd = false
            },
        )
    }
}

@Composable
private fun BudgetBar(progress: Float, label: String) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            val pct = (progress.coerceIn(0f, 1f) * 100).toInt()
            Text("$pct%", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(colors.outline.copy(alpha = 0.35f), shape = MaterialTheme.shapes.small),
        ) {
            val fillBrush = Brush.horizontalGradient(listOf(colors.primary, colors.tertiary.copy(alpha = 0.9f)))
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                    .height(10.dp)
                    .background(fillBrush, shape = MaterialTheme.shapes.small),
            )
        }
        if (progress > 1f) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Budget exceeded. Consider reducing non-essential spends.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
            )
        }
    }
}

private data class DonutSegment(val value: Float, val color: Color, val label: String)

@Composable
private fun AnalyticsCard(
    categories: List<CategoryUi>,
    expenses: List<Expense>,
) {
    val colors = MaterialTheme.colorScheme
    val byCategory = remember(expenses) {
        expenses.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.amount }.toFloat() }
    }
    val segments = categories
        .mapNotNull { cat ->
            val value = byCategory.entries.firstOrNull { it.key.equals(cat.name, ignoreCase = true) }?.value ?: 0f
            if (value <= 0f) null else DonutSegment(value, cat.color, cat.name)
        }
        .sortedByDescending { it.value }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DonutChart(segments = segments, modifier = Modifier.size(140.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                segments.take(5).forEach { seg ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).background(seg.color, CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Text(seg.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("₹${seg.value.toLong()}", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    segments: List<DonutSegment>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val total = segments.sumOf { it.value.toDouble() }.toFloat().takeIf { it > 0f } ?: 1f

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = size.minDimension * 0.18f
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = colors.outline.copy(alpha = 0.35f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            var startAngle = -90f
            segments.forEach { seg ->
                val sweep = (seg.value / total) * 360f
                drawArc(
                    color = seg.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                startAngle += sweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text(
                "₹${segments.sumOf { it.value.toDouble() }.toLong()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    category: CategoryUi,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dateText = remember(expense.date) {
        val local = Instant.ofEpochMilli(expense.date).atZone(ZoneId.systemDefault()).toLocalDate()
        local.toString()
    }
    val isCredit = category.name.equals("Salary", ignoreCase = true)
    val amountColor = if (isCredit) colors.secondary else colors.error

    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceVariant.copy(alpha = 0.82f),
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = category.color.copy(alpha = 0.16f),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(category.icon, contentDescription = null, tint = category.color)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(expense.description.ifBlank { category.name }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${expense.category} · ${expense.accountName.ifBlank { expense.account }} · $dateText",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${expense.amount.toLong()}", style = MaterialTheme.typography.titleMedium, color = amountColor, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AddExpenseDialog(
    categories: List<CategoryUi>,
    onDismiss: () -> Unit,
    onAdd: (amount: Double, category: String, account: String, accountName: String, description: String) -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("upi") }
    var accountName by remember { mutableStateOf("UPI") }
    var selectedCategory by remember { mutableStateOf(categories.first().name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        amount.toDoubleOrNull() ?: 0.0,
                        selectedCategory,
                        account,
                        accountName,
                        description.ifBlank { selectedCategory },
                    )
                },
                enabled = amount.isNotBlank(),
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Text("Category", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                categories.chunked(3).take(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.name,
                                onClick = { selectedCategory = cat.name },
                                label = { Text(cat.name) },
                            )
                        }
                    }
                }
                Text("Account", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("upi" to "UPI", "card" to "Card", "bank" to "Bank", "wallet" to "Wallet").forEach { (id, label) ->
                        FilterChip(
                            selected = account == id,
                            onClick = { account = id },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
    )
}
