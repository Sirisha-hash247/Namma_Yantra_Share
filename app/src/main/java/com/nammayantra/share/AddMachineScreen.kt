package com.nammayantra.share

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun AddMachineScreen(
    ownerUid: String,
    ownerName: String,
    onBack: () -> Unit,
    onMachineAdded: () -> Unit
) {

    val context = LocalContext.current
    var brand by remember { mutableStateOf("") }
    var hourlyRate by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var conditionRating by remember { mutableStateOf(5) }
    var lastServiceDate by remember { mutableStateOf(System.currentTimeMillis()) } // Simulating service date for now
    var selectedType by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris ->
            selectedImageUris = uris.take(3) // Max 3 photos
        }
    )

    val machineTypes = listOf(
        "🚜 Tractor",
        "🌾 Harvester",
        "⚙️ Power Tiller",
        "💧 Sprayer",
        "🔧 Rotavator"
    )

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
    ) {
        // TOP BAR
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
                Text(
                    text = "➕ Add New Machine",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {

            // MACHINE TYPE SELECTION
            Text(
                text = "Select Machine Type",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )

            Spacer(modifier = Modifier.height(8.dp))

            machineTypes.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { type ->
                        Button(
                            onClick = { selectedType = type },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedType == type)
                                    Color(0xFF1B6B2F) else Color.White
                            )
                        ) {
                            Text(
                                text = type,
                                fontSize = 12.sp,
                                color = if (selectedType == type)
                                    Color.White else Color.DarkGray
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BRAND INPUT
            Text(
                text = "Brand & Model",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("e.g. Mahindra 275 DI") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // RATES
            Text(
                text = "Rental Rates",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = hourlyRate,
                    onValueChange = { hourlyRate = it },
                    label = { Text("₹/hour") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = dailyRate,
                    onValueChange = { dailyRate = it },
                    label = { Text("₹/day") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CONDITION RATING
            Text(
                text = "Machine Condition: ${"⭐".repeat(conditionRating)}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Slider(
                value = conditionRating.toFloat(),
                onValueChange = { conditionRating = it.toInt() },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF1B6B2F),
                    activeTrackColor = Color(0xFF1B6B2F)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PHOTOS
            Text(
                text = "Machine Photos (Max 3)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B6B2F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { photoPickerLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
            ) {
                Text("Select Photos", color = Color.Black)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (selectedImageUris.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedImageUris.forEach { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(80.dp).background(Color.Gray)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SUBMIT BUTTON
            Button(
                onClick = {
                    isSaving = true
                    val newMachine = Machine(
                        ownerId = ownerUid,
                        type = selectedType.filter { it.isLetter() || it == ' ' }.trim(),
                        emoji = when {
                            selectedType.contains("Tractor") -> "🚜"
                            selectedType.contains("Harvester") -> "🌾"
                            selectedType.contains("Tiller") -> "⚙️"
                            selectedType.contains("Sprayer") -> "💧"
                            selectedType.contains("Rotavator") -> "🔧"
                            else -> "🚜"
                        },
                        brand = brand,
                        ownerName = ownerName,
                        hourlyRate = hourlyRate.toIntOrNull() ?: 0,
                        dailyRate = dailyRate.toIntOrNull() ?: 0,
                        conditionRating = conditionRating,
                        lastServiceDate = lastServiceDate,
                        isAvailable = true
                    )
                    kotlinx.coroutines.MainScope().launch {
                        val location = LocationHelper.getCurrentLocation(context)
                        val finalMachine = newMachine.copy(
                            lat = location?.latitude ?: 0.0,
                            lng = location?.longitude ?: 0.0
                        )
                        FirebaseHelper.addMachine(finalMachine, selectedImageUris)
                        isSaving = false
                        showSuccess = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1B6B2F)
                ),
                enabled = !isSaving && selectedType.isNotEmpty() && brand.isNotEmpty() && hourlyRate.isNotEmpty() && dailyRate.isNotEmpty()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "✅ List My Machine",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // SUCCESS DIALOG
    if (showSuccess) {
        AlertDialog(
            onDismissRequest = { },
            title = {
                Text(
                    text = "🎉 Machine Listed!",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B6B2F)
                )
            },
            text = {
                Text(
                    text = "Your $selectedType has been listed successfully! " +
                            "Renters nearby can now see and request your machine."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccess = false
                        onMachineAdded()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B6B2F)
                    )
                ) {
                    Text("Go to Dashboard", color = Color.White)
                }
            }
        )
    }
}