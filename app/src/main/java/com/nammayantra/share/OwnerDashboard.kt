package com.nammayantra.share

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import kotlinx.coroutines.launch

@Composable
fun OwnerDashboard(
    ownerUid: String,
    ownerName: String,
    onAddMachine: () -> Unit,
    onViewMachines: () -> Unit,
    onLogout: () -> Unit,
    onChatClick: (String, String) -> Unit
) {
    var requests by remember { mutableStateOf<List<BookingRequest>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var machineCountFromFirebase by remember { mutableStateOf(0) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val statusMap = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(key1 = true) {
        val firebaseRequests = FirebaseHelper.getOwnerBookings(ownerUid)
        requests = firebaseRequests
        firebaseRequests.forEach { req ->
            statusMap[req.firestoreId] = req.status
        }
        val myMachines = FirebaseHelper.getOwnerMachines(ownerUid)
        machineCountFromFirebase = myMachines.size

        isLoading = false
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    "Logout",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
            },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Logout", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Text("📊", fontSize = 20.sp) },
                    label = { Text("Dashboard", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onViewMachines() },
                    icon = { Text("🚜", fontSize = 20.sp) },
                    label = { Text("My Machines", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onAddMachine() },
                    icon = { Text("➕", fontSize = 20.sp) },
                    label = { Text("Add Machine", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showLogoutDialog = true },
                    icon = { Text("🚪", fontSize = 20.sp) },
                    label = { Text("Logout", fontSize = 11.sp) }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F8E9))
                .padding(paddingValues)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1B6B2F))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "🧑‍🌾 Owner Dashboard",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Welcome, $ownerName!",
                        color = Color(0xFFB9F6CA),
                        fontSize = 13.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    emoji = "🚜",
                    label = "My Machines",
                    value = "$machineCountFromFirebase",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onViewMachines() }
                )
                SummaryCard(
                    emoji = "📋",
                    label = "Requests",
                    value = "${requests.size}",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    emoji = "✅",
                    label = "Accepted",
                    value = "${statusMap.values.count { it == "Accepted" }}",
                    modifier = Modifier.weight(1f)
                )
            }

            // MPAndroidChart Earnings
            EarningsChart()

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "📬 Incoming Booking Requests:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF1B6B2F))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Loading requests...",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else if (requests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No requests yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                        Text(
                            "When renters request your machine,\nthey'll appear here!",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(requests) { request ->
                        val currentStatus = statusMap[request.firestoreId] ?: request.status
                        RequestCard(
                            request = request,
                            currentStatus = currentStatus,
                            onAccept = {
                                statusMap[request.firestoreId] = "Accepted"
                                kotlinx.coroutines.MainScope().launch {
                                    FirebaseHelper.updateBookingStatus(
                                        request.firestoreId,
                                        "Accepted"
                                    )
                                }
                            },
                            onDecline = { message ->
                                statusMap[request.firestoreId] = "Declined"
                                kotlinx.coroutines.MainScope().launch {
                                    FirebaseHelper.updateBookingStatus(
                                        request.firestoreId,
                                        "Declined",
                                        message
                                    )
                                }
                            },
                            onChatClick = { onChatClick(request.firestoreId, request.renterName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EarningsChart() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(200.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "💰 Earnings Overview",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    BarChart(context).apply {
                        val entries = listOf(
                            BarEntry(1f, 5000f),
                            BarEntry(2f, 8000f),
                            BarEntry(3f, 6000f),
                            BarEntry(4f, 12000f) // Current month simulated
                        )
                        val dataSet = BarDataSet(entries, "Earnings (₹)")
                        dataSet.color = android.graphics.Color.parseColor("#1B6B2F")
                        dataSet.valueTextSize = 10f
                        
                        this.data = BarData(dataSet)
                        this.description.isEnabled = false
                        this.xAxis.position = XAxis.XAxisPosition.BOTTOM
                        this.xAxis.setDrawGridLines(false)
                        this.axisLeft.axisMinimum = 0f
                        this.axisRight.isEnabled = false
                        this.invalidate()
                    }
                }
            )
        }
    }
}

@Composable
fun SummaryCard(
    emoji: String,
    label: String,
    value: String,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun RequestCard(
    request: BookingRequest,
    currentStatus: String,
    onAccept: () -> Unit,
    onDecline: (String) -> Unit,
    onChatClick: () -> Unit
) {
    var showDeclineDialog by remember { mutableStateOf(false) }
    var declineMessage by remember { mutableStateOf("") }

    if (showDeclineDialog) {
        AlertDialog(
            onDismissRequest = { showDeclineDialog = false },
            title = { Text("Decline Request") },
            text = {
                Column {
                    Text("Reason for declining (optional):")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = declineMessage,
                        onValueChange = { declineMessage = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeclineDialog = false
                        onDecline(declineMessage)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Confirm Decline", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeclineDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "👨‍💼 ${request.renterName}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
                Box(
                    modifier = Modifier
                        .background(
                            when (currentStatus) {
                                "Accepted" -> Color(0xFFE8F5E9)
                                "Declined" -> Color(0xFFFFEBEE)
                                else -> Color(0xFFFFF8E1)
                            },
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (currentStatus) {
                            "Accepted" -> "✅ Accepted"
                            "Declined" -> "❌ Declined"
                            else -> "🟡 Pending"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = when (currentStatus) {
                            "Accepted" -> Color(0xFF1B6B2F)
                            "Declined" -> Color.Red
                            else -> Color(0xFFFF8F00)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "🚜 Machine: ${request.machineName}",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                "📅 Date: ${request.date}",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                "⏱ Duration: ${request.hours} hours",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            if (request.renterNote.isNotEmpty()) {
                Text(
                    "📝 Note: ${request.renterNote}",
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
            Text(
                "💰 Total: ₹${request.totalPrice}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (currentStatus == "Accepted") {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onChatClick,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B6B2F))
                ) {
                    Text("💬 Chat with Renter", color = Color.White, fontSize = 13.sp)
                }
            }

            if (currentStatus == "Pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1B6B2F)
                        )
                    ) {
                        Text("✅ Accept", color = Color.White, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { showDeclineDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.Red
                        )
                    ) {
                        Text("❌ Decline", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}