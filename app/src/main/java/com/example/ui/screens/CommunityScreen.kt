package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AVATAR_KEYS
import com.example.data.CLASSIC_MAPS
import com.example.data.ChatChannel
import com.example.data.ChatMessage
import com.example.data.CommunityPost
import com.example.data.ERA_YEARS
import com.example.data.UiState
import com.example.ui.OldEraViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EraChip
import com.example.ui.components.OldEraArtwork
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.RarityTag
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldLegendary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    viewModel: OldEraViewModel,
    initialTab: Int = 0,
    openUploadImmediately: Boolean = false,
    onConsumeUploadFlag: () -> Unit = {}
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Feed, 1 = Chat
    var showUploadSheet by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<CommunityPost?>(null) }

    LaunchedEffect(openUploadImmediately) {
        if (openUploadImmediately) {
            selectedTab = 0
            showUploadSheet = true
            onConsumeUploadFlag()
        }
    }

    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val chatChannel by viewModel.selectedChannel.collectAsStateWithLifecycle()
    val chatState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val commentsState by viewModel.activeCommentsState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Segmented Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("OLD ERA SQUAD", style = MaterialTheme.typography.headlineLarge, color = TacticalWhite)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingLiveDot(EmeraldLive)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedTab == 0) "Share memories, clips & screenshots" else "Real-time lobby chat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (selectedTab == 0) {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showUploadSheet = true }
                            .testTag("community_upload_button"),
                        color = CrimsonPrimary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Post memory", tint = TacticalWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("POST", style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianVoid)
                    .padding(4.dp)
            ) {
                SegmentedTab(
                    label = "MEMORIES FEED",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f).testTag("tab_memories_feed")
                )
                SegmentedTab(
                    label = "SQUAD CHAT",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f).testTag("tab_squad_chat")
                )
            }
        }

        if (selectedTab == 0) {
            when (val state = postsState) {
                UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonBright)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            icon = Icons.Filled.Forum,
                            title = "Feed unavailable",
                            subtitle = state.message
                        )
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            EmptyStateCard(
                                icon = Icons.Filled.AddPhotoAlternate,
                                title = "No memories posted yet",
                                subtitle = "Upload a photo, video clip link, or throwback story from 2018–2022!",
                                actionLabel = stringResource(R.string.btn_upload_memory),
                                onAction = { showUploadSheet = true }
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(state.data, key = { it.id }) { post ->
                                val likedFlow = remember(post.id) { viewModel.observeIsPostLiked(post.id) }
                                val liked by likedFlow.collectAsStateWithLifecycle(initialValue = false)
                                MemoryPostCard(
                                    post = post,
                                    liked = liked,
                                    canDelete = post.authorId == viewModel.currentUserId || isAdmin,
                                    isAdmin = isAdmin,
                                    onLike = { viewModel.togglePostLike(post) },
                                    onOpenComments = {
                                        activeCommentPost = post
                                        viewModel.openCommentsForPost(post.id)
                                    },
                                    onPinToggle = { viewModel.adminTogglePinPost(post) },
                                    onDelete = { viewModel.deletePost(post.id) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            SquadChatPanel(
                channel = chatChannel,
                chatState = chatState,
                currentUserId = viewModel.currentUserId,
                isAdmin = isAdmin,
                onSelectChannel = viewModel::selectChannel,
                onSend = viewModel::sendChatMessage,
                onDelete = viewModel::deleteChatMessage
            )
        }
    }

    // Upload Photo / Video Memory Modal Sheet
    if (showUploadSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showUploadSheet = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TacticalWhite
        ) {
            UploadMemorySheetContent(
                isBusy = isBusy,
                onPublish = { caption, mediaType, mediaKey, mediaUrl, era, map ->
                    viewModel.createPost(caption, mediaType, mediaKey, mediaUrl, era, map) {
                        showUploadSheet = false
                    }
                }
            )
        }
    }

    // Comments Sheet
    activeCommentPost?.let { post ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                activeCommentPost = null
                viewModel.openCommentsForPost(null)
            },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TacticalWhite
        ) {
            CommentsSheetContent(
                post = post,
                commentsState = commentsState,
                onSend = { text, clear -> viewModel.addComment(post, text, clear) }
            )
        }
    }
}

