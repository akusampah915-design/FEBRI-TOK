package com.kingfebri.febritok.minivids.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.MainUiState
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
    onToggleSaveOffline: (VideoItem) -> Unit,
    onToggleMute: () -> Unit,
    onRefresh: () -> Unit,
    onPickLocalVideos: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videos = uiState.videos

    if (videos.isEmpty()) {
        EmptyFeedState(
            apiUrl = uiState.apiUrl,
            isLoading = uiState.isLoading,
            isOffline = !uiState.isOnline,
            onRefresh = onRefresh,
            onPickLocalVideos = onPickLocalVideos,
            onOpenSettings = onOpenSettings,
            modifier = modifier
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { videos.size })
    var showTapIndicator by remember { mutableStateOf(false) }
    var lastTapWasPlay by remember { mutableStateOf(true) }
    var infoDialogVideo by remember { mutableStateOf<VideoItem?>(null) }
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

    LaunchedEffect(exoPlayer, uiState.isPlaying) {
        while (true) {
            val duration = exoPlayer.duration
            val position = exoPlayer.currentPosition
            playbackProgress = if (duration > 0L) {
                (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 0, // Light RAM usage for vivo Y18
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val video = videos[page]
            val isActivePage = page == pagerState.settledPage
            val isLiked = video.id in uiState.likedIds
            val isCached = video.isLocal || video.videoUrl in uiState.cachedVideoUrls
            val isSaved = video.isLocal || video.id in uiState.savedOfflineIds
            val cacheProgress = uiState.cachingProgress[video.id]

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MiniVidsColors.Background)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (isActivePage) {
                            val nowPlaying = onTogglePlayPause()
                            lastTapWasPlay = nowPlaying
                            showTapIndicator = true
                        }
                    }
            ) {
                if (isActivePage) {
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC000000))
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x80000000), Color.Transparent)
                            )
                        )
                )

                // Watermark "KING FEBRI" in safe top-left corner
                Text(
                    text = stringResource(R.string.watermark_text),
                    style = TextStyle(
                        color = MiniVidsColors.Watermark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        shadow = Shadow(
                            color = Color(0xAA000000),
                            offset = Offset(1f, 1.5f),
                            blurRadius = 4f
                        )
                    ),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 14.dp)
                )

                // Top-right compact offline indicator + quick local video picker + refresh
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(end = 12.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (uiState.isOfflineMode || !uiState.isOnline) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x99000000))
                                .border(0.5.dp, Color(0x44FFFFFF), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = "Mode Offline",
                                tint = MiniVidsColors.AccentCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Offline",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onPickLocalVideos,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = "Pilih Video HP",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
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
                                contentDescription = "Refresh",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (isActivePage && uiState.playbackError != null) {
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
                } else if (isActivePage && uiState.isBuffering) {
                    CircularProgressIndicator(
                        color = Color(0xCCFFFFFF),
                        strokeWidth = 2.5.dp,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                    )
                }

                AnimatedVisibility(
                    visible = isActivePage && showTapIndicator && uiState.playbackError == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0x88000000)),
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

                // Bottom-left creator, caption, tag overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, end = 88.dp, bottom = 22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                            contentDescription = null,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color(0x88FFFFFF), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "@${video.author.removePrefix("@")}",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = video.title,
                        color = Color(0xF0FFFFFF),
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "#${video.tag.removePrefix("#")}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x55000000))
                                .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )

                        if (isCached) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x3325F4EE))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = if (video.isLocal) Icons.Rounded.FolderOpen else Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = MiniVidsColors.AccentCyan,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (video.isLocal) "Lokal HP" else "Cache Siap",
                                    color = MiniVidsColors.AccentCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Bottom-right vertical TikTok action rail
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    FeedActionButton(
                        icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (isLiked) "Favorit" else "Suka",
                        tint = if (isLiked) MiniVidsColors.AccentRed else Color.White,
                        onClick = { onToggleLike(video) }
                    )

                    if (!video.isLocal) {
                        if (cacheProgress != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onToggleSaveOffline(video) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x88000000)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        progress = { cacheProgress },
                                        color = MiniVidsColors.AccentCyan,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${(cacheProgress * 100).toInt()}%",
                                    color = MiniVidsColors.AccentCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            FeedActionButton(
                                icon = if (isSaved) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                label = if (isSaved) "Tersimpan" else "Offline",
                                tint = if (isSaved) MiniVidsColors.AccentCyan else Color.White,
                                onClick = { onToggleSaveOffline(video) }
                            )
                        }
                    }

                    FeedActionButton(
                        icon = if (uiState.isMuted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        label = if (uiState.isMuted) "Bisu" else "Suara",
                        tint = Color.White,
                        onClick = onToggleMute
                    )

                    FeedActionButton(
                        icon = Icons.Rounded.Share,
                        label = "Bagikan",
                        tint = Color.White,
                        onClick = { infoDialogVideo = video }
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { playbackProgress },
            color = MiniVidsColors.AccentRed,
            trackColor = Color(0x33FFFFFF),
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.BottomCenter)
        )
    }

    infoDialogVideo?.let { video ->
        VideoInfoDialog(
            video = video,
            isCached = video.isLocal || video.videoUrl in uiState.cachedVideoUrls,
            onDismiss = { infoDialogVideo = null },
            onCopyLink = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("FEBRI TOK URL", video.videoUrl))
                onShowMessage("Link video disalin ke clipboard")
                infoDialogVideo = null
            },
            onShareLink = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, video.title)
                    putExtra(Intent.EXTRA_TEXT, "${video.title} - @${video.author}\n${video.videoUrl}")
                }
                context.startActivity(Intent.createChooser(intent, "Bagikan video FEBRI TOK"))
                infoDialogVideo = null
            }
        )
    }
}

