package com.umazi.queueless.ui.theme.Screen.Home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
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
import com.umazi.queueless.R
import com.umazi.queueless.data.AuthViewModel
import com.umazi.queueless.navigation.*
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeScreen(navController: NavHostController) {
    var selectedItem by remember { mutableIntStateOf(0) }
    
    // Check if we are in preview mode to avoid Firebase initialization errors
    val isPreview = LocalInspectionMode.current
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"
    
    // Initialize Firebase only if not in preview
    val firebaseAuth = if (isPreview) null else FirebaseAuth.getInstance()
    val currentUser = firebaseAuth?.currentUser
    val database = if (isPreview) null else FirebaseDatabase.getInstance(dbUrl)
    
    var userName by remember { mutableStateOf(currentUser?.displayName ?: "User") }
    var activeBooking by remember { mutableStateOf<Map<String, Any>?>(null) }

    // Queue states
    var queuePosition by remember { mutableIntStateOf(0) }
    var isFirstInQueue by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }

    // Fetch user name, active booking, and queue position
    LaunchedEffect(currentUser?.uid) {
        if (isPreview || currentUser == null || database == null) {
            return@LaunchedEffect
        }
        
        val uid = currentUser.uid
        
        // Fetch Name
        database.getReference("Users").child(uid).get().addOnSuccessListener { snapshot ->
            snapshot.child("name").value?.toString()?.let { userName = it }
        }

        // Fetch Latest Active Booking
        val bookingsQuery = database.getReference("Bookings")
            .orderByChild("userId")
            .equalTo(uid)
            .limitToLast(1)

        bookingsQuery.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val latest = snapshot.children.firstOrNull()
                val status = latest?.child("status")?.value?.toString()
                if (latest != null && status != "Cancelled" && status != "Served" && status != "Aborted") {
                    activeBooking = latest.value as? Map<String, Any>
                } else {
                    activeBooking = null
                }
            }
            override fun onCancelled(error: DatabaseError) {
            }
        })

        // Live Queue Monitoring
        val queueRef = database.getReference("queue").orderByChild("timestamp")
        queueRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val queueList = snapshot.children.toList()
                val firstId = queueList.firstOrNull()?.child("userId")?.value?.toString()
                isFirstInQueue = firstId == uid
                
                val userEntry = queueList.find { it.child("userId").value == uid }
                queuePosition = if (userEntry != null) {
                    queueList.indexOf(userEntry) + 1
                } else {
                    0
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
    
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                val items = listOf(
                    Triple(Icons.Default.Home, "Home", ROUTE_HOME),
                    Triple(Icons.Default.ConfirmationNumber, "Bookings", ROUTE_BOOKINGS),
                    Triple(Icons.Default.Queue, "Live Queue", ROUTE_LIVE_QUEUE),
                    Triple(Icons.Default.Person, "Profile", ROUTE_PROFILE)
                )
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.first, contentDescription = item.second) },
                        label = { Text(item.second) },
                        selected = selectedItem == index,
                        onClick = { 
                            selectedItem = index
                            navController.navigate(item.third)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryColor,
                            selectedTextColor = primaryColor,
                            unselectedIconColor = Color.Black,
                            unselectedTextColor = Color.Black,
                            indicatorColor = primaryColor.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryColor)
                    .padding(top = 48.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(text = "QUEUELESS", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
                        Text(text = "Welcome back, $userName", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { navController.navigate(ROUTE_NOTIFICATION) },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Promo Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(modifier = Modifier.height(180.dp)) {
                        Column(modifier = Modifier.weight(1f).padding(20.dp), verticalArrangement = Arrangement.Center) {
                            Text(text = "Skip the queue\nsave your time", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Book your Service and get served hassle-free", color = Color.Black, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            val isWaitMode = queuePosition > 1
                            val isReadyMode = isFirstInQueue
                            val isJoinMode = queuePosition == 0
                            
                            Button(
                                onClick = { 
                                    when {
                                        isJoinMode -> {
                                            authViewModel.joinQueue { success ->
                                                if (success) Toast.makeText(context, "Joined Queue!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        isReadyMode -> navController.navigate(ROUTE_BOOKINGS)
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                enabled = !isWaitMode,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isReadyMode) Color(0xFF2E7D32) else primaryColor,
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = when {
                                        isJoinMode -> "JOIN QUEUE"
                                        isReadyMode -> "BOOK NOW"
                                        else -> "WAITING (#$queuePosition)"
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        Image(painter = painterResource(id = R.drawable.elderly_image), contentDescription = null, modifier = Modifier.width(130.dp).fillMaxHeight(), contentScale = ContentScale.Crop)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Priority Assistance Section
                Text(text = "PRIORITY ASSISTANCE", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryColor.copy(alpha = 0.05f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryColor.copy(alpha = 0.1f)),
                    onClick = { navController.navigate(ROUTE_ACCESSIBILITY_BOOKING) }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp), color = primaryColor) {
                            Icon(Icons.Default.WheelchairPickup, contentDescription = null, tint = Color.White, modifier = Modifier.padding(10.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = "Accessibility services", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                            Text(text = "Priority booking for disabled and seniors", fontSize = 13.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = primaryColor)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Categories
                Text(text = "Categories", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TechCategoryItem(Icons.Default.LocalHospital, "Hospital", primaryColor) { navController.navigate("$ROUTE_BOOKINGS?category=Hospital") }
                    TechCategoryItem(Icons.Default.AccountBalance, "Bank", primaryColor) { navController.navigate("$ROUTE_BOOKINGS?category=Bank") }
                    TechCategoryItem(Icons.Default.School, "University", primaryColor) { navController.navigate("$ROUTE_BOOKINGS?category=University") }
                    TechCategoryItem(Icons.Default.LocationCity, "Public", primaryColor) { navController.navigate("$ROUTE_BOOKINGS?category=Public") }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Current Status
                Text(text = "CURRENT STATUS", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                if (activeBooking != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { navController.navigate(ROUTE_LIVE_QUEUE) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = activeBooking!!["category"]?.toString() ?: "Location", color = Color.Black, fontWeight = FontWeight.Bold)
                                Text(text = activeBooking!!["userEmail"]?.toString() ?: "", color = Color.Gray, fontSize = 10.sp)
                                Text(text = "ACTIVE", color = primaryColor, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val bookingId = activeBooking!!["bookingId"]?.toString() ?: ""
                            val shortId = if (bookingId.length > 6) bookingId.takeLast(6) else bookingId
                            Text(text = "Queue: #$shortId", color = Color.Gray, fontSize = 13.sp)
                            
                            val pos = (activeBooking!!["position"]?.toString()?.toIntOrNull() ?: 1).toFloat()
                            val ahead = (activeBooking!!["clientsAhead"]?.toString()?.toIntOrNull() ?: 0).toFloat()
                            val progress = if (pos > 0) 1f - (ahead / pos).coerceIn(0f, 1f) else 0.5f

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).height(4.dp),
                                color = primaryColor,
                                trackColor = primaryColor.copy(alpha = 0.1f)
                            )
                            
                            val eta = (activeBooking!!["clientsAhead"]?.toString()?.toIntOrNull() ?: 0) * 10 // Assuming 10 mins per client
                            Text(text = "ETA: ${if (eta > 0) "$eta MINUTES" else "READY"}", color = primaryColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Box(modifier = Modifier.padding(32.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No active sessions. Start a booking!", color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TechCategoryItem(icon: ImageVector, label: String, accent: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp).clickable { onClick() }) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Preview
@Composable
fun Homescreenprev() {
    HomeScreen(rememberNavController())
}
