# DeutschLock

An Android app that locks your social media apps when your daily time limit runs out. To unlock 15 extra minutes, you pass a short German quiz. Less doomscrolling, more Deutsch.

Built for personal use on a Samsung S24 Ultra (Android).

## How it works

1. You pick the apps to block (Instagram, TikTok, YouTube, ...). System apps are labeled and require confirmation before adding.
2. You set a daily time limit per app.
3. When time is up, DeutschLock covers the app with a lock screen - even if the app stays open, a periodic check (every 10 seconds) enforces the limit.
4. To get back in, you answer 5 German questions at your chosen level (A1, A2 or mixed).
   - 4 or 5 correct = 15 extra minutes, then the app locks again.
   - Fewer than 4 = stays locked, new quiz available after 10 minutes.
5. If something important comes up, use Quick peek for 5 minutes. It is available twice per local day, with a 2-hour cooldown between uses.
6. The next day, app limits and the Quick peek allowance reset.

## Features

### Version 1 (current goal)
- [x] Pick which apps to block, with system apps clearly labeled
- [x] Daily time limit per app
- [x] Lock screen that covers the app when time is up (event-driven + periodic enforcement)
- [x] Home screen shows live usage, refreshes while visible, and shows whether blocking is actually on (usage access + accessibility service)
- [x] Test lock action previews the lock and quiz flow without changing an app's limit
- [x] Settings page gathers quiz level, sleep hours, and required access controls
- [x] German quiz: 5 questions, 4 correct = 15 extra minutes; 120 questions (60 A1 + 60 A2), level selectable on Home
- [x] Question formats: multiple choice, fill in the blank, and build-the-sentence word order
- [x] No predictable quizzes: recent questions are avoided, answers are shuffled, difficulty is mixed within a round
- [x] Spaced repetition: missed questions come back until you get them right twice in a row
- [x] Automatic re-lock when the 15 minutes end
- [x] Gentle friction, not a cage: cooldown after failed quizzes, limited tries, and a clearly labeled override. You can always turn DeutschLock off.

### Device-test fixes (v0.2.0)
- [x] Word-order quiz bug fixed: the word pool now comes from the bank's "words" field (the empty-chips bug)
- [x] Question bank validated on load: a malformed question can no longer dead-end a quiz
- [x] Lock service no longer keeps a stale foreground app while you are in DeutschLock (quiz cannot be interrupted by the lock), recovers the foreground app on reconnect, and enforces every 10 s
- [x] App picker: real app icons, search, and All / Installed / System / Selected filters, with clearer selected states
- [x] Home: real app icons, no negative "minutes left", uncapped over-limit percentage, clear locked / unlocked / over-limit wording
- [x] Limits: bigger stepper buttons that grey out at the min / max, app icons, and today's usage per app
- [x] Quiz: scrollable layout for long questions and large fonts, clearer Check button, Clear action for word-order answers
- [x] Stable debug signing key committed, so each new CI APK installs as an update over the previous one

### Version 2 (current)
- [x] Stats screen: select a day to see app use against limits, with German answer history and weekly accuracy
- [x] Home dashboard with clear total use, remaining time, blocking status, and per-app usage
- [x] Dark and light theme setting
- [x] Optional iOS-inspired Liquid Glass appearance with an elastic, expanding refractive navigation lens, drag-preview tabs that open on release, content-safe scrolling, adjustable frost and liquid distortion, and AMOLED-black option
- [x] Lock-screen Quick peek: 5-minute access, twice per local day, with a 2-hour cooldown between uses
- [x] Sleep mode: optional nightly window (default 23:00-07:00, adjustable) locks blocked apps regardless of usage, no quizzes until morning
- [x] Home-screen widget: today's usage vs limits at a glance, per-app numbers, taps through to the app
- [ ] Quiz level B1 (later)
- [ ] Long-term spaced repetition scheduling (days, not just rounds) (later)

## Screenshots

Captured from DeutschLock running on a Samsung S24 Ultra. The app uses a light theme in these examples; switch to Dark in Settings to use the dark theme.

| Home | Stats | Daily limits |
|---|---|---|
| <img src="docs/screenshots/home.png" width="220" alt="DeutschLock home dashboard showing today's app usage and limits"> | <img src="docs/screenshots/stats.png" width="220" alt="Weekly stats with a selected day and per-app usage"> | <img src="docs/screenshots/limits.png" width="220" alt="Daily limits for selected apps"> |

