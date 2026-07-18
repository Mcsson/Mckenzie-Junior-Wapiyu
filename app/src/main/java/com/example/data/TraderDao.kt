package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TraderDao {

    // --- Users ---
    @Query("SELECT * FROM trader_users WHERE id = :userId")
    suspend fun getUserById(userId: String): TraderUser?

    @Query("SELECT * FROM trader_users")
    fun getAllUsers(): Flow<List<TraderUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: TraderUser)


    // --- Listings ---
    @Query("SELECT * FROM listings ORDER BY timestamp DESC")
    fun getAllListings(): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE userId = :userId ORDER BY timestamp DESC")
    fun getListingsByUser(userId: String): Flow<List<Listing>>

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getListingById(id: Int): Listing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: Listing): Long

    @Delete
    suspend fun deleteListing(listing: Listing)


    // --- AI Matches ---
    @Query("""
        SELECT * FROM ai_matches 
        WHERE (myListingId = :listingId OR matchedListingId = :listingId) 
        AND isDeclined = 0 
        ORDER BY matchScore DESC
    """)
    fun getMatchesForListing(listingId: Int): Flow<List<AiMatch>>

    @Query("SELECT * FROM ai_matches WHERE isDeclined = 0 ORDER BY timestamp DESC")
    fun getAllMatches(): Flow<List<AiMatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: AiMatch)

    @Update
    suspend fun updateMatch(match: AiMatch)


    // --- Chat Messages ---
    @Query("""
        SELECT * FROM chat_messages 
        WHERE (senderId = :userA AND receiverId = :userB) 
        OR (senderId = :userB AND receiverId = :userA) 
        ORDER BY timestamp ASC
    """)
    fun getChatMessages(userA: String, userB: String): Flow<List<ChatMessage>>

    @Query("""
        SELECT * FROM chat_messages 
        WHERE (senderId = :myUserId OR receiverId = :myUserId)
        GROUP BY CASE WHEN senderId = :myUserId THEN receiverId ELSE senderId END
        ORDER BY timestamp DESC
    """)
    fun getRecentChats(myUserId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)


    // --- Social Posts ---
    @Query("SELECT * FROM social_posts ORDER BY timestamp DESC")
    fun getAllSocialPosts(): Flow<List<SocialPost>>

    @Query("SELECT * FROM social_posts WHERE type = :type ORDER BY timestamp DESC")
    fun getSocialPostsByType(type: String): Flow<List<SocialPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialPost(post: SocialPost)

    @Update
    suspend fun updateSocialPost(post: SocialPost)
}
