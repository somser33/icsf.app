package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.NotificationEntity
import com.example.data.model.PostEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.SocialViewModel

@Composable
fun MenuProfileScreen(viewModel: SocialViewModel) {
    val currentMe by viewModel.currentMe.collectAsState()
    val activeProfileUser by viewModel.activeProfileUser.collectAsState()

    if (activeProfileUser != null) {
        // Viewing someone's profile
        ProfileView(user = activeProfileUser!!, isSelf = false, viewModel = viewModel)
    } else if (currentMe != null) {
        // General Menu & Self Profile Screen
        var showSelfProfileOnly by remember { mutableStateOf(false) }

        if (showSelfProfileOnly) {
            ProfileView(user = currentMe!!, isSelf = true, viewModel = viewModel, onBack = { showSelfProfileOnly = false })
        } else {
            GeneralMenuView(
                currentMe = currentMe!!,
                viewModel = viewModel,
                onViewSelfProfile = { showSelfProfileOnly = true }
            )
        }
    }
}

@Composable
fun ProfileView(
    user: UserEntity,
    isSelf: Boolean,
    viewModel: SocialViewModel,
    onBack: (() -> Unit)? = null
) {
    val posts by viewModel.posts.collectAsState()
    val userPosts = posts.filter { it.userId == user.id }
    val currentContext = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Custom Back Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (isSelf) {
                        onBack?.invoke()
                    } else {
                        viewModel.closeProfile()
                    }
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = FacebookBlue)
                }

                Text(
                    text = "@${user.username}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.0f)
                )

                if (!isSelf) {
                    IconButton(onClick = { viewModel.blockUser(user.id) }) {
                        Icon(Icons.Default.Block, contentDescription = "Block User", tint = RedDot)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header Hero Banner with Images
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    // Cover Photo Background
                    AsyncImage(
                        model = user.coverUrl.ifEmpty { "https://picsum.photos/id/1018/800/400" },
                        contentDescription = "Cover Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    // Avatar Circle centered overlapping
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = "Profile Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }
            }

            // Profile info & Verified check
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(user.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        if (user.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Verified Profile",
                                tint = VerifiedBadge,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text("@${user.username}", fontSize = 14.sp, color = TextPlaceholder, modifier = Modifier.padding(top = 2.dp))

                    Text(
                        text = user.bio,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    Divider(modifier = Modifier.padding(vertical = 14.dp))

                    // Location / Website Contacts Details
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = TextPlaceholder, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(user.location, fontSize = 13.sp)
                        }

                        if (user.website.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(user.website))
                                    currentContext.startActivity(intent)
                                }
                            ) {
                                Icon(Icons.Default.Language, contentDescription = null, tint = FacebookBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(user.website, fontSize = 13.sp, color = FacebookBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Profile Actions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isSelf) {
                            OutlinedButton(
                                onClick = { /* Edit Bio */ },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Edit Profile")
                            }
                        } else {
                            Button(
                                onClick = { viewModel.acceptFriendRequest(user.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.isFriend) MaterialTheme.colorScheme.background else FacebookBlue
                                )
                            ) {
                                val label = if (user.isFriend) "Friends" else "Add Friend"
                                val color = if (user.isFriend) MaterialTheme.colorScheme.onBackground else Color.White
                                Text(label, color = color)
                            }

                            Button(
                                onClick = { viewModel.openChat(user) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue)
                            ) {
                                Text("Message", color = Color.White)
                            }
                        }
                    }
                }
            }

            // User posts feed header
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${user.name}'s Publications",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Users individual posts
            if (userPosts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No publications yet.", fontSize = 13.sp, color = TextPlaceholder)
                        }
                    }
                }
            } else {
                items(userPosts, key = { it.id }) { p ->
                    PostCard(post = p, currentMe = null, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun GeneralMenuView(
    currentMe: UserEntity,
    viewModel: SocialViewModel,
    onViewSelfProfile: () -> Unit
) {
    val darkModeEnabled by viewModel.isDarkMode.collectAsState()
    val activeLang by viewModel.currentLanguage.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showLanguagesMenu by remember { mutableStateOf(false) }
    var showNotificationsDropdown by remember { mutableStateOf(false) }

    val unreadNotifs = notifications.filter { !it.isRead }.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Self Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewSelfProfile() }
                    .testTag("menu_self_profile_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = currentMe.avatarUrl,
                        contentDescription = "Me",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentMe.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedBadge, modifier = Modifier.size(15.dp))
                        }
                        Text("View and customize profile details", fontSize = 12.sp, color = TextPlaceholder)
                    }

                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextPlaceholder)
                }
            }
        }

        // Standard Utility Quick Tiles (Dark Mode, Notifications, Languages)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    // System Notifications Bell item list toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNotificationsDropdown = !showNotificationsDropdown }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = FacebookBlue)
                            if (unreadNotifs > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(RedDot)
                                        .align(Alignment.TopEnd),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$unreadNotifs", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("In-App Notifications", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(if (showNotificationsDropdown) "Hide" else "Show ($unreadNotifs unread)", fontSize = 12.sp, color = FacebookBlue)
                    }

                    // Simulated drop down bell item scroll lists
                    AnimatedVisibility(visible = showNotificationsDropdown) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(8.dp)
                        ) {
                            if (notifications.isEmpty()) {
                                Text("No alerts present.", fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                            } else {
                                notifications.take(4).forEach { notif ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.markNotificationRead(notif.id) }
                                            .padding(vertical = 6.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (notif.isRead) Color.Transparent else FacebookBlue)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(notif.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(notif.body, fontSize = 11.sp, color = TextPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Divider()

                    // Toggle Dark Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DarkMode, contentDescription = null, tint = MessengerPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Dark Display Mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Switch(
                            checked = darkModeEnabled,
                            onCheckedChange = { viewModel.toggleDarkMode() },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }

                    Divider()

                    // Select Language Dropdown
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLanguagesMenu = !showLanguagesMenu }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = GreenOnline)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Select System Language", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(
                            text = when (activeLang) {
                                "es" -> "Spanish 🇪🇸"
                                "bd" -> "Bengali 🇧🇩"
                                else -> "English 🇺🇸"
                            },
                            fontSize = 12.sp,
                            color = FacebookBlue
                        )
                    }

                    DropdownMenu(expanded = showLanguagesMenu, onDismissRequest = { showLanguagesMenu = false }) {
                        DropdownMenuItem(text = { Text("English (USA)") }, onClick = {
                            viewModel.changeLanguage("en")
                            showLanguagesMenu = false
                        })
                        DropdownMenuItem(text = { Text("Spanish (Spain)") }, onClick = {
                            viewModel.changeLanguage("es")
                            showLanguagesMenu = false
                        })
                        DropdownMenuItem(text = { Text("Bengali (Bangladesh)") }, onClick = {
                            viewModel.changeLanguage("bd")
                            showLanguagesMenu = false
                        })
                    }
                }
            }
        }

        // Compliance Moderation Deck
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = RedDot)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compliance Desk (Admin Panel)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Review reported items immediately. Simulates enterprise user policy moderations, block policies, and database triggers.",
                        fontSize = 11.sp,
                        color = TextPlaceholder
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            // Purge any flagged content or trigger simulation alerts
                            viewModel.addPost(
                                "System Alert: Admin purges illegal materials. Security policy 2FA enabled globally. Built by Dev Somser SA.",
                                mediaUrl = "",
                                mediaType = "NONE",
                                tags = "Compliance,PlatformState"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedDot),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simulate Global Policy Check", color = Color.White)
                    }
                }
            }
        }

        // Developer Credit panel
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                val context = LocalContext.current
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Developer Information", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FacebookBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ICSF Platform is engineered and maintained under the absolute high craftsmanship guidelines of Dev Somser SA. Check our official portals for customized white-label deployments.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Developed by Dev Somser SA",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "https://Somser-SA.Pro.BD",
                        fontSize = 12.sp,
                        color = FacebookBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://Somser-SA.Pro.BD"))
                                context.startActivity(intent)
                            }
                    )
                }
            }
        }

        // Log out button
        item {
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("logout_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(viewModel.translate("logout"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
