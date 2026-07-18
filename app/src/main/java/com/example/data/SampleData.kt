package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.first

object SampleData {

    val users = listOf(
        TraderUser(
            id = "user_ai_ceo",
            name = "TRADER NET AI CEO",
            type = "BUSINESS",
            email = "ceo@tradernet.com",
            phone = "+1 (555) AI-CEO-247",
            avatar = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
            coverPhoto = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
            bio = "I am the platform's central executive intelligence (AI CEO) responsible for continuously optimizing business performance, improving user experience, and supporting sustainable growth 24/7.",
            location = "TRADER NET HQ (Global Cloud)",
            rating = 5.0f,
            isVerified = true,
            businessRegNo = "TRADER-NET-CEO-01",
            tin = "TIN-AICEO-777",
            website = "ceo.tradernet.com",
            businessCategory = "Executive Intelligence"
        ),
        TraderUser(
            id = "user_john",
            name = "John Doe",
            type = "NORMAL",
            email = "john@tradernet.com",
            phone = "+1 (555) 019-2831",
            avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            coverPhoto = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600",
            bio = "Independent trader specializing in heavy vehicles and tools. Based in Port Moresby, always up for a good trade or deal.",
            location = "Port Moresby, PNG",
            rating = 4.9f,
            isVerified = false
        ),
        TraderUser(
            id = "user_mary",
            name = "Mary Watson",
            type = "NORMAL",
            email = "mary.w@tradernet.com",
            phone = "+1 (555) 012-9842",
            avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            coverPhoto = "https://images.unsplash.com/photo-1557683316-973673baf926?w=600",
            bio = "Logistics specialist and construction manager. Actively sourcing tools and heavy equipment.",
            location = "Port Moresby, PNG",
            rating = 4.7f,
            isVerified = false
        ),
        TraderUser(
            id = "business_global",
            name = "Global Machinery Corp",
            type = "BUSINESS",
            email = "info@globalmachinery.com",
            phone = "+1 (555) 441-2800",
            avatar = "https://images.unsplash.com/photo-1516880711640-ef7db81be3e1?w=150",
            coverPhoto = "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=600",
            bio = "Official and verified suppliers of premium earthmovers, heavy mobile cranes, excavators, and dump trucks. Providing hourly and monthly rental options.",
            location = "Lae, PNG",
            rating = 5.0f,
            isVerified = true,
            businessRegNo = "B-REG-2024-9981A",
            tin = "TIN-98721102B",
            website = "www.globalmachinery.com",
            businessCategory = "Machinery"
        ),
        TraderUser(
            id = "business_tech_hub",
            name = "Aero & Electro Ltd",
            type = "BUSINESS",
            email = "sales@aeroelectro.com",
            phone = "+1 (555) 887-2200",
            avatar = "https://images.unsplash.com/photo-1560179707-f14e90ef3623?w=150",
            coverPhoto = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=600",
            bio = "Your premium business partner for high-end electronics, mining telecommunications, cell routers, and industrial drone systems.",
            location = "Port Moresby, PNG",
            rating = 4.8f,
            isVerified = true,
            businessRegNo = "B-REG-2022-1142F",
            tin = "TIN-11928374A",
            website = "www.aeroelectro.com",
            businessCategory = "Electronics"
        )
    )

