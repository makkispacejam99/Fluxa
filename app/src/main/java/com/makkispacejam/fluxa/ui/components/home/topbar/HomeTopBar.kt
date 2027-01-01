@file:Suppress("FunctionName")

package com.makkispacejam.fluxa.ui.components.home.topbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.makkispacejam.fluxa.FluxaSession
import com.makkispacejam.fluxa.R
import com.makkispacejam.fluxa.ui.components.core.FluxaAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/* Elementos ubicados en la parte
superior de la pantalla principal */

@Composable
fun HomeTopBar(
    isShowingResults: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onSearch: () -> Unit,
    onCloseResults: () -> Unit,
    onProfileClick: () -> Unit,
    userAvatarPath: String?,
    userName: String,
    isIncognito: Boolean = false
) {

    // Bloque de búsqueda expandido
    if (isShowingResults) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .heightIn(min = 52.dp),
            placeholder = {
                Text(
                    searchQuery.ifEmpty { stringResource(R.string.search_placeholder) },
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            },
            trailingIcon = {
                IconButton(onClick = onCloseResults) {
                    Icon(Icons.Rounded.Close, null)
                }
            },
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchQuery.isNotBlank()) onSearch()
            }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
            )
        )
    } else {
        val shouldAnimateHomeLogo = remember { FluxaSession.shouldAnimateHomeLogo }
        val topBarAlpha = remember { Animatable(if (shouldAnimateHomeLogo) 0f else 1f) }
        val logoReveal = remember { Animatable(if (shouldAnimateHomeLogo) 0f else 1f) }
        val logoSettle = remember { Animatable(if (shouldAnimateHomeLogo) 0f else 1f) }
        val logoShimmer = remember { Animatable(0f) }
        val primaryColor = MaterialTheme.colorScheme.primary
        val tertiaryColor = MaterialTheme.colorScheme.tertiary
        val logoGradient = Brush.horizontalGradient(listOf(primaryColor, tertiaryColor))
        val logoShimmerBrush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                primaryColor.copy(alpha = 0.55f),
                tertiaryColor.copy(alpha = 0.55f),
                Color.Transparent
            )
        )
        val logoFinalColor = MaterialTheme.colorScheme.onSurface

        LaunchedEffect(Unit) {
            if (!shouldAnimateHomeLogo) return@LaunchedEffect
            FluxaSession.shouldAnimateHomeLogo = false
            launch {
                topBarAlpha.animateTo(
                    1f,
                    tween(durationMillis = 300, easing = FastOutSlowInEasing)
                )
            }
            logoReveal.animateTo(
                1f,
                tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
            launch {
                logoSettle.animateTo(
                    1f,
                    tween(durationMillis = 450, easing = FastOutSlowInEasing)
                )
            }
            launch {
                delay(140.milliseconds)
                logoShimmer.animateTo(
                    1f,
                    tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .graphicsLayer { alpha = topBarAlpha.value },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .width(82.dp)
                    .padding(horizontal = 2.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.fluxa_horizontal),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = 1f - logoSettle.value
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            clipRect(right = size.width * logoReveal.value) {
                                this@drawWithContent.drawContent()
                                drawRect(
                                    brush = logoGradient,
                                    blendMode = BlendMode.SrcIn
                                )
                            }
                        }
                )
                Icon(
                    painter = painterResource(id = R.drawable.fluxa_horizontal),
                    contentDescription = null,
                    tint = logoFinalColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = logoSettle.value
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            val progress = logoShimmer.value
                            if (progress > 0f && progress < 1f) {
                                val bandWidth = size.width * 0.55f
                                val left = -bandWidth + (size.width + bandWidth) * progress
                                drawRect(
                                    brush = logoShimmerBrush,
                                    topLeft = Offset(left, 0f),
                                    size = Size(bandWidth, size.height),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }
                        }
                )
            }


            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {

                // Barra de Búsqueda
                IconButton(onClick = onSearchClick, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
                }

                // Videos Recientes
                IconButton(onClick = onNotificationsClick, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Notifications, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp))
                }

                // Avatar personalizado
                if (isIncognito) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    FluxaAvatar(
                        avatarUrl = userAvatarPath,
                        size = 38.dp,
                        placeholderName = userName,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .clip(CircleShape)
                            .clickable { onProfileClick() }
                    )
                }
            }
        }
    }
}
