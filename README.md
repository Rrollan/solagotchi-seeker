<div align="center">

# Solagotchi

**Which token moved your wallet today?**

Pip is a pocket gecko for Solana. He reacts to your holdings on the Android home screen. Tap through to see what changed and how much each token contributed.

**[Meet Pip on the website](https://rrollan.github.io/solagotchi-site/)** &nbsp; · &nbsp; **[Download the signed APK](https://github.com/Rrollan/solagotchi-seeker/releases/download/v1.6.0/Solagotchi-1.6.0.apk)** &nbsp; · &nbsp; **[Try the wallet flow](docs/WALLET.md)** &nbsp; · &nbsp; **[Test results](docs/VERIFICATION.md)**

Android 8+ &nbsp; · &nbsp; Kotlin & Jetpack Compose &nbsp; · &nbsp; Solana mainnet &nbsp; · &nbsp; v1.6.0

</div>

| Home screen | Meet Pip | 24h impact | Signed reward |
| :---: | :---: | :---: | :---: |
| [![Pinned Android widget with a falling line and Pip under an umbrella](docs/screens/widget.png)](docs/screens/widget.png) | [![Pip in the demo portfolio with the 24-hour wallet chart](docs/screens/home.png)](docs/screens/home.png) | [![JUP moved the wallet more than SOL in this example](docs/screens/impact.png)](docs/screens/impact.png) | [![Empty external account with DJ headphones unlocked after verification](docs/screens/signed.png)](docs/WALLET.md) |

[Price data by CoinGecko](https://www.coingecko.com/) · [On-chain data provided by GeckoTerminal](https://www.geckoterminal.com/). Captured on Android 15. The first three screens use sample holdings and live quotes. The last shows a separate, empty Fake Wallet account.

In this snapshot, SOL is the largest holding. **JUP moved the wallet more**. It contributed −$25.87 of a −$50.27 daily move, compared with −$22.54 from SOL. That is the question Pip helps you answer before you open five different charts.

## Try it on Android

1. **Install** the [release APK](https://github.com/Rrollan/solagotchi-seeker/releases/tag/v1.6.0) on Android 8 or newer. Open Solagotchi with internet access. The demo starts without an account, API key or deposit.
2. **Check the move.** Drag across the chart, then open **Market → 24h impact**. Tap a row to inspect the token. The estimate holds today's quantities fixed. It excludes transfers and does not measure realized profit.
3. **Pin Pip.** Open **Home → ⋯ → Widgets → Wallet → Add widget** and confirm in Android. Tap the illustration to feed Pip once a day. Tap the chart to return to Solagotchi. **Hide amounts** keeps values off the widget.
4. **Connect and sign.** Install a compatible Solana wallet on the same device. From **Home**, tap the wallet selector, choose **Connect wallet** and approve the account. Under **Unlock DJ headphones**, tap **Sign message** and approve that message in your wallet. Tap **Wear DJ headphones** to see Pip put them on. [Follow every screen](docs/WALLET.md).

Use an empty test account. The headphone challenge only requests a message signature. **Send** is separate and can move real funds. On an emulator use the [official Fake Wallet](https://github.com/solana-mobile/mobile-wallet-adapter/releases) for the external flow.

## How CoinGecko API is used

The [proxy](backend/api/market.js) supplies the prices behind Pip's mood, the widget, the wallet chart, alerts and daily replay. The [Android client](app/src/main/java/com/solagotchi/Market.kt) matches quotes to holdings by mint.

| Source | What it powers |
| --- | --- |
| [CoinGecko markets](https://docs.coingecko.com/reference/coins-markets) | USD quotes, daily returns, high/low range and sparklines for SOL, BONK, JUP, SKR, USDC and USDT |
| [GeckoTerminal](https://www.geckoterminal.com/) or CoinGecko Onchain | Mint-specific quotes, pool context and reported reserves for scanned and additional tokens |

A missing quote is shown as missing. A partial portfolio cannot silently become a complete chart. With complete hourly data, replay shows how today's holdings would have moved. [Calculation, coverage and mood rules](docs/GUIDE.md#prices-and-moods).

## How Solana Mobile is used

- [Seeker Connect with Mobile Wallet Adapter](app/src/main/java/com/solagotchi/MainViewModel.kt) authorizes an external wallet and requests a message tied to its address, Pip's name and a fresh nonce. The app checks the Ed25519 signature locally before granting the accessory.
- Mainnet RPC reads native SOL, SPL Token and Token-2022 balances. **Send** and **Receive** support SOL and canonical Solana USDC. Try **Demo → Try a demo transfer** for a practice gesture without a transaction.
- SKR holders can unlock Midnight early. A [Seeker Genesis Token check](app/src/main/java/com/solagotchi/Genesis.kt) plus message verification provides another path to Sakura. Both looks also have XP paths. Physical Seeker validation is still pending.

## Build from source

Use JDK 21 and Android SDK platform 37 with Build Tools 36 and 37. Set `ANDROID_HOME` or `sdk.dir` in `local.properties`. The Gradle wrapper resolves dependencies.

```sh
git clone https://github.com/Rrollan/solagotchi-seeker.git
cd solagotchi-seeker
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Use a separate test device for debug builds. The downloadable APK uses a different certificate. Use the signed release to reproduce the hosted wallet identity check. An independent release requires your own certificate and matching Digital Asset Links.

The default build uses the hosted proxy. **No keys are needed.** [Server configuration](docs/SETUP.md) and [`.env.example`](.env.example) cover self-hosting. Keep credentials on the server.

## Built for Long Tail

I started with the official [Solana Mobile Kotlin Compose minimal template](https://templates.solanamobile.com/) using `npx solana-mobile@latest create`. During the hackathon, after December 1, 2026, I worked on Solagotchi’s portfolio tracking, animated gecko and Android widgets. This release also includes the market data proxy, scanner, alerts, wallet challenge, payments, growth system and games. This is a clean release snapshot for the [Seeker Mobile track](https://superteam.fun/earn/listing/long-tail-seeker-mobile-apps-with-coingecko-data).

[Player guide and privacy](docs/GUIDE.md) · [Wallet walkthrough](docs/WALLET.md) · [Setup and testing](docs/SETUP.md) · [Release verification](docs/VERIFICATION.md) · [Nunito license](docs/Nunito-OFL.txt)
