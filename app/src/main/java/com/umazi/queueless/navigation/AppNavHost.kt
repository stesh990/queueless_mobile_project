package com.umazi.queueless.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.umazi.queueless.ui.theme.Screen.Home.HomeScreen
import com.umazi.queueless.ui.theme.Screen.Help_about.HelpAboutScreen
import com.umazi.queueless.ui.theme.Screen.bookings.AccessibilityBookingScreen
import com.umazi.queueless.ui.theme.Screen.bookings.BookingScreen
import com.umazi.queueless.ui.theme.Screen.bookings.BookingSuccessScreen
import com.umazi.queueless.ui.theme.Screen.live_queue.LiveQueueScreen
import com.umazi.queueless.ui.theme.Screen.login.LoginScreen
import com.umazi.queueless.ui.theme.Screen.login.SignUpScreen
import com.umazi.queueless.ui.theme.Screen.my_bookings.MyBookingsScreen
import com.umazi.queueless.ui.theme.Screen.notification.NotificationScreen
import com.umazi.queueless.ui.theme.Screen.personal_information.PersonalInformationScreen
import com.umazi.queueless.ui.theme.Screen.profile.ProfileScreen
import com.umazi.queueless.ui.theme.Screen.queue_history.Queue_History
import com.umazi.queueless.ui.theme.Screen.splash.SplashScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(navController)
        }
        composable(
            route = "$ROUTE_BOOKINGS?category={category}",
            arguments = listOf(
                androidx.navigation.navArgument("category") {
                    type = androidx.navigation.NavType.StringType
                    defaultValue = "Hospital"
                }
            )
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "Hospital"
            BookingScreen(navController, initialCategory = category)
        }
        composable(
            route = ROUTE_BOOKINGS_PRIORITY,
            arguments = listOf(
                androidx.navigation.navArgument("disability") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) { backStackEntry ->
            val disability = backStackEntry.arguments?.getString("disability") ?: ""
            BookingScreen(navController, disability)
        }
        composable(ROUTE_BOOKING_SUCCESS) {
            BookingSuccessScreen(navController)
        }
        composable(ROUTE_LIVE_QUEUE) {
            LiveQueueScreen(navController)
        }
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController)
        }
        composable(ROUTE_NOTIFICATION) {
            NotificationScreen(navController)
        }
        composable(ROUTE_PERSONAL_INFORMATION) {
            PersonalInformationScreen(navController)
        }
        composable(ROUTE_HELP_ABOUT) {
            HelpAboutScreen(navController)
        }
        composable(ROUTE_MY_BOOKINGS) {
            MyBookingsScreen(navController)
        }
        composable(ROUTE_ACCESSIBILITY_BOOKING) {
            AccessibilityBookingScreen(navController)
        }
        composable(ROUTE_LOGIN) {
            LoginScreen(navController)
        }
        composable(ROUTE_SIGNUP) {
            SignUpScreen(navController)
        }
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }
        composable(ROUTE_QUEUE_HISTORY) {
            Queue_History()
        }



    }
}
