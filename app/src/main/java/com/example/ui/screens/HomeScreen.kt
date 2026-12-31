package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BroadcastAlert
import com.example.data.CommunityPost
import com.example.data.ERA_YEARS
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.data.VaultCategory
import com.example.data.VaultItem
import com.example.ui.OldEraViewModel
import com.example.ui.components.EraChip
import com.example.ui.components.EsportsSectionHeader
import com.example.ui.components.OldEraArtwork
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.RarityTag
import com.example.ui.components.StatTile
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatTimeAgo
import com.example.ui.components.heroScrimBrush
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldLegendary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite

@Composable
fun HomeScreen(
    viewModel: OldEraViewModel,
    onNavigateVault: (VaultCategory?) -> Unit,
    onNavigateCommunity: (openChat: Boolean, openUpload: Boolean) -> Unit,
    onNavigateAlerts: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateAdmin: () -> Unit
) {
    val myProfile by viewModel.myProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val vaultItems by viewModel.allVaultItems.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val playersState by viewModel.playersState.collectAsStateWithLifecycle()
    val broadcastsState by viewModel.broadcastsState.collectAsStateWithLifecycle()

    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val players = (playersState as? UiState.Success)?.data.orEmpty()
    val broadcasts = (broadcastsState as? UiState.Success)?.data.orEmpty()
    val latestBroadcast: BroadcastAlert? = broadcasts.firstOrNull()

    var headerVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { headerVisible = true }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                OldEraArtwork(
                    imageKey = "hero_old_era",
                    contentDescription = "Free Fire Old Era Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(heroScrimBrush())
                )
                // Top identity bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PulsingLiveDot(EmeraldLive)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ARCHIVE LIVE • 2018–2022",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalWhite
                            )
                        }
                    }

                    if (isAdmin) {
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateAdmin)
                                .testTag("home_admin_button"),
                            color = CrimsonPrimary,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Admin Panel",
                                    tint = TacticalWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ADMIN", style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                            }
                        }
                    }
                }

                // Bottom hero typography
                AnimatedVisibility(
                    visible = headerVisible,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column {
                        Surface(
                            color = CrimsonPrimary,
                            shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                letterSpacing = 1.2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.brand_headline),
                            style = MaterialTheme.typography.displayMedium,
                            color = TacticalWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome back, ${myProfile.callsign} • ${myProfile.eraYear} Veteran",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigateCommunity(false, true) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_upload_memory_btn")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_upload_memory), style = MaterialTheme.typography.labelMedium)
                            }
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onNavigateCommunity(true, false) }
                                    .testTag("home_squad_chat_btn"),
                                color = ObsidianCardElevated.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, ObsidianBorder),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Forum, contentDescription = null, tint = TacticalWhite, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SQUAD CHAT", style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Latest Admin Broadcast Banner (if any)
        if (latestBroadcast != null) {
            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onNavigateAlerts),
                    color = CrimsonPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CrimsonBright.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CrimsonPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = "Broadcast", tint = TacticalWhite)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestBroadcast.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TacticalWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = latestBroadcast.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Alerts",
                            tint = CrimsonBright
                        )
                    }
                }
            }
        }

        // Quick Pulse Stats
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile("ARCHIVE", "${vaultItems.size}", CrimsonBright, Modifier.weight(1f))
                StatTile("LEGENDS", "${players.size}", TacticalWhite, Modifier.weight(1f))
                StatTile("MEMORIES", "${posts.size}", GoldLegendary, Modifier.weight(1f))
            }
        }

        // 2018-2022 Era Timeline Filter Strip
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                EsportsSectionHeader(
                    title = "JUMP BY ERA",
                    subtitle = "Tap a year to explore its relics",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ERA_YEARS) { year ->
                        EraChip(
                            year = year,
                            selected = year == myProfile.eraYear,
                            onClick = {
                                viewModel.selectEraFilter(year)
                                onNavigateVault(null)
                            },
                            modifier = Modifier.width(82.dp)
                        )
                    }
                }
            }
        }

        // 6-Category Old Era Vault Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                EsportsSectionHeader(
                    title = stringResource(R.string.section_archive_hub),
                    subtitle = "Players, Bundles, Maps, Weapons, Videos & Events",
                    actionLabel = "VIEW ALL",
                    onActionClick = { onNavigateVault(null) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                val tiles = listOf(
                    CategoryTileData(VaultCategory.PLAYER, "Old Players", "OG Icons", Icons.Filled.Groups, CrimsonBright),
                    CategoryTileData(VaultCategory.BUNDLE, "Old Bundles", "Sakura & More", Icons.Filled.Checkroom, GoldLegendary),
                    CategoryTileData(VaultCategory.MAP, "Old Maps", "Bermuda '18", Icons.Filled.Map, EmeraldLive),
                    CategoryTileData(VaultCategory.WEAPON, "Old Weapons", "MP40 & M1887", Icons.Filled.GpsFixed, TacticalWhite),
                    CategoryTileData(VaultCategory.VIDEO, "Old Videos", "Lobby & Finals", Icons.Filled.PlayCircle, CrimsonBright),
                    CategoryTileData(VaultCategory.EVENT, "Old Events", "Rampage & S1", Icons.Filled.EmojiEvents, GoldLegendary)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tiles.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { tile ->
                                VaultCategoryTile(
                                    data = tile,
                                    onClick = { onNavigateVault(tile.category) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Vault Horizontal Showcase
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                EsportsSectionHeader(
                    title = stringResource(R.string.section_featured_memory),
                    subtitle = "Most loved relics from 2018–2022",
                    actionLabel = "VAULT",
                    onActionClick = { onNavigateVault(null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vaultItems.take(8), key = { it.id }) { item ->
                        FeaturedVaultCard(
                            item = item,
                            onClick = { onNavigateVault(VaultCategory.fromKey(item.category)) }
                        )
                    }
                }
            }
        }

        // Community Highlights Preview
        item {
            EsportsSectionHeader(
                title = stringResource(R.string.section_legendary_feed),
                subtitle = "Latest screenshots, clips & squad stories",
                actionLabel = "OPEN FEED",
                onActionClick = { onNavigateCommunity(false, false) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (posts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateCommunity(false, true) },
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = CrimsonBright)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Share the first Old Era memory", style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
                            Text("Post a screenshot, video link, or classic Clock Tower story.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            items(posts.take(3), key = { it.id }) { post ->
                HomePostPreviewCard(
                    post = post,
                    onOpenFeed = { onNavigateCommunity(false, false) },
                    onLike = { viewModel.togglePostLike(post) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Hall of Fame / Registered OG Players strip
        if (players.isNotEmpty()) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EsportsSectionHeader(
                        title = stringResource(R.string.section_hall_of_fame),
                        subtitle = "Search & connect with veterans",
                        actionLabel = "SEARCH",
                        onActionClick = onNavigateProfile,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(players.take(10), key = { it.userId }) { player ->
                            PlayerMiniChip(player = player, onClick = onNavigateProfile)
                        }
                    }
                }
            }
        }
    }
}

private data class CategoryTileData(
    val category: VaultCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun VaultCategoryTile(
    data: CategoryTileData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("home_cat_${data.category.key}"),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(data.accent.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(data.accent.copy(alpha = 0.18f))
                    .border(1.dp, data.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = data.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TacticalWhite,
                    maxLines = 1
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FeaturedVaultCard(
    item: VaultItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(230.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                OldEraArtwork(
                    imageKey = item.imageKey,
                    mediaUrl = item.mediaUrl.takeIf { !it.contains("youtube.com") },
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianCard.copy(alpha = 0.92f))
                            )
                        )
                )
                RarityTag(
                    label = item.rarity,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                )
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = item.eraYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalWhite,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TacticalWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.statsLabel} ${item.statsValue}".trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonBright
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = CrimsonBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.likesCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TacticalWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePostPreviewCard(
    post: CommunityPost,
    onOpenFeed: () -> Unit,
    onLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenFeed),
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (post.pinned) CrimsonPrimary.copy(alpha = 0.65f) else ObsidianBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = post.authorCallsign,
                    style = MaterialTheme.typography.titleMedium,
                    color = TacticalWhite,
                    fontWeight = FontWeight.Bold
                )
                if (post.authorVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    VerifiedBadge()
                }
                Spacer(modifier = Modifier.width(8.dp))
                RarityTag(label = post.eraTag, color = CrimsonBright)
                Spacer(modifier = Modifier.weight(1f))
                if (post.pinned) {
                    Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = GoldLegendary, modifier = Modifier.size(16.dp))
                } else {
                    Text(
                        text = formatTimeAgo(post.createdAt?.seconds),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onLike)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Like", tint = CrimsonBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likesCount}", style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.commentsCount}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PlayerMiniChip(
    player: PlayerProfile,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (player.featured) GoldLegendary.copy(alpha = 0.6f) else ObsidianBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (player.featured) GoldLegendary else CrimsonPrimary, CircleShape)
            ) {
                OldEraArtwork(
                    imageKey = player.avatarKey,
                    mediaUrl = player.avatarUrl,
                    contentDescription = player.callsign,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = player.callsign,
                    style = MaterialTheme.typography.titleSmall,
                    color = TacticalWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (player.verified) {
                    Spacer(modifier = Modifier.width(3.dp))
                    VerifiedBadge(modifier = Modifier.size(14.dp))
                }
            }
            Text(
                text = "OG • ${player.eraYear}",
                style = MaterialTheme.typography.labelSmall,
                color = CrimsonBright
            )
        }
    }
}
