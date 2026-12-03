package me.magnum.melonds.multiplayer

import org.junit.Assert.*
import org.junit.Test

class MultiplayerLanAddressTest {
    @Test fun selectsSubnetAcrossOctetBoundaries() {
        val local = requireNotNull(MultiplayerLanAddress.parse("192.168.1.27"))
        val same = requireNotNull(MultiplayerLanAddress.parse("192.168.1.202"))
        val adjacent = requireNotNull(MultiplayerLanAddress.parse("192.168.2.10"))
        assertTrue(MultiplayerLanAddress.sameSubnet(local, same, 24))
        assertFalse(MultiplayerLanAddress.sameSubnet(local, adjacent, 24))
        assertTrue(MultiplayerLanAddress.sameSubnet(local, adjacent, 16))
        assertFalse(MultiplayerLanAddress.sameSubnet(local, same, 25))
        assertTrue(MultiplayerLanAddress.sameSubnet(local, local, 32))
        assertFalse(MultiplayerLanAddress.sameSubnet(local, same, 32))
        assertTrue(MultiplayerLanAddress.sameSubnet(local, adjacent, 0))
        assertFalse(MultiplayerLanAddress.sameSubnet(local, same, 33))
        assertFalse(MultiplayerLanAddress.sameSubnet(byteArrayOf(1), same, 24))
    }
    @Test fun acceptsPrivateLanAddressesWithoutDns() {
        assertArrayEquals(byteArrayOf(192.toByte(),168.toByte(),1,27), MultiplayerLanAddress.parse("192.168.1.27"))
        assertNotNull(MultiplayerLanAddress.parse("10.0.0.2"))
        assertNotNull(MultiplayerLanAddress.parse("172.16.0.50"))
        assertNotNull(MultiplayerLanAddress.parse("169.254.12.3"))
    }
    @Test fun rejectsAddressesThatCannotIdentifyAPeer() {
        listOf("", "localhost", "example.com", "::1", "192.168.1", "192.168.1.256", "-1.2.3.4",
            "127.0.0.1", "0.0.0.0", "224.0.0.1", "255.255.255.255", "192.168.1.2:7065", "1.2.3.4.5")
            .forEach { assertNull(it, MultiplayerLanAddress.parse(it)) }
    }
    @Test fun acceptsAddressOctetBoundariesAndSurroundingWhitespace() {
        assertArrayEquals(byteArrayOf(10,0,0,255.toByte()), MultiplayerLanAddress.parse(" 10.0.0.255 "))
        assertNull(MultiplayerLanAddress.parse("192. 168.1.2"))
    }
}
