package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.CreditCardDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.entities.CreditCard
import com.udhaarpay.app.data.local.entities.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class NFCViewModel @Inject constructor(
    private val creditCardDao: CreditCardDao,
    private val expenseDao: ExpenseDao,
) : ViewModel() {

    // State for list of cards
    private val _cards = MutableStateFlow<List<CreditCard>>(emptyList())
    val cards: StateFlow<List<CreditCard>> = _cards.asStateFlow()

    // State for selected card
    private val _selectedCard = MutableStateFlow<CreditCard?>(null)
    val selectedCard: StateFlow<CreditCard?> = _selectedCard.asStateFlow()

    init {
        observeCards()
        seedIfEmpty()
    }

    private fun observeCards() {
        viewModelScope.launch {
            creditCardDao.getAll().collect { cardList ->
                _cards.value = cardList
                if (_selectedCard.value == null) _selectedCard.value = cardList.firstOrNull()
            }
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (creditCardDao.getAll().first().isNotEmpty()) return@launch
            creditCardDao.insert(
                CreditCard(
                    cardNumberLast4 = "3456",
                    cardType = "Visa",
                    issuer = "UdhaarPay",
                    balance = 5_000.0,
                    limit = 25_000.0,
                    expiry = "12/28",
                    status = "ACTIVE",
                    upiLinked = false,
                ),
            )
            creditCardDao.insert(
                CreditCard(
                    cardNumberLast4 = "7788",
                    cardType = "RuPay",
                    issuer = "UdhaarPay",
                    balance = 1_200.0,
                    limit = 15_000.0,
                    expiry = "08/29",
                    status = "ACTIVE",
                    upiLinked = true,
                ),
            )
        }
    }

    fun selectCard(card: CreditCard) {
        _selectedCard.value = card
    }

    fun addCard(card: CreditCard) {
        viewModelScope.launch {
            creditCardDao.insert(card)
        }
    }

    fun deleteCard(card: CreditCard) {
        viewModelScope.launch {
            creditCardDao.delete(card)
        }
    }

    fun simulateNfcPayment(
        amount: Double,
        merchant: String,
    ) {
        val selected = _selectedCard.value ?: return
        val safeAmount = amount.coerceAtLeast(0.0)
        if (safeAmount == 0.0) return

        viewModelScope.launch {
            val updatedCard = selected.copy(balance = selected.balance + safeAmount)
            creditCardDao.update(updatedCard)
            expenseDao.insert(
                Expense(
                    amount = safeAmount,
                    category = "NFC",
                    account = "card",
                    accountName = selected.title(),
                    description = merchant.ifBlank { "Tap to pay" },
                    month = currentMonthKey(),
                ),
            )
            _selectedCard.value = updatedCard
        }
    }

    private fun currentMonthKey(): String {
        val now = LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }
}
