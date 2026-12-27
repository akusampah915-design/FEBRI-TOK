package com.kingfebri.febritok.minivids.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.roundToInt
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.kingfebri.febritok.minivids.R
import com.kingfebri.febritok.minivids.data.model.MediaType
import com.kingfebri.febritok.minivids.data.model.VideoEngagementGenerator
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.FeedFilterTab
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.components.CommentsBottomSheet
import com.kingfebri.febritok.minivids.ui.components.ProfileAvatar
import com.kingfebri.febritok.minivids.ui.components.WebMediaPlayer
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoFeedScreen(
    uiState: MainUiState,
    exoPlayer: ExoPlayer,
    onPageActive: (VideoItem, VideoItem?) -> Unit,
    onTargetPageConsumed: () -> Unit,
    onTogglePlayPause: () -> Boolean,
    onToggleLike: (VideoItem) -> Unit,
    onDoubleTapLike: (VideoItem) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onOpenComments: (VideoItem) -> Unit,
    onDismissComments: () -> Unit,
    onSendComment: (String) -> Unit,
    onOpenCreatorProfile: (String) -> Unit,
    onOpenOwnProfile: () -> Unit,
    onToggleSaveOffline: (VideoItem) -> Unit,
    onToggleMute: () -> Unit,
    onCyclePlaybackSpeed: () -> Unit,
    onSelectFeedTab: (FeedFilterTab) -> Unit,
    onOpenLive: () -> Unit,
    onOpenSearch: () -> Unit,
    onRefresh: () -> Unit,
    onPickGalleryVideo: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videos = uiState.displayedFeedVideos
    var infoDialogVideo by remember { mutableStateOf<VideoItem?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
    ) {
        if (videos.isEmpty()) {
            EmptyFeedState(
                activeTab = uiState.activeFeedTab,
                hasSources = uiState.hasActiveSources,
                isLoading = uiState.isLoading,
                isOffline = !uiState.isOnline,
                onSwitchToForYou = { onSelectFeedTab(FeedFilterTab.FOR_YOU) },
                onRefresh = onRefresh,
                onPickGalleryVideo = onPickGalleryVideo,
                onOpenSettings = onOpenSettings,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            key(uiState.activeFeedTab) {
                val pagerState = rememberPagerState(pageCount = { videos.size })
                var showTapIndicator by remember { mutableStateOf(false) }
                var lastTapWasPlay by remember { mutableStateOf(true) }
                var playbackProgress by remember { mutableFloatStateOf(0f) }

                LaunchedEffect(uiState.targetPageIndex, videos.size) {
                    val target = uiState.targetPageIndex
                    if (target != null && target in videos.indices) {
                        pagerState.scrollToPage(target)
                        onTargetPageConsumed()
                    }
                }

                LaunchedEffect(pagerState.settledPage, videos) {
                    val index = pagerState.settledPage.coerceIn(0, videos.lastIndex)
                    val current = videos[index]
                    val next = videos.getOrNull(index + 1)
                    playbackProgress = 0f
                    onPageActive(current, next)
                }

                LaunchedEffect(exoPlayer, uiState.isPlaying, uiState.activeVideoId) {
                    while (true) {
                        val active = videos.firstOrNull { it.id == uiState.activeVideoId }
                        playbackProgress = if (active?.mediaType == MediaType.DIRECT_VIDEO) {
                            val duration = exoPlayer.duration
                            val position = exoPlayer.currentPosition
                            if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
                        } else {
                            0f
                        }
                        delay(200)
                    }
                }

                LaunchedEffect(showTapIndicator, lastTapWasPlay) {
                    if (showTapIndicator && lastTapWasPlay) {
                        delay(700)
                        showTapIndicator = false
                    }
                }

                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 0, // Light RAM footprint on vivo Y18
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val video = videos[page]
                    val isActivePage = page == pagerState.settledPage
                    val isDirectVideo = video.mediaType == MediaType.DIRECT_VIDEO
                    val isLiked = video.id in uiState.likedIds
                    val isSaved = video.id in uiState.savedOfflineIds || video.videoUrl in uiState.cachedVideoUrls
                    val cacheProgress = uiState.cachingProgress[video.id]
                    val safeAuthor = video.displayAuthor
                    val safeTitle = video.displayTitle
                    val isOwnAuthor = video.isLocal ||
                        (safeAuthor.isNotEmpty() && safeAuthor.equals(uiState.ownHandle, ignoreCase = true))
                    val isFollowed = safeAuthor.isNotEmpty() && safeAuthor.lowercase() in uiState.followedCreators

                    // Deterministic random engagement counts per video ID (consistent across scrolls)
                    val engagement = remember(video.id, video.videoUrl) {
                        VideoEngagementGenerator.forVideo(video)
                    }
                    val displayLikes = engagement.likes + (if (isLiked) 1 else 0)
                    val realExtraComments = uiState.commentCounts[video.id] ?: 0
                    val displayComments = engagement.comments + realExtraComments
                    val displayBookmarks = engagement.bookmarks + (if (isSaved) 1 else 0)
                    val displayShares = engagement.shares

                    val tapHearts = remember(video.id) { mutableStateListOf<TapHeartEvent>() }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    ) {
                        // Video Viewport with single-tap pause/play & double-tap heart burst
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MiniVidsColors.Background)
                                .then(
                                    if (isDirectVideo) {
                                        Modifier.pointerInput(video.id, isActivePage) {
                                            detectTapGestures(
                                                onTap = {
                                                    if (isActivePage) {
                                                        val nowPlaying = onTogglePlayPause()
                                                        lastTapWasPlay = nowPlaying
                                                        showTapIndicator = true
                                                    }
                                                },
                                                onDoubleTap = { touchOffset ->
                                                    if (isActivePage) {
                                                        tapHearts.add(
                                                            TapHeartEvent(
                                                                id = System.nanoTime(),
                                                                offset = touchOffset,
                                                                rotationDeg = (-18..18).random().toFloat()
                                                            )
                                                        )
                                                        if (tapHearts.size > 6) {
                                                            tapHearts.removeAt(0)
                                                        }
                                                        onDoubleTapLike(video)
                                                    }
                                                }
                                            )
                                        }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (isActivePage) {
                                when (video.mediaType) {
                                    MediaType.DIRECT_VIDEO -> {
                                        AndroidView(
                                            factory = { ctx ->
                                                PlayerView(ctx).apply {
                                                    useController = false
                                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                                    keepScreenOn = true
                                                    player = exoPlayer
                                                }
                                            },
                                            update = { view ->
                                                if (view.player !== exoPlayer) {
                                                    view.player = exoPlayer
                                                }
                                            },
                                            onRelease = { view ->
                                                view.player = null
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    MediaType.YOUTUBE, MediaType.WEB_FALLBACK -> {
                                        key(video.id) {
                                            WebMediaPlayer(
                                                url = video.videoUrl,
                                                mediaType = video.mediaType,
                                                youtubeId = video.youtubeId,
                                                isMuted = uiState.isMuted,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color(0xFF0A0A0D), Color(0xFF141418), Color(0xFF08080A))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = Color(0x28FFFFFF),
                                        modifier = Modifier.size(56.dp)
                                    )
                                }
                            }

                            // Playback error / buffering feedback
                            if (isActivePage && isDirectVideo && uiState.playbackError != null) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 32.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xCC121214))
                                        .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(16.dp))
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.playbackError,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    TextButton(onClick = { onTogglePlayPause() }) {
                                        Text("Coba Lagi", color = MiniVidsColors.AccentRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (isActivePage && isDirectVideo && uiState.isBuffering) {
                                CircularProgressIndicator(
                                    color = Color(0xCCFFFFFF),
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(36.dp)
                                )
                            }

                            TapPlaybackIndicator(
                                visible = isActivePage && isDirectVideo && showTapIndicator && uiState.playbackError == null,
                                isPlayingIcon = lastTapWasPlay,
                                modifier = Modifier.align(Alignment.Center)
                            )

                            // Double-tap animated heart burst at exact touch position
                            tapHearts.forEach { heart ->
                                key(heart.id) {
                                    DoubleTapHeartPop(
                                        event = heart,
                                        onFinished = { tapHearts.remove(heart) }
                                    )
                                }
                            }

                            // Right-side vertical action rail matching reference order & style
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // 1. Subtle circular badge above avatar (shuffle/refresh feed)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x55000000))
                                        .border(0.6.dp, Color(0x44FFFFFF), CircleShape)
                                        .clickable { onRefresh() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.isLoading) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = "Acak Feed",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // 2. Creator circular avatar with red "+" follow badge
                                Box(
                                    contentAlignment = Alignment.BottomCenter,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    ProfileAvatar(
                                        photoPath = uiState.profilePhotoPath,
                                        photoVersion = uiState.profilePhotoVersion,
                                        size = 48.dp,
                                        borderColor = MiniVidsColors.AccentCyan,
                                        borderWidth = 1.6.dp,
                                        useCustomPhoto = isOwnAuthor,
                                        onClick = {
                                            if (isOwnAuthor) onOpenOwnProfile()
                                            else onOpenCreatorProfile(safeAuthor.ifEmpty { uiState.ownHandle })
                                        }
                                    )
                                    if (!isOwnAuthor && safeAuthor.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .offset(y = 9.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(if (isFollowed) Color.White else MiniVidsColors.AccentRed)
                                                .border(1.2.dp, Color.Black, CircleShape)
                                                .clickable { onToggleFollowCreator(safeAuthor) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isFollowed) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = if (isFollowed) "Mengikuti" else "Ikuti",
                                                tint = if (isFollowed) MiniVidsColors.AccentRed else Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                // 3. Like button (solid heart) + random Indonesian count ("16 rb")
                                RailCountButton(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Suka",
                                            tint = if (isLiked) MiniVidsColors.AccentRed else Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    },
                                    label = VideoEngagementGenerator.formatShortLikes(displayLikes),
                                    onClick = { onToggleLike(video) }
                                )

                                // 4. Comment button (speech bubble with 3 dots) + random count ("105")
                                RailCountButton(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = "Komentar",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    },
                                    label = VideoEngagementGenerator.formatDotCount(displayComments),
                                    onClick = { onOpenComments(video) }
                                )

                                // 5. Bookmark / Save button + random count ("2.672")
                                if (isDirectVideo && !video.isLocal && cacheProgress != null) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.clickable { onToggleSaveOffline(video) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x70000000)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                progress = { cacheProgress },
                                                color = MiniVidsColors.AccentCyan,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Text(
                                            text = "${(cacheProgress * 100).toInt()}%",
                                            style = railCountTextStyle(),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                } else {
                                    RailCountButton(
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Bookmark,
                                                contentDescription = "Simpan",
                                                tint = if (isSaved) Color(0xFFFFD600) else Color.White,
                                                modifier = Modifier.size(33.dp)
                                            )
                                        },
                                        label = VideoEngagementGenerator.formatDotCount(displayBookmarks),
                                        onClick = {
                                            if (isDirectVideo) onToggleSaveOffline(video)
                                            else onToggleLike(video)
                                        }
                                    )
                                }

                                // 6. Share button (curved forward arrow) + random count ("2.896")
                                RailCountButton(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Reply,
                                            contentDescription = "Bagikan",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .graphicsLayer { scaleX = -1f }
                                        )
                                    },
                                    label = VideoEngagementGenerator.formatDotCount(displayShares),
                                    onClick = { infoDialogVideo = video }
                                )
                            }
                        }

                        // Thin playback progress bar directly above bottom info strip
                        if (isDirectVideo) {
                            LinearProgressIndicator(
                                progress = { playbackProgress },
                                color = MiniVidsColors.AccentRed,
                                trackColor = Color(0x33FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.8.dp)
                            )
                        }

                        // Clean dark creator + audio strip (matches reference bottom strip above nav bar)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black)
                                .padding(start = 14.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (safeAuthor.isNotEmpty()) {
                                        Text(
                                            text = safeAuthor,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onOpenCreatorProfile(safeAuthor) }
                                        )
                                    } else {
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    if (isDirectVideo) {
                                        // Quick Mute/Unmute pill
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (uiState.isMuted) Color(0x55FF2B55) else Color(0x33FFFFFF))
                                                .border(
                                                    width = 0.6.dp,
                                                    color = if (uiState.isMuted) MiniVidsColors.AccentRed else Color(0x44FFFFFF),
                                                    shape = RoundedCornerShape(50)
                                                )
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = onToggleMute
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (uiState.isMuted) {
                                                    Icons.AutoMirrored.Rounded.VolumeOff
                                                } else {
                                                    Icons.AutoMirrored.Rounded.VolumeUp
                                                },
                                                contentDescription = if (uiState.isMuted) "Aktifkan suara" else "Bisukan",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }

                                        // Quick Playback Speed pill (0.75x / 1x / 1.5x / 2x)
                                        val speedLabel = if (uiState.playbackSpeed == 1.0f) {
                                            "1x"
                                        } else {
                                            "${uiState.playbackSpeed.toString().removeSuffix(".0")}x"
                                        }
                                        val isCustomSpeed = uiState.playbackSpeed != 1.0f
                                        Text(
                                            text = speedLabel,
                                            color = if (isCustomSpeed) MiniVidsColors.AccentCyan else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (isCustomSpeed) Color(0x3325F4EE) else Color(0x33FFFFFF))
                                                .border(
                                                    width = 0.6.dp,
                                                    color = if (isCustomSpeed) MiniVidsColors.AccentCyan else Color(0x44FFFFFF),
                                                    shape = RoundedCornerShape(50)
                                                )
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = onCyclePlaybackSpeed
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (safeTitle.isNotEmpty()) {
                                    Text(
                                        text = safeTitle,
                                        color = Color(0xE0FFFFFF),
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = video.displayAudioLabel,
                                        color = Color(0xE6FFFFFF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Spinning circular audio/vinyl disc at bottom-right
                            SpinningAudioDisc(
                                isSpinning = isActivePage && (if (isDirectVideo) uiState.isPlaying else true),
                                onClick = {
                                    if (isDirectVideo) onToggleMute()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Top soft gradient scrim for crisp tab legibility over bright videos
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x99000000), Color.Transparent)
                    )
                )
        )

        // Exact Reference Top Header: [LIVE]   Teman | Mengikuti | Saran   [Search]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: TV-styled LIVE badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.3.dp, Color.White, RoundedCornerShape(6.dp))
                        .background(Color(0x44000000))
                        .clickable { onOpenLive() }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LIVE",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 3f)
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Center: Horizontal tabs matching reference (Teman | Mengikuti | Saran)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FeedFilterTab.entries.forEach { tab ->
                        val selected = uiState.activeFeedTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectFeedTab(tab) }
                        ) {
                            Text(
                                text = tab.label,
                                style = TextStyle(
                                    color = if (selected) Color.White else Color(0xCCFFFFFF),
                                    fontSize = if (selected) 16.sp else 15.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 4f)
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(1.5.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                            )
                        }
                    }
                }

                // Right: Offline badge (when offline) + Search icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!uiState.isOnline) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "Offline",
                            tint = MiniVidsColors.AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari",
                            tint = Color.White,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }

            // Watermark "KING FEBRI" kept neat & unobtrusive below top-left header
            Text(
                text = stringResource(R.string.watermark_text),
                style = TextStyle(
                    color = MiniVidsColors.Watermark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                    shadow = Shadow(
                        color = Color(0xBB000000),
                        offset = Offset(1f, 1.5f),
                        blurRadius = 4f
                    )
                ),
                modifier = Modifier.padding(start = 14.dp, top = 0.dp)
            )
        }
    }

    if (uiState.commentsSheetVideo != null) {
        CommentsBottomSheet(
            comments = uiState.activeComments,
            isFirebaseReady = uiState.isFirebaseConfigured,
            isOnline = uiState.isOnline,
            isSignedIn = uiState.authUser != null,
            isSending = uiState.isSendingComment,
            errorNote = uiState.commentErrorNote,
            profilePhotoPath = uiState.profilePhotoPath,
            profilePhotoVersion = uiState.profilePhotoVersion,
            onDismiss = onDismissComments,
            onSendComment = onSendComment,
            onOpenProfileOrLogin = onOpenOwnProfile
        )
    }

    infoDialogVideo?.let { video ->
        val hasWebLink = video.videoUrl.startsWith("http://") || video.videoUrl.startsWith("https://")
        VideoShareDialog(
            video = video,
            hasWebLink = hasWebLink,
            onDismiss = { infoDialogVideo = null },
            onCopyLink = {
                if (hasWebLink) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("FEBRI TOK", video.videoUrl))
                    onShowMessage("Tautan disalin")
                }
                infoDialogVideo = null
            },
            onShareLink = {
                val safeTitle = video.displayTitle.ifEmpty { "FEBRI TOK" }
                val safeAuthor = video.displayAuthor
                val header = if (safeAuthor.isNotEmpty()) "$safeTitle — @$safeAuthor" else safeTitle
                val shareBody = if (hasWebLink) "$header\n${video.videoUrl}" else "$header di FEBRI TOK"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, safeTitle)
                    putExtra(Intent.EXTRA_TEXT, shareBody)
                }
                context.startActivity(Intent.createChooser(intent, "Bagikan"))
                infoDialogVideo = null
            }
        )
    }
}

