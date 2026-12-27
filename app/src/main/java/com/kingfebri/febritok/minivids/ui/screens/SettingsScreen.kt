package com.kingfebri.febritok.minivids.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.R
import com.kingfebri.febritok.minivids.data.cache.MediaCacheManager
import com.kingfebri.febritok.minivids.ui.MainUiState
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onSaveApiUrl: (String) -> Unit,
    onRefresh: () -> Unit,
    onPickLocalVideos: () -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSaveGoogleClientId: (String) -> Unit,
    onToggleMute: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember { mutableStateOf(uiState.apiUrl) }
    var clientIdInput by remember { mutableStateOf(uiState.googleWebClientId) }
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.apiUrl) {
        if (urlInput.isBlank() && uiState.apiUrl.isNotBlank()) {
            urlInput = uiState.apiUrl
        }
    }

    LaunchedEffect(uiState.googleWebClientId) {
        if (clientIdInput.isBlank() && uiState.googleWebClientId.isNotBlank()) {
            clientIdInput = uiState.googleWebClientId
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiniVidsColors.Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_febri_tok),
                contentDescription = "FEBRI TOK",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    color = MiniVidsColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "API / Setelan & Akun  •  v1.1.0",
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (uiState.isOnline) "Koneksi: Online" else "Koneksi: Offline",
                    color = if (uiState.isOnline) MiniVidsColors.AccentCyan else MiniVidsColors.AccentRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = MiniVidsColors.Border)

        // Google Sign-In / Account Card
        SettingsCard(title = "Akun Google") {
            val user = uiState.authUser
            if (user != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = MiniVidsColors.AccentCyan,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.displayName,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = user.email,
                            color = MiniVidsColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        enabled = !uiState.isAuthBusy,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Keluar",
                            tint = MiniVidsColors.AccentRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Keluar", color = MiniVidsColors.AccentRed, fontSize = 12.sp)
                    }
                }
            } else {
                Text(
                    text = "Masuk atau daftar dengan akun Google menggunakan Android Credential Manager / Firebase Auth.",
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onSignInWithGoogle,
                    enabled = !uiState.isAuthBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isAuthBusy) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Login / Daftar dengan Google", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val statusText = when {
                uiState.isFirebaseConfigured -> "Status: Firebase aktif (Auth + Chat siap)"
                uiState.isGoogleClientIdConfigured -> "Status: Web Client ID siap (Chat butuh Firebase)"
                else -> "Status: Belum dikonfigurasi (aman, tidak crash)"
            }
            Text(
                text = statusText,
                color = if (uiState.isFirebaseConfigured) MiniVidsColors.AccentCyan else MiniVidsColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = clientIdInput,
                onValueChange = { clientIdInput = it },
                placeholder = {
                    Text(
                        "Web Client ID OAuth (opsional)",
                        color = MiniVidsColors.TextMuted,
                        fontSize = 12.sp
                    )
                },
                singleLine = true,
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
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { onSaveGoogleClientId(clientIdInput) }) {
                    Text("Simpan Web Client ID", color = MiniVidsColors.AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "Panduan singkat konfigurasi:\n1. Letakkan google-services.json di folder app/.\n2. Aktifkan Authentication (Google) & Cloud Firestore di Firebase Console.\n3. Tambahkan SHA-1 keystore ke pengaturan aplikasi Android di Firebase.",
                color = MiniVidsColors.TextMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MiniVidsColors.Background)
                    .padding(10.dp)
            )
        }

        // Local Device Video Picker Card
        SettingsCard(title = "Video Lokal HP") {
            Text(
                text = "Pilih video langsung dari penyimpanan HP untuk diputar di FEBRI TOK tanpa internet (${uiState.localVideos.size} video lokal tersimpan di daftar).",
                color = MiniVidsColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onPickLocalVideos,
                colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pilih Video dari HP", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Server API JSON Configuration Card
        SettingsCard(title = "Server API Video (JSON)") {
            Text(
                text = "Mendukung array JSON, objek terbungkus (videos/data/items/results/feed), dan variasi field umum (video_url, url, src, stream_url, media_url).",
                color = MiniVidsColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                placeholder = {
                    Text(
                        "https://server-kamu.com/videos.json",
                        color = MiniVidsColors.TextMuted,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MiniVidsColors.AccentRed,
                    unfocusedBorderColor = MiniVidsColors.Border,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = MiniVidsColors.AccentRed,
                    focusedContainerColor = MiniVidsColors.Background,
                    unfocusedContainerColor = MiniVidsColors.Background
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onSaveApiUrl(urlInput) },
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan & Muat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Refresh", color = Color.White, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Contoh Format JSON Fleksibel:",
                color = MiniVidsColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "[\n  {\n    \"id\": \"1\",\n    \"title\": \"Judul Video\",\n    \"author\": \"kingfebri\",\n    \"video_url\": \"https://.../video.mp4\",\n    \"tag\": \"hiburan\"\n  }\n]",
                color = MiniVidsColors.AccentCyan,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MiniVidsColors.Background)
                    .padding(10.dp)
            )
        }

        // Offline Cache Card
        SettingsCard(title = "Auto-Cache Offline") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Penyimpanan Cache Internal",
                        color = MiniVidsColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${uiState.offlineVideos.size} video siap offline  •  Maks. 250 MB",
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = MediaCacheManager.formatBytes(uiState.cacheSizeBytes),
                    color = MiniVidsColors.AccentCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { showClearDialog = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MiniVidsColors.AccentRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Bersihkan Cache Streaming",
                    color = MiniVidsColors.AccentRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Player Preferences Card
        SettingsCard(title = "Pemutar Video") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bisukan Suara (Mute)",
                        color = MiniVidsColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Simpan preferensi audio saat membuka feed.",
                        color = MiniVidsColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = uiState.isMuted,
                    onCheckedChange = { onToggleMute() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MiniVidsColors.AccentRed,
                        uncheckedThumbColor = MiniVidsColors.TextSecondary,
                        uncheckedTrackColor = MiniVidsColors.Background
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ID: com.kingfebri.febritok.minivids",
                color = MiniVidsColors.TextMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "FEBRI TOK  •  Watermark: KING FEBRI",
                color = MiniVidsColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MiniVidsColors.SurfaceElevated,
            title = { Text("Bersihkan Cache?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Semua video streaming yang tersimpan di cache internal akan dihapus. File video lokal di HP tetap aman.",
                    color = MiniVidsColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearCache()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MiniVidsColors.AccentRed)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Batal", color = MiniVidsColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MiniVidsColors.Surface)
            .border(0.5.dp, MiniVidsColors.Border, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            color = MiniVidsColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}
