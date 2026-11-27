package com.keith.myclinic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ActionType
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncSource
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.components.ActivityHistoryTimeline
import com.keith.myclinic.ui.components.CategoryChip
import com.keith.myclinic.ui.components.SyncStatusIcon
import com.keith.myclinic.ui.theme.ColorConflict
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceDetailScreen(
    viewModel: ClinicViewModel,
    onNavigateBack: () -> Unit
) {
    val resource by viewModel.selectedResource.collectAsState()
    val activityLogs by viewModel.activityLogs.collectAsState()
    val currentActor by viewModel.actorName.collectAsState()

    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (resource == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("Supply item not found or was removed", color = TextSecondary)
        }
        return
    }

    val item = resource!!

    ResourceDetailContent(
        item = item,
        activityLogs = activityLogs,
        currentActor = currentActor,
        onNavigateBack = onNavigateBack,
        onEditClick = { showEditSheet = true },
        onDeleteClick = { showDeleteConfirmDialog = true },
        onDispense = { count -> viewModel.dispense(item.id, count) },
        onRestock = { count -> viewModel.restock(item.id, count) }
    )

    if (showEditSheet) {
        AddEditResourceSheet(
            initialResource = item,
            onDismiss = { showEditSheet = false },
            onSave = { id, name, category, quantity, threshold, location, notes ->
                viewModel.saveResource(id, name, category, quantity, threshold, location, notes)
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = DarkSurface,
            title = { Text("Archive Supply Item", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to archive '${item.name}'? An offline tombstone will be recorded to prevent recreation from old syncs.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteResource(item.id)
                        showDeleteConfirmDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorConflict)
                ) {
                    Text("Archive", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceDetailContent(
    item: ClinicResource,
    activityLogs: List<ActivityLog>,
    currentActor: String,
    onNavigateBack: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDispense: (Int) -> Unit,
    onRestock: (Int) -> Unit
) {
    val isLowStock = item.isLowStock
    val stockRatio = (item.quantity.toFloat() / (item.reorderThreshold * 2.5f).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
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
                actions = {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = SupabaseEmeraldBright,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ColorConflict,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBackground)
            )
        },
        containerColor = ObsidianBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Hero Overview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, if (isLowStock) ColorConflict.copy(alpha = 0.6f) else DarkSurfaceBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryChip(category = item.category)
                        SyncStatusIcon(status = item.syncStatus)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "CURRENT AVAILABLE STOCK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "${item.quantity} units",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isLowStock) ColorConflict else SupabaseEmeraldBright
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "REORDER MIN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "${item.reorderThreshold} units",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Stock health gauge
                    LinearProgressIndicator(
                        progress = { stockRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (isLowStock) ColorConflict else SupabaseEmeraldBright,
                        trackColor = DarkSurfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    if (isLowStock) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorConflict.copy(alpha = 0.15f))
                                .border(1.dp, ColorConflict.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ColorConflict,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Low Stock Alert: Current units at or below reorder threshold!",
                                fontSize = 12.sp,
                                color = ColorConflict,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = item.location,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (!item.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Notes: ${item.notes}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(DarkSurfaceBorder)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Version: v${item.version} • Last updated by ${item.updatedBy} at ${formatDetailTime(item.updatedAt)}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            // Quick Operations Matrix Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkSurfaceBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Quick Stock Steppers (Acting: $currentActor)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Dispense matrix
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionButton(
                            label = "-1 Dispense",
                            color = ColorConflict,
                            enabled = item.quantity >= 1,
                            modifier = Modifier.weight(1f)
                        ) {
                            onDispense(1)
                        }
                        QuickActionButton(
                            label = "-5 Dispense",
                            color = ColorConflict,
                            enabled = item.quantity >= 5,
                            modifier = Modifier.weight(1f)
                        ) {
                            onDispense(5)
                        }
                        QuickActionButton(
                            label = "-10 Dispense",
                            color = ColorConflict,
                            enabled = item.quantity >= 10,
                            modifier = Modifier.weight(1f)
                        ) {
                            onDispense(10)
                        }
                    }

                    // Restock matrix
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionButton(
                            label = "+5 Restock",
                            color = SupabaseEmeraldBright,
                            enabled = true,
                            modifier = Modifier.weight(1f)
                        ) {
                            onRestock(5)
                        }
                        QuickActionButton(
                            label = "+20 Restock",
                            color = SupabaseEmeraldBright,
                            enabled = true,
                            modifier = Modifier.weight(1f)
                        ) {
                            onRestock(20)
                        }
                        QuickActionButton(
                            label = "+50 Restock",
                            color = SupabaseEmeraldBright,
                            enabled = true,
                            modifier = Modifier.weight(1f)
                        ) {
                            onRestock(50)
                        }
                    }
                }
            }

            // Item Activity History Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Activity History & Audit Trail",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                ActivityHistoryTimeline(logs = activityLogs)
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    color: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkSurfaceVariant,
            disabledContainerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) color else TextMuted
        )
    }
}

private fun formatDetailTime(epochMillis: Long): String {
    val sdf = SimpleDateFormat("h:mm a, d MMM yyyy", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Resource Detail Screen Preview", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ResourceDetailScreenPreview() {
    MyclinicTheme {
        ResourceDetailContent(
            item = ClinicResource(
                id = "p-1",
                name = "Amoxicillin 500mg (Capsules)",
                category = ResourceCategory.MEDICINE,
                quantity = 140,
                reorderThreshold = 50,
                location = "Cabinet A - Shelf 2",
                notes = "Batch #AMX-2026-08",
                syncStatus = SyncStatus.SYNCED
            ),
            activityLogs = listOf(
                ActivityLog(
                    recordId = "p-1",
                    actorName = "Nurse Mary",
                    actionType = ActionType.STOCK_DISPENSED,
                    quantityDelta = -2,
                    resultingQuantity = 138,
                    syncSource = SyncSource.LOCAL_HOTSPOT
                )
            ),
            currentActor = "Nurse Mary",
            onNavigateBack = {},
            onEditClick = {},
            onDeleteClick = {},
            onDispense = {},
            onRestock = {}
        )
    }
}
