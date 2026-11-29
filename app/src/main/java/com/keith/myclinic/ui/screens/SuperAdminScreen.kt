package com.keith.myclinic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.UserProfile
import com.keith.myclinic.models.UserRole
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.components.ConflictLogDialog
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.ColorPending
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
fun SuperAdminScreen(
    viewModel: ClinicViewModel,
    onNavigateBack: () -> Unit
) {
    val staffRoster by viewModel.staffRoster.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val connectivityState by viewModel.connectivityState.collectAsState()
    val conflicts by viewModel.conflicts.collectAsState()
    val resources by viewModel.resources.collectAsState()

    var showConflictDialog by remember { mutableStateOf(false) }

    SuperAdminContent(
        staffRoster = staffRoster,
        pendingCount = pendingCount,
        connectivityState = connectivityState,
        conflictsCount = conflicts.size,
        totalResources = resources.size,
        lowStockCount = resources.count { it.isLowStock },
        onNavigateBack = onNavigateBack,
        onRoleChange = { userId, newRole -> viewModel.updateStaffRole(userId, newRole) },
        onTriggerSync = { viewModel.triggerManualSync() },
        onViewConflicts = { showConflictDialog = true }
    )

    if (showConflictDialog) {
        ConflictLogDialog(
            conflicts = conflicts,
            onDismiss = { showConflictDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminContent(
    staffRoster: List<UserProfile>,
    pendingCount: Int,
    connectivityState: ConnectivityState,
    conflictsCount: Int,
    totalResources: Int,
    lowStockCount: Int,
    onNavigateBack: () -> Unit,
    onRoleChange: (String, UserRole) -> Unit,
    onTriggerSync: () -> Unit,
    onViewConflicts: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE65100).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Super Admin",
                                tint = Color(0xFFFFB74D),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Super Admin Command Center",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBackground)
            )
        },
        containerColor = ObsidianBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Root Privileges Banner Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1508)),
                    border = BorderStroke(1.dp, Color(0xFFE65100).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Root",
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "ROOT ACCESS GRANTED",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB74D),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Logged in as superadmin@myclinic.org. Full permission to reassign staff clinical roles and inspect sync queues.",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Sync Engine & Queue Telemetry
            item {
                Text(
                    text = "SYNC ENGINE TELEMETRY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SupabaseEmeraldBright,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkSurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TelemetryMetric(
                                label = "Connectivity",
                                value = connectivityState.name,
                                color = if (connectivityState == ConnectivityState.ONLINE) SupabaseEmeraldBright else ColorPending
                            )
                            TelemetryMetric(
                                label = "FIFO Queue",
                                value = "$pendingCount ops",
                                color = if (pendingCount > 0) ColorPending else SupabaseEmeraldBright
                            )
                            TelemetryMetric(
                                label = "Active Items",
                                value = "$totalResources",
                                color = TextPrimary
                            )
                            TelemetryMetric(
                                label = "Stock Alerts",
                                value = "$lowStockCount",
                                color = if (lowStockCount > 0) ColorConflict else SupabaseEmeraldBright
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onTriggerSync,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DarkSurfaceVariant,
                                    contentColor = SupabaseEmeraldBright
                                ),
                                border = BorderStroke(1.dp, SupabaseEmerald.copy(alpha = 0.4f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sync",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Force Queue Sync", fontSize = 12.sp)
                            }

                            if (conflictsCount > 0) {
                                Button(
                                    onClick = onViewConflicts,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorConflict.copy(alpha = 0.2f),
                                        contentColor = ColorConflict
                                    ),
                                    border = BorderStroke(1.dp, ColorConflict)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Conflicts",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Conflicts ($conflictsCount)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Staff Roster & Role Allocations
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STAFF ROSTER & CLINICAL ROLE ALLOCATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SupabaseEmeraldBright,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${staffRoster.size} Personnel",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            items(
                items = staffRoster,
                key = { it.id }
            ) { staff ->
                StaffRosterCard(
                    staff = staff,
                    onRoleSelected = { newRole -> onRoleChange(staff.id, newRole) }
                )
            }
        }
    }
}

@Composable
private fun StaffRosterCard(
    staff: UserProfile,
    onRoleSelected: (UserRole) -> Unit
) {
    var isDropdownOpen by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = staff.fullName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (staff.isSuperAdmin) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFE65100).copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SUPER ADMIN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFB74D)
                            )
                        }
                    }
                }

                Text(
                    text = staff.email,
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Text(
                    text = staff.role.title,
                    fontSize = 11.sp,
                    color = SupabaseEmeraldBright,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Role Change Selector
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(8.dp))
                        .clickable { isDropdownOpen = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Change Role",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Change Role",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = isDropdownOpen,
                    onDismissRequest = { isDropdownOpen = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    UserRole.entries.forEach { role ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = role.title,
                                    fontSize = 12.sp,
                                    color = if (role == staff.role) SupabaseEmeraldBright else TextPrimary,
                                    fontWeight = if (role == staff.role) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onRoleSelected(role)
                                isDropdownOpen = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetric(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Preview(name = "Super Admin Screen Preview", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun SuperAdminScreenPreview() {
    MyclinicTheme {
        SuperAdminContent(
            staffRoster = listOf(
                UserProfile("1", "superadmin@myclinic.org", "Super Admin Keith", UserRole.SUPER_ADMIN),
                UserProfile("2", "mary.nurse@myclinic.org", "Nurse Mary", UserRole.NURSE),
                UserProfile("3", "john.doctor@myclinic.org", "Dr. John", UserRole.DOCTOR)
            ),
            pendingCount = 2,
            connectivityState = ConnectivityState.ONLINE,
            conflictsCount = 1,
            totalResources = 42,
            lowStockCount = 3,
            onNavigateBack = {},
            onRoleChange = { _, _ -> },
            onTriggerSync = {},
            onViewConflicts = {}
        )
    }
}
