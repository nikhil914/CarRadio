# Untested items and rejection risks

## Not tested yet

These were checked in code or by CI only; nobody has run the Play build on a device.

- **The Play build itself.** CI compiles, lints and shrinks it (R8), and the unit tests pass, but it has never been installed. Install it from internal testing on the head unit and check: radio on, tune, seek, station change by wheel key, widgets, floating player, notification button, backup and restore.
- **R8 on the Play build:** reflection into vendor services (`backend/fyt/SyuIpc.kt`, `backend/topway`, `backend/mtc`) is the most likely thing to break after shrinking. `proguard-rules.pro` keeps the JNI classes; the GitHub release build has used the same rules.
- **Target API 36 behaviour on Android 15 and 16 devices:** edge-to-edge padding (`ui/Screens.kt`, `safeDrawingPadding`), predictive back, and the foreground service rules. The head unit runs Android 8.1, so it does not show these.
- **Back button:** now steps out of full screen, Diagnostics or Log, then Stations or Settings, before leaving the app (`ui/Screens.kt`). Not tried on a device.
- **Rotation, small screens, large text:** the activity handles rotation itself (`configChanges` in the manifest) and the text-size setting scales fonts only. Phone layout seen only in Robolectric renders.
- **Offline:** FM/AM works with no internet; station lookup and streams show a clear "No internet" message (`core/StationLookup.kt`). Not tried on a device.
- **Small phone screens clip some layouts.** At 360 dp wide, Night cruise cuts the frequency ("101.") and its right key, and Stations truncates names (seen in the Robolectric renders). Head units and tablets look right. Phone users on Play will see this; a fix is a follow-up.
- **Screenshots** come from Robolectric renders of the real Compose screens, not a device capture.

## Could be rejected or flagged

- **Reviewer can't hear radio on a phone.** The core feature needs head-unit hardware. The App access note in `app-content.md` explains it and how to play a stream. A reviewer may still mark it "broken functionality".
- **Foreground service declaration:** needs a video showing media playback. Without it, the release is blocked.
- **Notification listener and display over other apps** are sensitive. Both are optional and off by default, and the app says why before asking. Play has no form for them, but a reviewer could still ask.
- **Hidden vendor APIs:** the app binds to vendor services (`com.syu.ms`) and reads system properties. That's allowed, but if a reviewer reads it as interfering with other apps, point to the Device and Network Abuse policy: the app uses only services the vendor exposes to all apps.
- **Region:** the seeded station list, the sunset times and the default station-lookup country are for the UAE (`core/Stations.kt`, `core/DayNight.kt`, `core/StationLookup.kt`). Outside the UAE the app still works, but starts with UAE stations and Abu Dhabi sunset times. Limiting the first release to the UAE avoids misleading users elsewhere.
- **Package name `com.redbrickdev.carradio` can never change after the first upload.** It is permanent on Play.
- **Two apps on one unit:** the GitHub build (`com.nik.carradio`) and the Play build install side by side. Both can claim steering-wheel keys and audio focus if both run; keep one.
