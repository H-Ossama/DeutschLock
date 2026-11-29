# Liquid Glass Theme Playbook

Reusable brief for recreating the opt-in Liquid Glass appearance developed in DeutschLock. It records the full theme direction, controls, navbar, materials, and interaction lessons—not just the final zoom value. Adapt framework APIs and app-specific colors to each project while keeping the approved visual behavior.

## Reference direction

The visual references for this direction were SimpMusic's content-aware floating player/navigation surfaces and Apple's Liquid Glass guidance:

- [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
- [Apple: Adopting Liquid Glass](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass)
- [Liquid Glass tab bar reference](https://liquidglassdesign.com/blog/liquid-glass-tab-bar)

Treat these as material and behavior references. Preserve the target app's navigation destinations, content, accessibility, and existing theme option.

## Apple design principles applied

Apple's [adoption guidance](https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass) describes Liquid Glass as a distinct functional layer for navigation and controls, with content remaining the focus underneath. It recommends using standard platform controls, limiting custom glass backgrounds, using system colors with light/dark and contrast variants, and checking accessibility settings that reduce transparency or motion. It also calls for rounded, visually related control shapes, readable scrolling content beneath bars, and accessible labels for icon-only actions.

Apply those principles to the target platform rather than copying iOS APIs literally:

- Keep the glass effect concentrated on navigation and the controls that need it. Let page content remain mostly flat and readable; don't turn every card or row into a glass pane.
- Prefer platform button, switch, slider, segmented-choice, and text components. Tune their shared theme tokens instead of rebuilding each control as a custom graphic.
- Give controls a consistent rounded shape that relates to its containing capsule/surface. Let a slider thumb visibly become a brighter, slightly larger glass pill while it is being dragged, then return to its resting shape.
- Use system semantic colors with explicit light/dark and contrast treatment. Keep labels readable over scroll content and respect reduced-transparency/reduced-motion preferences where the platform exposes them.
- Use one coherent, semantic icon set and provide accessibility labels for icon-only actions. Keep section titles in normal title case in Liquid Glass mode.
- On iOS, prefer the system Liquid Glass APIs and standard controls so the OS can handle overlap, focus, material behavior, and accessibility adjustments. Custom effects belong only on controls without an equivalent system component.

## Overall theme

- Add Liquid Glass as a persistent, optional appearance alongside the app's existing light and dark themes.
- Give it its own dedicated settings section. Theme selection, AMOLED canvas, frost, and distortion should persist using the app's established settings mechanism.
- Keep the screen content visible behind glass. Build the surface from a live backdrop of the content beneath it so images, colors, and movement are reflected/refracted through the glass. Do not substitute a separate opaque bar or a generic blur panel.
- Use restraint: translucent surfaces, real background sampling, subtle edge highlights, vibrancy, and depth should create the material. Avoid stacking heavy blur, opaque fills, neon glow, or decorative shine that hides the page.
- Use a clean platform sans-serif typeface throughout the Liquid Glass appearance, including headings, labels, and controls. Preserve the app's existing typography in its other themes.
- Use a coherent, semantically correct native-feeling icon family. Match filled/outline weight and optical size across navbar destinations; do not mix unrelated glyph styles.
- Keep buttons, switches, sliders, and segmented choices consistent with the platform's current interface guidance: clear selected state, readable labels, restrained rounded forms, visible focus/touch feedback, and no extra decorative container around every control.
- Maintain legible text/status-bar contrast on light, dark, and AMOLED backgrounds. Use a soft blue accent for selected states and controls; do not create a transient white or sky-blue flash when touching a navbar item.

## Canvas colors and light behavior

The default Liquid Glass appearance is light. Turning on **AMOLED black** switches to a dark, pure-black variant; turning it off returns to light Liquid Glass, independent of the previously selected standard theme. The main screens and controls follow the user's iOS Settings reference; the floating navbar keeps its reflective glass treatment. Map these colors to the target project's tokens:

| Role | Reference value/behavior |
| --- | --- |
| AMOLED canvas | `#000000` |
| AMOLED grouped surface | `#1C1C1E` |
| Light canvas | `#F2F2F7` |
| Light grouped surface | `#FFFFFF` |
| Light divider | `#E5E5EA` |
| Default light action accent | `#007AFF` |
| AMOLED glass accent | `#A9C9FF` |
| Switch off track | `#8E8E93` |
| Switch on track | `#34C759` |
| Capsule tint | Dark `#000000` or light white, controlled by frost |

Use the light canvas as a quiet background and place related preferences, app rows, quiz choices, and summaries in white groups with 20–24 dp corners. Separate rows with one-pixel dividers. Keep secondary text muted but readable, controls system-sized, and actions blue. Switches are gray when off and green when on, with a white thumb. AMOLED uses a black canvas, charcoal groups, and dark-mode text and dividers. Status bar icon brightness follows the effective canvas brightness.

## Glass materials and settings

Provide a focused Liquid Glass settings group with three independently persisted options:

1. **AMOLED black** switch: true black canvas, with ambient canvas glow disabled.
2. **Frost level** slider, **Clear ↔ Frosted**, range 0–100. It controls blur and tint together; lower values show the content more sharply.
3. **Liquid distortion** slider, **Subtle ↔ Liquid**, range 0–100. It controls refraction strength separately from frost.

The reference defaults are frost `12` and distortion `68`, both on a 0–100 scale. These are starting defaults, not values to hard-code if the target app has an established preference system. Update values live and persist them.

For the reference Compose/backdrop implementation, effects are intentionally layered:

- Capsule backdrop: blur `2 + 30 × frost`, vibrancy, lens refraction height `22 + 10 × distortion`, amount `24 + 16 × distortion`, depth effect enabled, chromatic aberration only at distortion ≥86%, and a restrained edge highlight.
- Capsule tint alpha: `0.05 + 0.36 × frost` over the dark canvas color or white in light mode.
- Lens backdrop: blur `1 + 8 × frost`, vibrancy, refraction height `30 + 18 × distortion`, amount `28 + 24 × distortion`, depth effect enabled, and chromatic aberration only at distortion ≥86%.
- Keep the capsule border and lens edge bright but fine, fading from a more visible upper edge to a subtle lower edge. The lens can have a restrained glass highlight; avoid a colored touch sheen.

These formulas describe the tuned reference. If another framework uses different units, preserve the relative behavior: frost changes clarity, distortion changes bending, and neither makes the glass opaque.

## Floating navbar

- Use one floating capsule for the navbar, positioned above the system navigation area with enough separation to read as a lifted glass control. In the reference Compose layout it is 76dp tall, has 16dp horizontal outer margins, and sits 10dp above the navigation-bar inset; cap its width on large screens.
- Let the page scroll behind it. Add bottom content inset on every affected screen so the last row/action can scroll fully clear of the floating bar.
- Keep the capsule background as a live backdrop layer. Place the active lens and tab content as siblings above the capsule background; do not nest the lens inside the capsule's clipped layer.
- Use a separate pill-shaped lens per active/held destination, with readable icon and label. Keep its base bounds within its own tab slot and inside the capsule.
- Reference idle lens: exactly `1×`, one slot wide and 68dp tall inside the 76dp capsule. The selected item may use the stable blue selected accent, but its holder must not stay enlarged while idle.
- Reference press/drag lens: exactly `1.25×`. It grows beyond the navbar capsule while touched, including near the first and last destinations. On release or cancel, it returns to exactly `1×` with a spring.
- Do not clip the enlarged lens at the capsule's rounded edges or at the navbar's ends. Let the transformed pill draw outside the capsule while held.
- Use matching, semantically meaningful icons and labels for the target app's destinations. Keep icon size, label spacing, and selected/unselected contrast consistent.
- Remove unwanted default touch indication if it creates a white/sky-blue flash. Keep only the intentional selected accent and glass response.

## Navbar interaction and motion

- On touch down, immediately show the enlarged holder. It should not require a long hold or a large horizontal movement to become visible.
- During a horizontal drag, move the holder with the finger. Keep the movement continuous and fluid across destination boundaries; use modest spring lag and elastic resistance at the ends.
- Update the hover/preview destination under the holder while dragging, but switch the page only after finger release to the destination where the holder ended.
- A normal tap still selects its tab. On release/cancel, animate the holder to 1×; when idle it must remain inside the capsule.
- Do not switch pages on every tab crossed during a drag. Do not animate a second background flash behind the selected icon.
- Keep drag tracking out of composition/layout work: update the lens translation in a graphics/render layer and do not spring it toward the finger while the pointer is down. Move package-manager and usage-history queries off the UI thread so opening a destination can draw immediately.

## Buttons, switches, sliders, and countdowns

- Use platform button, switch, slider, and choice components styled through Liquid Glass color, shape, and type tokens. Buttons use the active theme accent and a short translucent press bloom; suppress the default touch flash when it conflicts with the glass feedback.
- Make switches semantic on/off controls with a slim capsule track: neutral gray while off and green while on. Use a small white thumb with a soft resting shadow. On touch/hold, stretch it into a short horizontal pill and bloom a restrained blue or green glow behind it; track direct horizontal drags 1:1 and settle at the nearest endpoint on release. Preserve tap and accessibility toggle behavior.
- Make sliders semantic value controls with a thin gray inactive track and blue active track. Use a small white thumb with a soft shadow; while held, widen the thumb into a pill and show a soft blue glow around it. Keep the glow in a fixed-size drawing layer so it does not change the slider's layout, and update values continuously with the finger.
- Apply the selected canvas, color roles, typography, and control shapes to every screen and secondary flow, including the lock/countdown and quiz screens. Do not leave one flow on the old standard-theme background while Liquid Glass is active.
- Keep timer/countdown data readable as content. Use the active typography and colors; reserve the strongest glass surface for the interactive control instead of turning every value into a decorative pane.

## Critical implementation lesson: visible overflow

In the reference Jetpack Compose implementation, `drawBackdrop` creates a graphics layer clipped to its supplied shape. A scale transform placed inside that layer gets clipped to the old bounds, making even a large scale value appear to do nothing.

- Render the capsule backdrop on a background-only sibling.
- Render the lens above it in a parent that does not clip to the capsule.
- Apply the lens scale transform outside its own clipped backdrop/material modifier.
- Keep the lens's unscaled layout within one tab slot and the capsule height. Then only the held `1.25×` transform protrudes.
- In other frameworks, find the equivalent clipping/compositing boundary and place the transform outside it.

## Copy-paste prompt for another project

```text
VISUAL DIRECTION
- Keep the floating navbar as a separate live-reflective glass surface; do not place it in an opaque holder or replace its backdrop with a generic blur panel.
- Style the screens like the user's iOS Settings reference: `#F2F2F7` light canvas, rounded white grouped surfaces, dark labels, fine `#E5E5EA` separators, and system-blue (`#007AFF`) actions. Use charcoal groups on the pure-black AMOLED canvas.
- Default Liquid Glass to light regardless of whether the standard app theme was previously Light or Dark. The optional AMOLED toggle switches to pure `#000000`; turning it off always returns to light Liquid Glass. Keep the standard Dark theme as its own choice.
- Use pale blue (`#A9C9FF`) for AMOLED actions. Switches use neutral gray (`#8E8E93`) off, green (`#34C759`) on, and a white thumb. Keep contrast readable. Avoid transient white or sky-blue touch flashes.
- Use the platform sans-serif font throughout Liquid Glass mode, including headings, labels, and controls; keep the app's existing typography in its other themes. Use one coherent native-feeling icon family with semantically correct icons for this app's destinations.
- Style buttons, switches, sliders, and choice controls with clear state, readable labels, restrained platform-appropriate shapes, and no unnecessary decorative wrappers. Follow current Apple Liquid Glass guidance when the target is iOS; translate the same visual principles appropriately on other platforms.

SETTINGS
- Add a dedicated Liquid Glass settings section, visible when this theme is active.
- Add an independently persisted AMOLED black switch.
- Add a 0–100 Clear-to-Frosted slider that adjusts backdrop blur/tint.
- Add a separate 0–100 Subtle-to-Liquid slider that adjusts refraction/distortion.
- Sensible starting values from the reference are frost 12 and distortion 68. Store and apply changes live using this app's existing preference system.

FLOATING NAVBAR
- Build one floating capsule-shaped glass navbar above the system navigation area, with screen content scrolling behind it and enough bottom inset that the last content can be scrolled fully clear.
- Give the capsule a live backdrop, vibrancy, restrained blur/tint, subtle refraction/depth, and a fine bright edge. Keep the effect transparent and content-aware.
- Put the selected/held pill lens above the capsule background as a separate sibling layer. Keep the lens pill-shaped, with readable icon and label. Use an app-appropriate consistent icon family.
- At rest, the lens is exactly 1×, one tab slot wide, and fully inside the capsule. It must not remain enlarged while idle.
- As soon as a tab is touched or dragged, scale the lens to exactly 1.25× so it visibly protrudes beyond the capsule, including at the first and last tabs. On release/cancel, spring it back to exactly 1×.
- A drag moves the lens continuously with the finger and has modest elastic resistance at either end. Preview the destination beneath the lens, but switch pages only when the finger is released, to the destination where the lens ended. A normal tap still selects its tab.
- Style buttons with the current Liquid Glass accent and a short glass bloom while pressed, with no default white/sky-blue flash.
- Use slim switches with a gray off track, green on track, and a small white thumb. On hold, grow the thumb into a pill and show a soft state-colored glow; track horizontal dragging 1:1 and settle to the nearest endpoint on release. Keep tap and accessibility toggling functional.
- Use a thin gray slider track with blue active fill and a small white thumb. While held, widen the thumb into a pill with a soft blue glow; keep values linked continuously to the finger and return the thumb to its compact resting shape on release.
- Apply the light/AMOLED colors, sans typography, rounded controls, and backdrop to every screen, dialog, and lock/countdown flow.
- Remove default touch indication if it causes a white/sky-blue flash. Do not add a separate colored hover sheen.

CLIPPING REQUIREMENT
- In Compose, drawBackdrop creates a clipped graphics layer. Keep the capsule's clipped backdrop on a background-only sibling; do not put the enlarging lens inside it.
- Apply the lens scale transform outside the lens's own clipped backdrop/material layer. Otherwise even a 5× value can appear unchanged because the zoom is clipped to the original bounds.
- Keep the lens's unscaled layout bounds inside one tab slot and the capsule height so only its active 1.25× transform extends outside. In other frameworks, identify and move outside the equivalent clipping boundary.

MATERIAL TUNING
- If using Kyant Backdrop in Jetpack Compose, use the reference tuning as a starting point: capsule blur `2 + 30 × frost`, vibrancy, lens height `22 + 10 × distortion`, amount `24 + 16 × distortion`, depth enabled; lens blur `1 + 8 × frost`, vibrancy, lens height `30 + 18 × distortion`, amount `28 + 24 × distortion`, depth enabled. Enable chromatic aberration only at very high distortion (about 86%+).
- Tint the capsule lightly with frost: alpha `0.05 + 0.36 × frost`, over the dark canvas color or white in light mode. Use a restrained fading bright edge and subtle lens highlight. Adapt units in other frameworks while preserving independent clarity and distortion controls.

Implement the complete theme and settings, not just the navbar. Build the app to verify compilation. Do not capture screenshots or record the app for testing; I will review it and give visual feedback.
```
