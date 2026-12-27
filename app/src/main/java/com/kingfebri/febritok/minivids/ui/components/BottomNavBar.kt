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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Sms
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kingfebri.febritok.minivids.ui.AppTab
import com.kingfebri.febritok.minivids.ui.theme.MiniVidsColors

@Composable
fun BottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onPickGalleryVideo: () -> Unit,
    inboxBadgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = Color(0xFF1F1F24)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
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
                label = "Toko",
                icon = if (currentTab == AppTab.FAVORITES) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag,
                selected = currentTab == AppTab.FAVORITES,
                onClick = { onSelectTab(AppTab.FAVORITES) },
                modifier = Modifier.weight(1f)
            )

            // Iconic TikTok-style center "+" button for adding video cleanly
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
                        .offset(x = (-3.5).dp)
                        .width(42.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MiniVidsColors.AccentCyan)
                )
                Box(
                    modifier = Modifier
                        .offset(x = 3.5.dp)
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
                        contentDescription = "Tambah",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            NavItem(
                label = "Kotak Masuk",
                icon = if (currentTab == AppTab.CHAT) Icons.Rounded.Sms else Icons.Outlined.Sms,
                selected = currentTab == AppTab.CHAT,
                badgeCount = inboxBadgeCount,
                onClick = { onSelectTab(AppTab.CHAT) },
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
    badgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) Color.White else Color(0xFF9C9CA6)
    Column(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(23.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 8.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(MiniVidsColors.AccentRed)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
