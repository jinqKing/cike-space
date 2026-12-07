param(
    [switch]$IncludeCampus3D,
    [switch]$Offline
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot 'check-env.ps1')
if ($LASTEXITCODE -and $LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$gradleArgs = @(':app:testDebugUnitTest', ':app:assembleDebug', '--no-daemon', '--max-workers=1')
if ($IncludeCampus3D) { $gradleArgs += '-PincludeCampus3d=true' }
if ($Offline) { $gradleArgs += '--offline' }
Push-Location $root
try { & (Join-Path $root 'gradlew.bat') @gradleArgs; exit $LASTEXITCODE } finally { Pop-Location }
