package com.kingfebri.febritok.minivids.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.R
import com.kingfebri.febritok.minivids.data.cache.MediaCacheManager
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors

@Composable
fun VideoListScreen(
    title: String,
    subtitle: String,
    emptyMessage: String,
    videos: List<VideoItem>,
    likedIds: Set<String>,
    cachedUrls: Set<String>,
    isOfflineTab: Boolean,
    cacheSizeBytes: Long,
    onPlayVideo: (VideoItem) -> Unit,
    onToggleLike: (VideoItem) -> Unit,
    onToggleOffline: (VideoItem) -> Unit,
    onPickLocalVideos: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MiniVidsColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            if (isOfflineTab) {
                Text(
                    text = MediaCacheManager.formatBytes(cacheSizeBytes),
                    color = MiniVidsColors.AccentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x2225F4EE))
                        .border(0.5.dp, Color(0x5525F4EE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        if (isOfflineTab && onPickLocalVideos != null) {
            Button(
                onClick = onPickLocalVideos,
                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp)
                    .padding(bottom = 10.dp)
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pilih Video dari Memori HP", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (isOfflineTab) Icons.Rounded.DownloadDone else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = MiniVidsColors.TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = emptyMessage,
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(videos, key = { it.id }) { video ->
                    val isLiked = video.id in likedIds
                    val isCached = video.isLocal || video.videoUrl in cachedUrls

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MiniVidsColors.Surface)
                            .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(12.dp))
                            .clickable { onPlayVideo(video) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x55000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Putar",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                color = MiniVidsColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "@${video.author.removePrefix("@")}  •  #${video.tag.removePrefix("#")}",
                                color = MiniVidsColors.TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isCached) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = if (video.isLocal) "Video Lokal HP" else "Tersedia Offline",
                                    color = MiniVidsColors.AccentCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (isOfflineTab) {
                            IconButton(onClick = { onToggleOffline(video) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = if (video.isLocal) "Hapus dari Daftar" else "Hapus Cache",
                                    tint = MiniVidsColors.TextSecondary
                                )
                            }
                        } else {
                            IconButton(onClick = { onToggleLike(video) }) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorit",
                                    tint = if (isLiked) MiniVidsColors.AccentRed else MiniVidsColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
