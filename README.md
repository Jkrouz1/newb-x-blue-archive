# Newb x Blue Archive v1.5

[![Release](https://img.shields.io/github/v/release/Jkrouz1/newb-x-blue-archive?style=flat-square&label=version&color=38bdf8)](https://github.com/Jkrouz1/newb-x-blue-archive/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Jkrouz1/newb-x-blue-archive/total?style=flat-square&color=0ea5e9)](https://github.com/Jkrouz1/newb-x-blue-archive/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg?style=flat-square)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android%20%7C%20RenderDragon-22c55e?style=flat-square)
![Minecraft](https://img.shields.io/badge/minecraft-Bedrock%2026.70%2B-10b981?style=flat-square)
![Shader](https://img.shields.io/badge/GLES-3.00%20%7C%20MB%20Loader-6366f1?style=flat-square)
![MCPEDL](https://img.shields.io/badge/MCPEDL-Coming%20Soon-0ea5e9?style=flat-square)
![CurseForge](https://img.shields.io/badge/CurseForge-Coming%20Soon-f97316?style=flat-square)

**Creator:** Jkrouzt  
**Version:** `1.5.0` (`min_engine_version`: `1.26.60`)  
**Project type:** Solo indie Minecraft Bedrock RenderDragon shader  
**Target:** Android / GLES 3.00 / MB Loader-compatible RenderDragon environments  
**Tags:** `minecraft-bedrock` · `renderdragon` · `shader` · `mcpe` · `android` · `gles-300` · `mb-loader` · `newb-shader` · `blue-archive` · `anime-sky`

| Distribution | Status |
|---|---|
| **GitHub Releases** | [Download latest `.mcpack`](https://github.com/Jkrouz1/newb-x-blue-archive/releases/latest) |
| **MCPEDL** | Coming soon *(replace with listing URL once approved)* |
| **CurseForge** | Coming soon *(replace with listing URL once approved)* |

Newb x Blue Archive is a Blue Archive-inspired visual direction built on the MIT-licensed [`devendrn/newb-x-mcbe`](https://github.com/devendrn/newb-x-mcbe) RenderDragon shader source. The project focuses on bright azure skies, lavender dusk, cinematic weather, calm night skies, richer terrain lighting, reflective rain surfaces, and a mobile-conscious rendering budget.

This is a source-first project. It is not a Java Edition shader port and does not contain copied copyrighted Java shader source.

## Previews

| Day (Sanctum Beam) | Night (Sanctum Beam) |
|---|---|
| ![Day sky and Sanctum beam](docs/previews/beam-day.jpg) | ![Night sky and Sanctum beam](docs/previews/beam-night.jpg) |

| Sunrise | Sunset & Water |
|---|---|
| ![Sunrise atmosphere](docs/previews/sunrise.jpg) | ![Sunset over reflective water](docs/previews/sunset%2Bwater.jpg) |

| Cumulonimbus Clouds | Wet Surface Detail |
|---|---|
| ![Towering cumulonimbus clouds](docs/previews/cumulonimbus.jpg) | ![Wet terrain reflection detail](docs/previews/wet-detail.jpg) |

| Nether | The End (Iris Nebula) |
|---|---|
| ![Nether volcanic lighting](docs/previews/nether.jpg) | ![The End Iris Nebula](docs/previews/theend.jpg) |

| Raindrop Ripples | Thunderstorm |
|---|---|
| ![Animated raindrop ripples](docs/previews/raindrops.gif) | ![Animated storm thunder](docs/previews/thunder.gif) |

## v1.5 highlights

- Refined terrain micro-contrast using a low-cost world-anchored procedural signal.
- Conservative albedo-based ambient bounce approximation for shaded terrain.
- Cleaner highlight handling, localized emitter halation, and subtle distance haze.
- Stronger wet-surface and water reflection sheen using existing RenderChunk reflection data.
- Optional `LITE` subpack with expensive decorative effects disabled.
- Mobile-safe Dave Hoskins-style hash for shared procedural noise and shooting-star variation.
- Four optional Bedrock particle definitions for the included firework dust, spark, puff, and bokeh textures.
- Preserved v1.4 sky art direction, Sanctum rings, Iris Nebula, biome fogs, puddle animation, ore glow, and held-item emissive lift.

## Rendering model and honest limitations

The shader targets **single-pass RenderDragon GLES 3.00**. It uses the information available to the existing material shaders and does not add a deferred renderer or screen-space framebuffer pipeline.

| Effect | What this project provides | What it does not provide |
|---|---|---|
| Terrain detail | Subtle procedural micro-contrast | Displacement mapping or added geometry |
| Ambient bounce | Local albedo-based fake-GI approximation | Path-traced or screen-space global illumination |
| Water / wet ground | Reflection-data sheen and Fresnel-like weighting | Planar reflections or ray-traced reflections |
| Emitter glow | Material-local soft shoulder and halation | Full-screen bloom or multi-resolution blur |
| Tone mapping | Per-material ACES-style color correction | A separate full-screen color-grading pass |
| Atmosphere | Existing distance fog, rain mist, and sky integration | Depth-buffer post-process aerial perspective |
| Motion blur | Not implemented | True temporal motion blur |
| Path tracing | Not implemented | Multi-pass path tracing or deferred framebuffers |

Effects are approximations chosen to fit the available single-pass pipeline and mobile GPUs.

## Supported environment

- Minecraft Bedrock Edition builds using the RenderDragon renderer.
- Android devices where the installed Minecraft version and MB Loader combination can load custom RenderDragon material binaries.
- GLES 3.00 / ESSL 300 shader materials.
- Medium-to-high Android GPUs are the primary visual target. The `LITE` subpack reduces selected decorative shader work for lower-end phones.

**Compatibility is version-dependent.** RenderDragon injection and material-loader support are not official universal Bedrock shader APIs. A successful import does not guarantee that every Minecraft release, device GPU, or MB Loader build will accept the same material binaries. Confirm compatibility against the exact Minecraft and MB Loader versions in use.

## Installation (Android / MB Loader)

1. Make a backup of worlds and existing resource packs.
2. Obtain a compiled `.mcpack` built for the target Android RenderDragon environment.
3. Import the `.mcpack` into Minecraft.
4. Launch Minecraft through the compatible MB Loader setup.
5. Activate **Newb x Blue Archive v1.5** in Global Resources.
6. Start with the default profile. If performance is insufficient, select the `LITE` subpack where exposed by the compiled pack.
7. Test in a fresh copy of a world first. Check daylight, night, rain, water, caves, Nether, End, and held light sources.

Do not combine multiple RenderDragon shader injectors unless their documentation explicitly supports that setup.

## Building from source on Android / Termux

The source tree follows the upstream Newb X MCBE build layout. The supplied v1.4 archive does not include the upstream `tool/` directory, although the upstream repository contains it. Restore that build helper before compiling.

Typical Termux workflow:

```bash
pkg update
pkg install git python clang make
python -m pip install -r requirements.txt

# From the project root, fetch the upstream build helper.
git clone --depth 1 https://github.com/devendrn/newb-x-mcbe.git /tmp/newb-x-mcbe-upstream
cp -a /tmp/newb-x-mcbe-upstream/tool ./tool
rm -rf /tmp/newb-x-mcbe-upstream

# Set up shaderc and material data.
bash build.sh setup

# Compile the main Android material set.
bash build.sh mats -p android -m Actor ActorGlint ActorMultiTexture Clouds EndSky ItemInHandColor ItemInHandColorGlint ItemInHandTextured RenderChunk Sky Stars SunMoon Weather

# For a focused RenderChunk iteration:
bash build.sh mats -p android -m RenderChunk
```

Use the exact upstream `lazurite` version pinned by `requirements.txt` and the tool's setup instructions. Do not substitute arbitrary shader compiler versions without checking the upstream build requirements.

The source pack metadata is in `src/newb/pack_config.toml`. The manually curated distributable pack structure is in `dist/kivotos_pack/`.

## Performance and tuning

- Start with default settings, then reduce render distance before changing shader source.
- Use `LITE` on devices that show sustained frame-time spikes or thermal throttling.
- Avoid stacking multiple resource packs that modify the same RenderDragon materials.
- Test rain and water separately; wet-surface effects are most visible on exposed horizontal surfaces.
- Keep texture resolution and particle counts conservative when adding optional effects.
- Compare performance after the device reaches a stable temperature, not only during the first minute.

Relevant controls are in `src/newb/config.h`:

- `NL_TERRAIN_MICRO_CONTRAST`
- `NL_FAKE_GI_STRENGTH`
- `NL_WET_SPECULAR_STRENGTH`
- `NL_EMISSIVE_HALATION`
- `NL_AERIAL_PERSPECTIVE`
- `LITE` compile-time subpack

These values are visual tuning controls, not device-independent performance guarantees.

## Optional firework particle effects

Four standalone particle definitions are included under `dist/kivotos_pack/particles/`. Their texture assets are under `dist/kivotos_pack/textures/particle/`.

See [`docs/PARTICLE_INTEGRATION.md`](docs/PARTICLE_INTEGRATION.md) for identifiers and test commands.

These definitions do **not** automatically replace vanilla firework rocket particles. Automatic integration requires a compatible behavior-pack/entity event or script hook, which is intentionally outside this resource pack.

## Project structure

```text
src/
  materials/          RenderDragon material shader sources
  newb/               Shared shader functions and configuration
dist/
  kivotos_pack/       Resource-pack layout and curated assets
docs/
  previews/           In-game screenshots and animated GIFs
  PARTICLE_INTEGRATION.md
README.md
CHANGELOG.md
LICENSE
```

## AI use and creative accountability

This project uses AI assistance transparently. AI assistance does not replace the creator's direction, review, or responsibility.

**Human-directed, curated, and performed by Jkrouzt**
- Blue Archive-inspired art direction, visual priorities, and final design choices.
- Selection and tuning of the palette, weather, sky, lighting, and atmosphere.
- Creation and curation of the authentic in-game `pack_icon.png`.
- Android in-game testing and visual tuning performed by the creator.
- Termux build workflow, integration decisions, source review, and release curation.

**AI-assisted**
- Shader-math exploration and GLSL iteration.
- Debugging suggestions, compatibility review, and documentation drafting.
- Refactoring proposals and static validation support.

**AI-generated or procedurally generated**
- Optional `textures/particle/ba_firework_*.png` particle artwork may include AI-generated sprite assets.
- Procedural shader patterns, noise, sky structures, and other generated visual elements are produced mathematically by shader code.

AI-assisted changes are subject to human review. A static source check is not the same as a successful device build or in-game validation. Testing claims are limited to the tests actually performed and recorded for a release.

## Bug reports and critique

Please include:

- Minecraft Bedrock version and Android version.
- Device model and GPU, if known.
- MB Loader version and launch/injection method.
- Whether the default or `LITE` profile is active.
- Steps to reproduce, expected result, actual result, and screenshots or short recordings where possible.
- Whether the issue occurs in a clean world with other resource packs disabled.

Honest critique is welcome. Reports that distinguish reproducible bugs from personal visual preference are especially useful.

## Credits and license

- Original shader framework: [`devendrn/newb-x-mcbe`](https://github.com/devendrn/newb-x-mcbe), MIT License.
- Blue Archive visual direction, integration, and project curation: **Jkrouzt**.
- Inspiration from other shader projects is clean-room visual/technical inspiration only. No copyrighted Java Edition shader source is copied into this project.

See [`LICENSE`](LICENSE) for the MIT license and attribution.

Blue Archive is the property of its respective rights holders. This is an independent fan-made project and is not affiliated with or endorsed by Yostar or Nexon.
