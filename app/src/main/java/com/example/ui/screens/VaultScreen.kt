package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ERA_YEARS
import com.example.data.VaultCategory
import com.example.data.VaultItem
import com.example.ui.OldEraViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EraChip
import com.example.ui.components.EsportsSectionHeader
import com.example.ui.components.OldEraArtwork
import com.example.ui.components.RarityTag
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(viewModel: OldEraViewModel) {
    val context = LocalContext.current
    val selectedCategory by viewModel.selectedVaultCategory.collectAsStateWithLifecycle()
    val selectedEra by viewModel.selectedEraFilter.collectAsStateWithLifecycle()
    val query by viewModel.vaultSearchQuery.collectAsStateWithLifecycle()
    val items by viewModel.filteredVaultItems.collectAsStateWithLifecycle()
    val likedIds by viewModel.localLikedVaultIds.collectAsStateWithLifecycle()

    var activeItem by remember { mutableStateOf<VaultItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(top = 16.dp, bottom = 12.dp)
        ) {
            EsportsSectionHeader(
                title = "OLD ERA VAULT",
                subtitle = "${items.size} classic 2018–2022 relics",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateVaultSearch,
                placeholder = { Text(stringResource(R.string.search_vault_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CrimsonBright) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateVaultSearch("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TacticalWhite)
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
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .testTag("vault_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category filter pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryFilterChip(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectVaultCategory(null) }
                    )
                }
                items(VaultCategory.entries) { cat ->
                    CategoryFilterChip(
                        label = cat.label,
                        selected = selectedCategory == cat,
                        onClick = { viewModel.selectVaultCategory(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Era year strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ERA_YEARS) { year ->
                    EraChip(
                        year = year,
                        selected = selectedEra == year,
                        onClick = { viewModel.selectEraFilter(year) }
                    )
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.TravelExplore,
                    title = "No relics matched",
                    subtitle = "Try clearing your search or switching era years.",
                    actionLabel = "RESET FILTERS",
                    onAction = {
                        viewModel.updateVaultSearch("")
                        viewModel.selectVaultCategory(null)
                        selectedEra?.let { viewModel.selectEraFilter(it) }
                    }
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isLiked = item.id in likedIds
                    VaultArchiveCard(
                        item = item,
                        liked = isLiked,
                        onOpenDetail = { activeItem = item },
                        onToggleLike = { viewModel.toggleVaultLike(item) }
                    )
                }
            }
        }
    }

    activeItem?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isLiked = item.id in likedIds
        ModalBottomSheet(
            onDismissRequest = { activeItem = null },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TacticalWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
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
                            .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianSurface.copy(alpha = 0.85f))))
                    )
                    RarityTag(
                        label = item.rarity,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.headlineLarge, color = TacticalWhite, modifier = Modifier.weight(1f))
                    EraChip(year = item.eraYear, selected = true)
                }
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.highlights.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("HIGHLIGHTS", style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(item.highlights) { tag ->
                            Surface(
                                color = ObsidianCardElevated,
                                border = BorderStroke(1.dp, ObsidianBorder),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { viewModel.toggleVaultLike(item) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLiked) CrimsonPrimary else ObsidianCardElevated
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like relic",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.likesCount + if (isLiked) 1 else 0} RESPECT",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (item.mediaUrl.startsWith("http")) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.mediaUrl)))
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalWhite, contentColor = ObsidianVoid),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WATCH CLIP", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) CrimsonPrimary else ObsidianCard,
        border = BorderStroke(1.dp, if (selected) CrimsonBright else ObsidianBorder),
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) TacticalWhite else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VaultArchiveCard(
    item: VaultItem,
    liked: Boolean,
    onOpenDetail: () -> Unit,
    onToggleLike: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenDetail),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                OldEraArtwork(
                    imageKey = item.imageKey,
                    mediaUrl = item.mediaUrl.takeIf { !it.contains("youtube.com") },
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.category == "video") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianVoid.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play video",
                            tint = TacticalWhite,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    RarityTag(label = item.rarity)
                    Text(
                        text = item.eraYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TacticalWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    if (item.statsValue.isNotBlank()) {
                        Text(
                            text = "${item.statsLabel}: ${item.statsValue}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonBright
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLike)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (liked) CrimsonBright else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = (item.likesCount + if (liked) 1 else 0).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TacticalWhite
                        )
                    }
                }
            }
        }
    }
}
