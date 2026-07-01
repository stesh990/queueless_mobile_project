package com.umazi.queueless

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.umazi.queueless.navigation.AppNavHost
import com.umazi.queueless.navigation.ROUTE_HOME
import com.umazi.queueless.navigation.ROUTE_SPLASH
import com.umazi.queueless.ui.theme.QueuelessTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()

        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val lastTime = prefs.getLong("last_use", 0L)
        val currentTime = System.currentTimeMillis()
        val sessionTimeout = 5 * 60 * 1000 // 5 minutes in milliseconds

        // Determine start destination based on Auth state and session timeout
        val auth = FirebaseAuth.getInstance()
        val startDestination = if (auth.currentUser != null && (currentTime - lastTime) < sessionTimeout) {
            ROUTE_HOME 
        } else {
            ROUTE_SPLASH
        }

        // Update last use time
        prefs.edit().putLong("last_use", currentTime).apply()
        
        setContent {
            QueuelessTheme {
                AppNavHost(startDestination = startDestination)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Save current time when app goes to background
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            .edit()
            .putLong("last_use", System.currentTimeMillis())
            .apply()
    }
}
