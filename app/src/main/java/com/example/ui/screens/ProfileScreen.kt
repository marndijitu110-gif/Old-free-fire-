package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AVATAR_KEYS
import com.example.data.CLASSIC_BUNDLES
import com.example.data.CLASSIC_MAPS
import com.example.data.CLASSIC_WEAPONS
import com.example.data.ERA_YEARS
import com.example.data.PlayerProfile
import com.example.ui.OldEraViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EraChip
import com.example.ui.components.EsportsSectionHeader
import com.example.ui.components.OldEraArtwork
import com.example.ui.components.RarityTag
import com.example.ui.components.StatTile
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldLegendary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: OldEraViewModel,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My Profile, 1 = Search Players
    var showEditSheet by remember { mutableStateOf(false) }

    val myProfile by viewModel.myProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val searchQuery by viewModel.playerSearchQuery.collectAsStateWithLifecycle()
    val filteredPlayers by viewModel.filteredPlayers.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Surface(color = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedTab == 0) "PLAYER PROFILE" else "SEARCH PLAYERS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TacticalWhite
                    )
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_icon_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.sign_out), tint = CrimsonBright)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianVoid)
                        .padding(4.dp)
                ) {
                    ProfileTabPill(
                        label = "MY CARD",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f).testTag("profile_tab_me")
                    )
                    ProfileTabPill(
                        label = "SEARCH PLAYERS",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f).testTag("profile_tab_search")
                    )
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Player Card
                item {
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(CrimsonPrimary.copy(alpha = 0.18f), Color.Transparent)
                                    )
                                )
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, if (myProfile.featured) GoldLegendary else CrimsonBright, CircleShape)
                            ) {
                                OldEraArtwork(
                                    imageKey = myProfile.avatarKey,
                                    mediaUrl = myProfile.avatarUrl,
                                    contentDescription = myProfile.callsign,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(myProfile.callsign, style = MaterialTheme.typography.displaySmallSafe(), color = TacticalWhite)
                                if (myProfile.verified) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    VerifiedBadge(modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RarityTag(label = "OG ${myProfile.eraYear}", color = CrimsonBright)
                                if (isAdmin) RarityTag(label = "ADMIN", color = GoldLegendary)
                                if (myProfile.featured) RarityTag(label = "FEATURED", color = GoldLegendary)
                            }
                            if (myProfile.gameUid.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "UID: ${myProfile.gameUid}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = myProfile.bio.ifBlank { "Never forget the old era." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatTile("MATCHES", myProfile.matchesPlayed.toString(), TacticalWhite, Modifier.weight(1f))
                                StatTile("BOOYAHS", myProfile.booyahCount.toString(), GoldLegendary, Modifier.weight(1f))
                                StatTile("HS RATE", "${myProfile.headshotRate}%", CrimsonBright, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Classic Loadout Card
                item {
                    EsportsSectionHeader(title = "OLD ERA LOADOUT", subtitle = "Signature setup from ${myProfile.eraYear}")
                }
                item {
                    Surface(
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LoadoutRow("Favorite Map", myProfile.favMap)
                            LoadoutRow("Favorite Weapon", myProfile.favWeapon)
                            LoadoutRow("Favorite Bundle", myProfile.favBundle)
                            LoadoutRow("Account Email", viewModel.userEmail.ifBlank { "Linked Google Account" })
                        }
                    }
                }

                // Action Buttons
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showEditSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EDIT LEGEND PROFILE", style = MaterialTheme.typography.labelLarge)
                        }

                        if (isAdmin) {
                            Button(
                                onClick = onOpenAdmin,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldLegendary, contentColor = ObsidianVoid),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("open_admin_panel_button")
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.btn_admin_panel), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sign_out).uppercase(), style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                        }
                    }
                }
            }
        } else {
            // Search Players Tab
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::updatePlayerSearch,
                    placeholder = { Text(stringResource(R.string.search_players_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CrimsonBright) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updatePlayerSearch("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TacticalWhite)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonBright,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedTextColor = TacticalWhite,
                        unfocusedTextColor = TacticalWhite,
                        cursorColor = CrimsonBright
                    ),
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .testTag("search_players_input")
                )

                if (filteredPlayers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            icon = Icons.Filled.PersonSearch,
                            title = stringResource(R.string.empty_search),
                            subtitle = "Try another callsign, game UID, weapon, or era year."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredPlayers, key = { it.userId }) { player ->
                            PlayerDirectoryCard(player)
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TacticalWhite
        ) {
            EditProfileSheetContent(
                profile = myProfile,
                isBusy = isBusy,
                onSave = { cs, uid, era, bio, map, wep, bun, avKey, avUrl, hs, matches, booyahs ->
                    viewModel.updateMyProfile(cs, uid, era, bio, map, wep, bun, avKey, avUrl, hs, matches, booyahs) {
                        showEditSheet = false
                    }
                }
            )
        }
    }
}

@Composable
private fun androidx.compose.material3.Typography.displaySmallSafe() = this.headlineLarge

@Composable
private fun ProfileTabPill(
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
private fun LoadoutRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "—" }, style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
    }
}

