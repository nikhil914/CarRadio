# Tunelane on Google Play

The Play Store build is the `play` flavor of the app module, package `com.redbrickdev.carradio`. The `github` flavor (package `com.nik.carradio`) is the sideload build that GitHub Releases and the in-app updater still use.

| | github (sideload) | play |
|---|---|---|
| Signed with | release key from repository secrets (sideload key if not set) | the same release key, used as the Play upload key |
| In-app updater, `REQUEST_INSTALL_PACKAGES` | yes | no (Play updates it) |
| `QUERY_ALL_PACKAGES` | yes | no (the `<queries>` list covers the vendor radio apps) |
| `ACCESS_BROADCAST_RADIO` | declared | no |
| GitHub issue and firmware upload, Radio-key proxy | yes | no |
| Output | `CarRadio-x.y.z.apk` on the release page | `Tunelane-x.y.z.aab`, artifact of the "Play bundle" workflow |

The two builds have different package names, so they install side by side as separate apps. To move stations from the GitHub build to the Play build, use Settings, Stations and backup, Back up, then Restore in the Play build.

## One-time setup

1. **Release key.** On your PC (JDK installed):
   ```
   keytool -genkeypair -v -keystore tunelane-release.jks -alias tunelane -keyalg RSA -keysize 4096 -validity 10000
   ```
   Keep the file and both passwords somewhere safe, outside the repository. It signs the GitHub releases and is the Play upload key.
2. **Repository secrets** (GitHub, Settings, Secrets and variables, Actions):
   - `RELEASE_KEYSTORE_BASE64`: output of `base64 -w0 tunelane-release.jks` (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("tunelane-release.jks"))`)
   - `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS` (`tunelane`), `RELEASE_KEY_PASSWORD`
3. **Play Console:** create the app "Tunelane", default language English, App, Free. Keep Play App Signing on (Google holds the app signing key, you only hold the upload key).

## Each release

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Actions, "Play bundle", Run workflow on `main`. Download the `Tunelane-play-bundle` artifact.
3. Play Console, Test and release: upload the `.aab` to Internal testing first, then promote to Production.

New personal developer accounts must run a closed test with at least 12 testers for 14 days before Production is unlocked.

## Files here

- [console-checklist.md](console-checklist.md): every Play Console step, in order, with what to paste.
- [listing.md](listing.md): title, descriptions, category, contact details, release notes, graphics.
- [app-content.md](app-content.md): answers for each App content form, with the file that proves each one.
- [testing.md](testing.md): internal and closed testing, tester invite, feedback form, production access answers.
- [risks.md](risks.md): what is untested and what could be rejected.
- `icon-512.png`, `feature-graphic.png`, `screenshots/`.
