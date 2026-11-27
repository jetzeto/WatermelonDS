# Wii–DS LAN and PocketWalker IR

These settings are optional and default off. Changes take effect on the next
game launch. The core submodule update is required alongside this frontend.

## Wii–DS

In Settings → System → Wii–DS connectivity, enter the Dolphin PC's numeric
IPv4 address and enable Connect to Dolphin. Dolphin also needs a compatible
LAN-enabled Wii–DS build and this Android device's address configured on its
side: https://github.com/ATEMVEGETA/Dolphin/pull/1.

Test connection listens for the exact Dolphin HELLO and checks its source IP
for up to 3.5 seconds. It sends no synthetic DS response. Success means that
discovery reached the device, not that a game transfer completed.

## PocketWalker

In Settings → System → Pokéwalker / IR, enable Connect to PocketWalker and
leave the TCP listening port at 8081 (or choose another free port). Restart
HeartGold/SoulSilver. In PocketWalker select TCP Client, the Android device's
Wi-Fi IPv4 address, and the same port. Then use the game's Connect to Pokéwalker
menu. Keep the game in the foreground when using a remote PocketWalker peer.

The listener opens at game launch, before the first guest IR poll, and stays
available across cartridge reset/state load. A failed bind is logged. Only one
instance can use a given port. This connects to the PocketWalker emulator,
not directly to physical Pokewalker hardware. A compatible PocketWalker app on
the same phone can use 127.0.0.1, but Android's lifecycle may pause melonDS when
switching applications; the reported working test used a remote peer.

## Behavior and testing

Rewind is disabled while either backend is enabled. Normal multiplayer remains
available with the Wii–DS bridge disabled. Do not use ordinary multiplayer rooms
and Wii–DS simultaneously. Loading a savestate disconnects the IR peer; prefer
normal game saves while testing. Use a trusted LAN and backup saves.

The feature source was built as an ARM64 experimental APK and passed signing
and alignment checks. The tester reported the Wii–DS and PocketWalker TCP-fix
builds working. A real-socket harness reproduced the missing early TCP listener
before the fix and passes afterward, alongside reset/reconnect and byte exchange
checks. Agent-run checks did not perform physical-phone or retail-game transfers.
The upstream frontend identity/build configuration is retained in this PR;
experimental APK branding, ARM64-only flags and machine-specific build tweaks
are excluded.

Credits: melonDS and WatermelonDS contributors; ATEMVEGETA/melonDS Wii–DS bridge;
ATEMVEGETA/melonDS-Connectivity, Ceravia/melonDS-IR and DaveuRrr/melonDS IR work.
