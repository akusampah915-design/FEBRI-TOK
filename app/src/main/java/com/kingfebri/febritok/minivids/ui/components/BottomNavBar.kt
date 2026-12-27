package com.kingfebri.febritok.minivids.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.ui.AppTab
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors

@Composable
fun BottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onPickGalleryVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MiniVidsColors.NavBarBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MiniVidsColors.Border
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                label = "Beranda",
                icon = if (currentTab == AppTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = currentTab == AppTab.HOME,
                onClick = { onSelectTab(AppTab.HOME) },
                modifier = Modifier.weight(1f)
            )

            NavItem(
                label = "Chat",
                icon = if (currentTab == AppTab.CHAT) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                selected = currentTab == AppTab.CHAT,
                onClick = { onSelectTab(AppTab.CHAT) },
                modifier = Modifier.weight(1f)
            )

            // Iconic TikTok-style center "+" button for picking video from gallery cleanly
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onPickGalleryVideo
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = (-3).dp)
                        .width(42.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MiniVidsColors.AccentCyan)
                )
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp)
                        .width(42.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MiniVidsColors.AccentRed)
                )
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Galeri",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            NavItem(
                label = "Favorit",
                icon = if (currentTab == AppTab.FAVORITES) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                selected = currentTab == AppTab.FAVORITES,
                onClick = { onSelectTab(AppTab.FAVORITES) },
                modifier = Modifier.weight(1f)
            )

            NavItem(
                label = "Profil",
                icon = if (currentTab == AppTab.PROFILE || currentTab == AppTab.SETTINGS) {
                    Icons.Rounded.Person
                } else {
                    Icons.Outlined.PersonOutline
                },
                selected = currentTab == AppTab.PROFILE || currentTab == AppTab.SETTINGS,
                onClick = { onSelectTab(AppTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) MiniVidsColors.TextPrimary else MiniVidsColors.TextMuted
    Column(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
