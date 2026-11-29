package com.keith.myclinic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary

@Composable
fun AddEditResourceDialog(
    initialResource: ClinicResource? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        category: ResourceCategory,
        customLabel: String?,
        quantity: Int,
        reorderThreshold: Int,
        location: String,
        notes: String?
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialResource?.name ?: "") }
    var category by remember { mutableStateOf(initialResource?.category ?: ResourceCategory.MEDICINE) }
    var customLabel by remember { mutableStateOf(initialResource?.customLabel ?: "") }
    var quantityText by remember { mutableStateOf(initialResource?.quantity?.toString() ?: "50") }
    var thresholdText by remember { mutableStateOf(initialResource?.reorderThreshold?.toString() ?: "10") }
    var location by remember { mutableStateOf(initialResource?.location ?: "Main Dispensary") }
    var notes by remember { mutableStateOf(initialResource?.notes ?: "") }

    var isCategoryDropdownOpen by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SupabaseEmerald,
        unfocusedBorderColor = DarkSurfaceBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = SupabaseEmerald,
        unfocusedLabelColor = TextSecondary,
        cursorColor = SupabaseEmerald
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(
                text = if (initialResource == null) "Add New Clinic Supply" else "Edit Supply Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g. Paracetamol 500mg") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCategoryDropdownOpen = true }
                    )

                    DropdownMenu(
                        expanded = isCategoryDropdownOpen,
                        onDismissRequest = { isCategoryDropdownOpen = false },
                        modifier = Modifier.background(DarkSurfaceVariant)
                    ) {
                        ResourceCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name, color = TextPrimary) },
                                onClick = {
                                    category = cat
                                    isCategoryDropdownOpen = false
                                }
                            )
                        }
                    }
                }

                // Custom Label / Tag
                OutlinedTextField(
                    value = customLabel,
                    onValueChange = { customLabel = it },
                    label = { Text("Custom Label / Tag (optional)") },
                    placeholder = { Text("e.g. Emergency Stock, Donor A, Ward 3") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Quantity and Threshold
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Initial Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = thresholdText,
                        onValueChange = { thresholdText = it },
                        label = { Text("Reorder Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location / Shelf") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Expiry") },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = androidx.compose.ui.graphics.Color.Red,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Item name is required"
                        return@Button
                    }
                    val qty = quantityText.toIntOrNull() ?: 0
                    val th = thresholdText.toIntOrNull() ?: 10
                    onSave(
                        initialResource?.id,
                        name.trim(),
                        category,
                        customLabel.trim().ifEmpty { null },
                        qty,
                        th,
                        location.trim(),
                        notes.trim().ifEmpty { null }
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SupabaseEmerald)
            ) {
                Text(text = "Save", color = DarkSurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = TextSecondary)
            }
        }
    )
}
