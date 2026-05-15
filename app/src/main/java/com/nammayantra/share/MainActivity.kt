package com.nammayantra.share

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.UUID

val GreenColor = Color(0xFF1B6B2F)
val OrangeColor = Color(0xFFE65100)
val LightGreen = Color(0xFFE8F5E9)

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object RenterHome : Screen()
    object OwnerDashboard : Screen()
    object MyMachines : Screen()
    data class Booking(val machine: Machine) : Screen()
    object MyRequests : Screen()
    object AddMachine : Screen()
    data class Chat(val bookingId: String, val otherUserName: String) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppNavigator()
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var loggedInUid by remember { mutableStateOf("") }
    var loggedInName by remember { mutableStateOf("") }
    var loggedInRole by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    when (val screen = currentScreen) {
        is Screen.Splash -> {
            SplashScreen(
                onSplashFinished = { currentScreen = Screen.Login }
            )
        }

        is Screen.Login -> {
            LoginScreen(
                onLoginSuccess = { uid, name, role, village ->
                    loggedInUid = uid
                    loggedInName = name
                    loggedInRole = role
                    
                    coroutineScope.launch {
                        FirebaseHelper.saveUser(uid, name, village, role)
                    }

                    currentScreen = if (role == "Owner")
                        Screen.OwnerDashboard else Screen.RenterHome
                }
            )
        }

        is Screen.RenterHome -> {
            HomeScreen(
                userUid = loggedInUid,
                userName = loggedInName,
                userRole = loggedInRole,
                onMachineRequest = { machine ->
                    currentScreen = Screen.Booking(machine)
                },
                onViewRequests = { currentScreen = Screen.MyRequests },
                onLogout = {
                    loggedInUid = ""
                    loggedInName = ""
                    loggedInRole = ""
                    currentScreen = Screen.Login
                }
            )
        }

        is Screen.Booking -> {
            BookingScreen(
                machine = screen.machine,
                renterUid = loggedInUid,
                renterName = loggedInName,
                onBack = { currentScreen = Screen.RenterHome },
                onRequestSent = { 
                    currentScreen = Screen.MyRequests
                }
            )
        }

        is Screen.MyRequests -> {
            MyRequestsScreen(
                userUid = loggedInUid,
                userName = loggedInName,
                onBack = { currentScreen = Screen.RenterHome },
                onChatClick = { bookingId, otherName ->
                    currentScreen = Screen.Chat(bookingId, otherName)
                }
            )
        }

        is Screen.OwnerDashboard -> {
            OwnerDashboard(
                ownerUid = loggedInUid,
                ownerName = loggedInName,
                onAddMachine = { currentScreen = Screen.AddMachine },
                onViewMachines = { currentScreen = Screen.MyMachines },
                onLogout = {
                    loggedInUid = ""
                    loggedInName = ""
                    loggedInRole = ""
                    currentScreen = Screen.Login
                },
                onChatClick = { bookingId, otherName ->
                    currentScreen = Screen.Chat(bookingId, otherName)
                }
            )
        }

        is Screen.MyMachines -> {
            MyMachinesScreen(
                ownerUid = loggedInUid,
                ownerName = loggedInName,
                onBack = { currentScreen = Screen.OwnerDashboard },
                onAddMachine = { currentScreen = Screen.AddMachine }
            )
        }

        is Screen.AddMachine -> {
            AddMachineScreen(
                ownerUid = loggedInUid,
                ownerName = loggedInName,
                onBack = { currentScreen = Screen.OwnerDashboard },
                onMachineAdded = { 
                    currentScreen = Screen.MyMachines
                }
            )
        }

        is Screen.Chat -> {
            ChatScreen(
                bookingId = screen.bookingId,
                currentUserUid = loggedInUid,
                otherUserName = screen.otherUserName,
                onBack = { 
                    currentScreen = if (loggedInRole == "Owner") Screen.OwnerDashboard else Screen.MyRequests
                }
            )
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (String, String, String, String) -> Unit) {
    var step by remember { mutableStateOf(1) } // 1 = Phone, 2 = OTP, 3 = Profile
    
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🚜", fontSize = 64.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Namma-Yantra Share",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = GreenColor,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Uber for Tractors",
            fontSize = 14.sp,
            color = OrangeColor,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(40.dp))

        if (step == 1) {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { step = 2 },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                enabled = phone.length >= 10
            ) {
                Text("SEND OTP", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else if (step == 2) {
            Text("OTP sent to $phone. Use any 6 digits to verify.", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it },
                label = { Text("Enter OTP") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { step = 3 },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                enabled = otp.length >= 6
            ) {
                Text("VERIFY OTP", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else if (step == 3) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                label = { Text("Your Village / Town") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "I am a:",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = GreenColor,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedRole == "Owner",
                    onClick = { selectedRole = "Owner" },
                    colors = RadioButtonDefaults.colors(selectedColor = GreenColor)
                )
                Text("🧑‍🌾  Owner — I have a machine to rent out", fontSize = 15.sp, color = Color.DarkGray)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedRole == "Renter",
                    onClick = { selectedRole = "Renter" },
                    colors = RadioButtonDefaults.colors(selectedColor = GreenColor)
                )
                Text("👨‍💼  Renter — I need a machine for my farm", fontSize = 15.sp, color = Color.DarkGray)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { onLoginSuccess(phone, name, selectedRole, village) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenColor),
                enabled = name.isNotEmpty() && village.isNotEmpty() && selectedRole.isNotEmpty()
            ) {
                Text("LET'S GO! →", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}