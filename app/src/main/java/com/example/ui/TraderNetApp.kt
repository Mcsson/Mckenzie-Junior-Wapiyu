package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraderNetApp(viewModel: MainViewModel) {
    val listings by viewModel.listings.collectAsStateWithLifecycle()
    val matches by viewModel.matches.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val activeChatPartner by viewModel.activeChatPartner.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val recentChats by viewModel.recentChats.collectAsStateWithLifecycle()
    val selectedListingDetail by viewModel.selectedListingDetail.collectAsStateWithLifecycle()
    val currentMatches by viewModel.currentMatches.collectAsStateWithLifecycle()
    val newMatchAlert by viewModel.newMatchAlert.collectAsStateWithLifecycle()
    val isMatchingInProgress by viewModel.isMatchingInProgress.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf("Feed") }
    var createListingDialogOpen by remember { mutableStateOf(false) }
    var voiceCallActivePartner by remember { mutableStateOf<TraderUser?>(null) }
    var videoCallActivePartner by remember { mutableStateOf<TraderUser?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )

                NavigationBarItem(
                    selected = currentTab == "Feed",
                    onClick = { currentTab = "Feed" },
                    icon = { Icon(Icons.Default.DynamicFeed, contentDescription = "Feed") },
                    label = { Text("Feed", fontSize = 11.sp) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_tab_feed")
                )
                NavigationBarItem(
                    selected = currentTab == "Marketplace",
                    onClick = { currentTab = "Marketplace" },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Marketplace") },
                    label = { Text("Market", fontSize = 11.sp) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_tab_marketplace")
                )
                NavigationBarItem(
                    selected = currentTab == "AI Matches",
                    onClick = { currentTab = "AI Matches" },
                    icon = {
                        BadgedBox(badge = {
                            val activeMatches = matches.filter { !it.isAccepted && !it.isDeclined }
                            if (activeMatches.isNotEmpty()) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) { Text(activeMatches.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Default.Psychology, contentDescription = "AI Matches")
                        }
                    },
                    label = { Text("AI Match", fontSize = 11.sp) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_tab_ai_matches")
                )
                NavigationBarItem(
                    selected = currentTab == "Chats",
                    onClick = { currentTab = "Chats" },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chats") },
                    label = { Text("Chats", fontSize = 11.sp) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_tab_chats")
                )
                NavigationBarItem(
                    selected = currentTab == "Profiles",
                    onClick = { currentTab = "Profiles" },
                    icon = { Icon(Icons.Default.Business, contentDescription = "Profiles") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    colors = navItemColors,
                    modifier = Modifier.testTag("nav_tab_profiles")
                )
            }
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TRADER NET",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (currentTab) {
                                "Feed" -> "Discover"
                                "Marketplace" -> "Marketplace"
                                "AI Matches" -> "AI Matches"
                                "Chats" -> "Discussions"
                                else -> "Business Hub"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.5).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // Profile quick switcher to demonstrate different UI perspectives
                    var showUserMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showUserMenu = true }) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Switch User")
                    }
                    DropdownMenu(
                        expanded = showUserMenu,
                        onDismissRequest = { showUserMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Switch Active Perspective:") },
                            onClick = {},
                            enabled = false
                        )
                        users.forEach { user ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(
                                            model = user.avatar,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            user.name + if (user.type == "BUSINESS") " (Biz)" else "",
                                            fontWeight = if (currentUser?.id == user.id) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.switchActiveUser(user.id)
                                    showUserMenu = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen router
            when (currentTab) {
                "Feed" -> FeedScreen(
                    socialPosts = socialPosts,
                    users = users,
                    onLikeClick = { viewModel.toggleLikePost(it) },
                    onPostCreated = { content, type, media -> viewModel.createSocialPost(content, type, media) },
                    currentUser = currentUser
                )
                "Marketplace" -> MarketplaceScreen(
                    listings = listings,
                    onListingClick = { viewModel.selectListing(it) },
                    onCreateListingClick = { createListingDialogOpen = true }
                )
                "AI Matches" -> AiMatchesScreen(
                    matches = matches,
                    listings = listings,
                    users = users,
                    onAccept = { viewModel.acceptMatch(it) },
                    onDecline = { viewModel.declineMatch(it) },
                    onChat = { partner ->
                        viewModel.openChatWith(partner)
                        currentTab = "Chats"
                    }
                )
                "Chats" -> ChatsScreen(
                    recentChats = recentChats,
                    activePartner = activeChatPartner,
                    messages = activeChatMessages,
                    users = users,
                    currentUser = currentUser,
                    onCloseChat = { viewModel.closeChat() },
                    onOpenChat = { viewModel.openChatWith(it) },
                    onSendMessage = { text, listingId -> viewModel.sendChatMessage(text, listingId) },
                    onVoiceCall = { partner -> voiceCallActivePartner = partner },
                    onVideoCall = { partner -> videoCallActivePartner = partner }
                )
                "Profiles" -> ProfilesScreen(
                    currentUser = currentUser,
                    allUsers = users,
                    listings = listings,
                    onSwitchUser = { viewModel.switchActiveUser(it) },
                    onConsultAiCeo = { ceo ->
                        viewModel.openChatWith(ceo)
                        currentTab = "Chats"
                    }
                )
            }

            // --- AI Automatching Loader Overlay ---
            if (isMatchingInProgress) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.75f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.padding(32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "AI Automatch Engine Active",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Searching millions of listings worldwide for complementary matches...",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // --- Real-time AI Match Alert Notification Dialog ---
            newMatchAlert?.let { alert ->
                // Locate the candidate listings and users
                val myListing = listings.find { it.id == alert.myListingId }
                val matchedListing = listings.find { it.id == alert.matchedListingId }
                val otherUser = users.find { it.id == matchedListing?.userId }

                if (myListing != null && matchedListing != null && otherUser != null) {
                    Dialog(onDismissRequest = { viewModel.dismissMatchAlert() }) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Pulsing badge header
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "PERFECT AI MATCH FOUND!",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 12.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Match score circle
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.sweepGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.tertiary,
                                                    MaterialTheme.colorScheme.primary
                                                )
                                            )
                                        )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                    ) {
                                        Text(
                                            "${alert.matchScore}%",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 24.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Match comparison details
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Your Listing", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(myListing.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                        Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) { Text(myListing.type) }
                                    }
                                    Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.padding(horizontal = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("${otherUser.name}'s", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(matchedListing.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center)
                                        Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer) { Text(matchedListing.type) }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Explanation text box
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        alert.explanation,
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // User details
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = otherUser.avatar,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(otherUser.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            if (otherUser.isVerified) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF1DA1F2), modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Text(otherUser.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Interactive Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.declineMatch(alert); viewModel.dismissMatchAlert() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Decline", fontSize = 13.sp)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.acceptMatch(alert)
                                            viewModel.dismissMatchAlert()
                                            viewModel.openChatWith(otherUser)
                                            currentTab = "Chats"
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Accept & Chat", fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Custom Video Call & Voice Call Overlays ---
            voiceCallActivePartner?.let { partner ->
                Dialog(onDismissRequest = { voiceCallActivePartner = null }) {
                    Card(
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("TRADER NET Calling...", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            AsyncImage(
                                model = partner.avatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(partner.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("HD Voice Call Active", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(24.dp))
                            FloatingActionButton(
                                onClick = { voiceCallActivePartner = null },
                                containerColor = Color.Red,
                                contentColor = Color.White,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.CallEnd, contentDescription = "End Call")
                            }
                        }
                    }
                }
            }

            videoCallActivePartner?.let { partner ->
                Dialog(onDismissRequest = { videoCallActivePartner = null }) {
                    Card(
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(280.dp, 400.dp)
                                .clip(RoundedCornerShape(24.dp))
                        ) {
                            // Large video mock
                            AsyncImage(
                                model = partner.avatar,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Overlay gradient for UI readable text
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.4f),
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.7f)
                                            )
                                        )
                                    )
                            )
                            // Call partner details
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Trader Net HD Video Call", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                
                                // Mini selfie video overlay
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .size(60.dp, 90.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = currentUser?.avatar,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(partner.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                                    Text("00:14 • Screen Sharing Enabled", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        IconButton(onClick = {}, colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.3f))) {
                                            Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
                                        }
                                        FloatingActionButton(
                                            onClick = { videoCallActivePartner = null },
                                            containerColor = Color.Red,
                                            contentColor = Color.White,
                                            shape = CircleShape,
                                            modifier = Modifier.size(56.dp)
                                        ) {
                                            Icon(Icons.Default.CallEnd, contentDescription = "End Call")
                                        }
                                        IconButton(onClick = {}, colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.3f))) {
                                            Icon(Icons.Default.ScreenShare, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Selected Listing Detail Dialog ---
            selectedListingDetail?.let { listing ->
                val owner = users.find { it.id == listing.userId }
                Dialog(onDismissRequest = { viewModel.selectListing(null) }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .padding(12.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            Box(modifier = Modifier.height(180.dp).fillMaxWidth()) {
                                AsyncImage(
                                    model = listing.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                            )
                                        )
                                )
                                IconButton(
                                    onClick = { viewModel.selectListing(null) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                                }
                                Text(
                                    listing.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${listing.currency} ${listing.price}" + if (listing.type.contains("RENT") || listing.type.contains("HIRE")) "/day" else "",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(listing.type, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                        Text(listing.category)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text(listing.condition)
                                    }
                                    if (listing.isNegotiable) {
                                        Badge(containerColor = Color(0xFF4CAF50).copy(alpha = 0.2f), contentColor = Color(0xFF2E7D32)) {
                                            Text("Negotiable")
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(listing.location, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text("Description", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(listing.longDesc, style = MaterialTheme.typography.bodyMedium)

                                Spacer(modifier = Modifier.height(20.dp))

                                // Listing Owner Profile Summary
                                Text("Listed By", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                owner?.let { u ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                            .padding(12.dp)
                                    ) {
                                        AsyncImage(
                                            model = u.avatar,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(u.name, fontWeight = FontWeight.Bold)
                                                if (u.isVerified) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF1DA1F2), modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Text(u.bio, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                            }

                            // CTA bar at the bottom of detail
                            Surface(
                                tonalElevation = 8.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    owner?.let { partner ->
                                        if (partner.id != currentUser?.id) {
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.selectListing(null)
                                                    viewModel.openChatWith(partner)
                                                    currentTab = "Chats"
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Chat")
                                            }
                                            Button(
                                                onClick = {
                                                    viewModel.selectListing(null)
                                                    viewModel.openChatWith(partner)
                                                    currentTab = "Chats"
                                                    videoCallActivePartner = partner
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Video Call")
                                            }
                                        } else {
                                            Button(
                                                onClick = { viewModel.selectListing(null) },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Close Listing")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Create Listing Dialog Form ---
            if (createListingDialogOpen) {
                var title by remember { mutableStateOf("") }
                var type by remember { mutableStateOf("SELL") }
                var category by remember { mutableStateOf("Vehicles") }
                var priceString by remember { mutableStateOf("") }
                var shortDesc by remember { mutableStateOf("") }
                var longDesc by remember { mutableStateOf("") }
                var condition by remember { mutableStateOf("New") }
                var location by remember { mutableStateOf("Port Moresby, PNG") }
                var isNegotiable by remember { mutableStateOf(true) }
                var selectedMockImage by remember { mutableStateOf("") }

                val typeOptions = listOf("SELL", "BUY", "RENT", "LEASE", "HIRE", "REQUEST TO BUY", "REQUEST TO RENT", "REQUEST TO LEASE", "REQUEST TO HIRE")
                val categoryOptions = listOf("Vehicles", "Machinery", "Electronics", "Land", "Services", "Industrial Equipment", "Office Equipment")
                val conditionOptions = listOf("New", "Used - Like New", "Used - Good", "N/A")

                // Predefined mockup image links for easy listing creation
                val mockImages = listOf(
                    "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=150" to "Truck",
                    "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=150" to "Machinery",
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=150" to "Tech",
                    "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=150" to "Land",
                    "https://images.unsplash.com/photo-1581094288338-2314dddb7ecc?w=150" to "Industry"
                )

                Dialog(onDismissRequest = { createListingDialogOpen = false }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.9f)
                            .padding(8.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                "Create Trader Listing",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Product/Requirement Title") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("create_listing_title_input"),
                                singleLine = true
                            )

                            // Type dropdown/row
                            Text("Transaction Type", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                items(typeOptions) { option ->
                                    FilterChip(
                                        selected = type == option,
                                        onClick = { type = option },
                                        label = { Text(option, fontSize = 11.sp) }
                                    )
                                }
                            }

                            // Category dropdown/row
                            Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                items(categoryOptions) { option ->
                                    FilterChip(
                                        selected = category == option,
                                        onClick = { category = option },
                                        label = { Text(option, fontSize = 11.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = priceString,
                                    onValueChange = { priceString = it },
                                    label = { Text("Price (USD)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 12.dp),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = location,
                                    onValueChange = { location = it },
                                    label = { Text("Location") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 12.dp),
                                    singleLine = true
                                )
                            }

                            Text("Condition", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                items(conditionOptions) { option ->
                                    FilterChip(
                                        selected = condition == option,
                                        onClick = { condition = option },
                                        label = { Text(option, fontSize = 11.sp) }
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(checked = isNegotiable, onCheckedChange = { isNegotiable = it })
                                Text("Price is Negotiable", style = MaterialTheme.typography.bodyMedium)
                            }

                            OutlinedTextField(
                                value = shortDesc,
                                onValueChange = { shortDesc = it },
                                label = { Text("Short Tagline") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = longDesc,
                                onValueChange = { longDesc = it },
                                label = { Text("Detailed Description") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .padding(bottom = 12.dp),
                                maxLines = 4
                            )

                            // Image mockup selector
                            Text("Select Cover Illustration", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                items(mockImages) { (url, name) ->
                                    Card(
                                        modifier = Modifier
                                            .size(70.dp)
                                            .clickable { selectedMockImage = url }
                                            .border(
                                                width = if (selectedMockImage == url) 2.dp else 0.dp,
                                                color = if (selectedMockImage == url) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Text(
                                                name,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .background(Color.Black.copy(alpha = 0.6f))
                                                    .fillMaxWidth(),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { createListingDialogOpen = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        val price = priceString.toDoubleOrNull() ?: 0.0
                                        viewModel.createListing(
                                            title = title,
                                            type = type,
                                            category = category,
                                            price = price,
                                            shortDesc = shortDesc,
                                            longDesc = longDesc,
                                            condition = condition,
                                            location = location,
                                            isNegotiable = isNegotiable,
                                            imageUrl = selectedMockImage
                                        )
                                        createListingDialogOpen = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("submit_create_listing_button"),
                                    enabled = title.isNotBlank()
                                ) {
                                    Text("Automatch")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== SUB-SCREENS ====================

// --- 1. FEED SCREEN (Timeline Posts, Stories, TikTok Reels) ---
@Composable
fun FeedScreen(
    socialPosts: List<SocialPost>,
    users: List<TraderUser>,
    onLikeClick: (SocialPost) -> Unit,
    onPostCreated: (String, String, String) -> Unit,
    currentUser: TraderUser?
) {
    var selectedFeedSubTab by remember { mutableStateOf("Timeline") } // "Timeline" or "Reels"
    var isNewPostOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toggle bar between standard timeline and Reels
        TabRow(selectedTabIndex = if (selectedFeedSubTab == "Timeline") 0 else 1) {
            Tab(
                selected = selectedFeedSubTab == "Timeline",
                onClick = { selectedFeedSubTab = "Timeline" },
                text = { Text("Timeline Feed", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedFeedSubTab == "Reels",
                onClick = { selectedFeedSubTab = "Reels" },
                text = { Text("TikTok Reels 🎬", fontWeight = FontWeight.Bold) }
            )
        }

        if (selectedFeedSubTab == "Timeline") {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
            ) {
                // Horizontal Stories bar at the very top
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Trader Network Stories", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Post item (from the HTML design)
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(64.dp)
                                    .clickable { isNewPostOpen = true }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        )
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Post",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Post",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }

                        // 2. Users stories
                        items(users) { user ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(64.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (user.isVerified) {
                                                Brush.linearGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.secondary
                                                    )
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.outlineVariant,
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    )
                                                )
                                            }
                                        )
                                        .padding(2.dp)
                                ) {
                                    AsyncImage(
                                        model = user.avatar,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    user.name.split(" ").firstOrNull() ?: "",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }

                // Quick post starter row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .clickable { isNewPostOpen = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = currentUser?.avatar,
                            contentDescription = null,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "What are you buying, selling, or leasing today?",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Timeline Feed Posts
                val textPosts = socialPosts.filter { it.type == "POST" }
                if (textPosts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Text("No posts on timeline yet.")
                        }
                    }
                } else {
                    items(textPosts) { post ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column {
                                // Post Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = post.userAvatar,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(post.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Just now • Port Moresby", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {}) {
                                        Icon(Icons.Default.MoreVert, contentDescription = null)
                                    }
                                }

                                // Content text
                                Text(
                                    post.content,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                // Attached photo/media
                                if (post.mediaUrl.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AsyncImage(
                                        model = post.mediaUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                // Interactive footer
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onLikeClick(post) }) {
                                            Icon(
                                                if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Like",
                                                tint = if (post.isLiked) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text("${post.likesCount}", fontSize = 13.sp)

                                        Spacer(modifier = Modifier.width(16.dp))

                                        IconButton(onClick = {}) {
                                            Icon(Icons.Default.Comment, contentDescription = "Comment")
                                        }
                                        Text("${post.commentsCount}", fontSize = 13.sp)
                                    }

                                    Row {
                                        IconButton(onClick = {}) {
                                            Icon(Icons.Default.Share, contentDescription = "Share")
                                        }
                                        IconButton(onClick = {}) {
                                            Icon(Icons.Default.BookmarkBorder, contentDescription = "Save")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // TikTok style vertical immersive Reels
            val reels = socialPosts.filter { it.type == "REEL" }
            if (reels.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No reels recorded yet.")
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    val activeReel = reels.first() // render top reel in stack
                    AsyncImage(
                        model = activeReel.mediaUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(0.3f), Color.Transparent, Color.Black.copy(0.75f))
                                )
                            )
                    )

                    // Overlay interaction sidebar
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp, bottom = 100.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { onLikeClick(activeReel) },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (activeReel.isLiked) Color.Red else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text("${activeReel.likesCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {},
                                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Comment, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Text("${activeReel.commentsCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {},
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }

                        IconButton(
                            onClick = {},
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }

                    // Bottom info label
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 32.dp, end = 80.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = activeReel.userAvatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(activeReel.userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            activeReel.content,
                            color = Color.White,
                            fontSize = 13.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // New post creation dialog
    if (isNewPostOpen) {
        var postContent by remember { mutableStateOf("") }
        var postType by remember { mutableStateOf("POST") } // POST, REEL, STORY
        val mockMedia = "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?w=500" // dynamic background

        Dialog(onDismissRequest = { isNewPostOpen = false }) {
            Card(
                modifier = Modifier.padding(12.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Share on Trader Net Feed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = postType == "POST", onClick = { postType = "POST" }, label = { Text("Standard Post") })
                        FilterChip(selected = postType == "REEL", onClick = { postType = "REEL" }, label = { Text("Reel Video") })
                        FilterChip(selected = postType == "STORY", onClick = { postType = "STORY" }, label = { Text("Story") })
                    }

                    OutlinedTextField(
                        value = postContent,
                        onValueChange = { postContent = it },
                        label = { Text("What's on your mind?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isNewPostOpen = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                onPostCreated(postContent, postType, if (postType != "POST") mockMedia else "")
                                isNewPostOpen = false
                            },
                            modifier = Modifier.weight(1f),
                            enabled = postContent.isNotBlank()
                        ) {
                            Text("Share Now")
                        }
                    }
                }
            }
        }
    }
}

// --- 2. MARKETPLACE SCREEN (Products, Search, Request Types) ---
@Composable
fun MarketplaceScreen(
    listings: List<Listing>,
    onListingClick: (Listing) -> Unit,
    onCreateListingClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All") }

    val categories = listOf("All", "Vehicles", "Machinery", "Electronics", "Land", "Services", "Industrial Equipment")
    val types = listOf("All", "SELL", "BUY", "RENT", "LEASE", "HIRE")

    val filteredListings = listings.filter { listing ->
        val matchesSearch = listing.title.contains(searchQuery, ignoreCase = true) ||
                listing.longDesc.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategoryFilter == "All" || listing.category == selectedCategoryFilter
        val matchesType = selectedTypeFilter == "All" || listing.type.contains(selectedTypeFilter)
        matchesSearch && matchesCategory && matchesType
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search products, requirements, machinery...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("marketplace_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            // Transaction Type filter pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                items(types) { t ->
                    FilterChip(
                        selected = selectedTypeFilter == t,
                        onClick = { selectedTypeFilter = t },
                        label = { Text(t, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Category filter row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = { selectedCategoryFilter = cat },
                        label = { Text(cat, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Listings count & summary
            Text(
                text = "${filteredListings.size} Listings available",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (filteredListings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No listings matched your criteria.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredListings) { listing ->
                        Card(
                            onClick = { onListingClick(listing) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("listing_card_${listing.id}"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(modifier = Modifier.height(110.dp)) {
                                AsyncImage(
                                    model = listing.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .fillMaxHeight(),
                                    contentScale = ContentScale.Crop
                                )
                                Column(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .weight(1f),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                listing.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Badge(
                                                containerColor = when {
                                                    listing.type.contains("SELL") -> Color(0xFFE3F2FD)
                                                    listing.type.contains("BUY") -> Color(0xFFE8F5E9)
                                                    listing.type.contains("RENT") -> Color(0xFFFFF3E0)
                                                    else -> Color(0xFFF3E5F5)
                                                },
                                                contentColor = Color.Black
                                            ) {
                                                Text(listing.type, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            listing.shortDesc,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${listing.currency} ${listing.price}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            listing.location,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button to Add Listings & Auto-Match
        FloatingActionButton(
            onClick = onCreateListingClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("create_listing_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create Listing")
        }
    }
}

// --- 3. AI MATCHES SCREEN (Active Trading Alerts) ---
@Composable
fun AiMatchesScreen(
    matches: List<AiMatch>,
    listings: List<Listing>,
    users: List<TraderUser>,
    onAccept: (AiMatch) -> Unit,
    onDecline: (AiMatch) -> Unit,
    onChat: (TraderUser) -> Unit
) {
    val activeMatches = matches.filter { !it.isDeclined }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Explanatory Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "AI Automatch Centre",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "Trader Net's AI searches matching interests worldwide and connects complementary transactions automatically.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeMatches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No match recommendations yet. Try creating a listing!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(activeMatches) { match ->
                    val mine = listings.find { it.id == match.myListingId }
                    val theirs = listings.find { it.id == match.matchedListingId }
                    val user = users.find { it.id == theirs?.userId }

                    if (mine != null && theirs != null && user != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_card_${match.id}"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF1E1E24),
                                                Color(0xFF09090B)
                                            )
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                // Match Score header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                "AI AUTOMATCH",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                        Text(
                                            "Perfect Connection",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (match.isAccepted) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.primary) {
                                            Text("Connected 🤝", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                    } else {
                                        Text("${match.matchScore}% Quality", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Visual connecting row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Your listing", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(mine.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(mine.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                        Text("Matched listing", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
                                        Text(theirs.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End)
                                        Text(theirs.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // AI Explanation
                                Text(
                                    match.explanation,
                                    fontSize = 11.sp,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Partner info card
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AsyncImage(
                                        model = user.avatar,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            if (user.isVerified) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                            Text(" ${user.rating} • ${user.location}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Actions
                                if (!match.isAccepted) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onDecline(match) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.4f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text("Ignore", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { onAccept(match) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.White,
                                                contentColor = Color.Black
                                            )
                                        ) {
                                            Text("Accept & Connect", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { onChat(user) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Open Discussion Thread", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 4. CHATS SCREEN (Conversation Thread, Mock Calls) ---
@Composable
fun ChatsScreen(
    recentChats: List<ChatMessage>,
    activePartner: TraderUser?,
    messages: List<ChatMessage>,
    users: List<TraderUser>,
    currentUser: TraderUser?,
    onCloseChat: () -> Unit,
    onOpenChat: (TraderUser) -> Unit,
    onSendMessage: (String, Int?) -> Unit,
    onVoiceCall: (TraderUser) -> Unit,
    onVideoCall: (TraderUser) -> Unit
) {
    if (activePartner == null) {
        // Show Conversations List
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                "Active Messages",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )

            if (recentChats.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No discussions yet. Go to AI Matches to connect!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn {
                    items(recentChats) { chat ->
                        val chatUser = users.find { it.id == if (chat.senderId == currentUser?.id) chat.receiverId else chat.senderId }
                        chatUser?.let { u ->
                            ListItem(
                                headlineContent = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(u.name, fontWeight = FontWeight.Bold)
                                        if (u.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF1DA1F2), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                },
                                supportingContent = {
                                    Text(
                                        chat.messageText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingContent = {
                                    AsyncImage(
                                        model = u.avatar,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                    )
                                },
                                trailingContent = {
                                    Text("Active", fontSize = 11.sp, color = Color.Green)
                                },
                                modifier = Modifier
                                    .clickable { onOpenChat(u) }
                                    .testTag("chat_user_item_${u.id}")
                            )
                            Divider()
                        }
                    }
                }
            }
        }
    } else {
        // Show Active Chat Window
        var textInput by remember { mutableStateOf("") }
        val listState = rememberScrollState()

        // Auto Scroll to bottom
        LaunchedEffect(messages.size) {
            launch {
                delay(100)
                listState.animateScrollTo(listState.maxValue)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Chat Header
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCloseChat) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                        AsyncImage(
                            model = activePartner.avatar,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(activePartner.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (activePartner.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF1DA1F2), modifier = Modifier.size(14.dp))
                                }
                            }
                            Text("Online • typing standard...", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Call Actions
                    Row {
                        IconButton(onClick = { onVoiceCall(activePartner) }) {
                            Icon(Icons.Default.Call, contentDescription = "Call")
                        }
                        IconButton(onClick = { onVideoCall(activePartner) }) {
                            Icon(Icons.Default.Videocam, contentDescription = "Video Call")
                        }
                    }
                }
            }

            // Message Body List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp)
                    .verticalScroll(listState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                messages.forEach { msg ->
                    val isMe = msg.senderId == currentUser?.id
                    val isSystem = msg.senderId == "system"

                    when {
                        isSystem -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    msg.messageText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        isMe -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp),
                                    modifier = Modifier.widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        msg.messageText,
                                        modifier = Modifier.padding(12.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp),
                                    modifier = Modifier.widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        msg.messageText,
                                        modifier = Modifier.padding(12.dp),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Typing panel
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Write your message...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            onSendMessage(textInput, null)
                            textInput = ""
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

// --- 5. PROFILES SCREEN (Bios, Verified store badges, Analytics) ---
@Composable
fun ProfilesScreen(
    currentUser: TraderUser?,
    allUsers: List<TraderUser>,
    listings: List<Listing>,
    onSwitchUser: (String) -> Unit,
    onConsultAiCeo: (TraderUser) -> Unit
) {
    currentUser?.let { u ->
        val userListings = listings.filter { it.userId == u.id }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Profile Header Banner
            Box(modifier = Modifier.height(140.dp).fillMaxWidth()) {
                AsyncImage(
                    model = u.coverPhoto,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Bottom Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )
            }

            // Profile Info Overlay
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = (-40).dp)
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    AsyncImage(
                        model = u.avatar,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.offset(y = (-30).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(u.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        if (u.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF1DA1F2), modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(u.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(u.location, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Rating", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                                Text(" ${u.rating}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        VerticalDivider(modifier = Modifier.height(30.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Listings", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${userListings.size}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        VerticalDivider(modifier = Modifier.height(30.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Account", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(u.type, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bio Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            u.bio,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                    // --- AI CEO EXECUTIVE INTELLIGENCE HUB ---
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "AI CEO Executive Intelligence Suite",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                ),
                                RoundedCornerShape(16.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF121214))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Pulsing / glowing online tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF4CAF50))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "AI CEO ONLINE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4CAF50),
                                        letterSpacing = 1.sp
                                    )
                                }
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    contentColor = MaterialTheme.colorScheme.primary
                                ) {
                                    Text("v3.5 Flash", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Continuous Platform Optimization",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                "Autonomous seller matching, trust validation, business intelligence forecasting, and strategic marketing diagnostics.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Business Intelligence stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 1. Revenue Forecast card
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("ANNUAL GROWTH", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("+114.2%", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF4CAF50))
                                        Text("Revenue Forecast", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                // 2. Successful matches card
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("ACTIVE MATCHES", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("1,420 Items", fontSize = 14.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        Text("Automatch Engine", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                // 3. Fraud Prevention monitor card
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("TRUST & SAFETY", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("0 Risk Flags", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF00E5FF))
                                        Text("Fraud Shield Active", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive Automatch Rule Map representation
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.4f))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        "AUTOMATCH CHANNELS ACTIVE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("SELL → BUY", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text("RENT → REQUEST TO RENT", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("LEASE → REQUEST TO LEASE", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text("HIRE → REQUEST TO HIRE", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Strategy recommendation panel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "AI CEO Strategic Recommendation:",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        if (u.type == "BUSINESS") {
                                            "\"Heavy machinery and certified electronic listings are displaying 120%+ transaction velocities. We recommend promoting your items to 'Featured' status to maximize location discovery.\""
                                        } else {
                                            "\"Our Automatch engine has matched 18.5% of listings today. Complete your store profile to receive verified buyers in real-time.\""
                                        },
                                        fontSize = 11.sp,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Consult AI CEO Action Button
                            Button(
                                onClick = {
                                    val ceoUser = allUsers.find { it.id == "user_ai_ceo" }
                                    if (ceoUser != null) {
                                        onConsultAiCeo(ceoUser)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Consult AI CEO (24/7 Intelligence Support)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    // --- BUSINESS STORE DIRECTORY MODULE (If User is Business) ---
                    if (u.type == "BUSINESS") {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Verified Business Directory details",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Business Category:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(u.businessCategory ?: "Machinery", fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Registration Number:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(u.businessRegNo ?: "N/A", fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("TIN / Tax Taxpayer:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(u.tin ?: "N/A", fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Official Website:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(u.website ?: "N/A", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        // --- 2. COMPANY ANALYTICS DASHBOARD ---
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Store Performance Analytics",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Listing Views", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("14.5k", fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    }
                                    VerticalDivider(modifier = Modifier.height(24.dp))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Lease Revenue", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("$18,200", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFF4CAF50))
                                    }
                                    VerticalDivider(modifier = Modifier.height(24.dp))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Ad Conversions", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("82", fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Simple mock chart drawing inside Canvas
                                Text("Clicks & Conversion History (Weekly)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                ) {
                                    val width = size.width
                                    val height = size.height
                                    val points = listOf(0.1f to 0.3f, 0.25f to 0.5f, 0.4f to 0.2f, 0.55f to 0.8f, 0.7f to 0.6f, 0.85f to 0.9f, 1f to 0.75f)

                                    // Draw background lines
                                    drawLine(Color.LightGray.copy(alpha = 0.3f), start = androidx.compose.ui.geometry.Offset(0f, height*0.5f), end = androidx.compose.ui.geometry.Offset(width, height*0.5f), strokeWidth = 1f)

                                    // Draw path line
                                    val path = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height - (points.first().second * height))
                                        for (i in 1 until points.size) {
                                            lineTo(points[i].first * width, height - (points[i].second * height))
                                        }
                                    }
                                    drawPath(path, color = Color(0xFF6200EE), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
                                }
                            }
                        }
                    }

                    // --- Active Listings Row ---
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Active Store Listings",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (userListings.isEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No active listings created by this user profile.")
                            }
                        }
                    } else {
                        userListings.forEach { listing ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = listing.imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(listing.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${listing.currency} ${listing.price}", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                        Text(listing.type, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
