package com.umazi.queueless.data

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.navigation.NavHostController
import com.umazi.queueless.navigation.ROUTE_HOME
import com.umazi.queueless.navigation.ROUTE_LOGIN
import com.umazi.queueless.navigation.ROUTE_BOOKING_SUCCESS
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.FirebaseDatabase

class AuthViewModel(private val navController: NavHostController, private val context: Context) {
    
    private val dbUrl = "https://queueless-322aa-default-rtdb.firebaseio.com"
    
    // Using lazy initialization to avoid crashing in Compose Previews where FirebaseApp is not initialized
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { FirebaseDatabase.getInstance(dbUrl).getReference("Users") }

    private fun logActivity(action: String, details: String) {
        try {
            val logRef = FirebaseDatabase.getInstance(dbUrl).getReference("Activity_Monitor")
            val timestamp = System.currentTimeMillis()
            val userId = auth.currentUser?.uid ?: "anonymous"
            val userEmail = auth.currentUser?.email ?: "N/A"
            
            val logEntry = mapOf(
                "userId" to userId,
                "userEmail" to userEmail,
                "action" to action,
                "details" to details,
                "timestamp" to timestamp
            )
            logRef.push().setValue(logEntry)
                .addOnSuccessListener { Log.d("RealtimeDB", "Activity logged: $action") }
                .addOnFailureListener { e -> Log.e("RealtimeDB", "Failed to log activity: ${e.message}") }
        } catch (e: Exception) {
            Log.e("RealtimeDB", "Error in logActivity: ${e.message}")
        }
    }

