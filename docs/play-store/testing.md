# Testing tracks and production access

Rule checked on 24 Dec 2026 ([Play Console Help, testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465)): personal accounts created after 13 Nov 2023 must run a **closed test with at least 12 testers who stay opted in for 14 days in a row** before they can apply for production. Internal testing does not count.

## 1. Internal testing (same day)

Upload the first bundle here. Add yourself and anyone with a head unit as internal testers (up to 100, by email list). Install from the opt-in link on the unit and run the checks in `risks.md`.

## 2. Closed testing (14 days or more)

- Create a closed track, for example "Alpha", with an email list or a Google Group of at least 12 testers. Aim for 15 to 20, so drop-outs don't reset you below 12.
- Countries: the same as production.
- Keep the same 12+ testers opted in for 14 consecutive days. Push at least one update during the test (for example 1.7.1 with fixes), because Google asks what changed.

### Tester invite (paste into WhatsApp or email)

```
Hi! I'm testing my car radio app, Tunelane, before it goes on Google Play, and I need testers for 14 days.

1. Send me the Gmail address you use for Google Play.
2. When I tell you it's ready, open this link on your Android phone or head unit and tap "Become a tester": [FILL IN: opt-in link]
3. Install Tunelane from the Play Store page that link opens.
4. Keep it installed for 14 days and open it a few times. A head unit with FM radio is best, but a phone is fine too (it plays internet radio there).
5. Tell me what worked and what didn't with this short form: [FILL IN: form link]

Thank you!
```

### Feedback form (Google Forms, 6 questions)

1. What did you install Tunelane on? (Car head unit / Phone / Tablet) and which brand or model, if you know it. *(short answer)*
2. Did FM or AM radio play? (Yes / No / My device has no radio tuner)
3. What does Settings > Reports and advanced > Diagnostics and reports show as the working radio method? *(short answer, optional)*
4. Did steering-wheel or media keys change the station? (Yes / No / Didn't try)
5. Anything that crashed, froze or looked wrong? *(paragraph)*
6. Anything you'd like added or changed? *(paragraph)*

## 3. Apply for production (Dashboard, after 14 days)

Draft answers. Keep only facts; fill in what happened in your test.

**About your closed test**

- How easy was it to recruit testers? [FILL IN: e.g. "Easy, friends and family with Android head units" or what really happened]
- Describe the engagement you received from testers during your closed test. [FILL IN: how many testers opened the app, how many used a head unit, how many sent the form]
- Summarise the feedback you received from testers and how you collected it. [FILL IN: real feedback from the form]

**About your app**

- Who is the intended audience of your app?
  `Drivers with an aftermarket Android car head unit (FYT, TopWay, Microntek and similar) who want a clearer, easier FM/AM radio than the built-in one.`
- Describe how your app provides value to users.
  `It finds which of several radio-control methods the head unit supports and uses the one that works, then gives large driver-friendly controls, saved stations with logos, steering-wheel key support, widgets and a floating player over navigation. It explains in plain words when a method doesn't work on a unit.`
- How many installs do you expect in your first year? [FILL IN: e.g. 0 to 10,000]

**About your production readiness**

- What changes did you make to your app based on what you learned during your closed test? [FILL IN: real changes, with version numbers]
- How did you decide that your app is ready for production? [FILL IN: e.g. "Crash-free during the 14 days in Android vitals, radio worked on N head units, no open issues from testers"]

## 4. Production

Use a staged rollout: start at **10%**, watch Android vitals (crashes, ANRs) for 2 to 3 days, then 25%, 50%, 100%. You can halt the rollout at any point in Play Console.