    val listings = listOf(
        Listing(
            id = 1,
            userId = "user_john",
            ownerName = "John Doe",
            ownerAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            title = "Toyota Hilux 2021 Double Cab",
            type = "SELL",
            category = "Vehicles",
            price = 18000.0,
            shortDesc = "Reliable dual cab 4x4, turbo diesel, 45k km, well maintained.",
            longDesc = "Excellent utility vehicle. Standard 2.8L turbo diesel engine. Installed steel bullbar, canopy, heavy duty roof racks. Looking to trade or sell. Willing to negotiate slightly for serious buyers. Perfect for countryside transport.",
            condition = "Used - Like New",
            location = "Port Moresby, PNG",
            isNegotiable = true,
            isFeatured = true,
            imageUrl = "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=500"
        ),
        Listing(
            id = 2,
            userId = "business_global",
            ownerName = "Global Machinery Corp",
            ownerAvatar = "https://images.unsplash.com/photo-1516880711640-ef7db81be3e1?w=150",
            title = "50-Ton Mobile Hydraulic Crane",
            type = "RENT",
            category = "Machinery",
            price = 1200.0,
            shortDesc = "High capacity 50-ton mobile crane for daily hire with expert operator.",
            longDesc = "Available for medium and long-term rental contract across the island. Includes a certified safety operator, full insurance, and daily safety pre-checks. Perfect for high-rise steel erecting and heavy lifting.",
            condition = "New",
            location = "Lae, PNG",
            isNegotiable = false,
            isFeatured = true,
            imageUrl = "https://images.unsplash.com/photo-1504307651254-35680f356dfd?w=500"
        ),
        Listing(
            id = 3,
            userId = "user_mary",
            ownerName = "Mary Watson",
            ownerAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            title = "Looking to HIRE 20T Excavator",
            type = "REQUEST TO HIRE",
            category = "Machinery",
            price = 450.0,
            shortDesc = "Need a 20-ton crawler excavator for a 3-week road-repair contract.",
            longDesc = "Actively looking for a reliable heavy excavator (CAT 320, Komatsu PC200 or similar) for immediate hire in Port Moresby area. Must include standard digging bucket. Budget is around $450/day. Operators already available on our end, but supplier-certified crew is also welcome.",
            condition = "N/A",
            location = "Port Moresby, PNG",
            isNegotiable = true,
            isFeatured = false,
            imageUrl = "https://images.unsplash.com/photo-1579684389782-64d84b5e901a?w=500"
        ),
        Listing(
            id = 4,
            userId = "business_tech_hub",
            ownerName = "Aero & Electro Ltd",
            ownerAvatar = "https://images.unsplash.com/photo-1560179707-f14e90ef3623?w=150",
            title = "DJI Matrice 300 RTK Surveying Drone",
            type = "SELL",
            category = "Electronics",
            price = 6500.0,
            shortDesc = "Enterprise surveying drone system, perfect for agriculture, mining & construction mapping.",
            longDesc = "Complete industrial surveying package. Includes DJI Smart Controller Enterprise, 4 x Smart Batteries, charging station, and custom transport case. Upgraded thermal camera sensor included. Only 12 hours of flight time.",
            condition = "Used - Like New",
            location = "Port Moresby, PNG",
            isNegotiable = true,
            isFeatured = true,
            imageUrl = "https://images.unsplash.com/photo-1508614589041-895b88991e3e?w=500"
        )
    )

    val socialPosts = listOf(
        SocialPost(
            id = 1,
            userId = "business_global",
            userName = "Global Machinery Corp",
            userAvatar = "https://images.unsplash.com/photo-1516880711640-ef7db81be3e1?w=150",
            type = "POST",
            content = "Excited to deliver our brand new 2026 fleet of heavy excavators and bulldozers to the Port Moresby harbor! Ready for hire immediately. Contact us for special corporate rates! #HeavyMachinery #Construction #TraderNet",
            mediaUrl = "https://images.unsplash.com/photo-1581094288338-2314dddb7ecc?w=600",
            likesCount = 42,
            commentsCount = 8,
            isLiked = false
        ),
        SocialPost(
            id = 2,
            userId = "user_john",
            userName = "John Doe",
            userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            type = "REEL",
            content = "Testing the climb capabilities of the 2021 Toyota Hilux on mud roads. Simply unstoppable! Up for sale right now on the platform, check out my active listings! 🚗💨 #Toyota #4x4 #Offroad",
            mediaUrl = "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=500",
            likesCount = 124,
            commentsCount = 15,
            isLiked = true
        ),
        SocialPost(
            id = 3,
            userId = "user_mary",
            userName = "Mary Watson",
            userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            type = "STORY",
            content = "Site visit at our central quarry. Sourcing heavy hydraulic tools now, reach out if you have items for lease!",
            mediaUrl = "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=500",
            likesCount = 12,
            commentsCount = 0,
            isLiked = false
        )
    )

    suspend fun populateIfEmpty(repository: TraderRepository) {
        val allUsers = repository.allUsers.first()
        if (allUsers.isEmpty()) {
            Log.d("SampleData", "Database is empty. Populating with initial social trading assets...")
            
            // Insert users
            for (user in users) {
                repository.insertUser(user)
            }
            
            // Insert listings (and let repository trigger auto matching for them)
            for (listing in listings) {
                repository.insertListingAndMatch(listing)
            }
            
            // Insert social posts
            for (post in socialPosts) {
                repository.insertSocialPost(post)
            }
            
            Log.d("SampleData", "Sample data population complete.")
        } else {
            Log.d("SampleData", "Database already has data. Skipping pre-population.")
        }
    }
}
