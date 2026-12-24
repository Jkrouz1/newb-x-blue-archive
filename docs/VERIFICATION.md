# v1.5 source verification record

Date: 2026-12-25

## Checks performed

- The supplied v1.4 archive was opened and its source, pack metadata, fog JSON, and existing assets were inspected.
- All 53 `.sc` and `.h` files were checked for ASCII-only bytes; no non-ASCII bytes were found.
- Shader source files were checked for balanced braces, parentheses, and brackets; no imbalance was found.
- The requested reserved-word tokens (`active`, `sample`, `filter`, `common`) were scanned in shader source; no hits were found.
- Fragile `sin(dot(...)) * 43758...` mobile hash patterns were removed from shared noise and shooting-star randomization and replaced with the Dave Hoskins-style `fract(p3 * 0.1031)` hash.
- All 11 JSON files in the pack were parsed successfully.
- Manifest version `1.5.0`, author `Jkrouzt`, unique header/module UUIDs, biome fog identifiers, and four 64x64 RGBA particle texture paths were checked.
- The existing `RenderChunk/vertex.sc` varying packing was preserved; no `varying.def.sc` file was edited.

## Checks not completed

- Android shader compilation could not run because the supplied archive does not contain the upstream `tool/` directory. `bash build.sh mats -p android -m RenderChunk` exits before compilation because `python3` cannot open `tool`.
- No RenderDragon runtime, Minecraft client, or MB Loader is available in this validation environment. In-game rendering, particle loading, and device performance are therefore unverified.
- The `.material.bin` files in `dist/kivotos_pack/renderer/materials/` are the inherited v1.4 binaries, not freshly compiled v1.5 outputs. See `dist/kivotos_pack/BUILD_REQUIRED.txt`.

## Release gate

This archive is a v1.5 source release candidate. A final playable v1.5 pack requires a successful Android material rebuild and runtime test before distribution.
