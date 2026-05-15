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

@Composable
fun MyRequestsScreen(
    userUid: String,
    userName: String,
    onBack: () -> Unit,
    onChatClick: (String, String) -> Unit
) {
    var requests by remember { mutableStateOf<List<BookingRequest>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Load from Firebase every time screen opens
    LaunchedEffect(key1 = true) {
        requests = FirebaseHelper.getMyBookings(userUid)
        isLoading = false
    }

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
                        text = "📋 My Requests",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Track your booking status",
                        color = Color(0xFFB9F6CA),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusCountCard(
                label = "Pending",
                count = requests.count { it.status == "Pending" },
                color = Color(0xFFFF8F00),
                emoji = "🟡",
                modifier = Modifier.weight(1f)
            )
            StatusCountCard(
                label = "Accepted",
                count = requests.count { it.status == "Accepted" },
                color = Color(0xFF1B6B2F),
                emoji = "✅",
                modifier = Modifier.weight(1f)
            )
            StatusCountCard(
                label = "Declined",
                count = requests.count { it.status == "Declined" },
                color = Color.Red,
                emoji = "❌",
                modifier = Modifier.weight(1f)
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF1B6B2F))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Loading your requests...",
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
                    Text("📋", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Requests Yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B6B2F)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Go back and request a machine!",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            Text(
                text = "All Requests (${requests.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 4.dp
                )
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(requests) { request ->
                    MyRequestCard(
                        request = request,
                        onChatClick = { onChatClick(request.firestoreId, "Owner") }
                    )
                }
            }
        }
    }
}

@Composable
fun StatusCountCard(
    label: String,
    count: Int,
    color: Color,
    emoji: String,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Text(
                text = "$count",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(text = label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun MyRequestCard(
    request: BookingRequest,
    onChatClick: () -> Unit
) {
    val statusColor = when (request.status) {
        "Accepted" -> Color(0xFF1B6B2F)
        "Declined" -> Color.Red
        else -> Color(0xFFFF8F00)
    }
    val statusBgColor = when (request.status) {
        "Accepted" -> Color(0xFFE8F5E9)
        "Declined" -> Color(0xFFFFEBEE)
        else -> Color(0xFFFFF8E1)
    }
    val statusEmoji = when (request.status) {
        "Accepted" -> "✅"
        "Declined" -> "❌"
        else -> "🟡"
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = request.machineEmoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = request.machineName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                        // Wait, booking request doesn't have ownerName stored. Oh no.
                        // The UI expects ownerName. I will add ownerName to BookingRequest later or just hide it.
                    }
                }
                Box(
                    modifier = Modifier
                        .background(statusBgColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$statusEmoji ${request.status}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "📅 ${request.date}",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        "⏱ ${request.hours} hours",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
                Text(
                    text = "₹${request.totalPrice}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
            }

            if (request.status == "Accepted") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            "🎉 Booking confirmed! Contact owner to arrange pickup.",
                            fontSize = 12.sp,
                            color = Color(0xFF1B6B2F)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onChatClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B6B2F))
                    ) {
                        Text("Chat", color = Color.White)
                    }
                }
            }

            if (request.status == "Declined" && request.ownerMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        "😔 Declined: ${request.ownerMessage}",
                        fontSize = 12.sp,
                        color = Color.Red
                    )
                }
            }
        }
    }
}