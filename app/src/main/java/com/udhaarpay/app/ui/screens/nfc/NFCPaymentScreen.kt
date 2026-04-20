package com.udhaarpay.app.ui.screens.nfc

import android.nfc.NfcAdapter
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
// import androidx.compose.material.icons.filled.Contactless // Not available in this Compose version
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.data.local.entities.CreditCard
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.viewmodel.NFCViewModel
import kotlinx.coroutines.delay

private enum class NfcPayStage { Ready, Processing, Success }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NFCPaymentScreen(
    onBack: () -> Unit,
    viewModel: NFCViewModel = hiltViewModel()
) {
    val cards by viewModel.cards.collectAsState()
    val selectedCard by viewModel.selectedCard.collectAsState()

    // UI State for animations
    var isExpanded by remember { mutableStateOf(false) } // False = Stack, True = Fan Out
    var isReadyToTap by remember { mutableStateOf(false) } // True when a specific card is selected for payment

    val context = LocalContext.current

    // NFC Check
    LaunchedEffect(Unit) {
        val adapter = NfcAdapter.getDefaultAdapter(context)
        if (adapter == null) {
            Toast.makeText(context, "NFC is not available on this device", Toast.LENGTH_LONG).show()
        } else if (!adapter.isEnabled) {
            Toast.makeText(context, "Please enable NFC in settings", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("NFC Payment") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (cards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No cards available", color = Color.Gray)
                }
            } else {
                // Determine which view to show
                if (isReadyToTap && selectedCard != null) {
                    ActiveCardView(
                        card = selectedCard!!,
                        onCancel = { isReadyToTap = false },
                        onPay = { amount, merchant ->
                            viewModel.simulateNfcPayment(amount = amount, merchant = merchant)
                        },
                    )
                } else {
                    CardStackView(
                        cards = cards,
                        isExpanded = isExpanded,
                        onToggleExpand = { isExpanded = !isExpanded },
                        onSelectCard = { card ->
                            viewModel.selectCard(card)
                            isReadyToTap = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CardStackView(
    cards: List<CreditCard>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectCard: (CreditCard) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = { if (!isExpanded) onToggleExpand() }),
        contentAlignment = Alignment.Center
    ) {
        cards.forEachIndexed { index, card ->
            // Animation values
            val centerIndex = (cards.size - 1) / 2.0f
            val distanceFromCenter = index - centerIndex
            val targetOffset = if (isExpanded) {
                distanceFromCenter * 150.0f // Fan out vertically
            } else {
                index * 10.0f // Stacked with slight offset
            }
            val targetOffsetX = if (isExpanded) distanceFromCenter * 28.0f else 0.0f

            val animatedOffset by animateFloatAsState(
                targetValue = targetOffset,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "offset"
            )
            val animatedOffsetX by animateFloatAsState(
                targetValue = targetOffsetX,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "offset_x",
            )

            val targetScale = if (isExpanded) 1f else 1f - (cards.size - 1 - index) * 0.05f
            val animatedScale by animateFloatAsState(targetScale, label = "scale")

            val targetRotation =
                if (isExpanded) distanceFromCenter * 6f else (index % 2 * 2f - 1f) * 2f // Slight random rotation in stack

            NFCCardItem(
                card = card,
                modifier = Modifier
                    .offset(x = animatedOffsetX.dp, y = animatedOffset.dp)
                    .scale(animatedScale)
                    .graphicsLayer { rotationZ = targetRotation }
                    .zIndex(index.toFloat()) // Ensure correct drawing order
                    .clickable {
                        if (isExpanded) onSelectCard(card) else onToggleExpand()
                    }
            )
        }

        if (!isExpanded) {
            Text(
                "Tap stack to view cards",
                color = Color.Gray,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            )
        }
    }
}

@Composable
fun ActiveCardView(
    card: CreditCard,
    onCancel: () -> Unit,
    onPay: (amount: Double, merchant: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var merchant by remember { mutableStateOf("Coffee Shop") }
    var amount by remember { mutableStateOf("") }

    var stage by remember { mutableStateOf(NfcPayStage.Ready) }
    var pending by remember { mutableStateOf<Pair<Double, String>?>(null) }

    LaunchedEffect(stage) {
        if (stage != NfcPayStage.Processing) return@LaunchedEffect
        val req = pending ?: return@LaunchedEffect
        delay(650)
        onPay(req.first, req.second)
        delay(650)
        stage = NfcPayStage.Success
    }

    // Pulse Animation for "Ready to Tap"
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )

    val cardLift by animateDpAsState(
        targetValue = if (stage == NfcPayStage.Processing) (-18).dp else 0.dp,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "card_lift",
    )
    val cardRotation by animateFloatAsState(
        targetValue = if (stage == NfcPayStage.Processing) -5f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "card_rotation",
    )
    val cardScale by animateFloatAsState(
        targetValue =
            when (stage) {
                NfcPayStage.Ready -> 1.1f
                NfcPayStage.Processing -> 1.14f
                NfcPayStage.Success -> 1.06f
            },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "card_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            when (stage) {
                NfcPayStage.Ready -> "Hold near reader to pay"
                NfcPayStage.Processing -> "Processing tap-to-pay..."
                NfcPayStage.Success -> "Payment complete"
            },
            color = colors.onBackground,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))

        Box(contentAlignment = Alignment.Center) {
            // Ripple Effect
            androidx.compose.animation.AnimatedVisibility(
                visible = stage != NfcPayStage.Success,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .background(colors.primary.copy(alpha = 0.55f), CircleShape),
                )
            }

            // The Card
            NFCCardItem(
                card = card,
                modifier = Modifier
                    .offset(y = cardLift)
                    .scale(cardScale)
                    .graphicsLayer { rotationZ = cardRotation },
                showDetails = true,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        UdhaarCard(modifier = Modifier.fillMaxWidth()) {
            Text("Payment details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = merchant,
                onValueChange = { merchant = it },
                label = { Text("Merchant") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = stage == NfcPayStage.Ready,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                label = { Text("Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = stage == NfcPayStage.Ready,
            )
            Spacer(modifier = Modifier.height(16.dp))
            UdhaarGradientButton(
                text = when (stage) {
                    NfcPayStage.Ready -> "Pay now"
                    NfcPayStage.Processing -> "Processing..."
                    NfcPayStage.Success -> "Done"
                },
                onClick = {
                    when (stage) {
                        NfcPayStage.Ready -> {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (amt <= 0.0) return@UdhaarGradientButton
                            pending = amt to merchant
                            stage = NfcPayStage.Processing
                        }
                        NfcPayStage.Processing -> Unit
                        NfcPayStage.Success -> onCancel()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = when (stage) {
                    NfcPayStage.Ready -> amount.isNotBlank()
                    NfcPayStage.Processing -> false
                    NfcPayStage.Success -> true
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        if (stage == NfcPayStage.Ready) {
            TextButton(onClick = onCancel) {
                Text("Cancel", color = colors.onSurfaceVariant)
            }
        }
    }

    androidx.compose.animation.AnimatedVisibility(
        visible = stage == NfcPayStage.Success,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(180)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                color = colors.surface,
                modifier = Modifier.padding(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(56.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Payment successful", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    val safeAmount = pending?.first ?: (amount.toDoubleOrNull() ?: 0.0)
                    val safeMerchant = pending?.second ?: merchant
                    Text(
                        "Paid ₹${safeAmount.toLong()} to $safeMerchant\nwith ${card.title()}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    UdhaarGradientButton(
                        text = "Done",
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun NFCCardItem(
    card: CreditCard,
    modifier: Modifier = Modifier,
    showDetails: Boolean = false
) {
    // Card Background Gradient
    val isRupay = card.cardType.equals("RuPay", ignoreCase = true)

    val gradient = Brush.linearGradient(
        colors = if (isRupay)
            listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6)) // Blue for Rupay
        else
            listOf(Color(0xFF581C87), Color(0xFFA855F7)) // Purple for others
    )

    Card(
        modifier = modifier
            .width(300.dp)
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Bank Name
                Text(
                    text = card.title(),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Chip Icon
                Box(
                    modifier = Modifier
                        .size(40.dp, 30.dp)
                        .background(Color(0xFFFFD700), RoundedCornerShape(4.dp))
                        .alpha(0.8f)
                )

                // Number and Expiry
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = card.maskedNumber(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (showDetails) {
                        Text(
                            text = card.expiry,
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