private data class TapHeartEvent(
    val id: Long,
    val offset: Offset,
    val rotationDeg: Float
)

@Composable
private fun DoubleTapHeartPop(
    event: TapHeartEvent,
    onFinished: () -> Unit
) {
    val scale = remember(event.id) { Animatable(0.35f) }
    val alpha = remember(event.id) { Animatable(1f) }
    val lift = remember(event.id) { Animatable(0f) }
    val halfHeartPx = with(LocalDensity.current) { 44.dp.toPx() }

    LaunchedEffect(event.id) {
        scale.animateTo(1.25f, animationSpec = tween(durationMillis = 160))
        scale.animateTo(1.0f, animationSpec = tween(durationMillis = 100))
        lift.animateTo(-72f, animationSpec = tween(durationMillis = 420))
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 240))
        onFinished()
    }

    Icon(
        imageVector = Icons.Rounded.Favorite,
        contentDescription = null,
        tint = MiniVidsColors.AccentRed,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (event.offset.x - halfHeartPx).roundToInt(),
                    y = (event.offset.y - halfHeartPx + lift.value).roundToInt()
                )
            }
            .size(88.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = event.rotationDeg
                this.alpha = alpha.value
            }
    )
}

@Composable
private fun TapPlaybackIndicator(
    visible: Boolean,
    isPlayingIcon: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0x80000000)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlayingIcon) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@Composable
