package com.keith.myclinic.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.keith.myclinic.data.remote.ApiClient
import com.keith.myclinic.models.ConnectivityState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Reachability Engine
 *
 * Distinguishes between:
 * - ONLINE: Real internet connectivity with confirmed Supabase backend reachability.
 * - LOCAL_HOTSPOT: Connected to local Wi-Fi or mobile hotspot without external internet,
 *                  enabling peer-to-peer clinic data exchange.
 * - UNREACHABLE: Connected to a network interface, but Supabase backend fails to reply
 *                (e.g., rural ISP outage or captive portal).
 * - OFFLINE: Completely disconnected from all networks.
 */
class ReachabilityEngine(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _state = MutableStateFlow(ConnectivityState.OFFLINE)
    val state: StateFlow<ConnectivityState> = _state.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private var isPeerDiscoveredOnLan = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            evaluateReachability()
        }

        override fun onLost(network: Network) {
            evaluateReachability()
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            evaluateReachability()
        }
    }

    init {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()

        runCatching {
            connectivityManager.registerNetworkCallback(request, networkCallback)
        }

        // Initial evaluation + periodic polling every 15s
        evaluateReachability()
        scope.launch {
            while (isActive) {
                delay(15_000)
                evaluateReachability()
            }
        }
    }

    fun setPeerDiscovered(hasPeers: Boolean) {
        isPeerDiscoveredOnLan = hasPeers
        if (_state.value != ConnectivityState.ONLINE) {
            _state.value = if (hasPeers) ConnectivityState.LOCAL_HOTSPOT else ConnectivityState.OFFLINE
        }
    }

    fun evaluateReachability() {
        scope.launch {
            val newState = checkCurrentReachability()
            _state.value = newState
        }
    }

    suspend fun checkCurrentReachability(): ConnectivityState = withContext(Dispatchers.IO) {
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork == null) {
            return@withContext if (isPeerDiscoveredOnLan) ConnectivityState.LOCAL_HOTSPOT else ConnectivityState.OFFLINE
        }

        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        if (capabilities == null) {
            return@withContext ConnectivityState.OFFLINE
        }

        val hasWifiOrHotspot = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        // Perform actual active HTTP ping to Supabase endpoint (3 second fast timeout)
        val canReachBackend = runCatching {
            val response = ApiClient.apiService.pingHealth()
            response.isSuccessful
        }.getOrDefault(false)

        when {
            canReachBackend -> ConnectivityState.ONLINE
            hasWifiOrHotspot && isPeerDiscoveredOnLan -> ConnectivityState.LOCAL_HOTSPOT
            hasWifiOrHotspot -> ConnectivityState.UNREACHABLE
            else -> ConnectivityState.OFFLINE
        }
    }
}
