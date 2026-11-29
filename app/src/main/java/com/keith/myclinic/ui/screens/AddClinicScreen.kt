package com.keith.myclinic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.Clinic
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.theme.CyberCyan
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.ObsidianBackground
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClinicScreen(
    viewModel: ClinicViewModel,
    onClinicCreated: (Clinic) -> Unit,
    onNavigateBack: () -> Unit
) {
    var clinicName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var clinicType by remember { mutableStateOf("General Hospital") }
    var adminEmail by remember { mutableStateOf("") }
    var clinicPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Password Security Analysis (same robust measures)
    val hasMinLength = clinicPassword.length >= 8
    val hasUppercase = clinicPassword.any { it.isUpperCase() }
    val hasLowercase = clinicPassword.any { it.isLowerCase() }
    val hasDigit = clinicPassword.any { it.isDigit() }
    val hasSpecial = clinicPassword.any { !it.isLetterOrDigit() }

    val strengthScore = listOf(hasMinLength, hasUppercase, hasLowercase, hasDigit, hasSpecial).count { it }
    val strengthLabel = when {
        clinicPassword.isEmpty() -> ""
        strengthScore <= 2 -> "Weak Passcode (Vulnerable)"
        strengthScore <= 4 -> "Moderate Passcode"
        else -> "Strong & Secure Clinic Password"
    }
    val strengthColor = when {
        clinicPassword.isEmpty() -> Color.Transparent
        strengthScore <= 2 -> Color(0xFFE53935)
        strengthScore <= 4 -> Color(0xFFFFA726)
        else -> SupabaseEmeraldBright
    }

    Scaffold(
        containerColor = ObsidianBackground,
        topBar = {
            TopAppBar(
                title = { Text("Register New Clinic Tenant", fontWeight = FontWeight.Bold, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Register your clinic by entering the required details below",
                fontSize = 14.sp,
                color = TextSecondary
            )

            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3F1515)),
                    border = BorderStroke(1.dp, Color(0xFFE53935)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFFF8A80),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = clinicName,
                onValueChange = { clinicName = it; errorMessage = null },
                label = { Text("Clinic Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it; errorMessage = null },
                label = { Text("Location") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clinicType,
                onValueChange = { clinicType = it },
                label = { Text("Clinic Type (e.g. Dispensary, Hospital)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = adminEmail,
                onValueChange = { adminEmail = it; errorMessage = null },
                label = { Text("Clinic Email") },
                placeholder = { Text("will be used for password reset if need be") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clinicPassword,
                onValueChange = { clinicPassword = it; errorMessage = null },
                label = { Text("Clinic Password (Required)") },
                placeholder = { Text("Secure password to enter clinic") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (clinicPassword.isNotEmpty()) strengthColor else CyberCyan,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedLabelColor = CyberCyan,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Live Password Strength Indicator & Checklist
            if (clinicPassword.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceVariant)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Security Level:", fontSize = 11.sp, color = TextMuted)
                        Text(text = strengthLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = strengthColor)
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    PasswordRequirementRow("At least 8 characters", hasMinLength)
                    PasswordRequirementRow("Contains uppercase letter (A-Z)", hasUppercase)
                    PasswordRequirementRow("Contains lowercase letter (a-z)", hasLowercase)
                    PasswordRequirementRow("Contains a number (0-9)", hasDigit)
                    PasswordRequirementRow("Contains special symbol (!@#$)", hasSpecial)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (clinicName.isBlank() || location.isBlank() || adminEmail.isBlank() || clinicPassword.isBlank()) {
                        errorMessage = "Please fill in all required fields (Name, Location, Email, Password)."
                        return@Button
                    }
                    if (strengthScore < 3) {
                        errorMessage = "Clinic password is too weak. Please meet at least 3 security criteria to protect clinic data."
                        return@Button
                    }
                    isLoading = true
                    val newClinic = Clinic(
                        id = UUID.randomUUID().toString(),
                        name = clinicName.trim(),
                        location = location.trim(),
                        type = clinicType.trim(),
                        adminEmail = adminEmail.trim(),
                        accessCode = clinicPassword
                    )
                    viewModel.createClinic(newClinic) { result ->
                        isLoading = false
                        result.fold(
                            onSuccess = { onClinicCreated(newClinic) },
                            onFailure = { err -> errorMessage = err.message ?: "Failed to save clinic" }
                        )
                    }
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = SupabaseEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianBackground)
                } else {
                    Text(text = "Save clinic", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
