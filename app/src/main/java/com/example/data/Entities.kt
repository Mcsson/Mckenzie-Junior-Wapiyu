package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trader_users")
data class TraderUser(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "NORMAL" or "BUSINESS"
    val email: String,
    val phone: String,
    val avatar: String, // image URL or local drawable ID
    val coverPhoto: String,
    val bio: String,
    val location: String,
    val rating: Float = 4.8f,
    val isVerified: Boolean = false,
    // For business users:
    val businessRegNo: String? = null,
    val tin: String? = null,
    val website: String? = null,
    val businessCategory: String? = null
)

@Entity(tableName = "listings")
data class Listing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val ownerName: String,
    val ownerAvatar: String,
    val title: String,
    val type: String, // "SELL", "BUY", "RENT", "LEASE", "HIRE", "REQUEST TO BUY", "REQUEST TO RENT", "REQUEST TO LEASE", "REQUEST TO HIRE"
    val category: String, // "Vehicles", "Machinery", "Electronics", "Land", "Services", "Industrial Equipment", etc.
    val price: Double,
    val currency: String = "USD",
    val shortDesc: String,
    val longDesc: String,
    val condition: String, // "New", "Used - Like New", "Used - Good", "N/A"
    val location: String, // e.g. "Port Moresby, PNG"
    val isNegotiable: Boolean,
    val isFeatured: Boolean = false,
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_matches")
data class AiMatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val myListingId: Int,
    val matchedListingId: Int,
    val matchScore: Int, // 0 to 100
    val explanation: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAccepted: Boolean = false,
    val isDeclined: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val receiverId: String,
    val listingId: Int?, // optional linked listing
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_posts")
data class SocialPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val type: String, // "POST", "REEL", "STORY"
    val content: String,
    val mediaUrl: String, // Photo or short video mock URL
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
