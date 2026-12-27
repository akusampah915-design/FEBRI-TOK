package com.kingfebri.febritok.minivids.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kingfebri.febritok.minivids.data.local.VideoThumbnailManager
import com.kingfebri.febritok.minivids.data.model.VideoItem

@Composable
fun VideoThumbnailImage(
    video: VideoItem,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = video.id,
        key2 = video.thumbnailUrl,
        key3 = video.videoUrl
    ) {
        value = VideoThumbnailManager.loadThumbnail(context, video)?.asImageBitmap()
    }

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(Color(0xFF1A1A20), Color(0xFF0E0E12))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle play overlay badge for clear video affordance without obscuring the frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x18000000))
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color(0x66FFFFFF),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