@Composable
private fun SegmentedTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) CrimsonPrimary else Color.Transparent,
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TacticalWhite else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MemoryPostCard(
    post: CommunityPost,
    liked: Boolean,
    canDelete: Boolean,
    isAdmin: Boolean,
    onLike: () -> Unit,
    onOpenComments: () -> Unit,
    onPinToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (post.pinned) GoldLegendary.copy(alpha = 0.7f) else ObsidianBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Author Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CrimsonPrimary.copy(alpha = 0.2f))
                        .border(1.dp, CrimsonPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.authorCallsign.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = TacticalWhite
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorCallsign,
                            style = MaterialTheme.typography.titleMedium,
                            color = TacticalWhite,
                            fontWeight = FontWeight.Bold
                        )
                        if (post.authorVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBadge(modifier = Modifier.size(15.dp))
                        }
                        if (post.pinned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            RarityTag(label = "PINNED", color = GoldLegendary)
                        }
                    }
                    Text(
                        text = "${post.authorEra} OG • ${post.mapTag.ifBlank { "Bermuda" }} • ${formatTimeAgo(post.createdAt?.seconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    IconButton(onClick = onPinToggle) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pin post",
                            tint = if (post.pinned) GoldLegendary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete post",
                            tint = CrimsonBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyLarge,
                color = TacticalWhite,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            // Media Preview
            if (post.mediaType != "text" || post.mediaKey.isNotBlank() || post.mediaUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = post.mediaType == "video" && post.mediaUrl.startsWith("http")) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(post.mediaUrl)))
                            }
                        }
                ) {
                    OldEraArtwork(
                        imageKey = post.mediaKey.ifBlank { "hero_old_era" },
                        mediaUrl = post.mediaUrl.takeIf { it.startsWith("content://") || (it.startsWith("http") && !it.contains("youtube.com")) },
                        contentDescription = post.caption,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (post.mediaType == "video") {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianVoid.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = CrimsonPrimary,
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = "Watch video clip", tint = TacticalWhite, modifier = Modifier.size(34.dp))
                                }
                            }
                        }
                    }
                    RarityTag(
                        label = "${post.eraTag} • ${post.mediaType.uppercase()}",
                        color = if (post.mediaType == "video") GoldLegendary else CrimsonBright,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.6f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onLike)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like memory",
                        tint = if (liked) CrimsonBright else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likesCount}", style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                }
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenComments)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.commentsCount} COMMENTS", style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                }
            }
        }
    }
}

