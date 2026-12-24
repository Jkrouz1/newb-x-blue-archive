# Changelog

## v1.5.0 - 2026-12-25

### Added
- World-anchored terrain micro-contrast in RenderChunk.
- Conservative albedo-based fake ambient bounce in the existing lighting function.
- Configurable wet-surface specular enhancement.
- Local emitter halation approximation and subtle distance-only aerial haze.
- Optional LITE subpack definition for lower-end devices.
- Four standalone Bedrock particle definitions for dust, spark, puff, and bokeh.
- Particle integration notes and explicit vanilla-firework limitation.
- Mobile-friendly Dave Hoskins-style hash in shared procedural noise and shooting-star variation.

### Changed
- Slightly reduced global exposure for more balanced bright areas while preserving the Blue Archive palette.
- Updated pack metadata to v1.5.0, author Jkrouzt, fresh manifest UUIDs, and a matching minimum engine version.
- Replaced generic upstream README content with project-specific installation, build, performance, support, and AI disclosure documentation.
- Preserved v1.4 sky, weather, fog, nebula, puddle, glow, and held-item visual systems.

### Preserved
- `RenderChunk/vertex.sc` world-position/time/rain packing.
- All `varying.def.sc` files.
- Authentic pack icon, moon phases, biome fogs, and existing particle textures.

### Verification status
- Source-level static checks and JSON/manifest checks are recorded in `docs/VERIFICATION.md`.
- The supplied archive did not include the upstream `tool/` build directory. The Android material compiler could not be invoked from the supplied archive.
- Therefore, the precompiled material binaries in `dist/kivotos_pack/renderer/materials/` remain the v1.4 binaries until a successful v1.5 Android rebuild is performed.
- This archive must not be represented as a fully compiled v1.5 runtime release until those binaries are rebuilt and tested in Minecraft through the target MB Loader environment.
