package com.keith.myclinic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.components.ConnectivityBadge
import com.keith.myclinic.ui.components.ConflictLogDialog
import com.keith.myclinic.ui.components.PendingQueueBadge
import com.keith.myclinic.ui.components.ResourceCard
import com.keith.myclinic.ui.theme.ColorConflict
import com.keith.myclinic.ui.theme.ColorOnline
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
fun HomeScreen(
    viewModel: ClinicViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val resources by viewModel.resources.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val connectivityState by viewModel.connectivityState.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val conflicts by viewModel.conflicts.collectAsState()
    val currentActor by viewModel.actorName.collectAsState()

    var showAddSheet by remember { mutableStateOf(false) }
    var showConflictDialog by remember { mutableStateOf(false) }

    HomeContent(
        resources = resources,
        searchQuery = searchQuery,
        selectedCategory = selectedCategory,
        connectivityState = connectivityState,
        pendingCount = pendingCount,
        conflictsCount = conflicts.size,
        currentActor = currentActor,
        onSearchQueryChange = { viewModel.setSearchQuery(it) },
        onCategorySelect = { viewModel.setCategory(it) },
        onActorSelect = { viewModel.setActor(it) },
        onSyncClick = { viewModel.triggerManualSync() },
        onAddClick = { showAddSheet = true },
        onConflictBadgeClick = { showConflictDialog = true },
        onResourceClick = { id ->
            viewModel.selectResource(id)
            onNavigateToDetail(id)
        },
        onDispenseQuick = { id, count -> viewModel.dispense(id, count) },
        onRestockQuick = { id, count -> viewModel.restock(id, count) }
    )

    if (showAddSheet) {
        AddEditResourceSheet(
            onDismiss = { showAddSheet = false },
            onSave = { id, name, category, quantity, threshold, location, notes ->
                viewModel.saveResource(id, name, category, quantity, threshold, location, notes)
            }
        )
    }

    if (showConflictDialog) {
        ConflictLogDialog(
            conflicts = conflicts,
            onDismiss = { showConflictDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    resources: List<ClinicResource>,
    searchQuery: String,
    selectedCategory: ResourceCategory?,
    connectivityState: ConnectivityState,
    pendingCount: Int,
    conflictsCount: Int,
    currentActor: String,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ResourceCategory?) -> Unit,
    onActorSelect: (String) -> Unit,
    onSyncClick: () -> Unit,
    onAddClick: () -> Unit,
    onConflictBadgeClick: () -> Unit,
    onResourceClick: (String) -> Unit,
    onDispenseQuick: (String, Int) -> Unit,
    onRestockQuick: (String, Int) -> Unit
) {
    val lowStockCount = resources.count { it.isLowStock }
    val actors = listOf("Nurse Mary", "Dr. John", "Lab Tech Grace", "Admin Keith")
    var isActorMenuOpen by remember { mutableStateOf(false) }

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
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(SupabaseEmeraldBright)
                        )
                        Text(
                            text = "MyClinic Tracker",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                },
                actions = {
                    // Staff Selector Dropdown Pill
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(DarkSurfaceVariant)
                                .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(20.dp))
                                .clickable { isActorMenuOpen = true }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Staff",
                                tint = SupabaseEmeraldBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = currentActor.substringBefore(" "),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = isActorMenuOpen,
                            onDismissRequest = { isActorMenuOpen = false },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            actors.forEach { actor ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = actor,
                                            color = if (actor == currentActor) SupabaseEmeraldBright else TextPrimary,
                                            fontWeight = if (actor == currentActor) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        onActorSelect(actor)
                                        isActorMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = SupabaseEmeraldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = SupabaseEmerald,
                contentColor = ObsidianBackground,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Supply Item",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = ObsidianBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Live Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConnectivityBadge(
                        state = connectivityState,
                        onClick = onSyncClick
                    )
                    PendingQueueBadge(
                        pendingCount = pendingCount,
                        onClick = onSyncClick
                    )
                }

                if (conflictsCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(ColorConflict.copy(alpha = 0.15f))
                            .border(1.dp, ColorConflict.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { onConflictBadgeClick() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Conflicts",
                            tint = ColorConflict,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "$conflictsCount conflicts",
                            fontSize = 11.sp,
                            color = ColorConflict,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Modern Search Bar with Clear Button
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search supplies, active batch, shelf...", color = TextMuted, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SupabaseEmerald,
                    unfocusedBorderColor = DarkSurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = SupabaseEmeraldBright,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterPill(
                    label = "All Supplies",
                    isSelected = selectedCategory == null,
                    onClick = { onCategorySelect(null) }
                )

                ResourceCategory.entries.forEach { cat ->
                    CategoryFilterPill(
                        label = cat.name.lowercase().replaceFirstChar { it.uppercase() },
                        isSelected = selectedCategory == cat,
                        onClick = { onCategorySelect(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tech Metrics Grid Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkSurfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricItem(label = "Total Active", value = "${resources.size}", color = TextPrimary)

                    Box(modifier = Modifier.size(width = 1.dp, height = 28.dp).background(DarkSurfaceBorder))

                    MetricItem(
                        label = "Low Stock Alerts",
                        value = "$lowStockCount",
                        color = if (lowStockCount > 0) ColorConflict else SupabaseEmeraldBright
                    )

                    Box(modifier = Modifier.size(width = 1.dp, height = 28.dp).background(DarkSurfaceBorder))

                    MetricItem(
                        label = "FIFO Queue",
                        value = "$pendingCount",
                        color = if (pendingCount > 0) ColorPending else SupabaseEmeraldBright
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Supply Items List
            if (resources.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (searchQuery.isNotBlank() || selectedCategory != null) {
                                "No supplies match your search filter"
                            } else {
                                "Clinic inventory is empty"
                            },
                            color = TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Tap + at bottom right to add new clinic stock",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(
                        items = resources,
                        key = { it.id }
                    ) { resource ->
                        ResourceCard(
                            resource = resource,
                            onClick = { onResourceClick(resource.id) },
                            onDispenseQuick = { count -> onDispenseQuick(resource.id, count) },
                            onRestockQuick = { count -> onRestockQuick(resource.id, count) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SupabaseEmerald else DarkSurface)
            .border(1.dp, if (isSelected) SupabaseEmerald else DarkSurfaceBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) ObsidianBackground else TextSecondary
        )
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = label, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Medium)
    }
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Home Screen Modern Preview", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun HomeScreenPreview() {
    MyclinicTheme {
        HomeContent(
            resources = listOf(
                ClinicResource(
                    id = "p-1",
                    name = "Amoxicillin 500mg (Capsules)",
                    category = ResourceCategory.MEDICINE,
                    quantity = 140,
                    reorderThreshold = 50,
                    location = "Cabinet A - Shelf 2",
                    syncStatus = SyncStatus.SYNCED
                ),
                ClinicResource(
                    id = "p-2",
                    name = "Rapid Malaria Test Kits",
                    category = ResourceCategory.DIAGNOSTIC,
                    quantity = 15,
                    reorderThreshold = 30,
                    location = "Diagnostic Bay",
                    syncStatus = SyncStatus.PENDING
                )
            ),
            searchQuery = "",
            selectedCategory = null,
            connectivityState = ConnectivityState.ONLINE,
            pendingCount = 1,
            conflictsCount = 0,
            currentActor = "Nurse Mary",
            onSearchQueryChange = {},
            onCategorySelect = {},
            onActorSelect = {},
            onSyncClick = {},
            onAddClick = {},
            onConflictBadgeClick = {},
            onResourceClick = {},
            onDispenseQuick = { _, _ -> },
            onRestockQuick = { _, _ -> }
        )
    }
}
