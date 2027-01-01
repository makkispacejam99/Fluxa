@file:Suppress("FunctionName")

package com.makkispacejam.fluxa.ui.components.layout

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.makkispacejam.fluxa.ThemeMode
import com.makkispacejam.fluxa.ui.animations.FluxaAnimations
import com.makkispacejam.fluxa.viewmodels.content.HomeViewModel
import com.makkispacejam.fluxa.models.Screen
import com.makkispacejam.fluxa.viewmodels.content.VideoViewModel
import com.makkispacejam.fluxa.viewmodels.player.PlayerViewModel
import com.makkispacejam.fluxa.models.DetailView
import com.makkispacejam.fluxa.ui.components.player.miniplayer.MiniPlayer
import com.makkispacejam.fluxa.ui.screens.main.FluxaCollections
import com.makkispacejam.fluxa.ui.screens.main.HomeScreen
import com.makkispacejam.fluxa.ui.screens.main.SettingsScreen
import com.makkispacejam.fluxa.ui.screens.main.ShortsScreen

@OptIn(UnstableApi::class)
@Composable
fun MainNavigationShell(
    selectedTab: Screen,
    tabHistory: MutableList<Screen>,
    onTabSelected: (Screen) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isShowingResults: Boolean,
    onResultsStateChange: (Boolean) -> Unit,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    amoledMode: Boolean,
    onAmoledModeChange: (Boolean) -> Unit,
    navLabelsVisible: Boolean,
    onNavLabelsVisibleChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    snackbarHostState: SnackbarHostState,
    videoViewModel: VideoViewModel,
    onExpandPlayer: () -> Unit,
    onVideoClick: (String, String, String, String) -> Unit,
    onChannelClick: (String) -> Unit,
    onPlaylistClick: (String) -> Unit,
    onPlaylistRemoteClick: (String, String) -> Unit = { _, _ -> },
    onShowSubscriptions: () -> Unit = {},
    onShowHistory: () -> Unit = {},
    activeDetailView: DetailView,
    playerViewModel: PlayerViewModel
) {
    val playbackState = playerViewModel.playbackState
    val density = LocalDensity.current
    val bottomBarAlpha = remember { Animatable(0f) }
    val bottomBarOffset = remember { Animatable(with(density) { 12.dp.toPx() }) }

    LaunchedEffect(Unit) {
        launch { bottomBarAlpha.animateTo(1f, tween(durationMillis = 300, easing = FastOutSlowInEasing)) }
        bottomBarOffset.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    }

    val homeViewModel: HomeViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            LocalContext.current.applicationContext as android.app.Application
        )
    )

    val navBarHeight = if (navLabelsVisible) 68.dp else 54.dp
    val snackbarBottomPadding = navBarHeight + 18.dp

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = snackbarBottomPadding)
                )
            }
        ) { mainPadding ->
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    FluxaAnimations.tabEnter(forward) togetherWith FluxaAnimations.tabExit(forward)
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (targetScreen) {
                        Screen.Home -> HomeScreen(
                            mainPadding = mainPadding,
                            searchQuery = searchQuery,
                            onSearchQueryChange = onSearchQueryChange,
                            isShowingResults = isShowingResults,
                            onResultsStateChange = onResultsStateChange,
                            onChannelClick = onChannelClick,
                            onVideoClick = onVideoClick,
                            onPlaylistClick = onPlaylistRemoteClick,
                            onCheckConnection = { videoViewModel.checkHomeConnection() },
                            onProfileClick = {
                                if (selectedTab != Screen.Library) {
                                    tabHistory.add(selectedTab)
                                    onTabSelected(Screen.Library)
                                }
                            },
                            isIncognito = incognitoMode,
                            homeViewModel = homeViewModel,
                            playerVM = playerViewModel
                        )
                        Screen.Shorts -> ShortsScreen(
                            innerPadding = PaddingValues(
                                top = mainPadding.calculateTopPadding(),
                                bottom = mainPadding.calculateBottomPadding() + 78.dp
                            ),
                            onChannelClick = onChannelClick,
                            isActiveTab = selectedTab == Screen.Shorts && activeDetailView == DetailView.None
                        )
                        Screen.Library -> FluxaCollections(
                            modifier = Modifier.fillMaxSize().padding(mainPadding),
                            onChannelClick = onChannelClick,
                            onPlaylistClick = onPlaylistClick,
                            onShowSubscriptions = onShowSubscriptions,
                            onShowHistory = onShowHistory,
                            onVideoClick = onVideoClick,
                            errorType = videoViewModel.errorTypeState,
                            errorMessage = videoViewModel.errorMessageState,
                            onRetry = { videoViewModel.checkHomeConnection() },
                            isLoading = videoViewModel.isLoading,
                            isIncognito = incognitoMode,
                        )
                        Screen.Settings -> SettingsScreen(
                            mainPadding = mainPadding,
                            themeMode = themeMode,
                            onThemeChange = onThemeChange,
                            amoledMode = amoledMode,
                            onAmoledModeChange = onAmoledModeChange,
                            navLabelsVisible = navLabelsVisible,
                            onNavLabelsVisibleChange = onNavLabelsVisibleChange,
                            incognitoMode = incognitoMode,
                            onIncognitoModeChange = onIncognitoModeChange,
                            snackbarHostState = snackbarHostState,
                            showMiniPlayer = playbackState.isActive && !playbackState.isFullyExpanded
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer {
                    alpha = bottomBarAlpha.value
                    translationY = bottomBarOffset.value
                }
        ) {
            BottomBar(
                selectedTab = selectedTab,
                showLabels = navLabelsVisible,
                showBackdrop = selectedTab == Screen.Shorts,
                onTabClick = { screen ->
                    if (selectedTab != screen) {
                        tabHistory.add(selectedTab)
                        onTabSelected(screen)
                    }
                }
            )
        }
        val showMiniPlayer = playbackState.isActive && !playbackState.isFullyExpanded
        var lastMiniState by remember { mutableStateOf(playbackState) }
        if (playbackState.isActive) lastMiniState = playbackState
        val miniState = if (showMiniPlayer) playbackState else lastMiniState
        AnimatedVisibility(
            visible = showMiniPlayer,
            enter = fadeIn(tween(320, easing = FastOutSlowInEasing)) + slideInVertically(spring(dampingRatio = 1.0f, stiffness = 220f)) { it },
            exit = fadeOut(tween(220, easing = FastOutSlowInEasing)) + slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 82.dp, start = 8.dp, end = 8.dp)
        ) {
            MiniPlayer(
                videoTitle = miniState.title,
                channelName = miniState.channel,
                thumbnailUrl = miniState.thumbnailUrl,
                isPlaying = miniState.isPlaying,
                progress = miniState.progress,
                onPlayPauseClick = { playerViewModel.togglePlayback() },
                onCloseClick = { playerViewModel.closePlayer() },
                onPlayerClick = { onExpandPlayer() }
            )
        }
    }
}