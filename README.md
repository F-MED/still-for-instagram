<p align="center"><img src="extension/128.png" width="76" alt="Still sunset icon"></p>

<h1 align="center">Still for Instagram</h1>

<p align="center">A native Android companion for the official Instagram app, plus a separate desktop Chrome extension.</p>

<p align="center">
  <a href="https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk"><b>Download Android APK</b></a> ·
  <a href="https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip"><b>Download Chrome ZIP</b></a> ·
  <a href="docs/usage.md">How to use Still</a>
</p>

## Screenshots

| Android controls | Chrome controls | Interaction history |
| :---: | :---: | :---: |
| <img src="docs/images/android.png" alt="Native Still dashboard on Android" width="245"> | <img src="docs/images/chrome.png" alt="Chrome controls with a 15-minute limit and ten Reels per day" width="290"> | <img src="docs/images/interactions.png" alt="Example interactions grouped by account and action" width="290"> |

The Android screenshot comes from the app running on Android 14. Chrome screenshots use simulated activity. The sample usernames and counts come from the test fixture.

## Get started

**Android 8 or later.** Install the official Instagram app and [Still.apk](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk). Open Still, tap **Set up** and review the disclosure. If you agree, enable **Still • Instagram focus** in Android Accessibility settings. Return to Still, choose your limits and tap **Open Instagram**. The service can also apply limits when you open Instagram directly.

Still 2.0 uses Android views and launches the installed Instagram app. It has no WebView, login form or internet permission. Its optional accessibility service uses visible screen labels and taps to estimate usage and show blocking overlays. Only enable it if you trust the app. See [how access works](docs/usage.md#android).

**Desktop Chrome.** Extract [Still-Chrome.zip](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip). Visit `chrome://extensions`, enable **Developer mode**, click **Load unpacked** and select the extracted `Still-Chrome` folder. Refresh open Instagram tabs, then pin Still to your toolbar.

Both downloads are self-distributed. [Release notes and SHA-256 checksums](https://github.com/F-MED/still-for-instagram/releases/latest) are available on GitHub.

## Choose your limits

Every control has its own switch. Click or tap a number to edit it. Changes save automatically. Daily totals reset at local midnight.

| Control | Default | How it works |
| --- | --- | --- |
| Reels time | 15 minutes | Covers the Android viewer or pauses detected Chrome playback when your time runs out. |
| Reel count | 10 Reels | Lets you finish the last Reel, then blocks the next. |
| Only Reels sent to me | Off | Allows a Reel opened from a recognized incoming direct message. |
| Break reminder | Every 30 minutes | Uses total foreground time on Instagram, including time outside Reels. |
| Interaction history | Off | Groups recognized notifications by username and action. Choose 1–30 days of history. |

For a messages-first routine, turn on **Only Reels sent to me** and open a Reel directly in a conversation. To review activity, enable **Interactions → Interaction history**, then open Instagram notifications and scroll through the entries you want to include.

## Privacy and limitations

- Settings, timers and history stay on the device. Android and Chrome keep separate totals. Accounts used in one installation share its data.
- Still can summarize visible likes, comments, follows, replies, tags and mentions. Instagram does not provide a list of silent profile visitors.
- Detection depends on the labels and layout Instagram exposes. Some videos and incoming shares may be missed or misclassified. Android counts time in the viewer, including pauses it cannot identify. Audio may continue under the overlay. Chrome tests use simulated pages. Signed-in Instagram activity has not been verified.
- Still is an independent project with no affiliation with Instagram or Meta.

[Usage and troubleshooting](docs/usage.md) · [Build and test instructions](docs/development.md) · [Android source](android/) · [Chrome extension](extension/)
