# App content answers (Play Console, Policy and programs, App content)

Each answer cites the file that proves it. Paths are in this repository. "Play build" means the `play` flavor, which is what you upload.

## Privacy policy

URL: `https://nikhil914.github.io/tunelane/privacy/`. It is on the public site, not in this repository.

## Ads

**No, my app does not contain ads.** No ad SDK in `app/build.gradle.kts` dependencies (Compose, AndroidX, coroutines, zxing, media, documentfile only).

## App access

**All functionality is available without special access.** No login: there is no account code anywhere in `app/src/main`.

Add this note in the instructions box, so the reviewer knows why the tuner may not respond on a phone:

```
No login is needed. FM/AM radio needs an Android car head unit with a built-in tuner (FYT, TopWay, Microntek or an FM chip). On a phone or tablet without a tuner, the Diagnostics screen shows that no tuner was found. To hear audio there, open Settings > Stations and backup > Internet radio (fallback), paste any public radio stream URL (.mp3 or .aac), tap Save URL and turn the radio on.
```

## Content rating (IARC questionnaire)

- Email: [FILL IN]
- Category: **All other app types** (not a game, not social or communication).
- Violence, fear, sexuality, gambling, language, controlled substances, crude humour: **No** to all.
- Does the app let users interact or exchange content with other users? **No.** (`app/src/main/java/com/nik/carradio/core/ReportSender.kt` GitHub upload is github-flavor only; the Play build hides it in `ui/ReportUi.kt` and `ui/FullTestUi.kt` behind `BuildConfig.SIDELOAD`.)
- Does the app share the user's current physical location? **No.** No location permission in `app/src/main/AndroidManifest.xml`.
- Does the app allow purchases of digital goods? **No.** No billing library.
- Unrestricted internet access (web browser or search)? **No.** Only fixed requests to radio-browser.info (`core/StationLookup.kt`) and the stream URL the user picks.
- Expected rating: Everyone / PEGI 3 / IARC 3+.

## Target audience and content

- Target age groups: **18 and over** only.
- Could the app unintentionally appeal to children? **No** (in-car radio utility, no characters or games).

## News app

**No.**

## Government app

**No.**

## Financial features

**My app doesn't provide any financial features.**

## Health

**My app does not have any health features.**

## Data safety

**Does your app collect or share any of the required user data types? No.**

Proof:
- No analytics, crash or ads SDK (`app/build.gradle.kts`).
- Stations, logos, settings and the log stay in app storage (`core/StationStore.kt`, `core/Prefs.kt`, `core/AppLog.kt`). `android:allowBackup="false"` in `AndroidManifest.xml`.
- Station lookup sends only the station name typed or saved, a fixed country code and search options to `*.api.radio-browser.info` (`core/StationLookup.kt`, `search()`), with no device or user identifier.
- Internet radio connects only to the stream URL the user chose (`backend/stream/StreamBackend.kt`).
- Notification access is optional and shows notifications on screen only (`service/NotificationReader.kt`, `ui/NotificationUi.kt`); nothing is stored or sent.
- Diagnostics reports leave the device only through the Android share sheet or clipboard when the user taps Share or Copy (`ui/MainActivity.kt`, `shareText` and `copyText`). User-initiated sharing to an app the user picks is not "collection" under Play's definition.

Follow-up questions Play may still show:
- Is all of the user data collected by your app encrypted in transit? Not asked when you answer No above. If asked: **No**, some streams and logos are plain `http://` (`usesCleartextTraffic="true"`).
- Do you provide a way for users to request that their data is deleted? Not asked when you answer No above. If asked: **No account data exists**; uninstalling deletes everything.

## Account deletion

Not applicable: the app has no accounts.

## Foreground service permissions

Declared type: `mediaPlayback` (`AndroidManifest.xml`, `.service.RadioService`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`).

- Task: **Media playback**.
- Description to paste:

```
Tunelane is a car radio. The foreground service keeps the FM/AM tuner or internet stream playing and keeps the media session alive for steering-wheel keys while the driver uses a navigation app. The user starts it by turning the radio on and stops it by turning the radio off; a media notification is shown the whole time.
```

- Video link: [FILL IN: unlisted YouTube video, 30 s: turn radio on, switch to a navigation app, press next on the steering wheel or the notification, turn radio off]

## Other declarations to expect

- **Advertising ID**: answer **No**, the app does not use an advertising ID (no Play services or ads dependency).
- **SYSTEM_ALERT_WINDOW** (display over other apps): no declaration form; used only for the optional floating player (`service/FloatingPlayer.kt`).
- **Notification listener**: no declaration form; optional (`service/NotificationReader.kt`).
- **QUERY_ALL_PACKAGES, REQUEST_INSTALL_PACKAGES**: removed from the Play build (`app/src/play/AndroidManifest.xml`), so no declaration is needed. Check the merged manifest in Play Console, App bundle explorer, after upload.
