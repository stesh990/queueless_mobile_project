package com.umazi.queueless.ui.theme.Screen.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.umazi.queueless.R
import com.umazi.queueless.navigation.ROUTE_LOGIN
import com.umazi.queueless.navigation.ROUTE_SPLASH
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavHostController) {
    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    
    // Animations
    val alpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.5f) }
    val loadingProgress = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        if (!isPreview) {
            launch {
                alpha.animateTo(1f, tween(1000))
            }
            launch {
                logoScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
            }
            launch {
                loadingProgress.animateTo(1f, tween(3000, easing = LinearEasing))
            }
            
            delay(3500L)
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(ROUTE_SPLASH) { inclusive = true }
            }
        }
    }

    // Queueless branding colors
    val primaryColor = Color(0xFF0D47A1)
    val accentColor = Color(0xFF1976D2)
    val backgroundColor = Color(0xFFF8F9FA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        // --- COOL DECORATIONS ---
        
        // 1. Dynamic Gradient Glows
        Box(
            modifier = Modifier
                .size(400.dp)
                .align(Alignment.TopStart)
                .offset(x = (-100).dp, y = (-100).dp)
                .alpha(0.05f)
                .blur(80.dp)
                .background(primaryColor, CircleShape)
        )
        
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 50.dp, y = 50.dp)
                .alpha(0.05f)
                .blur(80.dp)
                .background(accentColor, CircleShape)
        )

        // 2. Technical Grid Pattern
        TechnicalGrid(primaryColor.copy(alpha = 0.04f))
        
        // 3. Floating Data Particles
        FloatingParticles(primaryColor.copy(alpha = 0.1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .alpha(if (isPreview) 1f else alpha.value)
        ) {
            // 4. Branded Logo Container with Layered Rings
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.scale(if (isPreview) 1f else logoScale.value)
            ) {
                // Futuristic Glowing Aura
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .blur(40.dp)
                        .background(primaryColor.copy(alpha = 0.15f), CircleShape)
                )

                // Double Rotating Cyber Rings
                RotatingRing(primaryColor, 190.dp, 3000)
                RotatingRing(accentColor, 220.dp, 5000, true)
                
                Surface(
                    modifier = Modifier.size(140.dp),
                    shape = CircleShape, // Cool circular branding
                    color = Color.White,
                    shadowElevation = 20.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 3.dp,
                        brush = Brush.sweepGradient(listOf(primaryColor, accentColor, primaryColor))
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.splash),
                            contentDescription = "Logo",
                            modifier = Modifier.size(90.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // 5. High-Impact Typography
            Text(
                text = "QUEUELESS",
                color = primaryColor,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp
            )
            
            Text(
                text = "SKIP THE LINE. SAVE YOUR TIME",
                color = primaryColor.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(100.dp))
            
            // 6. Premium Loading Bar
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(6.dp)
                        .background(primaryColor.copy(alpha = 0.05f), CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (isPreview) 0.7f else loadingProgress.value)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(listOf(primaryColor, accentColor)),
                                CircleShape
                            )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "INITIALIZING SECURE GATEWAY",
                    color = primaryColor.copy(alpha = 0.3f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }

        // 7. Dynamic Footer
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(0.4f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(6.dp).background(primaryColor, CircleShape))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "V1.0.0 STABLE BUILD",
                color = primaryColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.size(6.dp).background(primaryColor, CircleShape))
        }
    }
}

@Composable
fun TechnicalGrid(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 40.dp.toPx()
        for (x in 0..(size.width / step).toInt()) {
            drawLine(color, Offset(x * step, 0f), Offset(x * step, size.height), 1f)
        }
        for (y in 0..(size.height / step).toInt()) {
            drawLine(color, Offset(0f, y * step), Offset(size.width, y * step), 1f)
        }
    }
}

@Composable
fun FloatingParticles(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearOutSlowInEasing), RepeatMode.Reverse),
        label = "particleMove"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color, 8f, Offset(size.width * 0.2f, size.height * 0.3f + offsetY))
        drawCircle(color, 12f, Offset(size.width * 0.8f, size.height * 0.2f - offsetY))
        drawCircle(color, 6f, Offset(size.width * 0.1f, size.height * 0.7f - offsetY))
        drawCircle(color, 10f, Offset(size.width * 0.9f, size.height * 0.8f + offsetY))
    }
}

@Composable
fun RotatingRing(color: Color, size: androidx.compose.ui.unit.Dp, duration: Int, reverse: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reverse) -360f else 360f,
        animationSpec = infiniteRepeatable(tween(duration, easing = LinearEasing)),
        label = "rotation"
    )

    Canvas(modifier = Modifier.size(size)) {
        drawArc(
            color = color,
            startAngle = rotation,
            sweepAngle = 100f,
            useCenter = false,
            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
            alpha = 0.3f
        )
        drawArc(
            color = color,
            startAngle = rotation + 180f,
            sweepAngle = 100f,
            useCenter = false,
            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
            alpha = 0.3f
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    SplashScreen(rememberNavController())
}