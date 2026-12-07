# Local photo QA samples

Put test originals only in `samples/`. The folder is ignored by Git. Original photos can contain EXIF GPS, capture time, camera model, serial numbers and other personal metadata. Do not commit originals or real sample manifests.

Use synthetic/consented test material only. Keep reports in `reports/`; reports may themselves contain sensitive metadata and are also ignored. A generic manifest template is provided in `manifests/`; copy it to `samples/sample-manifest.json` and fill it locally before running the instrumentation test.

Run the optional parser instrumentation test with `-PphotoSamplesDir=qa-photo/samples`. See `docs/PHOTO_QA.md`.
