$ErrorActionPreference = 'Stop'

if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to a JDK 21 installation.' }
$java = Join-Path $env:JAVA_HOME 'bin/java.exe'
if (-not (Test-Path $java)) { throw "java.exe not found under JAVA_HOME: $env:JAVA_HOME" }
$version = (& $java -version 2>&1 | Out-String)
if ($version -notmatch 'version "21') { throw "JDK 21 is required. Detected: $version" }

$sdkPath = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { $null }
if ($sdkPath -and -not (Test-Path $sdkPath)) { throw "Android SDK path does not exist: $sdkPath" }
$localProperties = Join-Path (Split-Path -Parent $PSScriptRoot) 'local.properties'
if (-not $sdkPath -and -not (Test-Path $localProperties)) { throw 'Set ANDROID_HOME/ANDROID_SDK_ROOT or open the project in Android Studio to generate local.properties.' }

$root = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $root 'gradlew.bat'))) { throw 'Gradle Wrapper is missing.' }
Write-Host 'Environment check passed: JDK 21 and Android SDK configuration found.'
