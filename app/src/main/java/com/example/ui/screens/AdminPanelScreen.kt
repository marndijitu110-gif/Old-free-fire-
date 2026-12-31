package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AVATAR_KEYS
import com.example.data.ERA_YEARS
import com.example.data.UiState
import com.example.data.VaultCategory
import com.example.ui.OldEraViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EraChip
import com.example.ui.components.EsportsSectionHeader
import com.example.ui.components.RarityTag
import com.example.ui.components.StatTile
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.AmberWarning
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

@Composable
fun AdminPanelScreen(
    viewModel: OldEraViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val playersState by viewModel.playersState.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val cloudVaultState by viewModel.cloudVaultItemsState.collectAsStateWithLifecycle()
    val broadcastsState by viewModel.broadcastsState.collectAsStateWithLifecycle()
    val allChatState by viewModel.allChatForAdminState.collectAsStateWithLifecycle()

    val players = (playersState as? UiState.Success)?.data.orEmpty()
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val cloudVault = (cloudVaultState as? UiState.Success)?.data.orEmpty()
    val broadcasts = (broadcastsState as? UiState.Success)?.data.orEmpty()
    val chatMessages = (allChatState as? UiState.Success)?.data.orEmpty()

    var tab by remember { mutableIntStateOf(0) } // 0=Stats, 1=Vault, 2=Mod, 3=Players/Alerts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .imePadding()
    ) {
        Surface(color = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TacticalWhite)
                    }
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldLegendary, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("ADMIN COMMAND CENTER", style = MaterialTheme.typography.titleLarge, color = TacticalWhite)
                        Text("Free Fire Old Era • Full Control", style = MaterialTheme.typography.bodySmall, color = GoldLegendary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf("OVERVIEW", "VAULT CMS", "MODERATION", "PLAYERS & ALERTS")
                    items(tabs.indices.toList()) { idx ->
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { tab = idx },
                            color = if (tab == idx) CrimsonPrimary else ObsidianCard,
                            border = BorderStroke(1.dp, if (tab == idx) CrimsonBright else ObsidianBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                Text(tabs[idx], style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                            }
                        }
                    }
                }
            }
        }

        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Filled.Block,
                    title = "Admin Access Required",
                    subtitle = "Only verified administrators can access the Old Era command center.",
                    actionLabel = "GO BACK",
                    onAction = onBack
                )
            }
            return@Column
        }

        when (tab) {
            0 -> AdminOverviewTab(
                playersCount = players.size,
                postsCount = posts.size,
                cloudVaultCount = cloudVault.size,
                chatCount = chatMessages.size,
                broadcastsCount = broadcasts.size,
                isBusy = isBusy,
                onSeedArchive = viewModel::seedClassicArchive
            )
            1 -> AdminVaultTab(
                cloudItems = cloudVault,
                isBusy = isBusy,
                onCreate = viewModel::adminCreateVaultItem,
                onDelete = viewModel::adminDeleteVaultItem
            )
            2 -> AdminModerationTab(
                posts = posts,
                chatMessages = chatMessages,
                onTogglePin = viewModel::adminTogglePinPost,
                onDeletePost = viewModel::deletePost,
                onDeleteChat = viewModel::deleteChatMessage
            )
            3 -> AdminPlayersAndAlertsTab(
                players = players,
                broadcasts = broadcasts,
                isBusy = isBusy,
                onUpdateFlags = viewModel::adminUpdatePlayerFlags,
                onGrantAdmin = viewModel::adminGrantAdmin,
                onPublishBroadcast = viewModel::adminPublishBroadcast,
                onDeleteBroadcast = viewModel::adminDeleteBroadcast
            )
        }
    }
}

