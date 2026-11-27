# Experimental Wii–DS LAN connectivity

In System settings, enter the Dolphin PC's numeric IPv4 address and enable
**Connect to Dolphin**. Settings are saved and apply at the next game launch.
The companion Dolphin needs the LAN bridge changes from
https://github.com/ATEMVEGETA/Dolphin/pull/1 and the Android device's address
configured in its Wii settings.

**Test connection** listens for Dolphin's bridge HELLO for up to 3.5 seconds.
It checks the source address and exact discovery bytes. Success means that
discovery reached the device, not that a game transfer succeeded. It sends
no synthetic DS reply; gameplay performs the native handshake.

The submodule pins the accompanying Android core in
https://github.com/jetzeto/melonDS-android-lib. Rewind is disabled while the
bridge is enabled, and normal multiplayer rooms should not be used at the same time.

Use a trusted local network and backup saves for testing. No external relay
or router port forwarding is needed. This fork's debug build retains the
experimental `.wiids` app ID suffix, Wii-DS LAN label and build configuration
used for the tested APK. PocketWalker IR is documented separately in
`POCKETWALKER-TESTING.txt`.
