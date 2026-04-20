package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.TicketDao
import com.udhaarpay.app.data.local.entities.Ticket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TicketViewModel @Inject constructor(
    private val ticketDao: TicketDao,
) : ViewModel() {

    val tickets: StateFlow<List<Ticket>> =
        ticketDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun bookTicket(
        ticketType: String,
        title: String,
        provider: String,
        seats: String,
        amount: Double,
    ) {
        viewModelScope.launch {
            ticketDao.insert(
                Ticket(
                    ticketType = ticketType,
                    title = title,
                    provider = provider,
                    seats = seats,
                    amount = amount,
                    status = "CONFIRMED",
                ),
            )
        }
    }
}

