# Standard LAN multiplayer development build

Branch: feature/standard-lan-20261203
Base: jetzeto/WatermelonDS Develop bb659262299c095131030f32bb519cebda2a91fb
Reference reviewed: remiind/WatermelonDS-LAN Develop 6d1b74228bb6d680d1d27cb85b11418ff6dc05cb
Core preserved: jetzeto/melonDS-android-lib ba9788f53128a1006a0d78c2d0b5c966c9d90fb3

## Compatibility and licensing

Both application repositories carry the same GPLv3 license. The reference's ENet dependency is MIT licensed, compatible with GPLv3. Preserve LICENSE and existing dependency notices when distributing source/binaries.

The reference's older fa67d31d LAN implementation was inspected before implementation. A wholesale cherry-pick conflicts with our newer controller lobby and native session integration. This branch instead independently adds ordinary-network routing and discovery to our existing ENet/HLE multiplayer engine. No reference JNI/ENet sources were copied; the native core and all submodule revisions remain unchanged. Existing custom emulator, controller, renderer, firmware, PocketWalker and bridge code is inherited from the base.

## Using the test build

Install the separately named Watermelon DS Connect LAN Test app on both Android devices. The test package is me.magnum.melondualds.playstore.lanlab; the working app uses a different package. App-private settings/saves are consequently separate; import copies of saves/ROM paths as needed rather than moving the originals.

1. Connect both devices to the same ordinary Wi-Fi network. Either band works; mixed bands work when the router bridges them. Ethernet is also accepted by the routing layer.
2. Multiplayer -> Create -> Standard LAN, then choose the existing game, PictoChat or Download Play mode and create the room.
3. On the other device, open Join. The room should appear automatically while the host is in the lobby.
4. If discovery is filtered, enter the host IPv4 address displayed in its lobby. The default lobby port is 7065; use address:port if the displayed port differs.
5. Join and launch using the existing room controls. To test Wi-Fi Direct, leave the room and select Wi-Fi Direct when creating another room.

The initial Direct permission screen may be skipped for standard LAN. LAN does not create a Wi-Fi Direct group, require 5 GHz support, or request Internet/validated network capabilities. There is no external rendezvous/server or DNS dependency. Devices communicate directly; CORINTHIAN is only the build machine.

Local ports: UDP 7064 (existing ENet gameplay), UDP 7066 (room discovery), TCP 7065 (lobby; an ephemeral fallback is shown if occupied). Guest-network/client isolation or a firewall can block peers; manual IP bypasses discovery filtering, not peer isolation. IPv4 only. Hotspot-host interfaces not advertised through Android ConnectivityManager are not currently supported. Changing networks during a session requires leaving and rejoining.

## Validation and limits

The branch preserves the existing ROM multiplayer, PictoChat and Download Play launch paths and native HLE transport. Game-specific compatibility remains the same underlying engine limitation; a successful APK build is not proof that every game works. Two physical Android devices, RG Rotate hosting, mixed 2.4/5 GHz play, PictoChat, Download Play, and controller navigation require device testing before release.

Focused JVM tests cover manual IPv4 rejection/acceptance and subnet selection including non-octet boundaries. Build/test outcomes are recorded in the artifact validation report.

Reproduce on CORINTHIAN (JDK 21, Android SDK with NDK 28.0.13004108 and CMake 3.22.1, Rust installed):

    ANDROID_HOME=/home/isaac/Android/Sdk ANDROID_SDK_ROOT=/home/isaac/Android/Sdk ./gradlew :app:assemblePlayStoreProdDebug -PwiiDsArm64Only=true --max-workers=4 --console=plain
    ./gradlew :app:testPlayStoreProdReleaseUnitTest -PwiiDsArm64Only=true --tests '*MultiplayerLanAddressTest' --max-workers=4 --console=plain

The test APK targets ARM64. No existing APK/container/service is overwritten or restarted by this build.

Build host note: the system xxd lacks -n, so this build uses a project-local modern Vim xxd in ../tools/bin. Set PATH to include it when reproducing. Four focused tests were executed with Kotlin 2.3.21 and JUnit 4.13.2 in an isolated output directory; see ../logs/isolated-lan-tests.log. The Gradle release unit-test command above is an alternative, not a claim that the full Android test suite passed.
