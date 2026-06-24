package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.ui.viewmodel.SocialViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerScreen(viewModel: SocialViewModel) {
    val conversations by viewModel.conversations.collectAsState()
    val friendsList by viewModel.friends.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredConversations = conversations.filter {
        it.otherUser.name.contains(searchQuery, ignoreCase = true) ||
        it.lastMessage.content.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Messenger Custom Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chats",
                    color = MessengerBlue,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { /* Simulate Camera Shot */ },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { /* Simulate Edit Contact */ },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Search conversations bar
        Row(modifier = Modifier.padding(16.dp)) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search messages", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextPlaceholder) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("messenger_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Active Friends Horizontal Scroll
            item {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(
                        text = "Active Status",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPlaceholder,
                        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(friendsList, key = { it.id }) { friend ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { viewModel.openChat(friend) }
                                    .width(60.dp)
                            ) {
                                Box(modifier = Modifier.size(52.dp)) {
                                    AsyncImage(
                                        model = friend.avatarUrl,
                                        contentDescription = friend.name,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                    // Active Status Green Dot Badge
                                    Box(
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clip(CircleShape)
                                            .background(GreenOnline)
                                            .border(2.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                            .align(Alignment.BottomEnd)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    friend.name.split(" ").firstOrNull() ?: "",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(top = 16.dp))
                }
            }

            // Conversations List
            if (filteredConversations.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = TextPlaceholder, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No discussions active yet. Tap on any online contact to start talking!", fontSize = 13.sp, color = TextPlaceholder, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(filteredConversations, key = { it.lastMessage.id }) { chat ->
                    ConversationRow(chat = chat, onClick = { viewModel.openChat(chat.otherUser) })
                }
            }
        }
    }
}

@Composable
fun ConversationRow(
    chat: com.example.data.repository.ConversationItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("conversation_row_${chat.otherUser.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(56.dp)) {
            AsyncImage(
                model = chat.otherUser.avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
            // Simulating online friends
            if (chat.otherUser.isFriend) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(GreenOnline)
                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = chat.otherUser.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (chat.otherUser.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedBadge, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val displayMsg = when (chat.lastMessage.mediaType) {
                "IMAGE" -> "Sent an image attachment"
                "STICKER" -> "Sent a sticker"
                "VOICE" -> "Voice note 🎙️"
                else -> chat.lastMessage.content
            }

            Text(
                text = if (chat.lastMessage.isOutgoing) "You: $displayMsg" else displayMsg,
                fontSize = 13.sp,
                fontWeight = if (chat.lastMessage.status != "READ" && !chat.lastMessage.isOutgoing) FontWeight.Bold else FontWeight.Normal,
                color = if (chat.lastMessage.status != "READ" && !chat.lastMessage.isOutgoing) MaterialTheme.colorScheme.onBackground else TextPlaceholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right details indicator (Timestamp + checkmarks)
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "3:12 PM",
                fontSize = 11.sp,
                color = TextPlaceholder
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (chat.lastMessage.isOutgoing) {
                val icon = when (chat.lastMessage.status) {
                    "READ" -> Icons.Default.CheckCircle
                    else -> Icons.Default.CheckCircle
                }
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (chat.lastMessage.status == "READ") MessengerBlue else TextPlaceholder.copy(alpha = 0.5f),
                    modifier = Modifier.size(15.dp)
                )
            } else if (chat.lastMessage.status != "READ") {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MessengerBlue)
                )
            }
        }
    }
}
