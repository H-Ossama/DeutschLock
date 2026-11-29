---
name: DeutschLock
description: A calm, annotated Android utility for balanced app use and German practice.
world: "Centre Rail Reference"
colors:
  paper-ground: "#F3EEE3"
  paper-surface: "#FBF8F1"
  paper-inset: "#EEE7D8"
  ink: "#1A1A1A"
  slate-ink: "#5E5B55"
  ash-rule: "#B7B7B7"
  rubric-vermilion: "#C23A2A"
  vermilion-wash: "#EAD0C9"
  vermilion-ink: "#42150F"
  success-green: "#426B4C"
  warning-ochre: "#8A5413"
  danger-red: "#B3261E"
  dark-ground: "#1C1A17"
  dark-surface: "#25221E"
  dark-inset: "#37332E"
  dark-ink: "#F3EEE3"
  dark-muted: "#CEC6BB"
  dark-rule: "#81796F"
  dark-vermilion: "#FF8876"
  dark-vermilion-wash: "#70291F"
  dark-success: "#8AC793"
  dark-warning: "#FFC66E"
  dark-danger: "#FFB4A9"
typography:
  display:
    fontFamily: "serif"
  headline:
    fontFamily: "serif"
  title:
    fontFamily: "serif"
  body:
    fontFamily: "sans-serif"
  label:
    fontFamily: "sans-serif"
rounded:
  small: "8px"
  medium: "12px"
spacing:
  xs: "4dp"
  sm: "8dp"
  row: "12dp"
  md: "16dp"
  section: "24dp"
  screen: "22dp"
components:
  action-primary:
    backgroundColor: "{colors.rubric-vermilion}"
    textColor: "#FFFFFF"
    rounded: "{rounded.medium}"
  action-outline:
    backgroundColor: "{colors.paper-surface}"
    textColor: "{colors.rubric-vermilion}"
    rounded: "{rounded.small}"
  section-rule:
    backgroundColor: "{colors.ash-rule}"
    height: "1dp"
  annotation-rail:
    backgroundColor: "{colors.rubric-vermilion}"
    width: "1dp"
---

# Design System: DeutschLock

## Overview

**Creative North Star: "Centre Rail Reference"**

DeutschLock turns app use into an annotated daily measure. Warm paper and iron ink in light mode, with their charcoal and parchment counterparts in dark mode, give the Android utility a quiet editorial character. Serif screen and display headings sit above familiar Material 3 controls; numbered labels, hairlines, and a narrow vermilion rail connect each value to its app, limit, or state.

The interface stays calm and explicit about user control. Today leads with used and remaining time, blocking readiness, and each selected app's use against its limit. It keeps direct actions for app selection, limit editing, lock preview, German quiz level, quiet hours, and weekly stats in one scrollable view. Apps and Limits support app selection and adjustment; Stats records weekly use and quiz practice; Settings contains quiz level, quiet hours, required access, and local privacy information. Use the selected Centre Rail Reference world and its seed provenance as durable identity guidance.

**Key Characteristics:**
- Warm paper and charcoal role pairs with high-contrast ink.
- Serif display and heading roles with Android sans-serif body and controls.
- Restrained vermilion rails, numbered labels, and fine rules.
- Familiar Material 3 controls and navigation carry interaction.

## Colors

The theme resolves these palette roles through separate light and dark Material 3 schemes. Use active scheme roles so paper, ink, accents, and status remain paired when system appearance changes.

### Primary
- **Rubric Vermilion** `{colors.rubric-vermilion}` is the light theme primary for emphasis, selected controls, and annotation. Dark mode uses **Light Vermilion** `{colors.dark-vermilion}`.
- **Vermilion Wash** `{colors.vermilion-wash}` and **Vermilion Ink** `{colors.vermilion-ink}` support light selected containers; the dark scheme uses **Dark Vermilion Wash** `{colors.dark-vermilion-wash}`.

### Secondary
- **Slate Secondary Ink** `{colors.slate-ink}` supports light-mode secondary content; **Dark Slate** `{colors.dark-muted}` serves that role in dark mode.
- **Measured Green** `{colors.success-green}`, **Quiet Ochre** `{colors.warning-ochre}`, and **Status Red** `{colors.danger-red}` carry success, readiness, and limit states. Dark mode uses their pale counterparts.

