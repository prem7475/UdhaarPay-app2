package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import javax.inject.Inject

data class NewsArticle(
    val title: String,
    val link: String,
    val source: String? = null,
    val publishedAt: String? = null,
)

data class InvestNewsState(
    val isLoading: Boolean = false,
    val articles: List<NewsArticle> = emptyList(),
    val lastUpdatedAt: Long? = null,
    val error: String? = null,
)

@HiltViewModel
class InvestNewsViewModel @Inject constructor() : ViewModel() {
    private val repo = RssNewsRepository()

    private val _state = MutableStateFlow(InvestNewsState(isLoading = true))
    val state: StateFlow<InvestNewsState> = _state.asStateFlow()

    init {
        refresh()
        startAutoRefresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshInternal()
        }
    }

    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(3 * 60_000L)
                refreshInternal()
            }
        }
    }

    private suspend fun refreshInternal() {
        _state.value = _state.value.copy(isLoading = true, error = null)

        val feeds = listOf(
            // Google News RSS (India, English)
            "https://news.google.com/rss/search?q=nifty%2050%20OR%20nse%20OR%20sensex%20when%3A1d&hl=en-IN&gl=IN&ceid=IN:en",
            "https://news.google.com/rss/search?q=mcx%20crude%20oil%20OR%20mcx%20gold%20when%3A7d&hl=en-IN&gl=IN&ceid=IN:en",
        )

        val result =
            runCatching {
                repo.fetchMerged(feeds).take(40)
            }

        _state.value =
            result.fold(
                onSuccess = { articles ->
                    InvestNewsState(
                        isLoading = false,
                        articles = articles,
                        lastUpdatedAt = System.currentTimeMillis(),
                        error = null,
                    )
                },
                onFailure = { e ->
                    _state.value.copy(
                        isLoading = false,
                        error = e.message ?: "Couldn't fetch news.",
                    )
                },
            )
    }
}

private class RssNewsRepository(
    private val client: OkHttpClient = OkHttpClient(),
) {
    suspend fun fetchMerged(feedUrls: List<String>): List<NewsArticle> {
        val all = mutableListOf<NewsArticle>()
        feedUrls.forEach { feedUrl ->
            all += fetch(feedUrl)
        }
        return all.distinctBy { it.link }
    }

    private suspend fun fetch(url: String): List<NewsArticle> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code} while fetching news.")
                }
                val body = response.body?.string().orEmpty()
                parseRss(body)
            }
        }

    private fun parseRss(xml: String): List<NewsArticle> {
        if (xml.isBlank()) return emptyList()

        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        val articles = mutableListOf<NewsArticle>()

        var insideItem = false
        var currentTag: String? = null
        var title: String? = null
        var link: String? = null
        var pubDate: String? = null
        var source: String? = null

        fun resetItem() {
            title = null
            link = null
            pubDate = null
            source = null
        }

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name ?: ""
                    if (name.equals("item", ignoreCase = true)) {
                        insideItem = true
                        resetItem()
                        currentTag = null
                    } else if (insideItem) {
                        currentTag = name
                    }
                }
                XmlPullParser.TEXT -> {
                    if (!insideItem) {
                        // ignore
                    } else {
                        val text = parser.text?.trim().orEmpty()
                        when (currentTag?.lowercase()) {
                            "title" -> if (text.isNotBlank()) title = text
                            "link" -> if (text.isNotBlank()) link = text
                            "pubdate" -> if (text.isNotBlank()) pubDate = text
                            "source" -> if (text.isNotBlank()) source = text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val name = parser.name ?: ""
                    if (name.equals("item", ignoreCase = true)) {
                        insideItem = false
                        val safeTitle = title?.trim().orEmpty()
                        val safeLink = link?.trim().orEmpty()
                        if (safeTitle.isNotBlank() && safeLink.isNotBlank()) {
                            articles +=
                                NewsArticle(
                                    title = safeTitle,
                                    link = safeLink,
                                    source = source?.trim(),
                                    publishedAt = pubDate?.trim(),
                                )
                        }
                        currentTag = null
                    } else {
                        currentTag = null
                    }
                }
            }
            parser.next()
        }

        return articles
    }
}

