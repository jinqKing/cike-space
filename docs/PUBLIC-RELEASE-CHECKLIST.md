# Public repository release checklist

Latest local audit record: 2026-12-11. See the dated entries below.
## Current public-release status — owner-confirmed 2026-12-07

The project owner explicitly confirms that the previously open source-provenance, redistribution-rights, PICO starter-asset and applicable map-review/exemption checks have been completed and that the current public repository is compliant. The repository is intentionally **PUBLIC**. This owner confirmation supersedes the historical pending-gate notes below; those notes record the earlier audit state and are not current release blockers.

External users have already begun cloning the repository. Keep the existing repository URL and Git history. Do not force-push, rewrite history, or toggle visibility as part of routine project cleanup. Historical `box.usdz` and PICO template assets remain governed by their original third-party terms; they are not relicensed under Apache-2.0.

The technical cold-cache / separate-device and PICO real-headset acceptance items below remain engineering validation items, not a reason to reverse the confirmed public-release decision.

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

## Historical legal-release gates — owner-confirmed closed 2026-12-07

- [x] Owner-confirmed: redistribution rights and source attribution for `yanyuan-flat.glb`, `yanyuan-flat-buildings.json`, campus geometry/coordinates and map texture have been reviewed for the current public release.
- [x] Owner-confirmed: original terms and redistribution rights for the historical `box.usdz` and PICO Spatial launcher/icon artwork have been reviewed. The files remain third-party material under their original terms; `box.usdz` is not in the current tree.
- [x] Owner-confirmed: PICO starter/template source provenance, attribution and redistribution terms have been reviewed. The public release relies on the applicable original terms, not an assumed license match to an unrelated public sample.
- [x] The full Yanyuan 3D model remains local-only and is not distributed by the public repository; the owner confirms this distribution boundary is intentional.
- [x] Owner-confirmed: PICO Spatial SDK and sample-resource terms have been reviewed; SDK-derived resources remain under their original terms.
- [x] Chosen Apache-2.0; see LICENSE and LICENSE-SCOPE.md.
- [x] Owner-confirmed: project branding/logo rights and copied third-party code/assets have been reviewed for the current public release.
- [x] Reviewed the staged tree: 148 paths, no excluded personal/QA assets, no common secret-pattern matches, and `git diff --cached --check` passed. The ODbL data and flat GLB are included intentionally.
- [ ] Full cold dependency-cache / separate-computer build remains unverified. A fresh remote clone without project state, local.properties, photos, or optional models was built successfully using an already installed JDK/SDK and shared Gradle dependency cache.
- [x] Scanned the exact staged tree and the two original history commits for common credential patterns; no matches. This is a pattern-based audit, not a guarantee.
- [x] Authenticated GitHub CLI confirmed PRIVATE, main, viewer ADMIN. At the time of that historical audit the repository was private; this statement is superseded by the owner-confirmed public-release status above.

## Important

This audit found no obvious credentials or personal contact data in the scanned source/history. The historical scan is not a guarantee for future uploads. The project owner has separately confirmed that the legal/provenance release gates above are closed; continue to inspect future changes and preserve original third-party terms.

## 2026-12-07 license and provenance review

- [x] Owner selected Apache-2.0 for code/docs/demo/test, ODbL-1.0 for OSM-derived databases, CC BY-NC-SA 4.0 for independent original visual assets, and reserved brand marks. License texts, NOTICE and file-level scope are included.
- [x] Decoded the source basemap (819 features); all 160 named runtime building vertex arrays match exactly. Included the editable GeoJSON and portable map generator. Map texture already contains attribution; Account / About provides OSM copyright and license information.
- [x] Owner-confirmed: source/provenance and redistribution review for the seven `B-traced` building records is complete.
- [x] Owner-confirmed: applicable geographic campus data/map review or exemption determination has been completed for the current public release.
- [x] Owner-confirmed: PICO template artwork provenance and redistribution rights have been reviewed and cleared for the current public release under its original terms.
- [x] Full campus GLB and PICO preview remain local-only; no raw aerial survey is distributed.

### Build and map reproduction evidence

- Regenerated the flat tabletop from `data/odbl/yanyuan/basemap.geojson` using the portable generator; both GLB and building-index files were byte-identical to the existing assets.
- `:app:testDebugUnitTest :app:assembleDebug` succeeded on the development host after adding the in-app attribution and license assets. All 8 JVM tests passed. Debug APK: 36,356,182 bytes; package inspection confirmed no full/preview GLB, private photos, or `box.usdz`.
- At the time of this build record, visibility was still treated as gated. The owner-confirmed public-release status above supersedes that historical statement; preserve the existing remote history.

### Remote checkout verification

- Private main commit `079b86e` pushed; remote LFS object downloaded and `git lfs fsck HEAD` passed in a fresh clone. The historical `box.usdz` was committed before LFS migration and remains in old history; no history rewrite was performed.
- A clean remote clone built all 42 tasks from scratch at the project level using the installed toolchain and shared dependency cache (`--offline`). All 8 unit tests passed. APK: 35,891,551 bytes; flat GLB SHA-256 matched the original. No private photo/large model packaged.
- Remaining engineering validation: separate-computer/cold-cache build and PICO spatial-device acceptance. The legal/provenance gates listed in the historical report were subsequently closed by owner confirmation on 2026-12-07.

## 2026-12-09 pre-push audit

