package com.udhaarpay.app.ui.screens.tickets

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.udhaarpay.app.ui.components.UdhaarCard
import com.udhaarpay.app.ui.components.UdhaarGradientButton
import com.udhaarpay.app.ui.components.UdhaarResponsiveLayout
import com.udhaarpay.app.ui.navigation.UdhaarRoutes

@Composable
fun TicketsHubScreen(
    onNavigate: (String) -> Unit,
) {
    val tabs = listOf("Movies", "Flights", "Trains", "Buses")
    var selectedTab by remember { mutableStateOf(0) }

    UdhaarResponsiveLayout { contentModifier ->
        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                edgePadding = 0.dp,
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }

            when (selectedTab) {
                0 -> WebsiteShortcutCard(
                    title = "Book movies",
                    subtitle = "Open BookMyShow in an in-app browser.",
                    buttonText = "Open BookMyShow",
                    browserTitle = "BookMyShow",
                    url = "https://in.bookmyshow.com/",
                    onNavigate = onNavigate,
                )

                1 -> WebsiteShortcutCard(
                    title = "Book flights",
                    subtitle = "Open Skyscanner in an in-app browser.",
                    buttonText = "Open Skyscanner",
                    browserTitle = "Skyscanner",
                    url = "https://www.skyscanner.co.in/",
                    onNavigate = onNavigate,
                )

                2 -> WebsiteShortcutCard(
                    title = "Railways",
                    subtitle = "Open IRCTC in an in-app browser (some flows require OTP/CAPTCHA).",
                    buttonText = "Open IRCTC",
                    browserTitle = "IRCTC",
                    url = "https://www.irctc.co.in/nget/train-search",
                    onNavigate = onNavigate,
                )

                3 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WebsiteShortcutCard(
                        title = "Book buses",
                        subtitle = "Open redBus in an in-app browser.",
                        buttonText = "Open redBus",
                        browserTitle = "redBus",
                        url = "https://www.redbus.in/",
                        onNavigate = onNavigate,
                    )
                    WebsiteShortcutCard(
                        title = "Book buses",
                        subtitle = "Open Zingbus in an in-app browser.",
                        buttonText = "Open Zingbus",
                        browserTitle = "Zingbus",
                        url = "https://www.zingbus.com/",
                        onNavigate = onNavigate,
                    )
                }
            }
        }
    }
}

@Composable
private fun WebsiteShortcutCard(
    title: String,
    subtitle: String,
    buttonText: String,
    browserTitle: String,
    url: String,
    onNavigate: (String) -> Unit,
) {
    UdhaarCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(14.dp))
        UdhaarGradientButton(
            text = buttonText,
            onClick = {
                val route =
                    "${UdhaarRoutes.Browser}?title=${Uri.encode(browserTitle)}&url=${Uri.encode(url)}"
                onNavigate(route)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
