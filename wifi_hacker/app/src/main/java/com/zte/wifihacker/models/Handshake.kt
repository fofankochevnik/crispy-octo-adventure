package com.zte.wifihacker.models

import java.io.Serializable

/**
 * Захваченное рукопожатие (4-way handshake).
 */
data class Handshake(
    val bssid: String,
    val ssid: String,
    val timestamp: Long,
    val packets: List<Pair<Int, Int>>, // (client_seq, server_seq)
    val isComplete: Boolean
) : Serializable
