package com.umazi.queueless.ui.theme.Screen.my_bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.umazi.queueless.data.AuthViewModel

data class Booking(
    val id: String = "",
    val service: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val status: String = "Confirmed",
    val isPriority: Boolean = false,
    val userEmail: String = ""
)

@Composable
fun MyBookingsScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    
    val auth = if (isPreview) null else FirebaseAuth.getInstance()
    val userId = auth?.currentUser?.uid ?: ""
    
    var bookings by remember { mutableStateOf<List<Booking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Queueless branding colors
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"

    LaunchedEffect(userId) {
        if (isPreview) {
            bookings = listOf(
                Booking("BK-001", "Hospital", "2024-06-30", "10:00 AM", "Kenyatta Hospital", "Confirmed")
            )
            isLoading = false
            return@LaunchedEffect
        }

        if (userId.isNotEmpty()) {
            val database = FirebaseDatabase.getInstance(dbUrl).getReference("Bookings")
            val query = database.orderByChild("userId").equalTo(userId)
            
            query.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val bookingList = mutableListOf<Booking>()
                    for (data in snapshot.children) {
                        val booking = Booking(
                            id = data.child("bookingId").value?.toString() ?: "",
                            service = data.child("category").value?.toString() ?: "N/A",
                            date = data.child("date").value?.toString() ?: "",
                            time = data.child("time").value?.toString() ?: "",
                            location = data.child("category").value?.toString() ?: "", // Using category as location if not separate
                            status = data.child("status").value?.toString() ?: "Confirmed",
                            isPriority = data.child("isPriority").value as? Boolean ?: false,
                            userEmail = data.child("userEmail").value?.toString() ?: "N/A"
                        )
                        // Only show non-cancelled and non-served bookings in "My Bookings"
                        if (booking.status != "Cancelled" && booking.status != "Served" && booking.status != "Aborted") {
                            bookingList.add(booking)
                        }
                    }
                    bookings = bookingList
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
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Header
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
                        text = "MY BOOKINGS",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "YOUR ACTIVE SESSIONS",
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
        } else if (bookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No bookings were made",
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
                items(items = bookings, key = { it.id }) { booking ->
                    TechBookingCard(booking, primaryColor) {
                        authViewModel.updateBookingStatus(booking.id, "Cancelled")
                    }
                }
                item { Spacer(modifier = Modifier.height(55.dp)) }
            }
        }
    }
}

@Composable
fun TechBookingCard(booking: Booking, primaryColor: Color, onCancel: () -> Unit) {
    val statusColor = when(booking.status) {
        "Confirmed" -> Color(0xFF2E7D32)
        "Cancelled" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = booking.id, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
                ) {
                    Text(text = booking.status.uppercase(), color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), letterSpacing = 1.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = booking.service.uppercase(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black, letterSpacing = 1.sp)
            Text(text = "BOOKED BY: ${booking.userEmail}", fontSize = 11.sp, color = primaryColor, fontWeight = FontWeight.Bold)

            if (booking.isPriority) {
                Text(text = "PRIORITY BOOKING", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            BookingMetric(Icons.Default.CalendarToday, booking.date + " • " + booking.time, primaryColor)
            Spacer(modifier = Modifier.height(8.dp))
            BookingMetric(Icons.Default.LocationOn, booking.location, primaryColor)

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                ) {
                    Text("CANCEL", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { /* Details logic */ },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("DETAILS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BookingMetric(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
private fun MyBookingsPreview() {
    MyBookingsScreen(rememberNavController())
}
