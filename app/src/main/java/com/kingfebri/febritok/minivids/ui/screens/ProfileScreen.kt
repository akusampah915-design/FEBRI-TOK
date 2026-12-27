package com.kingfebri.febritok.minivids.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.components.ProfileAvatar
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors

private enum class ProfileSubTab {
    VIDEOS,
    LIKED,
    SAVED
}

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onPickProfilePhoto: () -> Unit,
    onPickGalleryVideo: () -> Unit,
    onSignInWithGoogle: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackFromCreator: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onRemoveSavedOrVideo: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewingCreator = uiState.viewedCreatorName
    val isOwnProfile = viewingCreator == null
    var selectedSubTab by remember { mutableStateOf(ProfileSubTab.VIDEOS) }

    val creatorVideos = remember(viewingCreator, uiState.allKnownVideos) {
        if (viewingCreator != null) {
            uiState.allKnownVideos.filter {
                it.author.removePrefix("@").equals(viewingCreator, ignoreCase = true)
            }
        } else {
            uiState.localVideos
        }
    }

    val displayedVideos = when {
        !isOwnProfile -> creatorVideos
        selectedSubTab == ProfileSubTab.VIDEOS -> uiState.localVideos
        selectedSubTab == ProfileSubTab.LIKED -> uiState.favoriteVideos
        else -> uiState.offlineVideos
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (!isOwnProfile) {
                IconButton(onClick = onBackFromCreator) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Text(
                text = if (isOwnProfile) uiState.ownProfileName else "@$viewingCreator",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (isOwnProfile) {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Setelan",
                        tint = Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Centered profile avatar + handle + stats
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ProfileAvatar(
                    photoPath = uiState.profilePhotoPath,
                    photoVersion = uiState.profilePhotoVersion,
                    size = 92.dp,
                    borderColor = if (isOwnProfile) MiniVidsColors.AccentCyan else MiniVidsColors.Border,
                    borderWidth = 2.dp,
                    useCustomPhoto = isOwnProfile,
                    onClick = if (isOwnProfile) onPickProfilePhoto else null
                )
                if (isOwnProfile) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MiniVidsColors.AccentRed)
                            .border(2.dp, Color.Black, CircleShape)
                            .clickable(onClick = onPickProfilePhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Ubah Foto",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isOwnProfile) "@${uiState.ownHandle}" else "@$viewingCreator",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            if (isOwnProfile && uiState.authUser != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = uiState.authUser.email,
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean stats row
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileStat(
                    count = if (isOwnProfile) uiState.localVideos.size else creatorVideos.size,
                    label = "Video"
                )
                if (isOwnProfile) {
                    ProfileStat(count = uiState.followedCreators.size, label = "Mengikuti")
                    ProfileStat(count = uiState.favoriteVideos.size, label = "Disukai")
                    ProfileStat(count = uiState.offlineVideos.size, label = "Tersimpan")
                }
            }

            if (isOwnProfile) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPickProfilePhoto,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Ubah Foto",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onPickGalleryVideo,
                        colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.SurfaceElevated),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Galeri",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (uiState.authUser == null) {
                        Button(
                            onClick = onSignInWithGoogle,
                            colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Masuk",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Sub-tabs row (TikTok-style icon tabs)
        if (isOwnProfile) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileTabItem(
                    icon = Icons.Rounded.GridView,
                    label = "Video",
                    selected = selectedSubTab == ProfileSubTab.VIDEOS,
                    onClick = { selectedSubTab = ProfileSubTab.VIDEOS },
                    modifier = Modifier.weight(1f)
                )
                ProfileTabItem(
                    icon = Icons.Rounded.FavoriteBorder,
                    label = "Disukai",
                    selected = selectedSubTab == ProfileSubTab.LIKED,
                    onClick = { selectedSubTab = ProfileSubTab.LIKED },
                    modifier = Modifier.weight(1f)
                )
                ProfileTabItem(
                    icon = Icons.Rounded.BookmarkBorder,
                    label = "Tersimpan",
                    selected = selectedSubTab == ProfileSubTab.SAVED,
                    onClick = { selectedSubTab = ProfileSubTab.SAVED },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        // Video grid
        if (displayedVideos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when {
                            !isOwnProfile -> "Belum ada video dari @$viewingCreator"
                            selectedSubTab == ProfileSubTab.VIDEOS -> "Belum ada video pilihan"
                            selectedSubTab == ProfileSubTab.LIKED -> "Belum ada video yang disukai"
                            else -> "Belum ada video tersimpan"
                        },
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    if (isOwnProfile && selectedSubTab == ProfileSubTab.VIDEOS) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onPickGalleryVideo,
                            colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Pilih Video", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedVideos, key = { "${selectedSubTab.name}_${it.id}" }) { video ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.72f)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF17171B), Color(0xFF0A0A0D))
                                )
                            )
                            .clickable { onPlayVideo(video) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Putar",
                            tint = Color(0xCCFFFFFF),
                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.Center)
                        )

                        if (isOwnProfile && selectedSubTab != ProfileSubTab.LIKED) {
                            IconButton(
                                onClick = { onRemoveSavedOrVideo(video) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus",
                                    tint = Color(0xBBFFFFFF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        val gridLabel = when {
                            video.isLocal -> video.displayTag.takeIf { it.isNotEmpty() }?.let { "#$it" }.orEmpty()
                            else -> video.displayTitle
                        }
                        if (gridLabel.isNotEmpty()) {
                            Text(
                                text = gridLabel,
                                color = Color(0xE6FFFFFF),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xBB000000))
                                        )
                                    )
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = MiniVidsColors.TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ProfileTabItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) Color.White else MiniVidsColors.TextMuted
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
            Text(
                text = label,
                color = tint,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.dp)
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}
