package com.udhaarpay.app.ui.screens.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import java.time.LocalDate

private data class Reminder(
    val title: String,
    val amount: Int,
    val dueDate: LocalDate,
    val paid: Boolean,
)

@Composable
fun RemindersScreen() {
    val colors = MaterialTheme.colorScheme
    val today = remember { LocalDate.now() }
    val reminders = remember(today) {
        listOf(
            Reminder("Electricity bill", 1800, today.plusDays(3), paid = false),
            Reminder("Credit card payment", 2000, today.plusDays(7), paid = false),
            Reminder("Mobile recharge", 299, today.minusDays(1), paid = true),
            Reminder("DTH recharge", 450, today.plusDays(5), paid = false),
        )
    }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Reminders", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Upcoming bills and renewals (mock).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(reminders) { reminder ->
                    ReminderRow(reminder = reminder)
                }
            }
        }
    }
}

@Composable
private fun ReminderRow(reminder: Reminder) {
    val colors = MaterialTheme.colorScheme
    val statusColor = if (reminder.paid) colors.secondary else colors.error

    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceVariant.copy(alpha = 0.82f),
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = statusColor.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = statusColor)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text("Due ${reminder.dueDate}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${reminder.amount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = if (reminder.paid) colors.secondary else colors.error)
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        if (reminder.paid) "Paid" else "Unpaid",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor,
                    )
                }
            }
        }
    }
}
