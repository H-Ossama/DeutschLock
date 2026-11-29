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
- Keep live backdrop sampling and refraction concentrated in the floating navbar and its selected lens. Screen content stays readable on flat, grouped surfaces; do not put a generic opaque holder behind the navbar.
- Follow the user's iOS Settings references for pages and controls: a light gray canvas, white grouped option surfaces, fine row dividers, dark labels, blue actions, compact gray/green switches, and thin blue-progress sliders.
- Use restraint: translucent reflections, vibrancy, restrained blur, and depth create the navbar material. Avoid heavy blur, opaque fills, neon glow, or decorative shine that hides content.
- Use the platform sans-serif typeface throughout the Liquid Glass appearance, including page headings, section labels, buttons, and controls. Preserve the app's existing typeface and style in other themes.
- Use one coherent, semantically correct icon family. In DeutschLock the Liquid Glass navbar uses the rounded Home, Apps, Tune, BarChart, and Settings icons; preserve the destination meanings and use an equivalent consistent family in other apps.
- Use platform button, switch, slider, and choice components wherever possible. Tune their shared colors and shapes; use custom drawing only for the pressed bloom and the final slider/switch thumb visuals.
- Maintain readable contrast and system-bar icon brightness on light and AMOLED canvases. Do not add a white or sky-blue flash behind navbar destinations; button press feedback is a separate, intentional accent-colored bloom.

## Canvas colors and light behavior

The default Liquid Glass appearance is light. Turning on **AMOLED black** switches to a dark, pure-black variant; turning it off returns to light Liquid Glass, independent of the previously selected standard theme. The main screens and controls follow the user's iOS Settings reference; the floating navbar keeps its reflective glass treatment. Map these colors to the target project's tokens:

| Role | Reference value/behavior |
| --- | --- |
| AMOLED canvas | `#000000` |
| AMOLED grouped surface | `#1C1C1E` |
| AMOLED inset surface | `#2C2C2E` |
| AMOLED divider | `#38383A` |
| AMOLED secondary label | `#AEAEB2` |
| Light canvas | `#F2F2F7` |
| Light grouped surface | `#FFFFFF` |
| Light divider | `#E5E5EA` |
| Light secondary label | `#636366` |
| Default light action accent | `#007AFF` |
| AMOLED action accent | `#A9C9FF` |
| Switch off track (Liquid Glass) | `#D1D1D6` |
| Switch on track | `#34C759` |
| Capsule tint | Dark `#000000` or light white, controlled by frost |

Use the light canvas as a quiet background and place related preferences, app rows, quiz choices, summaries, and the lock prompt in white groups with 20–24 dp corners. Separate rows with one-pixel dividers. Keep secondary text muted but readable, controls system-sized, and actions blue. Switches use a pale neutral gray track when off and green when on, with a white thumb. AMOLED uses a black canvas, charcoal groups, and dark-mode text and dividers. Status-bar icon brightness follows the effective canvas brightness. The iOS accessibility screenshot's green selected switch is the state-color reference; keep app brand accents for actions and slider progress.

In Liquid Glass mode, remove the Centre Rail numbered/uppercase treatment: show concise, title-case section labels like native settings screens. Apply these tokens only to Liquid Glass, so selecting standard Light or Dark keeps the app's existing visual identity.

## Typography, buttons, and grouped surfaces

- Use `FontFamily.SansSerif` (the platform system sans) across every Material typography role in Liquid Glass mode. Keep the Material type scale and system font scaling; use bold display/headline, semibold medium headings, and normal-weight body/control labels. Do not load a custom font for this theme.
- Light action text, selected controls, and slider progress use system blue `#007AFF`; AMOLED uses pale blue `#A9C9FF`. Primary text is `#1C1C1E` / `#F5F5F7`; secondary text is `#636366` / `#AEAEB2`.
- Use Material 3 filled, outlined, and text buttons. Their container/text colors resolve from the active theme; avoid extra decorative wrappers around every button.
- On a button press, show an immediate accent-colored radial bloom from the touch point and a fine translucent white edge. Suppress the default Material indication if it creates a second white/sky-blue flash. This button bloom must not be copied to the navbar's selected/pressed state.
- Use Liquid Glass shape roles: 8 dp extra-small, 12 dp small, 16 dp medium, 22 dp large, and 28 dp extra-large. Group related settings and rows in flat white or charcoal panels, with 16 dp horizontal inner padding and fine separators. Do not put each label/control pair in its own nested card.
- Shared Liquid Glass groups are used in Settings, app and limit lists, Today summaries/app rows, Stats summaries, quiz choices/questions, and the lock/countdown flow. Keep chart and content regions legible; the navbar is the distinct live-reflective material.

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
- Make switches semantic on/off controls using a 58×44dp touch target and a 52×30dp capsule track. Use `#D1D1D6` off and `#34C759` on in light mode, with a 24×24dp white thumb and subtle 2dp shadow. On touch/hold, stretch the thumb to 34×22dp and bloom a restrained state-colored glow behind it (24dp at rest, 40dp while held). Move direct horizontal drags 1:1 and settle to the nearest endpoint on release. Preserve tap-through-track and accessibility toggle behavior; use the standard platform switch unchanged in non-Liquid-Glass themes.
- Make sliders semantic value controls, retaining platform interaction and accessibility behavior. Use a 2dp track, system-blue active segment, and `#D1D1D6` inactive track in light mode (`#48484A` inactive in AMOLED). The resting thumb is a measured 20dp white circle with a fine `#E5E5EA` outline and 2dp shadow. While pressed or dragged, scale its drawing to 1.7× (about a 34×20dp pill) and draw a soft blue radial glow behind it (24dp radius, alpha about .34/.14/transparent); do not change its measured layout footprint. Track the finger continuously and return to 20dp on release. Preserve the existing slider appearance in non-Liquid-Glass themes.
- Apply the selected canvas, color roles, typography, and control shapes to every screen and secondary flow, including the lock/countdown and quiz screens. Do not leave one flow on the old standard-theme background while Liquid Glass is active.
- Keep timer/countdown data readable as content. Use the active typography and colors; reserve the strongest glass surface for the interactive control instead of turning every value into a decorative pane.