### Neutral
- **Bone Paper Ground** `{colors.paper-ground}`, **Soft Paper Surface** `{colors.paper-surface}`, and **Paper Inset** `{colors.paper-inset}` define the light scheme. **Night Ground** `{colors.dark-ground}`, **Charcoal Surface** `{colors.dark-surface}`, and **Dark Inset** `{colors.dark-inset}` define dark surfaces.
- **Iron Ink** `{colors.ink}` and **Paper Text** `{colors.dark-ink}` carry primary text. **Ash Rule** `{colors.ash-rule}` and **Night Rule** `{colors.dark-rule}` define outlines and dividers.

**The Role Pairing Rule.** Resolve text, surface, accent, and status from the active Material scheme; never carry light paper values into dark surfaces.

## Typography

Display, headline, and the largest title role use the platform serif family. Material 3's remaining title, body, and label styles keep the Android sans default for controls and supporting copy. Preserve the Material type scale and system font scaling. Ruling labels use uppercase sans text with tracked numerals and section names.

## Layout

Screens use a single-column scroll flow with 22–24dp horizontal insets. Today starts with a compact date header, a direct used/remaining measure, and blocking readiness; selected apps pair each app's used/limit numbers with a status and progress mark. App rows open that app's controls, while explicit actions open app selection, lock preview, and weekly stats. German practice and sleep controls follow the daily app list. The app picker combines search, horizontally scrolling filters, selected count, and an app list; system apps are marked and require confirmation before adding. Selected system apps remain removable from the Selected filter. Limits presents each app's usage, daily allowance, and advance-warning status; selecting a row opens its control sheet. Settings stacks quiet-hour steppers on compact widths.

Navigation has five destinations—Today, Apps, Limits, Stats, Settings—with the compact navigation bar or expanded navigation rail selected by available width. Preserve vertical scrolling and adaptive text sizing.

Compact navigation uses one shared surface with a hairline across its top. Keep every destination icon and label visible; show the current destination in vermilion with a short animated underline instead of a filled icon pill. The expanded navigation rail uses the same surface and selected-color treatment.

Stats opens with a compact seven-day overview, followed by daily app use and German practice. One day selection drives both app usage and quiz results. Each app row pairs its used time with its daily allowance and remaining time or overage. The quiz chart labels correct answers and questions to review, and the recent-answer list expands on request.

## Elevation & Depth

The system is mostly flat. Material surface roles provide the tonal grouping; hairlines and rails define structure. Avoid decorative shadows on data rows and section breaks.

### Liquid Glass appearance (opt-in)

Settings offers an iOS-inspired Liquid Glass appearance alongside the existing light and dark themes. Liquid Glass defaults to a light canvas regardless of the previously selected standard theme; its AMOLED toggle switches to pure black and returns to light glass when turned off. Compact bottom navigation floats above the screen in its own capsule, with a captured backdrop, adjustable blur/tint, color vibrancy, refraction, a bright edge, and a spring-driven selected lens. The lens is 1× and fits inside the capsule at rest; pressing or dragging grows it to 1.25× so it can protrude beyond the capsule, then it returns to 1× on release. It follows horizontal drags with slight liquid lag and elastic edges, previews the tab beneath the finger, and opens that page on release. Keep the capsule backdrop and lens in separate layers, and apply the lens transform outside its clipped backdrop layer so the zoom remains visible. Do not show a white or sky-blue default press flash. A separate Liquid distortion slider controls how strongly the lens bends the backdrop. Keep the content scrolling beneath the bar, with a trailing scroll inset that lets the last rows clear the floating bar. Liquid Glass settings include an AMOLED-black canvas and a Clear-to-Frosted slider, defaulting near Clear. Keep labels readable over changing content; AMOLED mode uses a dark text/status pairing. Glass typography uses the platform sans-serif family while standard themes preserve the existing serif-led brand typography. The glass appearance uses Kyant Backdrop (`io.github.kyant0:backdrop:1.0.6`, Apache-2.0).

