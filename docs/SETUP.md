# Build, host and verify

## Android

The release supports Android 8.0 and later. Install JDK 21, Android SDK command-line tools and platform tools. Set `ANDROID_HOME` and put the SDK command-line tools and platform tools on your PATH. From the project root on macOS or Linux run the following.

```sh
sdkmanager "platform-tools" "platforms;android-37" "build-tools;36.0.0" "build-tools;37.0.0"
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Use `gradlew.bat` on Windows. The installer for judges is the [signed Android release](https://github.com/Rrollan/solagotchi-seeker/releases/tag/v1.6.0). Use a different device or the separate preview ID for development. Uninstalling or clearing data can destroy a local wallet if you have no verified backup and password.

```sh
./gradlew -PteamPreview=true :app:assembleDebug :app:assembleDebugAndroidTest
```

## API configuration

| Dependency | Default APK | Self-hosting |
| --- | --- | --- |
| Market data | Hosted [price endpoint](https://solagotchi-pip.vercel.app/markets) | The proxy works without a key. For extra quota, configure one supported credential on the server. |
| Solana | Public mainnet RPC | No client API key required |
| External signing | Seeker Connect and Mobile Wallet Adapter | A compatible wallet and a matching app identity |
| Games and widgets | On-device | No extra cloud service |

[Price data by CoinGecko](https://www.coingecko.com/) · [On-chain data provided by GeckoTerminal](https://www.geckoterminal.com/).

1. Deploy [backend](../backend) as a Vercel project with Node functions and no framework preset. Preserve the [rewrites](../backend/vercel.json) for `/markets`, `/tokens/:ids` and `/.well-known/assetlinks.json`.
2. The [environment example](../.env.example) lists server variables only. With both unset the function uses CoinGecko's public market endpoint and GeckoTerminal. To use a paid plan, configure `COINGECKO_PRO_API_KEY` on the server. For a Demo plan use `COINGECKO_DEMO_API_KEY` instead. Check endpoint coverage for your plan. Redeploy after changing environment variables. Never put keys in Kotlin, Gradle, a public file or the APK.
3. Before distributing your own release, set the application ID and certificate fingerprint in [assetlinks.json](../backend/assetlinks.json). Serve it over HTTPS at the exact identity host with content type `application/json`. Also serve `/pip.png`. A self-hosted build can target a different host with `-PmarketProxy=https://your-domain.example`.
4. Release builds use the optional local convention in [app/build.gradle.kts](../app/build.gradle.kts). The PKCS12 file is `~/.android/solagotchi.p12`, alias `solagotchi`, with the password stored separately in a protected `~/.android/solagotchi.pass`. No signing material is included. Without those files the release is unsigned. Set up your own signing config for distribution.

```sh
./gradlew :app:assembleRelease -PmarketProxy=https://your-domain.example
```

## Tests

Node.js 20+ runs the mocked proxy tests with no package installation and no network calls.

```sh
node --test tests/proxy.test.cjs
```

Use a disposable emulator with internet access for Android tests. The market integration test requires a fresh quote, a complete chart and an SKR reserve. Public services can rate-limit these calls.

```sh
./gradlew :app:connectedDebugAndroidTest
```

The [verification report](VERIFICATION.md) lists the targeted tests run for this release. The full suite also includes display, rendering and performance exercises.

For the optional **offline transfer check**, use Python 3.11 in a new virtual environment. The test generates transactions from Kotlin, then validates signatures, fees, rent, balance changes and replay protection in an isolated LiteSVM. The keys in the fixtures are for tests only. Never fund them.

```sh
python3 -m venv /tmp/solagotchi-ledger
. /tmp/solagotchi-ledger/bin/activate
python3 -m pip install solders==0.29.0
bash scripts/verify-local-transfers.sh
```

[Back to Solagotchi](../README.md)
