# Release checks · 1.6.0

Verified December 15, 2026 on a fresh Android 15 ARM64 emulator. These are point-in-time checks. The public APIs can be rate-limited.

| Check | Result |
| --- | --- |
| Release APK | Installed from a clean state. Package `com.solagotchi`, version code 8, minimum API 26, target API 37. Android v2 signature verified. |
| Identity | The deployed Digital Asset Links response matched the package and release certificate. Fake Wallet showed **Verification successful**. |
| External wallet | Authorized a disposable empty account, signed one message through Seeker Connect and MWA, verified the signature and equipped DJ headphones. The accessory persisted across a cold restart. [See the screens](WALLET.md). |
| Market and widget | Opened the demo, checked allocation and 24h impact, pinned the wide wallet widget, fed Pip and returned to the app from the chart. |
| Network | The hosted market endpoint returned all six expected symbols with 168 samples each. The USDC mint endpoint returned reserves. The mainnet health request returned OK. Android also retrieved SKR reserves. |
| Clean build | Debug, instrumentation and release APKs built from the snapshot. All 126 ZIP entries in the rebuilt and published release APKs had identical uncompressed contents. File hashes can differ across builds. |
| Kotlin unit suite | 151 passed, 0 skipped. |
| Android instrumentation | 19 targeted tests passed on the debug build, including market data, wallet recovery, QR, NFC parsing, payments, widget layout and growth. |
| Proxy | 7 offline Node tests passed, including request validation and server-only credential handling. |
| Local transactions | 6 LiteSVM cases passed across two test signers. Each covered SOL, USDC with account creation, and USDC with an existing account. |
| Android lint | 0 errors, 97 warnings, 1 hint. |

### Integrity

Download [the APK and checksum](https://github.com/Rrollan/solagotchi-seeker/releases/tag/v1.6.0) to the same folder. Use Android Build Tools for the signature check.

```sh
shasum -a 256 -c SHA256SUMS
apksigner verify --verbose --print-certs Solagotchi-1.6.0.apk
```

- APK SHA-256 `4ebacdbd3d602ce42e394e5b21148f499d6cad1dd92ce7ccfff1d1e3b1d963f6`
- Release certificate SHA-256 `7696d58abd7f99cb2ee7b690fd483c522f162026dc431d18ed29e6e27a04d3a3`
- [Hosted identity](https://solagotchi-pip.vercel.app/.well-known/assetlinks.json) · [Source](../backend/assetlinks.json)

### Reproduce the device checks

Use a **disposable test emulator** with internet access and without the release APK. Run from the repository root after [Android setup](SETUP.md).

```sh
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
bash scripts/device-smoke.sh
```

The wallet approval flow is a separate manual test using the signed release. The hosted certificate does not match a developer's debug key.

### Boundaries

- The app reads mainnet data. The release check made no mainnet transfer or fiat purchase. Payment execution was tested on LiteSVM. Buy opens a third-party provider.
- The on-device wallet is experimental and has not undergone an independent security audit. Use an empty account. Never import a recovery phrase.
- I tested the external wallet flow with Solana Mobile Fake Wallet. Physical Seeker features, access with individual third-party wallets, camera, NFC hardware and background scheduling still need hardware-specific checks.
- The public RPC and public market endpoints can throttle traffic. The widget uses best-effort Android scheduling. A verification or availability problem should be resolved before approving anything.

[Price data by CoinGecko](https://www.coingecko.com/) · [On-chain data provided by GeckoTerminal](https://www.geckoterminal.com/) · [Back to Solagotchi](../README.md)
