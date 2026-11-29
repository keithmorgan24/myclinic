package com.keith.myclinic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.Clinic
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.theme.CyberCyan
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.ObsidianBackground
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicSelectionScreen(
    viewModel: ClinicViewModel,
    onClinicSelected: (Clinic) -> Unit,
    onNavigateToAddClinic: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val clinics by viewModel.clinics.collectAsState()

    var clinicRequiringPasscode by remember { mutableStateOf<Clinic?>(null) }
    var enteredPasscode by remember { mutableStateOf("") }
    var isPasscodeVisible by remember { mutableStateOf(false) }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    var recoveryMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadClinics()
    }

    Scaffold(
        containerColor = ObsidianBackground,
        topBar = {
            TopAppBar(
                title = { Text("Find Your Clinic", fontWeight = FontWeight.Bold, color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Text(
                text = "Select your clinic tenant from Supabase or register a new one below:",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (clinics.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No clinics registered in cloud yet.",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Click the button below to add and persist your clinic database tenant in Supabase.",
                            fontSize = 13.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(clinics) { clinic ->
                        Card(
                            onClick = {
                                if (!clinic.accessCode.isNullOrBlank()) {
                                    clinicRequiringPasscode = clinic
                                    enteredPasscode = ""
                                    isPasscodeVisible = false
                                    passcodeError = null
                                    recoveryMessage = null
                                } else {
                                    viewModel.selectClinic(clinic)
                                    onClinicSelected(clinic)
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DarkSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(SupabaseEmerald.copy(alpha = 0.15f))
                                ) {
                                    Icon(
                                        imageVector = if (!clinic.accessCode.isNullOrBlank()) Icons.Default.Lock else Icons.Default.Business,
                                        contentDescription = null,
                                        tint = if (!clinic.accessCode.isNullOrBlank()) CyberCyan else SupabaseEmeraldBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = clinic.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        if (!clinic.accessCode.isNullOrBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(CyberCyan.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = "SECURED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${clinic.location} • ${clinic.type}",
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add clinic button if not listed above
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Can't find your clinic?",
                    fontSize = 13.sp,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onNavigateToAddClinic,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Click here to add your clinic if it is not listed above", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }

    if (clinicRequiringPasscode != null) {
        AlertDialog(
            onDismissRequest = { clinicRequiringPasscode = null; recoveryMessage = null },
            containerColor = DarkSurface,
            title = { Text("Clinic Password Required", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter password for ${clinicRequiringPasscode?.name}", color = TextSecondary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = enteredPasscode,
                        onValueChange = { enteredPasscode = it; passcodeError = null; recoveryMessage = null },
                        label = { Text("Clinic Password") },
                        trailingIcon = {
                            IconButton(onClick = { isPasscodeVisible = !isPasscodeVisible }) {
                                Icon(
                                    imageVector = if (isPasscodeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (isPasscodeVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (passcodeError != null) {
                        Text(text = passcodeError!!, color = Color(0xFFE53935), fontSize = 12.sp)
                    }

                    if (recoveryMessage != null) {
                        Text(text = recoveryMessage!!, color = SupabaseEmeraldBright, fontSize = 12.sp)
                    }

                    // Forgot Password text button
                    TextButton(
                        onClick = {
                            val target = clinicRequiringPasscode!!
                            val email = target.adminEmail
                            if (!email.isNullOrBlank()) {
                                viewModel.recoverPassword(email) { _ ->
                                    recoveryMessage = "Password reset instructions sent to admin email: $email"
                                }
                            } else {
                                recoveryMessage = "No recovery email registered for this clinic."
                            }
                        },
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(text = "Forgot Password?", color = CyberCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = clinicRequiringPasscode!!
                        if (enteredPasscode.trim() == target.accessCode) {
                            viewModel.selectClinic(target)
                            clinicRequiringPasscode = null
                            recoveryMessage = null
                            onClinicSelected(target)
                        } else {
                            passcodeError = "Incorrect clinic password."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SupabaseEmerald)
                ) {
                    Text("Verify & Enter", color = ObsidianBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { clinicRequiringPasscode = null; recoveryMessage = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