| Apps | Settings | Preview lock |
|---|---|---|
| <img src="docs/screenshots/apps.png" width="220" alt="Installed apps picker with selected apps"> | <img src="docs/screenshots/settings.png" width="220" alt="Settings for theme, quiz difficulty, sleep schedule, and required access"> | <img src="docs/screenshots/lock.png" width="220" alt="Preview lock screen with German quiz and Quick peek options"> |

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Blocking:** Accessibility Service (detects the foreground app, re-checks every 10 s, recovers foreground state on reconnect) + full-screen lock activity; UsageStatsManager event stream for accurate daily usage
- **Friction:** quiz cooldown and try limits, a limited Quick peek, and a clearly labeled home override - you stay in control. No uninstall or disable blocking.
- **Quiz:** local question bank (JSON), 120 questions across A1 and A2 in three formats, with recency avoidance and spaced repetition for misses
- **Tests:** the decision logic (usage math, locking, quiz rounds, readiness, friction, unlocks, spaced repetition) is pure Kotlin and unit-tested; CI runs them on every push
- **Min SDK:** Android 10+ (target: latest)

## Design

The native UI uses the Centre Rail Reference direction: warm bone paper, iron-black text, restrained rubric red, fine rules, and a narrow annotation rail connecting usage values to app names and limits. Standard Material 3 navigation and controls keep the app familiar to use. The interface follows the system light or dark appearance and keeps all product data on-device.

- Home: daily use, remaining time, enforcement status, and selected apps in annotated rows
- Apps and Limits: searchable app selection and per-app daily allowances
- Stats: weekly app usage, under-limit streak, and German practice totals
- Quiz and lock: clear time-limit state, short German practice, and an always-visible override
- Sleep hours and home-screen widget remain available
- No ads, accounts, or network-dependent flows

## Install from CI

After a push build succeeds, download the `deutschlock-debug-apk` artifact from its run in the GitHub Actions tab. Two things to know:

- **Play Protect may warn** about the install. That is normal for any sideloaded APK that is not yet known to Google, especially one using an accessibility service; it is not a malware verdict. Use "Install anyway" if you trust this repo.
- The APK is signed with a committed **debug** key (`deutschlock-debug.keystore`, standard public credentials). The stable key means each new CI build installs as an update over the previous one. It is a test build, not a production release.

## Status

Version 1 code is complete and has been through two review passes (enforcement reliability, permission readiness, lock-state consistency, quiz depth and formats, test coverage). Builds run in CI on every push (GitHub Actions: unit tests, debug APK, and unsigned release APK, see the Actions tab). v0.1.0 was device-tested on a Samsung S24 Ultra; the findings are fixed in v0.2.0, which the device test confirmed. v1.3.0 includes the refreshed dashboard, stats, limited Quick peek access, and an About section. See [TODO.md](TODO.md) for the build plan.

## Build a release APK

Run `./gradlew assembleRelease` (Windows: `gradlew.bat assembleRelease`). The output is `app/build/outputs/apk/release/app-release-unsigned.apk`. A production signing key is not configured in this repository, so this artifact is unsigned and cannot be distributed as a signed store release.

## Build

1. Clone this repo and open it in Android Studio (Hedgehog or newer).
2. Use JDK 17. The Gradle wrapper (Gradle 8.9) is included, so `./gradlew` works out of the box.
3. Run `./gradlew assembleDebug` or install from Android Studio.
4. On the phone, grant Usage Access and enable the DeutschLock accessibility service when prompted in Android Settings.

## Distribution notes (for a future public release)

These do not matter for a privately installed APK, but they will for Google Play:

- **Accessibility API policy:** DeutschLock uses an accessibility service for app blocking, which is not an accessibility-tool use case. Play requires a prominent disclosure and justification for that, and approval is not guaranteed.
- **Broad package visibility:** the app picker uses `QUERY_ALL_PACKAGES`, which Play restricts; a release would need the declared justification or a narrower query.

## Workflow

Version 1 is built in phases. Each phase is pushed separately when done. See [TODO.md](TODO.md).
