# CBEBirr Plus — Native Kotlin & Jetpack Compose Android App

This repository is a **completely standalone** native Android project written in **Kotlin + Jetpack Compose (Material 3)**. It is ready to be pushed to GitHub to automatically build and publish a Release APK (`CBEBirrPlus-Kotlin.apk`) via GitHub Actions.

> **Security:** Zero secret API keys, Firebase service account keys, Telegram tokens, or database credentials live inside this APK. All sensitive keys stay exclusively on your backend server (`/api/*`). This app only needs your server's public HTTPS URL (`API_BASE_URL`).

---

## What's Inside

- `app/src/main/java/com/cbe/cbebirrtransfer/kotlin/`
  - `CbeBirrApp.kt` & `MainActivity.kt` — Edge-to-edge Compose host, permissions, USSD dialing, Navigation
  - `data/` — `Models.kt`, `BankConfigs.kt` (30 banks + 12 wallets), `I18n.kt` (EN/አማ), `LocalStore.kt`, `ApiClient.kt`
  - `nativebridge/` — `UssdAccessibilityService.kt`, `CallBridgeHelper.kt`, `SelfApkUpdater.kt`, `SelfApkInstallReceiver.kt`, `DialerStateProvider.kt`, `DialerSyncReceiver.kt`
  - `util/` — `Formatters.kt`, `QrCodeGenerator.kt` (ZXing), `ReceiptPdfExporter.kt` (native PDF + share)
  - `ui/` — Theme, Navigation routes, `AppViewModel.kt`, shared components, and all screens (Splash, Phone Login, PIN, Home, Transfer Flow, Receipts, Pay, CBEBeje, Mini Apps, Others/Settings, Messages)
- `.github/workflows/build-apk.yml` — Automated GitHub Actions Release APK builder

---

## እንዴት ወደ አዲስ GitHub Repo Push አድርገው Release APK እንደሚያወርዱ

1. **አዲስ GitHub Repository ይፍጠሩ** (ለምሳሌ `cbebirr-kotlin`)።
2. ይህንን ፕሮጀክት ወደ አዲሱ repo push ያድርጉ (ከ AI Studio GitHub push ወይም ከ terminal):
   ```bash
   git init
   git add .
   git commit -m "Initial native Kotlin CBEBirr Plus app"
   git branch -M main
   git remote add origin https://github.com/<USERNAME>/<NEW_REPO>.git
   git push -u origin main
   ```
3. በ GitHub repo ውስጥ **Settings → Secrets and variables → Actions** ላይ የሚከተሉትን ያስገቡ (አማራጭ ግን የሚመከር):
   - **Variable / Secret:** `API_BASE_URL` = የሰርቨርዎ HTTPS አድራሻ (ለምሳሌ `https://your-site.netlify.app`)
   - **Optional Release Signing Secrets** (ተመሳሳይ keystore በየጊዜው update እንዲቀበል):
     - `KEYSTORE_BASE64`
     - `KEYSTORE_PASSWORD`
     - `KEY_ALIAS`
     - `KEY_PASSWORD`
   *(የ keystore secrets ካልተጨመሩ Workflow ራሱ fallback keystore ፈጥሮ signed Release APK ይሠራል፤ ነገር ግን ለወደፊት OTA update የራስዎን keystore ማስቀመጥ ይመከራል።)*
4. **Actions** tab ውስጥ build እንደተጠናቀቀ **Releases** (ወይም **Artifacts**) ውስጥ **`CBEBirrPlus-Kotlin.apk`** ያወርዳሉ።

---

## Notes

- **Default PIN:** `1234` (can be changed inside **Others → Change PIN**).
- **Server URL:** Can also be changed at runtime inside **Others → Server API URL & Sync**.
- **Accessibility:** Enable under **Others → Accessibility Setup** if you want automatic USSD recipient name detection.
- **Note on Compilation:** This project is compiled by GitHub Actions (JDK 17 + Android SDK 34 + Gradle 8.7). If your first workflow run reports any Kotlin/Gradle issue, paste the error log to fix it immediately.
