package com.example.hiddifykotlin.model

enum class ConnectionState {
    DISCONNECTED, CONNECTING, CONNECTED, DISCONNECTING
}

data class ProxyProfile(
    val id: String,
    val name: String,
    val protocol: String,
    val server: String,
    val port: Int,
    val latencyMs: Int? = null,
    val configLink: String
)

data class TrafficStats(
    val uploadSpeed: String = "0 B/s",
    val downloadSpeed: String = "0 B/s",
    val totalUpload: String = "0 MB",
    val totalDownload: String = "0 MB"
)