@Composable
private fun UploadMemorySheetContent(
    isBusy: Boolean,
    onPublish: (caption: String, mediaType: String, mediaKey: String, mediaUrl: String, era: String, map: String) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf("photo") }
    var selectedEra by remember { mutableStateOf("2018") }
    var selectedMap by remember { mutableStateOf("Bermuda") }
    var mediaKey by remember { mutableStateOf("hero_old_era") }
    var mediaUrl by remember { mutableStateOf("") }
    var pickedLabel by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaUrl = uri.toString()
            pickedLabel = "Selected from gallery"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("POST OLD ERA MEMORY", style = MaterialTheme.typography.headlineLarge, color = TacticalWhite)

        // Media type selector
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("photo" to "Photo", "video" to "Video", "text" to "Story").forEach { (type, label) ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { mediaType = type },
                    color = if (mediaType == type) CrimsonPrimary else ObsidianCard,
                    border = BorderStroke(1.dp, if (mediaType == type) CrimsonBright else ObsidianBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                    }
                }
            }
        }

        OutlinedTextField(
            value = caption,
            onValueChange = { if (it.length <= 600) caption = it },
            label = { Text("Share your 2018–2022 memory…") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth().testTag("upload_caption_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrimsonBright,
                unfocusedBorderColor = ObsidianBorder,
                focusedTextColor = TacticalWhite,
                unfocusedTextColor = TacticalWhite,
                cursorColor = CrimsonBright
            )
        )

        if (mediaType == "photo" || mediaType == "video") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val visualType = if (mediaType == "video")
                                ActivityResultContracts.PickVisualMedia.VideoOnly
                            else ActivityResultContracts.PickVisualMedia.ImageOnly
                            photoPicker.launch(PickVisualMediaRequest(visualType))
                        },
                    color = ObsidianCardElevated,
                    border = BorderStroke(1.dp, CrimsonBright.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (mediaType == "video") Icons.Filled.VideoLibrary else Icons.Filled.Image,
                            contentDescription = "Pick media",
                            tint = CrimsonBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pickedLabel ?: if (mediaType == "video") "PICK VIDEO" else "PICK PHOTO",
                            style = MaterialTheme.typography.labelMedium,
                            color = TacticalWhite
                        )
                    }
                }
            }
            OutlinedTextField(
                value = if (mediaUrl.startsWith("content://")) "" else mediaUrl,
                onValueChange = { mediaUrl = it },
                label = { Text(if (mediaType == "video") "Or paste video URL (optional)" else "Or paste image URL (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrimsonBright,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TacticalWhite,
                    unfocusedTextColor = TacticalWhite,
                    cursorColor = CrimsonBright
                )
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AVATAR_KEYS) { key ->
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (mediaKey == key) 2.dp else 1.dp,
                                color = if (mediaKey == key) CrimsonBright else ObsidianBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { mediaKey = key }
                    ) {
                        OldEraArtwork(imageKey = key, contentDescription = key, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Text(
                text = stringResource(R.string.media_upload_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Era & Map tags
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ERA_YEARS) { year ->
                EraChip(year = year, selected = selectedEra == year, onClick = { selectedEra = year })
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CLASSIC_MAPS) { map ->
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedMap = map },
                    color = if (selectedMap == map) CrimsonPrimary.copy(alpha = 0.25f) else ObsidianCard,
                    border = BorderStroke(1.dp, if (selectedMap == map) CrimsonBright else ObsidianBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(map, style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                    }
                }
            }
        }

        Button(
            onClick = { onPublish(caption, mediaType, mediaKey, mediaUrl, selectedEra, selectedMap) },
            enabled = caption.trim().isNotEmpty() && !isBusy,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("publish_memory_button")
        ) {
            if (isBusy) CircularProgressIndicator(color = TacticalWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("PUBLISH MEMORY", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun CommentsSheetContent(
    post: CommunityPost,
    commentsState: UiState<List<com.example.data.PostComment>>,
    onSend: (String, () -> Unit) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Text("COMMENTS (${post.commentsCount})", style = MaterialTheme.typography.titleLarge, color = TacticalWhite)
        Spacer(modifier = Modifier.height(10.dp))
        when (commentsState) {
            UiState.Loading -> Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CrimsonBright)
            }
            is UiState.Error -> Text(commentsState.message, color = CrimsonBright, style = MaterialTheme.typography.bodyMedium)
            is UiState.Success -> {
                if (commentsState.data.isEmpty()) {
                    Text(
                        stringResource(R.string.empty_comments),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(commentsState.data, key = { it.id }) { comment ->
                            Surface(
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, ObsidianBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(comment.authorCallsign, style = MaterialTheme.typography.titleSmall, color = CrimsonBright)
                                        Text(formatTimeAgo(comment.createdAt?.seconds), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = TacticalWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 300) draft = it },
                placeholder = { Text(stringResource(R.string.comment_input_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrimsonBright,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TacticalWhite,
                    unfocusedTextColor = TacticalWhite,
                    cursorColor = CrimsonBright
                )
            )
            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = draft.isNotBlank()) { onSend(draft) { draft = "" } },
                color = if (draft.isNotBlank()) CrimsonPrimary else ObsidianCardElevated,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment", tint = TacticalWhite)
                }
            }
        }
    }
}

@Composable
private fun SquadChatPanel(
    channel: ChatChannel,
    chatState: UiState<List<ChatMessage>>,
    currentUserId: String,
    isAdmin: Boolean,
    onSelectChannel: (ChatChannel) -> Unit,
    onSend: (String, () -> Unit) -> Unit,
    onDelete: (String) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ChatChannel.entries) { ch ->
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectChannel(ch) },
                    color = if (channel == ch) CrimsonPrimary else ObsidianCard,
                    border = BorderStroke(1.dp, if (channel == ch) CrimsonBright else ObsidianBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(ch.label.uppercase(), style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (chatState) {
                UiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CrimsonBright)
                }
                is UiState.Error -> Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(Icons.Filled.Forum, "Chat offline", chatState.message)
                }
                is UiState.Success -> {
                    LaunchedEffect(chatState.data.size) {
                        if (chatState.data.isNotEmpty()) listState.animateScrollToItem(chatState.data.lastIndex)
                    }
                    if (chatState.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            EmptyStateCard(
                                icon = Icons.Filled.Forum,
                                title = "Quiet in ${channel.label}",
                                subtitle = "Say hi or drop your favorite 2018–2022 loadout!"
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chatState.data, key = { it.id }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                ChatBubble(
                                    msg = msg,
                                    mine = isMine,
                                    canDelete = isMine || isAdmin,
                                    onDelete = { onDelete(msg.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Message composer bar (above bottom navigation bar padding handled by parent scaffold)
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { if (it.length <= 400) messageText = it },
                    placeholder = { Text(stringResource(R.string.chat_input_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonBright,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TacticalWhite,
                        unfocusedTextColor = TacticalWhite,
                        cursorColor = CrimsonBright
                    )
                )
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = messageText.isNotBlank()) {
                            onSend(messageText) { messageText = "" }
                        }
                        .testTag("chat_send_button"),
                    color = if (messageText.isNotBlank()) CrimsonPrimary else ObsidianCardElevated,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = TacticalWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessage,
    mine: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (mine) CrimsonPrimary.copy(alpha = 0.24f) else ObsidianCard,
            border = BorderStroke(1.dp, if (mine) CrimsonBright.copy(alpha = 0.6f) else ObsidianBorder),
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (mine) 14.dp else 4.dp,
                bottomEnd = if (mine) 4.dp else 14.dp
            ),
            modifier = Modifier.fillMaxWidth(0.84f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = msg.senderCallsign,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (mine) CrimsonBright else GoldLegendary
                    )
                    if (msg.senderVerified) {
                        Spacer(modifier = Modifier.width(3.dp))
                        VerifiedBadge(modifier = Modifier.size(13.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${msg.senderEra} • ${formatTimeAgo(msg.createdAt?.seconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (canDelete) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete message",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TacticalWhite
                )
            }
        }
    }
}
