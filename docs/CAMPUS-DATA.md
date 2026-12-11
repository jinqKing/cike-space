# Campus data and offline behavior

## Runtime data sources

The app uses the existing CIKE public data origin (`https://cikeapp.org/`):

- `data/schools.js` — school/campus identity registry. A compact 64-school / 188-campus snapshot is bundled for offline selection; the live registry is refreshed at startup.
- `data/map/<campus>/...` — GeoJSON packed as base64 + gzip. The map-path registry is bundled; map geometry is fetched when a campus is selected.
- `data/events/index.json` — current public event index. The app filters by `schoolId` and `campusId`, then caches the filtered campus snapshot.

The Android transport is deliberately narrow: HTTPS to `cikeapp.org`, fixed public paths only, GET, redirects rejected, 7-second connect / 14-second read timeouts and an 8 MiB per-response cap. No account credentials or private APIs are used.

## Fallback order

For each campus:

1. Fetch current map geometry and events.
2. On failure, use the last successfully cached campus map/events.
3. For Yanyuan only, if no cache exists, use the bundled offline GeoJSON and event snapshot.
4. For a non-Yanyuan campus never downloaded before, show a clear load error and keep the previous campus; do not silently show Yanyuan under another school's label.

Yanyuan's packaged offline snapshot contains 1,142 GeoJSON features, the 160-building interaction index and 628 public event records (snapshot generated 2026-12-09). The map/event source is shown in Account → Campus Data. Event source URLs and fetch timestamps are retained in the event records.

Other campuses become available offline after their first successful download. User account data and personal photos are not part of this public cache.

## Rendering

- The standard APK uses the packaged nine-region 3D Yanyuan tabletop. The app can fall back to the single runtime GLB and the bundled flat GLB. See [Campus 3D assets](3D-ASSETS.md).
- Other mapped campuses use the downloaded GeoJSON to generate lightweight flat meshes and building hit regions at runtime.
- Campuses without a map configuration are not offered as selectable map targets. No fake 3D model is generated for them.
- Courses are not connected in this increment. The activity index supplies activity bubbles only.

## Refreshing the bundled snapshot

From a development workstation that has the CIKE repository at `D:\cike`:

```powershell
node tools\sync-campus-data.mjs D:\cike
node tools\verify-campus-data.mjs
node tools\verify-campus-data.mjs --network
```

The sync script updates the offline school registry, map-path registry, Yanyuan GeoJSON and Yanyuan event snapshot. The network verifier checks every currently registered map endpoint and validates that it decompresses into a GeoJSON FeatureCollection. Preserve the source URL and generation time when reviewing a snapshot update.

## Attribution and licensing

Campus map geometry is ODbL-1.0 where derived from OpenStreetMap; the app's About page retains the OSM attribution entry. Individual map configs also preserve source/attribution metadata. Event snapshots are a cache of the existing public CIKE event dataset and retain original `sourceUrl` values; this does not relicense upstream event content. See `LICENSE-SCOPE.md` and `THIRD_PARTY_NOTICES.md`.
