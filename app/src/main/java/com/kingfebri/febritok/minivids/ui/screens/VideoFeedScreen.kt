package com.kingfebri.febritok.minivids.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.kingfebri.febritok.minivids.R
import com.kingfebri.febritok.minivids.data.model.MediaType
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
    onToggleFollowCreator: (String) -> Unit,
    onOpenComments: (VideoItem) -> Unit,
    onDismissComments: () -> Unit,
    onSendComment: (String) -> Unit,
    onOpenCreatorProfile: (String) -> Unit,
    onOpenOwnProfile: () -> Unit,
    onToggleSaveOffline: (VideoItem) -> Unit,
    onToggleMute: () -> Unit,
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
                isFollowingTab = uiState.activeFeedTab == FeedFilterTab.FOLLOWING,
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
                    val commentCount = uiState.commentCounts[video.id] ?: 0
                    val safeAuthor = video.displayAuthor
                    val safeTitle = video.displayTitle
                    val safeTag = video.displayTag
                    val isOwnAuthor = video.isLocal ||
                        (safeAuthor.isNotEmpty() && safeAuthor.equals(uiState.ownHandle, ignoreCase = true))
                    val isFollowed = safeAuthor.isNotEmpty() && safeAuthor.lowercase() in uiState.followedCreators

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MiniVidsColors.Background)
                            .then(
                                if (isDirectVideo) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (isActivePage) {
                                            val nowPlaying = onTogglePlayPause()
                                            lastTapWasPlay = nowPlaying
                                            showTapIndicator = true
                                        }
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

                        // Bottom legibility gradient (full width on direct video so WebView remains interactive)
                        if (isDirectVideo) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC000000))
                                        )
                                    )
                            )
                        }

                        // Playback error / buffering feedback for direct video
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

                        AnimatedVisibility(
                            visible = isActivePage && isDirectVideo && showTapIndicator && uiState.playbackError == null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x80000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (lastTapWasPlay) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        // Bottom-left creator, caption, tag, and audio info (zero YouTube or technical labels)
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, end = 88.dp, bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (safeAuthor.isNotEmpty()) {
                                Text(
                                    text = "@$safeAuthor",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        shadow = Shadow(Color(0xDD000000), Offset(0f, 1.5f), 4f)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onOpenCreatorProfile(safeAuthor) }
                                )
                            }

                            if (safeTitle.isNotEmpty()) {
                                Text(
                                    text = safeTitle,
                                    style = TextStyle(
                                        color = Color(0xF5FFFFFF),
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        shadow = Shadow(Color(0xDD000000), Offset(0f, 1f), 4f)
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (safeTag.isNotEmpty()) {
                                Text(
                                    text = "#$safeTag",
                                    style = TextStyle(
                                        color = Color(0xE0FFFFFF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 3f)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = video.displayAudioLabel,
                                    style = TextStyle(
                                        color = Color(0xE6FFFFFF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 3f)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Right-side modern short-video action rail
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(15.dp)
                        ) {
                            // 1. Creator Avatar with circular "+" follow badge
                            Box(
                                contentAlignment = Alignment.BottomCenter,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                ProfileAvatar(
                                    photoPath = uiState.profilePhotoPath,
                                    photoVersion = uiState.profilePhotoVersion,
                                    size = 48.dp,
                                    borderColor = Color.White,
                                    borderWidth = 1.5.dp,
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
                                            .size(21.dp)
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

                            // 2. Like button
                            FeedActionButton(
                                icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                label = if (isLiked) "1" else null,
                                tint = if (isLiked) MiniVidsColors.AccentRed else Color.White,
                                onClick = { onToggleLike(video) }
                            )

                            // 3. Comment button inside crisp circular frame
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onOpenComments(video) }
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x66121216))
                                        .border(1.2.dp, Color(0xCCFFFFFF), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChatBubble,
                                        contentDescription = "Komentar",
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                if (commentCount > 0) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCompactCount(commentCount),
                                        style = TextStyle(
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 3f)
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }

                            // 4. Bookmark / Save button
                            if (isDirectVideo && !video.isLocal && cacheProgress != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onToggleSaveOffline(video) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x70000000)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            progress = { cacheProgress },
                                            color = MiniVidsColors.AccentCyan,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Text(
                                        text = "${(cacheProgress * 100).toInt()}%",
                                        color = MiniVidsColors.AccentCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                FeedActionButton(
                                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    label = null,
                                    tint = if (isSaved) Color(0xFFFFD600) else Color.White,
                                    onClick = {
                                        if (isDirectVideo) onToggleSaveOffline(video)
                                        else onToggleLike(video)
                                    }
                                )
                            }

                            // 5. Share button
                            FeedActionButton(
                                icon = Icons.Rounded.Share,
                                label = null,
                                tint = Color.White,
                                onClick = { infoDialogVideo = video }
                            )

                            // 6. Optional mute toggle on direct video
                            if (isDirectVideo) {
                                IconButton(
                                    onClick = onToggleMute,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x55000000))
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isMuted) {
                                            Icons.AutoMirrored.Rounded.VolumeOff
                                        } else {
                                            Icons.AutoMirrored.Rounded.VolumeUp
                                        },
                                        contentDescription = if (uiState.isMuted) "Bunyikan" else "Bisukan",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // 7. Spinning circular audio/vinyl disc at bottom of right rail
                            SpinningAudioDisc(
                                isSpinning = isActivePage && (if (isDirectVideo) uiState.isPlaying else true),
                                onClick = {
                                    if (isDirectVideo) onToggleMute()
                                }
                            )
                        }
                    }
                }

                // Ultra-thin bottom progress line for direct ExoPlayer videos
                if (videos.firstOrNull { it.id == uiState.activeVideoId }?.mediaType == MediaType.DIRECT_VIDEO) {
                    LinearProgressIndicator(
                        progress = { playbackProgress },
                        color = MiniVidsColors.AccentRed,
                        trackColor = Color(0x33FFFFFF),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.BottomCenter)
                    )
                }
            }
        }

        // Top floating header scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x99000000), Color.Transparent)
                    )
                )
        )

        // Top Navigation Header: [LIVE]   Mengikuti | Untuk Anda   [Refresh] [Search]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: LIVE pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x66000000))
                        .border(0.8.dp, Color(0x66FFFFFF), RoundedCornerShape(8.dp))
                        .clickable { onOpenLive() }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MiniVidsColors.AccentRed)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                }

                // Center: Feed Tabs (Mengikuti | Untuk Anda)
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
                                    color = if (selected) Color.White else Color(0xB3FFFFFF),
                                    fontSize = if (selected) 15.sp else 14.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    shadow = Shadow(Color(0xAA000000), Offset(0f, 1f), 4f)
                                )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                            )
                        }
                    }
                }

                // Right: Refresh & Search icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (!uiState.isOnline) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "Offline",
                            tint = MiniVidsColors.AccentCyan,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(32.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Watermark "KING FEBRI" placed cleanly below top header left corner
            Text(
                text = stringResource(R.string.watermark_text),
                style = TextStyle(
                    color = MiniVidsColors.Watermark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                    shadow = Shadow(
                        color = Color(0xAA000000),
                        offset = Offset(1f, 1.5f),
                        blurRadius = 4f
                    )
                ),
                modifier = Modifier.padding(start = 16.dp, top = 2.dp)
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
            .border(1.dp, Color(0x55FFFFFF), CircleShape)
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
private fun FeedActionButton(
    icon: ImageVector,
    label: String?,
    tint: Color,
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
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(32.dp)
        )
        if (!label.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    shadow = Shadow(Color(0xCC000000), Offset(0f, 1f), 3f)
                ),
                maxLines = 1
            )
        }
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
    isFollowingTab: Boolean,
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
                    isFollowingTab -> "Belum ada video dari akun yang Anda ikuti.\nKetuk tombol + di foto kreator pada tab Untuk Anda."
                    isLoading -> "Memuat feed..."
                    isOffline -> "Sedang offline. Pilih video dari galeri untuk mulai menonton."
                    else -> "Tambahkan tautan sumber feed di Setelan atau pilih video dari galeri."
                },
                color = MiniVidsColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            if (isFollowingTab) {
                Button(
                    onClick = onSwitchToForYou,
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Lihat Untuk Anda", fontWeight = FontWeight.Bold)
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

private fun formatCompactCount(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
        value >= 1_000 -> String.format("%.1fK", value / 1_000f)
        else -> value.toString()
    }
}
