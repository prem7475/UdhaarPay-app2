package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.BankAccountDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.dao.UPIPaymentDao
import com.udhaarpay.app.data.local.dao.UserProfileDao
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.data.local.entities.UPIPayment
import com.udhaarpay.app.data.local.entities.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class HomeActivity(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val isDebit: Boolean,
    val date: Long,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val bankAccountDao: BankAccountDao,
    private val expenseDao: ExpenseDao,
    private val upiPaymentDao: UPIPaymentDao,
) : ViewModel() {

    val profile: StateFlow<UserProfile?> =
        userProfileDao.getAll()
            .map { it.firstOrNull() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val walletBalance: StateFlow<Double> =
        bankAccountDao.getAll()
            .map { accounts -> accounts.sumOf { it.balance } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val todaySpending: StateFlow<Double> =
        expenseDao.getAll()
            .map { expenses ->
                val today = LocalDate.now()
                val zone = ZoneId.systemDefault()
                expenses
                    .filter { exp ->
                        val d = Instant.ofEpochMilli(exp.date).atZone(zone).toLocalDate()
                        d == today && !exp.direction.equals("CREDIT", ignoreCase = true)
                    }
                    .sumOf { it.amount }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val recentActivity: StateFlow<List<HomeActivity>> =
        combine(
            upiPaymentDao.getAll(),
            expenseDao.getAll(),
        ) { payments, expenses ->
            (payments.map { it.toHomeActivity() } + expenses.map { it.toHomeActivity() })
                .sortedByDescending { it.date }
                .take(6)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (userProfileDao.getAll().first().isEmpty()) {
                userProfileDao.insert(
                    UserProfile(
                        fullName = "Amit Sharma",
                        email = "amit.sharma@email.com",
                        phone = "+91 98765 43210",
                        city = "Mumbai",
                        state = "Maharashtra",
                        kycStatus = "VERIFIED",
                        kycDate = System.currentTimeMillis(),
                    ),
                )
            }
            if (expenseDao.getAll().first().isEmpty()) {
                val month = currentMonthKey()
                expenseDao.insert(
                    Expense(
                        amount = 245.0,
                        category = "Food",
                        account = "upi",
                        accountName = "UPI",
                        description = "Coffee Shop",
                        month = month,
                    ),
                )
                expenseDao.insert(
                    Expense(
                        amount = 1199.0,
                        category = "Shopping",
                        account = "card",
                        accountName = "Card",
                        description = "Groceries",
                        month = month,
                    ),
                )
            }
            if (upiPaymentDao.getAll().first().isEmpty()) {
                upiPaymentDao.insert(
                    UPIPayment(
                        senderUPI = "amit@udhaarpay",
                        recipientUPI = "raj@upi",
                        amount = 500.0,
                        message = "Dinner",
                        status = "SUCCESS",
                        type = "sent",
                    ),
                )
            }
        }
    }

    private fun currentMonthKey(): String {
        val now = LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }
}

private fun UPIPayment.toHomeActivity(): HomeActivity =
    HomeActivity(
        id = "upi:$transactionId",
        title = if (type == "request") "UPI request" else "UPI payment",
        subtitle = recipientUPI.ifBlank { "UPI" },
        amount = amount,
        isDebit = type == "sent",
        date = date,
    )

private fun Expense.toHomeActivity(): HomeActivity =
    HomeActivity(
        id = "exp:$expenseId",
        title = category,
        subtitle = description.ifBlank { accountName.ifBlank { "Expense" } },
        amount = amount,
        isDebit = !direction.equals("CREDIT", ignoreCase = true),
        date = date,
    )
