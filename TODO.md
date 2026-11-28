# DeutschLock - Build plan

Version 1 is built phase by phase. Each phase gets its own push.

## Phase 1 - Project setup
- [x] Create Android Studio project (Kotlin, Jetpack Compose, Material 3)
- [x] Basic app skeleton: home screen with placeholder list
- [x] Dark theme matching the design (calm, minimal)

## Phase 2 - App selection and usage tracking
- [x] List installed apps, let user pick which to block
- [x] UsageStatsManager: track daily usage time per blocked app
- [x] Settings screen: daily time limit per app
- [x] Home screen: live timer per app, green to red

## Phase 3 - Lock screen
- [x] Accessibility Service to detect when a blocked app opens
- [x] Full-screen lock overlay when the daily limit is reached
- [x] Lock screen shows remaining unlock path (quiz button)

## Phase 4 - German quiz
- [x] Question bank (JSON): starter set of A1/A2 questions
- [x] Quiz screen: one question per screen, 3 answer buttons, green/red feedback
- [x] Scoring: 5 questions, 4 correct = pass
- [x] Pass = 15 extra minutes, then automatic re-lock
- [x] Fail = locked, new quiz after 10 minutes

## Phase 5 - Friction and polish
- [x] Quiz cooldown after failed attempts and a limit on quiz tries
- [x] Clearly labeled override so the user stays in control (no uninstall or disable blocking)
- [x] Handle reboot and service restart
- [ ] Final test on Samsung S24 Ultra

## Review pass 1 (post-v1 hardening)
- [x] Periodic enforcement: re-check the foreground app every 30 s
- [x] Home shows accessibility-service status next to usage access
- [x] LockActivity handles onNewIntent (singleTask reuse)
- [x] Home usage numbers refresh every 30 s while visible
- [x] Usage counting via raw usage events (current session included)
- [x] App picker labels system apps and warns when one is selected
- [x] Quiz difficulty: A1 / A2 / Mixed selector on Home
- [x] Removed empty boot receiver and its permission
- [x] Unit tests for friction and unlock math; CI builds + tests on every push

## Review pass 2 (learning value + deeper tests)
- [x] New question formats: fill in the blank and build-the-sentence word order (tap the chips)
- [x] Question bank grown to 120 (60 A1 + 60 A2) with difficulty tags, spread across each round
- [x] Anti-predictability: recent questions excluded, answers shuffled
- [x] Spaced repetition: missed questions return until answered right twice
- [x] Tests for usage-event math and midnight boundaries
- [x] Tests for locking decisions across multiple blocked apps
- [x] Tests for quiz rounds, scoring, shuffling and spaced repetition
- [x] Tests for permission readiness and accessibility-service parsing
- [ ] Device test still pending (Samsung S24 Ultra)

## Device-test pass (v0.2.0, from S24 Ultra testing)
- [x] Fix word-order quiz empty word pool (pool now comes from the bank's "words" field; test uses the real JSON shape)
- [x] Validate question bank on load (no malformed question can dead-end a quiz)
- [x] Fix stale foreground package in the lock service (no lock interrupting the quiz) + recover foreground on service reconnect
- [x] Enforcement interval 30 s to 10 s
- [x] App picker: icons, search, filters (All / Installed / System / Selected), clearer selection
- [x] Home: icons, no negative remaining time, uncapped over-limit percent, clear locked / unlocked wording
- [x] Limits: bigger steppers with min / max feedback, icons, usage context
- [x] Quiz: scroll fallback, Check contrast, Clear action for word order
- [x] Stable committed debug key so CI APKs update cleanly (v0.1.0 installed fresh, so uninstall it first)
- [ ] Re-test on Samsung S24 Ultra

## Version 2 (v0.3.0)
- [x] Stats screen: weekly per-app bar charts, under-limit streak, quiz lifetime stats
- [x] Sleep mode: nightly full block, no quizzes, editable window
- [x] Home-screen widget
- [ ] Device test on Samsung S24 Ultra

## Later
- [ ] Quiz level B1
- [ ] Long-term spaced repetition scheduling (days, not just rounds)
