param([switch]$WithPhotoSamples)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$gradleArgs = @(':app:testDebugUnitTest', '--no-daemon', '--max-workers=1')
if ($WithPhotoSamples) {
    $samples = Join-Path $root 'qa-photo/samples'
    if (-not (Test-Path (Join-Path $samples 'sample-manifest.json'))) { throw 'Add a local sample-manifest.json and consented test originals under qa-photo/samples first.' }
    $gradleArgs += ':app:connectedDebugAndroidTest'
    $gradleArgs += "-PphotoSamplesDir=$samples"
}
Push-Location $root
try { & (Join-Path $root 'gradlew.bat') @gradleArgs; exit $LASTEXITCODE } finally { Pop-Location }
