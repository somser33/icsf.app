package com.example.ui.screens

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MessageEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.SocialViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(viewModel: SocialViewModel) {
    val activeChatUser by viewModel.activeChatUser.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var showStickers by remember { mutableStateOf(false) }
    var showVoiceRecorder by remember { mutableStateOf(false) }
    var voiceTimer by remember { mutableStateOf(0) }

    // Call Simulation state
    var activeCallType by remember { mutableStateOf<String?>(null) } // "AUDIO", "VIDEO", or null
    var callState by remember { mutableStateOf("RINGING") } // "RINGING", "CONNECTED", "ENDED"

    val user = activeChatUser ?: return

    val coroutineScope = rememberCoroutineScope()

    // Voice recorder timer simulator
    LaunchedEffect(showVoiceRecorder) {
        if (showVoiceRecorder) {
            voiceTimer = 0
            while (showVoiceRecorder) {
                delay(1000)
                voiceTimer++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Chat Header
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
                    IconButton(onClick = { viewModel.closeChat() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MessengerBlue)
                    }

                    Box(modifier = Modifier.size(40.dp)) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                        if (user.isFriend) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(GreenOnline)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(if (user.isFriend) "Active Now" else "Offline", fontSize = 11.sp, color = TextPlaceholder)
                    }

                    // Call Actions
                    IconButton(onClick = {
                        activeCallType = "AUDIO"
                        callState = "RINGING"
                    }) {
                        Icon(Icons.Default.Call, contentDescription = "Audio Call", tint = MessengerBlue)
                    }

                    IconButton(onClick = {
                        activeCallType = "VIDEO"
                        callState = "RINGING"
                    }) {
                        Icon(Icons.Default.VideoCall, contentDescription = "Video Call", tint = MessengerBlue)
                    }
                }
            }

            // Message list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatMessages, key = { it.id }) { message ->
                    MessageBubble(message = message, friendAvatar = user.avatarUrl, onReact = { emoji ->
                        viewModel.reactToMessage(message.id, emoji)
                    })
                }
            }

            // Sticker Selector Drawer
            AnimatedVisibility(visible = showStickers) {
                StickerPickerSheet(
                    onSelect = { stickerName ->
                        viewModel.sendMessage("", mediaType = "STICKER", stickerResName = stickerName)
                        showStickers = false
                    }
                )
            }

            // Voice recorder simulator row
            AnimatedVisibility(visible = showVoiceRecorder) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = RedDot, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Recording Voice: ${String.format("%02d:%02d", voiceTimer / 60, voiceTimer % 60)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RedDot,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showVoiceRecorder = false }) {
                        Text("Cancel", color = TextPlaceholder)
                    }
                    Button(
                        onClick = {
                            viewModel.sendMessage(
                                content = "Voice Message",
                                mediaType = "VOICE",
                                voiceDurationMs = voiceTimer.toLong() * 1000
                            )
                            showVoiceRecorder = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue)
                    ) {
                        Text("Send", color = Color.White)
                    }
                }
            }

            // Input controls row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Photo Attachment Select Button
                IconButton(onClick = {
                    // Simulate random pic send
                    val randomImg = "https://picsum.photos/id/${(10..200).random()}/500/500"
                    viewModel.sendMessage("Image Sent", mediaUrl = randomImg, mediaType = "IMAGE")
                }) {
                    Icon(Icons.Default.Photo, contentDescription = "Add Photo", tint = MessengerBlue)
                }

                // Sticker Pack Toggle
                IconButton(onClick = {
                    showStickers = !showStickers
                    showVoiceRecorder = false
                }) {
                    Icon(Icons.Default.InsertEmoticon, contentDescription = "Stickers", tint = MessengerBlue)
                }

                // Mic Recording Toggle
                IconButton(onClick = {
                    showVoiceRecorder = !showVoiceRecorder
                    showStickers = false
                }) {
                    Icon(Icons.Default.Mic, contentDescription = "Record Voice", tint = MessengerBlue)
                }

                // Message Text Field Input
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Aa", fontSize = 14.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MessengerBlue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("chat_text_input")
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Send Button
                IconButton(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendMessage(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = MessengerBlue)
                }
            }
        }

        // --- Calling Screens Full UI Simulation ---
        AnimatedVisibility(
            visible = activeCallType != null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF141517))
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(120.dp)) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        user.name,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (callState == "RINGING") "ICSF HD ${activeCallType} CALL - RINGING..." else "CONNECTED - HD 1080p",
                        fontSize = 13.sp,
                        color = if (callState == "CONNECTED") GreenOnline else Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    if (activeCallType == "VIDEO" && callState == "CONNECTED") {
                        // Simulated connected camera placeholder
                        Box(
                            modifier = Modifier
                                .size(width = 240.dp, height = 150.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.DarkGray)
                        ) {
                            AsyncImage(
                                model = "https://picsum.photos/id/1057/300/300",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .align(Alignment.BottomStart)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("Video Feed", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }

                // Bottom Call Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (callState == "RINGING") {
                        // Accept Button
                        IconButton(
                            onClick = { callState = "CONNECTED" },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GreenOnline)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Accept", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }

                    // Decline/End Button
                    IconButton(
                        onClick = { activeCallType = null },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(RedDot)
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: MessageEntity,
    friendAvatar: String,
    onReact: (String) -> Unit
) {
    var showReactionsByClick by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = if (message.isOutgoing) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (message.isOutgoing) Arrangement.End else Arrangement.Start
        ) {
            if (!message.isOutgoing) {
                AsyncImage(
                    model = friendAvatar,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                )
            }

            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (message.isOutgoing) 16.dp else 4.dp,
                            bottomEnd = if (message.isOutgoing) 4.dp else 16.dp
                        )
                    )
                    .background(
                        if (message.isOutgoing) {
                            if (message.mediaType == "STICKER") Color.Transparent else MessengerBlue
                        } else {
                            if (message.mediaType == "STICKER") Color.Transparent else MaterialTheme.colorScheme.outline.copy(
                                alpha = 0.2f
                            )
                        }
                    )
                    .clickable { showReactionsByClick = !showReactionsByClick }
                    .padding(
                        horizontal = if (message.mediaType == "STICKER") 0.dp else 14.dp,
                        vertical = if (message.mediaType == "STICKER") 0.dp else 10.dp
                    )
                    .widthIn(max = 260.dp)
            ) {
                when (message.mediaType) {
                    "IMAGE" -> {
                        AsyncImage(
                            model = message.mediaUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    "STICKER" -> {
                        // High-fidelity emoji-stickers
                        Text(
                            text = when (message.stickerResName) {
                                "like" -> "👍"
                                "heart" -> "❤️"
                                "haha" -> "😂"
                                "fire" -> "🔥"
                                "rocket" -> "🚀"
                                else -> "👍"
                            },
                            fontSize = 64.sp
                        )
                    }
                    "VOICE" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play voice", tint = if (message.isOutgoing) Color.White else MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Voice Note (${message.voiceDurationMs / 1000}s)",
                                color = if (message.isOutgoing) Color.White else MaterialTheme.colorScheme.onBackground,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = message.content,
                            color = if (message.isOutgoing) Color.White else MaterialTheme.colorScheme.onBackground,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Active Bubble Reaction display overlay
        if (message.reaction.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .offset(
                        x = if (message.isOutgoing) (-12).dp else 36.dp,
                        y = (-6).dp
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(message.reaction, fontSize = 12.sp)
            }
        }

        // Reaction options overlay popup
        AnimatedVisibility(visible = showReactionsByClick) {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("❤️", "👍", "😂", "😮", "😢", "🔥").forEach { emoji ->
                    Text(
                        emoji,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .clickable {
                                onReact(emoji)
                                showReactionsByClick = false
                            }
                    )
                }
            }
        }
    }
}

@Composable
fun StickerPickerSheet(onSelect: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Text("Select Sticker Pack", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPlaceholder)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stickerOptions = listOf(
                    "like" to "👍",
                    "heart" to "❤️",
                    "haha" to "😂",
                    "fire" to "🔥",
                    "rocket" to "🚀"
                )
                stickerOptions.forEach { pair ->
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clickable { onSelect(pair.first) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(pair.second, fontSize = 42.sp)
                    }
                }
            }
        }
    }
}
