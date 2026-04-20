package com.udhaarpay.app.di

import android.content.Context
import androidx.room.Room
import com.udhaarpay.app.data.local.AppDatabase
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "udhaarpay_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideCreditCardDao(appDatabase: AppDatabase): CreditCardDao {
        return appDatabase.creditCardDao()
    }

    @Provides
    fun provideBankAccountDao(appDatabase: AppDatabase): BankAccountDao {
        return appDatabase.bankAccountDao()
    }

    @Provides
    fun provideCashAccountDao(appDatabase: AppDatabase): CashAccountDao {
        return appDatabase.cashAccountDao()
    }

    @Provides
    fun provideUserProfileDao(appDatabase: AppDatabase): UserProfileDao = appDatabase.userProfileDao()

    @Provides
    fun provideUpiPaymentDao(appDatabase: AppDatabase): UPIPaymentDao = appDatabase.upiPaymentDao()

    @Provides
    fun provideDebtDao(appDatabase: AppDatabase): DebtDao = appDatabase.debtDao()

    @Provides
    fun provideExpenseDao(appDatabase: AppDatabase): ExpenseDao = appDatabase.expenseDao()

    @Provides
    fun provideTicketDao(appDatabase: AppDatabase): TicketDao = appDatabase.ticketDao()

    @Provides
    fun provideInvestmentDao(appDatabase: AppDatabase): InvestmentDao = appDatabase.investmentDao()

    @Provides
    fun provideInsuranceDao(appDatabase: AppDatabase): InsuranceDao = appDatabase.insuranceDao()

    @Provides
    fun provideSavingsGoalDao(appDatabase: AppDatabase): SavingsGoalDao = appDatabase.savingsGoalDao()

    @Provides
    fun provideWalletAccountDao(appDatabase: AppDatabase): WalletAccountDao = appDatabase.walletAccountDao()
}
