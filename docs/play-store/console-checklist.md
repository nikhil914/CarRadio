# Play Console checklist, in order

Texts to paste are in `listing.md`, `app-content.md` and `testing.md` in this folder. Do the GitHub steps first.

## Before Play Console

1. **Make the release key** on your PC (needs a JDK):
   ```
   keytool -genkeypair -v -keystore tunelane-release.jks -alias tunelane -keyalg RSA -keysize 4096 -validity 10000
   ```
   Store the file and both passwords in your password manager. Never commit them.
2. **Add 4 repository secrets** in GitHub, CarRadio, Settings, Secrets and variables, Actions, New repository secret:
   - `RELEASE_KEYSTORE_BASE64`: run `base64 -w0 tunelane-release.jks` (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("tunelane-release.jks"))`) and paste the output
   - `RELEASE_KEYSTORE_PASSWORD`: the keystore password
   - `RELEASE_KEY_ALIAS`: `tunelane`
   - `RELEASE_KEY_PASSWORD`: the key password
3. **Merge the pull request**, then GitHub, Actions, "Play bundle", Run workflow on `main`. Download `Tunelane-play-bundle` (the `.aab`) and `Tunelane-mapping`.

## Create the app

4. Play Console, Create app:
   - App name: `Tunelane: Car Head Unit Radio`
   - Default language: English (United States) – en-US
   - App or game: App. Free or paid: Free.
   - Tick both declarations, Create app.
5. **Warning:** the first upload fixes the package name `com.redbrickdev.carradio` for ever. It can never change.

## Set up your app (Dashboard)

6. App access: "All functionality is available without any access restrictions", then add the instruction text from `app-content.md`, App access.
7. Ads: "No, my app does not contain ads".
8. Content rating: start questionnaire, email [your email], category "All other app types", answer as in `app-content.md`, Submit.
9. Target audience and content: 18 and over only; "Could your store listing unintentionally appeal to children?" No.
10. News app: No. Government app: No. Financial features: none. Health: none.
11. Data safety: "Does your app collect or share any of the required user data types?" **No**. Next, Save, Submit.
12. Advertising ID: "No".
13. Privacy policy: `https://nikhil914.github.io/tunelane/privacy/`
14. App category: Music & Audio. Contact email: [your public email]. Website (optional): `https://nikhil914.github.io/`
15. Main store listing: paste App name, Short description and Full description from `listing.md`. Upload `icon-512.png`, `feature-graphic.png`, phone screenshots in the order listed in `listing.md` (head-unit screens first), and `headunit_1` to `headunit_4` as 7-inch and 10-inch tablet screenshots. Save.

## Internal testing

16. Testing, Internal testing, Testers: create an email list with your own Gmail (and anyone with a head unit). Save.
17. Create new release: keep Play App Signing (Google-generated key). Upload the `.aab`. Release name `1.7.0 (23)`. Release notes: paste from `listing.md`. Save, Review release, Start rollout to Internal testing.
18. The first upload asks for the **foreground service** declaration: Policy, App content, Foreground service permissions. Pick "Media playback", paste the description from `app-content.md`, add the video link.
19. Open the internal opt-in link on the head unit, install from Play (it installs next to the GitHub build; move stations with Settings, Stations and backup, Back up and Restore), run the checks in `risks.md`.
20. If R8 broke something, upload `mapping.txt` in App bundle explorer, Downloads, if it is not shown there already.

## Closed testing (14 days)

21. Testing, Closed testing, Create track "Alpha". Countries: same as production (suggested: United Arab Emirates, see `risks.md`). Testers: email list or Google Group with 12 or more real testers.
22. Promote the internal release to Alpha (or upload a new bundle with a higher `versionCode`). Send the invite text from `testing.md`.
23. Keep 12+ testers opted in for 14 days in a row. Ship at least one fix update during that time.

## Production

24. Dashboard, Apply for production. Paste the answers from `testing.md`, filling every [FILL IN] with what really happened.
25. After approval: Production, Countries/regions, then Create new release, promote the tested bundle, release notes from `listing.md`.
26. Staged rollout: 10%. Check Android vitals after 2 to 3 days, then raise to 25%, 50%, 100%.

## Every later upload

27. Raise `versionCode` (and `versionName`) in `app/build.gradle.kts` before running "Play bundle". Play rejects a bundle whose `versionCode` it has seen before.
