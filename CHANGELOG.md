# Changelog

All notable changes to Aetherium are listed here. The format follows [Keep a Changelog](https://keepachangelog.com),
and versions follow [Semantic Versioning](https://semver.org).

## [Unreleased]

## [0.1.4] - 2026-12-01

Translations into 12 languages, Sodium 0.9.3 and newer, and fixes for playing next to Polydium (OneClient).

### Added

- Translations: Simplified Chinese, Traditional Chinese, Japanese, Korean, Russian, Ukrainian, German, French,
  Spanish, Brazilian Portuguese, Italian and Polish ([#25](https://github.com/SpaceBod/aetherium/issues/25)).
  They follow the game's language setting.
- The mod's description in the mods list is translated too (Fabric's Mod Menu and NeoForge's Mods screen).
- `scripts/check_lang.py` checks every language file against `en_us.json`: same keys, same placeholders.

### Changed

- The Aetherium settings screen and the zoom readout take all of their text from the language files; before, it
  was written into the code in English, so it could not be translated.

### Fixed

- Sodium 0.9.3 and newer work: loading a world crashed the game
  ([#27](https://github.com/SpaceBod/aetherium/issues/27), [#31](https://github.com/SpaceBod/aetherium/issues/31)).
  Sodium 0.9.2 keeps working.
- With a shader pack on, the game no longer crashes with "Can't use a closed render pass" next to a mod that restarts
  the world's render pass between terrain and entities ([#29](https://github.com/SpaceBod/aetherium/issues/29)).
- With a shader pack on next to Polydium (OneClient), first person no longer shows the inside of the player's head while
  another player or a player head is in view ([#29](https://github.com/SpaceBod/aetherium/issues/29)).
- Unlit caves and rooms are dark with packs that trace light through the blocks around the camera (IterationRP): full
  blocks were missing from the pack's voxels, so light from lava and lamps elsewhere came through the walls
  ([#30](https://github.com/SpaceBod/aetherium/issues/30)).

## [0.1.3] - 2026-11-10

A patch release: the block-breaking crack shows with Photon 1.4.

### Fixed

- The block-breaking crack shows with Photon 1.4, on solid blocks and on glass
  ([#23](https://github.com/SpaceBod/aetherium/issues/23)).
- Photon 1.3b, Complementary and BSL keep drawing their crack as before.

## [0.1.2] - 2026-11-08

A compatibility release: block outlines, hitboxes and chunk borders with Mellow and BSL, glowing end crystals with
Complementary and Euphoria Patches, and a round of shader pack fixes from contributors (Alpha Piscium, IterationRP,
SEUS, Rethinking Voxels and more).

### Fixed

- Block outlines, entity hitboxes and chunk borders show with packs that have no `gbuffers_line` program and draw
  lines with `gbuffers_basic` (Mellow, BSL): those lines are widened on screen instead of drawing with no width.
  A pack's own `gbuffers_line` still widens its lines itself.
- Entity, block-entity and item ids above 32767 from a pack's id maps reached the shaders as negative numbers, so
  anything a pack keys on them did nothing: end crystals and iron golem eyes did not glow with Complementary and
  Euphoria Patches, whose entity ids start at 50000. Ids now carry their full 16-bit range, up to 65535.
- Compute shaders are included when checking which depth textures a pack reads. Opaque shadow and no-hand depth
  copies are no longer skipped for compute-only readers, restoring sunlight and light shafts in Alpha Piscium.
- Full-screen shaders accept explicit position and UV inputs alongside legacy built-ins, restoring IterationRP's
  post-processing instead of leaving those inputs unbound.
- Store-only compute programs with compatible normalized image declarations use the floating-point target's
  format, preserving numeric values and preventing IterationRP's white screen.
- Shadow colour textures used only as compute images are allocated even without render attachments, restoring
  Rethinking Voxels' water waves.
- Default shadow draw buffers include shadowcolor1 only when the fragment shader exposes a second output,
  retaining SEUS's voxel lighting without reserving an unused target.
- Geometry stage inputs and outputs use separate location ranges, avoiding excessive geometry output locations
  and device loss with SEUS PTGI HRR 3. Integer varyings carry matching flat interpolation in every stage.
- Alternating anisotropic terrain and ordinary entity draws reuse their albedo samplers instead of accumulating
  retired Vulkan samplers until a pack unloads, preventing sampler exhaustion with anisotropic texture filtering.
- Copies of vanilla render pipelines made by cosmetic mods retain their shader-pack entity and shadow programs,
  preventing Essential's translucent cosmetics from falling back to unencoded vanilla output. Unmatched pipeline
  lookups are cached instead of scanning the registered pipelines on every draw.

### Also fixed

- The active shader-pack choice is cached instead of reading and parsing the config during terrain mesh checks on
  every frame, including while shaders are off. Saved changes update it immediately; opening the pack screen or
  explicitly reloading picks up external config edits. A malformed config is reported once instead of on every frame.
- Compute programs that run at the start of a frame or of the shadow pass (`setup` and `shadow`) see that frame's
  camera and shadow matrices and custom uniforms instead of the previous frame's. With the shadow cache on, a frame
  whose shadow compute reads the shadow matrices no longer keeps the previous light angle in them for the whole frame.
- Polytone uses vanilla leads while a shader pack is active, matching its Iris fallback and preventing rainbow leads
  with packs that encode their material buffers. Its textured leads still work without a shader pack.
- Shader interface blocks are split into individual varyings before Minecraft builds Vulkan pipelines, preventing
  compositing and world programs in packs such as Emanrux and Eclipse from failing with a struct interface error.
- Unsupported optional shader-pack features no longer activate shader stages, including tessellation.
- Custom uniform expressions accept the GLSL `fract()` function.
- Different blend functions per colour attachment are preserved on Vulkan devices with independent blending,
  allowing Iteration's water program to build.
- Texture samplers are renamed according to local scope, including reads in a local variable's initializer;
  Iteration's water, shadow and weather shaders no longer fail when their sampled colour is also named `tex`.
- Empty world fragment placeholders no longer reserve a colour target, preserving all eight real world targets in
  Alpha Piscium and Bliss. Full-screen placeholders keep their primary target for safe render-pass sizing.
  Inactive Distant Horizons programs do not reserve world targets.
- Custom image declarations accept repeated whitespace and up to 32 images; Derivative's original release now
  retains all of its image bindings. Mixed-case block IDs and non-English property comments no longer abort or
  truncate pack material maps.
- Compute uniform copies respect the device's offset alignment; pack buffers support indirect dispatch and
  1D lookup textures keep their Vulkan dimension. Supported NVIDIA subgroup partition operations are enabled.
- Compatible target image formats use views of the same storage, including Alpha Piscium's RGBA8 clears of
  R32UI targets. Mutable formats are enabled only for targets a compute program accesses through a different
  compatible format. Invalid vector constants emitted by the shader optimizer trigger an unoptimized recompile.
- Integer and boolean uniform providers convert to float when a pack declares a floating-point flag.
- Custom uniform expressions support vector/scalar multiplication in either order, restoring MakeUp's TAA correction.
- Iteration's End shaders accept matrix transpose and inverse expressions in their global initializers.
- Vulkan pass barriers include geometry, tessellation and early depth-test accesses, keeping shader storage and
  depth writes visible to later passes.

## [0.1.1] - 2026-10-18

A patch release for Photon: mining a block shows its cracks again, and enchanted items show a proper glint.

### Fixed

- Mining a block showed no crack with Photon. The crack is now drawn after the pack's deferred passes, wherever it
  lies, and it is no longer drawn into the shadow map.
- Enchanted items and armour showed a garbled, rainbow-striped glint with packs that store packed data in their
  first output (Photon). Packs with their own glint program now draw the glint with it, over the item.

### Also fixed

- NeoForge: the game crashed at startup ("Texture does not exist") when a texture atlas ticked before it was
  first uploaded, which NeoForge does while resources are still loading.
- The shader pack screen's "Open packs folder" did nothing when the `shaderpacks` folder did not exist yet; it now
  creates the folder and opens it.
- The shader toggle key treated a pack that failed to load as on, so the next press only "turned it off"; it now
  tries the pack again. "Shaders on" now shows once the pack is drawing, not before it has loaded.
- On Macs, a pack's geometry stage that only passes each corner on is now folded away in more of the shapes packs
  write it (varyings in interface blocks, a loop counter declared ahead of the loop, the position held in a local),
  instead of the program falling back to the game's shader.

## [0.1.0] - 2026-10-06

The first release.

**Requires** Minecraft 26.3 on Fabric (with Fabric API) or NeoForge, Sodium 0.9.2 or newer, and the Vulkan graphics
API.

### Shader packs

- Standard-format shader packs run natively on Minecraft's Vulkan renderer: gbuffer, shadow, full-screen, compute
  and geometry programs, custom images and buffers, raw textures and LabPBR material maps.
- Terrain draws through Sodium's chunk renderer with the vertex data packs read, and honours pack render layers,
  separate ambient occlusion, old lighting and light-block geometry. Switching packs rebuilds the terrain without a
  restart.
- Distant Horizons support: far terrain is drawn through the pack's `dh_*` programs, with far-terrain shadows.
- Packs load in the background, with a small progress panel in the HUD corner, and a disk cache for converted
  shaders makes loading the same pack again about 44% faster.
- Render scale (50–100%) with FSR 1.0 upscaling and adjustable sharpening.
- Shadow distance and shadow map scale overrides.

### Shader pack screen

- Pack header with name, version and option counts, a sections sidebar, profile chips, search and a "changed only"
  filter.
- Options with inline Reset buttons, arrows that step either way, and details showing the current and default values.
- Apply, Discard and Done, with what is waiting to be applied shown under the sections.
- Live preview (hold Tab), import and export of pack settings, drag-and-drop install and keyboard navigation.

### Performance

- About twenty shader engine optimisations, each with its own switch, among them the shadow cache, hardware shadow
  filtering, targeted snapshots, settled bindings, load-op clears and the transform cache. Measured on Complementary
  Unbound: frame rate +4%, CPU frame time −10.5% against everything off.
- Memory: shared block shapes, shared empty item data and lightweight chunk data checks.

### HUD and quality of life

- Hold-to-zoom (Z) with scroll, adjustable least, most and starting zoom, zoomed mouse sensitivity and an optional
  cinematic camera.
- Zoom readout: block coordinates, distance and facing direction, plus a 3D preview and the name of the block or mob
  under the crosshair. It can sit in any corner, and either panel can be turned off.
- Pixel-exact centred crosshair.
- Aetherium settings screen with search, tags and presets, reachable from **Options › Aetherium...** next to
  **Shader Packs...**.
- A prompt to switch the game to Vulkan when it starts on OpenGL.

[Unreleased]: https://github.com/SpaceBod/aetherium/compare/v0.1.4...HEAD
[0.1.4]: https://github.com/SpaceBod/aetherium/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/SpaceBod/aetherium/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/SpaceBod/aetherium/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/SpaceBod/aetherium/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/SpaceBod/aetherium/releases/tag/v0.1.0
