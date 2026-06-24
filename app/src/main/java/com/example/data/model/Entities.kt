package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val coverUrl: String,
    val email: String,
    val phone: String,
    val location: String,
    val website: String,
    val isFriend: Boolean = false,
    val isFollowing: Boolean = false,
    val isBlocked: Boolean = false,
    val isVerified: Boolean = false,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val authorName: String,
    val authorAvatar: String,
    val isAuthorVerified: Boolean = false,
    val content: String,
    val mediaUrl: String = "",
    val mediaType: String = "NONE", // "NONE", "IMAGE", "VIDEO"
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isRepost: Boolean = false,
    val repostAuthorName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val location: String = "",
    val groupOrPageName: String = "", // empty means standard feed post
    val tags: String = "" // comma separated hashtags
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT", // "TEXT", "IMAGE", "VOICE", "STICKER"
    val voiceDurationMs: Long = 0,
    val stickerResName: String = "",
    val reaction: String = "", // empty or reaction emoji like ❤️, 👍, 😂
    val status: String = "SENT", // "SENT", "DELIVERED", "READ"
    val timestamp: Long = System.currentTimeMillis(),
    val isOutgoing: Boolean = true
)

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val coverUrl: String,
    val membersCount: Int = 0,
    val isJoined: Boolean = false,
    val category: String = ""
)

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val likesCount: Int = 0,
    val coverUrl: String,
    val isLiked: Boolean = false
)

@Entity(tableName = "marketplace")
data class MarketplaceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val location: String,
    val imageUrl: String,
    val sellerName: String,
    val sellerAvatar: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val type: String, // "FRIEND_REQUEST", "LIKE", "COMMENT", "MESSAGE", "SYSTEM"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val relatedId: String = "" // ID of post, user, or message related to it
)
