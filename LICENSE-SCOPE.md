# License scope / 授权范围

Copyright 2026 Cike Space Contributors, for original material to the extent of their rights. The root Apache-2.0 license applies to the project's original software, technical documentation, build tools, tests and fictional demo data, **except** the following explicitly separated material. No license here expands rights in third-party material.

| Path / material | License / status |
|---|---|
| Original code in `app/src/`, `tools/`, `scripts/`, original docs and `app/src/debug/assets/campus/demo-schedule.json` | Apache-2.0, excluding listed assets |
| `.agents/skills/**` | Apache-2.0 as declared in each of the 18 PICO Spatial Skill `SKILL.md` files; references retain their included notices |
| `.agents/skills/pico-spatial-app-designer/design/scripts/vendor/es-module-lexer/**` | MIT; retain the bundled `LICENSE` notice |
| `data/odbl/yanyuan/basemap.geojson`, `app/src/main/assets/campus/yanyuan-flat-buildings.json` and `app/src/main/assets/campus/yanyuan-map.geojson` | ODbL-1.0, including Cike's authorized database refinements and the bundled offline GeoJSON snapshot. © OpenStreetMap contributors. No NC restriction. |
| `app/src/main/assets/campus/campus-catalog.json` | Snapshot of the public CIKE school/campus registry; geographic bounds derived from map data retain their underlying ODbL/source terms; school identity facts retain their cited source context. |
| `app/src/main/assets/campus/campus-map-configs.json` | CIKE-generated map path/render configuration. Original configuration code is Apache-2.0; each map's underlying geometry and attribution remain under its source license. |
| `app/src/main/assets/campus/yanyuan-events.json` | Offline snapshot of the public CIKE events index, filtered to PKU/Yanyuan. Original event source URLs and fetch metadata are retained; this snapshot does not relicense third-party event content or override source-specific terms. |
| Geographic frame in `data/odbl/yanyuan/render-config.json` and `app/src/main/assets/campus/yanyuan-flat-frame.json` | ODbL-1.0 to the extent derived from map data; original palette/rendering settings are Apache-2.0 |
| `app/src/main/assets/campus/yanyuan-flat.glb` | CC-BY-NC-SA-4.0 **only for the original visual design/produced work**; underlying map data remains ODbL-1.0 and is available in `data/odbl/yanyuan/`. Extracted OSM data is not subject to NC. |
| `app/src/main/assets/spatial-photo/depth-anything-v2-small.tflite` and its accompanying Apache license text | Apache-2.0; LiteRT dynamic-INT8 export of Depth Anything V2 Small. Preserve upstream attribution and license in `THIRD_PARTY_NOTICES.md`. |
| `assets/campus-runtime/campus/yanyuan-tabletop/*.glb` and `assets/campus-runtime/campus/yanyuan-v1-pico-runtime.glb` | CC-BY-NC-SA-4.0 for Cike3D's original separable artwork, cleared for public distribution by the project owner on 2026-12-11. ODbL-1.0 continues to cover the underlying OSM-derived map data, which carries no noncommercial restriction. See [Campus 3D assets](docs/3D-ASSETS.md) for source and attribution. |
| Original campus exports and archived previews under `assets/debug/` and `assets/bundled-private/` | Local source and archive files. The public grant covers the runtime derivatives identified above. |
| `app/src/main/res/drawable/cike_brand_mark.xml`, `docs/frontend-preview/brand-mark.svg`, Cike logos/brand identity | All rights reserved; no trademark permission. |
| Existing PICO template launcher artwork, starter sample assets, SDK and other third-party material | Original third-party terms only; the project owner confirmed the current public-release provenance and redistribution review is complete. See THIRD_PARTY_NOTICES.md. Cike does not relicense these assets under Apache-2.0. |
| `qa-photo/`, `qa-artifacts/`, original survey and private user content | Not publicly distributed or licensed here; only original instructions/templates in these folders are Apache-2.0. |

The ODbL data is provided in editable machine-readable form, with the map generator and source attribution. See `data/odbl/yanyuan/README.md`. Rights in independently created original map artwork are separate from the underlying database. This document does not waive applicable map publication, data protection or survey restrictions.

License texts: [Apache-2.0](LICENSE), [ODbL-1.0](LICENSES/ODbL-1.0.txt), [CC BY-NC-SA 4.0](LICENSES/CC-BY-NC-SA-4.0.txt), [CC BY 4.0](LICENSES/CC-BY-4.0.txt).
