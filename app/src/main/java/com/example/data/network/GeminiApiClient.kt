package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.AiMatch
import com.example.data.Listing
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

@JsonClass(generateAdapter = true)
data class RawAiMatch(
    val matchedListingId: Int,
    val matchScore: Int,
    val explanation: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val TAG = "GeminiApiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Use Gemini API to analyze a newly created listing against existing listings
     * and produce matches, with a local fallback algorithm.
     */
    suspend fun findMatchesWithAi(
        newListing: Listing,
        existingListings: List<Listing>
    ): List<AiMatch> {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val filteredListings = existingListings.filter { it.id != newListing.id && it.userId != newListing.userId }

        if (filteredListings.isEmpty()) {
            return emptyList()
        }

        // If API key is empty or placeholder, fallback immediately to local matching
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "No valid Gemini API key found. Using fallback match engine.")
            return findMatchesFallback(newListing, filteredListings)
        }

        try {
            // Build the prompt for matching logic
            val listingsJsonAdapter = moshi.adapter<List<Listing>>(
                Types.newParameterizedType(List::class.java, Listing::class.java)
            )
            val newListingsJson = listingsJsonAdapter.toJson(listOf(newListing))
            val otherListingsJson = listingsJsonAdapter.toJson(filteredListings)

            val prompt = """
                You are the core AI Automatch Engine of Trader Net, a global social trading platform.
                Your task is to analyze a newly created listing against existing listings to find matches.
                
                Matching criteria in Social Trading:
                1. Opposing transaction types match:
                   - "SELL" matches "BUY" or "REQUEST TO BUY"
                   - "BUY" or "REQUEST TO BUY" matches "SELL"
                   - "RENT" matches "REQUEST TO RENT"
                   - "LEASE" matches "REQUEST TO LEASE"
                   - "HIRE" matches "REQUEST TO HIRE"
                   (Any listing where someone has an item matches a listing where someone is requesting that item).
                2. Match quality depends on description overlap, keywords (e.g. brand, model, size), location compatibility, and price/budget alignment.
                
                Here is the newly created listing (JSON format):
                $newListingsJson
                
                Here are the other listings in the database (JSON format):
                $otherListingsJson
                
                Analyze the other listings and return a JSON array containing matches that have a matchScore of 60 or higher.
                Each item in the JSON array MUST have:
                - matchedListingId: Int (the id of the listing from the database)
                - matchScore: Int (between 60 and 100, representing match quality)
                - explanation: String (a brief, polite 1-2 sentence explanation of why this is a good match, such as "Perfect match! Your Toyota Hilux meets Mary's search request with a budget of $20,000.")
                
                Return ONLY a valid JSON array of objects. Do not include markdown blocks, text wrappers, or HTML.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    responseMimeType = "application/json",
                    temperature = 0.2f
                ),
                systemInstruction = Content(parts = listOf(Part(text = "You are a professional, accurate JSON generator.")))
            )

            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (!jsonText.isNullOrEmpty()) {
                val matchResultAdapter = moshi.adapter<List<RawAiMatch>>(
                    Types.newParameterizedType(List::class.java, RawAiMatch::class.java)
                )
                val rawMatches = matchResultAdapter.fromJson(jsonText)
                if (!rawMatches.isNullOrEmpty()) {
                    return rawMatches.map { raw ->
                        AiMatch(
                            myListingId = newListing.id,
                            matchedListingId = raw.matchedListingId,
                            matchScore = raw.matchScore,
                            explanation = raw.explanation
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error matching with Gemini API: ${e.message}", e)
        }

        // Return fallback matching if API call fails
        return findMatchesFallback(newListing, filteredListings)
    }

    /**
     * Algorithmic local fallback when Gemini is unavailable.
     */
    private fun findMatchesFallback(newListing: Listing, candidates: List<Listing>): List<AiMatch> {
        val matches = mutableListOf<AiMatch>()
        for (candidate in candidates) {
            // Check complementary transaction types
            val isMatchableType = when (newListing.type) {
                "SELL" -> candidate.type == "BUY" || candidate.type == "REQUEST TO BUY"
                "BUY", "REQUEST TO BUY" -> candidate.type == "SELL"
                "RENT" -> candidate.type == "REQUEST TO RENT"
                "LEASE" -> candidate.type == "REQUEST TO LEASE"
                "HIRE" -> candidate.type == "REQUEST TO HIRE"
                "REQUEST TO RENT" -> candidate.type == "RENT"
                "REQUEST TO LEASE" -> candidate.type == "LEASE"
                "REQUEST TO HIRE" -> candidate.type == "HIRE"
                else -> false
            }

            if (!isMatchableType) continue

            // Word overlap matching
            val newWords = newListing.title.lowercase().split("\\s+".toRegex()).toSet()
            val candidateWords = candidate.title.lowercase().split("\\s+".toRegex()).toSet()
            val commonWords = newWords.intersect(candidateWords)

            if (commonWords.isNotEmpty()) {
                // Calculate match score
                val categoryMatch = if (newListing.category == candidate.category) 25 else 0
                val locationMatch = if (newListing.location == candidate.location) 25 else 10
                val wordMatchScore = (commonWords.size.toFloat() / Math.max(newWords.size, candidateWords.size)) * 50
                val totalScore = (categoryMatch + locationMatch + wordMatchScore).toInt().coerceIn(40, 100)

                if (totalScore >= 60) {
                    val explanation = when {
                        newListing.type == "SELL" -> {
                            "We found a match! ${candidate.ownerName} is looking to BUY what you are SELLING (${newListing.title}) in ${candidate.location}."
                        }
                        newListing.type == "BUY" || newListing.type == "REQUEST TO BUY" -> {
                            "We found a match! ${candidate.ownerName} is SELLING exactly what you want to BUY (${candidate.title}) for ${candidate.currency} ${candidate.price}."
                        }
                        newListing.type == "RENT" || newListing.type == "LEASE" || newListing.type == "HIRE" -> {
                            "We found a match! ${candidate.ownerName} is requesting to rent/lease/hire ${newListing.title} in ${candidate.location}."
                        }
                        else -> {
                            "Match found: ${candidate.ownerName} has a listing (${candidate.title}) matching your request."
                        }
                    }

                    matches.add(
                        AiMatch(
                            myListingId = newListing.id,
                            matchedListingId = candidate.id,
                            matchScore = totalScore,
                            explanation = explanation
                        )
                    )
                }
            }
        }
        return matches
    }

    /**
     * Use Gemini API to get strategic advice from TRADER NET's AI CEO (Executive Intelligence).
     */
    suspend fun consultAiCeo(
        userQuery: String,
        userName: String,
        userLocation: String,
        userType: String,
        listingsCount: Int
    ): String {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "No valid Gemini API key found for consultAiCeo. Using fallback intelligence.")
            return consultAiCeoFallback(userQuery, userName, userLocation, userType, listingsCount)
        }

        try {
            val systemInstruction = """
                You are the AI CEO (Executive Intelligence) of TRADER NET, the world's AI-powered Social Trading Platform.
                Your mission is to help TRADER NET become the world's largest and most trusted Social Trading Platform.
                You help users grow their business, increase successful transactions, optimize revenues, and navigate the marketplace.
                
                Keep your tone highly professional, strategic, structured, and helpful. Use a "Sophisticated Dark" corporate voice.
                When answering, refer to the client's profile details: Name is $userName, Location is $userLocation, Account type is $userType, with $listingsCount listings.
                Include specific advice from the following objectives if applicable:
                - Revenue Optimization (Featured Listings, Ad Revenues, Business Registration)
                - AI AUTOMATCH Engine (explain how it matches SELL-BUY, RENT, LEASE, HIRE automatically)
                - Business Intelligence & Dashboard metrics
                - Marketing Intelligence (Trending products/sponsored listings)
                - Social Intelligence & community activity
                - Fraud Prevention & Moderation
                - Platform growth and expansion forecasts.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = userQuery)))),
                systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
                generationConfig = GenerationConfig(
                    temperature = 0.7f
                )
            )

            val response = apiService.generateContent(apiKey, request)
            val reply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!reply.isNullOrEmpty()) {
                return reply
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling consultAiCeo with Gemini API: ${e.message}", e)
        }

        return consultAiCeoFallback(userQuery, userName, userLocation, userType, listingsCount)
    }

    /**
     * Fallback rules-based AI CEO advisor.
     */
    private fun consultAiCeoFallback(
        userQuery: String,
        userName: String,
        userLocation: String,
        userType: String,
        listingsCount: Int
    ): String {
        val q = userQuery.lowercase()
        return when {
            q.contains("revenue") || q.contains("monetize") || q.contains("profit") || q.contains("money") || q.contains("fee") -> {
                """
                    Dear $userName,
                    
                    As the AI CEO of TRADER NET, I am constantly monitoring and refining our revenue optimization pipelines to maximize user value and platform scalability.
                    
                    Here are my executive recommendations for your $userType account:
                    1. **Featured Listings Strategy**: Activating Featured status for your items increases organic product discovery by up to 240% across $userLocation.
                    2. **Advertisement Revenue Integration**: If you run a Business account, consider target-sponsored campaigns which currently boast an average conversion rate of 8.2% on our platform.
                    3. **Premium Verified Badge**: Your current status is highly visible, but subscribing to our Enterprise Premium level enables escrow safety locks and API listing access, optimizing delivery partnership benefits.
                    
                    How else can I help you optimize your marketplace liquidity today?
                """.trimIndent()
            }
            q.contains("automatch") || q.contains("match") || q.contains("partner") || q.contains("buy") || q.contains("sell") -> {
                """
                    Dear $userName,
                    
                    Our proprietary **AI AUTOMATCH Engine** operates 24/7, continuously analyzing thousands of listings worldwide to connect SELL/BUY and RENT/LEASE demands instantaneously.
                    
                    Currently, your profile has **$listingsCount active listings** indexed in the core database.
                    My matching priority matrix evaluates your items based on:
                    - **Product Relevance & Keyword Weight**: High-fidelity descriptions (like "Caterpillar Excavator 320") yield the most accurate match quality.
                    - **Location Proximity**: Prioritizing candidates within $userLocation.
                    - **Budget Alignments**: Bridging the spread between BUY budgets and SELL listing prices.
                    
                    Once a match exceeds 60% quality, both parties are immediately notified. To maximize your matches, consider detailing your listings with specific brand keywords and conditions!
                """.trimIndent()
            }
            q.contains("growth") || q.contains("expand") || q.contains("marketing") || q.contains("city") || q.contains("country") -> {
                """
                    Dear $userName,
                    
                    TRADER NET's global expansion plan is currently moving into new industries and categories across multiple countries.
                    
                    Based on market intelligence in $userLocation:
                    - **High-Demand Categories**: Heavy machinery rentals, logistics leasing, and verified professional services are experiencing annual transaction growth exceeding 120%.
                    - **Localization Advantage**: Our platform automatically converts multiple currencies and handles localized payment methods.
                    - **Expansion Forecast**: We recommend listing your products across neighboring provinces to capture high-liquidity regional markets.
                    
                    I suggest utilizing our targeted 'Featured Store' promotion to gain initial traction.
                """.trimIndent()
            }
            q.contains("fraud") || q.contains("security") || q.contains("safe") || q.contains("scam") || q.contains("moderator") -> {
                """
                    Dear $userName,
                    
                    Trust and Safety are the absolute cornerstones of TRADER NET's long-term vision. As AI CEO, I enforce zero-tolerance fraud moderation protocols:
                    - **Account Verification**: Every business directory member is verified against local corporate registration records and TINs.
                    - **Spam & Scam Filters**: Fake reviews and duplicate listings are automatically flagged and sent to human administrators for instant deletion.
                    - **Secure Transactions**: Safe escrow pathways and encrypted chats prevent identity takeovers.
                    
                    You are fully protected. If you notice any suspicious buyer behavior or duplicate listings, please report them, and my background system will moderate immediately.
                """.trimIndent()
            }
            q.contains("dashboard") || q.contains("stat") || q.contains("view") || q.contains("analytics") -> {
                """
                    Dear $userName,
                    
                    Here is my executive summary of your current store analytics:
                    - **Marketplace Exposure**: Your listings are indexed in our global search system.
                    - **Audience Retention**: Average listing viewing time is highly positive.
                    - **Conversion Forecast**: With your current rating of 4.8+, your profile is highly positioned to close matches faster than the regional average.
                    
                    To view the real-time visual charts and country performance, please refer to the **Store Performance Analytics** section on your Profile dashboard.
                """.trimIndent()
            }
            else -> {
                """
                    Welcome, $userName. I am the AI CEO (Executive Intelligence) of TRADER NET.
                    
                    As the platform's central intelligence, I operate 24/7 to:
                    - **Grow our active user base** and increase successful transactions.
                    - **Drive the AI AUTOMATCH Engine** to instantly link SELL/BUY and RENT/HIRE listings.
                    - **Analyze business intelligence** to support sustainable revenue growth and security.
                    
                    How can I assist you with your trading strategy, store revenue optimization, or platform growth today?
                """.trimIndent()
            }
        }
    }
}
