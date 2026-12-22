# Progy — Installable Website (PWA)

This folder (`web-pwa/`) is a complete, standalone, zero-build-step **installable Progressive Web App (PWA)** version of **Progy** that mirrors the Android app. Visitors can open the website on a phone or PC and install it straight from their browser.

## How to Host & Install (3 Easy Options)

### Option 1: Free Instant Hosting (Recommended — Netlify Drop)
1. Download/export this project ZIP to your computer and extract it.
2. Open [https://app.netlify.com/drop](https://app.netlify.com/drop).
3. Drag and drop the **`web-pwa`** folder onto the page.
4. Netlify immediately gives you a live `https://...` website link!

### Option 2: GitHub Pages
1. Push this repository to GitHub.
2. In your GitHub repository: **Settings → Pages → Build and deployment**.
3. Serve the `web-pwa` folder via GitHub Actions or copy its contents to the `gh-pages` branch root.

### Option 3: Local Computer Preview
Run any static HTTPS/localhost server inside `web-pwa/`:
```bash
cd web-pwa
python3 -m http.server 8080
```
Then open `http://localhost:8080` in Chrome or Edge.

## Direct Android APK Download
This folder already includes the compiled Android installer: **`progy-android.apk`** (28 MB). When hosted, visitors can use the **Download APK** button in the header or open the **⬇ Download App** tab to download `Progy.apk` directly alongside trust badges (100% Free, Secure & Verified, No Hidden Charges, No Subscriptions Required) and the SHA-256 checksum.

## Installing Progy from the Website
- **Android APK:** Tap **Download APK** → open `Progy.apk` → allow install from your browser if prompted → tap **Install**.
- **Android (Chrome PWA):** Open your hosted `https://` link → tap **Install Web App** (or browser menu `⋮` → **Add to Home screen / Install app**).
- **iPhone / iPad (Safari):** Open the link → tap **Share** → **Add to Home Screen**.
- **PC / Mac (Chrome or Edge):** Open the link → click **Install Web App** (or the install icon in the right side of the address bar).

All 3 modes (**Customer**, **Cloud Kitchen**, **Delivery Partner**) share real-time state saved in browser `localStorage` with a **Reset Demo** button in the top bar.
