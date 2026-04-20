package com.udhaarpay.app.ui.screens.insurance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.Insurance
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.InsuranceViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun InsuranceScreen(
    viewModel: InsuranceViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val policies by viewModel.policies.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        UdhaarResponsiveLayout { contentModifier ->
            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Insurance", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Policies, premiums and renewals (local + mock-friendly).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(policies, key = { it.policyId }) { policy ->
                        PolicyRow(policy = policy)
                    }
                    item { Spacer(Modifier.height(90.dp)) }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add policy")
        }
    }

    if (showAdd) {
        AddPolicyDialog(
            onDismiss = { showAdd = false },
            onAdd = { type, provider, premium, coverage, expiry ->
                viewModel.addPolicy(
                    policyType = type,
                    provider = provider,
                    premium = premium,
                    coverage = coverage,
                    expiryDate = expiry.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                )
                showAdd = false
            },
        )
    }
}

@Composable
private fun PolicyRow(policy: Insurance) {
    val colors = MaterialTheme.colorScheme
    val active = policy.status.equals("ACTIVE", ignoreCase = true)
    val statusColor = if (active) colors.secondary else colors.error
    val expiryText = remember(policy.expiryDate) {
        Instant.ofEpochMilli(policy.expiryDate).atZone(ZoneId.systemDefault()).toLocalDate().toString()
    }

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
                val icon = policyIcon(policy.policyType)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = statusColor)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${policy.policyType} • ${policy.provider}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Premium ₹${policy.premium.toLong()} · Expires $expiryText",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                if (policy.coverage.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Coverage ${policy.coverage}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
            Surface(shape = MaterialTheme.shapes.small, color = statusColor.copy(alpha = 0.14f)) {
                Text(
                    if (active) "Active" else policy.status,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                )
            }
        }
    }
}

private fun policyIcon(type: String): ImageVector =
    when (type.lowercase()) {
        "health" -> Icons.Outlined.FavoriteBorder
        "car", "vehicle" -> Icons.Outlined.DirectionsCar
        "travel" -> Icons.Outlined.FlightTakeoff
        "home" -> Icons.Outlined.Home
        else -> Icons.Outlined.Shield
    }

@Composable
private fun AddPolicyDialog(
    onDismiss: () -> Unit,
    onAdd: (type: String, provider: String, premium: Double, coverage: String, expiry: LocalDate) -> Unit,
) {
    var type by remember { mutableStateOf("Health") }
    var provider by remember { mutableStateOf("") }
    var premium by remember { mutableStateOf("") }
    var coverage by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf(LocalDate.now().plusMonths(6)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        type.ifBlank { "Health" },
                        provider.ifBlank { "Provider" },
                        premium.toDoubleOrNull() ?: 0.0,
                        coverage,
                        expiry,
                    )
                },
                enabled = premium.isNotBlank(),
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add policy") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Policy type") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Provider") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = premium,
                    onValueChange = { premium = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Premium (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = coverage,
                    onValueChange = { coverage = it },
                    label = { Text("Coverage") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = expiry.toString(),
                    onValueChange = {},
                    label = { Text("Expiry date") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    singleLine = true,
                )
                Text("Expiry editing can be added next (date picker).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
