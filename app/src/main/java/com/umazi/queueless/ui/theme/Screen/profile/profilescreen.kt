package com.umazi.queueless.ui.theme.Screen.profile

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umazi.queueless.R
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.umazi.queueless.data.AuthViewModel
import com.umazi.queueless.navigation.*

@Composable
fun ProfileScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    
    val firebaseAuth = if (isPreview) null else com.google.firebase.auth.FirebaseAuth.getInstance()
    val currentUser = firebaseAuth?.currentUser
    
    var userName by remember { mutableStateOf(currentUser?.displayName ?: "User Name") }
    var userEmail by remember { mutableStateOf(currentUser?.email ?: "email@example.com") }
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"

    // Fetch name from Database if displayName is null
    LaunchedEffect(currentUser?.uid) {
        if (isPreview || currentUser == null) return@LaunchedEffect
        
        currentUser.uid.let { uid ->
            val database = com.google.firebase.database.FirebaseDatabase.getInstance(dbUrl).getReference("Users").child(uid)
            database.get().addOnSuccessListener { snapshot ->
                snapshot.child("name").value?.toString()?.let {
                    userName = it
                }
            }
        }
    }

    // Queueless branding colors (from Queue History)
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("TERMINATE SESSION?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to disconnect from the system?", color = Color.Gray) },
            confirmButton = {
                TextButton(onClick = { 
                    showLogoutDialog = false
                    authViewModel.logout()
                }) {
                    Text("DISCONNECT", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL", color = Color.Black)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Header (Queue History Style) - Reduced size
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryColor)
                .padding(top = 32.dp, bottom = 20.dp, start = 24.dp, end = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "PROFILE",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "USER ACCESS MODULE",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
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
            // User Info Card (Queue History Card Style)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = primaryColor.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, primaryColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val initials = if (userName.isNotEmpty() && userName != "User Name") {
                                userName.split(" ").filter { it.isNotEmpty() }.let { parts ->
                                    if (parts.size >= 2) {
                                        "${parts[0][0]}${parts[1][0]}".uppercase()
                                    } else if (parts.isNotEmpty()) {
                                        parts[0][0].toString().uppercase()
                                    } else "?"
                                }
                            } else "?"
                            
                            Text(
                                text = initials,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = userName, color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = userEmail, color = Color.Gray, fontSize = 11.sp, letterSpacing = 1.sp)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ProfileStatItem("BOOKINGS", "12", primaryColor)
                        ProfileStatItem("QUEUES", "25", primaryColor)
                        ProfileStatItem("TIME", "5h 20m", primaryColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Options List
            Column(modifier = Modifier.fillMaxWidth()) {
                TechProfileOption(Icons.Default.ConfirmationNumber, "My Bookings", "ACTIVE SESSIONS", primaryColor) {
                    navController.navigate(ROUTE_MY_BOOKINGS)
                }
                TechProfileOption(Icons.Default.History, "History", "LOGGED RECORDS", primaryColor) { 
                    navController.navigate(ROUTE_QUEUE_HISTORY)
                }
                TechProfileOption(Icons.Default.Person, "Personal Info", "ENCRYPTED DATA", primaryColor) {
                    navController.navigate(ROUTE_PERSONAL_INFORMATION)
                }
                TechProfileOption(Icons.Default.Notifications, "Notifications", "ALERTS & UPDATES", primaryColor) { 
                    navController.navigate(ROUTE_NOTIFICATION)
                }
                TechProfileOption(Icons.Default.HelpCenter, "Support", "SYSTEM ASSISTANCE", primaryColor) {
                    navController.navigate(ROUTE_HELP_ABOUT)
                }
                
                TechProfileOption(Icons.Default.CloudSync, "Verify Connection", "DB STATUS CHECK", Color(0xFF4CAF50)) {
                    authViewModel.testDatabaseConnection()
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "LOGOUT", color = Color.Red, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }

                Spacer(modifier = Modifier.height(55.dp))
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(text = label, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TechProfileOption(icon: ImageVector, title: String, subtitle: String, primaryColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(primaryColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = primaryColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                Text(text = subtitle, color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@Preview
@Composable
private fun ProfileScreenprev() {
    ProfileScreen(rememberNavController())
}