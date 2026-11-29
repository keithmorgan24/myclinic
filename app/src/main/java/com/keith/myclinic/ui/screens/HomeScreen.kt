package com.keith.myclinic.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedButton
import com.keith.myclinic.ui.theme.CyberCyan
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.models.UserProfile
import com.keith.myclinic.models.UserRole
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.components.ConnectivityBadge
import com.keith.myclinic.ui.components.ConflictLogDialog
import com.keith.myclinic.ui.components.PendingQueueBadge
import com.keith.myclinic.ui.components.ResourceCard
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

enum class HomeBottomTab(val title: String) {
    INVENTORY("Inventory"),
    LOW_STOCK("Alerts"),
    SYNC_MESH("Sync Mesh"),
    PROFILE("Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ClinicViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSuperAdmin: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onExitClinic: () -> Unit
) {
    val resources by viewModel.resources.collectAsState()
    val lowStockResources by viewModel.lowStockResources.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val connectivityState by viewModel.connectivityState.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()
    val conflicts by viewModel.conflicts.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val staffRoster by viewModel.staffRoster.collectAsState()

    var currentTab by remember { mutableStateOf(HomeBottomTab.INVENTORY) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showConflictDialog by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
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
                            text = when (currentTab) {
                                HomeBottomTab.INVENTORY -> "Clinic Inventory"
                                HomeBottomTab.LOW_STOCK -> "Critical Stock Alerts"
                                HomeBottomTab.SYNC_MESH -> "Sync & Peer Mesh"
                                HomeBottomTab.PROFILE -> "Staff & Access"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                },
                actions = {
                    // Quick Sync Icon
                    IconButton(
                        onClick = { viewModel.triggerManualSync() },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = SupabaseEmeraldBright,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Super Admin shortcut icon if current user is super admin
                    if (currentUser?.isSuperAdmin == true) {
                        IconButton(
                            onClick = onNavigateToSuperAdmin,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE65100).copy(alpha = 0.25f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Super Admin",
                                tint = Color(0xFFFFB74D),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBackground,
                    scrolledContainerColor = DarkSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.border(BorderStroke(0.5.dp, DarkSurfaceBorder))
            ) {
                // Tab 1: Inventory
                NavigationBarItem(
                    selected = currentTab == HomeBottomTab.INVENTORY,
                    onClick = { currentTab = HomeBottomTab.INVENTORY },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "Inventory",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = { Text("Supplies", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SupabaseEmeraldBright,
                        selectedTextColor = SupabaseEmeraldBright,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SupabaseEmerald.copy(alpha = 0.15f)
                    )
                )

                // Tab 2: Low Stock Alerts
                NavigationBarItem(
                    selected = currentTab == HomeBottomTab.LOW_STOCK,
                    onClick = { currentTab = HomeBottomTab.LOW_STOCK },
                    icon = {
                        BadgedBox(badge = {
                            if (lowStockResources.isNotEmpty()) {
                                Badge(
                                    containerColor = ColorConflict,
                                    contentColor = Color.White
                                ) {
                                    Text("${lowStockResources.size}")
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alerts",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    label = { Text("Alerts", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ColorConflict,
                        selectedTextColor = ColorConflict,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = ColorConflict.copy(alpha = 0.15f)
                    )
                )

                // Tab 3: Sync Mesh
                NavigationBarItem(
                    selected = currentTab == HomeBottomTab.SYNC_MESH,
                    onClick = { currentTab = HomeBottomTab.SYNC_MESH },
                    icon = {
                        BadgedBox(badge = {
                            if (pendingCount > 0) {
                                Badge(
                                    containerColor = ColorPending,
                                    contentColor = ObsidianBackground
                                ) {
                                    Text("$pendingCount")
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    label = { Text("Mesh", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SupabaseEmeraldBright,
                        selectedTextColor = SupabaseEmeraldBright,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SupabaseEmerald.copy(alpha = 0.15f)
                    )
                )

                // Tab 4: Profile / Admin
                NavigationBarItem(
                    selected = currentTab == HomeBottomTab.PROFILE,
                    onClick = { currentTab = HomeBottomTab.PROFILE },
                    icon = {
                        Icon(
                            imageVector = if (currentUser?.isSuperAdmin == true) Icons.Default.Shield else Icons.Default.Person,
                            contentDescription = "Profile",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = { Text(if (currentUser?.isSuperAdmin == true) "Admin" else "Profile", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (currentUser?.isSuperAdmin == true) Color(0xFFFFB74D) else SupabaseEmeraldBright,
                        selectedTextColor = if (currentUser?.isSuperAdmin == true) Color(0xFFFFB74D) else SupabaseEmeraldBright,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = (if (currentUser?.isSuperAdmin == true) Color(0xFFE65100) else SupabaseEmerald).copy(alpha = 0.15f)
                    )
                )
            }
        },
        floatingActionButton = {
            if (currentTab == HomeBottomTab.INVENTORY && currentUser != null) {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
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
            }
        },
        containerColor = ObsidianBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                HomeBottomTab.INVENTORY -> {
                    InventoryTabContent(
                        resources = resources,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        connectivityState = connectivityState,
                        pendingCount = pendingCount,
                        conflictsCount = conflicts.size,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onCategorySelect = { viewModel.setCategory(it) },
                        onSyncClick = { viewModel.triggerManualSync() },
                        onConflictBadgeClick = { showConflictDialog = true },
                        onResourceClick = { id ->
                            viewModel.selectResource(id)
                            onNavigateToDetail(id)
                        },
                        onDispenseQuick = { id, count -> viewModel.dispense(id, count) },
                        onRestockQuick = { id, count -> viewModel.restock(id, count) }
                    )
                }

                HomeBottomTab.LOW_STOCK -> {
                    LowStockAlertsContent(
                        lowStockResources = lowStockResources,
                        onResourceClick = { id ->
                            viewModel.selectResource(id)
                            onNavigateToDetail(id)
                        },
                        onRestockQuick = { id, count -> viewModel.restock(id, count) }
                    )
                }

                HomeBottomTab.SYNC_MESH -> {
                    SyncMeshContent(
                        connectivityState = connectivityState,
                        pendingCount = pendingCount,
                        conflictsCount = conflicts.size,
                        onTriggerSync = { viewModel.triggerManualSync() },
                        onViewConflicts = { showConflictDialog = true }
                    )
                }

                HomeBottomTab.PROFILE -> {
                    ProfileContent(
                        currentUser = currentUser,
                        staffRoster = staffRoster,
                        onSwitchUser = { profile -> viewModel.switchStaffProfile(profile) },
                        onNavigateToSuperAdmin = onNavigateToSuperAdmin,
                        onLogout = {
                            viewModel.logout()
                            onNavigateToLogin()
                        },
                        onExitClinic = onExitClinic
                    )
                }
            }
        }
    }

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

// ==========================================
// TAB 1: INVENTORY CONTENT
// ==========================================

@Composable
fun InventoryTabContent(
    resources: List<ClinicResource>,
    searchQuery: String,
    selectedCategory: ResourceCategory?,
    connectivityState: ConnectivityState,
    pendingCount: Int,
    conflictsCount: Int,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (ResourceCategory?) -> Unit,
    onSyncClick: () -> Unit,
    onConflictBadgeClick: () -> Unit,
    onResourceClick: (String) -> Unit,
    onDispenseQuick: (String, Int) -> Unit,
    onRestockQuick: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Status Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConnectivityBadge(state = connectivityState, onClick = onSyncClick)
                PendingQueueBadge(pendingCount = pendingCount, onClick = onSyncClick)
            }

            if (conflictsCount > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ColorConflict.copy(alpha = 0.15f))
                        .border(1.dp, ColorConflict.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .clickable { onConflictBadgeClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search supplies, batch, shelf location...", color = TextMuted, fontSize = 13.sp) },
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
                label = "All Supplies (${resources.size})",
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

        Spacer(modifier = Modifier.height(10.dp))

        // Items List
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
                            "No supplies match filter"
                        } else {
                            "Clinic inventory empty"
                        },
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Tap + to add new supplies or pull to refresh",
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
                contentPadding = PaddingValues(bottom = 24.dp)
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

// ==========================================
// TAB 2: LOW STOCK ALERTS CONTENT
// ==========================================

@Composable
fun LowStockAlertsContent(
    lowStockResources: List<ClinicResource>,
    onResourceClick: (String) -> Unit,
    onRestockQuick: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (lowStockResources.isNotEmpty()) Color(0xFF2A1515) else DarkSurface
            ),
            border = BorderStroke(
                1.dp,
                if (lowStockResources.isNotEmpty()) ColorConflict.copy(alpha = 0.5f) else DarkSurfaceBorder
            )
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alerts",
                    tint = if (lowStockResources.isNotEmpty()) ColorConflict else SupabaseEmeraldBright,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = if (lowStockResources.isNotEmpty()) {
                            "${lowStockResources.size} SUPPLIES BELOW REORDER THRESHOLD"
                        } else {
                            "ALL CLINIC SUPPLIES HEALTHY"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lowStockResources.isNotEmpty()) ColorConflict else SupabaseEmeraldBright,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (lowStockResources.isNotEmpty()) {
                            "Immediate restock required to prevent clinic operational stockout."
                        } else {
                            "No items are currently below their minimum safety threshold."
                        },
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (lowStockResources.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Zero Stockout Risk",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "All medicines and equipment meet safe inventory thresholds.",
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
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = lowStockResources,
                    key = { it.id }
                ) { resource ->
                    ResourceCard(
                        resource = resource,
                        onClick = { onResourceClick(resource.id) },
                        onDispenseQuick = { _ -> },
                        onRestockQuick = { count -> onRestockQuick(resource.id, count) }
                    )
                }
            }
        }
    }
}

// ==========================================
// TAB 3: SYNC MESH CONTENT
// ==========================================

@Composable
fun SyncMeshContent(
    connectivityState: ConnectivityState,
    pendingCount: Int,
    conflictsCount: Int,
    onTriggerSync: () -> Unit,
    onViewConflicts: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Architecture Overview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "OFFLINE-FIRST SYNCHRONIZATION ENGINE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SupabaseEmeraldBright,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Durable FIFO Queue + Local Wi-Fi/Hotspot Peer NSD Mesh + Cloud Supabase RPC.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MeshMetric(
                        label = "Network Status",
                        value = connectivityState.name,
                        color = when (connectivityState) {
                            ConnectivityState.ONLINE -> SupabaseEmeraldBright
                            ConnectivityState.LOCAL_HOTSPOT -> ColorPending
                            else -> ColorConflict
                        }
                    )
                    MeshMetric(
                        label = "Pending Queue",
                        value = "$pendingCount ops",
                        color = if (pendingCount > 0) ColorPending else SupabaseEmeraldBright
                    )
                    MeshMetric(
                        label = "Conflicts Log",
                        value = "$conflictsCount entries",
                        color = if (conflictsCount > 0) ColorConflict else SupabaseEmeraldBright
                    )
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onTriggerSync,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SupabaseEmerald,
                    contentColor = ObsidianBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Sync Now",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Drain FIFO Queue", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (conflictsCount > 0) {
                Button(
                    onClick = onViewConflicts,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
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
                    Text("View Log ($conflictsCount)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Local Hotspot P2P Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "P2P",
                    tint = SupabaseEmeraldBright,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = "Wi-Fi Hotspot Peer-to-Peer Protocol",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Even if main power or internet is down, devices on local hotspot exchange mutations over NSD mDNS port 44857.",
                        fontSize = 11.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// TAB 4: PROFILE & ROLE CONTENT
// ==========================================

@Composable
fun ProfileContent(
    currentUser: UserProfile?,
    staffRoster: List<UserProfile>,
    onSwitchUser: (UserProfile) -> Unit,
    onNavigateToSuperAdmin: () -> Unit,
    onLogout: () -> Unit,
    onExitClinic: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Current Staff Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (currentUser?.isSuperAdmin == true) Color(0xFFE65100).copy(alpha = 0.25f)
                                else SupabaseEmerald.copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (currentUser?.isSuperAdmin == true) Icons.Default.Shield else Icons.Default.Person,
                            contentDescription = "User",
                            tint = if (currentUser?.isSuperAdmin == true) Color(0xFFFFB74D) else SupabaseEmeraldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = currentUser?.fullName ?: "Staff Member",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = currentUser?.email ?: "offline@myclinic.org",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ROLE: ${currentUser?.role?.title ?: "Clinic Staff"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SupabaseEmeraldBright
                    )
                }
            }
        }

        // If Super Admin, show Command Center Access Button
        if (currentUser?.isSuperAdmin == true) {
            Button(
                onClick = onNavigateToSuperAdmin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE65100),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Super Admin",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Launch Super Admin Command Center",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Quick Staff Switcher (Offline Clinic Triage)
        Text(
            text = "FIELD TRIAGE STAFF SWITCHER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SupabaseEmeraldBright,
            letterSpacing = 1.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                staffRoster.forEach { staff ->
                    val isSelected = staff.id == currentUser?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) DarkSurfaceVariant else Color.Transparent)
                            .clickable { onSwitchUser(staff) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = staff.fullName,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) SupabaseEmeraldBright else TextPrimary
                            )
                            Text(
                                text = staff.role.title,
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }

                        if (isSelected) {
                            Text(
                                text = "ACTIVE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SupabaseEmeraldBright
                            )
                        }
                    }
                }
            }
        }

        // Sign Out Button
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkSurfaceVariant,
                contentColor = Color(0xFFFF8A80)
            ),
            border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.4f))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Sign Out",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Sign Out of Account", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        // Exit / Switch Clinic Tenant Button
        OutlinedButton(
            onClick = onExitClinic,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
            border = BorderStroke(1.dp, CyberCyan)
        ) {
            Icon(
                imageVector = Icons.Default.Business,
                contentDescription = "Switch Clinic",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Exit & Switch Clinic Tenant", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))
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
private fun MeshMetric(label: String, value: String, color: Color) {
    Column {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ==========================================
// COMPOSE PREVIEWS
// ==========================================

@Preview(name = "Home Screen Modern Preview", showBackground = true, backgroundColor = 0xFF090A0F)
@Composable
fun HomeScreenPreview() {
    MyclinicTheme {
        InventoryTabContent(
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
            onSearchQueryChange = {},
            onCategorySelect = {},
            onSyncClick = {},
            onConflictBadgeClick = {},
            onResourceClick = {},
            onDispenseQuick = { _, _ -> },
            onRestockQuick = { _, _ -> }
        )
    }
}
