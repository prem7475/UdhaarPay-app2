package com.udhaarpay.app.ui.screens.scanpay

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.screens.nfc.NFCPaymentScreen
import com.udhaarpay.app.ui.viewmodel.NFCViewModel
import com.udhaarpay.app.ui.viewmodel.QrPayMethod
import com.udhaarpay.app.ui.viewmodel.ScanPayViewModel
import java.io.InputStream

private enum class QrMethodUi { Bank, Wallet, UpiLite, RupayCard }

private data class UpiQrPayload(
    val payeeVpa: String,
    val payeeName: String?,
    val amount: Double?,
    val merchantCode: String?,
    val raw: String,
) {
    val isMerchant: Boolean = !merchantCode.isNullOrBlank()
}

@Composable
fun ScanPayScreen() {
    val colors = MaterialTheme.colorScheme
    val payViewModel: ScanPayViewModel = hiltViewModel()

    val bankAccounts by payViewModel.bankAccounts.collectAsState()
    val wallets by payViewModel.wallets.collectAsState()
    val rupayCards by payViewModel.rupayUpiCards.collectAsState()

    var scannedResult by remember { mutableStateOf<String?>(null) }
    var galleryImageUri by remember { mutableStateOf<Uri?>(null) }
    var showNfcDialog by remember { mutableStateOf(false) }
    var showPaid by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        galleryImageUri = uri
        scannedResult = null
        uri?.let {
            val inputStream: InputStream? = context.contentResolver.openInputStream(it)
            inputStream?.use { stream ->
                val bitmap = BitmapFactory.decodeStream(stream)
                scannedResult = decodeQrFromBitmap(bitmap)
            }
        }
    }

    val payload = remember(scannedResult) { scannedResult?.let(::parseUpiQrPayload) }

    var method by remember(payload) { mutableStateOf(QrMethodUi.Bank) }
    var amount by remember(payload) { mutableStateOf(payload?.amount?.toCleanAmountText().orEmpty()) }
    var note by remember(payload) { mutableStateOf(payload?.payeeName ?: payload?.payeeVpa ?: "") }

    var selectedBankId by remember { mutableStateOf<Long?>(null) }
    var selectedWalletId by remember { mutableStateOf<Long?>(null) }
    var selectedCardId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(bankAccounts) {
        if (selectedBankId == null) selectedBankId = bankAccounts.firstOrNull()?.accountId
    }
    LaunchedEffect(wallets) {
        if (selectedWalletId == null) selectedWalletId = wallets.firstOrNull()?.walletId
    }
    LaunchedEffect(rupayCards) {
        if (selectedCardId == null) selectedCardId = rupayCards.firstOrNull()?.cardId
    }

    val amountValue = remember(amount) { amount.toDoubleOrNull() ?: 0.0 }
    val selectedBank = remember(selectedBankId, bankAccounts) { bankAccounts.firstOrNull { it.accountId == selectedBankId } }
    val selectedWallet = remember(selectedWalletId, wallets) { wallets.firstOrNull { it.walletId == selectedWalletId } }
    val upiLiteWallet = remember(wallets) { wallets.firstOrNull { it.name.equals("upi lite", ignoreCase = true) } }

    val hasFunds =
        when (method) {
            QrMethodUi.Bank -> (selectedBank?.balance ?: 0.0) >= amountValue
            QrMethodUi.Wallet -> (selectedWallet?.balance ?: 0.0) >= amountValue
            QrMethodUi.UpiLite -> upiLiteWallet?.let { it.balance >= amountValue } ?: true
            QrMethodUi.RupayCard -> true
        }

    val canPay =
        payload != null &&
            amountValue > 0.0 &&
            hasFunds &&
            when (method) {
                QrMethodUi.Bank -> selectedBankId != null
                QrMethodUi.Wallet -> selectedWalletId != null
                QrMethodUi.UpiLite -> true
                QrMethodUi.RupayCard -> payload.isMerchant && selectedCardId != null
            }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        UdhaarCard(modifier = Modifier.fillMaxWidth()) {
            Text("Scan & Pay", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Scan a QR from gallery or pay via NFC (mock).",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            UdhaarGradientButton(
                text = "Scan QR from gallery",
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            UdhaarGradientButton(
                text = "Pay with NFC",
                onClick = { showNfcDialog = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (galleryImageUri != null) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Result", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Text(
                    scannedResult ?: "Scanning...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (scannedResult?.startsWith("No QR") == true) colors.error else colors.onSurface,
                )
                if (scannedResult != null && payload == null && scannedResult?.startsWith("No QR") != true) {
                    Spacer(Modifier.height(6.dp))
                    Text("Not a UPI payment QR.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
        }

        if (payload != null) {
            val canShowRupay = payload.isMerchant
            val canSelectRupay = rupayCards.isNotEmpty()

            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Pay from QR", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(if (payload.isMerchant) "Merchant QR" else "Personal QR", color = colors.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Text(
                    payload.payeeName ?: payload.payeeVpa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    payload.payeeVpa,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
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

                Spacer(Modifier.height(14.dp))
                Text("Pay using", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { FilterChip(selected = method == QrMethodUi.Bank, onClick = { method = QrMethodUi.Bank }, label = { Text("Bank") }) }
                    item { FilterChip(selected = method == QrMethodUi.Wallet, onClick = { method = QrMethodUi.Wallet }, label = { Text("Wallet") }) }
                    item { FilterChip(selected = method == QrMethodUi.UpiLite, onClick = { method = QrMethodUi.UpiLite }, label = { Text("UPI Lite") }) }
                    if (canShowRupay) {
                        item {
                            FilterChip(
                                selected = method == QrMethodUi.RupayCard,
                                onClick = { method = QrMethodUi.RupayCard },
                                enabled = canSelectRupay,
                                label = { Text("RuPay card (UPI)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                when (method) {
                    QrMethodUi.Bank -> {
                        if (bankAccounts.isEmpty()) {
                            Text("No bank accounts. Add one from Account > Bank accounts.", color = colors.onSurfaceVariant)
                        } else {
                            Text("Select account", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(bankAccounts, key = { it.accountId }) { acct ->
                                    FilterChip(
                                        selected = selectedBankId == acct.accountId,
                                        onClick = { selectedBankId = acct.accountId },
                                        label = { Text(acct.displayName(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    )
                                }
                            }
                            if (!hasFunds) {
                                Spacer(Modifier.height(8.dp))
                                Text("Insufficient bank balance", color = colors.error)
                            }
                        }
                    }

                    QrMethodUi.Wallet -> {
                        if (wallets.isEmpty()) {
                            Text("No wallets. Add one from Account > Wallets.", color = colors.onSurfaceVariant)
                        } else {
                            Text("Select wallet", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(wallets, key = { it.walletId }) { wallet ->
                                    FilterChip(
                                        selected = selectedWalletId == wallet.walletId,
                                        onClick = { selectedWalletId = wallet.walletId },
                                        label = { Text(wallet.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    )
                                }
                            }
                            if (!hasFunds) {
                                Spacer(Modifier.height(8.dp))
                                Text("Insufficient wallet balance", color = colors.error)
                            }
                        }
                    }

                    QrMethodUi.UpiLite -> {
                        Text(upiLiteWallet?.let { "UPI Lite balance: ₹${it.balance.toLong()}" } ?: "UPI Lite (mock)", color = colors.onSurfaceVariant)
                        if (!hasFunds) {
                            Spacer(Modifier.height(8.dp))
                            Text("Insufficient UPI Lite balance", color = colors.error)
                        }
                    }

                    QrMethodUi.RupayCard -> {
                        if (rupayCards.isEmpty()) {
                            Text("No RuPay cards linked to UPI. Add one from Account > Credit cards.", color = colors.onSurfaceVariant)
                        } else {
                            Text("Select RuPay card", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(rupayCards, key = { it.cardId }) { card ->
                                    FilterChip(
                                        selected = selectedCardId == card.cardId,
                                        onClick = { selectedCardId = card.cardId },
                                        label = { Text("${card.issuer} •••• ${card.cardNumberLast4}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                UdhaarGradientButton(
                    text = "Pay now",
                    onClick = {
                        val payMethod =
                            when (method) {
                                QrMethodUi.Bank -> QrPayMethod.Bank(selectedBankId ?: return@UdhaarGradientButton)
                                QrMethodUi.Wallet -> QrPayMethod.Wallet(selectedWalletId ?: return@UdhaarGradientButton)
                                QrMethodUi.UpiLite -> QrPayMethod.UpiLite
                                QrMethodUi.RupayCard -> QrPayMethod.RupayCard(selectedCardId ?: return@UdhaarGradientButton)
                            }
                        payViewModel.payQr(
                            payeeVpa = payload.payeeVpa,
                            payeeName = payload.payeeName,
                            isMerchant = payload.isMerchant,
                            amount = amountValue,
                            method = payMethod,
                            note = note,
                        )
                        showPaid = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canPay,
                )
            }
        }
    }
    }

    if (showNfcDialog) {
        val nfcViewModel: NFCViewModel = hiltViewModel()
        Dialog(onDismissRequest = { showNfcDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .fillMaxHeight(0.92f),
                ) {
                    NFCPaymentScreen(onBack = { showNfcDialog = false }, viewModel = nfcViewModel)
                }
            }
        }
    }

    if (showPaid) {
        AlertDialog(
            onDismissRequest = { showPaid = false },
            confirmButton = { TextButton(onClick = { showPaid = false }) { Text("Done") } },
            title = { Text("Payment successful") },
            text = { Text("Payment saved to Passbook.") },
        )
    }
}

fun decodeQrFromBitmap(bitmap: Bitmap?): String {
    if (bitmap == null) return "No QR found"
    return try {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val source = RGBLuminanceSource(width, height, pixels)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
        val result = MultiFormatReader().decode(binaryBitmap)
        result.text ?: "No QR found"
    } catch (_: Exception) {
        "No QR found"
    }
}

private fun parseUpiQrPayload(text: String): UpiQrPayload? {
    val raw = text.trim()
    val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
    if (!uri.scheme.equals("upi", ignoreCase = true)) return null
    if (!uri.host.equals("pay", ignoreCase = true)) return null

    val vpa = uri.getQueryParameter("pa") ?: return null
    val name = uri.getQueryParameter("pn")
    val amount = uri.getQueryParameter("am")?.toDoubleOrNull()
    val mc = uri.getQueryParameter("mc")

    return UpiQrPayload(
        payeeVpa = vpa,
        payeeName = name,
        amount = amount,
        merchantCode = mc,
        raw = raw,
    )
}

private fun Double.toCleanAmountText(): String {
    if (this == 0.0) return ""
    val longVal = toLong()
    return if (this == longVal.toDouble()) longVal.toString() else toString()
}
