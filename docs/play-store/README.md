# Tunelane on Google Play

The Play Store build is the `play` flavor of the app module (`com.nik.carradio`). The `github` flavor is the sideload build that GitHub Releases and the in-app updater still use.

| | github (sideload) | play |
|---|---|---|
| Signed with | release key from repository secrets (sideload key if not set) | the same release key, used as the Play upload key |
| In-app updater, `REQUEST_INSTALL_PACKAGES` | yes | no (Play updates it) |
| `QUERY_ALL_PACKAGES` | yes | no (the `<queries>` list covers the vendor radio apps) |
| `ACCESS_BROADCAST_RADIO` | declared | no |
| GitHub issue and firmware upload, Radio-key proxy | yes | no |
| Output | `CarRadio-x.y.z.apk` on the release page | `Tunelane-x.y.z.aab`, artifact of the "Play bundle" workflow |

Play re-signs the bundle with Google's app signing key, so a unit that has the GitHub build must uninstall it once (back up stations first: Settings, Stations and backup) before installing from Play.

## One-time setup

1. **Release key.** On your PC (JDK installed):
   ```
   keytool -genkeypair -v -keystore tunelane-release.jks -alias tunelane -keyalg RSA -keysize 4096 -validity 10000
   ```
   Keep the file and both passwords somewhere safe, outside the repository. It signs the GitHub releases and is the Play upload key.
2. **Repository secrets** (GitHub, Settings, Secrets and variables, Actions):
   - `CARRADIO_KEYSTORE_BASE64`: output of `base64 -w0 tunelane-release.jks` (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("tunelane-release.jks"))`)
   - `CARRADIO_KEYSTORE_PASSWORD`, `CARRADIO_KEY_ALIAS` (`tunelane`), `CARRADIO_KEY_PASSWORD`
3. **Play Console:** create the app "Tunelane", default language English, App, Free. Keep Play App Signing on (Google holds the app signing key, you only hold the upload key).

## Each release

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Actions, "Play bundle", Run workflow on `main`. Download the `Tunelane-play-bundle` artifact.
3. Play Console, Test and release: upload the `.aab` to Internal testing first, then promote to Production.

New personal developer accounts must run a closed test with at least 12 testers for 14 days before Production is unlocked.

## Store listing

- **App name (30):** `Tunelane: Car Head Unit Radio`
- **Short description (80):** `FM/AM radio for Android car head units, with stations, logos and steering keys.`
- **Category:** Music and audio. **Tags:** Radio, Car.
- **Icon:** [icon-512.png](icon-512.png). **Feature graphic:** [feature-graphic.png](feature-graphic.png).
- **Screenshots:** at least 2 phone screenshots and, since this is for head units, tablet ones from `docs/screenshots/` (`radio_headunit.png`, `stations_headunit.png`, `radio_1280dp.png`).
- **Privacy policy:** https://nikhil914.github.io/tunelane/privacy/

**Full description:**

```
Tunelane is an FM and AM radio app for aftermarket Android car head units.

It finds the way your unit controls its tuner and uses the best one that works: FYT / Syu units (UIS8141E, UIS7862, SC9853i, Joying and many "Tesla style" screens), TopWay, SoC FM chips and Microntek units. If none of them works, it can open your stock radio app or play a station online.

• Large, driver-friendly controls in three screen styles: Modern clean, Classic dense and Night cruise
• Stations with logos, groups and alternative frequencies; backup and restore to one file
• Steering-wheel and media keys, rotary knob and D-pad support
• Day and night themes by time, sunset or your headlights
• Home-screen widgets and a floating mini player over navigation
• Online station lookup and internet streams
• Diagnostics that explain in plain language why a radio method works or not

Tunelane needs a head unit with a built-in FM/AM tuner for radio. On phones and tablets without a tuner it can only play internet streams.

No account, no ads, no tracking.
```

## App content answers

- **Ads:** No ads.
- **Target audience:** 18 and over (in-car use). Not designed for children.
- **Content rating questionnaire:** Category "Music, audio or streaming"; no violence, sexual content, gambling or user interaction features. Internet radio streams are third-party broadcasts the user chooses.
- **News app:** No. **Government app:** No. **Financial features:** None. **Health:** None.

### Data safety

Answer "No" to "Does your app collect or share any of the required user data types?":

- Station names, logos, settings and the log stay on the device. `allowBackup` is off.
- Online station lookup sends the station name being searched to radio-browser.info; no user identifier is sent. Internet radio plays the stream the user picked.
- Notification access (optional, only where the firmware blocks the shade) reads notifications to show them on screen; nothing is stored or sent.
- Diagnostics reports leave the device only when the user taps Share or Copy, through the Android share sheet.
- Data is encrypted in transit: answer "No", because some streams and station logos are plain `http://`.

### Permission declarations

- **Foreground service, media playback** (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`): the radio keeps playing and answers steering-wheel keys while navigation is in front. Play Console asks for a short video: start a station, switch to a navigation app, press a steering-wheel or media key.
- **Display over other apps** (`SYSTEM_ALERT_WINDOW`): optional floating mini player, off until the user turns it on.
- **Notification listener**: optional, only for units whose firmware blocks the notification shade.
- No location, camera, microphone, contacts, SMS, call log or storage permissions.
