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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.data.local.ProfilePhotoManager
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.components.ProfileAvatar
import com.kingfebri.febritok.minivids.ui.components.VideoThumbnailImage
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ProfileSubTab {
    FYP,
    LIKED
}

private const val MAX_BIO_CHARS = 150
private const val DEFAULT_FOLLOWING_LABEL = "0"
private const val DEFAULT_FOLLOWERS_LABEL = "100jt"
private const val DEFAULT_LIKES_LABEL = "500.5jt"

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onPickProfilePhoto: () -> Unit,
    onPickCoverPhoto: () -> Unit,
    onPickGalleryVideo: () -> Unit,
    onSaveBio: (String) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBackFromCreator: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onRemoveVideo: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewingCreator = uiState.viewedCreatorName
    val isOwnProfile = viewingCreator == null
    var selectedSubTab by remember { mutableStateOf(ProfileSubTab.FYP) }
    var showEditBioDialog by remember { mutableStateOf(false) }

    val ownGridVideos = remember(uiState.videos, uiState.localVideos) {
        val map = LinkedHashMap<String, VideoItem>()
        uiState.localVideos.forEach { map[it.id] = it }
        uiState.videos.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        map.values.toList()
    }

    val creatorVideos = remember(viewingCreator, uiState.allKnownVideos) {
        if (viewingCreator != null) {
            uiState.allKnownVideos.filter {
                it.displayAuthor.equals(viewingCreator, ignoreCase = true)
            }
        } else {
            emptyList()
        }
    }

    val displayedVideos = when {
        !isOwnProfile -> creatorVideos
        selectedSubTab == ProfileSubTab.FYP -> ownGridVideos
        else -> uiState.favoriteVideos
    }

    val isFollowingViewed = viewingCreator != null &&
        viewingCreator.lowercase() in uiState.followedCreators

    val coverBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = uiState.coverPhotoPath,
        key2 = uiState.coverPhotoVersion,
        key3 = isOwnProfile
    ) {
        value = if (isOwnProfile && uiState.coverPhotoPath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                ProfilePhotoManager.loadBitmap(uiState.coverPhotoPath)?.asImageBitmap()
            }
        } else {
            null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
    ) {
        // Minimal top header bar: username + settings gear (or back arrow)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 8.dp),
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
                Spacer(modifier = Modifier.size(44.dp))
            }

            Text(
                text = if (isOwnProfile) "@${uiState.ownHandle}" else "@$viewingCreator",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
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
                Spacer(modifier = Modifier.size(44.dp))
            }
        }

        // Scrollable modern TikTok-style profile body + 3-column real thumbnail grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Profile Header Section (Full span)
            item(span = { GridItemSpan(3) }) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Cover Photo + Overlapping Circular Avatar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        // Cover banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF141B24),
                                            Color(0xFF1D121D),
                                            Color(0xFF0E161B)
                                        )
                                    )
                                )
                                .then(
                                    if (isOwnProfile) {
                                        Modifier.clickable(onClick = onPickCoverPhoto)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            val loadedCover = coverBitmap
                            if (loadedCover != null) {
                                Image(
                                    bitmap = loadedCover,
                                    contentDescription = "Foto Sampul",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Subtle bottom fade into profile background
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC000000))
                                        )
                                    )
                            )

                            // Crisp "Ubah Sampul" button
                            if (isOwnProfile) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 12.dp, bottom = 10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xB3000000))
                                        .border(0.7.dp, Color(0x55FFFFFF), RoundedCornerShape(50))
                                        .clickable(onClick = onPickCoverPhoto)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Ubah Sampul",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        // Circular Avatar overlapping bottom of cover photo
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            ProfileAvatar(
                                photoPath = uiState.profilePhotoPath,
                                photoVersion = uiState.profilePhotoVersion,
                                size = 94.dp,
                                borderColor = Color.Black,
                                borderWidth = 3.5.dp,
                                useCustomPhoto = isOwnProfile,
                                onClick = if (isOwnProfile) onPickProfilePhoto else null
                            )

                            if (isOwnProfile) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-2).dp, y = (-2).dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MiniVidsColors.AccentCyan)
                                        .border(2.5.dp, Color.Black, CircleShape)
                                        .clickable(onClick = onPickProfilePhoto),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Ubah Foto",
                                        tint = Color.Black,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Display name
                    Text(
                        text = if (isOwnProfile) uiState.ownProfileName else viewingCreator,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Clean 3-column stats row: Mengikuti ("0"), Pengikut ("100jt"), Suka ("500.5jt")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStat(
                            value = if (isOwnProfile && uiState.followedCreators.isNotEmpty()) {
                                uiState.followedCreators.size.toString()
                            } else {
                                DEFAULT_FOLLOWING_LABEL
                            },
                            label = "Mengikuti",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStat(
                            value = DEFAULT_FOLLOWERS_LABEL,
                            label = "Pengikut",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStat(
                            value = DEFAULT_LIKES_LABEL,
                            label = "Suka",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Clean action buttons (NO Masuk button, zero wrapping or clipping)
                    if (isOwnProfile) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPickProfilePhoto,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Text(
                                    text = "Ubah Foto",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = { showEditBioDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Edit Bio",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = onPickGalleryVideo,
                                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.SurfaceElevated),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Galeri",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Editable Bio Area directly below action buttons
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showEditBioDialog = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.profileBio.isBlank()) {
                                Text(
                                    text = "+ Tambah bio",
                                    color = MiniVidsColors.TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            } else {
                                Text(
                                    text = uiState.profileBio,
                                    color = Color(0xE6FFFFFF),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { onToggleFollowCreator(viewingCreator) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowingViewed) MiniVidsColors.SurfaceElevated else MiniVidsColors.AccentRed
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.56f)
                                .height(38.dp)
                        ) {
                            Text(
                                text = if (isFollowingViewed) "Mengikuti" else "Ikuti",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Clean 2-tab bar: ONLY FYP & Disukai (NO Tersimpan, NO video count badge)
                    if (isOwnProfile) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileTabItem(
                                icon = Icons.Rounded.GridView,
                                label = "FYP",
                                selected = selectedSubTab == ProfileSubTab.FYP,
                                onClick = { selectedSubTab = ProfileSubTab.FYP },
                                modifier = Modifier.weight(1f)
                            )
                            ProfileTabItem(
                                icon = Icons.Rounded.FavoriteBorder,
                                label = "Disukai",
                                selected = selectedSubTab == ProfileSubTab.LIKED,
                                onClick = { selectedSubTab = ProfileSubTab.LIKED },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)
                }
            }

            // Empty state or 3-column real-thumbnail video grid
            if (displayedVideos.isEmpty()) {
                item(span = { GridItemSpan(3) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = when {
                                !isOwnProfile -> "Belum ada video dari @$viewingCreator"
                                selectedSubTab == ProfileSubTab.FYP -> "Belum ada video untuk ditampilkan"
                                else -> "Belum ada video yang disukai"
                            },
                            color = MiniVidsColors.TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        if (isOwnProfile && selectedSubTab == ProfileSubTab.FYP) {
                            Button(
                                onClick = onPickGalleryVideo,
                                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = "Pilih Video",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = displayedVideos,
                    key = { "${selectedSubTab.name}_${it.id}" }
                ) { video ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.74f)
                            .background(Color(0xFF121216))
                            .clickable { onPlayVideo(video) }
                    ) {
                        // Real thumbnail / video frame extracted asynchronously
                        VideoThumbnailImage(
                            video = video,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Bottom gradient for crisp icon readability
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xAA000000))
                                    )
                                )
                        )

                        // Small subtle play indicator at bottom-left
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Putar",
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                                .size(16.dp)
                        )

                        // Delete button only on own local videos
                        if (isOwnProfile && selectedSubTab == ProfileSubTab.FYP && video.isLocal) {
                            IconButton(
                                onClick = { onRemoveVideo(video) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x77000000))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditBioDialog) {
        EditBioDialog(
            initialBio = uiState.profileBio,
            onDismiss = { showEditBioDialog = false },
            onSave = { newBio ->
                onSaveBio(newBio)
                showEditBioDialog = false
            }
        )
    }
}

@Composable
private fun EditBioDialog(
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draftBio by remember(initialBio) { mutableStateOf(initialBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MiniVidsColors.SurfaceElevated,
        title = {
            Text(
                text = "Edit Bio",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = draftBio,
                    onValueChange = { if (it.length <= MAX_BIO_CHARS) draftBio = it },
                    placeholder = {
                        Text(
                            text = "Tulis bio singkat...",
                            color = MiniVidsColors.TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    minLines = 3,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MiniVidsColors.AccentCyan,
                        unfocusedBorderColor = MiniVidsColors.Border,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = MiniVidsColors.AccentCyan,
                        focusedContainerColor = MiniVidsColors.Background,
                        unfocusedContainerColor = MiniVidsColors.Background
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${draftBio.length}/$MAX_BIO_CHARS",
                    color = MiniVidsColors.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draftBio) },
                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Simpan",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = MiniVidsColors.TextSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    )
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = MiniVidsColors.TextSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileTabItem(
    icon: ImageVector,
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
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = tint,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}
