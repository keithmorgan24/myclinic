package com.keith.myclinic.data.p2p

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.keith.myclinic.models.SyncOperation
import com.keith.myclinic.utils.ReachabilityEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class PeerEndpoint(val host: InetAddress, val port: Int)

/**
 * Local Hotspot & Wi-Fi Peer Sync Manager
 *
 * Implements peer-to-peer data exchange over local Wi-Fi or mobile hotspot when
 * upstream internet is absent.
 * Uses Android Network Service Discovery (mDNS) and a lightweight local TCP socket server.
 */
class HotspotPeerSyncManager(
    context: Context,
    private val reachabilityEngine: ReachabilityEngine,
    private val onPeerOperationReceived: suspend (SyncOperation) -> Unit
) {
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val serviceType = "_myclinic._tcp."
    private val uniqueServiceName = "MyClinic-${UUID.randomUUID().toString().take(6)}"

    private var serverSocket: ServerSocket? = null
    private var localPort: Int = 8988
    private val discoveredPeers = ConcurrentHashMap<String, PeerEndpoint>()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun start() {
        startLocalServer()
        registerNsdService()
        discoverPeers()
    }

    private fun startLocalServer() {
        scope.launch {
            runCatching {
                serverSocket = ServerSocket(0) // Assign available port
                localPort = serverSocket?.localPort ?: 8988

                while (isActive && serverSocket?.isClosed == false) {
                    val clientSocket = serverSocket?.accept() ?: continue
                    handleIncomingConnection(clientSocket)
                }
            }.onFailure {
                Log.w("HotspotSync", "Server socket stopped: ${it.message}")
            }
        }
    }

    private fun handleIncomingConnection(socket: Socket) {
        scope.launch {
            runCatching {
                socket.use { s ->
                    val reader = BufferedReader(InputStreamReader(s.getInputStream()))
                    val line = reader.readLine()
                    if (!line.isNullOrBlank()) {
                        val operation = json.decodeFromString<SyncOperation>(line)
                        onPeerOperationReceived(operation)
                    }
                }
            }.onFailure {
                Log.e("HotspotSync", "Failed reading peer operation: ${it.message}")
            }
        }
    }

    private fun registerNsdService() {
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = uniqueServiceName
            serviceType = this@HotspotPeerSyncManager.serviceType
            port = localPort
        }

        nsdManager.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {
                Log.i("HotspotSync", "NSD Service registered: ${serviceInfo.serviceName} on port $localPort")
            }

            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                Log.e("HotspotSync", "NSD registration failed: error code $errorCode")
            }

            override fun onServiceUnregistered(arg0: NsdServiceInfo) {}
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
        })
    }

    private fun discoverPeers() {
        nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}

            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType.contains(serviceType) && service.serviceName != uniqueServiceName) {
                    resolveService(service)
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                discoveredPeers.remove(service.serviceName)
                reachabilityEngine.setPeerDiscovered(discoveredPeers.isNotEmpty())
            }

            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        })
    }

    private fun resolveService(serviceInfo: NsdServiceInfo) {
        nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}

            override fun onServiceResolved(resolvedInfo: NsdServiceInfo) {
                val host = resolvedInfo.host
                val port = resolvedInfo.port
                if (host != null) {
                    discoveredPeers[resolvedInfo.serviceName] = PeerEndpoint(host, port)
                    reachabilityEngine.setPeerDiscovered(true)
                    Log.i("HotspotSync", "Resolved peer: ${resolvedInfo.serviceName} at $host:$port")
                }
            }
        })
    }

    /**
     * Broadcasts a newly performed clinic mutation across the local Wi-Fi / hotspot
     */
    fun broadcastOperation(operation: SyncOperation) {
        if (discoveredPeers.isEmpty()) return

        val payload = json.encodeToString(operation)
        scope.launch {
            discoveredPeers.values.forEach { peer ->
                runCatching {
                    Socket(peer.host, peer.port).use { socket ->
                        socket.soTimeout = 2500
                        val writer = PrintWriter(socket.getOutputStream(), true)
                        writer.println(payload)
                    }
                }.onFailure {
                    Log.w("HotspotSync", "Could not send to peer at ${peer.host}:${peer.port}")
                }
            }
        }
    }

    fun stop() {
        runCatching { serverSocket?.close() }
        runCatching { nsdManager.stopServiceDiscovery(object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {}
            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }) }
    }
}
