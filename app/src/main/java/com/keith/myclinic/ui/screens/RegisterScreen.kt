package com.keith.myclinic.ui.screens

import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.UserProfile
import com.keith.myclinic.models.UserRole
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

@Composable
fun RegisterScreen(
    onRegisterSuccess: (UserProfile) -> Unit,
    onNavigateBackToLogin: () -> Unit,
    onPerformSignUp: (String, String, String, UserRole, (Result<UserProfile>) -> Unit) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.NURSE) }
    var isRoleDropdownOpen by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val view = LocalView.current
    LaunchedEffect(view) {
        fun clearAutofillHighlight(v: View) {
            if (v is EditText) {
                if (Build.VERSION.SDK_INT >= 27) {
                    try {
                        val method = TextView::class.java.getMethod("setAutofilledHighlightColor", android.content.res.ColorStateList::class.java)
                        method.invoke(v, android.content.res.ColorStateList.valueOf(AndroidColor.TRANSPARENT))
                    } catch (_: Exception) {}
                }
                v.addTextChangedListener(object : android.text.TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    override fun afterTextChanged(s: android.text.Editable?) {
                        try {
                            v.background = null
                            v.invalidate()
                        } catch (_: Exception) {}
                    }
                })
            } else if (v is ViewGroup) {
                for (i in 0 until v.childCount) {
                    clearAutofillHighlight(v.getChildAt(i))
                }
            }
        }
        clearAutofillHighlight(view)
    }

    val selectableRoles = listOf(
        UserRole.NURSE,
        UserRole.DOCTOR,
        UserRole.LAB_TECH,
        UserRole.PHARMACIST,
        UserRole.ADMIN
    )

    // Password Security Analysis
    val hasMinLength = password.length >= 8
    val hasUppercase = password.any { it.isUpperCase() }
    val hasLowercase = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecial = password.any { !it.isLetterOrDigit() }

    val strengthScore = listOf(hasMinLength, hasUppercase, hasLowercase, hasDigit, hasSpecial).count { it }
    val strengthLabel = when {
        password.isEmpty() -> ""
        strengthScore <= 2 -> "Weak Password (Vulnerable)"
        strengthScore <= 4 -> "Moderate Password"
        else -> "Strong & Secure Password"
    }
    val strengthColor = when {
        password.isEmpty() -> Color.Transparent
        strengthScore <= 2 -> Color(0xFFE53935) // Red
        strengthScore <= 4 -> Color(0xFFFFA726) // Orange
        else -> SupabaseEmeraldBright // Green
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 24.dp)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Clinic Staff Registration",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Create a secure account with role permissions",
            fontSize = 13.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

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
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Full Name Field (Wrapped to intercept autofill highlight)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurface)
        ) {
            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    errorMessage = null
                },
                label = { Text("Full Name (e.g. Dr. John Kimani)", color = TextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Name",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SupabaseEmerald,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = SupabaseEmeraldBright,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Email Field (Wrapped to intercept autofill highlight)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurface)
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                label = { Text("Clinic Work Email", color = TextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SupabaseEmerald,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = SupabaseEmeraldBright,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Role Allocation Dropdown Selector
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Clinical Role Allocation",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(12.dp))
                        .clickable { isRoleDropdownOpen = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = selectedRole.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SupabaseEmeraldBright
                        )
                        Text(
                            text = "Permission Role: ${selectedRole.name}",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Role",
                        tint = TextSecondary
                    )
                }

                DropdownMenu(
                    expanded = isRoleDropdownOpen,
                    onDismissRequest = { isRoleDropdownOpen = false },
                    modifier = Modifier.background(DarkSurfaceVariant)
                ) {
                    selectableRoles.forEach { role ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = role.title,
                                        color = if (role == selectedRole) SupabaseEmeraldBright else TextPrimary,
                                        fontWeight = if (role == selectedRole) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = role.name,
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            },
                            onClick = {
                                selectedRole = role
                                isRoleDropdownOpen = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Password Field (Wrapped to intercept autofill highlight)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurface)
        ) {
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                label = { Text("Secure Password", color = TextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (password.isNotEmpty()) strengthColor else SupabaseEmerald,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = SupabaseEmeraldBright,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Live Password Strength Indicator & Checklist
        if (password.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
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

        Spacer(modifier = Modifier.height(24.dp))

        // Submit Button
        Button(
            onClick = {
                if (fullName.isBlank() || email.isBlank()) {
                    errorMessage = "Please enter your full name and work email."
                    return@Button
                }
                if (strengthScore < 3) {
                    errorMessage = "Password is too weak to prevent data breaches. Please fulfill at least 3 security criteria."
                    return@Button
                }
                isLoading = true
                errorMessage = null
                onPerformSignUp(email, password, fullName, selectedRole) { result ->
                    isLoading = false
                    result.fold(
                        onSuccess = { profile -> onRegisterSuccess(profile) },
                        onFailure = { err -> errorMessage = err.message ?: "Registration failed." }
                    )
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SupabaseEmerald,
                contentColor = ObsidianBackground
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ObsidianBackground,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Register Secure Account",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Back to Login Link
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account? ",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "Sign In",
                color = SupabaseEmeraldBright,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onNavigateBackToLogin() }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PasswordRequirementRow(text: String, met: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) SupabaseEmeraldBright else TextMuted,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            color = if (met) TextPrimary else TextMuted
        )
    }
}

@Preview(name = "Register Screen Preview", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun RegisterScreenPreview() {
    MyclinicTheme {
        RegisterScreen(
            onRegisterSuccess = {},
            onNavigateBackToLogin = {},
            onPerformSignUp = { _, _, _, _, cb ->
                cb(
                    Result.success(
                        UserProfile("1", "test@clinic.org", "Dr. Test", UserRole.DOCTOR)
                    )
                )
            }
        )
    }
}
