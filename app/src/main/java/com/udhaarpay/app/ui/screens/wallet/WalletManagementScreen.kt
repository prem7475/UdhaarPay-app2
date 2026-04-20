package com.udhaarpay.app.ui.screens.wallet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.WalletAccount
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.WalletViewModel

@Composable
fun WalletManagementScreen(
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val wallets by viewModel.wallets.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Wallets",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onBackground,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Create multiple wallets and choose a default for everyday spending (local Room).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    UdhaarGradientButton(
                        text = "Add",
                        icon = Icons.Outlined.Add,
                        onClick = { showAdd = true },
                    )
                }
            }

            if (wallets.isEmpty()) {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No wallets yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Add a wallet to start organizing your spending.", color = colors.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(wallets, key = { it.walletId }) { wallet ->
                        WalletRow(
                            wallet = wallet,
                            onSetDefault = { viewModel.setDefault(wallet.walletId) },
                            onDelete = { viewModel.deleteWallet(wallet) },
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddWalletDialog(
            onDismiss = { showAdd = false },
            onAdd = { name, balance, makeDefault ->
                viewModel.addWallet(name = name, balance = balance, makeDefault = makeDefault)
                showAdd = false
            },
        )
    }
}

@Composable
private fun WalletRow(
    wallet: WalletAccount,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    UdhaarCard(modifier = Modifier.fillMaxWidth(), shadowElevation = 8.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(wallet.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "₹${wallet.balance.toLong()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.secondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (wallet.isDefault) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colors.secondary.copy(alpha = 0.14f),
                ) {
                    Text(
                        "Default",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Text(
                    "Set default",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier.clickable(onClick = onSetDefault),
                )
            }

            Spacer(Modifier.width(10.dp))
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AddWalletDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, balance: Double, makeDefault: Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var name by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("") }
    var makeDefault by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onAdd(name.ifBlank { "Wallet" }, balance.toDoubleOrNull() ?: 0.0, makeDefault) },
                enabled = name.isNotBlank(),
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("New wallet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Wallet name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Starting balance (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Make default",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { makeDefault = !makeDefault }) {
                        Text(if (makeDefault) "Yes" else "No")
                    }
                }
            }
        },
    )
}
