package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkStatus {
    ONLINE,
    SLOW,
    OFFLINE
}

class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _status = MutableStateFlow(evaluateCurrentStatus())
    val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refresh()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _status.value = evaluateCapabilities(networkCapabilities)
        }

        override fun onLost(network: Network) {
            refresh()
        }

        override fun onUnavailable() {
            _status.value = NetworkStatus.OFFLINE
        }
    }

    init {
        runCatching {
            connectivityManager.registerDefaultNetworkCallback(callback)
        }
    }

    fun refresh(): NetworkStatus {
        val current = evaluateCurrentStatus()
        _status.value = current
        return current
    }

    private fun evaluateCurrentStatus(): NetworkStatus {
        val active = connectivityManager.activeNetwork ?: return NetworkStatus.OFFLINE
        val caps = connectivityManager.getNetworkCapabilities(active) ?: return NetworkStatus.OFFLINE
        return evaluateCapabilities(caps)
    }

    private fun evaluateCapabilities(caps: NetworkCapabilities): NetworkStatus {
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (!hasInternet || !validated) {
            return NetworkStatus.OFFLINE
        }
        val downstreamKbps = caps.linkDownstreamBandwidthKbps
        if (downstreamKbps in 1..349) {
            return NetworkStatus.SLOW
        }
        return NetworkStatus.ONLINE
    }

    fun release() {
        runCatching {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }
}
