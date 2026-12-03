package me.magnum.melonds.multiplayer

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface

/** Reuses the existing multiplayer transport on an ordinary Wi-Fi/Ethernet interface.
 * No Internet/validated capability is required, and no frequency is requested.
 * We never bind the whole process (that would interfere with Direct and other apps).
 */
object MultiplayerLanNetwork {
    @Volatile var current: MultiplayerDirectNetwork.Route? = null
        private set
    private var multicast: WifiManager.MulticastLock? = null
    private var wifi: WifiManager.WifiLock? = null
    private var leases = 0

    fun route(context: Context, host: String? = null): MultiplayerDirectNetwork.Route {
        val destination = host?.let {
            InetAddress.getByAddress(requireNotNull(MultiplayerLanAddress.parse(it)) { "Enter a valid LAN IPv4 address" }) as Inet4Address
        }
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val choices = manager.allNetworks.mapNotNull { network ->
            val capabilities = manager.getNetworkCapabilities(network) ?: return@mapNotNull null
            if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return@mapNotNull null
            val properties = manager.getLinkProperties(network) ?: return@mapNotNull null
            val iface = NetworkInterface.getByName(properties.interfaceName ?: return@mapNotNull null) ?: return@mapNotNull null
            val link = properties.linkAddresses.firstOrNull { it.address is Inet4Address } ?: return@mapNotNull null
            val local = link.address as Inet4Address
            Triple(network, link, MultiplayerDirectNetwork.Route(destination ?: local, local, iface.index))
        }
        val selected = choices.firstOrNull { (_, link, _) ->
            destination != null && MultiplayerLanAddress.sameSubnet(link.address.address, destination.address, link.prefixLength)
        } ?: choices.firstOrNull { it.first == manager.activeNetwork } ?: choices.firstOrNull()
        return checkNotNull(selected) { "Connect to a local Wi-Fi or Ethernet network first" }.third
    }

    @Synchronized fun acquire(context: Context) {
        if (leases++ > 0) return
        val manager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return
        try {
            multicast = manager.createMulticastLock("Watermelon-LAN-discovery").apply { setReferenceCounted(false); acquire() }
            @Suppress("DEPRECATION")
            val mode = if (android.os.Build.VERSION.SDK_INT >= 29) WifiManager.WIFI_MODE_FULL_LOW_LATENCY else WifiManager.WIFI_MODE_FULL_HIGH_PERF
            wifi = manager.createWifiLock(mode, "Watermelon-LAN-session").apply { setReferenceCounted(false); acquire() }
        } catch (error: Exception) {
            // Direct-IP remains useful even on vendors that deny multicast locks.
            android.util.Log.w("MultiplayerLAN", "Wi-Fi lock unavailable", error)
        }
    }

    fun begin(context: Context, route: MultiplayerDirectNetwork.Route) { acquire(context); current = route }
    fun end() { if (current != null) { current = null; release() } }
    @Synchronized fun release() {
        if (leases <= 0 || --leases > 0) return
        wifi?.let { if (it.isHeld) it.release() }; wifi = null
        multicast?.let { if (it.isHeld) it.release() }; multicast = null
    }
}
