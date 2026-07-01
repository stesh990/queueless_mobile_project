package com.umazi.queueless.ui.theme.Screen.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.umazi.queueless.data.AuthViewModel

@Composable
fun AccessibilityBookingScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = AuthViewModel(navController, context)
    
    val primaryColor = Color(0xFF0D47A1)
    val accentColor = Color(0xFF1976D2)
    val backgroundColor = Color(0xFFF8F9FA)

    var selectedDisability by remember { mutableStateOf("") }

    val disabilities = listOf(
        Triple("Wheelchair User", Icons.Default.WheelchairPickup, "Physical mobility support"),
        Triple("Senior Citizen", Icons.Default.Elderly, "Priority assistance for elderly"),
        Triple("Visual Impairment", Icons.Default.VisibilityOff, "Guidance and audio support"),
        Triple("Hearing Impairment", Icons.Default.Hearing, "Sign language assistance")
    )

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Cool Branded Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(primaryColor, accentColor)))
                    .padding(top = 40.dp, bottom = 40.dp, start = 24.dp, end = 24.dp)
            ) {
                Column {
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
                                text = "PRIORITY ACCESS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f),
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "ASSISTANCE",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Step Indicator
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(24.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                            Text("1", color = primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.width(40.dp).height(2.dp).background(Color.White.copy(alpha = 0.3f)))
                        Box(modifier = Modifier.size(24.dp).background(Color.White.copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                            Text("2", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Step 1 of 2: Disability Type", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "SELECT YOUR CATEGORY",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "This helps us prepare the right assistance for you",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                disabilities.forEach { (type, icon, desc) ->
                    val isSelected = selectedDisability == type
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clickable { 
                                selectedDisability = type
                                navController.navigate("bookings/$type")
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = primaryColor.copy(alpha = 0.05f)
                            ) {
                                Icon(
                                    icon, 
                                    contentDescription = null, 
                                    tint = primaryColor,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type, 
                                    fontWeight = FontWeight.Bold, 
                                    fontSize = 17.sp, 
                                    color = Color.Black
                                )
                                Text(
                                    text = desc, 
                                    fontSize = 12.sp, 
                                    color = Color.Gray
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight, 
                                contentDescription = null, 
                                tint = Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Info Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = primaryColor.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = primaryColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Priority bookings are processed with high urgency by our staff members.",
                            fontSize = 11.sp,
                            color = primaryColor,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun AccessibilityBookingPreview() {
    AccessibilityBookingScreen(rememberNavController())
}
