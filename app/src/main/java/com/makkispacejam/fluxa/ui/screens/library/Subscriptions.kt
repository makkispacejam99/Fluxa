@file:Suppress("FunctionName")

package com.makkispacejam.fluxa.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.makkispacejam.fluxa.R
import com.makkispacejam.fluxa.data.avatars.AvatarUtils
import com.makkispacejam.fluxa.data.local.SubscriptionEntity
import com.makkispacejam.fluxa.ui.components.core.FluxaAvatar
import com.makkispacejam.fluxa.ui.components.core.FluxaBackButton
import com.makkispacejam.fluxa.ui.components.library.dialogs.UnsubscribeDialog
import com.makkispacejam.fluxa.ui.components.library.dialogs.UnblockChannelDialog
import com.makkispacejam.fluxa.viewmodels.user.InteractionViewModel
import kotlin.time.Duration.Companion.milliseconds

// Pantalla de suscripciones
@Composable
fun SubscriptionsScreen(
    interactionViewModel: InteractionViewModel,
    onChannelClick: (String) -> Unit,
    onBackClick: () -> Unit = {}
) {
    val subscriptions by interactionViewModel.getAllSubscriptions().collectAsState(initial = emptyList())
    val blockedSubs by interactionViewModel.getBlockedSubscriptions().collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var isAscending by remember { mutableStateOf(true) }
    var isShowingBlocked by remember { mutableStateOf(false) }

    val channelToDelete = remember { mutableStateOf<SubscriptionEntity?>(null) }
    val channelToUnblock = remember { mutableStateOf<SubscriptionEntity?>(null) }

    val currentList = if (isShowingBlocked) blockedSubs else subscriptions

    val filteredList = remember(currentList, searchQuery, isAscending) {
        currentList
            .filter { it.channelName.contains(searchQuery, ignoreCase = true) }
            .sortedBy { it.channelName.lowercase() }
            .let { if (isAscending) it else it.reversed() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FluxaBackButton(onClick = onBackClick)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isShowingBlocked) stringResource(R.string.blocked_channels) else stringResource(R.string.your_subscriptions),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isShowingBlocked) stringResource(R.string.blocked_channels_count, blockedSubs.size) else stringResource(R.string.subscriptions_count, subscriptions.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { isAscending = !isAscending }) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = null,
                        tint = if (!isAscending) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Pill toggle blocked / subscriptions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !isShowingBlocked,
                onClick = { isShowingBlocked = false },
                label = { Text(stringResource(R.string.your_subscriptions), fontWeight = FontWeight.SemiBold) },
                leadingIcon = {
                    Icon(Icons.Rounded.Person, null, modifier = Modifier.size(18.dp))
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                )
            )
            FilterChip(
                selected = isShowingBlocked,
                onClick = { isShowingBlocked = true },
                label = { Text(stringResource(R.string.blocked_channels), fontWeight = FontWeight.SemiBold) },
                leadingIcon = {
                    Icon(Icons.Rounded.Block, null, modifier = Modifier.size(18.dp))
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .height(52.dp),
            placeholder = {
                Text(
                    if (isShowingBlocked) stringResource(R.string.search_blocked) else stringResource(R.string.search_subscriptions),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Rounded.Search,
                    null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            },
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, null, modifier = Modifier.size(20.dp))
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        // List
        if (filteredList.isEmpty() && searchQuery.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isShowingBlocked) Icons.Rounded.Block else Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (isShowingBlocked) stringResource(R.string.no_blocked_channels) else stringResource(R.string.no_subscriptions_yet),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else if (filteredList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_subscriptions_yet),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().graphicsLayer { clip = false },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filteredList, key = { it.channelId }) { item ->
                    SubscriptionItem(
                        subscription = item,
                        isBlockedMode = isShowingBlocked,
                        interactionVM = interactionViewModel,
                        onClick = { if (!isShowingBlocked) onChannelClick(item.channelName) },
                        onActionButtonClick = {
                            if (isShowingBlocked) channelToUnblock.value = item
                            else channelToDelete.value = item
                        }
                    )
                }
            }
        }
    }

    UnsubscribeDialog(
        channel = channelToDelete.value,
        onDismiss = { channelToDelete.value = null },
        onConfirm = {
            interactionViewModel.toggleSubscription(it.channelId, it.channelName, it.avatarUrl, true)
            channelToDelete.value = null
        }
    )

    UnblockChannelDialog(
        channel = channelToUnblock.value,
        onDismiss = { channelToUnblock.value = null },
        onConfirm = {
            interactionViewModel.toggleSubscription(it.channelId, it.channelName, it.avatarUrl, true)
            channelToUnblock.value = null
        }
    )
}

@Composable
fun SubscriptionItem(
    subscription: SubscriptionEntity,
    isBlockedMode: Boolean = false,
    onClick: () -> Unit,
    onActionButtonClick: () -> Unit,
    interactionVM: InteractionViewModel
) {
    val cachedAvatar = remember(subscription.channelId, subscription.avatarUrl) {
        interactionVM.getAvatar(subscription.channelId, subscription.avatarUrl)
    }
    var avatarUrl by remember(subscription.channelId, cachedAvatar) { mutableStateOf(cachedAvatar) }

    LaunchedEffect(subscription.channelId, subscription.avatarUrl) {
        if (avatarUrl.isNullOrBlank()) {
            kotlinx.coroutines.delay((500..4000).random().toLong().milliseconds)
            val real = AvatarUtils.fetchChannelAvatar(subscription.channelId)
            if (!real.isNullOrEmpty()) {
                avatarUrl = real
                interactionVM.avatarCache[subscription.channelId] = real
                interactionVM.updateSubscriptionAvatar(subscription.channelId, real)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FluxaAvatar(
            avatarUrl = avatarUrl,
            size = 52.dp,
            iconSize = 28.dp,
            placeholderName = subscription.channelName
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = subscription.channelName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subscription.subscriberCount.isNullOrBlank()) {
                Text(
                    text = subscription.subscriberCount,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FilledTonalButton(
            onClick = onActionButtonClick,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            shape = RoundedCornerShape(50),
            modifier = Modifier.height(34.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (isBlockedMode) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (isBlockedMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            Text(
                text = if (isBlockedMode) stringResource(R.string.status_blocked) else stringResource(R.string.status_subscribed),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (!isBlockedMode) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(14.dp))
            }
        }
    }
}
