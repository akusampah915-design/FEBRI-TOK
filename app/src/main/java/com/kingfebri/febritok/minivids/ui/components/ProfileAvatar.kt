package com.kingfebri.febritok.minivids.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kingfebri.febritok.minivids.R
import com.kingfebri.febritok.minivids.data.local.ProfilePhotoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProfileAvatar(
    photoPath: String?,
    photoVersion: Long = 0L,
    size: Dp = 40.dp,
    borderColor: Color = Color(0x88FFFFFF),
    borderWidth: Dp = 1.dp,
    useCustomPhoto: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = photoPath,
        key2 = photoVersion,
        key3 = useCustomPhoto
    ) {
        value = if (useCustomPhoto && !photoPath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                ProfilePhotoManager.loadBitmap(photoPath)?.asImageBitmap()
            }
        } else {
            null
        }
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black)
            .border(borderWidth, borderColor, CircleShape)
            .then(clickableModifier)
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                contentDescription = "FEBRI TOK",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
