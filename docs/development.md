# Build and test Still

Run commands from the repository root. The Android build copies the shared interface, rules and Instagram page observer from `extension/`. The extension works without a build step.

## Chrome

Open `chrome://extensions`, enable **Developer mode**, choose **Load unpacked**, and select `extension/`. After editing the source, reload the extension and refresh existing Instagram tabs.

### Automated checks

Use Node.js 20 or newer. The rules test runs without dependencies. For browser tests, install the locked Playwright Core package and use Chrome for Testing or a Chrome build that supports loading unpacked extensions from the command line.

```sh
node tests/core.cjs
npm ci --ignore-scripts
npm run test:chrome
```

The browser test defaults to the usual Windows Chrome location. To select a different executable in PowerShell, set `$env:CHROME_PATH` to its absolute path before running the test. The script creates a temporary browser profile, serves simulated Instagram pages through request interception and uses a silent canvas video stream. Screenshots go to `artifacts/`. No account is required.

## Android

Use Windows, PowerShell 7, JDK 17, Android SDK Platform 34 and Android Build Tools 34.0.0. Adjust both paths if your tools are installed elsewhere.

```powershell
.\scripts\build.ps1 -Sdk "$env:USERPROFILE\AppData\Local\Android\Sdk" -Jdk "C:\Program Files\Android\Android Studio\jbr"
```

The script compiles resources with AAPT2, compiles Java, converts it to DEX, aligns the APK and verifies the resulting signature. Look for `dist/Still.apk`.

The first build generates `scripts/still.p12` and `scripts/still-key.txt`. Keep both private and backed up. These files are ignored by Git. The release key is excluded from this repository. Android requires matching signatures for an in-place update. Installing a build signed with another key may require uninstalling the previous app, which erases its local data.

## How the pieces fit together

| File | Responsibility |
| --- | --- |
| [core.js](../extension/core.js) | Daily rollover, foreground and playback timing, per-Reel admission, reminders and notification history |
| [page.js](../extension/page.js) | Visible video detection, chat navigation, notification recognition and blocking overlays |
| [worker.js](../extension/worker.js) and [content.js](../extension/content.js) | Chrome messaging, foreground checks and local storage |
| [panel.js](../extension/panel.js) | Shared settings and interaction dashboard |
| [MainActivity.java](../android/MainActivity.java) | Android WebViews, navigation, lifecycle and local preferences |

Only the bundled control page has access to the Android settings bridge. Network loading is disabled in that WebView. The separate Instagram WebView handles the web session. The Chrome extension uses the storage permission and content scripts on the two main Instagram web origins.

## Manual checks before a release

1. Set the count to one. Play a Reel, pause, resume and move to the next. The next Reel should be blocked.
2. Enable incoming shares only. Check a received link, a link you sent yourself, an unrelated Reel and a swipe to another Reel.
3. Set a one-minute reminder. Background the app briefly, return and confirm that only foreground time counts. Dismiss the reminder.
4. Enable interaction history, view notifications, filter actions, then use **Clear history → Delete & turn off**. Confirm the list stays empty after reopening.
5. Verify that settings survive a restart and that navigation back to the inbox works. Repeat on each target platform.

Real signed-in Instagram behavior varies by account, language and web layout. Keep personal screenshots and account data out of test fixtures.
