package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.math.max
import kotlin.random.Random
import javax.inject.Inject

enum class MarketDataMode { MOCK, LIVE }

data class TickerQuote(
    val symbol: String,
    val price: Double,
    val changePct: Double,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class Holding(
    val symbol: String,
    val quantity: Int,
    val avgPrice: Double,
) {
    fun marketValue(lastPrice: Double): Double = lastPrice * quantity
}

data class PaperOrder(
    val id: String,
    val symbol: String,
    val side: String, // BUY/SELL
    val quantity: Int,
    val price: Double,
    val createdAt: Long = System.currentTimeMillis(),
)

@HiltViewModel
class PaperTradingViewModel @Inject constructor() : ViewModel() {
    private val httpClient = OkHttpClient()
    private val gson = Gson()

    private val _marketDataMode = MutableStateFlow(MarketDataMode.MOCK)
    val marketDataMode: StateFlow<MarketDataMode> = _marketDataMode.asStateFlow()

    private var loopJob: Job? = null

    private val watchlist = listOf(
        "IDX:NIFTY 50",
        "IDX:NIFTY BANK",
        "RELIANCE",
        "TCS",
        "INFY",
        "HDFCBANK",
        "SBIN",
        "MCX:CRUDEOIL",
        "MCX:GOLD",
    )

    private val _autoRsiStrategyEnabled = MutableStateFlow(false)
    val autoRsiStrategyEnabled: StateFlow<Boolean> = _autoRsiStrategyEnabled.asStateFlow()

    private val _autoRsiSymbol = MutableStateFlow(watchlist.first())
    val autoRsiSymbol: StateFlow<String> = _autoRsiSymbol.asStateFlow()

    private var lastStrategyAction: String? = null

    private val _quotes = MutableStateFlow(seedQuotes())
    val quotes: StateFlow<List<TickerQuote>> = _quotes.asStateFlow()

    private val _priceHistory = MutableStateFlow(seedHistory())
    val priceHistory: StateFlow<Map<String, List<Double>>> = _priceHistory.asStateFlow()

    private val _cash = MutableStateFlow(1_000_000.0) // ₹10 lakhs paper money
    val cash: StateFlow<Double> = _cash.asStateFlow()

    private val _holdings = MutableStateFlow<Map<String, Holding>>(emptyMap())
    val holdings: StateFlow<Map<String, Holding>> = _holdings.asStateFlow()

    private val _orders = MutableStateFlow<List<PaperOrder>>(emptyList())
    val orders: StateFlow<List<PaperOrder>> = _orders.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    init {
        startMarketLoop()
    }

    override fun onCleared() {
        loopJob?.cancel()
        super.onCleared()
    }

    fun clearError() {
        _lastError.value = null
    }

    fun setMarketDataMode(mode: MarketDataMode) {
        if (_marketDataMode.value == mode) return
        _marketDataMode.value = mode
        startMarketLoop()
    }

    fun setAutoRsiStrategy(enabled: Boolean, symbol: String) {
        val symbolChanged = _autoRsiSymbol.value != symbol
        _autoRsiStrategyEnabled.value = enabled
        _autoRsiSymbol.value = symbol
        if (!enabled || symbolChanged) lastStrategyAction = null
    }

    fun buy(symbol: String, quantity: Int) {
        trade(symbol = symbol, side = "BUY", quantity = quantity)
    }

    fun sell(symbol: String, quantity: Int) {
        trade(symbol = symbol, side = "SELL", quantity = quantity)
    }

    private fun trade(symbol: String, side: String, quantity: Int) {
        val qty = max(0, quantity)
        if (qty == 0) return

        val quote = _quotes.value.firstOrNull { it.symbol == symbol } ?: run {
            _lastError.value = "Symbol not available."
            return
        }
        val price = quote.price
        val gross = price * qty

        if (side == "BUY") {
            if (_cash.value < gross) {
                _lastError.value = "Insufficient paper cash."
                return
            }
            _cash.value = (_cash.value - gross).coerceAtLeast(0.0)

            val current = _holdings.value.toMutableMap()
            val existing = current[symbol]
            val updated =
                if (existing == null) {
                    Holding(symbol = symbol, quantity = qty, avgPrice = price)
                } else {
                    val newQty = existing.quantity + qty
                    val newAvg = ((existing.avgPrice * existing.quantity) + (price * qty)) / newQty
                    existing.copy(quantity = newQty, avgPrice = newAvg)
                }
            current[symbol] = updated
            _holdings.value = current
        } else {
            val current = _holdings.value.toMutableMap()
            val existing = current[symbol] ?: run {
                _lastError.value = "No holding to sell."
                return
            }
            if (existing.quantity < qty) {
                _lastError.value = "Not enough quantity to sell."
                return
            }

            val newQty = existing.quantity - qty
            if (newQty == 0) current.remove(symbol) else current[symbol] = existing.copy(quantity = newQty)
            _holdings.value = current
            _cash.value += gross
        }

        val order =
            PaperOrder(
                id = "${symbol}_${System.currentTimeMillis()}",
                symbol = symbol,
                side = side,
                quantity = qty,
                price = price,
            )
        _orders.value = listOf(order) + _orders.value.take(49)
    }

    private fun startMarketLoop() {
        loopJob?.cancel()
        loopJob =
            viewModelScope.launch {
                when (_marketDataMode.value) {
                    MarketDataMode.MOCK -> runMockLoop()
                    MarketDataMode.LIVE -> runLiveLoop()
                }
            }
    }

    private suspend fun runMockLoop() {
        var lastPrices = _quotes.value.associate { it.symbol to it.price }

        while (true) {
            val now = System.currentTimeMillis()
            val nextQuotes =
                _quotes.value.map { q ->
                    val drift = Random.nextDouble(-0.004, 0.004)
                    val nextPrice = (q.price * (1.0 + drift)).coerceAtLeast(1.0)
                    val prev = lastPrices[q.symbol] ?: q.price
                    val changePct = if (prev == 0.0) 0.0 else ((nextPrice - prev) / prev) * 100.0
                    q.copy(price = nextPrice, changePct = changePct, updatedAt = now)
                }

            _quotes.value = nextQuotes
            lastPrices = nextQuotes.associate { it.symbol to it.price }
            appendHistory(nextQuotes)
            maybeRunStrategy()
            delay(1_000L)
        }
    }

    private suspend fun runLiveLoop() {
        var lastPrices = _quotes.value.associate { it.symbol to it.price }

        while (true) {
            val now = System.currentTimeMillis()
            val yahooSymbols = watchlist.mapNotNull(::yahooSymbolFor).distinct()
            val fetched =
                runCatching { fetchYahooQuotes(yahooSymbols) }
                    .onFailure { e -> _lastError.value = "Live quotes failed: ${e.message ?: "unknown error"}" }
                    .getOrNull()
                    .orEmpty()

            if (fetched.isNotEmpty()) _lastError.value = null

            val nextQuotes =
                _quotes.value.map { q ->
                    val yahooSymbol = yahooSymbolFor(q.symbol)
                    val live = if (yahooSymbol == null) null else fetched[yahooSymbol]
                    val nextPrice = live?.price ?: q.price
                    val prev = lastPrices[q.symbol] ?: q.price
                    val changePct = live?.changePct ?: if (prev == 0.0) 0.0 else ((nextPrice - prev) / prev) * 100.0
                    q.copy(price = nextPrice, changePct = changePct, updatedAt = now)
                }

            _quotes.value = nextQuotes
            lastPrices = nextQuotes.associate { it.symbol to it.price }
            appendHistory(nextQuotes)
            maybeRunStrategy()

            delay(2_000L)
        }
    }

    private fun appendHistory(quotes: List<TickerQuote>) {
        val history = _priceHistory.value.toMutableMap()
        quotes.forEach { q ->
            val list = (history[q.symbol].orEmpty()).toMutableList()
            list.add(q.price)
            while (list.size > 60) list.removeAt(0)
            history[q.symbol] = list
        }
        _priceHistory.value = history
    }

    private fun maybeRunStrategy() {
        if (!_autoRsiStrategyEnabled.value) return

        val symbol = _autoRsiSymbol.value
        val prices = _priceHistory.value[symbol].orEmpty()
        val rsi = calculateRsi(prices, period = 14) ?: return

        when {
            rsi < 30.0 && lastStrategyAction != "BUY" -> {
                buy(symbol, 1)
                lastStrategyAction = "BUY"
            }

            rsi > 70.0 && lastStrategyAction != "SELL" -> {
                sell(symbol, 1)
                lastStrategyAction = "SELL"
            }

            rsi in 45.0..55.0 -> lastStrategyAction = null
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

    private data class YahooQuoteResponse(
        @SerializedName("quoteResponse")
        val quoteResponse: YahooQuoteResultContainer? = null,
    )

    private data class YahooQuoteResultContainer(
        @SerializedName("result")
        val result: List<YahooQuoteItem>? = null,
    )

    private data class YahooQuoteItem(
        @SerializedName("symbol")
        val symbol: String? = null,
        @SerializedName("regularMarketPrice")
        val regularMarketPrice: Double? = null,
        @SerializedName("regularMarketChangePercent")
        val regularMarketChangePercent: Double? = null,
    )

    private data class LiveQuote(
        val price: Double,
        val changePct: Double?,
    )

    private fun yahooSymbolFor(symbol: String): String? {
        return when (symbol) {
            "IDX:NIFTY 50" -> "^NSEI"
            "IDX:NIFTY BANK" -> "^NSEBANK"
            "RELIANCE" -> "RELIANCE.NS"
            "TCS" -> "TCS.NS"
            "INFY" -> "INFY.NS"
            "HDFCBANK" -> "HDFCBANK.NS"
            "SBIN" -> "SBIN.NS"
            "MCX:CRUDEOIL" -> "CL=F"
            "MCX:GOLD" -> "GC=F"
            else -> null
        }
    }

    private suspend fun fetchYahooQuotes(yahooSymbols: List<String>): Map<String, LiveQuote> {
        if (yahooSymbols.isEmpty()) return emptyMap()

        val httpUrl =
            "https://query1.finance.yahoo.com/v7/finance/quote"
                .toHttpUrl()
                .newBuilder()
                .addQueryParameter("symbols", yahooSymbols.joinToString(","))
                .build()

        val request =
            Request.Builder()
                .url(httpUrl)
                .get()
                .header("User-Agent", "UdhaarPay/1.0")
                .build()

        val body =
            withContext(Dispatchers.IO) {
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                    response.body?.string().orEmpty()
                }
            }

        val parsed = gson.fromJson(body, YahooQuoteResponse::class.java)
        val results = parsed.quoteResponse?.result.orEmpty()

        return results.mapNotNull { item ->
            val sym = item.symbol ?: return@mapNotNull null
            val price = item.regularMarketPrice ?: return@mapNotNull null
            sym to LiveQuote(price = price, changePct = item.regularMarketChangePercent)
        }.toMap()
    }

    private fun seedQuotes(): List<TickerQuote> {
        val now = System.currentTimeMillis()
        return watchlist.mapIndexed { index, symbol ->
            val base = 100.0 + (index * 73.0)
            TickerQuote(symbol = symbol, price = base, changePct = 0.0, updatedAt = now)
        }
    }

    private fun seedHistory(): Map<String, List<Double>> {
        return _quotes.value.associate { it.symbol to listOf(it.price) }
    }
}
