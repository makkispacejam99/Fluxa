package com.makkispacejam.fluxa.ui.animations

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object FluxaAnimations {
    private const val NAV_SPRING_DAMPING = 0.82f
    private const val NAV_SPRING_STIFFNESS = 620f
    private const val SURFACE_SPRING_DAMPING = 0.76f
    private const val SURFACE_SPRING_STIFFNESS = 460f

    const val FADE_MS = 180

    fun <T> premiumFadeSpec(): FiniteAnimationSpec<T> = tween(
        durationMillis = FADE_MS,
        easing = FastOutSlowInEasing
    )

    fun detailEnter() = fadeIn(
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
    ) + scaleIn(
        initialScale = 0.94f,
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS)
    ) + slideInVertically(
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS),
        initialOffsetY = { it / 22 }
    )

    fun detailExit() = fadeOut(
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
    ) + scaleOut(
        targetScale = 0.96f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
    )

    fun detailEnterForward() = fadeIn(
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
    ) + slideInHorizontally(
        animationSpec = spring(dampingRatio = NAV_SPRING_DAMPING, stiffness = NAV_SPRING_STIFFNESS),
        initialOffsetX = { it / 8 }
    )

    fun detailExitForward() = fadeOut(
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    ) + slideOutHorizontally(
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        targetOffsetX = { -it / 12 }
    )

    fun detailEnterBackward() = fadeIn(
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
    ) + slideInHorizontally(
        animationSpec = spring(dampingRatio = NAV_SPRING_DAMPING, stiffness = NAV_SPRING_STIFFNESS),
        initialOffsetX = { -it / 8 }
    )

    fun detailExitBackward() = fadeOut(
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    ) + slideOutHorizontally(
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        targetOffsetX = { it / 12 }
    )

    fun tabEnter(forward: Boolean) = fadeIn(
        animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)
    ) + slideInHorizontally(
        animationSpec = spring(dampingRatio = NAV_SPRING_DAMPING, stiffness = NAV_SPRING_STIFFNESS),
        initialOffsetX = { if (forward) it / 8 else -it / 8 }
    ) + scaleIn(
        initialScale = 0.975f,
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS)
    )

    fun tabExit(forward: Boolean) = fadeOut(
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
    ) + slideOutHorizontally(
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        targetOffsetX = { if (forward) -it / 8 else it / 8 }
    ) + scaleOut(
        targetScale = 0.98f,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    )

    fun introTransition() = fadeIn(
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
    ) + scaleIn(
        initialScale = 0.96f,
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS)
    ) togetherWith fadeOut(
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    )

    fun searchOverlayEnter() = fadeIn(
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
    ) + slideInVertically(
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 520f),
        initialOffsetY = { it / 14 }
    ) + scaleIn(
        initialScale = 0.95f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 520f)
    )

    fun searchOverlayExit() = fadeOut(
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
    ) + slideOutVertically(
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        targetOffsetY = { -it / 16 }
    ) + scaleOut(
        targetScale = 0.97f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
    )

    fun overlayEnter() = fadeIn(
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = Spring.StiffnessMediumLow)
    ) + scaleIn(
        initialScale = 0.92f,
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS)
    )

    fun overlayExit() = fadeOut(
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    ) + scaleOut(
        targetScale = 0.96f,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
    )

    fun bannerEnter() = fadeIn(
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
    ) + slideInVertically(
        animationSpec = spring(dampingRatio = SURFACE_SPRING_DAMPING, stiffness = SURFACE_SPRING_STIFFNESS),
        initialOffsetY = { -it }
    )

    fun bannerExit() = fadeOut(
        animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
    ) + slideOutVertically(
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        targetOffsetY = { -it }
    )
}