@Composable
private fun PlayerDirectoryCard(player: PlayerProfile) {
    Surface(
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (player.featured) GoldLegendary.copy(alpha = 0.6f) else ObsidianBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (player.verified) CrimsonBright else ObsidianBorder, CircleShape)
            ) {
                OldEraArtwork(
                    imageKey = player.avatarKey,
                    mediaUrl = player.avatarUrl,
                    contentDescription = player.callsign,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(player.callsign, style = MaterialTheme.typography.titleLarge, color = TacticalWhite)
                    if (player.verified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        VerifiedBadge()
                    }
                    if (player.featured) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.Shield, contentDescription = "Featured", tint = GoldLegendary, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = "OG ${player.eraYear} • UID ${player.gameUid.ifBlank { "—" }} • ${player.favWeapon}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonBright
                )
                Text(
                    text = player.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${player.headshotRate}%", style = MaterialTheme.typography.titleMedium, color = GoldLegendary)
                Text("HS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EditProfileSheetContent(
    profile: PlayerProfile,
    isBusy: Boolean,
    onSave: (
        callsign: String, gameUid: String, era: String, bio: String,
        favMap: String, favWeapon: String, favBundle: String,
        avatarKey: String, avatarUrl: String, hs: Long, matches: Long, booyahs: Long
    ) -> Unit
) {
    var callsign by remember { mutableStateOf(profile.callsign) }
    var gameUid by remember { mutableStateOf(profile.gameUid) }
    var era by remember { mutableStateOf(profile.eraYear) }
    var bio by remember { mutableStateOf(profile.bio) }
    var favMap by remember { mutableStateOf(profile.favMap) }
    var favWeapon by remember { mutableStateOf(profile.favWeapon) }
    var favBundle by remember { mutableStateOf(profile.favBundle) }
    var avatarKey by remember { mutableStateOf(profile.avatarKey) }
    var avatarUrl by remember { mutableStateOf(profile.avatarUrl) }
    var hsText by remember { mutableStateOf(profile.headshotRate.toString()) }
    var matchesText by remember { mutableStateOf(profile.matchesPlayed.toString()) }
    var booyahText by remember { mutableStateOf(profile.booyahCount.toString()) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUrl = uri.toString()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonBright,
        unfocusedBorderColor = ObsidianBorder,
        focusedTextColor = TacticalWhite,
        unfocusedTextColor = TacticalWhite,
        cursorColor = CrimsonBright
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("EDIT LEGEND PROFILE", style = MaterialTheme.typography.headlineLarge, color = TacticalWhite)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(AVATAR_KEYS) { key ->
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(if (avatarKey == key) 2.5.dp else 1.dp, if (avatarKey == key) CrimsonBright else ObsidianBorder, CircleShape)
                            .clickable { avatarKey = key; avatarUrl = "" }
                    ) {
                        OldEraArtwork(imageKey = key, contentDescription = key, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                color = ObsidianCardElevated,
                border = BorderStroke(1.dp, CrimsonBright),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Image, contentDescription = "Pick avatar", tint = CrimsonBright, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PHOTO", style = MaterialTheme.typography.labelSmall, color = TacticalWhite)
                }
            }
        }

        OutlinedTextField(callsign, { if (it.length <= 32) callsign = it }, label = { Text("Callsign") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
        OutlinedTextField(gameUid, { if (it.length <= 24) gameUid = it }, label = { Text("Free Fire UID") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
        OutlinedTextField(bio, { if (it.length <= 240) bio = it }, label = { Text("Bio") }, maxLines = 3, modifier = Modifier.fillMaxWidth(), colors = fieldColors)

        Text("JOINED ERA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ERA_YEARS) { y -> EraChip(y, selected = era == y, onClick = { era = y }) }
        }

        Text("FAVORITE MAP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CLASSIC_MAPS) { m -> EraChip(m, selected = favMap == m, onClick = { favMap = m }) }
        }

        Text("FAVORITE WEAPON", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CLASSIC_WEAPONS) { w -> EraChip(w, selected = favWeapon == w, onClick = { favWeapon = w }) }
        }

        Text("FAVORITE BUNDLE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CLASSIC_BUNDLES) { b -> EraChip(b, selected = favBundle == b, onClick = { favBundle = b }) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(matchesText, { matchesText = it.filter(Char::isDigit).take(6) }, label = { Text("Matches") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
            OutlinedTextField(booyahText, { booyahText = it.filter(Char::isDigit).take(6) }, label = { Text("Booyahs") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
            OutlinedTextField(hsText, { hsText = it.filter(Char::isDigit).take(3) }, label = { Text("HS %") }, singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = {
                onSave(
                    callsign, gameUid, era, bio, favMap, favWeapon, favBundle,
                    avatarKey, avatarUrl,
                    hsText.toLongOrNull() ?: 0L,
                    matchesText.toLongOrNull() ?: 0L,
                    booyahText.toLongOrNull() ?: 0L
                )
            },
            enabled = callsign.trim().length >= 2 && !isBusy,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_profile_button")
        ) {
            if (isBusy) CircularProgressIndicator(color = TacticalWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("SAVE PROFILE", style = MaterialTheme.typography.labelLarge)
        }
    }
}
