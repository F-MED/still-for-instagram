# Using Still

[Download the Android APK](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk) · [Download the Chrome ZIP](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip) · [Project overview](../README.md)

Still runs Instagram’s website inside an Android app or in your desktop Chrome profile. It is an independent app. Each installation has its own settings, counters and interaction history. They stay on that device and apply across any accounts used in that installation.

## Android

1. Transfer **Still.apk** to your Android phone. It requires Android 8 or newer and an up-to-date Android System WebView.
2. Open the APK from Files. This is a locally signed build. If needed, allow installation from that source just for this install and turn that permission back off afterward.
3. Open **Still**, set the controls, and tap **Open Instagram**. On Instagram’s welcome page, choose **Log in** to stay inside Still. The bottom bar has Back, Home, Inbox and Controls.
4. Use Still for the limits to apply. The official Instagram app, other browsers and links that open elsewhere have independent usage.

Instagram can restrict embedded sign-in. External sites, Facebook sign-in redirects, uploads and device features such as the camera may be unavailable. Try direct Instagram sign-in. If the site rejects that, use the desktop extension.

## Desktop Chrome

1. Keep the **Still-Chrome** folder in a permanent location. If you downloaded the ZIP, extract it first.
2. Open `chrome://extensions`, enable **Developer mode**, choose **Load unpacked**, and select the folder containing **manifest.json**.
3. Refresh any Instagram tabs that were already open. Pin Still in the Extensions menu. Click its icon to open the controls and choose **Open Instagram**.

The extension requests local storage and runs only on the main Instagram website. Keep the extension enabled with site access allowed. Uninstalling it removes its local data.

## Set up a daily routine

For example, to limit yourself to five shared Reels or ten minutes per day, turn on **Reels time** and enter **10**. Enable **Reel count** and enter **5**. Switch on **Only Reels sent to me**. In Instagram, open your inbox and select a Reel someone sent. After the first limit is reached, return to your messages. You can still read and reply to them.

To get a reminder after every 20 minutes of total Instagram use, set **Break reminder** to **20**. Choose **Continue for now** to dismiss the current reminder, or close Instagram to take a break.

| Incoming shares only | Break reminder |
| --- | --- |
| ![Incoming share restriction](images/incoming.png) | ![Dismissible break reminder](images/break.png) |

## Controls

All changes save automatically. Switch each feature on or off independently. Select a number to replace it with a whole number. The day resets at local midnight.

| Control | Starting setting | What it does |
| --- | --- | --- |
| Reels time | 15 min | Stops detected video playback when the daily allowance runs out. Set 1–1,440 minutes. |
| Reel count | 10 | Allows the final Reel, then blocks the next one. Set 1–9,999. Pausing and resuming the same Reel counts once. Returning after leaving can count again. |
| Only Reels sent to me | Off | Open a received Reel directly from a conversation. Scrolling on to another Reel is blocked. |
| Break reminder | Every 30 min | Pauses playback and shows a dismissible reminder at each interval of foreground Instagram time. Set 1–1,440 minutes. |
| Interaction history | Off | Under **Interactions**, turn this on and choose 1–30 days of retention. The initial period is 7 days. |

Usage totals keep accumulating even with warnings or limits disabled. If you turn a limit back on, today’s existing usage counts. Switching off interaction history stops new records. To remove all entries immediately, choose **Clear history** and then **Delete & turn off**.

## Seeing interactions

Enable history and open **Notifications** in Instagram. If the shortcut takes you to the home page, use Instagram’s heart or Notifications menu. Scroll slowly through the notifications you want included. Still checks the visible portion every few seconds. Return to **Interactions** to see accounts sorted by number of recorded actions. Filter by like, comment, follow, tag, reply or mention. Tap a username to open the profile.

Still records only recognizable notifications with visible profile links. It tries English, Portuguese and Spanish wording. Grouped notifications, altered wording and repeated entries can lead to missing or duplicate actions. “Last recorded” is when Still observed the notification. Instagram does not provide names for silent profile visits.

## Limits and privacy

- This is a personal focus aid. Counts and time are approximate. Instagram can change layouts and URLs. A brief start of playback can occur before a block. Stories are excluded on recognized Story pages. Some feed videos and video messages can count as Reels, and some embedded Reels may be missed.
- The incoming filter uses chat layout, message labels and the clicked Reel link. Instagram does not provide a verified incoming flag. Some valid shares can be blocked or outgoing shares misclassified. Copied links, new tabs and unrecognized previews can fail the check. Try opening the share again from the conversation.
- Still keeps settings, daily totals, the current viewing identifier and up to 500 recognized notification records locally. Records include username, action, observation time and a duplicate-check identifier. Retention is applied when Still runs. It does not store message bodies, passwords or comment text in the history. Instagram itself handles sign-in and its web session.
- There is no Still server, account, advertising or cloud sync. Clearing history does not log you out of Instagram. Use Instagram’s own logout before handing the device to someone else.

## Verification

The APK was signed and installed in an Android 14 emulator. Chrome tests used simulated Instagram pages and local video playback. Signed-in Instagram activity and real conversations have not been tested. See the [build and test guide](development.md) for details.