- [x] Inspected the exact outgoing branch and worktree. `main` had no incoming commits and 7 local commits ahead of `origin/main`; preserve all existing public history and do not force-push.
- [x] Scanned the exact staged text tree and all reachable Git history (16 commits) for private-key markers, common cloud/GitHub/Slack tokens, secret assignments, Chinese mobile numbers, email addresses, private IPv4 addresses and machine-specific Windows paths. No matches were found. All reachable commit author/committer identities use GitHub noreply addresses. Pattern scanning is a safeguard, not a guarantee.
- [x] The 27,733,680-byte Depth Anything V2 Small LiteRT dynamic-INT8/FP32-interface model is tracked with Git LFS. Its upstream Apache-2.0 license and model provenance are recorded in `THIRD_PARTY_NOTICES.md` and `LICENSE-SCOPE.md`; the full license text is retained under `app/src/main/assets/licenses/`.
- [x] The 54.2 MB Yanyuan PICO runtime GLB, scene metadata and local build receipts remain ignored and local-only. Only the explanatory `assets/bundled-private/campus/README.md` is staged; no photos, EXIF samples, QA screenshots, local credentials or device-specific configuration are staged.
- [x] Restored the public-repository hygiene rules in `AGENTS.md`; removed the Lenovo temporary screenshot paths from public implementation documentation.
- [x] `git diff --cached --check` passed after staging cleanup. Git LFS object integrity is checked against the resulting commit before push.


## 2026-12-10 campus-data and APK delivery update

- [x] Added a bundled 64-school / 188-campus selector snapshot; 49 campus map configurations are currently available.
- [x] Added the Yanyuan offline GeoJSON snapshot (1,142 features), building index (160 named buildings) and 628-record public-event snapshot.
- [x] Verified all 49 configured live map endpoints decompress to GeoJSON FeatureCollections (`node tools/verify-campus-data.mjs --network`).
- [x] Added HTTPS-only public data fetching, fixed host/path allowlist, redirect rejection, response-size limit, per-campus cache and explicit Yanyuan offline fallback.
- [x] Added exportable debug tuning JSON and Gradle profile injection; default builds exclude the private PICO runtime model.
- [x] The model's redistribution permission was pending at this audit. The owner cleared public redistribution of the runtime derivatives on 2026-12-11.
- [ ] PICO real-headset acceptance of online campus switching, offline cache recovery, live tuning and the optional 3D runtime remains pending.
- [ ] A public Release APK has not been created or uploaded in this increment; the current `main` repository remains public and its history is unchanged.
- [x] A local Release candidate was built at `app/build/outputs/apk/release/app-release-unsigned.apk`; APK inspection confirms the 54,190,220-byte PICO runtime GLB, Yanyuan flat map, offline GeoJSON/events, and versioned tuning profile are packaged, with no Debug demo-photo assets. The candidate is unsigned and has not been uploaded.
- [ ] Sign the Release candidate with a dedicated release key before distributing an installable formal APK.
- [x] Created `app/build/outputs/apk/release/app-release-evaluation.apk` from that Release candidate and verified its APK v3 signature using the local Android Debug certificate. This is installable for controlled evaluation, not a production signing identity; SHA-256 is recorded in the local build handoff and the file has not been uploaded.

- [x] Pre-push audit on 2026-12-10: inspected all 42 staged paths; scanned 1,725 Git history and index blobs for high-confidence credential patterns (zero hits); Git LFS fsck and staged whitespace check passed. No APK, private GLB, local photos or signing keys staged.

## 2026-12-11 public Yanyuan tabletop

- [x] The project owner approved public redistribution of the eleven packaged Yanyuan PICO derivatives. This updates the earlier local-only boundary for these exact runtime files. Source exports, survey references, photos, QA material and signing keys remain in local storage.
- [x] Documented the Cike3D V1 source and copyright, the original artwork license, and the OSM attribution and editable ODbL data. Inspected each GLB for embedded images, textures, external buffer URIs and node metadata.
- [x] Matched the ten regional GLBs and the single fallback GLB by SHA-256 against the tested local package. Git LFS tracks all eleven files.
- [x] Built the standard Debug and unsigned Release APKs with all eleven GLBs and passed all 21 unit tests. The standard Debug DEX and model payloads match the emulator-verified build.
- [x] Inspected all 30 staged paths and verified the LFS pointers and local objects. Gitleaks reported zero findings across all 19 pre-existing reachable commits and the staged tree.
- [ ] Real-headset visual and frame-rate acceptance remains pending. This source push does not create a GitHub Release.

## 2026-12-11 Memory Space QA handoff documentation

- [x] Added `docs/MEMORY-WEB-YANYUAN-QA-HANDOFF.md` as a documentation-only handoff. It explicitly permits a newer Cike3D model after release, coordinate-frame, provenance and redistribution checks; it does not lock QA to the historical 257-file web export.
- [x] Inspected the exact staged tree: only the handoff and release-audit Markdown files are staged. No QA source prototype, model GLB, debug fixture, photo, EXIF, APK, screenshot, recording, local report or signing material is included.
- [x] `git diff --cached --check` passed. The staged handoff file was scanned for high-confidence private-key, GitHub/AWS/Slack/Google token, JWT and credential-assignment patterns; zero hits.
- [x] Scanned all 21 reachable Git commits (1,782 blobs; 1,748 UTF-8 text blobs) with the same high-confidence secret-pattern set; zero hits. This was a local pattern scan, not a Gitleaks run; the scanner executable was not installed on this host.
- [x] `git lfs fsck HEAD` passed. This documentation-only change adds no LFS pointer or binary asset.
- [x] Confirmed `origin/main` is `f2c4e71`; local QA branch is one commit ahead at `ea71248`. Pushing the QA branch will make that existing parent commit reachable on the new branch only; it will not update or merge `main`.
- [ ] PICO real-headset visual, spatial-tracking and frame-rate acceptance for Memory Space remains pending.