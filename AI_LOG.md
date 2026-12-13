# AI Prompt & Verification Log — Kipon (Native Android)

**Course:** ITMSD 1 Final Project (AY 2026–2027)  
**Student:** Russel Toroctocon (`russel.toroctocon@dorsu.edu.ph`)  
**Application:** Kipon — AI-Powered Daily Allowance & Budget Companion  
**AI Tools Used:** Antigravity & Google AI Studio (Gemini API)

---

## 1. Key Engineering Prompts Used

1. **Design System Translation Prompt:**  
   *"Replicate the exact Kipon visual design system in Kotlin + Jetpack Compose: Bricolage Grotesque, Plus Jakarta Sans, and JetBrains Mono (tabular figures), 24dp glass cards with vertical gradient and top inner highlight, 5-season automatic Light & Dark palettes derived from LocalDate + latitude, and the 240dp 60-tick Canvas Safe-to-Spend radial dial."*
2. **Data & Architecture Prompt:**  
   *"Port the Strategy Pattern budget algorithms (Auto-Balance Daily, Fixed Daily Limit, Save for Weekends) and Observer Pattern spending alerts into Room SQLite + DataStore Preferences so all expenses, splits, presets, chat history, and receipt scans survive app restart."*
3. **Multimodal & Structured Gemini API Prompt:**  
   *"Implement a clean OkHttp Gemini REST client supporting Track A (domain-grounded multilingual budget chat), Track B (EXIF-fixed, <=1280px JPEG receipt/meal scanner returning strict JSON via responseMimeType), and Track C (one-tap Smart Cycle Brief JSON cards), with honest Live vs. Offline Demo Mode badges and zero hardcoded API keys."*

---

## 2. Bugs, Layout Issues & Fixes Documented During Build

1. **Bundled Google Fonts Offline Reliability:**  
   - *Issue:* Relying solely on downloadable fonts fails if a test device lacks Google Play Services font sync or is completely offline during oral defense.  
   - *Fix:* Bundled all 8 static TTF weights (`Bricolage Grotesque` 600/700, `Plus Jakarta Sans` 400/500/600/700, `JetBrains Mono` 500/700) directly into `app/src/main/res/font/`.
2. **EXIF Orientation & Large Camera Payloads:**  
   - *Issue:* Raw phone camera receipts are 4–8 MB and often rotated 90° in EXIF metadata, causing slow mobile uploads or misread text.  
   - *Fix:* Implemented `ImageOptimizer.kt` using `androidx.exifinterface` to normalize orientation, downsample longest edge to `<= 1280px`, and compress to JPEG 80% before Base64 encoding.
3. **API Key Security & Honest Offline Demo Mode:**  
   - *Issue:* Ensuring the APK works immediately offline without leaking any Gemini API key in source control or faking live AI responses.  
   - *Fix:* Excluded `local.properties` in `.gitignore`, added secure on-device DataStore API key entry in `Settings > Account & AI`, and added an explicit `Live Gemini AI Active` / `Offline Demo Mode` status strip across the AI screen.
4. **Kotlin 2.0 Inline Lambda `continue` Compiler Error in `GeminiClient.kt`:**  
   - *Issue:* Gradle `:app:compileDebugKotlin` failed with `The feature "break continue in inline lambdas" is experimental` when using `continue` inside `httpClient.newCall(req).execute().use { ... }` model fallback loop.  
   - *Fix:* Replaced `continue` with `return@use` so the OkHttp response closes cleanly and advances to the next fallback model (`gemini-2.0-flash`).
