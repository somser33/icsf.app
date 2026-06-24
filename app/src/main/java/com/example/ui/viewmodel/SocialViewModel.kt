package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SocialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SocialRepository(application)

    // --- Global Configuration Flows ---
    val isDarkMode: StateFlow<Boolean> = repository.isDarkMode
    val currentLanguage: StateFlow<String> = repository.currentLanguage

    // --- Authentication States ---
    val currentUserId: StateFlow<String?> = repository.currentUserId
    val isTwoFactorPending: StateFlow<Boolean> = repository.isTwoFactorPending
    val currentMe: StateFlow<UserEntity?> = repository.getCurrentUserFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading

    // --- Navigation / Routing States (State-Driven Navigation for robust previewing) ---
    private val _navigationState = MutableStateFlow<AppScreen>(AppScreen.Login)
    val navigationState: StateFlow<AppScreen> = _navigationState

    // Active screen targets for drilldown
    private val _activeChatUser = MutableStateFlow<UserEntity?>(null)
    val activeChatUser: StateFlow<UserEntity?> = _activeChatUser

    private val _activeProfileUser = MutableStateFlow<UserEntity?>(null)
    val activeProfileUser: StateFlow<UserEntity?> = _activeProfileUser

    // --- Primary Feeds (Room Flows) ---
    val posts: StateFlow<List<PostEntity>> = repository.getPostsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val friendSuggestions: StateFlow<List<UserEntity>> = repository.getFriendSuggestionsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val friends: StateFlow<List<UserEntity>> = repository.getFriendsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val conversations: StateFlow<List<ConversationItem>> = repository.getConversationsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val groups: StateFlow<List<GroupEntity>> = repository.getGroupsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val pages: StateFlow<List<PageEntity>> = repository.getPagesFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val marketplace: StateFlow<List<MarketplaceEntity>> = repository.getMarketplaceFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val notifications: StateFlow<List<NotificationEntity>> = repository.getNotificationsFlow().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // --- Search State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<SearchResult>(SearchResult(emptyList(), emptyList()))
    val searchResults: StateFlow<SearchResult> = _searchResults

    // --- Active Chat Stream ---
    val chatMessages: StateFlow<List<MessageEntity>> = _activeChatUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getMessagesWithUserFlow(user.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Profile Stream ---
    val profilePosts: StateFlow<List<PostEntity>> = _activeProfileUser
        .flatMapLatest { user ->
            val uid = user?.id ?: "user_me"
            repository.getPostsFlow().map { list -> list.filter { it.userId == uid } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Language Translation Helpers ---
    fun translate(key: String): String {
        val lang = currentLanguage.value
        return when (lang) {
            "es" -> when (key) {
                "feed" -> "Novedades"
                "messenger" -> "Messenger"
                "marketplace" -> "Tienda"
                "groups" -> "Grupos"
                "menu" -> "Menú"
                "what_on_mind" -> "¿Qué estás pensando?"
                "create_post" -> "Crear publicación"
                "likes" -> "Me gusta"
                "comments" -> "Comentarios"
                "shares" -> "Compartidos"
                "send" -> "Enviar"
                "search" -> "Buscar en ICSF"
                "save" -> "Guardar"
                "logout" -> "Cerrar sesión"
                "about_dev" -> "Sobre el desarrollador"
                "verified" -> "Verificado"
                else -> key
            }
            "bd" -> when (key) {
                "feed" -> "ফিড"
                "messenger" -> "মেসেঞ্জার"
                "marketplace" -> "মার্কেটপ্লেস"
                "groups" -> "গ্রুপ এবং পেজ"
                "menu" -> "মেনু"
                "what_on_mind" -> "আপনার মনে কি চলছে?"
                "create_post" -> "পোস্ট তৈরি করুন"
                "likes" -> "পছন্দ"
                "comments" -> "মন্তব্য"
                "shares" -> "শেয়ার"
                "send" -> "পাঠান"
                "search" -> "সার্চ করুন"
                "save" -> "সংরক্ষণ করুন"
                "logout" -> "লগআউট"
                "about_dev" -> "ডেভেলপার ক্রেডিট"
                "verified" -> "যাচাইকৃত"
                else -> key
            }
            else -> when (key) {
                "feed" -> "News Feed"
                "messenger" -> "Messenger"
                "marketplace" -> "Marketplace"
                "groups" -> "Groups"
                "menu" -> "Menu"
                "what_on_mind" -> "What's on your mind?"
                "create_post" -> "Create Post"
                "likes" -> "Likes"
                "comments" -> "Comments"
                "shares" -> "Shares"
                "send" -> "Send"
                "search" -> "Search ICSF Platform"
                "save" -> "Save"
                "logout" -> "Logout"
                "about_dev" -> "About Developer"
                "verified" -> "Verified"
                else -> key
            }
        }
    }

    // --- Authentication Operations ---
    fun login(email: String, pw: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            when (val res = repository.login(email, pw)) {
                is AuthResult.Success -> {
                    _navigationState.value = AppScreen.MainScaffold
                }
                is AuthResult.TwoFactorRequired -> {
                    _navigationState.value = AppScreen.TwoFactorAuth
                }
                is AuthResult.Error -> {
                    _authError.value = res.message
                }
            }
            _authLoading.value = false
        }
    }

    fun verify2Fa(code: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            when (val res = repository.verifyTwoFactorCode(code)) {
                is AuthResult.Success -> {
                    _navigationState.value = AppScreen.MainScaffold
                }
                is AuthResult.Error -> {
                    _authError.value = res.message
                }
                else -> {}
            }
            _authLoading.value = false
        }
    }

    fun register(name: String, username: String, email: String, phone: String, pw: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            when (val res = repository.register(name, username, email, phone, pw)) {
                is AuthResult.Success -> {
                    _navigationState.value = AppScreen.MainScaffold
                }
                is AuthResult.Error -> {
                    _authError.value = res.message
                }
                else -> {}
            }
            _authLoading.value = false
        }
    }

    fun triggerPasswordReset(email: String, onSent: () -> Unit) {
        viewModelScope.launch {
            val done = repository.resetPassword(email)
            if (done) onSent() else _authError.value = "Enter a valid email address."
        }
    }

    fun logout() {
        repository.logout()
        _navigationState.value = AppScreen.Login
    }

    fun navigateToRegister() {
        _navigationState.value = AppScreen.Register
    }

    fun navigateToLogin() {
        _navigationState.value = AppScreen.Login
    }

    fun navigateToForgotPassword() {
        _navigationState.value = AppScreen.ForgotPassword
    }

    // --- Post Operations ---
    fun addPost(content: String, mediaUrl: String, mediaType: String, tags: String, groupOrPageName: String = "") {
        viewModelScope.launch {
            repository.createPost(content, mediaUrl, mediaType, tags, groupOrPageName)
        }
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            repository.likePost(postId)
        }
    }

    fun savePost(postId: String) {
        viewModelScope.launch {
            repository.savePost(postId)
        }
    }

    fun repostPost(postId: String) {
        viewModelScope.launch {
            repository.repostPost(postId)
        }
    }

    fun addComment(postId: String, content: String) {
        viewModelScope.launch {
            repository.addComment(postId, content)
        }
    }

    fun getCommentsForPostFlow(postId: String): kotlinx.coroutines.flow.Flow<List<com.example.data.model.CommentEntity>> = repository.getCommentsForPostFlow(postId)

    // --- Message Actions ---
    fun openChat(user: UserEntity) {
        _activeChatUser.value = user
        _navigationState.value = AppScreen.ChatDetail
    }

    fun closeChat() {
        _activeChatUser.value = null
        _navigationState.value = AppScreen.MainScaffold
    }

    fun sendMessage(content: String, mediaUrl: String = "", mediaType: String = "TEXT", voiceDurationMs: Long = 0, stickerResName: String = "") {
        val active = _activeChatUser.value ?: return
        viewModelScope.launch {
            repository.sendMessage(active.id, content, mediaUrl, mediaType, voiceDurationMs, stickerResName)
        }
    }

    fun reactToMessage(messageId: String, reaction: String) {
        viewModelScope.launch {
            repository.updateMessageReaction(messageId, reaction)
        }
    }

    // --- Group & Page Actions ---
    fun toggleJoinGroup(groupId: String) {
        viewModelScope.launch {
            repository.toggleGroupJoin(groupId)
        }
    }

    fun toggleLikePage(pageId: String) {
        viewModelScope.launch {
            repository.togglePageLike(pageId)
        }
    }

    // --- Marketplace Actions ---
    fun publishMarketplaceItem(title: String, desc: String, price: Double, category: String, location: String, imageUrl: String) {
        viewModelScope.launch {
            repository.createMarketplaceItem(title, desc, price, category, location, imageUrl)
        }
    }

    fun toggleSaveMarketplace(itemId: String, isSaved: Boolean) {
        viewModelScope.launch {
            repository.saveMarketplaceItem(itemId, !isSaved)
        }
    }

    // --- Moderation & Compliance Actions ---
    fun reportPost(postId: String, reason: String) {
        viewModelScope.launch {
            repository.reportContent(postId, "POST", reason)
        }
    }

    fun deletePostAsAdmin(postId: String) {
        viewModelScope.launch {
            repository.deletePostAsAdmin(postId)
        }
    }

    fun blockUser(userId: String) {
        viewModelScope.launch {
            repository.blockUser(userId)
            if (_activeChatUser.value?.id == userId) {
                closeChat()
            }
            if (_activeProfileUser.value?.id == userId) {
                closeProfile()
            }
        }
    }

    // --- Profile Navigation ---
    fun openProfile(user: UserEntity) {
        _activeProfileUser.value = user
        _navigationState.value = AppScreen.UserProfile
    }

    fun closeProfile() {
        _activeProfileUser.value = null
        _navigationState.value = AppScreen.MainScaffold
    }

    // --- Search Actions ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            val results = repository.searchAll(query)
            _searchResults.value = results
        }
    }

    // --- Friend Request Handlers ---
    fun acceptFriendRequest(userId: String) {
        viewModelScope.launch {
            repository.toggleFriendRequest(userId)
        }
    }

    fun followUser(userId: String) {
        viewModelScope.launch {
            repository.toggleFollowing(userId)
        }
    }

    // --- Theme & Language settings ---
    fun toggleDarkMode() {
        repository.setDarkMode(!isDarkMode.value)
    }

    fun changeLanguage(lang: String) {
        repository.setLanguage(lang)
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }
}

// --- Navigation Destinations for State-Driven Router ---
sealed class AppScreen {
    object Login : AppScreen()
    object Register : AppScreen()
    object TwoFactorAuth : AppScreen()
    object ForgotPassword : AppScreen()
    object MainScaffold : AppScreen()
    object ChatDetail : AppScreen()
    object UserProfile : AppScreen()
}
