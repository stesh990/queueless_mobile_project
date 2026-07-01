package com.umazi.queueless.ui.theme.Screen.queue_history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun Queue_History(modifier: Modifier = Modifier) {
    val isPreview = LocalInspectionMode.current
    val auth = if (isPreview) null else FirebaseAuth.getInstance()
    val userId = auth?.currentUser?.uid ?: ""
    
    var historyItems by remember { mutableStateOf<List<QueueHistoryItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Queueless branding colors
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"

    LaunchedEffect(userId) {
        if (isPreview) {
            historyItems = listOf(
                QueueHistoryItem("BK-001", "Bank", "2024-06-25", "11:00 AM", "KCB Bank", "Served")
            )
            isLoading = false
            return@LaunchedEffect
        }

        if (userId.isNotEmpty()) {
            val database = FirebaseDatabase.getInstance(dbUrl).getReference("Bookings")
            val query = database.orderByChild("userId").equalTo(userId)
            
            query.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val itemList = mutableListOf<QueueHistoryItem>()
                    for (data in snapshot.children) {
                        val item = QueueHistoryItem(
                            ticketNumber = data.child("bookingId").value?.toString() ?: "N/A",
                            service = data.child("category").value?.toString() ?: "N/A",
                            date = data.child("date").value?.toString() ?: "N/A",
                            time = data.child("time").value?.toString() ?: "N/A",
                            location = data.child("category").value?.toString() ?: "N/A",
                            status = data.child("status").value?.toString() ?: "Confirmed",
                            userEmail = data.child("userEmail").value?.toString() ?: "N/A"
                        )
                        // History typically shows all, or filtered by completed/cancelled
                        itemList.add(item)
                    }
                    historyItems = itemList // Show orderly (first booker on top)
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                }
            })
        } else {
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Queueless Styled Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryColor)
                .padding(top = 48.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "QUEUE HISTORY",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Your past queue sessions",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryColor)
            }
        } else if (historyItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No history available",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(items = historyItems, key = { it.ticketNumber }) { item ->
                    QueueHistoryCard(item, primaryColor)
                }
                item { Spacer(modifier = Modifier.height(55.dp)) }
            }
        }
    }
}

data class QueueHistoryItem(
    val ticketNumber: String,
    val service: String,
    val date: String,
    val time: String,
    val location: String,
    val status: String,
    val userEmail: String = ""
)

@Composable
fun QueueHistoryCard(item: QueueHistoryItem, primaryColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Ticket Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = primaryColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Ticket ID",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }
                Text(
                    text = item.ticketNumber.takeLast(6), // Show short ID
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = primaryColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF1F3F4), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Details
            HistoryDetailRow(Icons.Default.Email, "User", item.userEmail)
            Spacer(modifier = Modifier.height(12.dp))
            HistoryDetailRow(Icons.Default.Work, "Service", item.service)
            Spacer(modifier = Modifier.height(12.dp))
            HistoryDetailRow(Icons.Default.CalendarMonth, "Date", item.date)
            Spacer(modifier = Modifier.height(12.dp))
            HistoryDetailRow(Icons.Default.AccessTime, "Time", item.time)
            Spacer(modifier = Modifier.height(12.dp))
            HistoryDetailRow(Icons.Default.LocationOn, "Location", item.location)
            Spacer(modifier = Modifier.height(12.dp))
            
            val statusColor = when(item.status) {
                "Served" -> Color(0xFF2E7D32)
                "Cancelled" -> Color(0xFFD32F2F)
                "Aborted" -> Color(0xFFF57C00)
                else -> Color.Gray
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Status:", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.width(80.dp))
                Text(text = item.status.uppercase(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = statusColor)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { /* Detail Action */ },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "View Details", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun HistoryDetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1A73E8),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "$label:",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Queue_History_Preview() {
    Queue_History()
}
