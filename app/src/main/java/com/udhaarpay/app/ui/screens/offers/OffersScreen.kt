package com.udhaarpay.app.ui.screens.offers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class Offer(
    val title: String,
    val description: String,
    val validity: String,
)

@Composable
fun OffersScreen() {
    val colors = MaterialTheme.colorScheme
    val today = remember { LocalDate.now() }
    val dateFormat = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val offers = remember(today, dateFormat) {
        listOf(
            Offer("10% Cashback on UPI", "Get 10% cashback on your next UPI payment above ₹500.", "Valid till ${today.plusDays(14).format(dateFormat)}"),
            Offer("Movie ticket discount", "Flat ₹100 off on bookings via UdhaarPay (mock).", "Valid till ${today.plusDays(21).format(dateFormat)}"),
            Offer("Bill payment reward", "Pay any utility bill and get ₹50 wallet credit.", "Valid till ${today.plusDays(30).format(dateFormat)}"),
            Offer("Refer & earn", "Refer a friend and earn ₹200 for each successful signup.", "No expiry"),
        )
    }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Offers & rewards", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Cashbacks, referrals and seasonal deals (mock).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(offers) { offer ->
                    UdhaarCard(modifier = Modifier.fillMaxWidth(), shadowElevation = 8.dp) {
                        Text(offer.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(offer.description, color = colors.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Text(offer.validity, style = MaterialTheme.typography.labelLarge, color = colors.tertiary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
