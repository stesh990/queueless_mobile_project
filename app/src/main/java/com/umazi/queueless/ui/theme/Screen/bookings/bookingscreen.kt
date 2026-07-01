package com.umazi.queueless.ui.theme.Screen.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.umazi.queueless.data.AuthViewModel

@Composable
fun BookingScreen(navController: NavHostController, disabilityType: String = "", initialCategory: String = "Hospital") {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    
    // Queueless branding colors
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

    var selectedDate by remember { mutableStateOf("Monday") }
    var selectedTime by remember { mutableStateOf("11:30 AM") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }

    // Expanded Location Lists
    val hospitals = listOf("Kenyatta National Hospital", "Aga Khan University Hospital", "Nairobi Hospital", "Mater Hospital", "MP Shah Hospital", "Mama Lucy Kibaki Hospital")
    val banks = listOf("Equity Bank", "KCB Bank", "Co-operative Bank", "NCBA Bank", "Stanbic Bank", "Diamond Trust Bank (DTB)", "ABSA Bank")
    val universities = listOf("Kenyatta University", "University of Nairobi", "JKUAT", "Strathmore University", "Daystar University", "Mount Kenya University")
    val publicFacilities = listOf("Huduma Centre (GPO)", "Huduma Centre (City Square)", "Huduma Centre (Kibra)", "Huduma Centre (Makadara)", "eCitizen Service Point", "Social Security House (NSSF)")

    val currentLocations = when (selectedCategory) {
        "Hospital" -> hospitals
        "Bank" -> banks
        "University" -> universities
        "Public" -> publicFacilities
        else -> emptyList()
    }

    var selectedLocation by remember(selectedCategory) { mutableStateOf(currentLocations.firstOrNull() ?: "") }

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 55.dp)) {
                    Button(
                        onClick = { 
                            authViewModel.bookService(
                                category = selectedLocation, 
                                date = selectedDate, 
                                time = selectedTime,
                                isPriority = disabilityType.isNotEmpty(),
                                disabilityType = if (disabilityType.isEmpty()) "N/A" else disabilityType
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (disabilityType.isEmpty()) "CONFIRM BOOKING" else "CONFIRM PRIORITY BOOKING", 
                            color = Color.White, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 13.sp
                        )
                    }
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
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (disabilityType.isEmpty()) "BOOKING" else "PRIORITY BOOKING",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (disabilityType.isEmpty()) "RESERVE SYSTEM SLOT" else "ASSISTANCE: $disabilityType",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Search
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Search endpoint...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = primaryColor) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.LightGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("PLACES TO GO", "Select category")
                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item { TechCategoryItem("Hospital", Icons.Default.LocalHospital, primaryColor, selectedCategory == "Hospital") { selectedCategory = "Hospital" } }
                    item { TechCategoryItem("Bank", Icons.Default.AccountBalance, primaryColor, selectedCategory == "Bank") { selectedCategory = "Bank" } }
                    item { TechCategoryItem("University", Icons.Default.School, primaryColor, selectedCategory == "University") { selectedCategory = "University" } }
                    item { TechCategoryItem("Public", Icons.Default.LocationCity, primaryColor, selectedCategory == "Public") { selectedCategory = "Public" } }
                }

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("SPECIFIC DESTINATION", "Choose your preferred location")
                Spacer(modifier = Modifier.height(12.dp))

                // Specific Location Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentLocations.forEach { location ->
                        val isLocSelected = selectedLocation == location
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedLocation = location },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLocSelected) primaryColor.copy(alpha = 0.1f) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isLocSelected) primaryColor else Color.LightGray),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = location,
                                    modifier = Modifier.weight(1f),
                                    color = if (isLocSelected) primaryColor else Color.Gray,
                                    fontSize = 14.sp,
                                    fontWeight = if (isLocSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (isLocSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader("DAY & TIME", "Select date and time")
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Monday", "Tuesday", "Wednesday", "Thursday").forEach { day ->
                        item { TechChip(day, selectedDate == day, primaryColor) { selectedDate = day } }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("09:00 AM", "11:30 AM", "02:00 PM", "04:30 PM").forEach { time ->
                        item { TechChip(time, selectedTime == time, primaryColor) { selectedTime = time } }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                SectionHeader("Current Status", "Verification check")
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PreviewItem("LOCATION", selectedLocation, Icons.Default.LocationOn, primaryColor)
                        PreviewItem("MODULE", selectedCategory, Icons.Default.Category, primaryColor)
                        PreviewItem("DATE", selectedDate, Icons.Default.Event, primaryColor)
                        PreviewItem("TIME", selectedTime, Icons.Default.Schedule, primaryColor)
                        if (disabilityType.isNotEmpty()) {
                            PreviewItem("PRIORITY", disabilityType, Icons.Default.PriorityHigh, Color.Red)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, letterSpacing = 1.sp)
    }
}

@Composable
fun TechCategoryItem(label: String, icon: ImageVector, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Surface(
            modifier = Modifier.size(68.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) color.copy(alpha = 0.1f) else Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) color else Color.LightGray),
            shadowElevation = 1.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = if (isSelected) color else Color.Gray, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) color else Color.Gray)
    }
}

@Composable
fun TechChip(label: String, isSelected: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) color.copy(alpha = 0.1f) else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) color else Color.LightGray),
        shadowElevation = 1.dp
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            color = if (isSelected) color else Color.Gray,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PreviewItem(label: String, value: String, icon: ImageVector, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookingScreenPreview() {
    BookingScreen(rememberNavController())
}
