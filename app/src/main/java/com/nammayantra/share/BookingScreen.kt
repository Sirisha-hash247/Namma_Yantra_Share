package com.nammayantra.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@Composable
fun BookingScreen(
    machine: Machine,
    renterUid: String,
    renterName: String,
    onBack: () -> Unit,
    onRequestSent: () -> Unit
) {
    var selectedHours by remember { mutableStateOf(4) }
    val today = java.util.Calendar.getInstance()
    val dateOptions = remember {
        (0..3).map { dayOffset ->
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, dayOffset)
            val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
            val month = cal.getDisplayName(
                java.util.Calendar.MONTH,
                java.util.Calendar.SHORT,
                java.util.Locale.ENGLISH
            ) ?: "May"
            val year = cal.get(java.util.Calendar.YEAR)
            "$day-$month-$year"
        }
    }
    var selectedDate by remember { mutableStateOf(dateOptions[0]) }
    var renterNote by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val basePrice = if (selectedHours >= 8) {
        minOf(selectedHours * machine.hourlyRate, machine.dailyRate)
    } else {
        selectedHours * machine.hourlyRate
    }

    val priceLabel = if (selectedHours >= 8 &&
        machine.dailyRate < selectedHours * machine.hourlyRate) {
        "Daily rate applied (cheaper!)"
    } else {
        "$selectedHours hrs × ₹${machine.hourlyRate}/hr"
    }

    val durationOptions = listOf(2, 4, 6, 8, 10, 12)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B6B2F))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "←",
                    color = Color.White,
                    fontSize = 22.sp,
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = "${machine.emoji} ${machine.brand} ${machine.type}",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Owner: ${machine.ownerName}",
                        color = Color(0xFFB9F6CA),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {

            // MACHINE INFO
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📍 Distance", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            "${String.format("%.1f", machine.distanceKm)} km",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⭐ Rating", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            "${machine.conditionRating}/5",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💰 Rate", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            "₹${machine.hourlyRate}/hr",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DATE SELECTION
            Text(
                "📅 Select Date",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dateOptions.forEach { date ->
                    Box(
                        modifier = Modifier
                            .border(
                                2.dp,
                                if (selectedDate == date) Color(0xFF1B6B2F)
                                else Color(0xFFCCCCCC),
                                RoundedCornerShape(10.dp)
                            )
                            .background(
                                if (selectedDate == date) Color(0xFFE8F5E9)
                                else Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedDate = date }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = date.substring(0, 6),
                            fontSize = 12.sp,
                            color = if (selectedDate == date)
                                Color(0xFF1B6B2F) else Color.Gray,
                            fontWeight = if (selectedDate == date)
                                FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DURATION
            Text(
                "⏱ Select Duration (hours)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationOptions.forEach { hours ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                2.dp,
                                if (selectedHours == hours) Color(0xFF1B6B2F)
                                else Color(0xFFCCCCCC),
                                RoundedCornerShape(10.dp)
                            )
                            .background(
                                if (selectedHours == hours) Color(0xFF1B6B2F)
                                else Color.White,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedHours = hours }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${hours}hr",
                            fontSize = 13.sp,
                            color = if (selectedHours == hours)
                                Color.White else Color.DarkGray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // NOTE TO OWNER
            Text(
                "📝 Note to Owner (Optional)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = renterNote,
                onValueChange = { renterNote = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("e.g. Please ensure the rotavator blade is sharp.") },
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PRICE CALCULATOR
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1B6B2F)
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "💰 Price Calculation",
                        fontSize = 16.sp,
                        color = Color(0xFFB9F6CA),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        priceLabel,
                        fontSize = 13.sp,
                        color = Color(0xFFB9F6CA),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "₹$basePrice",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Total Amount",
                        fontSize = 13.sp,
                        color = Color(0xFFB9F6CA)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SEND REQUEST BUTTON
            Button(
                onClick = { showConfirmDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE65100)
                )
            ) {
                Text(
                    "📤 SEND REQUEST →",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // CONFIRMATION DIALOG
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(
                    "Confirm Booking",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
            },
            text = {
                Text(
                    "Send request to ${machine.ownerName} for " +
                            "${machine.type} on $selectedDate " +
                            "for $selectedHours hours?\n\n" +
                            "Total: ₹$basePrice\n\n" +
                            "⚠️ Expires in 2 hrs if owner doesn't respond."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        coroutineScope.launch {
                            val request = BookingRequest(
                                machineId = machine.firestoreId,
                                renterId = renterUid,
                                ownerId = machine.ownerId,
                                renterName = renterName,
                                machineName = "${machine.brand} ${machine.type}",
                                machineEmoji = machine.emoji,
                                date = selectedDate,
                                hours = selectedHours,
                                totalPrice = basePrice,
                                renterNote = renterNote
                            )
                            FirebaseHelper.addBooking(request)
                            FirebaseHelper.updateMachineAvailability(machine.firestoreId, false)
                            onRequestSent()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B6B2F)
                    )
                ) {
                    Text("Yes, Send!", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showConfirmDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}