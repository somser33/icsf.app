package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CommentEntity
import com.example.data.model.PostEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.SocialViewModel

@Composable
fun FeedScreen(viewModel: SocialViewModel) {
    val posts by viewModel.posts.collectAsState()
    val currentMe by viewModel.currentMe.collectAsState()
    val friendSuggestions by viewModel.friendSuggestions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    var showCreatePostDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Header
        FeedSearchHeader(
            query = searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            placeholder = viewModel.translate("search")
        )

        if (searchQuery.isNotEmpty()) {
            // Search Results Mode
            SearchResultsView(
                searchResults = searchResults,
                viewModel = viewModel
            )
        } else {
            // Standard News Feed Mode
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Stories Row
                item {
                    StoriesRow(
                        currentMe = currentMe,
                        viewModel = viewModel
                    )
                }

                // Composer Box
                item {
                    ComposerBox(
                        currentMe = currentMe,
                        viewModel = viewModel,
                        onClick = { showCreatePostDialog = true }
                    )
                }

                // Friend Suggestions (Middle Feed)
                item {
                    FriendSuggestionsRow(
                        suggestions = friendSuggestions.take(5),
                        onAddFriend = { viewModel.acceptFriendRequest(it.id) },
                        onViewProfile = { viewModel.openProfile(it) }
                    )
                }

                // Trending hashtags list
                item {
                    TrendingBar(onHashtagClick = { viewModel.updateSearchQuery(it) })
                }

                // Feed Posts
                items(posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        currentMe = currentMe,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    if (showCreatePostDialog) {
        CreatePostDialog(
            currentMe = currentMe,
            viewModel = viewModel,
            onDismiss = { showCreatePostDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedSearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ICSF",
                color = FacebookBlue,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(end = 12.dp)
            )

            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(placeholder, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextPlaceholder) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextPlaceholder)
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("feed_search_input")
            )
        }
    }
}