private fun RailCountButton(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    ) {
        icon()
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = railCountTextStyle(),
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun railCountTextStyle(): TextStyle = TextStyle(
    color = Color.White,
    fontSize = 12.sp,
    fontWeight = FontWeight.Bold,
    shadow = Shadow(
        color = Color(0xDD000000),
        offset = Offset(0f, 1.5f),
        blurRadius = 4f
    )
)

@Composable
private fun SpinningAudioDisc(
    isSpinning: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "audioDisc")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discRotation"
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF3A3A42), Color(0xFF121215), Color(0xFF28282E))
                )
            )
            .border(1.2.dp, Color(0x66FFFFFF), CircleShape)
            .rotate(if (isSpinning) rotation else 0f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_logo_febri_tok),
            contentDescription = "Audio",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(0.8.dp, Color(0x88FFFFFF), CircleShape)
        )
    }
}

@Composable
private fun VideoShareDialog(
    video: VideoItem,
    hasWebLink: Boolean,
    onDismiss: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit
) {
    val safeTitle = video.displayTitle.ifEmpty { "FEBRI TOK" }
    val safeAuthor = video.displayAuthor
    val safeTag = video.displayTag

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MiniVidsColors.SurfaceElevated,
        titleContentColor = MiniVidsColors.TextPrimary,
        textContentColor = MiniVidsColors.TextSecondary,
        title = {
            Text(
                text = "Bagikan",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = safeTitle, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                val metaLine = buildString {
                    if (safeAuthor.isNotEmpty()) append("@$safeAuthor")
                    if (safeTag.isNotEmpty()) {
                        if (isNotEmpty()) append("  •  ")
                        append("#$safeTag")
                    }
                }
                if (metaLine.isNotEmpty()) {
                    Text(text = metaLine, fontSize = 12.sp)
                }
                if (hasWebLink) {
                    Text(
                        text = video.videoUrl,
                        fontSize = 11.sp,
                        color = MiniVidsColors.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MiniVidsColors.Background)
                            .padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onShareLink,
                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bagikan")
            }
        },
        dismissButton = {
            Row {
                if (hasWebLink) {
                    TextButton(onClick = onCopyLink) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = MiniVidsColors.AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salin", color = MiniVidsColors.AccentCyan)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Tutup", color = MiniVidsColors.TextSecondary)
                }
            }
        }
    )
}

