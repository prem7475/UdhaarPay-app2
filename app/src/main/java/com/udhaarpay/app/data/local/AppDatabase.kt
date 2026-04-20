package com.udhaarpay.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.udhaarpay.app.data.local.dao.BankAccountDao
import com.udhaarpay.app.data.local.dao.CashAccountDao
import com.udhaarpay.app.data.local.dao.CreditCardDao
import com.udhaarpay.app.data.local.dao.DebtDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.dao.InsuranceDao
import com.udhaarpay.app.data.local.dao.InvestmentDao
import com.udhaarpay.app.data.local.dao.SavingsGoalDao
import com.udhaarpay.app.data.local.dao.TicketDao
import com.udhaarpay.app.data.local.dao.UPIPaymentDao
import com.udhaarpay.app.data.local.dao.UserProfileDao
import com.udhaarpay.app.data.local.dao.WalletAccountDao
import com.udhaarpay.app.data.local.entities.BankAccount
import com.udhaarpay.app.data.local.entities.CashAccount
import com.udhaarpay.app.data.local.entities.CreditCard
import com.udhaarpay.app.data.local.entities.Debt
import com.udhaarpay.app.data.local.entities.Expense
import com.udhaarpay.app.data.local.entities.Insurance
import com.udhaarpay.app.data.local.entities.Investment
import com.udhaarpay.app.data.local.entities.SavingsGoal
import com.udhaarpay.app.data.local.entities.Ticket
import com.udhaarpay.app.data.local.entities.UPIPayment
import com.udhaarpay.app.data.local.entities.UserProfile
import com.udhaarpay.app.data.local.entities.WalletAccount

@Database(
    entities = [
        UserProfile::class,
        BankAccount::class,
        CashAccount::class,
        CreditCard::class,
        UPIPayment::class,
        Debt::class,
        Expense::class,
        Ticket::class,
        Investment::class,
        Insurance::class,
        SavingsGoal::class,
        WalletAccount::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun creditCardDao(): CreditCardDao
    abstract fun bankAccountDao(): BankAccountDao
    abstract fun cashAccountDao(): CashAccountDao
    abstract fun upiPaymentDao(): UPIPaymentDao
    abstract fun debtDao(): DebtDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun ticketDao(): TicketDao
    abstract fun investmentDao(): InvestmentDao
    abstract fun insuranceDao(): InsuranceDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun walletAccountDao(): WalletAccountDao
}