@Composable
private fun AdminOverviewTab(
    playersCount: Int,
    postsCount: Int,
    cloudVaultCount: Int,
    chatCount: Int,
    broadcastsCount: Int,
    isBusy: Boolean,
    onSeedArchive: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EsportsSectionHeader(title = "LIVE TELEMETRY", subtitle = "Real-time Firestore collection metrics")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("PLAYERS", playersCount.toString(), TacticalWhite, Modifier.weight(1f))
                    StatTile("POSTS", postsCount.toString(), CrimsonBright, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("CLOUD VAULT", cloudVaultCount.toString(), GoldLegendary, Modifier.weight(1f))
                    StatTile("CHAT LOGS", chatCount.toString(), EmeraldLive, Modifier.weight(1f))
                }
                StatTile("ACTIVE BROADCASTS", broadcastsCount.toString(), CrimsonBright)
            }
        }
        item {
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, GoldLegendary.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SEED CLASSIC 2018–2022 ARCHIVE", style = MaterialTheme.typography.titleLarge, color = GoldLegendary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Push all bundled Old Players, Bundles, Maps, Weapons, Videos, and Events into Cloud Firestore so every item can be edited, deleted, or liked in the cloud.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onSeedArchive,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldLegendary, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_seed_archive_btn")
                    ) {
                        if (isBusy) CircularProgressIndicator(color = ObsidianVoid, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SYNC ARCHIVE TO CLOUD", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminVaultTab(
    cloudItems: List<com.example.data.VaultItem>,
    isBusy: Boolean,
    onCreate: (VaultCategory, String, String, String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onDelete: (String) -> Unit
) {
    var category by remember { mutableStateOf(VaultCategory.BUNDLE) }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var era by remember { mutableStateOf("2018") }
    var rarity by remember { mutableStateOf("MYTHIC") }
    var description by remember { mutableStateOf("") }
    var statsLabel by remember { mutableStateOf("ERA") }
    var statsValue by remember { mutableStateOf("S01") }
    var imageKey by remember { mutableStateOf("bundle_sakura") }
    var mediaUrl by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonBright,
        unfocusedBorderColor = ObsidianBorder,
        focusedTextColor = TacticalWhite,
        unfocusedTextColor = TacticalWhite,
        cursorColor = CrimsonBright
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EsportsSectionHeader(title = "PUBLISH ARCHIVE ENTRY", subtitle = "Add to Players, Bundles, Maps, Weapons, Videos or Events")
        }
        item {
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VaultCategory.entries) { cat ->
                            EraChip(cat.label, selected = category == cat, onClick = { category = cat })
                        }
                    }
                    OutlinedTextField(title, { title = it.take(80) }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    OutlinedTextField(subtitle, { subtitle = it.take(120) }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(era, { era = it.take(16) }, label = { Text("Era Year") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                        OutlinedTextField(rarity, { rarity = it.take(32) }, label = { Text("Rarity") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                    }
                    OutlinedTextField(description, { description = it.take(1000) }, label = { Text("Description") }, maxLines = 3, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(statsLabel, { statsLabel = it.take(40) }, label = { Text("Stat Label") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                        OutlinedTextField(statsValue, { statsValue = it.take(40) }, label = { Text("Stat Value") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                    }
                    OutlinedTextField(mediaUrl, { mediaUrl = it.take(500) }, label = { Text("Media / Video URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AVATAR_KEYS) { key ->
                            EraChip(key, selected = imageKey == key, onClick = { imageKey = key })
                        }
                    }
                    Button(
                        onClick = {
                            onCreate(category, title, subtitle, era, rarity, description, statsLabel, statsValue, imageKey, mediaUrl) {
                                title = ""; subtitle = ""; description = ""; mediaUrl = ""
                            }
                        },
                        enabled = title.trim().length >= 2 && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_publish_vault_btn")
                    ) {
                        Text("PUBLISH TO VAULT", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        item {
            EsportsSectionHeader(title = "CLOUD ITEMS (${cloudItems.size})", subtitle = "Tap trash to remove from Firestore")
        }
        items(cloudItems, key = { it.id }) { item ->
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            RarityTag(item.category.uppercase(), CrimsonBright)
                            Text(item.eraYear, style = MaterialTheme.typography.labelSmall, color = GoldLegendary)
                        }
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
                    }
                    IconButton(onClick = { onDelete(item.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete item", tint = CrimsonBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminModerationTab(
    posts: List<com.example.data.CommunityPost>,
    chatMessages: List<com.example.data.ChatMessage>,
    onTogglePin: (com.example.data.CommunityPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onDeleteChat: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { EsportsSectionHeader("COMMUNITY POSTS (${posts.size})", "Pin highlights or remove spam") }
        items(posts, key = { "p_${it.id}" }) { post ->
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, if (post.pinned) GoldLegendary.copy(alpha = 0.6f) else ObsidianBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${post.authorCallsign} • ${post.eraTag}", style = MaterialTheme.typography.labelMedium, color = CrimsonBright)
                        Text(post.caption, style = MaterialTheme.typography.bodySmall, color = TacticalWhite, maxLines = 2)
                    }
                    IconButton(onClick = { onTogglePin(post) }) {
                        Icon(Icons.Filled.PushPin, contentDescription = "Pin", tint = if (post.pinned) GoldLegendary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeletePost(post.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CrimsonBright)
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            EsportsSectionHeader("SQUAD CHAT LOG (${chatMessages.size})", "Moderate live messages")
        }
        items(chatMessages.take(40), key = { "c_${it.id}" }) { msg ->
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("#${msg.channel} • ${msg.senderCallsign} • ${formatTimeAgo(msg.createdAt?.seconds)}", style = MaterialTheme.typography.labelSmall, color = GoldLegendary)
                        Text(msg.text, style = MaterialTheme.typography.bodySmall, color = TacticalWhite)
                    }
                    IconButton(onClick = { onDeleteChat(msg.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete message", tint = CrimsonBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPlayersAndAlertsTab(
    players: List<com.example.data.PlayerProfile>,
    broadcasts: List<com.example.data.BroadcastAlert>,
    isBusy: Boolean,
    onUpdateFlags: (com.example.data.PlayerProfile, Boolean, Boolean, Boolean) -> Unit,
    onGrantAdmin: (com.example.data.PlayerProfile) -> Unit,
    onPublishBroadcast: (String, String, String, String, () -> Unit) -> Unit,
    onDeleteBroadcast: (String) -> Unit
) {
    var bTitle by remember { mutableStateOf("") }
    var bBody by remember { mutableStateOf("") }
    var bType by remember { mutableStateOf("event") }
    var bEra by remember { mutableStateOf("2018") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonBright,
        unfocusedBorderColor = ObsidianBorder,
        focusedTextColor = TacticalWhite,
        unfocusedTextColor = TacticalWhite,
        cursorColor = CrimsonBright
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { EsportsSectionHeader("SEND GLOBAL BROADCAST", "Appears in every player's Notifications & Home") }
        item {
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(bTitle, { bTitle = it.take(100) }, label = { Text("Alert Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    OutlinedTextField(bBody, { bBody = it.take(400) }, label = { Text("Message *") }, maxLines = 3, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("event", "update", "admin").forEach { t ->
                            EraChip(t.uppercase(), selected = bType == t, onClick = { bType = t })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ERA_YEARS) { y -> EraChip(y, selected = bEra == y, onClick = { bEra = y }) }
                    }
                    Button(
                        onClick = {
                            onPublishBroadcast(bTitle, bBody, bType, bEra) { bTitle = ""; bBody = "" }
                        },
                        enabled = bTitle.trim().length >= 2 && bBody.trim().length >= 2 && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_broadcast_btn")
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PUBLISH BROADCAST", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        items(broadcasts, key = { "b_${it.id}" }) { b ->
            Surface(color = ObsidianCardElevated, border = BorderStroke(1.dp, ObsidianBorder), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.titleSmall, color = GoldLegendary)
                        Text(b.body, style = MaterialTheme.typography.bodySmall, color = TacticalWhite, maxLines = 2)
                    }
                    IconButton(onClick = { onDeleteBroadcast(b.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete broadcast", tint = CrimsonBright)
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(6.dp))
            EsportsSectionHeader("MANAGE PLAYERS (${players.size})", "Verify, Feature, Ban or Promote")
        }
        items(players, key = { "pl_${it.userId}" }) { p ->
            Surface(
                color = ObsidianCard,
                border = BorderStroke(1.dp, if (p.banned) AmberWarning else ObsidianBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.callsign, style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
                            Text("OG ${p.eraYear} • UID ${p.gameUid}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (p.banned) RarityTag("BANNED", AmberWarning)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onUpdateFlags(p, !p.verified, p.featured, p.banned) }) {
                            Icon(Icons.Filled.Verified, contentDescription = "Toggle verify", tint = if (p.verified) CrimsonBright else Color.Gray)
                        }
                        IconButton(onClick = { onUpdateFlags(p, p.verified, !p.featured, p.banned) }) {
                            Icon(Icons.Filled.Star, contentDescription = "Toggle feature", tint = if (p.featured) GoldLegendary else Color.Gray)
                        }
                        IconButton(onClick = { onUpdateFlags(p, p.verified, p.featured, !p.banned) }) {
                            Icon(Icons.Filled.Block, contentDescription = "Toggle ban", tint = if (p.banned) AmberWarning else Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onGrantAdmin(p) },
                            color = GoldLegendary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, GoldLegendary.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                                Text("MAKE ADMIN", style = MaterialTheme.typography.labelSmall, color = GoldLegendary)
                            }
                        }
                    }
                }
            }
        }
    }
}
