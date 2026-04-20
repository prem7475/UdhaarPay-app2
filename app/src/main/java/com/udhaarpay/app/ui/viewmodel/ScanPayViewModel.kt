package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.BankAccountDao
import com.udhaarpay.app.data.local.dao.CreditCardDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.dao.WalletAccountDao
import com.udhaarpay.app.data.local.entities.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class QrPayMethod {
    data class Bank(val accountId: Long) : QrPayMethod()
    data class Wallet(val walletId: Long) : QrPayMethod()
    data class RupayCard(val cardId: Long) : QrPayMethod()
    data object UpiLite : QrPayMethod()
}

@HiltViewModel
class ScanPayViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val bankAccountDao: BankAccountDao,
    private val walletAccountDao: WalletAccountDao,
    private val creditCardDao: CreditCardDao,
) : ViewModel() {

    val bankAccounts: StateFlow<List<com.udhaarpay.app.data.local.entities.BankAccount>> =
        bankAccountDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val wallets: StateFlow<List<com.udhaarpay.app.data.local.entities.WalletAccount>> =
        walletAccountDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val rupayUpiCards: StateFlow<List<com.udhaarpay.app.data.local.entities.CreditCard>> =
        creditCardDao.getAll()
            .map { list -> list.filter { it.cardType.equals("rupay", ignoreCase = true) && it.upiLinked } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun payQr(
        payeeVpa: String,
        payeeName: String?,
        isMerchant: Boolean,
        amount: Double,
        method: QrPayMethod,
        note: String,
    ) {
        val safeAmount = amount.coerceAtLeast(0.0)
        if (safeAmount == 0.0) return
        if (!isMerchant && method is QrPayMethod.RupayCard) return

        viewModelScope.launch(Dispatchers.IO) {
            val (account, accountName) =
                when (method) {
                    is QrPayMethod.Bank -> {
                        val acct =
                            bankAccountDao.getAll().first().firstOrNull { it.accountId == method.accountId }
                                ?: return@launch
                        if (acct.balance < safeAmount) return@launch
                        bankAccountDao.update(acct.copy(balance = (acct.balance - safeAmount).coerceAtLeast(0.0)))
                        "bank" to acct.displayName()
                    }

                    is QrPayMethod.Wallet -> {
                        val wallet =
                            walletAccountDao.getAll().first().firstOrNull { it.walletId == method.walletId }
                                ?: return@launch
                        if (wallet.balance < safeAmount) return@launch
                        walletAccountDao.update(wallet.copy(balance = (wallet.balance - safeAmount).coerceAtLeast(0.0)))
                        "wallet" to wallet.name
                    }

                    is QrPayMethod.RupayCard -> {
                        val card =
                            creditCardDao.getAll().first().firstOrNull { it.cardId == method.cardId }
                                ?: return@launch
                        if (!card.cardType.equals("rupay", ignoreCase = true) || !card.upiLinked) return@launch
                        creditCardDao.update(card.copy(balance = card.balance + safeAmount))
                        "card" to card.title()
                    }

                    QrPayMethod.UpiLite -> {
                        val upiLiteWallet =
                            walletAccountDao.getAll().first().firstOrNull { it.name.equals("upi lite", ignoreCase = true) }
                        if (upiLiteWallet != null) {
                            if (upiLiteWallet.balance < safeAmount) return@launch
                            walletAccountDao.update(
                                upiLiteWallet.copy(balance = (upiLiteWallet.balance - safeAmount).coerceAtLeast(0.0)),
                            )
                        }
                        "upi_lite" to (upiLiteWallet?.name ?: "UPI Lite")
                    }
                }

            val who = payeeName?.takeIf { it.isNotBlank() } ?: payeeVpa
            expenseDao.insert(
                Expense(
                    amount = safeAmount,
                    direction = "DEBIT",
                    category = "QR Pay",
                    subCategory = if (isMerchant) "Merchant" else "Personal",
                    account = account,
                    accountName = accountName,
                    description = note.ifBlank { who },
                    month = currentMonthKey(),
                ),
            )
        }
    }

    private fun currentMonthKey(): String {
        val now = LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }
}

