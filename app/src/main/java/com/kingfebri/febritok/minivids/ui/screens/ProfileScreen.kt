package com.kingfebri.febritok.minivids.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.data.local.ProfilePhotoManager
import com.kingfebri.febritok.minivids.data.model.VideoEngagementGenerator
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
private const val DEFAULT_PROFILE_NAME = "KING FEBRI"
private const val DEFAULT_PROFILE_HANDLE = "perkedelkrispy"
private const val DEFAULT_FOLLOWING_LABEL = "0"
private const val DEFAULT_FOLLOWERS_LABEL = "100jt"
private const val DEFAULT_LIKES_LABEL = "500,4jt"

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
    var showStoryDialog by remember { mutableStateOf(false) }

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
        // Scrollable TikTok-reference profile layout + 3-column real thumbnail grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(3) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Cover banner area with top icon bar layered cleanly over it
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF101319),
                                        Color(0xFF18111B),
                                        Color(0xFF0A0A0D)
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

                        // Soft fade bottom edge so profile text below stays razor-sharp
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xD9000000))
                                    )
                                )
                        )

                        // Top Action Icon Bar (mirrors reference: edit icon left, menu/settings right)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (!isOwnProfile) {
                                IconButton(
                                    onClick = onBackFromCreator,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x66000000))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { showEditBioDialog = true },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x55000000))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit Bio",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onPickCoverPhoto,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x55000000))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoCamera,
                                            contentDescription = "Ubah Sampul",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            if (isOwnProfile) {
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x55000000))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Setelan",
                                        tint = Color.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                        }

                        // Subtle "Ubah Sampul" pill at bottom-right of cover photo
                        if (isOwnProfile) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 12.dp, bottom = 8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xAA000000))
                                    .border(0.6.dp, Color(0x44FFFFFF), RoundedCornerShape(50))
                                    .clickable(onClick = onPickCoverPhoto)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Ubah Sampul",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Asymmetric TikTok Reference Header:
                    // LEFT: KING FEBRI ▼ / @perkedelkrispy / 0 Mengikuti | 100jt Pengikut | 500,4jt Suka
                    // RIGHT: White speech bubble "Ada cerita?" + circular avatar + cyan "+" badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 14.dp, top = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left identity + stats column
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 12.dp, end = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isOwnProfile) DEFAULT_PROFILE_NAME else viewingCreator.uppercase(),
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = if (isOwnProfile) "@$DEFAULT_PROFILE_HANDLE" else "@$viewingCreator",
                                color = MiniVidsColors.TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Clean 3-stat horizontal row: Mengikuti (0), Pengikut (100jt), Suka (500,4jt)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileStat(
                                    value = if (isOwnProfile && uiState.followedCreators.isNotEmpty()) {
                                        uiState.followedCreators.size.toString()
                                    } else {
                                        DEFAULT_FOLLOWING_LABEL
                                    },
                                    label = "Mengikuti"
                                )
                                ProfileStat(
                                    value = DEFAULT_FOLLOWERS_LABEL,
                                    label = "Pengikut"
                                )
                                ProfileStat(
                                    value = DEFAULT_LIKES_LABEL,
                                    label = "Suka"
                                )
                            }
                        }

                        // Right column: white "Ada cerita?" speech bubble overlapping circular avatar + cyan "+" badge
                        Box(
                            modifier = Modifier
                                .width(98.dp)
                                .padding(top = 0.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            // Avatar anchored below the speech bubble
                            Box(
                                modifier = Modifier
                                    .padding(top = 34.dp)
                                    .size(86.dp),
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                ProfileAvatar(
                                    photoPath = uiState.profilePhotoPath,
                                    photoVersion = uiState.profilePhotoVersion,
                                    size = 86.dp,
                                    borderColor = Color(0x33FFFFFF),
                                    borderWidth = 1.5.dp,
                                    useCustomPhoto = isOwnProfile,
                                    onClick = if (isOwnProfile) onPickProfilePhoto else null
                                )

                                if (isOwnProfile) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 2.dp, y = 2.dp)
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
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // White speech bubble "Ada cerita?" matching reference image
                            if (isOwnProfile) {
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .clickable { showStoryDialog = true }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .shadow(6.dp, RoundedCornerShape(16.dp))
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Ada\ncerita?",
                                            color = Color(0xFF4A4A52),
                                            fontSize = 11.sp,
                                            lineHeight = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                    // Tiny speech tail dots pointing toward avatar
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 16.dp)
                                            .offset(y = (-2).dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 23.dp)
                                            .offset(y = (-1).dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bio pill / saved bio directly below header (mirrors "+ Tambahkan bio" in reference)
                    if (isOwnProfile) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (uiState.profileBio.isBlank()) Color(0xFF1A1A1F) else Color.Transparent
                                )
                                .clickable { showEditBioDialog = true }
                                .padding(
                                    horizontal = if (uiState.profileBio.isBlank()) 14.dp else 2.dp,
                                    vertical = 7.dp
                                )
                        ) {
                            if (uiState.profileBio.isBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Tambahkan bio",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                Text(
                                    text = uiState.profileBio,
                                    color = Color(0xE6FFFFFF),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Clean single-line horizontal pill buttons (NO Masuk, zero text wrapping)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileActionPill(
                                icon = Icons.Outlined.PhotoCamera,
                                label = "Ubah Foto",
                                onClick = onPickProfilePhoto
                            )
                            ProfileActionPill(
                                icon = Icons.Outlined.Edit,
                                label = "Edit Bio",
                                onClick = { showEditBioDialog = true }
                            )
                            ProfileActionPill(
                                icon = Icons.Rounded.VideoLibrary,
                                label = "Galeri",
                                onClick = onPickGalleryVideo
                            )
                        }
                    } else {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Button(
                                onClick = { onToggleFollowCreator(viewingCreator) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFollowingViewed) MiniVidsColors.SurfaceElevated else MiniVidsColors.AccentRed
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                                modifier = Modifier.height(38.dp)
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
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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
                    val viewCountLabel = remember(video.id, video.videoUrl) {
                        VideoEngagementGenerator.viewsForVideo(video)
                    }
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

                        // Bottom gradient for crisp icon + view count readability
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xBF000000))
                                    )
                                )
                        )

                        // Play icon + deterministic per-video view count at bottom-left
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 5.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = "Jumlah tonton",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = viewCountLabel,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.1).sp,
                                    shadow = Shadow(
                                        color = Color(0xDD000000),
                                        offset = Offset(0f, 1f),
                                        blurRadius = 3f
                                    )
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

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

    if (showStoryDialog) {
        StoryQuickDialog(
            onDismiss = { showStoryDialog = false },
            onPickVideo = {
                showStoryDialog = false
                onPickGalleryVideo()
            },
            onWriteBio = {
                showStoryDialog = false
                showEditBioDialog = true
            }
        )
    }
}

@Composable
private fun ProfileActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF151519))
            .border(0.7.dp, MiniVidsColors.Border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MiniVidsColors.AccentRed,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StoryQuickDialog(
    onDismiss: () -> Unit,
    onPickVideo: () -> Unit,
    onWriteBio: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MiniVidsColors.SurfaceElevated,
        title = {
            Text(
                text = "Ada cerita?",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Bagikan video baru dari galeri atau perbarui catatan bio profil Anda.",
                color = MiniVidsColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onPickVideo,
                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Pilih Video",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onWriteBio) {
                    Text(
                        text = "Tulis Bio",
                        color = MiniVidsColors.AccentCyan,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Tutup",
                        color = MiniVidsColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    )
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
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            color = MiniVidsColors.TextSecondary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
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
