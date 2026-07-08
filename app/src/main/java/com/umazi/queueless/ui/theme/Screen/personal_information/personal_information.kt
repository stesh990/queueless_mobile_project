package com.umazi.queueless.ui.theme.Screen.personal_information

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.umazi.queueless.R
import com.umazi.queueless.data.AuthViewModel

@Composable
fun PersonalInformationScreen(navController: NavHostController) {
    var fullName by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf("Loading...") }
    var phoneNumber by remember { mutableStateOf("") }
    var idPassport by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"

    // Fetch user data from Firebase
    LaunchedEffect(Unit) {
        if (isPreview) {
            fullName = "John Doe"
            email = "johndoe@email.com"
            phoneNumber = "+254 712 345 678"
            idPassport = "ID-87654321"
            return@LaunchedEffect
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            val userRef = FirebaseDatabase.getInstance(dbUrl).getReference("Users").child(uid)
            userRef.get().addOnSuccessListener { snapshot ->
                fullName = snapshot.child("name").value?.toString() ?: ""
                email = snapshot.child("email").value?.toString() ?: ""
                phoneNumber = snapshot.child("phoneNumber").value?.toString() ?: ""
                idPassport = snapshot.child("idPassport").value?.toString() ?: ""
            }
        }
    }
    
    // Queueless branding colors
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("TERMINATE SESSION?", fontWeight = FontWeight.Bold) },
            text = { Text("Confirm security disconnect?", color = Color.Gray) },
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
        // Header (Queue History Style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(primaryColor)
                .padding(top = 48.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "PERSONAL INFORMATION",
                    fontSize = 19.sp, // Ensuring it fits on one line
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { 
                    authViewModel.updateUserProfile(fullName, phoneNumber, idPassport)
                }) {
                    Text("SAVE", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Initials Section (Square)
            Surface(
                modifier = Modifier.size(110.dp),
                shape = RoundedCornerShape(24.dp), // Square with rounded corners
                color = primaryColor.copy(alpha = 0.1f),
                border = androidx.compose.foundation.BorderStroke(2.dp, primaryColor),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val initials = if (fullName.isNotEmpty() && fullName != "Loading...") {
                        fullName.split(" ").filter { it.isNotEmpty() }.let { parts ->
                            if (parts.size >= 2) {
                                "${parts[0][0]}${parts[1][0]}".uppercase()
                            } else if (parts.isNotEmpty()) {
                                parts[0][0].toString().uppercase()
                            } else "?"
                        }
                    } else "?"
                    
                    Text(
                        text = initials,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Form Fields (Card style consistent with Queue History)
            TechInfoBox("FULL NAME", fullName, { fullName = it }, Icons.Default.Badge, primaryColor)
            Spacer(modifier = Modifier.height(12.dp))
            TechInfoBox("EMAIL ADDRESS", email, { email = it }, Icons.Default.Email, primaryColor)
            Spacer(modifier = Modifier.height(12.dp))
            TechInfoBox("PHONE NUMBER", phoneNumber, { phoneNumber = it }, Icons.Default.Phone, primaryColor)
            Spacer(modifier = Modifier.height(12.dp))
            TechInfoBox("ID / PASSPORT", idPassport, { idPassport = it }, Icons.Default.Fingerprint, primaryColor)

            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "SECURITY ACCESS", modifier = Modifier.align(Alignment.Start), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                onClick = { 
                    authViewModel.resetPassword(email)
                }
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = primaryColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("CHANGE Password", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = Color.Red)
                Spacer(modifier = Modifier.width(12.dp))
                Text("LOGOUT", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(55.dp))
        }
    }
}

@Composable
fun TechInfoBox(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).background(accent.copy(alpha = 0.1f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PersonalInfoPreview() {
    PersonalInformationScreen(rememberNavController())
}