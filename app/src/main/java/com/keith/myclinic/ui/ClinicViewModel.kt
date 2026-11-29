package com.keith.myclinic.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.keith.myclinic.data.repository.AuthRepository
import com.keith.myclinic.data.repository.ClinicResourceRepository
import com.keith.myclinic.data.repository.ClinicResourceRepositoryImpl
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.Clinic
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConflictEntry
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.UserProfile
import com.keith.myclinic.models.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ClinicViewModel(
    application: Application,
    private val repository: ClinicResourceRepository,
    private val authRepository: AuthRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application,
        ClinicResourceRepositoryImpl(application),
        AuthRepository(application)
    )

    // Auth & Identity State
    val currentUser: StateFlow<UserProfile?> = authRepository.currentUser
    val staffRoster: StateFlow<List<UserProfile>> = authRepository.staffRoster

    private val _clinics = MutableStateFlow<List<Clinic>>(emptyList())
    val clinics: StateFlow<List<Clinic>> = _clinics.asStateFlow()

    private val _activeClinic = MutableStateFlow<Clinic?>(null)
    val activeClinic: StateFlow<Clinic?> = _activeClinic.asStateFlow()

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<ResourceCategory?>(null)
    val actorName = MutableStateFlow("Nurse Mary")

    private val _selectedResourceId = MutableStateFlow<String?>(null)
    val selectedResourceId = _selectedResourceId.asStateFlow()

    val connectivityState: StateFlow<ConnectivityState> = repository.connectivityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectivityState.OFFLINE)

    val pendingCount: StateFlow<Int> = repository.pendingCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val conflicts: StateFlow<List<ConflictEntry>> = repository.conflictsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resources: StateFlow<List<ClinicResource>> = combine(
        repository.resourcesFlow,
        searchQuery,
        selectedCategory
    ) { allResources, query, category ->
        allResources.filter { resource ->
            val matchesQuery = query.isBlank() ||
                    resource.name.contains(query, ignoreCase = true) ||
                    resource.location.contains(query, ignoreCase = true) ||
                    (resource.notes?.contains(query, ignoreCase = true) == true)

            val matchesCategory = category == null || resource.category == category

            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockResources: StateFlow<List<ClinicResource>> = repository.resourcesFlow
        .combine(searchQuery) { all, query ->
            all.filter { it.isLowStock && (query.isBlank() || it.name.contains(query, ignoreCase = true)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedResource: StateFlow<ClinicResource?> = _selectedResourceId.flatMapLatest { id ->
        if (id == null) emptyFlow() else repository.getResourceById(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activityLogs: StateFlow<List<ActivityLog>> = _selectedResourceId.flatMapLatest { id ->
        if (id == null) emptyFlow() else repository.getActivityLogs(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
            loadClinics()
        }

        // Sync actor name with current user
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    actorName.value = user.fullName
                }
            }
        }

        // 30-second automated background refresh loop to prevent clinic stockout
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                if (connectivityState.value == ConnectivityState.ONLINE) {
                    runCatching {
                        repository.synchronizePendingQueue()
                        repository.fetchRemoteInitialData()
                        loadClinics()
                    }
                }
            }
        }
    }

    // --- Clinic Management Actions ---
    fun loadClinics() {
        viewModelScope.launch {
            val list = authRepository.fetchClinics()
            _clinics.value = list
        }
    }

    fun selectClinic(clinic: Clinic) {
        _activeClinic.value = clinic
    }

    fun createClinic(clinic: Clinic, onComplete: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.registerClinic(clinic)
            if (result.isSuccess) {
                _activeClinic.value = clinic
                loadClinics()
            }
            onComplete(result)
        }
    }

    // --- Authentication Actions ---
    fun login(email: String, pass: String, onComplete: (Result<UserProfile>) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.login(email, pass)
            if (result.isSuccess) {
                actorName.value = result.getOrNull()?.fullName ?: "Staff Member"
            }
            onComplete(result)
        }
    }

    fun signUp(email: String, pass: String, fullName: String, role: UserRole, onComplete: (Result<UserProfile>) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.signUp(email, pass, fullName, role)
            if (result.isSuccess) {
                actorName.value = fullName
            }
            onComplete(result)
        }
    }

    fun recoverPassword(email: String, onComplete: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = authRepository.recoverPassword(email)
            onComplete(result)
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun switchStaffProfile(profile: UserProfile) {
        authRepository.switchStaffProfile(profile)
        actorName.value = profile.fullName
    }

    fun updateStaffRole(userId: String, newRole: UserRole) {
        authRepository.updateStaffRole(userId, newRole)
    }

    // --- Resource & Inventory Actions ---
    fun selectResource(id: String?) {
        _selectedResourceId.value = id
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setCategory(category: ResourceCategory?) {
        selectedCategory.value = if (selectedCategory.value == category) null else category
    }

    fun setActor(name: String) {
        actorName.value = name
    }

    fun dispense(resourceId: String, count: Int = 1, notes: String? = null) {
        viewModelScope.launch {
            repository.dispenseStock(resourceId, count, actorName.value, notes)
        }
    }

    fun restock(resourceId: String, count: Int = 10, notes: String? = null) {
        viewModelScope.launch {
            repository.addStock(resourceId, count, actorName.value, notes)
        }
    }

    fun saveResource(
        id: String? = null,
        name: String,
        category: ResourceCategory,
        quantity: Int,
        reorderThreshold: Int,
        location: String,
        notes: String?
    ) {
        viewModelScope.launch {
            if (id == null) {
                val newResource = ClinicResource(
                    id = UUID.randomUUID().toString(),
                    name = name.trim(),
                    category = category,
                    quantity = quantity,
                    reorderThreshold = reorderThreshold,
                    location = location.trim(),
                    notes = notes?.trim()
                )
                repository.createResource(newResource, actorName.value)
            } else {
                val updated = ClinicResource(
                    id = id,
                    name = name.trim(),
                    category = category,
                    quantity = quantity,
                    reorderThreshold = reorderThreshold,
                    location = location.trim(),
                    notes = notes?.trim()
                )
                repository.updateResource(updated, actorName.value)
            }
        }
    }

    fun deleteResource(resourceId: String) {
        viewModelScope.launch {
            repository.deleteResource(resourceId, actorName.value)
            if (_selectedResourceId.value == resourceId) {
                _selectedResourceId.value = null
            }
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            repository.synchronizePendingQueue()
            repository.fetchRemoteInitialData()
        }
    }
}