@Composable
fun StoriesRow(
    currentMe: UserEntity?,
    viewModel: SocialViewModel
) {
    val friendsList by viewModel.friends.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 12.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // My Story Builder
            item {
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { /* Simulate Create Story */ }
                ) {
                    AsyncImage(
                        model = currentMe?.avatarUrl ?: "https://picsum.photos/id/1025/300/300",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.65f)
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .align(Alignment.BottomCenter)
                            .offset(y = (-18).dp)
                            .clip(CircleShape)
                            .background(FacebookBlue)
                            .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = "Create Story",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    )
                }
            }

            // Friend Stories
            items(friendsList, key = { it.id }) { friend ->
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.openProfile(friend) }
                ) {
                    // Story cover photo background
                    AsyncImage(
                        model = friend.coverUrl.ifEmpty { "https://picsum.photos/id/1018/800/400" },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Dim gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.7f)),
                                    startY = 0f
                                )
                            )
                    )
                    // Friend avatar with active border
                    AsyncImage(
                        model = friend.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, StoryBorder, CircleShape)
                            .align(Alignment.TopStart)
                    )
                    // Friend Name
                    Text(
                        text = friend.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ComposerBox(
    currentMe: UserEntity?,
    viewModel: SocialViewModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = currentMe?.avatarUrl ?: "https://picsum.photos/id/1025/300/300",
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { currentMe?.let { viewModel.openProfile(it) } }
                )

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { onClick() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = viewModel.translate("what_on_mind"),
                        color = TextPlaceholder,
                        fontSize = 14.sp
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Photo", tint = GreenOnline)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Photo", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = "Video", tint = RedDot)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live Video", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Icon(Icons.Default.Label, contentDescription = "Tag", tint = FacebookBlue)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tag/Hashtag", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun FriendSuggestionsRow(
    suggestions: List<UserEntity>,
    onAddFriend: (UserEntity) -> Unit,
    onViewProfile: (UserEntity) -> Unit
) {
    if (suggestions.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "People You May Know",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(suggestions, key = { it.id }) { user ->
                Card(
                    modifier = Modifier
                        .width(150.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clickable { onViewProfile(user) }
                        )

                        Text(
                            text = user.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
                        )

                        Button(
                            onClick = { onAddFriend(user) },
                            colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Add Friend", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrendingBar(onHashtagClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = RedDot, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Trending Topics", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val trends = listOf("#JetpackCompose", "#DevSomserSA", "#KotlinScalability", "#MetaLlama3")
            trends.forEach { tag ->
                SuggestionChip(
                    onClick = { onHashtagClick(tag.replace("#", "")) },
                    label = { Text(tag, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }
    }
}

@Composable
fun PostCard(
    post: PostEntity,
    currentMe: UserEntity?,
    viewModel: SocialViewModel
) {
    var expandedComments by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }
    val commentsList: List<CommentEntity> by viewModel.getCommentsForPostFlow(post.id).collectAsState(initial = emptyList())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("post_card_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Post Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = post.authorAvatar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            viewModel.openProfile(
                                UserEntity(
                                    post.userId, post.authorName, "user", "",
                                    post.authorAvatar, "", "", "", "", ""
                                )
                            )
                        }
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.authorName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        if (post.isAuthorVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = VerifiedBadge,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (post.groupOrPageName.isNotEmpty()) {
                            Text(
                                "posted in ${post.groupOrPageName} • ",
                                fontSize = 11.sp,
                                color = TextPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("Just now", fontSize = 11.sp, color = TextPlaceholder)
                    }
                }

                // Header Dropdown (options)
                Box {
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "More")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (post.isSaved) "Unsave Post" else "Save Post") },
                            onClick = {
                                viewModel.savePost(post.id)
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Report Post") },
                            onClick = {
                                viewModel.reportPost(post.id, "Violation of terms")
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) }
                        )
                        if (currentMe?.isCurrentUser == true) { // Simulating Admin rights or owner deletion
                            DropdownMenuItem(
                                text = { Text("Delete Post (Admin)") },
                                onClick = {
                                    viewModel.deletePostAsAdmin(post.id)
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RedDot) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Repost Header indicator
            if (post.isRepost) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = FacebookBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Reposted from ${post.repostAuthorName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FacebookBlue
                        )
                    }
                }
            }

            // Post Content Text
            Text(
                text = post.content,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 20.sp
            )

            // Hashtags
            if (post.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    post.tags.split(",").forEach { tag ->
                        Text(
                            text = "#$tag",
                            fontSize = 13.sp,
                            color = FacebookBlue,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { viewModel.updateSearchQuery(tag) }
                        )
                    }
                }
            }

            // Media Preview
            if (post.mediaUrl.isNotEmpty() && post.mediaType == "IMAGE") {
                Spacer(modifier = Modifier.height(12.dp))
                AsyncImage(
                    model = post.mediaUrl,
                    contentDescription = "Post Media",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Like / Comment / Share Counts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ThumbUp, contentDescription = null, tint = FacebookBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.likesCount} ${viewModel.translate("likes")}", fontSize = 12.sp, color = TextPlaceholder)
                }

                Row {
                    Text("${post.commentsCount} ${viewModel.translate("comments")} • ", fontSize = 12.sp, color = TextPlaceholder)
                    Text("${post.sharesCount} ${viewModel.translate("shares")}", fontSize = 12.sp, color = TextPlaceholder)
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButtonText(
                    icon = if (post.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                    text = "Like",
                    tint = if (post.isLiked) FacebookBlue else MaterialTheme.colorScheme.onSurface,
                    onClick = { viewModel.likePost(post.id) }
                )

                IconButtonText(
                    icon = Icons.Outlined.Comment,
                    text = "Comment",
                    onClick = { expandedComments = !expandedComments }
                )

                IconButtonText(
                    icon = Icons.Default.Repeat,
                    text = "Repost",
                    onClick = { viewModel.repostPost(post.id) }
                )

                IconButtonText(
                    icon = if (post.isSaved) Icons.Default.Bookmark else Icons.Outlined.Bookmark,
                    text = "Save",
                    tint = if (post.isSaved) FacebookBlue else MaterialTheme.colorScheme.onSurface,
                    onClick = { viewModel.savePost(post.id) }
                )
            }

            // Expanded Comment Feed
            AnimatedVisibility(visible = expandedComments) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(modifier = Modifier.padding(bottom = 12.dp))

                    // Comment input bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AsyncImage(
                            model = currentMe?.avatarUrl ?: "https://picsum.photos/id/1025/300/300",
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = { Text("Write a comment...", fontSize = 12.sp) },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (commentText.isNotEmpty()) {
                                            viewModel.addComment(post.id, commentText)
                                            commentText = ""
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = FacebookBlue)
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("comment_input_${post.id}")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // List of comments
                    commentsList.forEach { comment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = comment.authorAvatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .weight(1f, fill = false)
                            ) {
                                Text(comment.authorName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(comment.content, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IconButtonText(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint)
    }
}

@Composable
fun CreatePostDialog(
    currentMe: UserEntity?,
    viewModel: SocialViewModel,
    onDismiss: () -> Unit
) {
    var content by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (content.isNotEmpty()) {
                        viewModel.addPost(
                            content = content,
                            mediaUrl = mediaUrl,
                            mediaType = if (mediaUrl.isNotEmpty()) "IMAGE" else "NONE",
                            tags = tags
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue)
            ) {
                Text("Post", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = currentMe?.avatarUrl ?: "https://picsum.photos/id/1025/300/300",
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Create Post", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Sharing to Public Feed", fontSize = 11.sp, color = TextPlaceholder)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("What's on your mind?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("create_post_content_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("Optional Image URL") },
                    placeholder = { Text("e.g. https://picsum.photos/id/1057/800/500") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_post_media_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Hashtags (comma separated)") },
                    placeholder = { Text("e.g. Kotlin,Android") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    )
}

@Composable
fun SearchResultsView(
    searchResults: com.example.data.repository.SearchResult,
    viewModel: SocialViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (searchResults.users.isEmpty() && searchResults.posts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextPlaceholder, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No results found. Try search 'Elon', 'Mark', or 'Llama'.", fontSize = 13.sp, color = TextPlaceholder)
                }
            }
        }

        if (searchResults.users.isNotEmpty()) {
            item {
                Text("People & Creators", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FacebookBlue)
            }

            items(searchResults.users) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { viewModel.openProfile(user) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(user.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            if (user.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedBadge, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text("@${user.username}", fontSize = 12.sp, color = TextPlaceholder)
                        Text(user.bio, fontSize = 11.sp, color = TextPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    if (user.isFriend) {
                        Icon(Icons.Default.Check, contentDescription = "Friends", tint = GreenOnline)
                    } else {
                        Button(
                            onClick = { viewModel.acceptFriendRequest(user.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = FacebookBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("Add", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        if (searchResults.posts.isNotEmpty()) {
            item {
                Text("Related Posts", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FacebookBlue)
            }

            items(searchResults.posts) { post ->
                PostCard(post = post, currentMe = null, viewModel = viewModel)
            }
        }
    }
}
