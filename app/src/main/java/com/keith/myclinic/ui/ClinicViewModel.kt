package com.keith.myclinic.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.keith.myclinic.data.repository.ClinicResourceRepository
import com.keith.myclinic.data.repository.ClinicResourceRepositoryImpl
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConflictEntry
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.ResourceCategory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ClinicViewModel(
    application: Application,
    private val repository: ClinicResourceRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application,
        ClinicResourceRepositoryImpl(application)
    )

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

    val selectedResource: StateFlow<ClinicResource?> = _selectedResourceId.flatMapLatest { id ->
        if (id == null) emptyFlow() else repository.getResourceById(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activityLogs: StateFlow<List<ActivityLog>> = _selectedResourceId.flatMapLatest { id ->
        if (id == null) emptyFlow() else repository.getActivityLogs(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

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
                // Update existing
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
