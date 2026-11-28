---
version: 1
slug: "java-com-deutschlock-app-mainactivity-kt-92dc1ff2"
primary_target: "app/src/main/java/com/deutschlock/app/MainActivity.kt"
related_targets: []
---

Scope: DeutschLock's full native Android application; Operate surface.

Audience: people balancing selected app use with intentional German practice.
Task: check today's usage and blocking health, change selected apps and daily limits, review history, tune sleep hours and quiz level, preview the lock and quiz flow, and manage setup in Settings.
Constraints: preserve all existing behavior, plain language, Android Material 3 navigation and controls, accessibility permissions and override, local-only storage, adaptive text sizes, and existing product claims. Do not add accounts or internet-dependent flows.

## Direction contract

THESIS: Show daily use as an annotated measure that connects every number to the app, its limit, and its state. Keep a familiar Android utility beneath the visual language.

OWN-WORLD: Centre Rail Reference, adapted to native screens: bone paper ground (#F3EEE3), iron-black ink (#1A1A1A), slate secondary ink (#6B6B6B), ash dividers (#B7B7B7), rubric vermilion (#C23A2A). Use restrained full-page paper fields, serif display headings, readable Android sans controls and body, one-pixel rules, numbered margin labels, brackets and a narrow vermilion annotation rail as the signature. Material 3 owns navigation and controls; no literal document apparatus replaces a control.

STORY: Users understand total use, remaining time, each selected app's limit, and whether blocking is active. They can adjust the apps and limits, see weekly patterns, set sleep hours, choose quiz level, and override blocking whenever they need to.

FIRST VIEWPORT: Today opens with a clear top app bar and a compact enforcement status. A prominent daily time measure sits above a paired app list; each row aligns name and status on one side of a fine central red rail and used/limit numerals on the other. Native bottom navigation opens Today, Apps, Limits, Stats, and Settings. Today includes a direct lock preview. Settings gathers quiz level, sleep hours, and access controls; permission actions also sit directly with the Home status they resolve.

FORM: Centre Rail Reference was selected from the dealt challengers despite its declined verdict; honor the user's choice. Operate mode limits its contribution to type, palette, density and its annotated rail. seed:e3d36560280ae43a.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