@Composable
private fun EmptyFeedState(
    activeTab: FeedFilterTab,
    hasSources: Boolean,
    isLoading: Boolean,
    isOffline: Boolean,
    onSwitchToForYou: () -> Unit,
    onRefresh: () -> Unit,
    onPickGalleryVideo: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                contentDescription = "FEBRI TOK",
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, MiniVidsColors.Border, RoundedCornerShape(22.dp))
            )

            Text(
                text = stringResource(R.string.app_name),
                color = MiniVidsColors.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = when {
                    activeTab == FeedFilterTab.FOLLOWING ->
                        "Belum ada video dari akun yang Anda ikuti.\nKetuk tombol + di foto kreator pada tab Saran."
                    activeTab == FeedFilterTab.FRIENDS ->
                        "Belum ada video di tab Teman.\nSukai atau ikuti kreator dari tab Saran."
                    isLoading -> "Memuat feed..."
                    isOffline -> "Sedang offline. Pilih video dari galeri untuk mulai menonton."
                    else -> "Tambahkan tautan sumber feed di Setelan atau pilih video dari galeri."
                },
                color = MiniVidsColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            if (activeTab != FeedFilterTab.FOR_YOU) {
                Button(
                    onClick = onSwitchToForYou,
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Lihat Saran", fontWeight = FontWeight.Bold)
                }
            } else if (isLoading) {
                CircularProgressIndicator(color = MiniVidsColors.AccentRed, strokeWidth = 3.dp)
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onPickGalleryVideo,
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(0.72f)
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pilih Video", fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Setelan", color = Color.White)
                    }

                    if (hasSources) {
                        OutlinedButton(
                            onClick = onRefresh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Muat Ulang", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
