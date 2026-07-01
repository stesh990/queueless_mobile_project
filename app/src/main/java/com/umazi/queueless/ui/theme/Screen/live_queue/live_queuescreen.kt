package com.umazi.queueless.ui.theme.Screen.live_queue

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun LiveQueueScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"
    
    // Initialize components safely for preview
    val authViewModel = remember { AuthViewModel(navController, context) }
    val database = if (isPreview) null else FirebaseDatabase.getInstance(dbUrl)
    val auth = if (isPreview) null else FirebaseAuth.getInstance()
    val userId = auth?.currentUser?.uid ?: ""

    var currentPosition by remember { mutableStateOf("...") }
    var clientsAhead by remember { mutableStateOf("...") }
    var bookingStatus by remember { mutableStateOf("Checking...") }
    var currentBookingId by remember { mutableStateOf<String?>(null) }

    // Listen for the most recent booking
    LaunchedEffect(userId) {
        if (isPreview || userId.isEmpty() || database == null) {
            if (isPreview) {
                currentPosition = "1"
                clientsAhead = "0"
                bookingStatus = "Confirmed"
            }
            return@LaunchedEffect
        }
        
        val bookingsRef = database.getReference("Bookings")
        val userBookingQuery = bookingsRef.orderByChild("userId").equalTo(userId).limitToLast(1)

        userBookingQuery.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val latestBooking = snapshot.children.firstOrNull()
                if (latestBooking != null) {
                    currentBookingId = latestBooking.child("bookingId").value?.toString()
                    val myCategory = latestBooking.child("category").value?.toString() ?: ""
                    val myTimestamp = latestBooking.child("timestamp").value as? Long ?: 0L
                    bookingStatus = latestBooking.child("status").value?.toString() ?: "Unknown"

                    // SECONDARY QUERY: Find position relative to others in the SAME category
                    if (bookingStatus == "Confirmed" && myCategory.isNotEmpty()) {
                        bookingsRef.orderByChild("category").equalTo(myCategory)
                            .addValueEventListener(object : ValueEventListener {
                                override fun onDataChange(catSnapshot: DataSnapshot) {
                                    // Get all confirmed bookings for this specific place, ordered by time
                                    val activeInSamePlace = catSnapshot.children.filter {
                                        it.child("status").value == "Confirmed"
                                    }.sortedBy { it.child("timestamp").value as? Long ?: 0L }

                                    val myIndex = activeInSamePlace.indexOfFirst { it.child("userId").value == userId }
                                    
                                    if (myIndex != -1) {
                                        currentPosition = (myIndex + 1).toString()
                                        clientsAhead = myIndex.toString()
                                    } else {
                                        // Fallback if not found in active list (e.g. just served)
                                        currentPosition = "..."
                                        clientsAhead = "0"
                                    }
                                }
                                override fun onCancelled(error: DatabaseError) {}
                            })
                    } else {
                        currentPosition = "N/A"
                        clientsAhead = "0"
                    }
                } else {
                    bookingStatus = "No Active Booking"
                    currentPosition = "N/A"
                    clientsAhead = "0"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                bookingStatus = "Error loading data"
            }
        })
    }

    // Queueless branding colors (from Queue History)
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)
    val successColor = Color(0xFF2E7D32)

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPulseIndicator(if (bookingStatus == "Aborted") Color.Red else Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (bookingStatus == "Aborted") "SESSION TERMINATED" else "LIVE DATA STREAM",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                    Text(
                        text = "LIVE QUEUE",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Ticket Info (Queue History Card Style)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (bookingStatus == "Aborted") "STATUS: ABORTED" else "CURRENT POSITION", 
                        color = if (bookingStatus == "Aborted") Color.Red else Color.Gray, 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold, 
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = currentPosition, 
                        color = if (bookingStatus == "Aborted") Color.LightGray else primaryColor, 
                        fontSize = 72.sp, 
                        fontWeight = FontWeight.Black
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Groups, 
                            contentDescription = null, 
                            tint = if (bookingStatus == "Aborted") Color.Gray else primaryColor, 
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (bookingStatus == "Aborted") "SESSION INACTIVE" else "$clientsAhead CLIENTS AHEAD", 
                            color = Color.Black, 
                            fontSize = 13.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Status Flow
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StatusStep("JOINED", bookingStatus != "No Active Booking", primaryColor)
                        StatusStep("PROCESS", bookingStatus == "Confirmed" || bookingStatus == "Served", primaryColor)
                        StatusStep("READY", bookingStatus == "Served", successColor)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    LinearProgressIndicator(
                        progress = { 
                            when(bookingStatus) {
                                "Served" -> 1f
                                "Confirmed" -> 0.6f
                                "Aborted" -> 0f
                                else -> 0.2f
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = if (bookingStatus == "Aborted") Color.Red else primaryColor,
                        trackColor = primaryColor.copy(alpha = 0.1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "SYSTEM METRICS", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricRow("TOTAL QUEUE", "45", primaryColor, Icons.Default.Groups)
                MetricRow("SERVED TODAY", "138", successColor, Icons.Default.CheckCircle)
                MetricRow("AVG. LATENCY", "12 MIN", Color(0xFFF57C00), Icons.Default.AccessTime)
            }

            Spacer(modifier = Modifier.height(29.dp))

            var alertsActive by remember { mutableStateOf(false) }

            Button(
                onClick = { 
                    alertsActive = !alertsActive
                    val message = if (alertsActive) "Alerts Activated: You will be notified of changes" else "Alerts Deactivated"
                    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = bookingStatus != "Aborted",
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (alertsActive) successColor else primaryColor
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    if (alertsActive) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone, 
                    contentDescription = null, 
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    if (alertsActive) "ALERTS ACTIVE" else "ACTIVATE ALERTS", 
                    color = Color.White, 
                    fontWeight = FontWeight.Bold, 
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { 
                    currentBookingId?.let { id ->
                        authViewModel.updateBookingStatus(id, "Aborted") {
                            android.widget.Toast.makeText(context, "Session Aborted and Updated in Database", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = bookingStatus != "Aborted" && currentBookingId != null,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
            ) {
                Text("ABORT SESSION", color = Color.Red, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }

            Spacer(modifier = Modifier.height(55.dp))
        }
    }
}

@Composable
fun MetricRow(label: String, value: String, color: Color, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = label, color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun StatusStep(label: String, active: Boolean, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (active) color else Color.LightGray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = if (active) Color.Black else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusPulseIndicator(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 2f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Restart), label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 0f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Restart), label = "alpha"
    )

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(12.dp)) {
            drawCircle(color = color, radius = size.minDimension / 2 * scale, alpha = alpha)
            drawCircle(color = color, radius = size.minDimension / 3)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiveQueueScreenPreview() {
    LiveQueueScreen(rememberNavController())
}