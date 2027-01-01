package com.makkispacejam.fluxa.ui.components.system

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.makkispacejam.fluxa.FluxaSession
import com.makkispacejam.fluxa.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun OpeningSplash(onFinished: () -> Unit, isDark: Boolean = false) {
    val density = LocalDensity.current
    val logoShiftStart = remember(density) { with(density) { 18.dp.toPx() } }
    val letterShiftStart = remember(density) { with(density) { 14.dp.toPx() } }

    val appName = stringResource(R.string.app_name)
    val letters = remember(appName) { appName.toList() }
    val brandFont = remember { FontFamily(Font(R.font.righteous)) }

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.35f) }
    val logoShift = remember { Animatable(logoShiftStart) }
    val iconColorProgress = remember { Animatable(0f) }
    val letterProgress = remember(letters) { letters.map { Animatable(0f) } }
    val letterColorProgress = remember(letters) { letters.map { Animatable(0f) } }
    val containerScale = remember { Animatable(1f) }
    val screenAlpha = remember { Animatable(1f) }
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    LaunchedEffect(Unit) {
        FluxaSession.isOpeningAnimationShown = true
        FluxaSession.shouldAnimateHomeLogo = true

        launch { logoAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing)) }
        launch { logoShift.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }
        launch { iconColorProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
        launch {
            delay(200.milliseconds)
            letterProgress.forEachIndexed { index, progress ->
                launch {
                    delay((index * 45L).milliseconds)
                    progress.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
                }
                launch {
                    delay((index * 45L + 60L).milliseconds)
                    letterColorProgress[index].animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                }
            }
        }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow)
            )
        }

        delay(1050.milliseconds)

        launch { iconColorProgress.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
        letterColorProgress.forEach { progress ->
            launch { progress.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
        }
        delay(430.milliseconds)

        launch { logoAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing)) }
        letterProgress.forEach { progress ->
            launch { progress.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
        }
        launch { containerScale.animateTo(1.14f, tween(320, easing = FastOutSlowInEasing)) }
        delay(300.milliseconds)

        screenAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .graphicsLayer {
                alpha = screenAlpha.value
                colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(if (isDark) 0.88f else 0.96f) })
            },
        contentAlignment = Alignment.Center
    ) {
        if (!isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.12f))
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = containerScale.value
                scaleY = containerScale.value
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.fluxa_icon),
                contentDescription = null,
                tint = lerp(primaryColor, tertiaryColor, iconColorProgress.value),
                modifier = Modifier
                    .size(112.dp)
                    .graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        translationY = logoShift.value
                    }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                letters.forEachIndexed { index, char ->
                    val progress = letterProgress[index]
                    val endColor = lerp(
                        primaryColor,
                        tertiaryColor,
                        if (letters.size > 1) index / (letters.size - 1f) else 0f
                    )
                    val letterColor = lerp(primaryColor, endColor, letterColorProgress[index].value)
                    Text(
                        text = char.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontFamily = brandFont,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 1.5.sp,
                        color = letterColor,
                        modifier = Modifier.graphicsLayer {
                            alpha = progress.value
                            translationY = (1f - progress.value) * letterShiftStart
                        }
                    )
                }
            }
        }
    }
}
