package com.keith.myclinic.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.ColorLocalHotspot
import com.keith.myclinic.ui.theme.ColorOffline
import com.keith.myclinic.ui.theme.ColorOnline
import com.keith.myclinic.ui.theme.ColorPending
import com.keith.myclinic.ui.theme.ColorUnreachable
import com.keith.myclinic.ui.theme.DarkSurface
import com.keith.myclinic.ui.theme.DarkSurfaceBorder
import com.keith.myclinic.ui.theme.MyclinicTheme
import com.keith.myclinic.ui.theme.SupabaseEmeraldBright

@Composable
fun ConnectivityBadge(
    state: ConnectivityState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (label, beaconColor) = when (state) {
        ConnectivityState.ONLINE -> "Online • Cloud" to ColorOnline
        ConnectivityState.LOCAL_HOTSPOT -> "Hotspot LAN" to ColorLocalHotspot
        ConnectivityState.UNREACHABLE -> "Unreachable" to ColorUnreachable
        ConnectivityState.OFFLINE -> "Offline Mode" to ColorOffline
    }

    val isLive = state == ConnectivityState.ONLINE || state == ConnectivityState.LOCAL_HOTSPOT

    // Live glowing beacon animation
    val infiniteTransition = rememberInfiniteTransition(label = "beacon")
    val beaconScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beaconScale"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface)
            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(20.dp))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(10.dp)
        ) {
            if (isLive) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .scale(beaconScale)
                        .clip(CircleShape)
                        .background(beaconColor.copy(alpha = 0.35f))
                )
            }
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(beaconColor)
            )
        }

        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun PendingQueueBadge(
    pendingCount: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    if (pendingCount <= 0) return

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ColorPending.copy(alpha = 0.15f))
            .border(1.dp, ColorPending.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Sync,
            contentDescription = "Pending Sync",
            tint = ColorPending,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "$pendingCount pending",
            color = ColorPending,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SyncStatusIcon(
    status: SyncStatus,
    modifier: Modifier = Modifier
) {
    val (color, icon) = when (status) {
        SyncStatus.SYNCED -> ColorOnline to Icons.Default.CheckCircle
        SyncStatus.PENDING -> ColorPending to Icons.Default.Sync
        SyncStatus.SYNCING -> SupabaseEmeraldBright to Icons.Default.Sync
        SyncStatus.FAILED -> ColorConflict to Icons.Default.Warning
        SyncStatus.CONFLICT -> ColorConflict to Icons.Default.Warning
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.name,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
    }
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Online Status Badge", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ConnectivityBadgeOnlinePreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectivityBadge(state = ConnectivityState.ONLINE)
        }
    }
}

@Preview(name = "Hotspot LAN Badge", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun ConnectivityBadgeHotspotPreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConnectivityBadge(state = ConnectivityState.LOCAL_HOTSPOT)
        }
    }
}

@Preview(name = "Pending Queue Badge", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun PendingQueueBadgePreview() {
    MyclinicTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            PendingQueueBadge(pendingCount = 4)
        }
    }
}