The user's iOS Settings reference also defines the page and control language: use a soft `#F2F2F7` light canvas, white grouped option surfaces with generous rounded corners, thin `#E5E5EA` dividers, dark primary labels, and subdued secondary labels. Use system blue (`#007AFF`) for actions and selections. Switches use a neutral gray track when off, a green `#34C759` track when on, and a white thumb; while held, the thumb stretches into a pill and blooms a soft state-colored glow. Sliders use a fine gray track with a blue active segment; their white thumb stretches into a pill and blooms blue while held. Keep both controls directly draggable and return them to their compact resting shape after release. AMOLED uses a black canvas and charcoal groups with the corresponding light text roles. Keep these grouped surfaces on settings, lists, quiz choices, and summaries, while the floating navbar remains the reflective glass surface.

For the portable implementation notes and a copy-paste prompt for other projects, see [docs/LIQUID_GLASS_PLAYBOOK.md](docs/LIQUID_GLASS_PLAYBOOK.md).

## Shapes

Material 3 supplies control shapes. Small app icon wells use the small theme shape; compact controls and chips retain the native theme's gently rounded corners. Rails and dividers stay straight and one dp wide. App-control sheet actions retain 48dp touch targets.

## Components

- **Primary and outlined actions:** use native Material filled, outlined, and text buttons. The Today Test lock action opens the lock and quiz preview without changing live app selection or enforcement state.
- **Lock screen Quick peek:** keep the German quiz as the primary action and show Quick peek as a secondary outlined action. State the five-minute duration, remaining daily uses, and two-hour wait clearly; hide Quick peek during quiet hours and in preview mode.
- **App picker:** show launcher apps with icon, name, checkbox, search, and All / Installed / System / Selected filter chips. Mark system apps; ask for confirmation before adding one, explain possible core-feature impact, and provide removal through the Selected filter.
- **Per-app controls:** tapping an app on Today or Limits opens a partial-height Material 3 modal sheet. The sheet follows the supplied iOS timer-edit reference with a two-column snapping duration wheel, graphite grouped rows, a rounded close action, and a warm save action. Dragging downward dismisses without saving; the check action commits the draft. It edits the daily allowance, blocking toggle, and optional advance notification lead time. The warning is sent locally at most once per app each day, and the Android notification permission is requested only when the user enables it.
- **Limits list:** rows show use, daily allowance, and advance-warning status; tap a row to edit its controls in the sheet. When there are no or one selected apps, keep the low-count Choose apps action visible.
- **Quiz chips and sleep switch:** use Material FilterChip for A1, A2, and Mixed. Pair the sleep switch with its state and show From/Until time steppers only when enabled.
- **Permission rows:** show Usage access and App blocking with concise readiness text and Set up or Manage actions. Today also places the matching setup action beside the status it resolves.
- **Usage measure:** pair aggregate used time with total allowance and remaining minutes. Keep selected-app rows aligned across the narrow rail, with state and used/limit minutes together.
- **Weekly stats:** keep the seven-day overview compact. The selected date controls a clear per-app list with used time, daily allowance, remaining time or overage, plus a labeled correct/review quiz trend.
- **Stats motion:** animate the selected-day tint, transition the daily summary, and move app and quiz bars to their new values. Keep these short and respect Android's animator setting; expanding recent answers uses a brief fade and vertical reveal.
- **Today motion:** ease the daily usage mark as measurements refresh, transition blocking readiness and app status as they change, reveal setup guidance when access is missing, and expand quiet-hour steppers when enabled. Keep motion brief and respect Android's animator setting.
- **Navigation and annotations:** retain the five Material destinations. One-dp hairlines, a vermilion vertical rail, and numbered uppercase Ruling Labels are the recurring custom primitives.

## Do's and Don'ts

### Do:
- **Do** pair every usage number with its app, limit, or state.
- **Do** use numbered labels, fine rules, and the vermilion rail as restrained annotations.
- **Do** keep Material 3 navigation and controls familiar and accessible.
- **Do** explain system-app risk before selection and keep selected system apps removable.
- **Do** keep permission setup close to the status it resolves and preserve the direct lock preview.
- **Do** maintain distinct light and dark role pairings and readable adaptive text.

### Don't:
- **Don't** let document ornament replace or obscure a native control.
- **Don't** use vermilion as a large decorative field.
- **Don't** make blocking feel punitive or hide the user's control.
- **Don't** imply network storage or capabilities beyond the on-device product.
