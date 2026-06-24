package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserByIdFlow(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUser(): UserEntity?

    @Query("SELECT * FROM users WHERE isCurrentUser = 0 AND isBlocked = 0")
    fun getFriendSuggestionsFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isFriend = 1 AND isBlocked = 0")
    fun getFriendsFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE name LIKE '%' || :query || '%' OR username LIKE '%' || :query || '%'")
    suspend fun searchUsers(query: String): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    // --- Posts ---
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPostsFlow(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE userId = :userId ORDER BY timestamp DESC")
    fun getPostsByUserIdFlow(userId: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :postId")
    suspend fun getPostById(postId: String): PostEntity?

    @Query("SELECT * FROM posts WHERE content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    suspend fun searchPosts(query: String): List<PostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("UPDATE posts SET isLiked = :isLiked, likesCount = likesCount + :diff WHERE id = :postId")
    suspend fun updatePostLike(postId: String, isLiked: Boolean, diff: Int)

    @Query("UPDATE posts SET isSaved = :isSaved WHERE id = :postId")
    suspend fun updatePostSaved(postId: String, isSaved: Boolean)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePost(postId: String)

    // --- Comments ---
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPostFlow(postId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    // --- Messenger ---
    @Query("""
        SELECT * FROM messages 
        WHERE (senderId = :myId AND receiverId = :theirId) OR (senderId = :theirId AND receiverId = :myId)
        ORDER BY timestamp ASC
    """)
    fun getMessagesWithUserFlow(myId: String, theirId: String): Flow<List<MessageEntity>>

    @Query("""
        SELECT * FROM messages 
        WHERE id IN (
            SELECT MAX(id) FROM messages 
            GROUP BY CASE WHEN senderId < receiverId THEN senderId || '_' || receiverId ELSE receiverId || '_' || senderId END
        )
        ORDER BY timestamp DESC
    """)
    fun getConversationsFlow(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :messageId")
    suspend fun updateMessageReaction(messageId: String, reaction: String)

    // --- Groups ---
    @Query("SELECT * FROM groups")
    fun getAllGroupsFlow(): Flow<List<GroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<GroupEntity>)

    @Query("UPDATE groups SET isJoined = :isJoined, membersCount = membersCount + :diff WHERE id = :groupId")
    suspend fun updateGroupJoinStatus(groupId: String, isJoined: Boolean, diff: Int)

    // --- Pages ---
    @Query("SELECT * FROM pages")
    fun getAllPagesFlow(): Flow<List<PageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(pages: List<PageEntity>)

    @Query("UPDATE pages SET isLiked = :isLiked, likesCount = likesCount + :diff WHERE id = :pageId")
    suspend fun updatePageLikeStatus(pageId: String, isLiked: Boolean, diff: Int)

    // --- Marketplace ---
    @Query("SELECT * FROM marketplace ORDER BY timestamp DESC")
    fun getMarketplaceFlow(): Flow<List<MarketplaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplace(listings: List<MarketplaceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceEntity)

    @Query("UPDATE marketplace SET isSaved = :isSaved WHERE id = :itemId")
    suspend fun updateMarketplaceItemSaved(itemId: String, isSaved: Boolean)

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotificationsFlow(): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)
}
