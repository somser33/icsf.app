package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GroupEntity
import com.example.data.model.PageEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.SocialViewModel

@Composable
fun GroupsPagesScreen(viewModel: SocialViewModel) {
    val groupsList by viewModel.groups.collectAsState()
    val pagesList by viewModel.pages.collectAsState()

    var selectedTab by remember { mutableStateOf("Groups") } // "Groups" or "Pages"
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Row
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
                    text = "Communities",
                    color = FacebookBlue,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Selection Tab row
        TabRow(
            selectedTabIndex = if (selectedTab == "Groups") 0 else 1,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTab == "Groups",
                onClick = { selectedTab = "Groups" },
                text = { Text("Groups", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == "Pages",
                onClick = { selectedTab = "Pages" },
                text = { Text("Pages", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            )
        }

        // List Display
        if (selectedTab == "Groups") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(groupsList, key = { it.id }) { group ->
                    GroupCard(group = group, onJoin = { viewModel.toggleJoinGroup(group.id) })
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pagesList, key = { it.id }) { page ->
                    PageCard(page = page, onLike = { viewModel.toggleLikePage(page.id) })
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCommunityDialog(
            tabType = selectedTab,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, desc, category, coverUrl ->
                if (selectedTab == "Groups") {
                    // Create simulated group in posts or notify
                    viewModel.addPost(
                        content = "Welcome to our new ICSF community Group: \"$name\"! Category: $category. Desc: $desc",
                        mediaUrl = coverUrl,
                        mediaType = if (coverUrl.isNotEmpty()) "IMAGE" else "NONE",
                        tags = "NewGroup,Communities",
                        groupOrPageName = name
                    )
                } else {
                    viewModel.addPost(
                        content = "Official Launch of the Page: \"$name\"! $desc. Follow us for professional updates.",
                        mediaUrl = coverUrl,
                        mediaType = if (coverUrl.isNotEmpty()) "IMAGE" else "NONE",
                        tags = "NewPage,Official",
                        groupOrPageName = name
                    )
                }
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun GroupCard(
    group: GroupEntity,
    onJoin: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("group_card_${group.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            AsyncImage(
                model = group.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("${group.category} • ${String.format("%,d", group.membersCount)} Members", fontSize = 12.sp, color = TextPlaceholder)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(group.description, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (group.isJoined) MaterialTheme.colorScheme.background else FacebookBlue
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    val label = if (group.isJoined) "Joined" else "Join"
                    val col = if (group.isJoined) MaterialTheme.colorScheme.onBackground else Color.White
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = col)
                }
            }
        }
    }
}

@Composable
fun PageCard(
    page: PageEntity,
    onLike: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("page_card_${page.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            AsyncImage(
                model = page.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(page.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = "Verified Official", tint = VerifiedBadge, modifier = Modifier.size(15.dp))
                    }
                    Text("${page.category} • ${String.format("%,d", page.likesCount)} Likes", fontSize = 12.sp, color = TextPlaceholder)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(page.description, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = onLike,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (page.isLiked) FacebookBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.background)
                        .size(40.dp)
                ) {
                    val tint = if (page.isLiked) FacebookBlue else MaterialTheme.colorScheme.onSurface
                    Icon(Icons.Default.ThumbUp, contentDescription = "Like", tint = tint, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun CreateCommunityDialog(
    tabType: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var coverUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { if (name.isNotEmpty()) onConfirm(name, desc, category, coverUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue)
            ) {
                Text("Launch", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Launch New $tabType", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("$tabType Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("community_name_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Industry/Category") },
                    placeholder = { Text("e.g. Tech, Automotive, Services") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = coverUrl,
                    onValueChange = { coverUrl = it },
                    label = { Text("Cover Image URL (Optional)") },
                    placeholder = { Text("e.g. https://picsum.photos/id/1081/600/300") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    )
}