    fun login(email: String, password: String) {
        if (email.isNotEmpty() && password.isNotEmpty()) {
            Log.d("FirebaseAuth", "LOG IN: Using your key for '$email'")
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("FirebaseAuth", "Login successful for: $email")
                        Toast.makeText(context, "Welcome back! Login successful", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(0)
                        }
                    } else {
                        val exception = task.exception
                        val errorMessage = when (exception) {
                            is FirebaseAuthInvalidUserException -> "No account found! Please Sign Up to build your 'Front Door Key' first."
                            is FirebaseAuthInvalidCredentialsException -> "Incorrect password or malformed email. Please check your 'Key' details."
                            else -> exception?.message ?: "Authentication failed"
                        }
                        Log.e("FirebaseAuth", "Login failed for '$email': ${exception?.message}")
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("FirebaseAuth", "Login Fatal Error: ${e.message}")
                }
        } else {
            Toast.makeText(context, "Please enter email and password to use your key", Toast.LENGTH_SHORT).show()
        }
    }

    fun signup(name: String, email: String, password: String, phoneNumber: String = "", idPassport: String = "") {
        if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
            Log.d("FirebaseAuth", "SIGN UP: Building a new key for '$email'")
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = task.result?.user
                        val userId = firebaseUser?.uid ?: ""
                        Log.d("FirebaseAuth", "User created successfully: $email, UID: $userId")
                        
                        // Creating the user info map with the email
                        val userMap = mapOf(
                            "name" to name,
                            "email" to email,
                            "userId" to userId,
                            "phoneNumber" to phoneNumber,
                            "idPassport" to idPassport,
                            "registrationDate" to System.currentTimeMillis()
                        )
                        
                        // Writing to "Users" node using the unique UID as the key
                        val userRef = FirebaseDatabase.getInstance(dbUrl).getReference("Users").child(userId)
                        userRef.setValue(userMap)
                            .addOnCompleteListener { dbTask ->
                                if (dbTask.isSuccessful) {
                                    Log.d("FirebaseAuth", "User data saved to 'Users/$userId' successfully")
                                    logActivity("SIGN_UP", "New user registered: $email")
                                    Toast.makeText(context, "Registration Complete! Welcome to Queueless.", Toast.LENGTH_SHORT).show()
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(0)
                                    }
                                } else {
                                    val error = dbTask.exception?.message ?: "Unknown Database Error"
                                    Log.e("FirebaseAuth", "Database Error: $error")
                                    Toast.makeText(context, "Database Error: $error", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Log.e("FirebaseAuth", "Database write failed: ${e.message}")
                                Toast.makeText(context, "Critical DB Failure: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        val exception = task.exception
                        val errorMessage = when (exception) {
                            is FirebaseAuthUserCollisionException -> "This email is already registered! Please Log In."
                            is FirebaseAuthWeakPasswordException -> "Password too weak! Minimum 6 characters required."
                            is FirebaseAuthInvalidCredentialsException -> "Invalid email format. Please check again."
                            else -> exception?.message ?: "Registration failed"
                        }
                        Log.e("FirebaseAuth", "Signup Error: $errorMessage")
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("FirebaseAuth", "Signup Fatal Error: ${e.message}")
                    Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        } else {
            Toast.makeText(context, "Please fill in all fields to build your key", Toast.LENGTH_SHORT).show()
        }
    }

    fun logout() {
        auth.signOut()
        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(0)
        }
    }

    fun testDatabaseConnection() {
        val testRef = FirebaseDatabase.getInstance(dbUrl).getReference("Connection_Test")
        val testData = mapOf(
            "status" to "Online",
            "lastCheck" to System.currentTimeMillis(),
            "device" to android.os.Build.MODEL
        )
        
        Toast.makeText(context, "Testing System Link...", Toast.LENGTH_SHORT).show()
        
        testRef.setValue(testData).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Link Verified! Database is Connected.", Toast.LENGTH_LONG).show()
                Log.d("RealtimeDB", "Database connection test passed")
            } else {
                val error = task.exception?.message ?: "Unknown Connection Error"
                Toast.makeText(context, "Link Failure: $error", Toast.LENGTH_LONG).show()
                Log.e("RealtimeDB", "Database connection test failed: $error")
            }
        }.addOnFailureListener { e ->
            Toast.makeText(context, "Fatal Link Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun getCurrentUserUid(): String {
        return auth.currentUser?.uid ?: ""
    }

    fun updateUserProfile(name: String, phone: String, idPassport: String) {
        val userId = auth.currentUser?.uid ?: return
        val userRef = FirebaseDatabase.getInstance(dbUrl).getReference("Users").child(userId)
        
        val updates = mapOf(
            "name" to name,
            "phoneNumber" to phone,
            "idPassport" to idPassport
        )
        
        userRef.updateChildren(updates).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                logActivity("PROFILE_UPDATE", "User updated personal information")
            } else {
                Toast.makeText(context, "Update Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun bookService(category: String, date: String, time: String, isPriority: Boolean = false, disabilityType: String = "N/A") {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(context, "You must be logged in to book", Toast.LENGTH_SHORT).show()
            return
        }
        
        val userId = user.uid
        val userEmail = user.email ?: "N/A"
        
        Log.d("RealtimeDB", "Starting booking process for UID: $userId")
        Toast.makeText(context, "Sending Booking to System...", Toast.LENGTH_SHORT).show()
        
        val databaseRoot = FirebaseDatabase.getInstance(dbUrl)
        val bookingsRef = databaseRoot.getReference("Bookings")
        val newBookingRef = bookingsRef.push()
        val bookingId = newBookingRef.key ?: System.currentTimeMillis().toString()
        
        // Prepare Booking Data (Removed dependency on get() for position to ensure write succeeds)
        val bookingData = mutableMapOf<String, Any>(
            "bookingId" to bookingId,
            "userId" to userId,
            "userEmail" to userEmail,
            "category" to category,
            "date" to date,
            "time" to time,
            "isPriority" to isPriority,
            "disabilityType" to disabilityType,
            "status" to "Confirmed",
            "timestamp" to com.google.firebase.database.ServerValue.TIMESTAMP,
            "userName" to "Checking..." // Will be updated if name fetch succeeds
        )

        // Write to Bookings FIRST to ensure it shows up in DB
        newBookingRef.setValue(bookingData).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("RealtimeDB", "Booking written successfully: $bookingId")
                logActivity("NEW_BOOKING", "User booked $category")
                
                // Now try to update the user name and position as background updates
                val userRef = databaseRoot.getReference("Users").child(userId)
                userRef.child("name").get().addOnSuccessListener { nameSnapshot ->
                    val actualName = nameSnapshot.value?.toString() ?: "Queueless User"
                    newBookingRef.child("userName").setValue(actualName)
                }
                
                // Remove from queue and navigate
                removeFromQueue {
                    Toast.makeText(context, "Booking Complete!", Toast.LENGTH_SHORT).show()
                    navController.navigate(ROUTE_BOOKING_SUCCESS)
                }
            } else {
                val error = task.exception?.message ?: "Unknown Error"
                Log.e("RealtimeDB", "Booking Write Failed: $error")
                Toast.makeText(context, "Booking Failed: $error", Toast.LENGTH_LONG).show()
            }
        }.addOnFailureListener { e ->
            Log.e("RealtimeDB", "Fatal write error: ${e.message}")
            Toast.makeText(context, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun updateBookingStatus(bookingId: String, status: String, onComplete: () -> Unit = {}) {
        val bookingRef = FirebaseDatabase.getInstance(dbUrl).getReference("Bookings").child(bookingId)
        bookingRef.child("status").setValue(status).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                logActivity("STATUS_CHANGE", "Booking $bookingId changed to $status")
            }
            onComplete()
        }.addOnFailureListener { e ->
            Log.e("RealtimeDB", "Status Update Failed: ${e.message}")
        }
    }

    fun joinQueue(onComplete: (Boolean) -> Unit) {
        val userId = auth.currentUser?.uid ?: return
        val queueRef = FirebaseDatabase.getInstance(dbUrl).getReference("queue")
        
        Log.d("QueueDebug", "Attempting to join queue for user: $userId")
        
        // Check if user is already in queue
        queueRef.orderByChild("userId").equalTo(userId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                Log.d("QueueDebug", "User already in queue")
                onComplete(true) // Already in queue
            } else {
                val entry = mapOf(
                    "userId" to userId,
                    "timestamp" to System.currentTimeMillis()
                )
                queueRef.push().setValue(entry).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("QueueDebug", "Successfully joined queue")
                        logActivity("JOIN_QUEUE", "User joined the waiting line")
                    } else {
                        Log.e("QueueDebug", "Failed to join queue: ${task.exception?.message}")
                    }
                    onComplete(task.isSuccessful)
                }.addOnFailureListener { e ->
                    Log.e("QueueDebug", "Join Queue Value Set Error: ${e.message}")
                }
            }
        }.addOnFailureListener {
            Log.e("QueueDebug", "Error checking queue: ${it.message}")
            onComplete(false)
        }
    }

    fun removeFromQueue(onComplete: () -> Unit = {}) {
        val userId = auth.currentUser?.uid ?: return
        val queueRef = FirebaseDatabase.getInstance(dbUrl).getReference("queue")
        
        Log.d("QueueDebug", "Attempting to remove user from queue: $userId")
        
        queueRef.orderByChild("userId").equalTo(userId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                val removals = snapshot.children.map { it.ref.removeValue() }
                com.google.android.gms.tasks.Tasks.whenAll(removals).addOnCompleteListener {
                    logActivity("EXIT_QUEUE", "User left the waiting line")
                    onComplete()
                }.addOnFailureListener { e ->
                    Log.e("QueueDebug", "Remove Queue Tasks Error: ${e.message}")
                    onComplete()
                }
            } else {
                onComplete()
            }
        }.addOnFailureListener {
            Log.e("QueueDebug", "Error removing from queue: ${it.message}")
            onComplete()
        }
    }

    fun resetPassword(email: String) {
        if (email.isNotEmpty()) {
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Password reset email sent to $email", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        } else {
            Toast.makeText(context, "Email cannot be empty", Toast.LENGTH_SHORT).show()
        }
    }
}
