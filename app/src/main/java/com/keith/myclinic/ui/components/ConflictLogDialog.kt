package com.keith.myclinic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ConflictEntry
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceVariant
import com.keith.myclinic.ui.theme.SupabaseEmerald
import com.keith.myclinic.ui.theme.TextMuted
import com.keith.myclinic.ui.theme.TextPrimary
import com.keith.myclinic.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConflictLogDialog(
    conflicts: List<ConflictEntry>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ColorConflict,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Conflict Audit Log (${conflicts.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        },
        text = {
            if (conflicts.isEmpty()) {
                Text(
                    text = "No concurrent sync conflicts detected. All mutations synchronized cleanly via FIFO sequence.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(conflicts) { entry ->
                        ConflictItemCard(entry)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SupabaseEmerald)
            ) {
                Text(text = "Dismiss", color = DarkSurface)
            }
        }
    )
}

@Composable
private fun ConflictItemCard(entry: ConflictEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurfaceVariant)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Resolved via LWW",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ColorConflict
            )
            Text(
                text = formatConflictTime(entry.detectedAt),
                fontSize = 11.sp,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Winning (v${entry.winningVersion}): ${entry.winningPayload}",
            fontSize = 12.sp,
            color = SupabaseEmerald
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Rejected (v${entry.rejectedVersion}): ${entry.rejectedPayload}",
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}

private fun formatConflictTime(epochMillis: Long): String {
    val sdf = SimpleDateFormat("h:mm a, d MMM", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}
