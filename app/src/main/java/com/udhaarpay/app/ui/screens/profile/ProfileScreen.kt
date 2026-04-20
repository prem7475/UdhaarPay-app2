package com.udhaarpay.app.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.UserProfile
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    var showEdit by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    val profile by viewModel.profile.collectAsState()
    val currentProfile =
        profile ?: UserProfile(fullName = "Loading…")

    UdhaarResponsiveLayout { contentModifier ->
        LazyColumn(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primary.copy(alpha = 0.14f),
                            modifier = Modifier.size(64.dp),
                        ) {}
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                currentProfile.fullName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                when (currentProfile.kycStatus.uppercase()) {
                                    "VERIFIED" -> "KYC verified"
                                    "PENDING" -> "KYC pending"
                                    else -> "KYC ${currentProfile.kycStatus.lowercase()}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (currentProfile.kycStatus.uppercase() == "VERIFIED") colors.secondary else colors.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        UdhaarGradientButton(
                            text = "Edit",
                            onClick = { showEdit = true },
                            enabled = profile != null,
                        )
                    }
                }
            }

            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(label = "Email", value = currentProfile.email.ifBlank { "—" })
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(label = "Phone", value = currentProfile.phone.ifBlank { "—" })
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(
                        label = "Address",
                        value =
                            listOfNotNull(
                                currentProfile.address.takeIf { it.isNotBlank() },
                                currentProfile.city.takeIf { it.isNotBlank() },
                                currentProfile.state.takeIf { it.isNotBlank() },
                                currentProfile.pincode.takeIf { it.isNotBlank() },
                            ).joinToString().ifBlank { "—" },
                    )
                }
            }

            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                    Text("KYC", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(label = "PAN", value = currentProfile.panNumber.ifBlank { "—" })
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(
                        label = "Aadhaar",
                        value =
                            currentProfile.aadhaarNumber.takeIf { it.isNotBlank() }?.let { "•••• •••• ${it.takeLast(4)}" } ?: "—",
                    )
                }
            }
        }
    }

    if (showEdit) {
        EditProfileDialog(
            profile = currentProfile,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                viewModel.saveProfile(updated)
                showEdit = false
                showConfirm = true
            },
        )
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            confirmButton = { TextButton(onClick = { showConfirm = false }) { Text("OK") } },
            title = { Text("Profile updated") },
            text = { Text("Your profile has been updated successfully (mock).") },
        )
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit,
) {
    var editName by remember { mutableStateOf(profile.fullName) }
    var editEmail by remember { mutableStateOf(profile.email) }
    var editPhone by remember { mutableStateOf(profile.phone) }
    var editAddress by remember { mutableStateOf(profile.address) }
    var editCity by remember { mutableStateOf(profile.city) }
    var editState by remember { mutableStateOf(profile.state) }
    var editPincode by remember { mutableStateOf(profile.pincode) }
    var editPan by remember { mutableStateOf(profile.panNumber) }
    var editAadhaar by remember { mutableStateOf(profile.aadhaarNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        profile.copy(
                            fullName = editName.ifBlank { profile.fullName },
                            email = editEmail,
                            phone = editPhone,
                            address = editAddress,
                            city = editCity,
                            state = editState,
                            pincode = editPincode,
                            panNumber = editPan,
                            aadhaarNumber = editAadhaar,
                        ),
                    )
                },
                enabled = editName.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Edit profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = editEmail,
                    onValueChange = { editEmail = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = editPhone,
                    onValueChange = { editPhone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = editAddress,
                    onValueChange = { editAddress = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editCity,
                        onValueChange = { editCity = it },
                        label = { Text("City") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = editState,
                        onValueChange = { editState = it },
                        label = { Text("State") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = editPincode,
                    onValueChange = { editPincode = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Pincode") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editPan,
                        onValueChange = { editPan = it.uppercase().take(10) },
                        label = { Text("PAN") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = editAadhaar,
                        onValueChange = { editAadhaar = it.filter { ch -> ch.isDigit() }.take(12) },
                        label = { Text("Aadhaar") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
            }
        },
    )
}
