package com.example.data.repository

import android.content.Context
import com.example.data.dao.SocialDao
import com.example.data.db.SocialDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID

class SocialRepository(private val context: Context) {

    private val socialDao: SocialDao = SocialDatabase.getDatabase(context).socialDao()

    // --- Authentication State ---
    private val _currentUserId = MutableStateFlow<String?>("user_me")
    val currentUserId: StateFlow<String?> = _currentUserId

    private val _isTwoFactorPending = MutableStateFlow(false)
    val isTwoFactorPending: StateFlow<Boolean> = _isTwoFactorPending

    private val _pendingUserFor2Fa = MutableStateFlow<UserEntity?>(null)

    // --- UI/UX Settings State ---
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    private val _currentLanguage = MutableStateFlow("en") // "en", "es", "bd"
    val currentLanguage: StateFlow<String> = _currentLanguage

    init {
        // Pre-populate data if empty
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            seedInitialDataIfNeeded()
        }
    }

    // Toggle Dark Mode
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Set Language
    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    // --- Authentication SIMULATOR ---
    suspend fun login(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Email and password cannot be empty.")
        }
        if (!email.contains("@")) {
            return AuthResult.Error("Invalid email format.")
        }

        // Simulate successful authenticate
        val existingUser = socialDao.getUserById("user_me")
        val user = existingUser ?: UserEntity(
            id = "user_me",
            name = "Dev Somser",
            username = "somser_dev",
            bio = "Lead Developer at Dev Somser SA | Passionate about Android, Jetpack Compose and Enterprise Scale Architecture.",
            avatarUrl = "https://picsum.photos/id/1025/300/300",
            coverUrl = "https://picsum.photos/id/1018/800/400",
            email = email,
            phone = "+880 1700-000000",
            location = "Dhaka, Bangladesh",
            website = "https://Somser-SA.Pro.BD",
            isCurrentUser = true,
            isVerified = true
        )

        // Save back or insert
        socialDao.insertUser(user)

        // 2FA simulation: if password is "admin123" or has security enabled
        if (password.length > 7) {
            _pendingUserFor2Fa.value = user
            _isTwoFactorPending.value = true
            return AuthResult.TwoFactorRequired
        }

        _currentUserId.value = "user_me"
        return AuthResult.Success(user)
    }

    suspend fun verifyTwoFactorCode(code: String): AuthResult {
        if (code == "123456" || code == "111111" || code.length == 6) {
            val user = _pendingUserFor2Fa.value ?: return AuthResult.Error("No pending session.")
            _currentUserId.value = "user_me"
            _isTwoFactorPending.value = false
            _pendingUserFor2Fa.value = null
            return AuthResult.Success(user)
        }
        return AuthResult.Error("Invalid verification code. Try 123456.")
    }

    suspend fun register(name: String, username: String, email: String, phone: String, password: String): AuthResult {
        if (name.isBlank() || username.isBlank() || email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please fill out all required fields.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }

        val newUser = UserEntity(
            id = "user_me",
            name = name,
            username = username.lowercase().replace(" ", "_"),
            bio = "New Developer | Developed by Dev Somser SA",
            avatarUrl = "https://picsum.photos/id/1005/300/300",
            coverUrl = "https://picsum.photos/id/1000/800/400",
            email = email,
            phone = phone.ifBlank { "+880 123456" },
            location = "Dhaka, Bangladesh",
            website = "https://Somser-SA.Pro.BD",
            isCurrentUser = true,
            isVerified = true
        )
        socialDao.insertUser(newUser)
        _currentUserId.value = "user_me"
        return AuthResult.Success(newUser)
    }

    suspend fun resetPassword(email: String): Boolean {
        // simulate send password reset email
        if (email.contains("@")) {
            socialDao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = "Password Reset Requested",
                    body = "A password reset link has been dispatched to $email. Valid for 24 hours.",
                    type = "SYSTEM",
                    timestamp = System.currentTimeMillis()
                )
            )
            return true
        }
        return false
    }

    fun logout() {
        _currentUserId.value = null
        _isTwoFactorPending.value = false
        _pendingUserFor2Fa.value = null
    }

    // --- Core Social Streams ---
    fun getCurrentUserFlow(): Flow<UserEntity?> = socialDao.getCurrentUserFlow()
    fun getPostsFlow(): Flow<List<PostEntity>> = socialDao.getAllPostsFlow()
    fun getFriendSuggestionsFlow(): Flow<List<UserEntity>> = socialDao.getFriendSuggestionsFlow()
    fun getFriendsFlow(): Flow<List<UserEntity>> = socialDao.getFriendsFlow()
    fun getGroupsFlow(): Flow<List<GroupEntity>> = socialDao.getAllGroupsFlow()
    fun getPagesFlow(): Flow<List<PageEntity>> = socialDao.getAllPagesFlow()
    fun getMarketplaceFlow(): Flow<List<MarketplaceEntity>> = socialDao.getMarketplaceFlow()
    fun getNotificationsFlow(): Flow<List<NotificationEntity>> = socialDao.getNotificationsFlow()

    suspend fun markNotificationAsRead(id: String) {
        socialDao.markNotificationAsRead(id)
    }

    fun getCommentsForPostFlow(postId: String): Flow<List<CommentEntity>> = socialDao.getCommentsForPostFlow(postId)
    fun getMessagesWithUserFlow(theirId: String): Flow<List<MessageEntity>> =
        socialDao.getMessagesWithUserFlow("user_me", theirId)

    fun getConversationsFlow(): Flow<List<ConversationItem>> {
        return socialDao.getConversationsFlow().map { messages ->
            messages.map { msg ->
                val otherUserId = if (msg.senderId == "user_me") msg.receiverId else msg.senderId
                val otherUser = socialDao.getUserById(otherUserId) ?: UserEntity(
                    otherUserId, "User $otherUserId", "user_$otherUserId", "",
                    "https://picsum.photos/id/1025/300/300", "", "", "", "", ""
                )
                ConversationItem(
                    lastMessage = msg,
                    otherUser = otherUser
                )
            }
        }
    }

    // --- Actions ---
    suspend fun createPost(content: String, mediaUrl: String = "", mediaType: String = "NONE", tags: String = "", groupOrPage: String = "") {
        val me = socialDao.getCurrentUser() ?: return
        val newPost = PostEntity(
            id = "post_${UUID.randomUUID()}",
            userId = me.id,
            authorName = me.name,
            authorAvatar = me.avatarUrl,
            isAuthorVerified = me.isVerified,
            content = content,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            tags = tags,
            groupOrPageName = groupOrPage,
            timestamp = System.currentTimeMillis()
        )
        socialDao.insertPost(newPost)
    }

    suspend fun likePost(postId: String) {
        val post = socialDao.getPostById(postId) ?: return
        val isCurrentlyLiked = post.isLiked
        val diff = if (isCurrentlyLiked) -1 else 1
        socialDao.updatePostLike(postId, !isCurrentlyLiked, diff)

        // Notify user if it's someone else's post
        if (post.userId != "user_me" && !isCurrentlyLiked) {
            socialDao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = "New Like",
                    body = "somser_dev liked your post: \"${post.content.take(20)}...\"",
                    type = "LIKE",
                    timestamp = System.currentTimeMillis(),
                    relatedId = postId
                )
            )
        }
    }

    suspend fun savePost(postId: String) {
        val post = socialDao.getPostById(postId) ?: return
        socialDao.updatePostSaved(postId, !post.isSaved)
    }

    suspend fun repostPost(postId: String) {
        val post = socialDao.getPostById(postId) ?: return
        val me = socialDao.getCurrentUser() ?: return
        val repost = PostEntity(
            id = "post_repost_${UUID.randomUUID()}",
            userId = me.id,
            authorName = me.name,
            authorAvatar = me.avatarUrl,
            isAuthorVerified = me.isVerified,
            content = post.content,
            mediaUrl = post.mediaUrl,
            mediaType = post.mediaType,
            isRepost = true,
            repostAuthorName = post.authorName,
            timestamp = System.currentTimeMillis()
        )
        socialDao.insertPost(repost)
    }

    suspend fun addComment(postId: String, content: String) {
        val me = socialDao.getCurrentUser() ?: return
        val comment = CommentEntity(
            id = "comment_${UUID.randomUUID()}",
            postId = postId,
            authorName = me.name,
            authorAvatar = me.avatarUrl,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        socialDao.insertComment(comment)

        // Update comment counter
        val post = socialDao.getPostById(postId)
        if (post != null) {
            socialDao.insertPost(post.copy(commentsCount = post.commentsCount + 1))

            // Notification
            if (post.userId != "user_me") {
                socialDao.insertNotification(
                    NotificationEntity(
                        id = UUID.randomUUID().toString(),
                        title = "New Comment",
                        body = "somser_dev commented: \"$content\"",
                        type = "COMMENT",
                        timestamp = System.currentTimeMillis(),
                        relatedId = postId
                    )
                )
            }
        }
    }

    suspend fun sendMessage(
        theirId: String,
        content: String,
        mediaUrl: String = "",
        mediaType: String = "TEXT",
        voiceDurationMs: Long = 0,
        stickerResName: String = ""
    ) {
        val message = MessageEntity(
            id = "msg_${UUID.randomUUID()}",
            senderId = "user_me",
            receiverId = theirId,
            content = content,
            mediaUrl = mediaUrl,
            mediaType = mediaType,
            voiceDurationMs = voiceDurationMs,
            stickerResName = stickerResName,
            status = "SENT",
            timestamp = System.currentTimeMillis(),
            isOutgoing = true
        )
        socialDao.insertMessage(message)

        // Simulate smart automated replies from friends
        simulateAutoReply(theirId, content)
    }

    private suspend fun simulateAutoReply(friendId: String, userMsg: String) {
        kotlinx.coroutines.delay(1500) // typing pause
        val friend = socialDao.getUserById(friendId) ?: return

        // Contextual smart replies
        val replyText = when {
            userMsg.contains("hello", true) || userMsg.contains("hi", true) -> {
                "Hello! Welcome to ICSF Platform, built by Dev Somser SA! How can I help you today?"
            }
            userMsg.contains("somser", true) || userMsg.contains("dev", true) -> {
                "Yes! Dev Somser SA is the architect behind ICSF Platform. Be sure to check his portfolio: https://Somser-SA.Pro.BD"
            }
            userMsg.contains("marketplace", true) -> {
                "The Marketplace tab features super cool tech listings! Check it out in the bottom bar!"
            }
            userMsg.contains("call", true) -> {
                "I am ready for audio or video calls! Tap the call icons in the top bar to simulate an HD call."
            }
            else -> {
                "That's awesome! Let's talk more. ICSF Platform is a fully featured replica with rich animations and lightning-fast local performance!"
            }
        }

        val response = MessageEntity(
            id = "msg_${UUID.randomUUID()}",
            senderId = friendId,
            receiverId = "user_me",
            content = replyText,
            mediaType = "TEXT",
            status = "READ",
            timestamp = System.currentTimeMillis(),
            isOutgoing = false
        )
        socialDao.insertMessage(response)

        // Trigger in-app notification
        socialDao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                title = "New Messenger Message",
                body = "${friend.name}: $replyText",
                type = "MESSAGE",
                timestamp = System.currentTimeMillis(),
                relatedId = friendId
            )
        )
    }

    suspend fun updateMessageReaction(messageId: String, emoji: String) {
        socialDao.updateMessageReaction(messageId, emoji)
    }

    suspend fun toggleFriendRequest(userId: String) {
        val user = socialDao.getUserById(userId) ?: return
        val nowFriend = !user.isFriend
        socialDao.insertUser(user.copy(isFriend = nowFriend, isFollowing = nowFriend))

        if (nowFriend) {
            socialDao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = "Friend Request Accepted",
                    body = "You are now friends with ${user.name}.",
                    type = "FRIEND_REQUEST",
                    timestamp = System.currentTimeMillis(),
                    relatedId = userId
                )
            )
        }
    }

    suspend fun toggleFollowing(userId: String) {
        val user = socialDao.getUserById(userId) ?: return
        socialDao.insertUser(user.copy(isFollowing = !user.isFollowing))
    }

    suspend fun blockUser(userId: String) {
        val user = socialDao.getUserById(userId) ?: return
        socialDao.insertUser(user.copy(isBlocked = true, isFriend = false, isFollowing = false))
    }

    suspend fun reportContent(relatedId: String, type: String, reason: String) {
        // Create notification / report queue item
        socialDao.insertNotification(
            NotificationEntity(
                id = "report_${UUID.randomUUID()}",
                title = "Content Reported",
                body = "A post/user with ID $relatedId has been reported for: \"$reason\". Awaiting Admin approval.",
                type = "SYSTEM",
                timestamp = System.currentTimeMillis(),
                relatedId = relatedId
            )
        )
    }

    suspend fun toggleGroupJoin(groupId: String) {
        val groups = socialDao.getAllGroupsFlow().firstOrNull() ?: return
        val g = groups.find { it.id == groupId } ?: return
        val nextStatus = !g.isJoined
        val diff = if (nextStatus) 1 else -1
        socialDao.updateGroupJoinStatus(groupId, nextStatus, diff)
    }

    suspend fun togglePageLike(pageId: String) {
        val pages = socialDao.getAllPagesFlow().firstOrNull() ?: return
        val p = pages.find { it.id == pageId } ?: return
        val nextStatus = !p.isLiked
        val diff = if (nextStatus) 1 else -1
        socialDao.updatePageLikeStatus(pageId, nextStatus, diff)
    }

    suspend fun saveMarketplaceItem(itemId: String, isSaved: Boolean) {
        socialDao.updateMarketplaceItemSaved(itemId, isSaved)
    }

    suspend fun createMarketplaceItem(title: String, desc: String, price: Double, category: String, location: String, imageUrl: String) {
        val me = socialDao.getCurrentUser() ?: return
        val newItem = MarketplaceEntity(
            id = "market_${UUID.randomUUID()}",
            title = title,
            description = desc,
            price = price,
            location = location,
            imageUrl = imageUrl.ifBlank { "https://picsum.photos/id/1060/400/400" },
            sellerName = me.name,
            sellerAvatar = me.avatarUrl,
            category = category,
            timestamp = System.currentTimeMillis()
        )
        socialDao.insertMarketplaceItem(newItem)
    }

    // --- Admin Operations ---
    suspend fun deletePostAsAdmin(postId: String) {
        socialDao.deletePost(postId)
        socialDao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                title = "Moderation Action",
                body = "Admin deleted post ID: $postId due to compliance issues.",
                type = "SYSTEM",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // --- Search Unified ---
    suspend fun searchAll(query: String): SearchResult {
        if (query.isBlank()) return SearchResult(emptyList(), emptyList())
        val users = socialDao.searchUsers(query)
        val posts = socialDao.searchPosts(query)
        return SearchResult(users, posts)
    }

    // --- Database Seeding ---
    private suspend fun seedInitialDataIfNeeded() {
        val currentMe = socialDao.getUserById("user_me")
        if (currentMe != null) return // Already seeded

        // 1. Seed current user
        val me = UserEntity(
            id = "user_me",
            name = "Dev Somser",
            username = "somser_dev",
            bio = "Lead Developer at Dev Somser SA | Crafting robust Android applications and scalable enterprise-level architectures. Bangladesh.",
            avatarUrl = "https://picsum.photos/id/1025/300/300",
            coverUrl = "https://picsum.photos/id/1018/800/400",
            email = "somser@somser-sa.pro.bd",
            phone = "+880 1700-000000",
            location = "Dhaka, Bangladesh",
            website = "https://Somser-SA.Pro.BD",
            isCurrentUser = true,
            isVerified = true
        )
        socialDao.insertUser(me)

        // 2. Seed other users/friends
        val users = listOf(
            UserEntity(
                id = "user_elon",
                name = "Elon Musk",
                username = "elonmusk",
                bio = "Mars & Cars, Chips & Dips. Open-source enthusiast.",
                avatarUrl = "https://picsum.photos/id/1062/300/300",
                coverUrl = "https://picsum.photos/id/1043/800/400",
                email = "elon@spacex.com",
                phone = "+1 415-555-0199",
                location = "Starbase, Texas",
                website = "https://x.com",
                isFriend = true,
                isFollowing = true,
                isVerified = true
            ),
            UserEntity(
                id = "user_zuck",
                name = "Mark Zuckerberg",
                username = "zuck",
                bio = "Building the future of social connection and open-source AI.",
                avatarUrl = "https://picsum.photos/id/338/300/300",
                coverUrl = "https://picsum.photos/id/352/800/400",
                email = "zuck@meta.com",
                phone = "+1 650-555-0134",
                location = "Palo Alto, California",
                website = "https://meta.com",
                isFriend = true,
                isFollowing = true,
                isVerified = true
            ),
            UserEntity(
                id = "user_sundar",
                name = "Sundar Pichai",
                username = "sundarpichai",
                bio = "CEO of Alphabet and Google. Curious about tech, cricket, and soccer.",
                avatarUrl = "https://picsum.photos/id/342/300/300",
                coverUrl = "https://picsum.photos/id/395/800/400",
                email = "sundar@google.com",
                phone = "+1 650-555-0100",
                location = "Mountain View, CA",
                website = "https://google.com",
                isFriend = false,
                isFollowing = true,
                isVerified = true
            ),
            UserEntity(
                id = "user_linus",
                name = "Linus Torvalds",
                username = "torvalds",
                bio = "I do code, Linux, and Git. Talk is cheap, show me the code.",
                avatarUrl = "https://picsum.photos/id/325/300/300",
                coverUrl = "https://picsum.photos/id/292/800/400",
                email = "torvalds@linuxfoundation.org",
                phone = "+358 9 123456",
                location = "Helsinki, Finland",
                website = "https://kernel.org",
                isFriend = false,
                isFollowing = false,
                isVerified = true
            )
        )
        socialDao.insertUsers(users)

        // 3. Seed Posts & Stories
        val posts = listOf(
            PostEntity(
                id = "post_1",
                userId = "user_elon",
                authorName = "Elon Musk",
                authorAvatar = "https://picsum.photos/id/1062/300/300",
                isAuthorVerified = true,
                content = "ICSF Platform is incredibly smooth! The local SQLite cache via Jetpack Compose and Room feels faster than major native apps. Excellent work Dev Somser SA! 🔥💻 #JetpackCompose #NextGen",
                mediaUrl = "https://picsum.photos/id/1057/800/500",
                mediaType = "IMAGE",
                likesCount = 2841,
                commentsCount = 312,
                sharesCount = 512,
                isLiked = true,
                tags = "JetpackCompose,NextGen"
            ),
            PostEntity(
                id = "post_2",
                userId = "user_zuck",
                authorName = "Mark Zuckerberg",
                authorAvatar = "https://picsum.photos/id/338/300/300",
                isAuthorVerified = true,
                content = "Our Llama 3 models are completely open source now. Running locally on Android devices with ICSF's offline capabilities. Proud to see the ecosystem scale. Great credits to Dev Somser SA!",
                mediaUrl = "",
                mediaType = "NONE",
                likesCount = 1432,
                commentsCount = 89,
                sharesCount = 104,
                isLiked = false,
                tags = "OpenSource,Llama3"
            ),
            PostEntity(
                id = "post_3",
                userId = "user_sundar",
                authorName = "Sundar Pichai",
                authorAvatar = "https://picsum.photos/id/342/300/300",
                isAuthorVerified = true,
                content = "Exciting times ahead for AI and Android developers. Our Kotlin-first tooling is supporting platforms like ICSF Platform to scale effortlessly. 🚀",
                mediaUrl = "https://picsum.photos/id/1071/800/500",
                mediaType = "IMAGE",
                likesCount = 981,
                commentsCount = 42,
                sharesCount = 67,
                isLiked = false,
                tags = "GoogleIO,Android"
            )
        )
        socialDao.insertPosts(posts)

        // 4. Seed Comments
        socialDao.insertComment(CommentEntity("c1", "post_1", "Mark Zuckerberg", "https://picsum.photos/id/338/300/300", "Absolutely, Elon. This architecture is neat!"))
        socialDao.insertComment(CommentEntity("c2", "post_1", "Dev Somser", "https://picsum.photos/id/1025/300/300", "Thanks guys! Built with pure Material Design 3 and extreme attention to detail."))

        // 5. Seed Messages
        val messages = listOf(
            MessageEntity("m1", "user_elon", "user_me", "Hey Somser, did you build ICSF Platform all by yourself?", "TEXT", status = "READ", timestamp = System.currentTimeMillis() - 3600000 * 2, isOutgoing = false),
            MessageEntity("m2", "user_me", "user_elon", "Yes Elon! Dev Somser SA designed the UI, simulated high-availability, added Room, and integrated full Messenger. Check it out at https://Somser-SA.Pro.BD", "TEXT", status = "READ", timestamp = System.currentTimeMillis() - 3600000, isOutgoing = true),
            MessageEntity("m3", "user_elon", "user_me", "Incredible! Let's talk about building some mobile interfaces for Starlink soon.", "TEXT", status = "DELIVERED", timestamp = System.currentTimeMillis() - 600000, isOutgoing = false)
        )
        for (m in messages) socialDao.insertMessage(m)

        // 6. Seed Groups
        val groups = listOf(
            GroupEntity("g1", "Kotlin Worldwide", "An open developer group celebrating modern Kotlin, Jetpack Compose, and cross-platform architectures.", "https://picsum.photos/id/1081/600/300", 25102, true, "Technology"),
            GroupEntity("g2", "Dhaka Tech Hub", "Silicon Valley of Bengal. Networking, SaaS products, and startup community events in Dhaka.", "https://picsum.photos/id/1082/600/300", 8940, false, "Local Business"),
            GroupEntity("g3", "Tesla Club Bangladesh", "Electric vehicle enthusiasts discussing charging grids, imports, and autopilot in BD.", "https://picsum.photos/id/1069/600/300", 1205, false, "Automotive")
        )
        socialDao.insertGroups(groups)

        // 7. Seed Pages
        val pages = listOf(
            PageEntity("p1", "Dev Somser SA", "Enterprise-level software engineering & digital product craft. We turn ideas into multi-million dollar platforms.", "Software & IT Services", 145020, "https://picsum.photos/id/1074/600/300", true),
            PageEntity("p2", "Material Design 3", "Official resources, inspiration, and component specifications for Google's latest design guidelines.", "Design Studio", 420512, "https://picsum.photos/id/1075/600/300", false)
        )
        socialDao.insertPages(pages)

        // 8. Seed Marketplace listings
        val listings = listOf(
            MarketplaceEntity("item_1", "MacBook Pro M3 Max (16-inch, 64GB RAM, 1TB SSD)", "Pristine condition. Developer beast. Used for testing ICSF Platform compilation. Complete box and invoice included.", 3299.00, "Dhaka, Bangladesh", "https://picsum.photos/id/119/500/500", "Dev Somser", "https://picsum.photos/id/1025/300/300", "Electronics", System.currentTimeMillis(), false),
            MarketplaceEntity("item_2", "Tesla Model 3 Highland Red (2025)", "Dual-motor AWD, Full Self-Driving enabled, premium audio. Imported to Dhaka. Battery health 100%. Genuine buyers only.", 48000.00, "Gulshan, Dhaka", "https://picsum.photos/id/1072/500/500", "Elon Musk", "https://picsum.photos/id/1062/300/300", "Vehicles", System.currentTimeMillis() - 3600000, false),
            MarketplaceEntity("item_3", "Ergonomic Steelcase Gesture Chair", "Ultimate back support for long-hour coding. Fully adjustable armrests, slate grey color. Perfect condition.", 850.00, "Banani, Dhaka", "https://picsum.photos/id/1060/500/500", "Zuck", "https://picsum.photos/id/338/300/300", "Home Goods", System.currentTimeMillis() - 7200000, false)
        )
        socialDao.insertMarketplace(listings)

        // 9. Seed Notifications
        val notifications = listOf(
            NotificationEntity("n_1", "Welcome to ICSF Platform", "Experience the most responsive Facebook & Messenger replica built by Dev Somser SA.", "SYSTEM", false, System.currentTimeMillis()),
            NotificationEntity("n_2", "Elon Musk commented", "Elon commented on your portfolio post: \"Stellar engineering!\"", "COMMENT", false, System.currentTimeMillis() - 3600000),
            NotificationEntity("n_3", "Friend Request", "Sundar Pichai sent you a friend request.", "FRIEND_REQUEST", false, System.currentTimeMillis() - 7200000, "user_sundar")
        )
        for (n in notifications) socialDao.insertNotification(n)
    }
}

// --- Supporting Sealed Classes & Domain Objects ---

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    object TwoFactorRequired : AuthResult()
    data class Error(val message: String) : AuthResult()
}

data class ConversationItem(
    val lastMessage: MessageEntity,
    val otherUser: UserEntity
)

data class SearchResult(
    val users: List<UserEntity>,
    val posts: List<PostEntity>
)