The supplied iOS Settings and Sound Settings images define the control language: system-sized controls, compact neutral/green switches, and a thin gray rail with blue progress. The button press bloom is separate from the subtler switch/slider thumb glows. Avoid adding a blue/white hover fill behind navbar tabs.

### Platform implementation lessons

- In the reference Compose implementation, switches use `toggleable(Role.Switch)` semantics and custom thumb drawing; sliders retain Material3 `Slider` semantics and use a custom `SliderDefaults.Track`. Keep touch targets larger than the visible track/thumb.
- A slider's visible thumb scales in its drawing layer while retaining a fixed 20dp measured footprint. An oversized measured slot made the control look wrong and distorted the track proportions.
- Do not attach additional live `drawBackdrop` samplers to individual switches or sliders. In this app, adding per-control backdrop samplers was followed by a native RenderThread stack overflow/SIGSEGV at startup; removing those samplers restored startup. Keep live sampling on the navbar and use lightweight Canvas/graphics-layer gradients and shadows for control feedback.
- Keep theme changes scoped: standard Light/Dark retain their established colors, typography, and control styling; Liquid Glass resolves its own light/AMOLED palettes. Disabling AMOLED always returns Liquid Glass to its default light palette.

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
- Use pale blue (`#A9C9FF`) for AMOLED actions. Switches use `#D1D1D6` off, green (`#34C759`) on, and a white thumb. Sliders use a thin gray track with blue progress and a 20dp white thumb. Keep contrast readable. Avoid transient white or sky-blue touch flashes.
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
- Use slim switches with a 52×30dp track (`#D1D1D6` off, `#34C759` on) and a 24×24dp white thumb with a 2dp shadow. On hold, grow the drawn thumb to 34×22dp and show a soft state-colored glow; track horizontal dragging 1:1 and settle to the nearest endpoint on release. Keep the 58×44dp target, tap, and accessibility toggling functional.
- Use a 2dp slider track (`#D1D1D6` inactive, system blue active) and a 20dp white thumb with fine outline and 2dp shadow. While held, scale the drawn thumb to 1.7× (about 34×20dp) with a soft blue radial glow; preserve its measured 20dp footprint, track values continuously to the finger, and return the thumb to its compact resting shape on release. Keep the regular platform slider in other themes.
- Apply the light/AMOLED colors, sans typography, rounded controls, and backdrop to every screen, dialog, and lock/countdown flow.
- Remove default touch indication if it causes a white/sky-blue flash. Do not add a separate colored hover sheen.

CLIPPING REQUIREMENT
- In Compose, drawBackdrop creates a clipped graphics layer. Keep the capsule's clipped backdrop on a background-only sibling; do not put the enlarging lens inside it.
- Apply the lens scale transform outside the lens's own clipped backdrop/material layer. Otherwise even a 5× value can appear unchanged because the zoom is clipped to the original bounds.
- Keep the lens's unscaled layout bounds inside one tab slot and the capsule height so only its active 1.25× transform extends outside. In other frameworks, identify and move outside the equivalent clipping boundary.

MATERIAL TUNING
- If using Kyant Backdrop in Jetpack Compose, use the reference tuning as a starting point: capsule blur `2 + 30 × frost`, vibrancy, lens height `22 + 10 × distortion`, amount `24 + 16 × distortion`, depth enabled; lens blur `1 + 8 × frost`, vibrancy, lens height `30 + 18 × distortion`, amount `28 + 24 × distortion`, depth enabled. Enable chromatic aberration only at very high distortion (about 86%+).
- Tint the capsule lightly with frost: alpha `0.05 + 0.36 × frost`, over the dark canvas color or white in light mode. Use a restrained fading bright edge and subtle lens highlight. Adapt units in other frameworks while preserving independent clarity and distortion controls.

Implement the complete theme and settings, not just the navbar. Keep live backdrop sampling on the navbar; do not add per-control backdrop samplers. Build the app to verify compilation. Do not capture screenshots or record the app for testing; I will review it and give visual feedback.
```
