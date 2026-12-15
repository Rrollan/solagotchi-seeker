# Living with Pip

[Install and start](../README.md) · [External wallet walkthrough](WALLET.md) · [Build notes](SETUP.md)

## Check your portfolio

Tap **Market → 24h impact**. Compare the USD contribution of each token, then tap one to see its chart. The biggest percentage drop and the biggest dollar loss can come from different holdings.

- **Price alert** tracks one held token at a time. Choose a rise or fall of 2%, 5% or 10% over a rolling day. An existing crossing can trigger immediately. Tap the Android notification for the saved quote, chart when available and dollar impact. The button below opens the current asset. The demo uses live prices with sample quantities.
- **Breakdown** can separate market moves from changes in holdings between two complete, dated wallet checks up to a day apart. Solagotchi applies price changes to earlier quantities, then values the difference in quantities at the latest prices. That second figure can include transfers, fees and swaps. The app skips the comparison if a position disappears without a current quote. It is a local comparison, not an accounting history.
- **Market data** comes from CoinGecko and GeckoTerminal. Alerts use available fresh quotes. The Android background job requests checks roughly every 30 minutes. Connectivity, Doze and Android limits can delay or skip crossings.

## Prices and moods

[Price data by CoinGecko](https://www.coingecko.com/) · [On-chain data provided by GeckoTerminal](https://www.geckoterminal.com/)

The Android client uses the [deployed proxy](https://solagotchi-pip.vercel.app/markets). The source is in [backend/api/market.js](../backend/api/market.js). Only the server reads optional API keys.

| Request | Role |
| --- | --- |
| `/markets` → `/coins/markets` in USD, with sparklines | Prices, daily changes, high/low ranges and hourly samples for SOL, BONK, JUP, SKR, USDC and USDT |
| `/tokens/<mints>` → `/networks/solana/tokens/multi/{addresses}?include=top_pools` | GeckoTerminal public API or CoinGecko Onchain with credentials. Supplies mint-specific prices, total reported reserve and 24h change when the mint is the leading pool's base token. |

If the pool service is rate-limited, scanning a known mint can fall back to a CoinGecko market quote less than two minutes old. This result is labeled Market and contains no pool reserve. A pool-only mint may be unavailable.

For the **current** quantity of each token with usable 24h data, the app estimates its prior value by dividing today's value by one plus its fractional return. It compares the two totals and reports the biggest absolute dollar contribution. Missing history is excluded and partial coverage is disclosed. Replay uses the last 24 hourly samples plus the latest quote, only for complete series. It compares each point to the first. Sampling times may lag. Neither calculation reconstructs transfers, cost basis or realized P&L.

A newly seen mint gets the magnifier. With no available quotes Pip rests. A storm takes priority when at least 45% of priced wallet value meets any of these conditions — absolute daily move ≥8%, high/low range ≥12% or reported reserves below USD 100,000. Otherwise a rise of at least 1% brings sun, a drop of at least 1% brings a blanket, and smaller moves bring calm. These are game rules. Unknown metrics do not establish safety. See [World.kt](../app/src/main/java/com/solagotchi/World.kt).

## Things to try

1. Install the APK. The guest portfolio uses sample amounts of SOL, BONK, JUP, SKR and USDC. Look for **Demo · Connect wallet**. Drag along the chart or tap the amount to see how each holding contributed to the change.
2. **Market → Allocation** shows the priced holdings by value. Tap a row or ring segment for a unit price chart. Switch to **24h impact** to sort assets by the size of the price effect. **Prices** opens a single token without changing the source on Home.
3. To use your own balances, choose **Connect** in Market and authorize a compatible Solana wallet. Message signing for the DJ accessory is optional.
4. In **Closet**, rotate Pip and try a look. **Surprise me** previews unlocked combinations. A preview only becomes permanent when confirmed.
5. Open **⋯ → Widgets**. Select Pip for the wordless square or Wallet for a wide quote. Swipe through the scenes and select **Add widget**. Android chooses the current illustration automatically. Tap Pip to feed him once a day. Tap the quote to open the app. Hidden mode suppresses market artwork, balances and prices.
6. Open **⋯ → Scan QR** and scan a Solana token mint, select a photo or use NFC. To check SKR, paste this mint into the scanner.

   `SKRbvo6Gf7GondiT3BbTfuRDPqLWei4j2Qy2NPGZhW3`

7. **Quests** shows unfinished tasks first. Complete any three to unlock the daily drop, then tap **Open**. Each of the six collectible prints has its own illustration. Reopening a card preserves your collection and XP. **Album** contains the growth timeline and collectible cards.
8. **Home → Play** and **Quests → Play a game** both open Games. Pick **Star Catch**. Swipe, tap, hold an arrow or tilt to follow the stars. Each of 24 objects represents one hour. When a full recent portfolio series is available, the direction of each move affects the flight and each six-hour block’s largest move yields a crystal. Hidden or incomplete data switches to straight drops and four randomly placed crystals. Three clean catches charge a magnet that can pull in one near miss. A normal star scores 1, a crystal scores 3, and a perfect round scores 32. Finish the 20-second round with at least 3 points for the daily 25 XP.
9. In **Cove Rush**, swipe left or right to dodge crates. Swipe up or tap to jump over coolers and swipe down to slide under gates. Clear five obstacle rows in a row or collect a magnet to attract coins across all lanes for six seconds. A shield absorbs one hit. Your run ends when you lose all three hearts. Finish with at least 10 coins to complete the same daily quest as Star Catch. The games keep separate records and share one daily 25 XP reward. Coins have no cash value.

### Watch Pip grow

Tap Pip’s portrait on Home and choose **Watch Pip grow**. The same viewer is available in **Quests → Album**. Pause, swipe left or right, or select a milestone. Future ages are previews only. Your current stage and the XP you have earned stay in place. With Android animations disabled, **Growth stages** opens on your current stage and changes immediately when tapped.

| Stage | Lifetime XP | Look and movement |
|---|---:|---|
| Hatchling | 0 | Big eyes, short tail, a wobbly step and the tiny Solana pin |
| Seeker | 25 | First scarf, alert head turns and a raised foot |
| Scout | 100 | The familiar wink, confident stance and full striped tail |
| Guardian | 300 | Longer stride, gold tail band and a hand over the medallion |

Feeding and petting earn 15 and 10 XP once per day. Play, read the portfolio and inspect a token for another 25, 20 and 30 XP. Daily quests reset. Lifetime XP carries over. The market affects mood independently of growth.

**Preview moods** in Settings is an animation sandbox. It never changes quotes. The demo uses real quotes and sample amounts.

## Create and restore an experimental wallet

**Create wallet** generates a separate Solana address on this device. Set a strong unique password and save the encrypted `.pipwallet` file with Android's document picker. Keep the file somewhere accessible if you lose the phone, separate from the password. Solagotchi reads it back and checks the password before adding the account. **Restore wallet** needs both. The file is specific to Solagotchi. Never type a Phantom recovery phrase here. There is no password reset or server recovery. The local wallet is experimental and has not had an independent security audit. Use only an empty trial account for evaluation.

- **Manage wallets** switches between saved accounts, the connected wallet and the demo. **Return to demo** keeps the external connection. To revoke it, select the external wallet and choose **Account settings → Disconnect**.
- **Account settings** lets you rename the address, copy it or save another encrypted backup. Removing an account from this phone leaves your backup file and the on-chain account intact. A password and explicit acknowledgement are required.
- Approve each local signing request with your password. On supported Android 11+ devices with a secure screen lock you can opt into Android Keystore device authentication for each signature. Anyone able to unlock the phone could then sign. The password and backup are still needed for recovery.
- **Assets** lists priced balances and holdings missing a USD price separately. The SOL portfolio value can include wrapped SOL. Send shortcuts use native SOL or the associated USDC account and round down. Fees and any account setup costs are checked again before signing.
- **Buy** shows an indicative USD estimate using recent CoinGecko prices, then copies the public address and opens MoonPay in a browser. Enter the amount there and explicitly select the correct asset on **Solana**. Check the full address and the provider's final quote and fees. If Solana, the asset or your region isn't supported, stop. Availability and identity checks are determined by the provider. Opening the site is not a payment.

## Payments

**Practice without a wallet.** Tap **Demo · Connect wallet → Try a demo transfer**. Pull the white button up and let go after the label changes. Let go early or return your finger to the bottom to cancel. This practice screen does not request a signature or send a transaction.

The signed APK uses **Solana mainnet**. Approval in a real wallet can move real funds. The segment marked **Solana Local test** shows an isolated local ledger, a disposable Fake Wallet and simulated balances. The signing flow uses the same Android wallet adapter. No production funds were used. These payments have not had an independent financial security review.

- **My wallet → Receive** creates a [Solana Pay transfer request](https://solana.com/developers/docs/tools/solana-pay/quickstart/transfer-requests). Choose SOL or native USDC. Include an amount and keep the sheet open to check a reference. Check payment verifies a matching transfer instruction and the net credit among the last five signatures for that reference. Editing the amount or reopening the sheet starts a new request. A plain address copy has no reference. Confirm unexpected or missing payments independently in the wallet.
- **My wallet → Send** accepts a Solana wallet address or a supported payment QR / link. Transfers support native SOL and canonical USDC associated token accounts. QR codes for other mints, transaction URLs, memo requests and multiple references are outside this scope. Tap **Review transfer** to see the full recipient, network fee, any USDC account setup rent and the remaining balance. Tap **After sending** for the estimated portfolio change. **Swipe up to sign** opens a separate wallet prompt. Releasing the slider never signs by itself. A check mark requires confirmation from Solana. Review expires after 40 seconds and requires a fresh check. A CoinGecko estimate appears when the current holdings match recent, complete prices and amounts are visible. Actual portfolio value can move as quotes change.
- The app checks balances over RPC, simulates the transaction and requests a separate signature over the reviewed bytes from the active local or connected wallet. It checks the signature and account, then submits with preflight. No automatic resubmission from the app. **Activity** shows the latest outgoing receipt and up to eight recent wallet-address signatures. Token-account activity can be different. Check the explorer and wallet before retrying any ambiguous result.
- **Saved recipients** are local to each sending account. Explicitly save up to ten recipients from confirmed outgoing receipts. Select or remove one in Send. A similar-looking new address requires a separate acknowledgment. Always verify the full address in the wallet.
- **Settings → Pip alerts** enables mood notifications and an optional 2%, 5% or 10% portfolio drop threshold. The calculation uses the 24h price effect at current holdings. Cached and incomplete quotes are skipped. The alert rearms after a recovery of half a percentage point. Background checks are best effort.

## Privacy and scope

Connected accounts keep their keys in the external wallet. For a local account, the device stores a password-encrypted Ed25519 seed in the app's no-backup directory. The versioned file uses scrypt and AES-256-GCM. Optional device unlock adds a separate encrypted copy protected by Android Keystore. Solagotchi stores local progress, cached market data, watch settings and wallet authorization on the device. The selected address, account queries and submitted transactions go to Solana RPC. A local receipt retains the last public signature, block limit and status per account across disconnects. The app does not persist plaintext private keys or signed transaction bytes. The price proxy receives public token mints, never the signing payload. Public network services may log requests. QR decoding is local. Solagotchi does not store or send coordinates. Disconnect resets wallet tracking and the verified bond. Locally saved recipients survive disconnect and can be removed from Send. Changing the tracked account clears its alert snapshot and token watch. Hiding amounts suppresses detailed notification text. Clearing app data or uninstalling also removes local wallets. First verify a separate backup and password.

Pricing is best effort. Non-native mints are requested in batches of up to 25. When a price is unavailable the app labels the subtotal and does not plot it as a complete portfolio. Unsupported assets may be omitted. Public RPC and market limits, connectivity and stale caches can affect results. Risk indicators are descriptive only.

[Back to Solagotchi](../README.md)
