package com.udhaarpay.app.ui.screens.investments

import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.navigation.UdhaarRoutes
import com.udhaarpay.app.ui.viewmodel.InvestForumViewModel
import com.udhaarpay.app.ui.viewmodel.InvestNewsViewModel
import com.udhaarpay.app.ui.viewmodel.InvestmentViewModel
import com.udhaarpay.app.ui.viewmodel.ForumPost
import com.udhaarpay.app.ui.viewmodel.NewsArticle
import com.udhaarpay.app.ui.viewmodel.PaperTradingViewModel
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlinx.coroutines.delay

private enum class InvestTab { News, Forums, Trade, Tools, MutualFunds, Insurance }

private data class FundOption(
    val name: String,
    val subtitle: String,
    val minSip: String,
    val oneYear: String,
)

@Composable
fun InvestHubScreen(
    onNavigate: (String) -> Unit,
    investmentViewModel: InvestmentViewModel = hiltViewModel(),
    newsViewModel: InvestNewsViewModel = hiltViewModel(),
    forumViewModel: InvestForumViewModel = hiltViewModel(),
    paperTradingViewModel: PaperTradingViewModel = hiltViewModel(),
) {
    var tab by remember { mutableStateOf(InvestTab.News) }
    val tabs = listOf("News", "Forums", "Trade", "Tools", "Mutual funds", "Insurance")

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ScrollableTabRow(
                selectedTabIndex = tab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                edgePadding = 0.dp,
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = tab.ordinal == index,
                        onClick = { tab = InvestTab.entries[index] },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }

            when (tab) {
                InvestTab.News -> InvestNewsTab(onNavigate = onNavigate, viewModel = newsViewModel)
                InvestTab.Forums -> InvestForumsTab(viewModel = forumViewModel)
                InvestTab.Trade -> PaperTradingTab(viewModel = paperTradingViewModel)
                InvestTab.Tools -> InvestToolsTab(onNavigate = onNavigate)
                InvestTab.MutualFunds -> MutualFundsTab(investmentViewModel = investmentViewModel)
                InvestTab.Insurance -> InsuranceTab(onNavigate = onNavigate)
            }
        }
    }
}

@Composable
private fun InvestNewsTab(
    onNavigate: (String) -> Unit,
    viewModel: InvestNewsViewModel,
) {
    val state by viewModel.state.collectAsState()
    val articles = state.articles

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Market news", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Live headlines (RSS). Tap to open in-app.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (state.isLoading) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        if (articles.isNotEmpty()) {
            item {
                HeadlinesRow(
                    articles = articles.take(10),
                    onOpen = { openInBrowser(onNavigate, title = it.source ?: "News", url = it.link) },
                )
            }
        }

        items(articles) { article ->
            NewsCard(
                article = article,
                onOpen = { openInBrowser(onNavigate, title = article.source ?: "News", url = article.link) },
            )
        }
    }
}

