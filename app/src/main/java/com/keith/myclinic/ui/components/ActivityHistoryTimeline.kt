package com.keith.myclinic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ActionType
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.SyncSource
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.ColorLocalHotspot
import com.keith.myclinic.ui.theme.ColorOnline
import com.keith.myclinic.ui.theme.ColorPending
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.MyclinicTheme
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityHistoryTimeline(
    logs: List<ActivityLog>,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No activity logs recorded yet",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
        return
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            logs.forEachIndexed { index, log ->
                ActivityHistoryRow(
                    log = log,
                    isLast = index == logs.lastIndex
                )
            }
        }
    }
}

@Composable
fun ActivityHistoryRow(
    log: ActivityLog,
    isLast: Boolean
) {
    val (actionTitle, actionColor, actionIcon) = when (log.actionType) {
        ActionType.STOCK_DISPENSED -> Triple(
            "${log.actorName} dispensed ${-log.quantityDelta} units",
            ColorConflict,
            Icons.Default.Remove
        )
        ActionType.STOCK_ADDED -> Triple(
            "${log.actorName} restocked +${log.quantityDelta} units",
            SupabaseEmeraldBright,
            Icons.Default.Add
        )
        ActionType.CREATED -> Triple(
            "${log.actorName} created supply item",
            ColorOnline,
            Icons.Default.Add
        )
        ActionType.UPDATED -> Triple(
            "${log.actorName} modified details",
            ColorPending,
            Icons.Default.Edit
        )
        ActionType.DELETED -> Triple(
            "${log.actorName} archived item",
            ColorConflict,
            Icons.Default.Archive
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Glowing Timeline Node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(actionColor.copy(alpha = 0.15f))
                    .border(1.dp, actionColor.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = actionIcon,
                    contentDescription = null,
                    tint = actionColor,
                    modifier = Modifier.size(11.dp)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(34.dp)
                        .background(DarkSurfaceBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Log details
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Text(
                    text = formatLogTime(log.timestamp),
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Balance: ${log.resultingQuantity}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )

                val (sourceTag, tagColor) = when (log.syncSource) {
                    SyncSource.CLOUD_SUPABASE -> "Cloud" to ColorOnline
                    SyncSource.LOCAL_HOTSPOT -> "Hotspot Mesh" to ColorLocalHotspot
                    SyncSource.LOCAL_OFFLINE -> "Local Queue" to ColorPending
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DarkSurfaceVariant)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(tagColor)
                    )
                    Text(
                        text = sourceTag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tagColor
                    )
                }
            }

            if (!log.notes.isNullOrBlank()) {
                Text(
                    text = log.notes,
                    fontSize = 11.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

private fun formatLogTime(epochMillis: Long): String {
    val sdf = SimpleDateFormat("h:mm a, d MMM", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Activity History Timeline", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ActivityHistoryTimelinePreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ActivityHistoryTimeline(
                logs = listOf(
                    ActivityLog(
                        recordId = "preview-1",
                        actorName = "Nurse Mary",
                        actionType = ActionType.STOCK_DISPENSED,
                        quantityDelta = -2,
                        resultingQuantity = 138,
                        syncSource = SyncSource.LOCAL_HOTSPOT
                    ),
                    ActivityLog(
                        recordId = "preview-1",
                        actorName = "Dr. John",
                        actionType = ActionType.STOCK_ADDED,
                        quantityDelta = 50,
                        resultingQuantity = 140,
                        syncSource = SyncSource.CLOUD_SUPABASE
                    )
                )
            )
        }
    }
}
