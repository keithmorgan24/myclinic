package com.keith.myclinic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.ColorLocalHotspot
import com.keith.myclinic.ui.theme.ColorOnline
import com.keith.myclinic.ui.theme.ColorPending
import com.keith.myclinic.ui.theme.CyberCyan
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.MyclinicTheme
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary

@Composable
fun ResourceCard(
    resource: ClinicResource,
    onClick: () -> Unit,
    onDispenseQuick: (Int) -> Unit,
    onRestockQuick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowStock = resource.isLowStock
    val stockRatio = (resource.quantity.toFloat() / (resource.reorderThreshold * 2.5f).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(
            1.dp,
            if (isLowStock) ColorConflict.copy(alpha = 0.6f) else DarkSurfaceBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row: Category Chip + Sync Status Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryChip(category = resource.category)
                SyncStatusIcon(status = resource.syncStatus)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Resource Name
            Text(
                text = resource.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Location
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = resource.location,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stock Health Gauge
            LinearProgressIndicator(
                progress = { stockRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (isLowStock) ColorConflict else SupabaseEmeraldBright,
                trackColor = DarkSurfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Stock numbers and Stepper Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${resource.quantity}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isLowStock) ColorConflict else SupabaseEmeraldBright
                        )
                        Text(
                            text = " units",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                        )
                    }

                    if (isLowStock) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ColorConflict,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Low Stock: min ${resource.reorderThreshold}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ColorConflict
                            )
                        }
                    } else {
                        Text(
                            text = "Min threshold: ${resource.reorderThreshold}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                // Modern Stepper Button Pair
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceVariant)
                        .padding(3.dp)
                ) {
                    IconButton(
                        onClick = { onDispenseQuick(1) },
                        enabled = resource.quantity > 0,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Dispense 1",
                            tint = if (resource.quantity > 0) TextPrimary else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 1.dp, height = 16.dp)
                            .background(DarkSurfaceBorder)
                    )

                    IconButton(
                        onClick = { onRestockQuick(1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Restock 1",
                            tint = SupabaseEmeraldBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(category: ResourceCategory) {
    val (label, dotColor) = when (category) {
        ResourceCategory.MEDICINE -> "Medicine" to SupabaseEmerald
        ResourceCategory.PPE -> "PPE" to ColorLocalHotspot
        ResourceCategory.DIAGNOSTIC -> "Diagnostic" to CyberCyan
        ResourceCategory.EQUIPMENT -> "Equipment" to ColorPending
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(dotColor.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = dotColor
        )
    }
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Healthy Stock Card", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ResourceCardHealthyPreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ResourceCard(
                resource = ClinicResource(
                    id = "preview-1",
                    name = "Amoxicillin 500mg (Capsules)",
                    category = ResourceCategory.MEDICINE,
                    quantity = 140,
                    reorderThreshold = 50,
                    location = "Cabinet A - Shelf 2",
                    syncStatus = SyncStatus.SYNCED
                ),
                onClick = {},
                onDispenseQuick = {},
                onRestockQuick = {}
            )
        }
    }
}

@Preview(name = "Low Stock Card", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ResourceCardLowStockPreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ResourceCard(
                resource = ClinicResource(
                    id = "preview-2",
                    name = "Rapid Malaria Test Kits",
                    category = ResourceCategory.DIAGNOSTIC,
                    quantity = 18,
                    reorderThreshold = 30,
                    location = "Diagnostic Bay",
                    syncStatus = SyncStatus.PENDING
                ),
                onClick = {},
                onDispenseQuick = {},
                onRestockQuick = {}
            )
        }
    }
}
