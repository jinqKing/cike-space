# Third-party notices

## OpenStreetMap

© OpenStreetMap contributors. Data: ODbL 1.0 (https://www.openstreetmap.org/copyright). The runtime building hit geometry is a transformed database; the rendered flat GLB uses a raster texture. The editable source is under `data/odbl/yanyuan/`; the bundled `yanyuan-map.geojson` is the offline GeoJSON snapshot used by the campus data client. The app also fetches map GeoJSON for the other 48 configured campuses from the public CIKE data origin, and preserves the per-map attribution/source metadata in `campus-map-configs.json`. The app exposes OSM attribution in Account / About. No raw aerial imagery or original private photo corpus is included.

## Yanyuan campus 3D models

The packaged Yanyuan models are PICO runtime derivatives of Cike3D V1. Cike3D's original separable artwork is available under CC BY-NC-SA 4.0. OSM-derived map data retains its ODbL 1.0 terms. Cike3D used the Yanyuan Digital Heritage Museum from Peking University as a visual reference. See [asset provenance and attribution](docs/3D-ASSETS.md).

## Public campus event data

`app/src/main/assets/campus/yanyuan-events.json` is an offline snapshot filtered from the public CIKE event index (`https://cikeapp.org/data/events/index.json`). Individual event records retain their `sourceUrl`, publisher/source identity and fetch timestamps. This notice does not grant a new license in third-party event descriptions or media; source-specific terms remain applicable.

## PICO

PICO Spatial SDK 6.3.4 is resolved from the configured Maven repository, not vendored. The SDK and tools are subject to PICO's own terms. The [official Spatial SDK samples](https://github.com/Pico-Developer/PICO-Spatial-SDK-Samples) state Apache-2.0 for sample code and CC BY 4.0 for assets unless otherwise stated. That statement is not evidence that the initial CLI/plugin-generated template assets here are identical to the public samples.

Historical third-party template assets present in the original repository history: `box.usdz` (removed from the current app), `ic_launcher_foreground.png`, `icon_3d_layer_0.png`, `icon_3d_layer_1.png`, `icon_3d_sdf_0.png`, `icon_3d_sdf_1.png`, `ic_spatial_launcher.png`. A comparison against six official public sample repositories did not find matching Git blob hashes. The project owner confirmed on 2026-12-07 that the source and redistribution review for these historical PICO template assets, including `box.usdz`, is complete for the current public repository. They remain third-party assets under their original terms and are not relicensed by Cike Apache-2.0. `box.usdz` is absent from the current tree but remains in historical commits; preserve that history because external clones have begun. Starter template boilerplate also retains its original rights.

## PICO agent Skills

The 18 project-local Skills under `.agents/skills/` declare Apache-2.0 in their `SKILL.md` front matter. The bundled `es-module-lexer` utility retains its separate MIT license at `pico-spatial-app-designer/design/scripts/vendor/es-module-lexer/LICENSE`.

## Dependencies

AndroidX, Kotlin, Gradle and other build/runtime dependencies retain their upstream licenses. They are resolved through Gradle rather than republished as SDK binaries in this repository. The Gradle Wrapper is part of the standard Gradle distribution (Apache-2.0). The optional map generator uses Pillow, NumPy and mapbox-earcut; install their dependencies separately.


## Depth Anything V2 Small (LiteRT/TFLite)

The bundled `app/src/main/assets/spatial-photo/depth-anything-v2-small.tflite` is the `depth_anything_v2_small_wi8_afp32.tflite` dynamic-INT8-weights / FP32-interface export published by LiteRT Community:

- Model export and file provenance: https://huggingface.co/litert-community/depth-anything-v2-small
- Upstream checkpoint: `depth-anything/Depth-Anything-V2-Small-hf`, revision `5426e4f0f36572d16453bbda7a8389317b1bef99`.
- Original project and model authors: Lihe Yang, Bingyi Kang, Zilong Huang, Zhen Zhao, Xiaogang Xu, Jiashi Feng and Hengshuang Zhao; https://github.com/DepthAnything/Depth-Anything-V2
- License: Apache-2.0. The accompanying `app/src/main/assets/licenses/DEPTH-ANYTHING-APACHE-2.0.txt` retains the license text. The upstream project's larger Base/Large/Giant variants have different, non-commercial terms; this repository includes only the Small variant.
- The model produces relative depth, not calibrated metric distance. It is used locally on-device; user photos are not uploaded by this feature.
- Bundled file size: 27,733,680 bytes. SHA-256: `f74509422e4a9270a354b249a9193abdd4903354be63701262238a7f4b869611`.

The TFLite export is distributed under the upstream Small-model Apache-2.0 terms, not under Cike's root license as an original model. Preserve this notice and the accompanying license when redistributing the app or model asset.
