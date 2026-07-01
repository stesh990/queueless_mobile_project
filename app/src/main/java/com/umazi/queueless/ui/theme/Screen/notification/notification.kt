package com.umazi.queueless.ui.theme.Screen.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

data class NotificationItem(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val icon: ImageVector,
    val iconBackground: Color,
    val isRead: Boolean = false,
    val category: String = "General"
)

@Composable
fun NotificationScreen(navController: NavHostController) {
    // Queueless branding colors (from Queue History)
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

    val notificationsList = remember {
        mutableStateListOf(
            NotificationItem(1, "Booking Confirmed", "Your booking at City Hospital - OPD has been confirmed.", "2 hours ago", Icons.Default.CheckCircle, Color(0xFF10B981).copy(alpha = 0.1f), false, "Hospital"),
            NotificationItem(2, "Queue Update", "You are now #3 in the queue at Equity Bank.", "5 hours ago", Icons.Default.Timer, Color(0xFFFBBF24).copy(alpha = 0.1f), true, "Bank"),
            NotificationItem(3, "Ticket Generated", "A new ticket #A-142 has been generated.", "Yesterday", Icons.Default.ConfirmationNumber, Color(0xFF58A6FF).copy(alpha = 0.1f), false, "Public")
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("ALL", "UNREAD")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Header (Queue History Style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryColor)
                .padding(top = 48.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "NOTIFICATIONS",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    if (notificationsList.any { !it.isRead }) {
                        Text(
                            text = "${notificationsList.count { !it.isRead }} NEW LOGS",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = { notificationsList.clear() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = Color.White)
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = primaryColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[selectedTab]), color = primaryColor)
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                )
            }
        }

        val filtered = if (selectedTab == 1) notificationsList.filter { !it.isRead } else notificationsList

        if (filtered.isEmpty()) {
            EmptyNotifications(if (selectedTab == 1) "NO UNREAD LOGS" else "DATABASE EMPTY")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { notification ->
                    TechNotificationCard(
                        notification = notification,
                        primaryColor = primaryColor,
                        onDelete = { notificationsList.remove(notification) },
                        onMarkAsRead = {
                            val idx = notificationsList.indexOf(notification)
                            if (idx != -1) notificationsList[idx] = notification.copy(isRead = true)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TechNotificationCard(notification: NotificationItem, primaryColor: Color, onDelete: () -> Unit, onMarkAsRead: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { if (!notification.isRead) onMarkAsRead() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier.size(40.dp).background(primaryColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(notification.icon, contentDescription = null, tint = primaryColor, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = notification.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (notification.isRead) Color.Gray else Color.Black)
                    Text(text = notification.time, fontSize = 9.sp, color = Color.Gray)
                }
                Text(text = notification.category.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Black, color = primaryColor, modifier = Modifier.padding(top = 2.dp), letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = notification.description, fontSize = 12.sp, color = if (notification.isRead) Color.Gray else Color.DarkGray, lineHeight = 16.sp)
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).align(Alignment.CenterVertically)) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.LightGray, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun EmptyNotifications(message: String) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.NotificationsNone, contentDescription = null, modifier = Modifier.size(64.dp).alpha(0.2f), tint = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.LightGray, letterSpacing = 2.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationScreenPreview() {
    NotificationScreen(rememberNavController())
}