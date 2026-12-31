package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BroadcastAlert
import com.example.data.ChatChannel
import com.example.data.ChatMessage
import com.example.data.CommunityPost
import com.example.data.NotificationItem
import com.example.data.OldEraArchiveData
import com.example.data.OldEraRepository
import com.example.data.PlayerProfile
import com.example.data.PostComment
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.VaultCategory
import com.example.data.VaultItem
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class OldEraViewModel(
    private val repository: OldEraRepository,
    val currentUserId: String,
    val userEmail: String,
    displayName: String,
    val isBootstrappedAdmin: Boolean,
    pendingCallsign: String? = null,
    pendingEra: String? = null
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _selectedChannel = MutableStateFlow(ChatChannel.GLOBAL)
    val selectedChannel: StateFlow<ChatChannel> = _selectedChannel.asStateFlow()

    private val _selectedVaultCategory = MutableStateFlow<VaultCategory?>(null)
    val selectedVaultCategory: StateFlow<VaultCategory?> = _selectedVaultCategory.asStateFlow()

    private val _selectedEraFilter = MutableStateFlow<String?>(null)
    val selectedEraFilter: StateFlow<String?> = _selectedEraFilter.asStateFlow()

    private val _vaultSearchQuery = MutableStateFlow("")
    val vaultSearchQuery: StateFlow<String> = _vaultSearchQuery.asStateFlow()

    private val _playerSearchQuery = MutableStateFlow("")
    val playerSearchQuery: StateFlow<String> = _playerSearchQuery.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _localLikedVaultIds = MutableStateFlow<Set<String>>(emptySet())
    val localLikedVaultIds: StateFlow<Set<String>> = _localLikedVaultIds.asStateFlow()

    private val _dismissedBroadcastIds = MutableStateFlow<Set<String>>(emptySet())
    val dismissedBroadcastIds: StateFlow<Set<String>> = _dismissedBroadcastIds.asStateFlow()

    private val _activeCommentPostId = MutableStateFlow<String?>(null)

    private val _profileReady = MutableStateFlow(false)
    val profileReady: StateFlow<Boolean> = _profileReady.asStateFlow()

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(firestoreError ?: error, fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val myAccount: StateFlow<UiState<UserAccount?>> =
        repository.observeMyAccount(currentUserId).toUiState("Unable to load account.")

    val adminDocExists: StateFlow<Boolean> =
        repository.observeAdminStatus(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(false)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val isAdmin: StateFlow<Boolean> = combine(myAccount, adminDocExists) { acctState, docExists ->
        val roleAdmin = (acctState as? UiState.Success)?.data?.role == "admin"
        isBootstrappedAdmin || docExists || roleAdmin
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isBootstrappedAdmin)

    val playersState: StateFlow<UiState<List<PlayerProfile>>> =
        repository.observePlayers().toUiState("Unable to load players directory.")

    val myProfile: StateFlow<PlayerProfile> = playersState.map { state ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        list.firstOrNull { it.userId == currentUserId }
            ?: PlayerProfile(
                userId = currentUserId,
                callsign = pendingCallsign?.takeIf { it.isNotBlank() }
                    ?: displayName.ifBlank { "OG_Survivor" },
                eraYear = pendingEra ?: "2018",
                bio = "Old Era legend. Never forget the old era!"
            )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        PlayerProfile(userId = currentUserId, callsign = displayName.ifBlank { "OG_Survivor" }, eraYear = pendingEra ?: "2018")
    )

    val filteredPlayers: StateFlow<List<PlayerProfile>> = combine(playersState, _playerSearchQuery) { state, q ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        val query = q.trim().lowercase()
        if (query.isEmpty()) list
        else list.filter {
            it.callsignLower.contains(query) ||
                it.gameUid.contains(query) ||
                it.eraYear.contains(query) ||
                it.favMap.lowercase().contains(query) ||
                it.favWeapon.lowercase().contains(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Cloud vault items merged cleanly with bundled 2018-2022 starter archive
    val cloudVaultItemsState: StateFlow<UiState<List<VaultItem>>> =
        repository.observeVaultItems().toUiState("Unable to load vault archive.")

    val allVaultItems: StateFlow<List<VaultItem>> = cloudVaultItemsState.map { state ->
        val cloud = (state as? UiState.Success)?.data.orEmpty()
        val cloudIds = cloud.map { it.id }.toSet()
        cloud + OldEraArchiveData.classicItems.filter { it.id !in cloudIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OldEraArchiveData.classicItems)

    val filteredVaultItems: StateFlow<List<VaultItem>> = combine(
        allVaultItems,
        _selectedVaultCategory,
        _selectedEraFilter,
        _vaultSearchQuery
    ) { items, category, era, query ->
        val q = query.trim().lowercase()
        items.filter { item ->
            (category == null || item.category.equals(category.key, ignoreCase = true)) &&
                (era == null || item.eraYear.contains(era)) &&
                (q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.subtitle.lowercase().contains(q) ||
                    item.description.lowercase().contains(q) ||
                    item.eraYear.contains(q) ||
                    item.rarity.lowercase().contains(q))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OldEraArchiveData.classicItems)

    val postsState: StateFlow<UiState<List<CommunityPost>>> =
        repository.observePosts().toUiState("Unable to load community feed.")

    val activeCommentsState: StateFlow<UiState<List<PostComment>>> =
        _activeCommentPostId.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeComments(postId)
        }.toUiState("Unable to load comments.")

    val chatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _selectedChannel.flatMapLatest { channel ->
            repository.observeChatMessages(channel.key)
        }.toUiState("Unable to load squad chat.")

    val allChatForAdminState: StateFlow<UiState<List<ChatMessage>>> =
        isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList())
            else repository.observeAllChatMessages()
        }.toUiState("Unable to load chat log.")

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).toUiState("Unable to load notifications.")

    val broadcastsState: StateFlow<UiState<List<BroadcastAlert>>> =
        repository.observeBroadcasts().toUiState("Unable to load broadcasts.")

    val unreadAlertsCount: StateFlow<Int> = combine(
        notificationsState,
        broadcastsState,
        _dismissedBroadcastIds
    ) { notifState, broadcastState, dismissed ->
        val unreadNotifs = (notifState as? UiState.Success)?.data?.count { !it.read } ?: 0
        val unseenBroadcasts = (broadcastState as? UiState.Success)?.data?.count { it.id !in dismissed } ?: 0
        unreadNotifs + unseenBroadcasts
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(
                uid = currentUserId,
                email = userEmail,
                displayName = displayName,
                isBootstrappedAdmin = isBootstrappedAdmin,
                preferredCallsign = pendingCallsign,
                preferredEra = pendingEra
            )
            result.onFailure {
                _events.tryEmit(friendlyFirestoreMessage(it, "Profile setup will retry when online."))
            }
            _profileReady.value = true
        }
    }

    // --- FILTERS & SELECTIONS ---

    fun selectChannel(channel: ChatChannel) {
        _selectedChannel.value = channel
    }

    fun selectVaultCategory(category: VaultCategory?) {
        _selectedVaultCategory.value = category
    }

    fun selectEraFilter(era: String?) {
        _selectedEraFilter.value = if (_selectedEraFilter.value == era) null else era
    }

    fun updateVaultSearch(query: String) {
        _vaultSearchQuery.value = query
    }

    fun updatePlayerSearch(query: String) {
        _playerSearchQuery.value = query
    }

    fun openCommentsForPost(postId: String?) {
        _activeCommentPostId.value = postId
    }

    fun dismissBroadcast(broadcastId: String) {
        _dismissedBroadcastIds.value = _dismissedBroadcastIds.value + broadcastId
    }

    fun observeIsPostLiked(postId: String): Flow<Boolean> =
        repository.observePostLikedByMe(postId, currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(false)
            }

    // --- USER ACTIONS ---

    fun updateMyProfile(
        callsign: String,
        gameUid: String,
        eraYear: String,
        bio: String,
        favMap: String,
        favWeapon: String,
        favBundle: String,
        avatarKey: String,
        avatarUrl: String,
        headshotRate: Long,
        matchesPlayed: Long,
        booyahCount: Long,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateMyProfile(
                uid = currentUserId,
                callsign = callsign,
                gameUid = gameUid,
                eraYear = eraYear,
                bio = bio,
                favMap = favMap,
                favWeapon = favWeapon,
                favBundle = favBundle,
                avatarKey = avatarKey,
                avatarUrl = avatarUrl,
                headshotRate = headshotRate,
                matchesPlayed = matchesPlayed,
                booyahCount = booyahCount
            )
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("Legend profile updated!")
                onDone()
            }.onFailure {
                _events.tryEmit(friendlyFirestoreMessage(it, "Could not update profile."))
            }
        }
    }

    fun createPost(
        caption: String,
        mediaType: String,
        mediaKey: String,
        mediaUrl: String,
        eraTag: String,
        mapTag: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createPost(
                author = myProfile.value,
                caption = caption,
                mediaType = mediaType,
                mediaKey = mediaKey,
                mediaUrl = mediaUrl,
                eraTag = eraTag,
                mapTag = mapTag
            )
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("Memory posted to the Old Era feed!")
                onDone()
            }.onFailure {
                _events.tryEmit(friendlyFirestoreMessage(it, "Failed to post memory."))
            }
        }
    }

    fun togglePostLike(post: CommunityPost) {
        viewModelScope.launch {
            repository.togglePostLike(post, myProfile.value)
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not update like.")) }
        }
    }

    fun addComment(post: CommunityPost, text: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addComment(post, myProfile.value, text)
                .onSuccess { onDone() }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Failed to send comment.")) }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
                .onSuccess { _events.tryEmit("Memory removed.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not delete memory.")) }
        }
    }

    fun toggleVaultLike(item: VaultItem) {
        val current = _localLikedVaultIds.value
        val next = if (item.id in current) current - item.id else current + item.id
        _localLikedVaultIds.value = next
        viewModelScope.launch {
            repository.toggleVaultLike(item)
        }
    }

    fun sendChatMessage(text: String, onSent: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendChatMessage(myProfile.value, _selectedChannel.value, text)
                .onSuccess { onSent() }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Message failed to send.")) }
        }
    }

    fun deleteChatMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteChatMessage(messageId)
                .onSuccess { _events.tryEmit("Message deleted.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not delete message.")) }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, id)
        }
    }

    fun markAllNotificationsRead(items: List<NotificationItem>) {
        viewModelScope.launch {
            repository.markAllNotificationsRead(currentUserId, items)
                .onSuccess { _events.tryEmit("All notifications marked read.") }
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            repository.deleteNotification(currentUserId, id)
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedClassicArchive() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedClassicArchiveToCloud()
                .onSuccess { count -> _events.tryEmit("Synced $count Old Era archive entries to cloud!") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Admin sync failed.")) }
            _isBusy.value = false
        }
    }

    fun adminCreateVaultItem(
        category: VaultCategory,
        title: String,
        subtitle: String,
        eraYear: String,
        rarity: String,
        description: String,
        statsLabel: String,
        statsValue: String,
        imageKey: String,
        mediaUrl: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminCreateVaultItem(
                category, title, subtitle, eraYear, rarity, description, statsLabel, statsValue, imageKey, mediaUrl
            ).onSuccess {
                _events.tryEmit("Published ${category.label} entry to cloud!")
                onDone()
            }.onFailure {
                _events.tryEmit(friendlyFirestoreMessage(it, "Failed to publish vault item."))
            }
            _isBusy.value = false
        }
    }

    fun adminDeleteVaultItem(itemId: String) {
        viewModelScope.launch {
            repository.adminDeleteVaultItem(itemId)
                .onSuccess { _events.tryEmit("Vault item deleted from cloud.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Only cloud items can be deleted.")) }
        }
    }

    fun adminTogglePinPost(post: CommunityPost) {
        viewModelScope.launch {
            repository.adminTogglePinPost(post.id, !post.pinned)
                .onSuccess { _events.tryEmit(if (!post.pinned) "Post pinned to top!" else "Post unpinned.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Failed to update pin state.")) }
        }
    }

    fun adminUpdatePlayerFlags(target: PlayerProfile, verified: Boolean, featured: Boolean, banned: Boolean) {
        viewModelScope.launch {
            repository.adminUpdatePlayerFlags(target.userId, verified, featured, banned)
                .onSuccess { _events.tryEmit("Updated ${target.callsign}'s status.") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Failed to update player flags.")) }
        }
    }

    fun adminGrantAdmin(target: PlayerProfile) {
        viewModelScope.launch {
            repository.adminGrantAdminRole(target.userId)
                .onSuccess { _events.tryEmit("${target.callsign} promoted to Admin!") }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Could not grant admin role.")) }
        }
    }

    fun adminPublishBroadcast(title: String, body: String, type: String, eraTag: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminPublishBroadcast(title, body, type, eraTag)
                .onSuccess {
                    _events.tryEmit("Global broadcast published!")
                    onDone()
                }
                .onFailure { _events.tryEmit(friendlyFirestoreMessage(it, "Failed to publish broadcast.")) }
            _isBusy.value = false
        }
    }

    fun adminDeleteBroadcast(id: String) {
        viewModelScope.launch {
            repository.adminDeleteBroadcast(id)
                .onSuccess { _events.tryEmit("Broadcast removed.") }
        }
    }
}
