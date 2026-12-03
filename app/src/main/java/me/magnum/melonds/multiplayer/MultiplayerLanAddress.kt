package me.magnum.melonds.multiplayer

/** Literal IPv4 only: manual LAN joins never resolve a hostname over the internet. */
object MultiplayerLanAddress {
    internal fun sameSubnet(a: ByteArray, b: ByteArray, prefix: Int): Boolean {
        if (a.size != 4 || b.size != 4 || prefix !in 0..32) return false
        return (0 until prefix).all { bit ->
            val mask = 1 shl (7 - bit % 8)
            (a[bit / 8].toInt() and mask) == (b[bit / 8].toInt() and mask)
        }
    }

    fun parse(value: String): ByteArray? {
        val parts = value.trim().split('.')
        if (parts.size != 4) return null
        val bytes = parts.map { part ->
            if (part.isEmpty() || part.length > 3 || part.any { it !in '0'..'9' }) return null
            part.toIntOrNull()?.takeIf { it in 0..255 }?.toByte() ?: return null
        }.toByteArray()
        val first = bytes[0].toInt() and 255
        if (first == 0 || first == 127 || first >= 224 || bytes.all { it == 0.toByte() }) return null
        return bytes
    }
}