5. **Real-Device Visual Review — Santa Sleigh Art, Flight Motion & Status Bar Contrast:**  
   - *Issue:* On device testing, the initial December hero banner only rendered a simplified sleigh silhouette without Santa Claus, oscillated backwards with `sin()`, risked text crowding on narrow phones, and left status bar icons dark in Dark Mode.  
   - *Fix:* Created `SeasonalArtCanvas.kt` with full-detail Santa Claus (red suit, rosy cheek, flowing white beard, bouncing hat pom-pom, fluttering scarf), ornate crimson sleigh, gift sack with candy cane, 3 articulated galloping reindeer with Rudolph's glowing nose beam, golden stardust trail, and layered Christmas tree. Replaced `sin()` with continuous left-to-right flight + edge mist fade in a dedicated sky lane, switched banner rows to `FlowRow`, and synced `WindowInsetsControllerCompat` light/dark bar icons.
6. **Live Gemini API Verification — Model Deprecation (`404`) & Header Auth Fix:**  
   - *Issue:* End-to-end live verification against `generativelanguage.googleapis.com` returned HTTP 404 on `gemini-2.5-flash` (retired for new keys), causing the app to fall back to Offline Demo Mode.  
   - *Fix:* Updated `GeminiClient.kt` to use `gemini-3.5-flash-lite` (with `gemini-3.5-flash` and `gemini-flash-latest` fallbacks), sent the key via the official `x-goog-api-key` HTTP header, enforced alternating `user`/`model` conversation history turns, and verified HTTP 200 live responses.
7. **Keyboard Covering AI Chat Composer & Tab-Switch Frame Drops:**  
   - *Issue:* On-device testing revealed the software keyboard covered the AI chat input field, and switching from Home to Activity caused brief jank due to per-frame Compose recompositions on the backdrop and 700ms NavHost fade.  
   - *Fix:* Added `Modifier.imePadding()` with a keyboard-aware bottom navigation bar (`KeyboardAwareBottomNavBar`), moved seasonal animations into the Canvas draw phase with `drawWithCache` + `graphicsLayer()`, switched `ActivityScreen` to lazy `itemsIndexed`, and tuned `NavHost` to a 90ms fade-in with `ExitTransition.None`.
8. **Accurate 7-Day Bar Graph Scaling & WebView Map Tile Blocking (`403`):**  
   - *Issue:* The initial 7-day bar chart used a minimum bar floor that distorted small spend days, and raw OpenStreetMap tile requests inside Android `WebView` could be blocked without a custom `User-Agent`.  
   - *Fix:* Rewrote `SpendingRhythmChart.kt` with `computeNiceCeiling()` round-step scaling and exact daily-cap line placement. Upgraded the Saver Spots interactive map (`InteractiveSpotMapDialog.kt`) to CartoDB Retina + Esri Satellite tiles with a custom app `User-Agent`, real OSRM road routing, live GPS origin updates, and an Offline Radar fallback.
9. **API Key UI Exposure Hardening (Admin-Only Setup):**  
   - *Issue:* Pre-filling the built-in `local.properties` API key into the Settings text field allowed anyone tapping the visibility toggle to read it on screen.  
   - *Fix:* Restricted `GeminiSecurityCard` to the Admin account (`russel.toroctocon@dorsu.edu.ph`) and stopped pre-filling `BuildConfig.GEMINI_API_KEY` into the input box so the built-in key is never visible or copyable in the UI while still passing `Test API` securely in the background.

---

## 3. Device & Build Verification Checklist

- [x] Gradle Debug APK compiled cleanly (`./gradlew assembleDebug`) with zero warnings and zero errors, packaged as `Toroctocon_Kipon.apk`.
- [x] Verified `.gitignore` excludes `local.properties`, `build/`, `.gradle/`, and `*.apk` (zero leaked secrets in repository).
- [x] Verified Live Gemini API (`gemini-3.5-flash-lite`) HTTP 200 OK response and honest Live vs. Offline Demo Mode indicator.
- [x] Verified Room SQLite v5 persistence across Expenses, Presets, Group Splits, Saver Spots, Spot Comments, User Accounts (salted SHA-256 auth + Forgot Password), and Profile Settings.
- [ ] Perform final 5–7 minute walkthrough on physical Android device (Wi-Fi + Airplane Mode fallback) prior to oral defense.
