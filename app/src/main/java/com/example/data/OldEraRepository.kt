package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OldEraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: (error as? Exception)
            if (root != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    // --- ACCOUNT & PROFILE BOOTSTRAP ---

    suspend fun ensureUserProfile(
        uid: String,
        email: String,
        displayName: String,
        isBootstrappedAdmin: Boolean,
        preferredCallsign: String? = null,
        preferredEra: String? = null
    ): Result<Unit> = try {
        val signedIn = requireUserId()
        check(signedIn == uid) { "Session changed; please try again." }

        val userRef = db.collection("users").document(uid)
        val userSnap = userRef.get().await()
        if (!userSnap.exists()) {
            val payload = mapOf(
                "userId" to uid,
                "email" to email.ifBlank { "player@oldera.app" }.take(200),
                "role" to if (isBootstrappedAdmin) "admin" else "player",
                "banned" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(payload).await()
        }

        val playerRef = db.collection("players").document(uid)
        val playerSnap = playerRef.get().await()
        if (!playerSnap.exists()) {
            val rawName = preferredCallsign?.trim()?.takeIf { it.length >= 2 }
                ?: displayName.trim().takeIf { it.length >= 2 }
                ?: "OG_Survivor"
            val callsign = rawName.take(32)
            val era = preferredEra?.takeIf { it in ERA_YEARS } ?: "2018"
            val payload = mapOf(
                "userId" to uid,
                "callsign" to callsign,
                "callsignLower" to callsign.lowercase(),
                "gameUid" to (100_000_000 + (uid.hashCode().let { if (it < 0) -it else it } % 899_999_999)).toString(),
                "eraYear" to era,
                "bio" to "Old Era legend since $era. Never forget the old era!",
                "favMap" to "Bermuda",
                "favWeapon" to "MP40",
                "favBundle" to "Sakura Bundle",
                "avatarKey" to "bundle_sakura",
                "headshotRate" to 42L,
                "matchesPlayed" to 320L,
                "booyahCount" to 68L,
                "verified" to false,
                "featured" to false,
                "banned" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            playerRef.set(payload).await()

            // Deliver welcome notification
            val welcomeRef = db.collection("users").document(uid)
                .collection("notifications").document("welcome_old_era")
            welcomeRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Welcome to Free Fire Old Era",
                    "body" to "Your $era legend card is live. Explore the vault, drop a memory, or join squad chat!",
                    "type" to "welcome",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/$uid")
        Result.failure(e)
    }

    // --- REAL-TIME STREAMS ---

    fun observeMyAccount(uid: String): Flow<UserAccount?> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { snap -> snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.GET, "users/$uid", current)
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserAccount>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, "users", current)
        )
    }

    fun observeAdminStatus(uid: String): Flow<Boolean> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("admins").document(uid).snapshots()
                .map { snap -> snap.exists() }
                .logFirestoreErrors(OperationType.GET, "admins/$uid", current)
        )
    }

    fun observePlayers(): Flow<List<PlayerProfile>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("players")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<PlayerProfile> { it.featured }
                            .thenByDescending { it.verified }
                            .thenBy { it.callsignLower })
                }
                .logFirestoreErrors(OperationType.LIST, "players", current)
        )
    }

    fun observeVaultItems(): Flow<List<VaultItem>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("vault_items")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VaultItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.likesCount }
                }
                .logFirestoreErrors(OperationType.LIST, "vault_items", current)
        )
    }

    fun observePosts(): Flow<List<CommunityPost>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("posts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<CommunityPost> { it.pinned }
                            .thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logFirestoreErrors(OperationType.LIST, "posts", current)
        )
    }

    fun observePostLikedByMe(postId: String, uid: String): Flow<Boolean> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("posts").document(postId)
                .collection("likes").document(uid)
                .snapshots()
                .map { snap -> snap.exists() }
                .logFirestoreErrors(OperationType.GET, "posts/$postId/likes/$uid", current)
        )
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("posts").document(postId)
                .collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, "posts/$postId/comments", current)
        )
    }

    fun observeChatMessages(channel: String): Flow<List<ChatMessage>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("chat_messages")
                .whereEqualTo("channel", channel)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "chat_messages", current)
        )
    }

    fun observeAllChatMessages(): Flow<List<ChatMessage>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("chat_messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "chat_messages", current)
        )
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("users").document(uid)
                .collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "users/$uid/notifications", current)
        )
    }

    fun observeBroadcasts(): Flow<List<BroadcastAlert>> = flow {
        val current = requireUserId()
        emitAll(
            db.collection("broadcasts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BroadcastAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "broadcasts", current)
        )
    }

    // --- PROFILE MUTATIONS ---

    suspend fun updateMyProfile(
        uid: String,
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
        booyahCount: Long
    ): Result<Unit> = try {
        val current = requireUserId()
        check(current == uid) { "Cannot edit another player's profile." }
        val cleanCallsign = callsign.trim()
        require(cleanCallsign.length in 2..32) { "Callsign must be 2–32 characters." }
        val cleanEra = eraYear.takeIf { it in ERA_YEARS } ?: "2018"

        val updates = mapOf(
            "callsign" to cleanCallsign,
            "callsignLower" to cleanCallsign.lowercase(),
            "gameUid" to gameUid.trim().take(24),
            "eraYear" to cleanEra,
            "bio" to bio.trim().take(240),
            "favMap" to favMap.trim().take(40),
            "favWeapon" to favWeapon.trim().take(40),
            "favBundle" to favBundle.trim().take(60),
            "avatarKey" to avatarKey.take(60),
            "avatarUrl" to avatarUrl.take(500),
            "headshotRate" to headshotRate.coerceIn(0L, 100L),
            "matchesPlayed" to matchesPlayed.coerceIn(0L, 1_000_000L),
            "booyahCount" to booyahCount.coerceIn(0L, 1_000_000L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("players").document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "players/$uid")
        Result.failure(e)
    }

    // --- POSTS, LIKES & COMMENTS ---

    suspend fun createPost(
        author: PlayerProfile,
        caption: String,
        mediaType: String,
        mediaKey: String,
        mediaUrl: String,
        eraTag: String,
        mapTag: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanCaption = caption.trim()
        require(cleanCaption.isNotEmpty() && cleanCaption.length <= 600) {
            "Caption must be 1–600 characters."
        }
        val docRef = db.collection("posts").document()
        val payload = mapOf<String, Any?>(
            "authorId" to uid,
            "authorCallsign" to author.callsign.ifBlank { "OG_Survivor" }.take(32),
            "authorEra" to author.eraYear.ifBlank { "2018" }.take(16),
            "authorVerified" to author.verified,
            "caption" to cleanCaption,
            "mediaType" to mediaType.takeIf { it in listOf("photo", "video", "text") }.orEmpty().ifBlank { "text" },
            "mediaKey" to mediaKey.takeIf { it.isNotBlank() }?.take(60),
            "mediaUrl" to mediaUrl.takeIf { it.isNotBlank() }?.take(500),
            "eraTag" to eraTag.take(16),
            "mapTag" to mapTag.take(40),
            "likesCount" to 0L,
            "commentsCount" to 0L,
            "pinned" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        docRef.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "posts")
        Result.failure(e)
    }

    suspend fun togglePostLike(post: CommunityPost, myProfile: PlayerProfile): Result<Boolean> = try {
        val uid = requireUserId()
        val postRef = db.collection("posts").document(post.id)
        val likeRef = postRef.collection("likes").document(uid)
        val exists = likeRef.get().await().exists()

        val batch = db.batch()
        if (exists) {
            batch.delete(likeRef)
            batch.update(
                postRef,
                mapOf(
                    "likesCount" to (post.likesCount - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(false)
        } else {
            batch.set(likeRef, mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp()))
            batch.update(
                postRef,
                mapOf(
                    "likesCount" to post.likesCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            if (post.authorId != uid && post.authorId.isNotBlank()) {
                runCatching {
                    db.collection("users").document(post.authorId)
                        .collection("notifications").document()
                        .set(
                            mapOf(
                                "userId" to post.authorId,
                                "title" to "New Like",
                                "body" to "${myProfile.callsign.ifBlank { "A squadmate" }} liked your ${post.eraTag} memory.",
                                "type" to "like",
                                "relatedPostId" to post.id,
                                "read" to false,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            Result.success(true)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "posts/${post.id}")
        Result.failure(e)
    }

    suspend fun addComment(post: CommunityPost, myProfile: PlayerProfile, text: String): Result<Unit> = try {
        val uid = requireUserId()
        val clean = text.trim()
        require(clean.isNotEmpty() && clean.length <= 300) { "Comment must be 1–300 characters." }

        val postRef = db.collection("posts").document(post.id)
        val commentRef = postRef.collection("comments").document()
        val batch = db.batch()
        batch.set(
            commentRef,
            mapOf(
                "postId" to post.id,
                "authorId" to uid,
                "authorCallsign" to myProfile.callsign.ifBlank { "OG_Survivor" }.take(32),
                "text" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            postRef,
            mapOf(
                "commentsCount" to post.commentsCount + 1L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()

        if (post.authorId != uid && post.authorId.isNotBlank()) {
            runCatching {
                db.collection("users").document(post.authorId)
                    .collection("notifications").document()
                    .set(
                        mapOf(
                            "userId" to post.authorId,
                            "title" to "New Comment",
                            "body" to "${myProfile.callsign.ifBlank { "A squadmate" }}: ${clean.take(120)}",
                            "type" to "comment",
                            "relatedPostId" to post.id,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "posts/${post.id}/comments")
        Result.failure(e)
    }

    suspend fun deletePost(postId: String): Result<Unit> = try {
        requireUserId()
        db.collection("posts").document(postId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "posts/$postId")
        Result.failure(e)
    }

    // --- SQUAD CHAT ---

    suspend fun sendChatMessage(
        myProfile: PlayerProfile,
        channel: ChatChannel,
        text: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        val clean = text.trim()
        require(clean.isNotEmpty() && clean.length <= 400) { "Message must be 1–400 characters." }

        db.collection("chat_messages").document().set(
            mapOf(
                "senderId" to uid,
                "senderCallsign" to myProfile.callsign.ifBlank { "OG_Survivor" }.take(32),
                "senderEra" to myProfile.eraYear.ifBlank { "2018" }.take(16),
                "senderVerified" to myProfile.verified,
                "channel" to channel.key,
                "text" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "chat_messages")
        Result.failure(e)
    }

    suspend fun deleteChatMessage(messageId: String): Result<Unit> = try {
        requireUserId()
        db.collection("chat_messages").document(messageId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "chat_messages/$messageId")
        Result.failure(e)
    }

    // --- VAULT LIKE ---

    suspend fun toggleVaultLike(item: VaultItem): Result<Boolean> = try {
        val uid = requireUserId()
        val itemRef = db.collection("vault_items").document(item.id)
        val snap = itemRef.get().await()
        if (!snap.exists()) {
            return Result.success(true)
        }
        val likeRef = itemRef.collection("likes").document(uid)
        val exists = likeRef.get().await().exists()
        val batch = db.batch()
        if (exists) {
            batch.delete(likeRef)
            batch.update(
                itemRef,
                mapOf(
                    "likesCount" to (item.likesCount - 1L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(false)
        } else {
            batch.set(likeRef, mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp()))
            batch.update(
                itemRef,
                mapOf(
                    "likesCount" to item.likesCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(true)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "vault_items/${item.id}")
        Result.failure(e)
    }

    // --- NOTIFICATIONS ---

    suspend fun markNotificationRead(uid: String, notificationId: String): Result<Unit> = try {
        requireUserId()
        db.collection("users").document(uid)
            .collection("notifications").document(notificationId)
            .update("read", true)
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications/$notificationId")
        Result.failure(e)
    }

    suspend fun markAllNotificationsRead(uid: String, items: List<NotificationItem>): Result<Unit> = try {
        requireUserId()
        val unread = items.filter { !it.read }
        if (unread.isNotEmpty()) {
            val batch = db.batch()
            unread.forEach { n ->
                val ref = db.collection("users").document(uid)
                    .collection("notifications").document(n.id)
                batch.update(ref, "read", true)
            }
            batch.commit().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications")
        Result.failure(e)
    }

    suspend fun deleteNotification(uid: String, notificationId: String): Result<Unit> = try {
        requireUserId()
        db.collection("users").document(uid)
            .collection("notifications").document(notificationId)
            .delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/$uid/notifications/$notificationId")
        Result.failure(e)
    }

    // --- ADMIN PANEL OPERATIONS ---

    suspend fun seedClassicArchiveToCloud(): Result<Int> = try {
        val uid = requireUserId()
        val batch = db.batch()
        OldEraArchiveData.classicItems.forEach { item ->
            val ref = db.collection("vault_items").document(item.id)
            val payload = mapOf<String, Any?>(
                "category" to item.category,
                "title" to item.title.take(80),
                "subtitle" to item.subtitle.take(120),
                "eraYear" to item.eraYear.take(16),
                "rarity" to item.rarity.take(32),
                "description" to item.description.take(1000),
                "highlights" to item.highlights.take(8),
                "statsLabel" to item.statsLabel.take(40),
                "statsValue" to item.statsValue.take(40),
                "imageKey" to item.imageKey.take(60),
                "mediaUrl" to item.mediaUrl.takeIf { it.isNotBlank() }?.take(500),
                "likesCount" to item.likesCount,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            batch.set(ref, payload)
        }
        batch.commit().await()
        Result.success(OldEraArchiveData.classicItems.size)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "vault_items")
        Result.failure(e)
    }

    suspend fun adminCreateVaultItem(
        category: VaultCategory,
        title: String,
        subtitle: String,
        eraYear: String,
        rarity: String,
        description: String,
        statsLabel: String,
        statsValue: String,
        imageKey: String,
        mediaUrl: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(title.trim().length in 2..80) { "Title must be 2–80 characters." }
        val docRef = db.collection("vault_items").document()
        val payload = mapOf<String, Any?>(
            "category" to category.key,
            "title" to title.trim().take(80),
            "subtitle" to subtitle.trim().take(120),
            "eraYear" to eraYear.trim().ifBlank { "2018" }.take(16),
            "rarity" to rarity.trim().ifBlank { "LEGENDARY" }.take(32),
            "description" to description.trim().ifBlank { "Added by Old Era Admin." }.take(1000),
            "highlights" to listOf("Official Archive", eraYear.ifBlank { "2018" }),
            "statsLabel" to statsLabel.trim().take(40),
            "statsValue" to statsValue.trim().take(40),
            "imageKey" to imageKey.ifBlank { "hero_old_era" }.take(60),
            "mediaUrl" to mediaUrl.trim().takeIf { it.isNotBlank() }?.take(500),
            "likesCount" to 0L,
            "createdBy" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
        docRef.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "vault_items")
        Result.failure(e)
    }

    suspend fun adminDeleteVaultItem(itemId: String): Result<Unit> = try {
        requireUserId()
        db.collection("vault_items").document(itemId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "vault_items/$itemId")
        Result.failure(e)
    }

    suspend fun adminTogglePinPost(postId: String, pinned: Boolean): Result<Unit> = try {
        requireUserId()
        db.collection("posts").document(postId)
            .update(mapOf("pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
        Result.failure(e)
    }

    suspend fun adminUpdatePlayerFlags(
        targetUid: String,
        verified: Boolean,
        featured: Boolean,
        banned: Boolean
    ): Result<Unit> = try {
        requireUserId()
        db.collection("players").document(targetUid)
            .update(
                mapOf(
                    "verified" to verified,
                    "featured" to featured,
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        runCatching {
            db.collection("users").document(targetUid)
                .update(mapOf("banned" to banned, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "players/$targetUid")
        Result.failure(e)
    }

    suspend fun adminGrantAdminRole(targetUid: String): Result<Unit> = try {
        val current = requireUserId()
        db.collection("admins").document(targetUid).set(
            mapOf(
                "uid" to targetUid,
                "grantedBy" to current,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        runCatching {
            db.collection("users").document(targetUid)
                .update(mapOf("role" to "admin", "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "admins/$targetUid")
        Result.failure(e)
    }

    suspend fun adminPublishBroadcast(
        title: String,
        body: String,
        type: String,
        eraTag: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(title.trim().length in 2..100) { "Title must be 2–100 characters." }
        require(body.trim().length in 2..400) { "Body must be 2–400 characters." }
        db.collection("broadcasts").document().set(
            mapOf(
                "title" to title.trim().take(100),
                "body" to body.trim().take(400),
                "type" to type.takeIf { it in listOf("event", "update", "admin") }.orEmpty().ifBlank { "event" },
                "eraTag" to eraTag.trim().take(16),
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "broadcasts")
        Result.failure(e)
    }

    suspend fun adminDeleteBroadcast(broadcastId: String): Result<Unit> = try {
        requireUserId()
        db.collection("broadcasts").document(broadcastId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "broadcasts/$broadcastId")
        Result.failure(e)
    }
}
