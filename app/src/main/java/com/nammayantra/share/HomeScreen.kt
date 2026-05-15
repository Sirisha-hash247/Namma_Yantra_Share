package com.nammayantra.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userUid: String,
    userName: String,
    userRole: String,
    onMachineRequest: (Machine) -> Unit,
    onViewRequests: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Distance") }
    val filters = listOf("All", "Tractor", "Harvester", "Power Tiller", "Sprayer")
    var machines by remember { mutableStateOf<List<Machine>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Load machines from Firebase + calculate real distance
    LaunchedEffect(key1 = true) {
        val userLocation = withContext(Dispatchers.IO) {
            LocationHelper.getCurrentLocation(context)
        }

        val firebaseMachines = FirebaseHelper.getMachines()

        machines = if (firebaseMachines.isEmpty()) {
            emptyList()
        } else {
            firebaseMachines.map { machine ->
                if (userLocation != null && machine.lat != 0.0) {
                    val dist = LocationHelper.calculateDistance(
                        userLocation.latitude,
                        userLocation.longitude,
                        machine.lat,
                        machine.lng
                    )
                    machine.copy(distanceKm = dist)
                } else {
                    machine
                }
            }
        }
        isLoading = false
    }

    // Filter + sort machines
    val filteredMachines = machines
        .filter { machine ->
            (selectedFilter == "All" || machine.type == selectedFilter) &&
                    machine.isAvailable && machine.ownerId != userUid
        }
        .let { list ->
            when (sortBy) {
                "Distance" -> list.sortedBy { it.distanceKm }
                "Rating" -> list.sortedByDescending { it.conditionRating }
                "Price" -> list.sortedBy { it.hourlyRate }
                else -> list
            }
        }

    // Logout dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    "Logout",
                    fontWeight = FontWeight.Bold,
                    color = GreenColor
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
                OutlinedButton(onClick = { showLogoutDialog = false }) {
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
                    icon = { Text("🏠", fontSize = 20.sp) },
                    label = { Text("Home", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onViewRequests,
                    icon = { Text("📋", fontSize = 20.sp) },
                    label = { Text("My Requests", fontSize = 11.sp) }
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

            // TOP BAR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1B6B2F))
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "🚜 Namma-Yantra Share",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Welcome, $userName! 👋",
                        color = Color(0xFFB9F6CA),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "All machines across your district",
                        color = Color(0xFF81C784),
                        fontSize = 11.sp
                    )
                }
            }

            // FILTER ROW
            Text(
                text = "Filter by Type:",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(
                    start = 16.dp, top = 10.dp, bottom = 4.dp
                )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1B6B2F),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // SORT ROW
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Sort:", fontSize = 12.sp, color = Color.Gray)
                listOf("Distance", "Rating", "Price").forEach { sort ->
                    Box(
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (sortBy == sort) Color(0xFF1B6B2F)
                                else Color.LightGray,
                                RoundedCornerShape(8.dp)
                            )
                            .background(
                                if (sortBy == sort) Color(0xFFE8F5E9)
                                else Color.White,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { sortBy = sort }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = sort,
                            fontSize = 12.sp,
                            color = if (sortBy == sort)
                                Color(0xFF1B6B2F) else Color.Gray,
                            fontWeight = if (sortBy == sort)
                                FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${filteredMachines.size} available",
                    fontSize = 12.sp,
                    color = Color(0xFF1B6B2F),
                    fontWeight = FontWeight.Bold
                )
            }

            // CONTENT
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF1B6B2F)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Loading machines...",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else if (filteredMachines.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(40.dp)
                    ) {
                        Text("🚜", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No machines available",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B6B2F)
                        )
                        Text(
                            text = "Try a different filter or\ncheck back later",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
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
                    items(filteredMachines) { machine ->
                        MachineCard(
                            machine = machine,
                            onRequestClick = onMachineRequest
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MachineCard(
    machine: Machine,
    onRequestClick: (Machine) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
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
                        .height(150.dp)
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = machine.emoji, fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${machine.brand} ${machine.type}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B6B2F)
                            )
                            Text(
                                text = "Owner: ${machine.ownerName}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFFE8F5E9),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "✅ Available",
                            fontSize = 11.sp,
                            color = Color(0xFF1B6B2F),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFE0E0E0))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (machine.distanceKm == 0.0)
                            "📍 Location not set"
                        else
                            "📍 ${String.format("%.1f", machine.distanceKm)} km away",
                        fontSize = 13.sp,
                        color = Color(0xFFE65100)
                    )
                    Text(
                        text = "⭐".repeat(machine.conditionRating),
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "₹${machine.hourlyRate}/hr",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B6B2F)
                    )
                    Text(
                        text = "₹${machine.dailyRate}/day",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B6B2F)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onRequestClick(machine) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B6B2F)
                    )
                ) {
                    Text(
                        text = "Request This Machine →",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}