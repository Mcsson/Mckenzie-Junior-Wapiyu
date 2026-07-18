package com.example.data

import android.util.Log
import com.example.data.network.GeminiApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TraderRepository(private val dao: TraderDao) {

    val allListings: Flow<List<Listing>> = dao.getAllListings()
    val allMatches: Flow<List<AiMatch>> = dao.getAllMatches()
    val allUsers: Flow<List<TraderUser>> = dao.getAllUsers()

    suspend fun getUser(userId: String): TraderUser? = dao.getUserById(userId)

    suspend fun insertUser(user: TraderUser) = dao.insertUser(user)

    suspend fun getListing(id: Int): Listing? = dao.getListingById(id)

    suspend fun deleteListing(listing: Listing) = dao.deleteListing(listing)

    fun getListingsByUser(userId: String): Flow<List<Listing>> = dao.getListingsByUser(userId)

    fun getMatchesForListing(listingId: Int): Flow<List<AiMatch>> = dao.getMatchesForListing(listingId)

    fun getChatMessages(userA: String, userB: String): Flow<List<ChatMessage>> = dao.getChatMessages(userA, userB)

    fun getRecentChats(myUserId: String): Flow<List<ChatMessage>> = dao.getRecentChats(myUserId)

    suspend fun insertMessage(message: ChatMessage) = dao.insertMessage(message)

    val allSocialPosts: Flow<List<SocialPost>> = dao.getAllSocialPosts()

    fun getSocialPostsByType(type: String): Flow<List<SocialPost>> = dao.getSocialPostsByType(type)

    suspend fun insertSocialPost(post: SocialPost) = dao.insertSocialPost(post)

    suspend fun updateSocialPost(post: SocialPost) = dao.updateSocialPost(post)

    suspend fun updateMatch(match: AiMatch) = dao.updateMatch(match)

    /**
     * Core Social Commerce Action: 
     * Inserts a new listing and automatically triggers AI Matching.
     */
    suspend fun insertListingAndMatch(listing: Listing): Long {
        // 1. Insert listing
        val newId = dao.insertListing(listing)
        val insertedListing = listing.copy(id = newId.toInt())

        // 2. Fetch other listings snapshot
        val existingListings = dao.getAllListings().first()

        // 3. Run AI Automatch
        Log.d("TraderRepository", "Starting AI Automatch for newly created listing ID: $newId")
        try {
            val matches = GeminiApiClient.findMatchesWithAi(insertedListing, existingListings)
            for (match in matches) {
                dao.insertMatch(match)
                Log.d("TraderRepository", "Saved match: Score ${match.matchScore}% between ${match.myListingId} and ${match.matchedListingId}")
            }
        } catch (e: Exception) {
            Log.e("TraderRepository", "AI Match generation failed: ${e.message}", e)
        }

        return newId
    }
}
