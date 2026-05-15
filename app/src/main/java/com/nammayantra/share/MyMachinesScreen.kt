package com.nammayantra.share

import kotlinx.coroutines.launch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun MyMachinesScreen(
    ownerUid: String,
    ownerName: String,
    onBack: () -> Unit,
    onAddMachine: () -> Unit
) {
    var machines by remember { mutableStateOf<List<Machine>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = true) {
        machines = FirebaseHelper.getOwnerMachines(ownerUid)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                            text = "🚜 My Machines",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${machines.size} listed",
                            color = Color(0xFFB9F6CA),
                            fontSize = 13.sp
                        )
                    }
                }
                TextButton(onClick = onAddMachine) {
                    Text("➕ Add", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1B6B2F))
            }
        } else if (machines.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🚜", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No Machines Listed Yet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Tap '+ Add' to list your first machine!",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onAddMachine,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE65100)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("➕ Add My First Machine", color = Color.White)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(machines) { machine ->
                    OwnerMachineCard(machine = machine)
                }
            }
        }
    }
}

@Composable
fun OwnerMachineCard(machine: Machine) {

    var isAvailable by remember { mutableStateOf(machine.isAvailable) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            if (machine.photos.isNotEmpty()) {
                AsyncImage(
                    model = machine.photos.first(),
                    contentDescription = "Machine Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {

                // TOP ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = machine.emoji, fontSize = 36.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${machine.brand} ${machine.type}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B6B2F)
                            )
                            Text(
                                text = "⭐".repeat(machine.conditionRating),
                                fontSize = 14.sp
                            )
                        }
                    }

                    // AVAILABILITY TOGGLE
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isAvailable) "Available" else "Unavailable",
                            fontSize = 11.sp,
                            color = if (isAvailable) Color(0xFF1B6B2F) else Color.Red
                        )
                        Switch(
                            checked = isAvailable,
                            onCheckedChange = { newValue ->
                                isAvailable = newValue
                                kotlinx.coroutines.MainScope().launch {
                                    FirebaseHelper.updateMachineAvailability(
                                        firestoreId = machine.firestoreId,
                                        isAvailable = newValue
                                    )
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF1B6B2F),
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.Red
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(10.dp))

                // PRICE ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "₹${machine.hourlyRate}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                        Text(
                            text = "per hour",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp)
                            .background(Color(0xFFEEEEEE))
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "₹${machine.dailyRate}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                        Text(
                            text = "per day",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // STATUS MESSAGE
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isAvailable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isAvailable)
                            "✅ Visible to renters nearby. You may receive requests!"
                        else
                            "⏸ Hidden from renters. Toggle ON when ready to rent.",
                        fontSize = 12.sp,
                        color = if (isAvailable) Color(0xFF1B6B2F) else Color.Red
                    )
                }
            }
        }
    }
}