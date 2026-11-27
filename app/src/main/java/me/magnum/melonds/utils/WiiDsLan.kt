package me.magnum.melonds.utils

import android.os.SystemClock
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketTimeoutException

object WiiDsLan {
    fun isValidAddress(value: String): Boolean {
        val parts = value.trim().split('.')
        if (parts.size != 4) return false
        if (parts.any { it.isEmpty() || it.length > 3 || it.any { c -> c !in '0'..'9' } ||
                    (it.length > 1 && it[0] == '0') || (it.toIntOrNull() ?: 256) > 255 }) return false
        val octets = parts.map { it.toInt() }
        return octets[0] in 1..223 && octets[3] != 255 &&
                (octets[0] != 127 || octets == listOf(127, 0, 0, 1))
    }

    // Listen only: never register a fake DS client or send game/protocol replies.
    fun detectDolphin(peer: String): Boolean {
        require(isValidAddress(peer))
        val address = InetAddress.getByAddress(peer.trim().split('.').map { it.toInt().toByte() }.toByteArray())
        var listener: DatagramSocket? = null
        for (port in 7065..7080) {
            val candidate = DatagramSocket(null)
            try {
                candidate.reuseAddress = false
                candidate.bind(InetSocketAddress(port))
                listener = candidate
                break
            } catch (error: java.net.BindException) { candidate.close() }
            catch (error: Exception) { candidate.close(); throw error }
        }
        checkNotNull(listener) { "No free Wii–DS listener port" }
        listener.use { socket ->
            socket.soTimeout = 250
            val end = SystemClock.elapsedRealtime() + 3500
            val expected = "WIIDSBRIDGE/1 DOLPHIN HELLO".toByteArray(Charsets.US_ASCII)
            val buffer = ByteArray(4096)
            while (SystemClock.elapsedRealtime() < end && !Thread.currentThread().isInterrupted) {
                val packet = DatagramPacket(buffer, buffer.size)
                try { socket.receive(packet) } catch (_: SocketTimeoutException) { continue }
                if (packet.address == address && packet.length == expected.size &&
                    expected.indices.all { buffer[it] == expected[it] }) return true
            }
        }
        return false
    }
}
