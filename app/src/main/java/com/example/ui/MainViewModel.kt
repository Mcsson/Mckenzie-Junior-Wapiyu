package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.network.GeminiApiClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = TraderRepository(database.traderDao())

    // --- State Observables ---
    val listings: StateFlow<List<Listing>> = repository.allListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matches: StateFlow<List<AiMatch>> = repository.allMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<TraderUser>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialPosts: StateFlow<List<SocialPost>> = repository.allSocialPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active User State
    private val _currentUser = MutableStateFlow<TraderUser?>(null)
    val currentUser: StateFlow<TraderUser?> = _currentUser.asStateFlow()

    // Active Chat Partner
    private val _activeChatPartner = MutableStateFlow<TraderUser?>(null)
    val activeChatPartner: StateFlow<TraderUser?> = _activeChatPartner.asStateFlow()

    // Chat messages stream for active conversation
    val activeChatMessages: StateFlow<List<ChatMessage>> = _activeChatPartner
        .flatMapLatest { partner ->
            val myId = _currentUser.value?.id ?: ""
            if (partner == null) {
                flowOf(emptyList())
            } else {
                repository.getChatMessages(myId, partner.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recent chats with latest message summary
    val recentChats: StateFlow<List<ChatMessage>> = _currentUser
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                repository.getRecentChats(user.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Listing Detail
    private val _selectedListingDetail = MutableStateFlow<Listing?>(null)
    val selectedListingDetail: StateFlow<Listing?> = _selectedListingDetail.asStateFlow()

    // Matched results specifically for selected listing or newest
    val currentMatches: StateFlow<List<AiMatch>> = _selectedListingDetail
        .flatMapLatest { listing ->
            if (listing == null) {
                flowOf(emptyList())
            } else {
                repository.getMatchesForListing(listing.id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Global AI Automatch Alert Dialog
    private val _newMatchAlert = MutableStateFlow<AiMatch?>(null)
    val newMatchAlert: StateFlow<AiMatch?> = _newMatchAlert.asStateFlow()

    // Matching overlay loader state
    private val _isMatchingInProgress = MutableStateFlow(false)
    val isMatchingInProgress: StateFlow<Boolean> = _isMatchingInProgress.asStateFlow()

    init {
        viewModelScope.launch {
            // Populate sample data if DB is empty
            SampleData.populateIfEmpty(repository)
            
            // Set John Doe as default active user
            val defaultUser = repository.getUser("user_john")
            _currentUser.value = defaultUser
        }
    }

    // --- Core User Actions ---

    fun switchActiveUser(userId: String) {
        viewModelScope.launch {
            val user = repository.getUser(userId)
            if (user != null) {
                _currentUser.value = user
                Log.d("MainViewModel", "Switched active user to: ${user.name}")
            }
        }
    }

    fun selectListing(listing: Listing?) {
        _selectedListingDetail.value = listing
    }

    fun openChatWith(partner: TraderUser) {
        _activeChatPartner.value = partner
    }

    fun closeChat() {
        _activeChatPartner.value = null
    }

    fun dismissMatchAlert() {
        _newMatchAlert.value = null
    }

    /**
     * Action to create a new Listing on Trader Net.
     * Triggers the AI Match engine and alerts the user if a match is discovered.
     */
    fun createListing(
        title: String,
        type: String,
        category: String,
        price: Double,
        shortDesc: String,
        longDesc: String,
        condition: String,
        location: String,
        isNegotiable: Boolean,
        imageUrl: String
    ) {
        viewModelScope.launch {
            val activeUser = _currentUser.value ?: return@launch
            _isMatchingInProgress.value = true

            // Formulate the listing
            val newListing = Listing(
                userId = activeUser.id,
                ownerName = activeUser.name,
                ownerAvatar = activeUser.avatar,
                title = title,
                type = type,
                category = category,
                price = price,
                shortDesc = shortDesc,
                longDesc = longDesc,
                condition = condition,
                location = location,
                isNegotiable = isNegotiable,
                imageUrl = if (imageUrl.isNotEmpty()) imageUrl else "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=500" // default business listing illustration
            )

            // Save to database, triggering repository match
            val newId = repository.insertListingAndMatch(newListing)
            
            // Wait for a second to simulate deep AI network matching & calculation
            delay(1500)
            _isMatchingInProgress.value = false

            // Check if there are any new matches saved in the database for this listing
            val newlyCreatedMatches = repository.getMatchesForListing(newId.toInt()).first()
            if (newlyCreatedMatches.isNotEmpty()) {
                // Set the highest score match as an instant visual alert overlay!
                _newMatchAlert.value = newlyCreatedMatches.first()
            }
        }
    }

    fun sendChatMessage(text: String, linkedListingId: Int? = null) {
        val activeUser = _currentUser.value ?: return
        val partner = _activeChatPartner.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch {
            val msg = ChatMessage(
                senderId = activeUser.id,
                receiverId = partner.id,
                listingId = linkedListingId,
                messageText = text
            )
            repository.insertMessage(msg)

            // Trigger simulated or AI-powered reply from the partner after a brief delay
            delay(1200)
            val replyText = if (partner.id == "user_ai_ceo") {
                val activeListings = repository.getListingsByUser(activeUser.id).first().size
                GeminiApiClient.consultAiCeo(text, activeUser.name, activeUser.location, activeUser.type, activeListings)
            } else {
                generateSimulatedReply(partner, text)
            }
            val replyMsg = ChatMessage(
                senderId = partner.id,
                receiverId = activeUser.id,
                listingId = linkedListingId,
                messageText = replyText
            )
            repository.insertMessage(replyMsg)
        }
    }

    private fun generateSimulatedReply(partner: TraderUser, query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("hello") || q.contains("hi") -> {
                "Hi! Thanks for reaching out. Yes, I'm interested in trading. How can I help you today?"
            }
            q.contains("price") || q.contains("negotiable") || q.contains("how much") -> {
                "The price listed is somewhat negotiable for serious members. Do you have an offer in mind?"
            }
            q.contains("available") || q.contains("still have") -> {
                "Yes, it is still available! Feel free to ask any questions or schedule a brief HD Video call to inspect."
            }
            q.contains("condition") || q.contains("damage") -> {
                "It's in excellent condition, well looked after. Clean title and fully certified."
            }
            q.contains("location") || q.contains("where") -> {
                "I am currently located in ${partner.location}. I can help arrange safe delivery if needed!"
            }
            else -> {
                "That sounds great! I'm happy to proceed with this on Trader Net. Let me know what you think of the match or if you want to call."
            }
        }
    }

    fun acceptMatch(match: AiMatch) {
        viewModelScope.launch {
            val updated = match.copy(isAccepted = true)
            repository.updateMatch(updated)
            
            // Create automatic chat starter between both matched users
            val activeUser = _currentUser.value ?: return@launch
            val otherListing = repository.getListing(if (match.myListingId == updated.myListingId) match.matchedListingId else match.myListingId) ?: return@launch
            
            val systemMessage = ChatMessage(
                senderId = "system",
                receiverId = activeUser.id,
                listingId = otherListing.id,
                messageText = "🤝 AI Automatch Accepted! Say hello to discuss details about '${otherListing.title}'."
            )
            repository.insertMessage(systemMessage)
        }
    }

    fun declineMatch(match: AiMatch) {
        viewModelScope.launch {
            val updated = match.copy(isDeclined = true)
            repository.updateMatch(updated)
        }
    }

    fun toggleLikePost(post: SocialPost) {
        viewModelScope.launch {
            val updated = post.copy(
                isLiked = !post.isLiked,
                likesCount = if (post.isLiked) post.likesCount - 1 else post.likesCount + 1
            )
            repository.updateSocialPost(updated)
        }
    }

    fun createSocialPost(content: String, type: String, mediaUrl: String) {
        val activeUser = _currentUser.value ?: return
        if (content.trim().isEmpty()) return

        viewModelScope.launch {
            val post = SocialPost(
                userId = activeUser.id,
                userName = activeUser.name,
                userAvatar = activeUser.avatar,
                type = type,
                content = content,
                mediaUrl = if (mediaUrl.isNotEmpty()) mediaUrl else "https://images.unsplash.com/photo-1557683316-973673baf926?w=500"
            )
            repository.insertSocialPost(post)
        }
    }
}
