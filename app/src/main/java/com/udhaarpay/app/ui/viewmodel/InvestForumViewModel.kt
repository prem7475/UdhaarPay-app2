package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ForumPost(
    val id: String,
    val channel: String, // ticker/sector/index
    val author: String,
    val stance: String, // Bullish/Bearish/Neutral
    val message: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@HiltViewModel
class InvestForumViewModel @Inject constructor() : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    private val _selectedChannel = MutableStateFlow<String?>(null)
    val selectedChannel: StateFlow<String?> = _selectedChannel.asStateFlow()

    private val _postsByChannel = MutableStateFlow<Map<String, List<ForumPost>>>(seedPosts())
    val postsByChannel: StateFlow<Map<String, List<ForumPost>>> = _postsByChannel.asStateFlow()

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var activeQuery: Query? = null
    private var activeListener: ValueEventListener? = null

    init {
        signInIfNeeded()
    }

    override fun onCleared() {
        stopListening()
        super.onCleared()
    }

    fun clearError() {
        _lastError.value = null
    }

    fun openChannel(channel: String) {
        _selectedChannel.value = channel
        clearError()
        signInIfNeeded { isSignedIn ->
            if (isSignedIn) startListening(channel)
        }
    }

    fun closeChannel() {
        stopListening()
        _selectedChannel.value = null
    }

    fun addPost(channel: String, stance: String, message: String) {
        val safeMessage = message.trim()
        if (safeMessage.isBlank()) return

        val uid = auth.currentUser?.uid
        val author =
            if (uid.isNullOrBlank()) {
                "You"
            } else {
                "User-${uid.take(6)}"
            }
        val id = sanitizeKey("${uid ?: "local"}_${System.currentTimeMillis()}")

        val post =
            ForumPost(
                id = id,
                channel = channel,
                author = author,
                stance = stance.ifBlank { "Neutral" },
                message = safeMessage,
            )

        upsertLocalPost(channel, post)

        signInIfNeeded { isSignedIn ->
            if (!isSignedIn) return@signInIfNeeded
            pushRemotePost(channel, post)
        }
    }

    private fun signInIfNeeded(onComplete: ((Boolean) -> Unit)? = null) {
        if (auth.currentUser != null) {
            _isOnline.value = true
            onComplete?.invoke(true)
            return
        }

        auth.signInAnonymously()
            .addOnSuccessListener {
                _isOnline.value = true
                onComplete?.invoke(true)
            }
            .addOnFailureListener { e ->
                _isOnline.value = false
                _lastError.value = "Forums are offline (Firebase sign-in failed). ${e.message ?: ""}".trim()
                onComplete?.invoke(false)
            }
    }

    private fun startListening(channel: String) {
        stopListening()

        val query =
            database.getReference("invest_forums")
                .child("v1")
                .child("channels")
                .child(sanitizeKey(channel))
                .child("posts")
                .orderByChild("createdAt")
                .limitToLast(150)

        val listener =
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val posts =
                        snapshot.children.mapNotNull { child ->
                            val id = child.child("id").getValue(String::class.java) ?: child.key ?: return@mapNotNull null
                            val author = child.child("author").getValue(String::class.java) ?: "User"
                            val stance = child.child("stance").getValue(String::class.java) ?: "Neutral"
                            val message = child.child("message").getValue(String::class.java) ?: ""
                            val createdAt = child.child("createdAt").getValue(Long::class.java) ?: 0L
                            ForumPost(
                                id = id,
                                channel = channel,
                                author = author,
                                stance = stance,
                                message = message,
                                createdAt = createdAt,
                            )
                        }.sortedByDescending { it.createdAt }

                    val current = _postsByChannel.value.toMutableMap()
                    current[channel] = posts
                    _postsByChannel.value = current
                }

                override fun onCancelled(error: DatabaseError) {
                    _lastError.value = "Couldn't load forum posts. ${error.message}".trim()
                }
            }

        query.addValueEventListener(listener)
        activeQuery = query
        activeListener = listener
    }

    private fun stopListening() {
        val listener = activeListener ?: return
        activeQuery?.removeEventListener(listener)
        activeQuery = null
        activeListener = null
    }

    private fun pushRemotePost(channel: String, post: ForumPost) {
        database.getReference("invest_forums")
            .child("v1")
            .child("channels")
            .child(sanitizeKey(channel))
            .child("posts")
            .child(post.id)
            .setValue(
                mapOf(
                    "id" to post.id,
                    "channel" to post.channel,
                    "author" to post.author,
                    "stance" to post.stance,
                    "message" to post.message,
                    "createdAt" to post.createdAt,
                ),
            )
            .addOnFailureListener { e ->
                _lastError.value = "Couldn't post to community. ${e.message ?: ""}".trim()
            }
    }

    private fun upsertLocalPost(channel: String, post: ForumPost) {
        val current = _postsByChannel.value.toMutableMap()
        val list = (current[channel].orEmpty()).toMutableList()
        val index = list.indexOfFirst { it.id == post.id }
        if (index >= 0) list[index] = post else list.add(0, post)
        current[channel] = list
        _postsByChannel.value = current
    }

    private fun sanitizeKey(value: String): String {
        // Firebase keys cannot contain: . # $ [ ] and must not contain '/'
        return value
            .trim()
            .replace(" ", "_")
            .replace(".", "_")
            .replace("#", "_")
            .replace("$", "_")
            .replace("[", "_")
            .replace("]", "_")
            .replace("/", "_")
    }

    private fun seedPosts(): Map<String, List<ForumPost>> {
        return mapOf(
            "IDX:NIFTY 50" to
                listOf(
                    ForumPost(
                        id = "nifty_1",
                        channel = "IDX:NIFTY 50",
                        author = "Aman",
                        stance = "Neutral",
                        message = "Watching 22,000 support. Waiting for confirmation before adding longs.",
                    ),
                ),
            "HDFCBANK" to
                listOf(
                    ForumPost(
                        id = "hdfc_1",
                        channel = "HDFCBANK",
                        author = "Neha",
                        stance = "Bullish",
                        message = "Accumulating on dips. Expecting strong results and mean reversion.",
                    ),
                ),
            "MCX:GOLD" to
                listOf(
                    ForumPost(
                        id = "gold_1",
                        channel = "MCX:GOLD",
                        author = "Kabir",
                        stance = "Bullish",
                        message = "Gold looking strong; keeping a tight trailing stop.",
                    ),
                ),
        )
    }
}
