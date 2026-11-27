package com.keith.myclinic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.MyclinicTheme
import com.keith.myclinic.ui.theme.ObsidianBackground
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditResourceSheet(
    initialResource: ClinicResource? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        category: ResourceCategory,
        quantity: Int,
        reorderThreshold: Int,
        location: String,
        notes: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceBorder)
            )
        }
    ) {
        AddEditResourceContent(
            initialResource = initialResource,
            onDismiss = onDismiss,
            onSave = onSave
        )
    }
}

@Composable
fun AddEditResourceContent(
    initialResource: ClinicResource? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        category: ResourceCategory,
        quantity: Int,
        reorderThreshold: Int,
        location: String,
        notes: String?
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialResource?.name ?: "") }
    var category by remember { mutableStateOf(initialResource?.category ?: ResourceCategory.MEDICINE) }
    var quantity by remember { mutableIntStateOf(initialResource?.quantity ?: 50) }
    var reorderThreshold by remember { mutableIntStateOf(initialResource?.reorderThreshold ?: 15) }
    var location by remember { mutableStateOf(initialResource?.location ?: "Dispensary • Shelf A") }
    var notes by remember { mutableStateOf(initialResource?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SupabaseEmerald,
        unfocusedBorderColor = DarkSurfaceBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = SupabaseEmerald,
        unfocusedLabelColor = TextSecondary,
        cursorColor = SupabaseEmeraldBright
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (initialResource == null) "Register New Supply" else "Edit Supply Item",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Durable local persistence with strict FIFO sync",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Category Segmented Chips
        Column {
            Text(
                text = "RESOURCE CATEGORY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResourceCategory.entries.forEach { cat ->
                    val isSelected = category == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) SupabaseEmerald else DarkSurfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) SupabaseEmerald else DarkSurfaceBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { category = cat }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) ObsidianBackground else TextSecondary
                        )
                    }
                }
            }
        }

        // Item Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMessage = null },
            label = { Text("Item Name") },
            placeholder = { Text("e.g. Amoxicillin 500mg, Nitrile Gloves (M)") },
            colors = textFieldColors,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        // Quantity & Reorder Threshold Steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quantity Box
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "CURRENT STOCK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text(text = "$quantity", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SupabaseEmeraldBright)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    IconButton(
                        onClick = { if (quantity > 0) quantity-- },
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(DarkSurfaceBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "-1", tint = TextPrimary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = { quantity++ },
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(DarkSurfaceBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "+1", tint = SupabaseEmeraldBright, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Reorder Threshold Box
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurfaceVariant)
                    .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "MIN THRESHOLD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text(text = "$reorderThreshold", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    IconButton(
                        onClick = { if (reorderThreshold > 1) reorderThreshold-- },
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(DarkSurfaceBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "-1", tint = TextPrimary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = { reorderThreshold++ },
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(DarkSurfaceBorder)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "+1", tint = SupabaseEmeraldBright, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Location
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Storage Location / Shelf") },
            placeholder = { Text("e.g. Cabinet A - Shelf 2") },
            colors = textFieldColors,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        // Notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Batch / Expiry / Notes") },
            placeholder = { Text("e.g. Batch #AMX-2026-08") },
            colors = textFieldColors,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = androidx.compose.ui.graphics.Color.Red,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Save Button
        Button(
            onClick = {
                if (name.isBlank()) {
                    errorMessage = "Please enter an item name"
                    return@Button
                }
                onSave(
                    initialResource?.id,
                    name.trim(),
                    category,
                    quantity,
                    reorderThreshold,
                    location.trim(),
                    notes.trim().ifEmpty { null }
                )
                onDismiss()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SupabaseEmerald)
        ) {
            Text(
                text = if (initialResource == null) "Add to Clinic Inventory" else "Save Changes",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianBackground
            )
        }
    }
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Add Supply Sheet Preview", showBackground = true, backgroundColor = 0xFF13151D)
@Composable
fun AddEditResourceSheetPreview() {
    MyclinicTheme {
        AddEditResourceContent(
            onDismiss = {},
            onSave = { _, _, _, _, _, _, _ -> }
        )
    }
}
