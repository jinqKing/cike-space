# Yanyuan campus map data

**Data license:** Open Data Commons Open Database License (ODbL) 1.0. © OpenStreetMap contributors; Cike campus map refinements, where the project holds rights. See https://www.openstreetmap.org/copyright and ../../../LICENSES/ODbL-1.0.txt.

`basemap.geojson` is the decoded input from the Cike Yanyuan 2D basemap used by the tabletop generator (819 features: buildings, roads, greenery, water, sports and campus boundary). It includes project refinements; no aerial imagery, user records, interior plans, or raw photo material is included. The 160 named-building vertex arrays exactly match the runtime building index. SHA-256: `05864780e1a04443ba405482754584e35f2f22f82012a1adff3e73adc0eed7af`.

This is the editable underlying data for the map produced work. No noncommercial restriction is placed on ODbL data. The separate visual presentation of the tabletop is licensed as set out in the root LICENSE-SCOPE.md.

`render-config.json` contains project rendering settings and the geographic frame. See `tools/prepare-yanyuan-flat.py` to rebuild. The existing map asset is available in `app/src/main/assets/campus/`.
