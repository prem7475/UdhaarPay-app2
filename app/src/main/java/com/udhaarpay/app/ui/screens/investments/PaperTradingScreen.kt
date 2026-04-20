package com.udhaarpay.app.ui.screens.investments

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.viewmodel.MarketDataMode
import com.udhaarpay.app.ui.viewmodel.PaperTradingViewModel
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs

private const val RupeeSymbol = "\u20B9"

@Composable
fun PaperTradingScreen(
    viewModel: PaperTradingViewModel,
) {
    val quotes by viewModel.quotes.collectAsState()
    val mode by viewModel.marketDataMode.collectAsState()
    val autoEnabled by viewModel.autoRsiStrategyEnabled.collectAsState()
    val cash by viewModel.cash.collectAsState()
    val holdings by viewModel.holdings.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val history by viewModel.priceHistory.collectAsState()
    val lastError by viewModel.lastError.collectAsState()

    var selectedSymbol by remember(quotes) { mutableStateOf(quotes.firstOrNull()?.symbol ?: "IDX:NIFTY 50") }
    var qtyText by remember { mutableStateOf("1") }

    LaunchedEffect(selectedSymbol, autoEnabled) {
        if (autoEnabled) {
            viewModel.setAutoRsiStrategy(true, selectedSymbol)
        }
    }

    val marketValue =
        holdings.values.sumOf { holding ->
            val lastPrice = quotes.firstOrNull { it.symbol == holding.symbol }?.price ?: holding.avgPrice
            lastPrice * holding.quantity
        }
    val costBasis = holdings.values.sumOf { it.avgPrice * it.quantity }
    val unrealized = marketValue - costBasis
    val equity = cash + marketValue

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Paper trading", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (mode == MarketDataMode.LIVE) {
                        "Live quotes (Yahoo) update ~2s. Start cash: ${RupeeSymbol}10,00,000."
                    } else {
                        "Mock quotes update every 1s. Start cash: ${RupeeSymbol}10,00,000."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = mode == MarketDataMode.MOCK,
                        onClick = { viewModel.setMarketDataMode(MarketDataMode.MOCK) },
                        label = { Text("Mock") },
                    )
                    FilterChip(
                        selected = mode == MarketDataMode.LIVE,
                        onClick = { viewModel.setMarketDataMode(MarketDataMode.LIVE) },
                        label = { Text("Live") },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text("Equity", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("${RupeeSymbol}${equity.toLong()}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("P&L", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        val pnlColor = if (unrealized >= 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        Text(
                            (if (unrealized >= 0) "+" else "-") + "${RupeeSymbol}${abs(unrealized).toLong()}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = pnlColor,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Cash: ${RupeeSymbol}${cash.toLong()} | Holdings: ${RupeeSymbol}${marketValue.toLong()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (quotes.isNotEmpty()) {
            item {
                UdhaarCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Text("Watchlist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(quotes) { quote ->
                            FilterChip(
                                selected = selectedSymbol == quote.symbol,
                                onClick = { selectedSymbol = quote.symbol },
                                label = {
                                    Text(
                                        "${quote.symbol} | ${RupeeSymbol}${quote.price.toLong()} (${String.format("%.2f", quote.changePct)}%)",
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        item {
            val ltp = quotes.firstOrNull { it.symbol == selectedSymbol }?.price ?: 0.0
            val prices = history[selectedSymbol].orEmpty()
            val rsi = calculateRsi(prices, period = 14)
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text(selectedSymbol, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("LTP: ${RupeeSymbol}${ltp.toLong()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                PriceSparkline(values = prices)
                Spacer(Modifier.height(14.dp))

                val rsiText = rsi?.let { String.format("%.1f", it) } ?: "--"
                val rsiColor =
                    when {
                        rsi == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        rsi < 30.0 -> MaterialTheme.colorScheme.secondary
                        rsi > 70.0 -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                Text(
                    "RSI 14: $rsiText",
                    style = MaterialTheme.typography.bodySmall,
                    color = rsiColor,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = autoEnabled,
                        onClick = { viewModel.setAutoRsiStrategy(!autoEnabled, selectedSymbol) },
                        label = { Text("Auto RSI") },
                    )
                    Text(
                        "Buys <30, sells >70",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                val qty = qtyText.toIntOrNull() ?: 0
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    UdhaarGradientButton(
                        text = "Buy",
                        onClick = { viewModel.buy(selectedSymbol, qty) },
                        enabled = qty > 0,
                        modifier = Modifier.weight(1f),
                    )
                    UdhaarGradientButton(
                        text = "Sell",
                        onClick = { viewModel.sell(selectedSymbol, qty) },
                        enabled = qty > 0,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Holdings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                if (holdings.isEmpty()) {
                    Text("No positions yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    holdings.values.forEach { holding ->
                        val ltp = quotes.firstOrNull { it.symbol == holding.symbol }?.price ?: holding.avgPrice
                        val mv = ltp * holding.quantity
                        val pnl = mv - (holding.avgPrice * holding.quantity)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(holding.symbol, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text("${holding.quantity} @ ${RupeeSymbol}${holding.avgPrice.toLong()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Value: ${RupeeSymbol}${mv.toLong()} | P&L: ${(if (pnl >= 0) "+" else "-")}${RupeeSymbol}${abs(pnl).toLong()}",
                            color = if (pnl >= 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Recent orders", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                if (orders.isEmpty()) {
                    Text("No orders yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    orders.take(12).forEach { order ->
                        val time =
                            Instant.ofEpochMilli(order.createdAt).atZone(ZoneId.systemDefault()).toLocalTime().toString()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${order.side} ${order.symbol}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text("${RupeeSymbol}${order.price.toLong()} x${order.quantity}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (lastError != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            confirmButton = { TextButton(onClick = viewModel::clearError) { Text("OK") } },
            title = { Text("Couldn't place order") },
            text = { Text(lastError ?: "") },
        )
    }
}

@Composable
private fun PriceSparkline(values: List<Double>) {
    val colors = MaterialTheme.colorScheme
    val points = values.takeLast(60)

    if (points.size < 2) {
        Text("Waiting for live ticks...", color = colors.onSurfaceVariant)
        return
    }

    val min = points.minOrNull() ?: 0.0
    val max = points.maxOrNull() ?: 0.0
    val range = (max - min).takeIf { it > 0.0 } ?: 1.0
    val accent = if (points.last() >= points.first()) colors.secondary else colors.error

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
    ) {
        val w = size.width
        val h = size.height
        val stepX = w / (points.size - 1)

        var prev = Offset(0f, h - (((points.first() - min) / range).toFloat() * h))
        for (i in 1 until points.size) {
            val x = stepX * i
            val y = h - (((points[i] - min) / range).toFloat() * h)
            val next = Offset(x, y)
            drawLine(
                color = accent,
                start = prev,
                end = next,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            prev = next
        }
    }
}

private fun calculateRsi(prices: List<Double>, period: Int): Double? {
    if (prices.size < period + 1) return null
    val slice = prices.takeLast(period + 1)
    var gains = 0.0
    var losses = 0.0

    for (i in 1 until slice.size) {
        val change = slice[i] - slice[i - 1]
        if (change > 0) gains += change else losses += -change
    }

    val avgGain = gains / period
    val avgLoss = losses / period
    if (avgLoss == 0.0) return 100.0
    val rs = avgGain / avgLoss
    return 100.0 - (100.0 / (1.0 + rs))
}
