package com.kingfebri.febritok.minivids

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kingfebri.febritok.minivids.ui.AppTab
import com.kingfebri.febritok.minivids.ui.MainViewModel
import com.kingfebri.febritok.minivids.ui.components.BottomNavBar
import com.kingfebri.febritok.minivids.ui.screens.SettingsScreen
import com.kingfebri.febritok.minivids.ui.screens.VideoFeedScreen
import com.kingfebri.febritok.minivids.ui.screens.VideoListScreen
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        setContent {
            MiniVidsTheme {
                MiniVidsRoot()
            }
        }
    }
}

@Composable
private fun MiniVidsRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var transientMessage by remember { mutableStateOf<String?>(null) }

    // Pause/resume single ExoPlayer safely with Activity lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> viewModel.pausePlayback()
                Lifecycle.Event.ON_RESUME -> viewModel.resumeIfOnHome()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            transientMessage = msg
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(transientMessage) {
        if (transientMessage != null) {
            delay(2_600)
            transientMessage = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (uiState.currentTab) {
                    AppTab.HOME -> {
                        VideoFeedScreen(
                            uiState = uiState,
                            exoPlayer = viewModel.exoPlayer,
                            onPageActive = { current, next -> viewModel.playVideoAt(current, next) },
                            onTargetPageConsumed = { viewModel.consumeTargetPageIndex() },
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onToggleLike = { viewModel.toggleLike(it) },
                            onToggleSaveOffline = { viewModel.toggleSaveOffline(it) },
                            onToggleMute = { viewModel.toggleMute() },
                            onRefresh = { viewModel.refreshVideos(showSuccessToast = true) },
                            onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                            onShowMessage = { transientMessage = it }
                        )
                    }

                    AppTab.OFFLINE -> {
                        VideoListScreen(
                            title = "Offline & Cache",
                            subtitle = "${uiState.offlineVideos.size} video tersimpan di memori internal",
                            emptyMessage = "Belum ada video di cache offline.\nPutar video saat online atau tekan tombol Offline untuk menyimpannya.",
                            videos = uiState.offlineVideos,
                            likedIds = uiState.likedIds,
                            cachedUrls = uiState.cachedVideoUrls,
                            isOfflineTab = true,
                            cacheSizeBytes = uiState.cacheSizeBytes,
                            onPlayVideo = { viewModel.openVideoInFeed(it) },
                            onToggleLike = { viewModel.toggleLike(it) },
                            onToggleOffline = { viewModel.toggleSaveOffline(it) }
                        )
                    }

                    AppTab.FAVORITES -> {
                        VideoListScreen(
                            title = "Favorit",
                            subtitle = "${uiState.favoriteVideos.size} video disukai secara lokal",
                            emptyMessage = "Belum ada video favorit.\nTekan ikon hati pada video yang kamu suka.",
                            videos = uiState.favoriteVideos,
                            likedIds = uiState.likedIds,
                            cachedUrls = uiState.cachedVideoUrls,
                            isOfflineTab = false,
                            cacheSizeBytes = uiState.cacheSizeBytes,
                            onPlayVideo = { viewModel.openVideoInFeed(it) },
                            onToggleLike = { viewModel.toggleLike(it) },
                            onToggleOffline = { viewModel.toggleSaveOffline(it) }
                        )
                    }

                    AppTab.SETTINGS -> {
                        SettingsScreen(
                            uiState = uiState,
                            onSaveApiUrl = { viewModel.updateApiUrlAndRefresh(it) },
                            onRefresh = { viewModel.refreshVideos(showSuccessToast = true) },
                            onToggleMute = { viewModel.toggleMute() },
                            onClearCache = { viewModel.clearAllCache() }
                        )
                    }
                }
            }

            BottomNavBar(
                currentTab = uiState.currentTab,
                onSelectTab = { viewModel.selectTab(it) }
            )
        }

        // Compact floating feedback toast above bottom bar
        AnimatedVisibility(
            visible = transientMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 84.dp)
        ) {
            transientMessage?.let { msg ->
                Text(
                    text = msg,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xE61C1C20))
                        .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}
