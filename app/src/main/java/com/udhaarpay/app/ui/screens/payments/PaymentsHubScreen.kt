package com.udhaarpay.app.ui.screens.payments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.navigation.UdhaarRoutes
import com.udhaarpay.app.ui.viewmodel.PaymentsViewModel

@Composable
fun PaymentsHubScreen(
    onNavigate: (String) -> Unit,
    viewModel: PaymentsViewModel = hiltViewModel(),
) {
    val tabs = listOf("Send", "Request", "NFC", "Bills", "Recharge")
    var selectedTab by remember { mutableStateOf(0) }
    val payments by viewModel.payments.collectAsState()

    UdhaarResponsiveLayout { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                    edgePadding = 0.dp,
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }

            item {
                when (selectedTab) {
                    0 -> SendMoneyTab(onSend = { recipient, amount, note ->
                        viewModel.sendMoney(
                            senderUpi = "amit@udhaarpay",
                            recipientUpi = recipient,
                            amount = amount,
                            message = note,
                        )
                    })

                    1 -> RequestMoneyTab(onRequest = { from, amount, note ->
                        viewModel.requestMoney(
                            senderUpi = "amit@udhaarpay",
                            recipientUpi = from,
                            amount = amount,
                            message = note,
                        )
                    })

                    2 -> NfcPayTab(onNavigate = onNavigate)
                    3 -> BillPayTab(onPay = { biller, payUsing, amount ->
                        viewModel.payBill(
                            biller = biller,
                            payUsing = payUsing,
                            amount = amount,
                        )
                    })

                    4 -> RechargeTab(onRecharge = { mobile, plan, payUsing, amount ->
                        viewModel.rechargeMobile(
                            mobileNumber = mobile,
                            planName = plan,
                            payUsing = payUsing,
                            amount = amount,
                        )
                    })
                }
            }

            if (payments.isNotEmpty()) {
                item {
                    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Recent UPI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        payments.take(5).forEach { p ->
                            Text(
                                "• ${p.type.uppercase()} ₹${p.amount.toLong()} → ${p.recipientUPI} (${p.status})",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SendMoneyTab(
    onSend: (recipientUpi: String, amount: Double, note: String) -> Unit,
) {
    var recipient by remember { mutableStateOf("raj@upi") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("UPI") }
    var showSuccess by remember { mutableStateOf(false) }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Send money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = recipient,
            onValueChange = { recipient = it },
            label = { Text("Recipient UPI / Contact") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
            label = { Text("Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = method == "UPI",
                onClick = { method = "UPI" },
                label = { Text("UPI") },
            )
            FilterChip(
                selected = method == "Bank",
                onClick = { method = "Bank" },
                label = { Text("Bank") },
            )
        }
        Spacer(Modifier.height(16.dp))
        UdhaarGradientButton(
            text = "Send",
            onClick = {
                onSend(recipient, amount.toDoubleOrNull() ?: 0.0, note)
                showSuccess = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = recipient.isNotBlank() && amount.isNotBlank(),
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            confirmButton = {
                TextButton(onClick = { showSuccess = false }) { Text("Done") }
            },
            title = { Text("Payment sent") },
            text = {
                Text("Sent ₹${amount.ifBlank { "0" }} to $recipient via $method.")
            },
        )
    }
}

@Composable
private fun RequestMoneyTab(
    onRequest: (fromUpi: String, amount: Double, note: String) -> Unit,
) {
    var from by remember { mutableStateOf("priya@upi") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Request money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = from,
            onValueChange = { from = it },
            label = { Text("From (UPI / Contact)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
            label = { Text("Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Message (optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(16.dp))
        UdhaarGradientButton(
            text = "Request",
            onClick = {
                onRequest(from, amount.toDoubleOrNull() ?: 0.0, note)
                showSuccess = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = from.isNotBlank() && amount.isNotBlank(),
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            confirmButton = {
                TextButton(onClick = { showSuccess = false }) { Text("OK") }
            },
            title = { Text("Request created") },
            text = { Text("Requested ₹${amount.ifBlank { "0" }} from $from.") },
        )
    }
}

@Composable
private fun NfcPayTab(onNavigate: (String) -> Unit) {
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("NFC / Scan & Pay", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Tap-to-pay with your linked cards, or scan a QR from your gallery.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            UdhaarGradientButton(
                text = "NFC Pay",
                onClick = { onNavigate(UdhaarRoutes.NfcPay) },
                modifier = Modifier.weight(1f),
            )
            UdhaarGradientButton(
                text = "Scan QR",
                onClick = { onNavigate(UdhaarRoutes.ScanPay) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BillPayTab(
    onPay: (biller: String, payUsing: String, amount: Double) -> Unit,
) {
    var biller by remember { mutableStateOf("Electricity") }
    var account by remember { mutableStateOf("Main Wallet") }
    var amount by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Pay bills", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = biller,
            onValueChange = { biller = it },
            label = { Text("Biller") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = account,
            onValueChange = { account = it },
            label = { Text("Pay using") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
            label = { Text("Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(16.dp))
        UdhaarGradientButton(
            text = "Pay bill",
            onClick = {
                onPay(biller, account, amount.toDoubleOrNull() ?: 0.0)
                showSuccess = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = amount.isNotBlank(),
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            confirmButton = { TextButton(onClick = { showSuccess = false }) { Text("Done") } },
            title = { Text("Paid successfully") },
            text = { Text("Paid ₹${amount.ifBlank { "0" }} to $biller using $account.") },
        )
    }
}

@Composable
private fun RechargeTab(
    onRecharge: (mobile: String, plan: String, payUsing: String, amount: Double) -> Unit,
) {
    var mobile by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf("Unlimited 1.5GB/day") }
    var amount by remember { mutableStateOf("299") }
    var payUsing by remember { mutableStateOf("UPI") }
    var showSuccess by remember { mutableStateOf(false) }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Mobile recharge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = mobile,
            onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
            label = { Text("Mobile number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = plan,
            onValueChange = { plan = it },
            label = { Text("Plan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = payUsing,
            onValueChange = { payUsing = it },
            label = { Text("Pay using") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
            label = { Text("Amount (₹)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(16.dp))
        UdhaarGradientButton(
            text = "Recharge",
            onClick = {
                onRecharge(mobile, plan, payUsing, amount.toDoubleOrNull() ?: 0.0)
                showSuccess = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = mobile.length == 10 && amount.isNotBlank(),
        )
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { showSuccess = false },
            confirmButton = { TextButton(onClick = { showSuccess = false }) { Text("OK") } },
            title = { Text("Recharge successful") },
            text = { Text("Recharged $mobile with $plan for ₹${amount.ifBlank { "0" }}.") },
        )
    }
}
