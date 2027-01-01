package com.makkispacejam.fluxa

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.app.ForegroundServiceStartNotAllowedException
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import com.makkispacejam.fluxa.data.UserPreferences
import androidx.core.content.ContextCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.makkispacejam.fluxa.ui.components.system.OpeningSplash
import com.makkispacejam.fluxa.ui.screens.navigation.AppNavigation
import com.makkispacejam.fluxa.ui.theme.FluxaTheme

val pendingOpenPlayer = mutableStateOf(false)
val pendingOpenVideoId = mutableStateOf("")
val pendingOpenPlaylistUrl = mutableStateOf("")

class MainActivity : AppCompatActivity() {

    private var mediaController: MediaController? = null
    var isInPipMode by mutableStateOf(false)
        private set

    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }

        try {
            val serviceIntent = Intent(this, FluxaPlaybackService::class.java)
            startService(serviceIntent)

            val sessionToken = SessionToken(this, ComponentName(this, FluxaPlaybackService::class.java))
            val controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
            controllerFuture.addListener({
                mediaController = controllerFuture.get()
            }, MoreExecutors.directExecutor())

        } catch (e: ForegroundServiceStartNotAllowedException) {
            e.printStackTrace()
        } catch (e: SecurityException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            enableEdgeToEdge()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        setContent {
            val context = LocalContext.current
            val prefs = remember(context) { UserPreferences(context) }
            val themeMode = prefs.themeMode
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Dark -> true
                ThemeMode.Light -> false
            }

            FluxaTheme(
                darkTheme = isDark,
                dynamicColor = true,
                amoledMode = prefs.amoledMode
            ) {
                var showOpening by remember { mutableStateOf(!FluxaSession.isOpeningAnimationShown) }
                Box(modifier = Modifier.fillMaxSize()) {
                    if (showOpening) {
                        OpeningSplash(onFinished = { showOpening = false }, isDark = isDark)
                    } else {
                        AppNavigation()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        mediaController?.release()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    @OptIn(UnstableApi::class)
    override fun onResume() {
        super.onResume()
        FluxaPlaybackService.instance?.hidePopupOverlay()
        intent?.let { handleIntent(it) }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    private fun handleIntent(intent: Intent) {
        if (intent.getBooleanExtra("open_player", false)) {
            pendingOpenPlayer.value = true
        }
        if (intent.action == Intent.ACTION_VIEW) {
            val data = intent.data ?: return
            val listId = data.getQueryParameter("list")
            if (!listId.isNullOrBlank()) {
                pendingOpenPlaylistUrl.value = data.toString()
                intent.data = null
                return
            }
            val videoId = when {
                data.host.equals("youtu.be", ignoreCase = true) ->
                    data.path?.substringAfterLast("/")?.substringBefore("?") ?: ""
                data.host?.contains("youtube.com", ignoreCase = true) == true ->
                    data.getQueryParameter("v") ?: ""
                else -> ""
            }
            if (videoId.isNotBlank() && videoId.length in 4..20) {
                pendingOpenVideoId.value = videoId
                intent.data = null
            }
        }
    }
}



enum class ThemeMode(val titleRes: Int) {
    System(R.string.theme_system),
    Light(R.string.theme_light),
    Dark(R.string.theme_dark)
}
