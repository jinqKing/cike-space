# Third-party notices

## OpenStreetMap

© OpenStreetMap contributors. Data: ODbL 1.0 (https://www.openstreetmap.org/copyright). The runtime building hit geometry is a transformed database; the rendered flat GLB uses a raster texture. The exact decoded basemap used to generate it is included under `data/odbl/yanyuan/`. The map generator includes attribution on the texture. The app also exposes map attribution in Account / About. The source has 819 features, including 7 buildings flagged B-traced by the original map pipeline. The project owner confirmed on 2026-12-07 that the provenance and redistribution review for these refinements is complete for the current public release. No raw aerial imagery or original private photo corpus is included.

## PICO

PICO Spatial SDK 6.3.4 is resolved from the configured Maven repository, not vendored. The SDK and tools are subject to PICO's own terms. The [official Spatial SDK samples](https://github.com/Pico-Developer/PICO-Spatial-SDK-Samples) state Apache-2.0 for sample code and CC BY 4.0 for assets unless otherwise stated. That statement is not evidence that the initial CLI/plugin-generated template assets here are identical to the public samples.

Historical third-party template assets present in the original repository history: `box.usdz` (removed from the current app), `ic_launcher_foreground.png`, `icon_3d_layer_0.png`, `icon_3d_layer_1.png`, `icon_3d_sdf_0.png`, `icon_3d_sdf_1.png`, `ic_spatial_launcher.png`. A comparison against six official public sample repositories did not find matching Git blob hashes. The project owner confirmed on 2026-12-07 that the source and redistribution review for these historical PICO template assets, including `box.usdz`, is complete for the current public repository. They remain third-party assets under their original terms and are not relicensed by Cike Apache-2.0. `box.usdz` is absent from the current tree but remains in historical commits; preserve that history because external clones have begun. Starter template boilerplate also retains its original rights.

## PICO agent Skills

The 18 project-local Skills under `.agents/skills/` declare Apache-2.0 in their `SKILL.md` front matter. The bundled `es-module-lexer` utility retains its separate MIT license at `pico-spatial-app-designer/design/scripts/vendor/es-module-lexer/LICENSE`.

## Dependencies

AndroidX, Kotlin, Gradle and other build/runtime dependencies retain their upstream licenses. They are resolved through Gradle rather than republished as SDK binaries in this repository. The Gradle Wrapper is part of the standard Gradle distribution (Apache-2.0). The optional map generator uses Pillow, NumPy and mapbox-earcut; install their dependencies separately.
