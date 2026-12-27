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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.kingfebri.febritok.minivids.data.model.ChatMessage
import com.kingfebri.febritok.minivids.data.model.ChatThread
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    uiState: MainUiState,
    onOpenThread: (ChatThread) -> Unit,
    onCloseThread: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = uiState.activeChatThread
    if (activeThread == null) {
        ChatThreadListView(
            uiState = uiState,
            onOpenThread = onOpenThread,
            onOpenSettings = onOpenSettings,
            modifier = modifier
        )
    } else {
        ChatRoomView(
            thread = activeThread,
            uiState = uiState,
            onBack = onCloseThread,
            onSendMessage = onSendMessage,
            onOpenSettings = onOpenSettings,
            modifier = modifier
        )
    }
}

@Composable
private fun ChatThreadListView(
    uiState: MainUiState,
    onOpenThread: (ChatThread) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isReady = uiState.isFirebaseConfigured && uiState.isOnline

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Chat",
                    color = MiniVidsColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Pesan & Komunitas FEBRI TOK",
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            ChatStatusBadge(
                isFirebaseReady = uiState.isFirebaseConfigured,
                isOnline = uiState.isOnline
            )
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        // Status banner when backend unconfigured or offline
        if (!isReady || uiState.chatErrorNote != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MiniVidsColors.Surface)
                    .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = if (!uiState.isFirebaseConfigured) MiniVidsColors.AccentRed else MiniVidsColors.AccentCyan,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !uiState.isFirebaseConfigured -> "Layanan chat belum dikonfigurasi"
                            !uiState.isOnline -> "Sedang offline"
                            else -> "Koneksi chat bermasalah"
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            !uiState.isFirebaseConfigured -> "Tambahkan app/google-services.json dan aktifkan Cloud Firestore agar pengiriman pesan aktif."
                            !uiState.isOnline -> "Sambungkan internet untuk mengirim dan menerima pesan terbaru."
                            else -> uiState.chatErrorNote.orEmpty()
                        },
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                if (!uiState.isFirebaseConfigured) {
                    TextButton(onClick = onOpenSettings) {
                        Text("Atur", color = MiniVidsColors.AccentRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(uiState.chatThreads, key = { it.id }) { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MiniVidsColors.Surface)
                        .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(14.dp))
                        .clickable { onOpenThread(thread) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.dp,
                                color = if (thread.isGlobal) MiniVidsColors.AccentCyan else MiniVidsColors.AccentRed,
                                shape = CircleShape
                            )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = thread.title,
                                color = MiniVidsColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (thread.lastTimestamp > 0L) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatTime(thread.lastTimestamp),
                                    color = MiniVidsColors.TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = thread.lastMessage.ifBlank { thread.subtitle },
                            color = MiniVidsColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatRoomView(
    thread: ChatThread,
    uiState: MainUiState,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var messageInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val canSend = uiState.isFirebaseConfigured && uiState.isOnline && uiState.authUser != null

    LaunchedEffect(uiState.chatMessages.size) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MiniVidsColors.Surface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                contentDescription = null,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(0.5.dp, MiniVidsColors.Border, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = thread.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        !uiState.isFirebaseConfigured -> "Belum terhubung ke Firebase"
                        !uiState.isOnline -> "Offline • menampilkan riwayat cache"
                        uiState.authUser == null -> "Online • login Google untuk mengirim pesan"
                        else -> "Online • siap berkirim pesan"
                    },
                    color = when {
                        canSend -> MiniVidsColors.AccentCyan
                        else -> MiniVidsColors.TextSecondary
                    },
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        // Messages area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (uiState.chatMessages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = MiniVidsColors.TextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = when {
                            !uiState.isFirebaseConfigured -> "Ruang chat siap dipakai setelah Firebase Firestore dikonfigurasi (app/google-services.json)."
                            !uiState.isOnline -> "Belum ada pesan tersimpan di perangkat saat offline."
                            else -> "Belum ada pesan di ruang ini.\nMulai obrolan sekarang!"
                        },
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )
                    if (!uiState.isFirebaseConfigured || uiState.authUser == null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (!uiState.isFirebaseConfigured) "Buka Setelan Firebase" else "Login Google",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.chatMessages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        // Bottom composer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MiniVidsColors.Surface)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (!canSend) {
                Text(
                    text = when {
                        !uiState.isFirebaseConfigured -> "Pengiriman dinonaktifkan sampai Firebase dikonfigurasi di Setelan."
                        !uiState.isOnline -> "Mode offline — sambungkan internet untuk mengirim pesan."
                        else -> "Login dengan Google di menu Setelan untuk mulai mengirim pesan."
                    },
                    color = MiniVidsColors.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = {
                        Text(
                            text = if (canSend) "Tulis pesan..." else "Layanan chat belum siap",
                            color = MiniVidsColors.TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    enabled = canSend && !uiState.isSendingChat,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MiniVidsColors.AccentRed,
                        unfocusedBorderColor = MiniVidsColors.Border,
                        disabledBorderColor = MiniVidsColors.Border,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = MiniVidsColors.TextMuted,
                        cursorColor = MiniVidsColors.AccentRed,
                        focusedContainerColor = MiniVidsColors.Background,
                        unfocusedContainerColor = MiniVidsColors.Background,
                        disabledContainerColor = MiniVidsColors.Background
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        val toSend = messageInput.trim()
                        if (toSend.isNotEmpty()) {
                            onSendMessage(toSend)
                            messageInput = ""
                        }
                    },
                    enabled = canSend && messageInput.isNotBlank() && !uiState.isSendingChat,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend && messageInput.isNotBlank()) MiniVidsColors.AccentRed
                            else MiniVidsColors.SurfaceElevated
                        )
                ) {
                    if (uiState.isSendingChat) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Kirim",
                            tint = if (canSend && messageInput.isNotBlank()) Color.White else MiniVidsColors.TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val alignment = if (message.isMine) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isMine) MiniVidsColors.AccentRed else MiniVidsColors.SurfaceElevated
    val shape = if (message.isMine) {
        RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
    } else {
        RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        if (!message.isMine) {
            Text(
                text = message.senderName,
                color = MiniVidsColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
            )
        }
        Box(
            modifier = Modifier
                .widthIn(max = 270.dp)
                .clip(shape)
                .background(bubbleColor)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = message.text,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
        Text(
            text = formatTime(message.timestamp),
            color = MiniVidsColors.TextMuted,
            fontSize = 9.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ChatStatusBadge(
    isFirebaseReady: Boolean,
    isOnline: Boolean
) {
    val (label, color, icon) = when {
        !isFirebaseReady -> Triple("Belum Siap", MiniVidsColors.AccentRed, Icons.Rounded.CloudOff)
        !isOnline -> Triple("Offline", MiniVidsColors.TextSecondary, Icons.Rounded.CloudOff)
        else -> Triple("Terhubung", MiniVidsColors.AccentCyan, Icons.Rounded.CloudDone)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(0.5.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Text(text = label, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return try {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    } catch (_: Exception) {
        ""
    }
}
