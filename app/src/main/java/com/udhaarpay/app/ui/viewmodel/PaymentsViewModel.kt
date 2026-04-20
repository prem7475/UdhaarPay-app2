package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.dao.UPIPaymentDao
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.data.local.entities.UPIPayment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val upiPaymentDao: UPIPaymentDao,
    private val expenseDao: ExpenseDao,
) : ViewModel() {

    val payments: StateFlow<List<UPIPayment>> =
        upiPaymentDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun sendMoney(
        senderUpi: String,
        recipientUpi: String,
        amount: Double,
        message: String,
    ) {
        viewModelScope.launch {
            upiPaymentDao.insert(
                UPIPayment(
                    senderUPI = senderUpi,
                    recipientUPI = recipientUpi,
                    amount = amount,
                    message = message,
                    status = "SUCCESS",
                    type = "sent",
                ),
            )
        }
    }

    fun requestMoney(
        senderUpi: String,
        recipientUpi: String,
        amount: Double,
        message: String,
    ) {
        viewModelScope.launch {
            upiPaymentDao.insert(
                UPIPayment(
                    senderUPI = senderUpi,
                    recipientUPI = recipientUpi,
                    amount = amount,
                    message = message,
                    status = "PENDING",
                    type = "request",
                ),
            )
        }
    }

    fun payBill(
        biller: String,
        payUsing: String,
        amount: Double,
    ) {
        val normalizedAccount =
            when {
                payUsing.contains("wallet", ignoreCase = true) -> "wallet"
                payUsing.contains("card", ignoreCase = true) -> "card"
                payUsing.contains("bank", ignoreCase = true) -> "bank"
                else -> "upi"
            }

        viewModelScope.launch {
            expenseDao.insert(
                Expense(
                    amount = amount.coerceAtLeast(0.0),
                    category = "Bills",
                    account = normalizedAccount,
                    accountName = payUsing,
                    description = biller.ifBlank { "Bill payment" },
                    month = currentMonthKey(),
                ),
            )
        }
    }

    fun rechargeMobile(
        mobileNumber: String,
        planName: String,
        payUsing: String,
        amount: Double,
    ) {
        val normalizedAccount =
            when {
                payUsing.contains("wallet", ignoreCase = true) -> "wallet"
                payUsing.contains("card", ignoreCase = true) -> "card"
                payUsing.contains("bank", ignoreCase = true) -> "bank"
                else -> "upi"
            }

        viewModelScope.launch {
            expenseDao.insert(
                Expense(
                    amount = amount.coerceAtLeast(0.0),
                    category = "Recharge",
                    account = normalizedAccount,
                    accountName = payUsing,
                    description = "Mobile $mobileNumber · $planName".trim(),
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
