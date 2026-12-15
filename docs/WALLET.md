# Connect and sign with Pip

[Install Solagotchi 1.6.0](https://github.com/Rrollan/solagotchi-seeker/releases/download/v1.6.0/Solagotchi-1.6.0.apk) on an Android phone or emulator. Use a compatible Android wallet on that same device. For an emulator, install the Fake Wallet APK from [Solana Mobile releases](https://github.com/solana-mobile/mobile-wallet-adapter/releases).

These are captures of the signed release on a fresh Android 15 emulator. The first screen uses the demo portfolio. The remaining steps use an empty, disposable Fake Wallet account. [Price data by CoinGecko](https://www.coingecko.com/).

### 1. Switch from the demo to an external account

| Solagotchi | External wallet |
| :---: | :---: |
| <img src="screens/hub.png" width="270" alt="Wallet picker with Connect wallet selected as the primary action"> | <img src="screens/authorize.png" width="270" alt="Fake Wallet showing the verified Solagotchi domain and authorization request"> |
| Tap the selector on Home, then **Connect wallet**. | Verify Solagotchi and approve the account. Fake Wallet shows **AUTHORIZE DAPP**. |

The app uses `solana:mainnet` and identifies itself as `solagotchi-pip.vercel.app`. Allow time for Android to verify the domain. In Fake Wallet, the regular **AUTHORIZE** button approves the account. The simulation controls test errors.

### 2. Prove ownership with a message

| Solagotchi | External wallet |
| :---: | :---: |
| <img src="screens/settled.png" width="270" alt="Connected account and optional Sign message action"> | <img src="screens/signature.png" width="270" alt="Fake Wallet SIGN MESSAGE(S) with one payload"> |
| Tap **Sign message** under **Unlock DJ headphones**. | Review the request. In Fake Wallet, approve the single message. |

This challenge asks for **one message signature**. It does not need a deposit, transaction signature, transfer or fee. The [verification code](../app/src/main/java/com/solagotchi/MainViewModel.kt) checks the signature against the original bytes and the selected account before saving the reward locally. The headphones are an in-app accessory.

### 3. Wear the reward

| Verified | Equipped |
| :---: | :---: |
| <img src="screens/signed.png" width="270" alt="DJ headphones unlocked on an empty wallet"> | <img src="screens/wear.png" width="270" alt="Pip resting on the beach wearing the violet DJ headphones"> |
| Tap **Wear DJ headphones**. | Pip can rest when the wallet has no priced assets. |

### Common questions

- **Why did another app open?** The external wallet owns the keys. Both prompts are expected. The optional **Create wallet** path is separate.
- **No wallet found?** Install and finish setting up a compatible wallet on the same Android profile. Return to the signed APK and try again.
- **Verification failed?** Cancel. Check the exact domain, internet connectivity and [certificate association](https://solagotchi-pip.vercel.app/.well-known/assetlinks.json). Use the release APK and retry once verification is available. A locally signed build has a different identity.
- **Declined the message?** The account can stay connected. Open the selector and request the optional challenge again.
- **Want the market example back?** Choose **Manage wallets → Return to demo**. For full disconnection, select the external wallet and choose **Account settings → Disconnect**.

[Back to Solagotchi](../README.md)
