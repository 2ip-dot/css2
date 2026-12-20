package com.example.hiddifykotlin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hiddifykotlin.model.ConnectionState
import com.example.hiddifykotlin.model.ProxyProfile
import com.example.hiddifykotlin.model.TrafficStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel : ViewModel() {

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _profiles = MutableStateFlow(
        listOf(
            ProxyProfile("1", "Auto Select (Fastest)", "VLESS", "auto.node", 443, 42, "vless://auto"),
            ProxyProfile("2", "Germany - Frankfurt", "VLESS", "de.example.com", 443, 68, "vless://de"),
            ProxyProfile("3", "Netherlands - Amsterdam", "Trojan", "nl.example.com", 443, 85, "trojan://nl")
        )
    )
    val profiles: StateFlow<List<ProxyProfile>> = _profiles.asStateFlow()

    private val _selectedProfile = MutableStateFlow<ProxyProfile?>(_profiles.value.firstOrNull())
    val selectedProfile: StateFlow<ProxyProfile?> = _selectedProfile.asStateFlow()

    private val _trafficStats = MutableStateFlow(TrafficStats())
    val trafficStats: StateFlow<TrafficStats> = _trafficStats.asStateFlow()

    private val _logs = MutableStateFlow(listOf("Core initialized"))
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    fun selectProfile(profile: ProxyProfile) {
        _selectedProfile.value = profile
        addLog("Selected: ${profile.name} (${profile.protocol})")
    }

    fun toggleConnection(onStartVpn: () -> Unit, onStopVpn: () -> Unit) {
        when (_connectionState.value) {
            ConnectionState.DISCONNECTED -> {
                _connectionState.value = ConnectionState.CONNECTING
                addLog("Connecting to ${_selectedProfile.value?.name}...")
                viewModelScope.launch {
                    delay(600)
                    onStartVpn()
                    _connectionState.value = ConnectionState.CONNECTED
                    addLog("VPN Tunnel established.")
                }
            }
            ConnectionState.CONNECTED -> {
                _connectionState.value = ConnectionState.DISCONNECTING
                addLog("Disconnecting...")
                viewModelScope.launch {
                    delay(300)
                    onStopVpn()
                    _connectionState.value = ConnectionState.DISCONNECTED
                    addLog("Disconnected.")
                }
            }
            else -> Unit
        }
    }

    fun addSubscriptionFromText(link: String) {
        if (link.isBlank()) return
        val protocol = when {
            link.startsWith("vless://") -> "VLESS"
            link.startsWith("vmess://") -> "VMess"
            link.startsWith("trojan://") -> "Trojan"
            link.startsWith("ss://") -> "Shadowsocks"
            else -> "Subscription"
        }
        val newProfile = ProxyProfile(
            id = System.currentTimeMillis().toString(),
            name = "Imported Node",
            protocol = protocol,
            server = "imported.server",
            port = 443,
            latencyMs = null,
            configLink = link
        )
        _profiles.value = _profiles.value + newProfile
        _selectedProfile.value = newProfile
        addLog("Imported: $protocol")
    }

    fun pingAllProfiles() {
        addLog("Pinging all profiles...")
        viewModelScope.launch {
            delay(500)
            _profiles.value = _profiles.value.map {
                it.copy(latencyMs = (25..180).random())
            }
            addLog("Ping completed.")
        }
    }

    private fun addLog(message: String) {
        _logs.value = (_logs.value + message).takeLast(100)
    }
}
