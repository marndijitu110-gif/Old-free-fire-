package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class VaultCategory(val key: String, val label: String) {
    PLAYER("player", "Players"),
    BUNDLE("bundle", "Bundles"),
    MAP("map", "Maps"),
    WEAPON("weapon", "Weapons"),
    VIDEO("video", "Videos"),
    EVENT("event", "Events");

    companion object {
        fun fromKey(raw: String): VaultCategory =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: BUNDLE
    }
}

enum class ChatChannel(val key: String, val label: String) {
    GLOBAL("global", "#global"),
    SQUADS("squads", "#squads"),
    THROWBACKS("throwbacks", "#throwbacks");

    companion object {
        fun fromKey(raw: String): ChatChannel =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: GLOBAL
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "player",
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "",
    val callsignLower: String = "",
    val gameUid: String = "",
    val eraYear: String = "2018",
    val bio: String = "",
    val favMap: String = "Bermuda",
    val favWeapon: String = "MP40",
    val favBundle: String = "Sakura Bundle",
    val avatarKey: String = "bundle_sakura",
    val avatarUrl: String = "",
    val headshotRate: Long = 0L,
    val matchesPlayed: Long = 0L,
    val booyahCount: Long = 0L,
    val verified: Boolean = false,
    val featured: Boolean = false,
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VaultItem(
    @DocumentId val id: String = "",
    val category: String = "bundle",
    val title: String = "",
    val subtitle: String = "",
    val eraYear: String = "2018",
    val rarity: String = "LEGENDARY",
    val description: String = "",
    val highlights: List<String> = emptyList(),
    val statsLabel: String = "",
    val statsValue: String = "",
    val imageKey: String = "hero_old_era",
    val mediaUrl: String = "",
    val likesCount: Long = 0L,
    val createdBy: String = "archive",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorCallsign: String = "",
    val authorEra: String = "2018",
    val authorVerified: Boolean = false,
    val caption: String = "",
    val mediaType: String = "text",
    val mediaKey: String = "",
    val mediaUrl: String = "",
    val eraTag: String = "2019",
    val mapTag: String = "Bermuda",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorCallsign: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderCallsign: String = "",
    val senderEra: String = "2018",
    val senderVerified: Boolean = false,
    val channel: String = "global",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "welcome",
    val relatedPostId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BroadcastAlert(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "event",
    val eraTag: String = "2018",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

val ERA_YEARS = listOf("2018", "2019", "2020", "2021", "2022")
val CLASSIC_MAPS = listOf("Bermuda", "Purgatory", "Kalahari", "Bermuda Remastered", "Alpine")
val CLASSIC_WEAPONS = listOf("MP40", "M1887", "AK47", "AWM", "M1014", "SCAR", "Groza", "Desert Eagle")
val CLASSIC_BUNDLES = listOf("Sakura Bundle", "Hip Hop Bundle", "Red Criminal", "Arctic Blue", "Breakdancer", "Bunny Warrior")
val AVATAR_KEYS = listOf("bundle_sakura", "hero_old_era", "map_bermuda", "weapons_arsenal")
