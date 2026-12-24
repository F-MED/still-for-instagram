<p align="center"><img src="extension/128.png" width="76" alt="Still sunset icon"></p>

<h1 align="center">Still for Instagram</h1>

<p align="center">Watch the Reels friends send you, set daily limits and see who interacted with your posts.</p>

<p align="center">
  <a href="https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk"><b>Download Android APK</b></a> ·
  <a href="https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip"><b>Download Chrome ZIP</b></a> ·
  <a href="docs/usage.md">How to use Still</a>
</p>

## Screenshots

| Android controls | Chrome controls | Interaction history |
| :---: | :---: | :---: |
| <img src="docs/images/android.png" alt="Android dashboard with incoming Reels only enabled" width="245"> | <img src="docs/images/chrome.png" alt="Chrome controls with a 15-minute limit and ten Reels per day" width="290"> | <img src="docs/images/interactions.png" alt="Example interactions grouped by account and action" width="290"> |

The Android screenshot comes from the app running on Android 14. Chrome screenshots use simulated activity. The sample usernames and counts come from the test fixture.

## Get started

**Android 8 or later.** Download [Still.apk](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk), open it on your phone and install it. In Still, choose **Open Instagram**, then **Log in** on Instagram’s website. Use **Controls** in the bottom bar to return to your settings. Only sessions opened inside Still count on Android.

**Desktop Chrome.** Extract [Still-Chrome.zip](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip). Visit `chrome://extensions`, enable **Developer mode**, click **Load unpacked** and select the extracted `Still-Chrome` folder. Refresh open Instagram tabs, then pin Still to your toolbar.

Both downloads are self-distributed. [Release notes and SHA-256 checksums](https://github.com/F-MED/still-for-instagram/releases/latest) are available on GitHub.

## Choose your limits

Every control has its own switch. Click or tap a number to edit it. Changes save automatically. Daily totals reset at local midnight.

| Control | Default | How it works |
| --- | --- | --- |
| Reels time | 15 minutes | Pauses detected playback when your time runs out. |
| Reel count | 10 Reels | Lets you finish the last Reel, then blocks the next. |
| Only Reels sent to me | Off | Allows a Reel opened from a recognized incoming direct message. |
| Break reminder | Every 30 minutes | Uses total foreground time on Instagram, including time outside Reels. |
| Interaction history | Off | Groups recognized notifications by username, action and last observation. Choose 1–30 days of history. |

For a messages-first routine, turn on **Only Reels sent to me** and open a Reel directly in a conversation. To review activity, enable **Interactions → Interaction history**, then open Instagram notifications and scroll through the entries you want to include.

## Privacy and limitations

- Settings, timers and history stay on the device. Android and Chrome keep separate totals. Accounts used in one installation share its data.
- Still can summarize visible likes, comments, follows, replies, tags and mentions. Instagram does not provide a list of silent profile visitors.
- Detection depends on Instagram’s web layout. Some videos and incoming shares may be missed or misclassified. Chrome tests use simulated pages. Signed-in Instagram activity has not been verified.
- Still is an independent project with no affiliation with Instagram or Meta.

[Usage and troubleshooting](docs/usage.md) · [Build and test instructions](docs/development.md) · [Android source](android/) · [Chrome extension](extension/)
