package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BroadcastAlert
import com.example.data.NotificationItem
import com.example.data.UiState
import com.example.ui.OldEraViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EsportsSectionHeader
import com.example.ui.components.RarityTag
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldLegendary
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite

@Composable
fun NotificationsScreen(viewModel: OldEraViewModel) {
    val notifState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val broadcastsState by viewModel.broadcastsState.collectAsStateWithLifecycle()
    val dismissedIds by viewModel.dismissedBroadcastIds.collectAsStateWithLifecycle()

    val notifications = (notifState as? UiState.Success)?.data.orEmpty()
    val broadcasts = (broadcastsState as? UiState.Success)?.data.orEmpty()
        .filter { it.id !in dismissedIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Surface(color = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("NOTIFICATIONS", style = MaterialTheme.typography.headlineLarge, color = TacticalWhite)
                    Text(
                        text = "${notifications.count { !it.read }} unread alerts • ${broadcasts.size} broadcasts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (notifications.any { !it.read }) {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.markAllNotificationsRead(notifications) }
                            .testTag("mark_all_read_button"),
                        color = CrimsonPrimary.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, CrimsonBright.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.DoneAll, contentDescription = "Mark all read", tint = CrimsonBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("READ ALL", style = MaterialTheme.typography.labelMedium, color = TacticalWhite)
                        }
                    }
                }
            }
        }

        if (notifState is UiState.Loading && broadcastsState is UiState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CrimsonBright)
            }
        } else if (notifications.isEmpty() && broadcasts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.NotificationsNone,
                    title = "All quiet in the lobby",
                    subtitle = stringResource(R.string.empty_notifications)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (broadcasts.isNotEmpty()) {
                    item {
                        EsportsSectionHeader(title = "OFFICIAL BROADCASTS", subtitle = "Published by Old Era Admins")
                    }
                    items(broadcasts, key = { "bc_${it.id}" }) { bc ->
                        BroadcastCard(
                            alert = bc,
                            onDismiss = { viewModel.dismissBroadcast(bc.id) }
                        )
                    }
                }

                if (notifications.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        EsportsSectionHeader(title = "YOUR ACTIVITY", subtitle = "Likes, comments & welcome drops")
                    }
                    items(notifications, key = { it.id }) { item ->
                        PersonalNotificationCard(
                            item = item,
                            onRead = { if (!item.read) viewModel.markNotificationRead(item.id) },
                            onDelete = { viewModel.deleteNotification(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BroadcastCard(
    alert: BroadcastAlert,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CrimsonPrimary.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, CrimsonBright.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RarityTag(label = alert.type, color = GoldLegendary)
                    if (alert.eraTag.isNotBlank()) {
                        Text(alert.eraTag, style = MaterialTheme.typography.labelSmall, color = CrimsonBright)
                    }
                    Text(
                        formatTimeAgo(alert.createdAt?.seconds),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(alert.title, style = MaterialTheme.typography.titleMedium, color = TacticalWhite, fontWeight = FontWeight.Bold)
                Text(alert.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Dismiss broadcast", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PersonalNotificationCard(
    item: NotificationItem,
    onRead: () -> Unit,
    onDelete: () -> Unit
) {
    val (icon: ImageVector, accent: Color) = when (item.type) {
        "like" -> Icons.Filled.Favorite to CrimsonBright
        "comment" -> Icons.Filled.ChatBubble to EmeraldLive
        "event", "welcome" -> Icons.Filled.Stars to GoldLegendary
        else -> Icons.Filled.Campaign to CrimsonBright
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onRead),
        color = if (!item.read) ObsidianCard.copy(alpha = 0.98f) else ObsidianSurface,
        border = BorderStroke(1.dp, if (!item.read) accent.copy(alpha = 0.55f) else ObsidianBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = item.type, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = TacticalWhite, modifier = Modifier.weight(1f))
                    if (!item.read) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CrimsonBright)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatTimeAgo(item.createdAt?.seconds), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outlineVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete alert", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}
