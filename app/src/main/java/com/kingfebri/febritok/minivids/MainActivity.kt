package com.kingfebri.febritok.minivids

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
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
import com.kingfebri.febritok.minivids.ui.components.FeedSearchOverlay
import com.kingfebri.febritok.minivids.ui.screens.ChatScreen
import com.kingfebri.febritok.minivids.ui.screens.LiveTvScreen
import com.kingfebri.febritok.minivids.ui.screens.ProfileScreen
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
                FebriTokRoot()
            }
        }
    }
}

@Composable
private fun FebriTokRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val activityContext = LocalContext.current
    var transientMessage by remember { mutableStateOf<String?>(null) }

    // Gallery video picker (zero technical labels exposed)
    val galleryVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addGalleryVideos(uris)
        }
    }

    // Profile photo picker from phone gallery
    val profilePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfilePhoto(uri)
        }
    }

    // Cover photo picker from phone gallery
    val coverPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCoverPhoto(uri)
        }
    }

    // Custom profile wallpaper picker from phone gallery
    val profileWallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateProfileWallpaper(uri)
        }
    }

    val openGalleryVideoPicker = {
        try {
            galleryVideoPicker.launch(arrayOf("video/*"))
        } catch (_: Exception) {
            transientMessage = "Galeri tidak dapat dibuka"
        }
    }

    val openProfilePhotoPicker = {
        try {
            profilePhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: Exception) {
            transientMessage = "Galeri foto tidak dapat dibuka"
        }
    }

    val openCoverPhotoPicker = {
        try {
            coverPhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: Exception) {
            transientMessage = "Galeri foto tidak dapat dibuka"
        }
    }

    val openWallpaperPicker = {
        try {
            profileWallpaperPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: Exception) {
            transientMessage = "Galeri gambar tidak dapat dibuka"
        }
    }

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
            delay(2_400)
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
                            onDoubleTapLike = { viewModel.likeVideoFromDoubleTap(it) },
                            onToggleFollowCreator = { viewModel.toggleFollowCreator(it) },
                            onOpenComments = { viewModel.openCommentsSheet(it) },
                            onDismissComments = { viewModel.closeCommentsSheet() },
                            onSendComment = { viewModel.sendComment(it) },
                            onOpenCreatorProfile = { viewModel.openCreatorProfile(it) },
                            onOpenOwnProfile = { viewModel.selectTab(AppTab.PROFILE) },
                            onToggleSaveOffline = { viewModel.toggleSaveOffline(it) },
                            onToggleMute = { viewModel.toggleMute() },
                            onCyclePlaybackSpeed = { viewModel.cyclePlaybackSpeed() },
                            onSelectFeedTab = { viewModel.selectFeedTab(it) },
                            onOpenLive = { viewModel.openLiveScreen() },
                            onOpenSearch = { viewModel.openSearch() },
                            onRefresh = { viewModel.refreshVideos(showSuccessToast = true, shuffle = true) },
                            onPickGalleryVideo = openGalleryVideoPicker,
                            onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                            onShowMessage = { transientMessage = it }
                        )
                    }

                    AppTab.CHAT -> {
                        ChatScreen(
                            uiState = uiState,
                            onOpenThread = { viewModel.openChatThread(it) },
                            onCloseThread = { viewModel.closeChatThread() },
                            onSendMessage = { viewModel.sendChatMessage(it) },
                            onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) }
                        )
                    }

                    AppTab.FAVORITES -> {
                        VideoListScreen(
                            title = "Toko",
                            subtitle = "Koleksi favorit Anda",
                            emptyMessage = "Belum ada video di koleksi.\nKetuk ikon hati di feed.",
                            videos = uiState.favoriteVideos,
                            likedIds = uiState.likedIds,
                            isOfflineTab = false,
                            cacheSizeBytes = uiState.cacheSizeBytes,
                            onPlayVideo = { viewModel.openVideoInFeed(it) },
                            onToggleLike = { viewModel.toggleLike(it) },
                            onToggleOffline = { viewModel.toggleSaveOffline(it) }
                        )
                    }

                    AppTab.PROFILE -> {
                        ProfileScreen(
                            uiState = uiState,
                            onPickProfilePhoto = openProfilePhotoPicker,
                            onPickCoverPhoto = openCoverPhotoPicker,
                            onPickWallpaper = openWallpaperPicker,
                            onClearWallpaper = { viewModel.clearProfileWallpaper() },
                            onSelectTheme = { viewModel.selectProfileTheme(it) },
                            onRandomizeTheme = { viewModel.randomizeProfileTheme() },
                            onPickGalleryVideo = openGalleryVideoPicker,
                            onSaveBio = { viewModel.updateProfileBio(it) },
                            onToggleFollowCreator = { viewModel.toggleFollowCreator(it) },
                            onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                            onBackFromCreator = {
                                viewModel.closeCreatorProfileToOwn()
                                viewModel.selectTab(AppTab.HOME)
                            },
                            onPlayVideo = { viewModel.openVideoInFeed(it) },
                            onTogglePinVideo = { viewModel.togglePinVideo(it) },
                            onRemoveVideo = { viewModel.toggleSaveOffline(it) }
                        )
                    }

                    AppTab.SETTINGS -> {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { viewModel.selectTab(AppTab.PROFILE) },
                            onAddSource = { url, hName, hVal ->
                                viewModel.addFeedSource(url, hName, hVal)
                            },
                            onToggleSource = { viewModel.toggleFeedSource(it) },
                            onRemoveSource = { viewModel.removeFeedSource(it) },
                            onRefreshAndShuffle = {
                                viewModel.refreshVideos(showSuccessToast = true, shuffle = true)
                            },
                            onPickGalleryVideo = openGalleryVideoPicker,
                            onSignInWithGoogle = { viewModel.signInWithGoogle(activityContext) },
                            onSignOut = { viewModel.signOut() },
                            onSaveGoogleClientId = { viewModel.updateGoogleWebClientId(it) },
                            onToggleMute = { viewModel.toggleMute() },
                            onClearCache = { viewModel.clearAllCache() }
                        )
                    }
                }
            }

            BottomNavBar(
                currentTab = uiState.currentTab,
                onSelectTab = { viewModel.selectTab(it) },
                onPickGalleryVideo = openGalleryVideoPicker,
                inboxBadgeCount = uiState.chatThreads.size.takeIf { uiState.isFirebaseConfigured } ?: 0
            )
        }

        if (uiState.isLiveScreenOpen) {
            LiveTvScreen(
                uiState = uiState,
                exoPlayer = viewModel.exoPlayer,
                onCloseScreen = { viewModel.closeLiveScreen() },
                onSelectLiveItem = { viewModel.selectLiveItem(it) },
                onCloseActivePlayer = { viewModel.closeActiveLivePlayer() },
                onOpenLiveUrl = { url, label -> viewModel.saveAndOpenLiveUrl(url, label) },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (uiState.isSearchOpen) {
            FeedSearchOverlay(
                query = uiState.searchQuery,
                results = uiState.searchResults,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onSelectVideo = { viewModel.openSearchResult(it) },
                onClose = { viewModel.closeSearch() },
                modifier = Modifier.fillMaxSize()
            )
        }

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
