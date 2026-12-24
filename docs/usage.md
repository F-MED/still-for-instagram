# Using Still

[Download the Android APK](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still.apk) · [Download the Chrome ZIP](https://github.com/F-MED/still-for-instagram/releases/latest/download/Still-Chrome.zip) · [Project overview](../README.md)

Still for Android works alongside the official Instagram app. The Chrome extension works independently on Instagram’s desktop site. Each installation has its own settings, counters and interaction history across the accounts used there.

## Android

1. Install the official Instagram app from Google Play. Sign in there as usual. Still does not ask for a login.
2. Download **Still.apk** from the release and open it on Android 8 or later. This is a locally signed installation. Check that the download matches the checksum listed in the release.
3. In Still, tap **Set up**. Review what the service can see and do. If you choose **I agree**, Android opens Accessibility settings. Find **Still • Instagram focus** under installed or downloaded apps and enable it if you accept the Android permission prompt.
4. Return to Still and check for **Focus is on**. Tap a number to change its value, then tap **Save**. Use the switches for individual features. Choose **Open Instagram** or open the official Instagram app yourself. Instagram Lite, cloned packages and mobile browsers are outside this service’s scope.
5. To pause monitoring, choose **Manage → Pause** in Still. To revoke system access entirely, disable **Still • Instagram focus** in Android Accessibility settings.

### What you are granting

Android Accessibility is a powerful permission. Still filters events to the Instagram package, checks which app is in front, and inspects visible screen labels, view identifiers, item positions and taps. It skips editable and password fields. It can display a full-screen cover over Instagram and uses Back or Home when you tap a matching button. Data is processed on your phone. The Android app does not request internet access.

Android may restrict accessibility access for downloaded apps. Review [Google’s guidance on restricted settings](https://support.google.com/android/answer/12623953) before deciding. If your device blocks access, the launcher and controls still open but limits cannot operate.

### Updating from Still 1.0

The same package name and signing key allow an in-place update from the original release. Native settings start fresh. The companion does not use the previous web session. To remove all old app data, use Android’s Clear storage for Still before setup. This also erases all Still settings and history.

### What happens at a limit

The Android cover hides the detected viewer and blocks touches. Use **Go back**, **Leave Instagram** or **Adjust controls**. Audio may continue beneath the cover until you exit the viewer. **Continue for now** dismisses a break reminder. Quick swipes, changes in Instagram labels, languages, unusual chat layouts and private surfaces can cause inaccurate counts or missed blocks. When a recognized Reel cannot be linked to a recent incoming chat click, shared-only mode blocks it.

## Desktop Chrome

1. Keep the **Still-Chrome** folder in a permanent location. If you downloaded the ZIP, extract it first.
2. Open `chrome://extensions`, enable **Developer mode**, choose **Load unpacked**, and select the folder containing **manifest.json**.
3. Refresh any Instagram tabs that were already open. Pin Still in the Extensions menu. Click its icon to open the controls and choose **Open Instagram**.

The extension requests local storage and runs only on the main Instagram website. Keep the extension enabled with site access allowed. Uninstalling it removes its local data.

## Set up a daily routine

For example, to limit yourself to five shared Reels or ten minutes per day, turn on **Reels time** and enter **10**. Enable **Reel count** and enter **5**. Switch on **Only Reels sent to me**. In Instagram, open your inbox and select a Reel someone sent. After the first limit is reached, return to your messages. You can still read and reply to them.

To get a reminder after every 20 minutes of total Instagram use, set **Break reminder** to **20**. Choose **Continue for now** to dismiss the current reminder, or close Instagram to take a break.

| Incoming shares only in Chrome | Chrome break reminder |
| --- | --- |
| ![Incoming share restriction](images/incoming.png) | ![Dismissible break reminder](images/break.png) |

## Controls

All changes save automatically. Switch each feature on or off independently. Select a number to replace it with a whole number. The day resets at local midnight.

| Control | Starting setting | What it does |
| --- | --- | --- |
| Reels time | 15 min | Covers the Android Reels viewer or stops detected Chrome playback when time runs out. Set 1–1,440 minutes. |
| Reel count | 10 | Allows the final Reel, then blocks the next one. Set 1–9,999. Pausing and resuming the same Reel counts once. Returning after leaving can count again. |
| Only Reels sent to me | Off | Open a received Reel directly from a conversation. Scrolling on to another Reel is blocked. |
| Break reminder | Every 30 min | Shows a dismissible reminder at each interval of foreground Instagram time. Set 1–1,440 minutes. |
| Interaction history | Off | Under **Interactions**, turn this on and choose 1–30 days of retention. The initial period is 7 days. |

Usage totals keep accumulating even with warnings or limits disabled. If you turn a limit back on, today’s existing usage counts. Switching off interaction history stops new records. To remove all entries immediately, choose **Clear history** and then **Delete & turn off**.

## Seeing interactions

Enable history and open **Notifications** in Instagram. If the shortcut takes you to the home page, use Instagram’s heart or Notifications menu. Scroll slowly through the notifications you want included. Still checks the visible portion every few seconds. Return to **Interactions** to see accounts grouped by action. Filter by like, comment, follow, tag, reply or mention. In Chrome you can also click a username to open the profile.

Still needs readable notification rows on Android or visible profile links in Chrome. It tries English, Portuguese and Spanish wording. Grouped notifications, altered wording and repeated entries can lead to missing or duplicate actions. “Last recorded” is when Still observed the notification. Instagram does not provide names for silent profile visits.

## Limits and privacy

- This is a personal focus aid. Counts and time are approximate. Instagram can change layouts and URLs. A brief start of playback can occur before a block. Chrome excludes recognized Story pages. Some feed videos and video messages can count as Reels, and some embedded Reels may be missed.
- The incoming filter uses chat layout, message labels and the item you tapped. Instagram does not provide a verified incoming flag. Some valid shares can be blocked or outgoing shares misclassified. Copied links, new tabs and unrecognized previews can fail the check. Try opening the share again from the conversation.
- Still keeps settings, daily totals, up to 500 recognized notification records locally. Chrome also stores the current viewing identifier. Records include username, action, observation time and a duplicate-check identifier. Retention is applied when Still runs. It does not store message bodies, passwords or comment text in the history. Instagram itself handles sign-in and its web session.
- There is no Still server, account, advertising or cloud sync. Clearing history does not log you out of Instagram. Use Instagram’s own logout before handing the device to someone else.

## Verification

The native Android dashboard was launched in an Android 14 emulator. Local Java tests exercise the timing rules and sample accessibility labels. Controls have not been tested against a live, signed-in Instagram installation. Chrome tests used simulated Instagram pages and local video playback. Signed-in Instagram activity and real conversations have not been tested. See the [build and test guide](development.md) for details.
