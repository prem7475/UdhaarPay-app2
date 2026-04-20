package com.udhaarpay.app.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.data.local.entities.UPIPayment
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.ExpenseViewModel
import com.udhaarpay.app.ui.viewmodel.PaymentsViewModel
import java.time.Instant
import java.time.ZoneId

private data class TxnUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isDebit: Boolean,
    val date: Long,
    val icon: ImageVector,
)

@Composable
fun TransactionsScreen(
    paymentsViewModel: PaymentsViewModel = hiltViewModel(),
    expenseViewModel: ExpenseViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val payments by paymentsViewModel.payments.collectAsState()
    val expenses by expenseViewModel.expenses.collectAsState()

    val all = remember(payments, expenses) {
        (payments.map { it.toTxnUi() } + expenses.map { it.toTxnUi() })
            .sortedByDescending { it.date }
    }

    var filter by remember { mutableStateOf("All") }
    val filtered = remember(filter, all) {
        when (filter) {
            "In" -> all.filter { !it.isDebit }
            "Out" -> all.filter { it.isDebit }
            else -> all
        }
    }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Transactions", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "UPI + expenses combined from local Room (mock-first, user-editable).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = filter == "All", onClick = { filter = "All" }, label = { Text("All") })
                    FilterChip(selected = filter == "Out", onClick = { filter = "Out" }, label = { Text("Spent") })
                    FilterChip(selected = filter == "In", onClick = { filter = "In" }, label = { Text("Received") })
                }
            }

            if (filtered.isEmpty()) {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No transactions yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Create one from Payments or Expenses and it will show up here.", color = colors.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtered, key = { it.id }) { txn ->
                        TransactionRow(txn = txn)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(txn: TxnUi) {
    val colors = MaterialTheme.colorScheme
    val amountColor = if (txn.isDebit) colors.error else colors.secondary
    val dateText = remember(txn.date) {
        Instant.ofEpochMilli(txn.date).atZone(ZoneId.systemDefault()).toLocalDate().toString()
    }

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
                color = amountColor.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(txn.icon, contentDescription = null, tint = amountColor)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    txn.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "$dateText · ${txn.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                (if (txn.isDebit) "-" else "+") + "₹${txn.amount.toLong()}",
                style = MaterialTheme.typography.titleMedium,
                color = amountColor,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun UPIPayment.toTxnUi(): TxnUi {
    val isDebit = type.equals("sent", ignoreCase = true)
    return TxnUi(
        id = "upi:$transactionId",
        title = "UPI • ${recipientUPI.ifBlank { "Payment" }}",
        subtitle = status,
        amount = amount,
        isDebit = isDebit,
        date = date,
        icon = if (isDebit) Icons.Outlined.ArrowUpward else Icons.Outlined.ArrowDownward,
    )
}

private fun Expense.toTxnUi(): TxnUi {
    val isCredit = direction.equals("CREDIT", ignoreCase = true)
    return TxnUi(
        id = "exp:$expenseId",
        title = category,
        subtitle = description.ifBlank { accountName.ifBlank { account } },
        amount = amount,
        isDebit = !isCredit,
        date = date,
        icon = if (isCredit) Icons.Outlined.Payments else Icons.Outlined.ReceiptLong,
    )
}
