package com.udhaarpay.app.ui.screens.bankaccounts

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.BankAccount
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.BankAccountViewModel

private enum class BankAdjustMode { Add, Withdraw }

@Composable
fun BankAccountScreen(
    viewModel: BankAccountViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val accounts by viewModel.accounts.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var adjustFor by remember { mutableStateOf<Pair<BankAccount, BankAdjustMode>?>(null) }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Bank accounts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Add and manage linked accounts (local Room, mock-friendly).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                UdhaarGradientButton(
                    text = "Add account",
                    icon = Icons.Outlined.Add,
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (accounts.isEmpty()) {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No accounts yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Add a bank account to start using transfers and bill payments.", color = colors.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(accounts, key = { it.accountId }) { account ->
                        BankAccountRow(
                            account = account,
                            onAddMoney = { adjustFor = account to BankAdjustMode.Add },
                            onWithdraw = { adjustFor = account to BankAdjustMode.Withdraw },
                            onDelete = { viewModel.deleteBankAccount(account) },
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBankAccountDialog(
            onAdd = { bankName, accountNumber, ifsc, holderName ->
                viewModel.addBankAccount(
                    BankAccount(
                        bankName = bankName,
                        accountNumber = accountNumber,
                        ifscCode = ifsc,
                        accountHolderName = holderName,
                    ),
                )
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
        )
    }

    val adjust = adjustFor
    if (adjust != null) {
        AdjustBalanceDialog(
            account = adjust.first,
            mode = adjust.second,
            onDismiss = { adjustFor = null },
            onConfirm = { amount, note ->
                when (adjust.second) {
                    BankAdjustMode.Add -> viewModel.addMoney(adjust.first, amount, note)
                    BankAdjustMode.Withdraw -> viewModel.withdrawMoney(adjust.first, amount, note)
                }
                adjustFor = null
            },
        )
    }
}

@Composable
private fun BankAccountRow(
    account: BankAccount,
    onAddMoney: () -> Unit,
    onWithdraw: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceVariant.copy(alpha = 0.82f),
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top,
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
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = colors.primary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(account.bankName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${account.maskedNumber()} · ${account.ifscCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(account.accountHolderName, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Balance", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "₹${account.balance.toLong()}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.secondary,
                        )
                    }
                    FilledTonalButton(onClick = onAddMoney) { Text("Add") }
                    OutlinedButton(onClick = onWithdraw) { Text("Withdraw") }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = colors.error)
            }
        }
    }
}

@Composable
private fun AddBankAccountDialog(
    onAdd: (bankName: String, accountNumber: String, ifsc: String, holderName: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var bankName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var ifsc by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onAdd(bankName, accountNumber, ifsc, holderName) },
                enabled = bankName.isNotBlank() && accountNumber.isNotBlank() && ifsc.isNotBlank() && holderName.isNotBlank(),
            ) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add bank account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Account number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { ifsc = it },
                    label = { Text("IFSC") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("Account holder") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        },
    )
}

@Composable
private fun AdjustBalanceDialog(
    account: BankAccount,
    mode: BankAdjustMode,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val amountValue = remember(amount) { amount.toDoubleOrNull() ?: 0.0 }
    val isWithdraw = mode == BankAdjustMode.Withdraw
    val canProceed = amountValue > 0.0 && (!isWithdraw || amountValue <= account.balance)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onConfirm(amountValue, note) },
                enabled = canProceed,
            ) { Text(if (mode == BankAdjustMode.Add) "Add" else "Withdraw") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (mode == BankAdjustMode.Add) "Add money" else "Withdraw money") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(account.displayName(), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        if (isWithdraw && amountValue > account.balance) {
                            Text("Insufficient balance", color = colors.error)
                        }
                    },
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        },
    )
}
