# Public repository release checklist

Last local audit: 2026-12-07. This is a worktree audit, not a guarantee that every future file or external dependency is safe. The unauthenticated GitHub repository API returned 404 for this remote, which is consistent with a private repository; confirm visibility in the authenticated repository settings.

## Local audit findings

- [x] Scanned current text files and reachable Git history for common private-key, cloud-key, GitHub-token, Slack-token, password/secret assignment, email, Chinese mobile number, Windows user-path and private-IP patterns. No matches were found in the scan.
- [x] Checked both existing commit author/committer email identities; both use GitHub noreply addresses.
- [x] `local.properties` exists locally but is ignored by Git. It contains machine-local SDK configuration, not a committed project setting.
- [x] No original photo samples are currently present in `qa-photo/`. The directory is prepared for local-only samples.
- [x] Moved 20 untracked QA screenshots into `qa-artifacts/screenshots/`; that directory is ignored by Git. Visual spot-checks showed prototype/launcher screenshots, not imported personal photos.
- [x] Moved the 149 MB full campus GLB, 37.6 MB PICO preview GLB and their local build metadata into `assets/debug/campus/`; these files are ignored by Git and excluded from the default APK.
- [x] Moved the unused `box.usdz` sample asset into `assets/vendor-unreviewed/`; it is not referenced by app code and is ignored by Git pending license review.
- [x] Removed machine-specific absolute paths from the photo QA, memory delivery and frontend preview documentation.
- [x] Added explicit ignore rules for local photos/reports, QA artifacts, credentials and optional model assets.

## Must resolve before changing the repository to public

- [ ] Confirm the redistribution rights and source attribution for `yanyuan-flat.glb`, `yanyuan-flat-buildings.json`, campus geometry/coordinates and any map texture. Campus coordinates are not personal location data, but source/licensing still matters.
- [ ] The initial Git commit contains `app/src/main/assets/box.usdz` and PICO Spatial launcher/icon artwork. `box.usdz` was moved out of the current working tree but remains reachable in Git history. Confirm the exact source/sample license and add attribution, or create a clean public history that removes unverified third-party files.
- [ ] The current PICO starter/template source provenance has not been matched to one exact official sample. The official PICO Spatial SDK Samples repository states that sample source code is Apache-2.0 and assets are CC BY 4.0 unless a sample says otherwise; verify the exact source and attribution before relying on that license.
- [ ] Confirm whether the full Yanyuan 3D model may be publicly redistributed. It was generated from the separate CIKE 3D pipeline; the model is currently local-only.
- [ ] Review PICO Spatial SDK and any sample-resource license before redistributing SDK-derived assets. `box.usdz` is currently excluded.
- [x] Chosen Apache-2.0; see LICENSE and LICENSE-SCOPE.md.
- [ ] Confirm project branding/logo rights and any copied third-party code or assets.
- [ ] Review the final `git diff`, `git status --short` and `git status --ignored`; stage only intended source/docs/synthetic fixtures.
- [ ] Run a fresh clone/build test without Lenovo caches, local photos or optional 3D assets.
- [ ] Re-run secret scanning on the exact staged tree and all commits to be pushed.
- [x] Authenticated GitHub CLI confirmed PRIVATE, main, viewer ADMIN. Visibility must remain private until unresolved release conditions pass.

## Important

This audit found no obvious credentials or personal contact data in the scanned source/history. It does **not** clear asset copyright, third-party license, institutional policy, or future data uploads. Do not publish the repository until all unchecked release blockers have an explicit decision.

## 2026-12-07 license and provenance review

- [x] Owner selected Apache-2.0 for code/docs/demo/test, ODbL-1.0 for OSM-derived databases, CC BY-NC-SA 4.0 for independent original visual assets, and reserved brand marks. License texts, NOTICE and file-level scope are included.
- [x] Decoded the source basemap (819 features); all 160 named runtime building vertex arrays match exactly. Included the editable GeoJSON and portable map generator. Map texture already contains attribution; Account / About provides OSM copyright and license information.
- [ ] Seven source building records carry `B-traced` precision flags; verify independent upstream rights or replace those refinements with license-cleared data before public release.
- [ ] Confirm whether the actual geographic campus dataset/map qualifies for the simple-map exemption or requires review under Article 15 of the PRC Map Administration Regulations. Reference: https://xzfg.moj.gov.cn/front/law/detail?LawID=421 . No review or exemption determination is claimed.
- [ ] PICO template artwork could not be hash-matched to six public SDK sample repos. Keep repository private until exact terms or replacement/history cleanup are confirmed.
- [x] Full campus GLB and PICO preview remain local-only; no raw aerial survey is distributed.

### Build and map reproduction evidence

- Regenerated the flat tabletop from `data/odbl/yanyuan/basemap.geojson` using the portable generator; both GLB and building-index files were byte-identical to the existing assets.
- `:app:testDebugUnitTest :app:assembleDebug` succeeded on the development host after adding the in-app attribution and license assets. All 8 JVM tests passed. Debug APK: 36,356,182 bytes; package inspection confirmed no full/preview GLB, private photos, or `box.usdz`.
- Public visibility remains gated by provenance/legal review and independent-build checks. Do not force-rewrite the existing remote history or change visibility until these checks are resolved.
