package com.umazi.queueless.ui.theme.Screen.Help_about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpAboutScreen(navController: NavHostController) {
    // Queueless branding colors (from Queue History)
    val primaryColor = Color(0xFF0D47A1)
    val backgroundColor = Color(0xFFF8F9FA)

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
                        text = "HELP/ABOUT",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "SUPPORT MODULE",
                        fontSize = 13.sp,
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
            // Branding Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = primaryColor.copy(alpha = 0.1f),
                        border = androidx.compose.foundation.BorderStroke(2.dp, primaryColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Queue, contentDescription = null, tint = primaryColor, modifier = Modifier.size(40.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "QUEUELESS", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black, letterSpacing = 2.sp)
                    Text(text = "OPTIMIZED SERVICE FLOW", fontSize = 11.sp, color = primaryColor, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // HELP SECTION
            Text(text = "HELP", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(16.dp))
            TechHelpItem(Icons.Default.QuestionAnswer, "Frequently Asked Questions", "Common Queries & Solutions", primaryColor)
            TechHelpItem(Icons.Default.SupportAgent, "Contact Support", "24/7 Technical Assistance", primaryColor)
            TechHelpItem(Icons.Default.MenuBook, "User Guide", "Operational Instructions", primaryColor)
            TechHelpItem(Icons.Default.ReportProblem, "Report an Issue", "Log System Anomalies", primaryColor)

            Spacer(modifier = Modifier.height(32.dp))

            // ABOUT SECTION
            Text(text = "ABOUT", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(16.dp))
            TechHelpItem(Icons.Default.Info, "App Version", "v1.0.0 Stable Build", primaryColor)
            TechHelpItem(Icons.Default.Description, "Terms of Use", "Legal Protocols & Usage", primaryColor)
            TechHelpItem(Icons.Default.PrivacyTip, "Privacy Policy", "Data Encryption Standards", primaryColor)

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "TRANSMISSION SECURE\n© 2026 QUEUELESS SYSTEMS",
                modifier = Modifier.fillMaxWidth().alpha(0.3f),
                textAlign = TextAlign.Center,
                fontSize = 10.sp,
                color = Color.Black,
                letterSpacing = 2.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun TechHelpItem(icon: ImageVector, title: String, subtitle: String, primaryColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = { }
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(primaryColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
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

@Preview(showBackground = true)
@Composable
private fun HelpAboutPreview() {
    HelpAboutScreen(rememberNavController())
}