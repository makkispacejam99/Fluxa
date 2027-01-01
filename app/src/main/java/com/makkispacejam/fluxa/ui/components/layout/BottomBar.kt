@file:Suppress("FunctionName", "KotlinConstantConditions")

package com.makkispacejam.fluxa.ui.components.layout

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.makkispacejam.fluxa.R
import com.makkispacejam.fluxa.models.Screen

private const val BAR_HEIGHT = 68
private const val BAR_HEIGHT_COMPACT = 54
private const val LABEL_HEIGHT = 14
private const val HORIZONTAL_MARGIN = 20
private const val BOTTOM_MARGIN = 10

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun BottomBar(
    selectedTab: Screen,
    onTabClick: (Screen) -> Unit,
    showLabels: Boolean = true,
    showBackdrop: Boolean = false
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val background = MaterialTheme.colorScheme.background
    val border = if (containerColor == background) {
        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))
    } else {
        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.08f))
    }
    val tabs = Screen.entries
    val selectedIndex = tabs.indexOf(selectedTab)
    val barHeight by animateDpAsState(
        targetValue = (if (showLabels) BAR_HEIGHT else BAR_HEIGHT_COMPACT).dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "NavBarHeight"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (showBackdrop) Modifier.background(MaterialTheme.colorScheme.surface) else Modifier
            )
            .navigationBarsPadding()
            .padding(start = HORIZONTAL_MARGIN.dp, end = HORIZONTAL_MARGIN.dp, bottom = BOTTOM_MARGIN.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            color = containerColor,
            tonalElevation = 2.dp,
            shadowElevation = 8.dp,
            border = border
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(6.dp)
            ) {
                val itemWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * selectedIndex,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
                    label = "NavIndicatorOffset"
                )

                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { screen ->
                        BottomBarItem(
                            screen = screen,
                            selected = selectedTab == screen,
                            showLabels = showLabels,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onTabClick(screen) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    screen: Screen,
    selected: Boolean,
    showLabels: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "NavItemContent"
    )

    val iconScale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.86f
            selected -> 1.06f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 520f),
        label = "NavItemIconScale"
    )

    val labelAlpha by animateFloatAsState(
        targetValue = if (showLabels) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "NavItemLabelAlpha"
    )

    val labelHeight by animateDpAsState(
        targetValue = if (showLabels) LABEL_HEIGHT.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "NavItemLabelHeight"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val iconModifier = Modifier
            .size(24.dp)
            .graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            }
        if (screen == Screen.Shorts) {
            Icon(
                painter = painterResource(R.drawable.videoreel),
                contentDescription = stringResource(screen.titleRes),
                tint = contentColor,
                modifier = iconModifier
            )
        } else {
            Icon(
                imageVector = when (screen) {
                    Screen.Home -> Icons.Rounded.Home
                    Screen.Library -> Icons.Rounded.VideoLibrary
                    Screen.Settings -> Icons.Rounded.Settings
                    Screen.Shorts -> Icons.Rounded.Home
                },
                contentDescription = stringResource(screen.titleRes),
                tint = contentColor,
                modifier = iconModifier
            )
        }

        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .height(labelHeight)
                .graphicsLayer { alpha = labelAlpha },
            contentAlignment = Alignment.Center
        ) {
            if (showLabels) {
                Text(
                    text = stringResource(screen.titleRes),
                    color = contentColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
