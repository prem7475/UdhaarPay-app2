package com.udhaarpay.app.ui.screens.creditcards

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.CreditCard
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.NFCViewModel

@Composable
fun CreditCardScreen(
    viewModel: NFCViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val cards by viewModel.cards.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cards", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Add cards for NFC and online payments (local Room).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    UdhaarGradientButton(text = "Add", icon = Icons.Outlined.Add, onClick = { showAdd = true })
                }
            }

            if (cards.isEmpty()) {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No cards yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Add a card to enable NFC pay and quick checkout.", color = colors.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(cards, key = { it.cardId }) { card ->
                        CreditCardTile(
                            card = card,
                            onDelete = { viewModel.deleteCard(card) },
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddCardDialog(
            onDismiss = { showAdd = false },
            onAdd = { newCard ->
                viewModel.addCard(newCard)
                showAdd = false
            },
        )
    }
}

@Composable
private fun CreditCardTile(
    card: CreditCard,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    val gradient = remember(card.cardType, colors) {
        val base =
            when (card.cardType.lowercase()) {
                "visa" -> listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), colors.tertiary.copy(alpha = 0.22f))
                "rupay" -> listOf(Color(0xFF0F766E), Color(0xFF2DD4BF), colors.primary.copy(alpha = 0.18f))
                else -> listOf(Color(0xFF3B0764), Color(0xFF7C3AED), colors.primary.copy(alpha = 0.22f))
            }
        Brush.linearGradient(base)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .background(gradient)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text(card.title(), style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(card.expiry, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.86f))
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = card.maskedNumber(),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Balance", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                    Spacer(Modifier.height(4.dp))
                    Text("₹${card.balance.toLong()} / ₹${card.limit.toLong()}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Surface(shape = MaterialTheme.shapes.small, color = Color.White.copy(alpha = 0.14f)) {
                    Text(
                        if (card.upiLinked) "UPI linked" else "Not linked",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.9f))
                }
            }
        }
    }
}

@Composable
private fun AddCardDialog(
    onDismiss: () -> Unit,
    onAdd: (CreditCard) -> Unit,
) {
    var last4 by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var limit by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("") }
    var cardType by remember { mutableStateOf("Visa") }
    var upiLinked by remember { mutableStateOf(true) }

    LaunchedEffect(cardType) {
        if (!cardType.equals("RuPay", ignoreCase = true)) upiLinked = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        CreditCard(
                            cardNumberLast4 = last4.takeLast(4).padStart(4, '0'),
                            cardType = cardType,
                            issuer = issuer.ifBlank { "Issuer" },
                            balance = balance.toDoubleOrNull() ?: 0.0,
                            limit = limit.toDoubleOrNull() ?: 0.0,
                            expiry = expiry,
                            status = "ACTIVE",
                            upiLinked = upiLinked && cardType.equals("RuPay", ignoreCase = true),
                        ),
                    )
                },
                enabled = last4.length >= 4,
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add card") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = last4,
                    onValueChange = { last4 = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Last 4 digits") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Visa", "Mastercard", "RuPay").forEach { t ->
                        FilterChip(selected = cardType == t, onClick = { cardType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = { Text("Issuer") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = expiry,
                    onValueChange = { expiry = it },
                    label = { Text("Expiry (MM/YY)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Limit") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = balance,
                        onValueChange = { balance = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Balance") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("UPI linked", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Switch(
                        checked = upiLinked,
                        onCheckedChange = { upiLinked = it },
                        enabled = cardType.equals("RuPay", ignoreCase = true),
                    )
                }
            }
        },
    )
}
