# Site Blocker — Android APK

A Samsung Android app that blocks a specific website at the **OS level**.  
When a user visits the blocked site in any browser, a full-screen warning appears.  
**The only way to dismiss it is to restart the phone.**

---

## What Makes This Different

Most website popups run inside the browser — the user can press Back or Home to escape.

This APK operates **above the browser**, at the Android OS level:

- Uses Android's **AccessibilityService** to watch browser URL bars in real time
- When the target URL is detected, launches a **full-screen kiosk activity**
- **Back button** — blocked at OS level
- **Home button** — blocked (after one-time ADB setup)
- **Recent apps** — blocked
- **Notification bar** — blocked
- **New tab / address bar** — completely covered and unreachable
- Works across **13+ browsers** installed on the phone

---

## Files in This Repo

| File | What it is |
|---|---|
| `SiteBlocker-app.apk` | Pre-built APK — install this directly on a Samsung phone |
| `HOW-TO-INSTALL.txt` | Plain-English step-by-step installation guide |
| `source/` | Full Android project source code (Kotlin) |

---

## Quick Install (3 Steps)

> Full instructions with screenshots are in `HOW-TO-INSTALL.txt`

**Step 1 — Allow installation from unknown sources**
```
Samsung Phone → Settings → Apps → ⋮ → Special access
→ Install unknown apps → My Files → Allow from this source: ON
```

**Step 2 — Install the APK**
```
Transfer SiteBlocker-app.apk to the phone (WhatsApp / USB / email)
Tap the file → Install → Done
```

**Step 3 — Enable the Accessibility Service**
```
Settings → Accessibility → Installed apps → Site Blocker → ON → Allow
```

Done. The app now runs silently in the background.

---

## Enable Full Lock — Home Button (Recommended)

This one-time ADB command makes the lock completely inescapable:

**Connect the Samsung phone to a computer via USB, then run:**

```bash
adb shell dpm set-device-owner com.siteblocker/.AdminReceiver
```

> If `adb` is not installed: download [Android Platform Tools](https://developer.android.com/tools/releases/platform-tools), unzip it, and run the command from inside that folder.

**To enable USB debugging on the phone first:**
```
Settings → About phone → Software information
→ tap "Build number" 7 times
→ back to Settings → Developer options → USB debugging: ON
```

---

## Browsers That Are Blocked

| Browser | Package |
|---|---|
| Samsung Internet ★ (primary) | com.sec.android.app.sbrowser |
| Samsung Internet Beta | com.sec.android.app.sbrowser.beta |
| Google Chrome | com.android.chrome |
| Chrome Beta / Dev | com.chrome.beta / .dev |
| Mozilla Firefox | org.mozilla.firefox |
| Firefox Beta / Nightly | org.mozilla.firefox_beta / fenix |
| Brave Browser | com.brave.browser |
| Microsoft Edge | com.microsoft.emmx |
| Opera / Opera Mini | com.opera.browser / mini |
| DuckDuckGo Browser | com.duckduckgo.mobile.android |
| Kiwi Browser | com.kiwibrowser.browser |
| Vivaldi | com.vivaldi.browser |
| UC Browser | com.UCMobile.intl |

---

## How to Change the Popup Message

1. Open `source/app/src/main/res/layout/activity_lock.xml`
2. Find this line:
   ```xml
   android:text="This website is not allowed\non this device.\n\nRestart your phone to exit."
   ```
3. Change the text to anything you want (`\n` = new line)
4. Rebuild the APK (see **Build from Source** below)
5. Reinstall on the phone

---

## How to Change the Blocked Website

1. Open `source/app/src/main/java/com/siteblocker/AccessibilityWatcher.kt`
2. Find:
   ```kotlin
   const val TARGET_DOMAIN = "alure.world"
   ```
3. Change `"alure.world"` to any domain you want to block
4. Rebuild the APK

---

## Build from Source

**Requirements:** Android Studio (free) or Java 17 + Android SDK

**Using Android Studio:**
1. Open Android Studio → Open → select the `source/` folder
2. Wait for Gradle sync to finish
3. Build → Build APK(s) → `source/app/build/outputs/apk/debug/app-debug.apk`

**Using command line (Mac/Linux):**
```bash
cd source
export JAVA_HOME=/path/to/java17
export ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew assembleDebug
# APK is at: app/build/outputs/apk/debug/app-debug.apk
```

---

## How to Share With Someone

**Send via WhatsApp:**
1. Attach `SiteBlocker-app.apk` and `HOW-TO-INSTALL.txt` in one message
2. Tell them: *"Download both files, read the instructions first, then install"*

**Send via email:**
1. Attach both files
2. Write in the body: *"Follow the instructions file step by step"*

**Share the GitHub link:**
Anyone can download `SiteBlocker-app.apk` directly from the Releases section.

---

## What Happens After Install

```
User opens any browser on Samsung phone
           ↓
Types or visits: [blocked website]
           ↓
Full-screen warning appears instantly
           ↓
 ┌──────────────────────────────┐
 │           ⛔                 │
 │      Site Blocked            │
 │                              │
 │  This website is not         │
 │  allowed on this device.     │
 │                              │
 │  Restart your phone to exit. │
 └──────────────────────────────┘
           ↓
Back button → nothing
Home button → nothing (with ADB setup)
Swipe up   → nothing (with ADB setup)
           ↓
     Restart phone = only exit
(warning returns on next visit to the site)
```

---

## How to Uninstall

**If you ran the ADB command:**
```bash
adb shell dpm remove-active-admin com.siteblocker/.AdminReceiver
```
Then: Settings → Apps → Site Blocker → Uninstall

**If you did NOT run the ADB command:**
Settings → Apps → Site Blocker → Uninstall

---

## Source Code Structure

```
source/
└── app/src/main/
    ├── java/com/siteblocker/
    │   ├── AccessibilityWatcher.kt   ← URL detection logic
    │   ├── LockActivity.kt           ← Full-screen kiosk lock
    │   ├── AdminReceiver.kt          ← Device Owner / kiosk support
    │   └── MainActivity.kt           ← One-time setup screen
    ├── res/
    │   ├── layout/activity_lock.xml  ← Popup UI (edit message here)
    │   └── xml/accessibility_service.xml
    └── AndroidManifest.xml
```

---

## Troubleshooting

**Popup not appearing:**
- Settings → Accessibility → Site Blocker must be ON
- Open the Site Blocker app — it should show ✅ Active

**Home button still works:**
- Run the ADB command in the **Enable Full Lock** section above

**ADB error "Device already has accounts":**
- Settings → Accounts → remove all Google/Samsung accounts
- Run ADB command again
- Add accounts back after — the lock stays

**App not in Accessibility list:**
- Uninstall and reinstall the APK, then check again
