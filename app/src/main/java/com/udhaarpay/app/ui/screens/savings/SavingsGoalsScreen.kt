package com.udhaarpay.app.ui.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.SavingsGoal
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.viewmodel.SavingsGoalsViewModel

@Composable
fun SavingsGoalsScreen(
    viewModel: SavingsGoalsViewModel = hiltViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val goals by viewModel.goals.collectAsState()

    var showAdd by remember { mutableStateOf(false) }
    var addMoneyFor by remember { mutableStateOf<SavingsGoal?>(null) }
    var configureAutoFor by remember { mutableStateOf<SavingsGoal?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        UdhaarResponsiveLayout { contentModifier ->
            LazyColumn(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Savings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Set goals, track progress and automate small deposits. This is a premium UI prototype with mock data.",
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Tip: Automate ₹500/week towards your top goal to stay on track.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                items(goals, key = { it.goalId }) { goal ->
                    GoalCard(
                        goal = goal,
                        onAddMoney = { addMoneyFor = goal },
                        onToggleAutoSave = { enabled ->
                            if (enabled) {
                                configureAutoFor = goal
                            } else {
                                viewModel.setAutoSave(goal, enabled = false)
                            }
                        },
                        onDelete = { viewModel.deleteGoal(goal) },
                    )
                }

                item { Spacer(Modifier.height(90.dp)) }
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
            Icon(Icons.Outlined.Add, contentDescription = "Add goal")
        }
    }

    if (showAdd) {
        AddGoalDialog(
            onDismiss = { showAdd = false },
            onAdd = { name, target ->
                viewModel.createGoal(name = name, targetAmount = target.toDouble())
                showAdd = false
            },
        )
    }

    val addToGoal = addMoneyFor
    if (addToGoal != null) {
        AddMoneyDialog(
            goalName = addToGoal.name,
            onDismiss = { addMoneyFor = null },
            onAdd = { amount ->
                viewModel.addMoney(addToGoal, amount)
                addMoneyFor = null
            },
        )
    }

    val configure = configureAutoFor
    if (configure != null) {
        AutoSaveDialog(
            goal = configure,
            onDismiss = { configureAutoFor = null },
            onSave = { amount ->
                viewModel.setAutoSave(configure, enabled = true, amount = amount)
                configureAutoFor = null
            },
        )
    }
}

@Composable
private fun GoalCard(
    goal: SavingsGoal,
    onAddMoney: () -> Unit,
    onToggleAutoSave: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val progress by remember(goal) {
        derivedStateOf { (goal.savedAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f) }
    }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = colors.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Savings, contentDescription = null, tint = colors.primary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(goal.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "₹${goal.savedAmount.toLong()} / ₹${goal.targetAmount.toLong()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = colors.onSurface, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(colors.outline.copy(alpha = 0.35f), shape = MaterialTheme.shapes.small),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(10.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.primary, colors.tertiary.copy(alpha = 0.9f)),
                        ),
                        shape = MaterialTheme.shapes.small,
                    ),
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Add money",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier.clickable(onClick = onAddMoney),
            )
            Spacer(Modifier.width(12.dp))
            if (goal.autoSaveEnabled) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colors.secondary.copy(alpha = 0.12f),
                ) {
                    Text(
                        "Auto ₹${goal.autoSaveAmount.toLong()}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Switch(
                checked = goal.autoSaveEnabled,
                onCheckedChange = onToggleAutoSave,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Delete",
                style = MaterialTheme.typography.labelLarge,
                color = colors.error,
                modifier = Modifier.clickable(onClick = onDelete),
            )
        }
    }
}

@Composable
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, target: Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onAdd(name.ifBlank { "Goal" }, target.toIntOrNull() ?: 0) },
                enabled = target.isNotBlank(),
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("New goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
    )
}

@Composable
private fun AddMoneyDialog(
    goalName: String,
    onDismiss: () -> Unit,
    onAdd: (Double) -> Unit,
) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onAdd(amount.toDoubleOrNull() ?: 0.0) },
                enabled = amount.isNotBlank(),
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Add money") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Goal: $goalName", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
    )
}

@Composable
private fun AutoSaveDialog(
    goal: SavingsGoal,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    var amount by remember { mutableStateOf(if (goal.autoSaveAmount > 0.0) goal.autoSaveAmount.toLong().toString() else "500") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onSave(amount.toDoubleOrNull() ?: 0.0) },
                enabled = amount.isNotBlank(),
            ) { Text("Enable") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Auto-save (mock)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Automate small deposits for “${goal.name}”.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount per week (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
    )
}
