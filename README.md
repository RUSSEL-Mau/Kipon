# Kipon — AI-Powered Native Android Daily Budget & Allowance App

**ITMSD 1 Final Project (AY 2026–2027 · DOrSU FaCET)**

Kipon is a native Android application built with **Kotlin + Jetpack Compose (Material 3)** (`minSdk 26`, `compileSdk 35`) that helps students protect fixed bills and savings first, track their real-time **Safe-to-Spend Today** budget through a precision 60-tick radial `Canvas` dial, split group expenses cleanly, and leverage **Google Gemini AI** across all three approved integration tracks.

---

## Key Features & Guideline Alignment

### 1. Multi-Screen Touch-First Mobile UI/UX
- **6 Cohesive Destinations:** `Home`, `Activity Ledger`, `Community Saver Spots`, `Group Splits`, `Settings` (5 bottom navigation tabs), plus `Kipon Assistant` (1-tap from the top bar on every screen) with smooth Back behavior and a `64.dp` Bottom Navigation Bar (`28.dp x 2.dp` seasonal active indicator bar).
- **Exact Kipon Visual Design System:**
  - Bundled offline-safe Google Fonts: **Bricolage Grotesque** (display/headings), **Plus Jakarta Sans** (body/UI), and **JetBrains Mono** (tabular `tnum` monetary counters).
  - **5 Automatic Light & Dark Seasonal Palettes** (`December Festive`, `Spring Bloom`, `Summer Coast`, `Autumn Harvest`, `Winter Clarity`) derived automatically from `LocalDate.now()` + selected city latitude (no manual season override).
  - **`240.dp` Safe-to-Spend Vault `Canvas` Dial** with outer bezel, radial aura face, 60 precision ticks, `5.dp` sweep-gradient progress arc, auto-sizing hero counter, and Privacy Mode balance masking.
  - **Accurate 7-Day Spending Rhythm Bar Graph** with round-step Y-axis scaling, exact daily-cap line placement, and per-day expense breakdown.
  - **Animated Seasonal Hero Artwork & 60fps Particle Backdrop** with draw-phase animation caching and in-app Reduced Motion toggle.
  - **Custom Adaptive Launcher Icon** matching the Kipon sprout-coin brand mark.

### 2. Community Saver Spots, Interactive Maps & Accounts
- **User Accounts & Recovery:** Local Sign Up, Sign In, 3-step Forgot Password (Security Question or 6-digit on-device recovery code), Profile Settings (avatar upload, bio, school/city, change password), and Admin role (`russel.toroctocon@dorsu.edu.ph`) with deal verification and moderation panel.
- **Saver Spots & Comments:** Signed-in users can post cheap local spots with required place photos (Camera/Gallery), 3-way location pinning (Live GPS, place search / Google Maps link, or tap-to-pin mini-map), helpful upvotes, and community comments.
- **Full-Screen Interactive Map:** CartoDB Street + Esri Satellite layers, real OSRM road routing, clickable price pins, live GPS origin updates, Offline Radar fallback, and 1-tap Google Maps directions.

### 3. Applied Google AI (Gemini API) Integration
- **Track A — Conversational AI (Kipon Assistant):** Domain-grounded allowance coach + RAG knowledge base injected with the active user's live Safe-to-Spend metrics, burn rate, top category, and unpaid splits. Supports multilingual replies (English, Tagalog, Bisaya/Cebuano) and starter quick-prompt chips.
- **Track B — Computer Vision (Receipt & Meal Scanner):** Camera capture (`FileProvider`) and Android Photo Picker (`PickVisualMedia`) with EXIF rotation correction and `<= 1280px` JPEG 80% compression (`ImageOptimizer.kt`) sent to Gemini Vision (`responseMimeType = "application/json"`) to auto-extract title, amount, category, notes, and budget advice + persistent scan history.
- **Track C — Embedded Process AI (Smart Cycle Brief):** One-tap structured JSON coaching brief rendered directly as native seasonal cards (`Headline`, `Risk Level`, `Today's Tip`, `Savings Opportunity`, `Recommended Actions`).
- **Honest Demo vs. Live Mode:** Clearly labeled `Live Gemini AI Active` vs. `Offline Demo Mode` indicator strip.

### 4. Local Persistence & API Key Security
- **Room SQLite (`kipon_local.db`, v5)**: Persists expenses, one-tap presets, group splits, observer alert logs, AI chat history, receipt scans, Saver Spots, spot comments, and salted SHA-256 user accounts across app restarts.
- **DataStore Preferences (`kipon_prefs`)**: Persists allowance cycle settings, Light/Dark mode, Reduced Motion, Privacy Mode, selected city location, active user session, Demo Mode preference, and optional admin API override.
- **Zero Leaked Secrets**: `local.properties` is excluded via `.gitignore`. Built-in keys injected via `local.properties` are **never displayed or revealable** in the UI; the Gemini AI Setup & Override panel is restricted to Admin (`Settings → App & AI`).

---

## Building the Standalone APK

1. Open `kipon-android` in Android Studio (or run via terminal with JDK 17):
   ```powershell
   .\gradlew.bat assembleDebug
   ```
2. Find the installable APK at:
   `app/build/outputs/apk/debug/app-debug.apk` (packaged for submission as `Toroctocon_Kipon.apk`).