@Composable
private fun FeedActionButton(
    icon: ImageVector,
    label: String,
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
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x55000000)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun VideoInfoDialog(
    video: VideoItem,
    isCached: Boolean,
    onDismiss: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MiniVidsColors.SurfaceElevated,
        titleContentColor = MiniVidsColors.TextPrimary,
        textContentColor = MiniVidsColors.TextSecondary,
        title = {
            Text(
                text = "Info & Bagikan Video",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = video.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(text = "Kreator: @${video.author.removePrefix("@")}", fontSize = 13.sp)
                Text(text = "Kategori: #${video.tag.removePrefix("#")}", fontSize = 13.sp)
                Text(
                    text = when {
                        video.isLocal -> "Sumber: Penyimpanan Lokal HP"
                        isCached -> "Status: Tersedia di Cache Offline"
                        else -> "Status: Streaming Online"
                    },
                    color = if (isCached) MiniVidsColors.AccentCyan else MiniVidsColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = video.videoUrl,
                    fontSize = 11.sp,
                    color = MiniVidsColors.TextMuted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MiniVidsColors.Background)
                        .padding(10.dp)
                )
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
                TextButton(onClick = onDismiss) {
                    Text("Tutup", color = MiniVidsColors.TextSecondary)
                }
            }
        }
    )
}

@Composable
private fun EmptyFeedState(
    apiUrl: String,
    isLoading: Boolean,
    isOffline: Boolean,
    onRefresh: () -> Unit,
    onPickLocalVideos: () -> Unit,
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
                    .size(96.dp)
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
                text = stringResource(R.string.watermark_text),
                color = MiniVidsColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = when {
                    isOffline -> "Sedang offline. Pilih video dari penyimpanan HP untuk langsung diputar, atau atur URL API saat online."
                    apiUrl.isBlank() -> "Pilih video langsung dari HP atau atur URL server JSON di menu Setelan untuk mulai menonton."
                    isLoading -> "Memuat daftar video dari server API..."
                    else -> "Belum ada video untuk ditampilkan. Coba muat ulang, pilih video lokal HP, atau periksa URL API."
                },
                color = MiniVidsColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            if (isLoading) {
                CircularProgressIndicator(color = MiniVidsColors.AccentRed, strokeWidth = 3.dp)
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onPickLocalVideos,
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(0.75f)
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pilih Video Lokal HP", fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("API / Setelan", color = Color.White)
                    }

                    if (apiUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = onRefresh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refresh", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
