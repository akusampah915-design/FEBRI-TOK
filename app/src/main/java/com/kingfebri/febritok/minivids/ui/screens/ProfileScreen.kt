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
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Shuffle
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
import com.kingfebri.febritok.minivids.data.model.ProfileThemeCatalog
import com.kingfebri.febritok.minivids.data.model.ProfileThemePreset
import com.kingfebri.febritok.minivids.data.model.VideoEngagementGenerator
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.components.ProfileAvatar
import com.kingfebri.febritok.minivids.ui.components.ProfileThemeBackground
import com.kingfebri.febritok.minivids.ui.components.ProfileThemePickerDialog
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
private const val DEFAULT_FOLLOWERS_LABEL = "600jt"
private const val DEFAULT_LIKES_LABEL = "800,8jt"

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onPickProfilePhoto: () -> Unit,
    onPickCoverPhoto: () -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onRandomizeTheme: () -> Unit,
    onPickGalleryVideo: () -> Unit,
    onSaveBio: (String) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBackFromCreator: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onRemoveVideo: (VideoItem) -> Unit,
    onTogglePinVideo: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewingCreator = uiState.viewedCreatorName
    val isOwnProfile = viewingCreator == null
    var selectedSubTab by remember { mutableStateOf(ProfileSubTab.FYP) }
    var showEditBioDialog by remember { mutableStateOf(false) }
    var showStoryDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    val activeTheme = remember(uiState.profileThemeId) {
        ProfileThemeCatalog.findById(uiState.profileThemeId)
    }
    val hasCustomWallpaper = isOwnProfile && uiState.profileWallpaperPath.isNotBlank()

    val ownGridVideos = remember(uiState.videos, uiState.localVideos, uiState.pinnedVideoIds) {
        val map = LinkedHashMap<String, VideoItem>()
        uiState.localVideos.forEach { map[it.id] = it }
        uiState.videos.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        val all = map.values.toList()
        if (uiState.pinnedVideoIds.isEmpty()) {
            all
        } else {
            val pinned = all.filter { it.id in uiState.pinnedVideoIds }
            val unpinned = all.filterNot { it.id in uiState.pinnedVideoIds }
            pinned + unpinned
        }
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

    val wallpaperBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = uiState.profileWallpaperPath,
        key2 = uiState.profileWallpaperVersion,
        key3 = isOwnProfile
    ) {
        value = if (isOwnProfile && uiState.profileWallpaperPath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                ProfilePhotoManager.loadBitmap(uiState.profileWallpaperPath)?.asImageBitmap()
            }
        } else {
            null
        }
    }

    val textShadow = remember {
        Shadow(
            color = Color(0xDD000000),
            offset = Offset(0f, 1.5f),
            blurRadius = 4f
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isOwnProfile) activeTheme.gridBackground else MiniVidsColors.Background)
    ) {
        // Scrollable themed profile layout + 3-column real thumbnail grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(3) }) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Full-bleed illustrated theme or custom gallery wallpaper spanning entire header
                    if (isOwnProfile) {
                        ProfileThemeBackground(
                            theme = activeTheme,
                            wallpaperBitmap = wallpaperBitmap,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(MiniVidsColors.Background)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        // Top cover banner zone (lets thematic illustration shine when no cover photo is set)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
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
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xBB000000))
                                            )
                                        )
                                )
                            }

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
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = onRandomizeTheme,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x66000000))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = "Acak Tema",
                                            tint = activeTheme.accentSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { showThemeDialog = true },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x66000000))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = "Pilih Tema",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x66000000))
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
                                    style = TextStyle(
                                        color = if (isOwnProfile) activeTheme.textPrimary else Color.White,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        shadow = textShadow
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = if (isOwnProfile) activeTheme.textPrimary else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = if (isOwnProfile) "@$DEFAULT_PROFILE_HANDLE" else "@$viewingCreator",
                                style = TextStyle(
                                    color = if (isOwnProfile) activeTheme.textSecondary else MiniVidsColors.TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    shadow = textShadow
                                ),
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
                                    label = "Mengikuti",
                                    valueColor = if (isOwnProfile) activeTheme.textPrimary else Color.White,
                                    labelColor = if (isOwnProfile) activeTheme.textSecondary else MiniVidsColors.TextSecondary,
                                    shadow = textShadow
                                )
                                ProfileStat(
                                    value = DEFAULT_FOLLOWERS_LABEL,
                                    label = "Pengikut",
                                    valueColor = if (isOwnProfile) activeTheme.textPrimary else Color.White,
                                    labelColor = if (isOwnProfile) activeTheme.textSecondary else MiniVidsColors.TextSecondary,
                                    shadow = textShadow
                                )
                                ProfileStat(
                                    value = DEFAULT_LIKES_LABEL,
                                    label = "Suka",
                                    valueColor = if (isOwnProfile) activeTheme.textPrimary else Color.White,
                                    labelColor = if (isOwnProfile) activeTheme.textSecondary else MiniVidsColors.TextSecondary,
                                    shadow = textShadow
                                )
                            }
                        }

                        // Right column: white "Ada cerita?" speech bubble overlapping circular avatar + themed "+" badge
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
                                    borderColor = if (isOwnProfile) activeTheme.accentSecondary.copy(alpha = 0.72f) else Color(0x33FFFFFF),
                                    borderWidth = 2.dp,
                                    useCustomPhoto = isOwnProfile,
                                    onClick = if (isOwnProfile) onPickProfilePhoto else null
                                )

                                if (isOwnProfile) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 2.dp, y = 2.dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(activeTheme.badgeBg)
                                            .border(2.5.dp, Color.Black, CircleShape)
                                            .clickable(onClick = onPickProfilePhoto),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Ubah Foto",
                                            tint = activeTheme.badgeFg,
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
                                    if (uiState.profileBio.isBlank()) activeTheme.surfacePill else Color(0x66000000)
                                )
                                .border(
                                    width = if (uiState.profileBio.isBlank()) 0.8.dp else 0.dp,
                                    color = if (uiState.profileBio.isBlank()) activeTheme.surfaceBorder else Color.Transparent,
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { showEditBioDialog = true }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            if (uiState.profileBio.isBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = activeTheme.textPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Tambahkan bio",
                                        color = activeTheme.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                Text(
                                    text = uiState.profileBio,
                                    style = TextStyle(
                                        color = activeTheme.textPrimary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        shadow = textShadow
                                    ),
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
                                theme = activeTheme,
                                onClick = onPickProfilePhoto
                            )
                            ProfileActionPill(
                                icon = Icons.Outlined.Edit,
                                label = "Edit Bio",
                                theme = activeTheme,
                                onClick = { showEditBioDialog = true }
                            )
                            ProfileActionPill(
                                icon = Icons.Rounded.VideoLibrary,
                                label = "Galeri",
                                theme = activeTheme,
                                onClick = onPickGalleryVideo
                            )
                            ProfileActionPill(
                                icon = Icons.Rounded.Palette,
                                label = "Tema",
                                theme = activeTheme,
                                accentTint = activeTheme.accentSecondary,
                                onClick = { showThemeDialog = true }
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
                                activeColor = activeTheme.textPrimary,
                                indicatorColor = activeTheme.accentSecondary,
                                inactiveColor = activeTheme.textSecondary.copy(alpha = 0.65f),
                                onClick = { selectedSubTab = ProfileSubTab.FYP },
                                modifier = Modifier.weight(1f)
                            )
                            ProfileTabItem(
                                icon = Icons.Rounded.FavoriteBorder,
                                label = "Disukai",
                                selected = selectedSubTab == ProfileSubTab.LIKED,
                                activeColor = activeTheme.textPrimary,
                                indicatorColor = activeTheme.accentPrimary,
                                inactiveColor = activeTheme.textSecondary.copy(alpha = 0.65f),
                                onClick = { selectedSubTab = ProfileSubTab.LIKED },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = if (isOwnProfile) activeTheme.dividerColor else MiniVidsColors.Border
                    )
                    }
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

                        // "Disematkan" badge at top-left for pinned FYP videos
                        val isPinned = isOwnProfile && selectedSubTab == ProfileSubTab.FYP && video.id in uiState.pinnedVideoIds
                        if (isPinned) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MiniVidsColors.AccentRed)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Disematkan",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Compact Pin/Unpin (+ Delete for local videos) controls on own FYP tab
                        if (isOwnProfile && selectedSubTab == ProfileSubTab.FYP) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                            ) {
                                IconButton(
                                    onClick = { onTogglePinVideo(video) },
                                    modifier = Modifier
                                        .size(25.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isPinned) MiniVidsColors.AccentRed.copy(alpha = 0.9f) else Color(0x77000000)
                                        )
                                ) {
                                    Icon(
                                        imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = if (isPinned) "Lepas Sematan" else "Sematkan",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                if (video.isLocal) {
                                    IconButton(
                                        onClick = { onRemoveVideo(video) },
                                        modifier = Modifier
                                            .size(25.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x77000000))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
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

    if (showThemeDialog) {
        ProfileThemePickerDialog(
            activeTheme = activeTheme,
            hasCustomWallpaper = hasCustomWallpaper,
            onRandomize = onRandomizeTheme,
            onSelectTheme = { themeId -> onSelectTheme(themeId) },
            onPickWallpaper = {
                showThemeDialog = false
                onPickWallpaper()
            },
            onClearWallpaper = onClearWallpaper,
            onDismiss = { showThemeDialog = false }
        )
    }
}

@Composable
private fun ProfileActionPill(
    icon: ImageVector,
    label: String,
    theme: ProfileThemePreset,
    accentTint: Color = theme.accentPrimary,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(50))
            .background(theme.surfacePill)
            .border(0.8.dp, theme.surfaceBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentTint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = theme.textPrimary,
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
    valueColor: Color = Color.White,
    labelColor: Color = MiniVidsColors.TextSecondary,
    shadow: Shadow? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.2).sp,
                textAlign = TextAlign.Center,
                shadow = shadow
            ),
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            style = TextStyle(
                color = labelColor,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                shadow = shadow
            ),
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
    activeColor: Color = Color.White,
    indicatorColor: Color = Color.White,
    inactiveColor: Color = MiniVidsColors.TextMuted,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) activeColor else inactiveColor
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
                .height(2.5.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(if (selected) indicatorColor else Color.Transparent)
        )
    }
}
