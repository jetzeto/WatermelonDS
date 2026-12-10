# Watermelon DS Connect builds

The active Connect workflow builds `assemblePlayStoreProdDebug` with
`-PwiiDsArm64Only=true`, Java 21, Android API/build tools 36, NDK 28.0.13004108,
and stable Rust. Pushes to Develop and manual Actions runs produce a verified
ARM64 APK plus certificate, package and source-commit reports and SHA-256 sums.
Releases are published separately after review; builds do not publish to Google Play.

Identity: `me.magnum.melondualds.playstore.wiids`, label `Watermelon DS Connect`.
This custom build retains its original debug signing identity. It is not an
upstream production/Google Play signature. The expected certificate SHA-256 is:

`7b7393b72fb15a70c957e5911a0169a4dc057bb26657ec27e2b0c71f7861b78e`

The private key is never committed or attached to a release. Actions receives
the existing key as the encrypted `CONNECT_DEBUG_KEYSTORE` repository secret;
its certificate is checked before and after building. A missing/mismatched key
fails the build instead of silently generating a replacement. Only trusted
repository writers should run workflows with this signing secret.
The output APK is explicitly signed with that key after Gradle completes, so
Gradle's machine-specific debug-keystore defaults cannot change the published
artifact's identity. The signed output must pass the certificate verifier before
it is uploaded.

CORINTHIAN's original key remains at `/home/isaac/.android/debug.keystore` with
a private backup in `/home/isaac/.local/share/watermelonds-signing/`. Preserve
both privately. Do not regenerate the key if you want existing installs to update.
The runner's temporary key is removed at the end of every run.

Inherited upstream nightly and Google Play release workflows have been moved to
`.github/legacy-workflows/` for reference. They use different variants/signing
secrets and must not accidentally publish when a Connect tag is created.

The restored Connect source excludes the superseded Standard LAN/manual-IP room
experiment. Its separate December 3 LAN Test APK remains archived on CORINTHIAN.
Physical-device multiplayer, Wi-Fi Direct, Wii/DS and PocketWalker behavior still
require device testing; a successful build is not a gameplay validation.
