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

This frontend requires the accompanying Android core bridge change. The
submodule commit in this branch references that companion change; both need
to land together. Rewind is disabled while the bridge is enabled, and normal
multiplayer rooms should not be used at the same time.

Use a trusted local network and backup saves for testing. No external relay
or router port forwarding is needed. The original app ID, branding and build
configuration are retained; local experimental APK build customizations are
not part of this change.