@Composable
private fun HeadlinesRow(
    articles: List<NewsArticle>,
    onOpen: (NewsArticle) -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(articles.size) {
        if (articles.isEmpty()) return@LaunchedEffect
        var index = 0
        while (true) {
            delay(2_500L)
            index = (index + 1) % articles.size
            listState.animateScrollToItem(index)
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(articles) { article ->
            Surface(
                modifier = Modifier
                    .width(280.dp)
                    .clickable { onOpen(article) },
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(article.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            article.source ?: "News",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsCard(
    article: NewsArticle,
    onOpen: () -> Unit,
) {
    UdhaarCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
    ) {
        Text(article.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        val meta =
            buildString {
                if (!article.source.isNullOrBlank()) append(article.source)
                if (!article.publishedAt.isNullOrBlank()) {
                    if (isNotEmpty()) append(" | ")
                    append(article.publishedAt)
                }
            }
        if (meta.isNotBlank()) {
            Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Open", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun InvestForumsTab(
    viewModel: InvestForumViewModel,
) {
    val selectedChannel by viewModel.selectedChannel.collectAsState()
    val postsByChannel by viewModel.postsByChannel.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val lastError by viewModel.lastError.collectAsState()

    val channel = selectedChannel
    if (channel == null) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Forums", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    val statusColor = if (isOnline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    Text(if (isOnline) "ONLINE" else "OFFLINE", color = statusColor, fontWeight = FontWeight.SemiBold)
                }
                if (lastError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(lastError ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = viewModel::clearError) { Text("Dismiss") }
                } else {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Pick a community and share trade ideas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            ForumsChannelPicker(onOpen = viewModel::openChannel)
        }
        return
    }

    val posts = postsByChannel[channel].orEmpty()
    var stance by remember { mutableStateOf("Neutral") }
    var message by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        UdhaarCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::closeChannel) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(6.dp))
                Text(channel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Discuss trades & ideas. Sync is live when forums are online.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if (isOnline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                Text(if (isOnline) "ONLINE" else "OFFLINE", color = statusColor, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                if (lastError != null) {
                    Text(lastError ?: "", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(10.dp))
                    TextButton(onClick = viewModel::clearError) { Text("Dismiss") }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (posts.isEmpty()) {
                item {
                    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No posts yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Be the first one to share an idea.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(posts) { post ->
                    ForumPostCard(post = post)
                }
            }
        }

        UdhaarCard(modifier = Modifier.fillMaxWidth()) {
            Text("Post an idea", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Bullish", "Bearish", "Neutral").forEach { option ->
                    FilterChip(
                        selected = stance == option,
                        onClick = { stance = option },
                        label = { Text(option) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(12.dp))
            UdhaarGradientButton(
                text = "Post",
                onClick = {
                    viewModel.addPost(channel = channel, stance = stance, message = message)
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = message.isNotBlank(),
            )
        }
    }
}

@Composable
private fun ForumsChannelPicker(
    onOpen: (String) -> Unit,
) {
    val indices = listOf("IDX:NIFTY 50", "IDX:NIFTY BANK")
    val popular = listOf(
        "RELIANCE",
        "HDFCBANK",
        "ICICIBANK",
        "SBIN",
        "INFY",
        "TCS",
        "ITC",
        "LT",
        "MARUTI",
        "ONGC",
        "BAJFINANCE",
        "TATASTEEL",
        "TITAN",
        "SUNPHARMA",
        "SUZLON",
        "WIPRO",
        "UPL",
    )
    val commodities = listOf("MCX:CRUDEOIL", "MCX:GOLD", "MCX:COPPER", "MCX:ZINC", "MCX:NICKEL", "MCX:NATURALGAS")
    val sectors = listOf("Banks", "Information Technology", "Pharmaceuticals", "Metals", "Auto", "FMCG", "Energy", "Infrastructure", "Finance")

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Communities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Pick a stock, index, commodity, or sector forum.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { ChannelSection(title = "Indices", channels = indices, onOpen = onOpen) }
        item { ChannelSection(title = "Popular stocks", channels = popular, onOpen = onOpen) }
        item { ChannelSection(title = "Commodities (MCX)", channels = commodities, onOpen = onOpen) }
        item { ChannelSection(title = "Sectors", channels = sectors.map { "SECTOR:$it" }, onOpen = onOpen) }
    }
}

@Composable
private fun ChannelSection(
    title: String,
    channels: List<String>,
    onOpen: (String) -> Unit,
) {
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(channels) { channel ->
                FilterChip(
                    selected = false,
                    onClick = { onOpen(channel) },
                    label = { Text(channel) },
                )
            }
        }
    }
}

@Composable
private fun ForumPostCard(post: ForumPost) {
    val colors = MaterialTheme.colorScheme
    val accent =
        when (post.stance.lowercase()) {
            "bullish" -> colors.secondary
            "bearish" -> colors.error
            else -> colors.tertiary
        }

    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(post.stance.take(1), color = accent, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(post.author, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                val time =
                    Instant.ofEpochMilli(post.createdAt).atZone(ZoneId.systemDefault()).toLocalDateTime().toString()
                Text(time, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text(post.stance, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = accent)
        }
        Spacer(Modifier.height(10.dp))
        Text(post.message, color = colors.onSurface)
    }
}

@Composable
private fun PaperTradingTab(
    viewModel: PaperTradingViewModel,
) {
    PaperTradingScreen(viewModel = viewModel)
}

@Composable
private fun InvestToolsTab(
    onNavigate: (String) -> Unit,
) {
    val tools =
        remember {
            listOf(
                Triple(
                    "Nifty 50 Heatmap",
                    "Heatmap view for NSE stocks (web).",
                    "https://www.tradingview.com/heatmap/stock/?exchange=NSE",
                ),
                Triple(
                    "Nifty Bank Heatmap",
                    "Open heatmap and filter to banks (web).",
                    "https://www.tradingview.com/heatmap/stock/?exchange=NSE",
                ),
                Triple(
                    "FII & DII",
                    "Daily institutional activity (web).",
                    "https://www.nseindia.com/reports/fii-dii",
                ),
                Triple(
                    "NSE Option Chain",
                    "Option chain (web).",
                    "https://www.nseindia.com/option-chain",
                ),
                Triple(
                    "Top Gainers / Losers",
                    "Market movers (web).",
                    "https://www.nseindia.com/market-data/top-gainers-loosers",
                ),
            )
        }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Heatmaps, option chain, scans (opened in-app).",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(tools) { (title, subtitle, url) ->
            UdhaarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openInBrowser(onNavigate, title = title, url = url) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun MutualFundsTab(
    investmentViewModel: InvestmentViewModel,
) {
    val options =
        remember {
            listOf(
                FundOption("Nifty 50 Index Fund", "Low-cost | Large cap", "₹500/mo", "12.1%"),
                FundOption("Flexi Cap Fund", "Diversified | Moderate risk", "₹1,000/mo", "14.7%"),
                FundOption("Short Term Debt Fund", "Stable | Low volatility", "₹500/mo", "7.2%"),
            )
        }

    var investIn by remember { mutableStateOf<FundOption?>(null) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Text("Mutual funds", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Compare funds and start a SIP. (Prototype: mock data. TODO: fetch real NAV/returns.)",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(options) { fund ->
            UdhaarCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(fund.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(fund.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Min SIP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(8.dp))
                            Text(fund.minSip, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text("1Y", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(8.dp))
                            Text(fund.oneYear, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    UdhaarGradientButton(text = "Start SIP", onClick = { investIn = fund })
                }
            }
        }
    }

    val pick = investIn
    if (pick != null) {
        val sipAmount =
            pick.minSip.filter { it.isDigit() || it == '.' || it == ',' }.replace(",", "").toDoubleOrNull() ?: 0.0
        AlertDialog(
            onDismissRequest = { investIn = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        investmentViewModel.addInvestment(
                            brokerName = "UdhaarPay",
                            fundName = pick.name,
                            type = "sip",
                            amount = sipAmount,
                            frequency = "monthly",
                        )
                        investIn = null
                    },
                ) { Text("Done") }
            },
            dismissButton = { TextButton(onClick = { investIn = null }) { Text("Cancel") } },
            title = { Text("SIP started (mock)") },
            text = { Text("Started a SIP in ${pick.name}.") },
        )
    }
}

@Composable
private fun InsuranceTab(
    onNavigate: (String) -> Unit,
) {
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text("Insurance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Compare and manage policies. (TODO: integrate real comparison data.)",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        UdhaarGradientButton(
            text = "Open insurance",
            onClick = { onNavigate(UdhaarRoutes.Insurance) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun openInBrowser(onNavigate: (String) -> Unit, title: String, url: String) {
    val route = "${UdhaarRoutes.Browser}?title=${Uri.encode(title)}&url=${Uri.encode(url)}"
    onNavigate(route)
}
