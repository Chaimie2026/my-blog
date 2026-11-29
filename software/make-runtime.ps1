param(
    [switch]$Force
)

$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$build = Join-Path $root 'build'
$jar = Join-Path $build 'ChaimieDesktop.jar'
if (-not (Test-Path $jar)) { throw 'Build the jar first: .\build.ps1' }

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\jlink.exe'))) {
        return $env:JAVA_HOME
    }
    $command = Get-Command javac -ErrorAction SilentlyContinue
    if ($command) {
        return (Split-Path (Split-Path $command.Source -Parent) -Parent)
    }
    $cache = Join-Path $HOME '.cache\jdk17'
    if (Test-Path $cache) {
        $candidate = Get-ChildItem $cache -Directory -Filter 'jdk-*' |
            Sort-Object Name -Descending | Select-Object -First 1
        if ($candidate) { return $candidate.FullName }
    }
    throw 'JDK 17 not found. Set JAVA_HOME or install JDK 17.'
}

$outDir = Join-Path $build 'downloads\runtime'
$zip = Join-Path $outDir 'chaimie-jre17-win-x64.zip'
if ((Test-Path $zip) -and -not $Force) {
    Write-Host "Runtime archive already exists: $zip"
    return
}

$jdk = Find-Jdk
$jlink = Join-Path $jdk 'bin\jlink.exe'
$jdeps = Join-Path $jdk 'bin\jdeps.exe'
Write-Host "Using JDK: $jdk"

$deps = & $jdeps --multi-release 17 --print-module-deps --ignore-missing-deps $jar
if ($LASTEXITCODE -ne 0) { throw 'jdeps failed' }
$modules = @(($deps -join '') -split ',' | ForEach-Object { $_.Trim() } | Where-Object { $_ })
$modules += 'jdk.crypto.ec'
$modules = $modules | Sort-Object -Unique
Write-Host ("Modules: " + ($modules -join ','))

$runtimeRoot = Join-Path $build 'runtime'
$image = Join-Path $runtimeRoot 'jre-17'
if (Test-Path $runtimeRoot) { Remove-Item $runtimeRoot -Recurse -Force }
New-Item -ItemType Directory -Force -Path $runtimeRoot | Out-Null

& $jlink --add-modules ($modules -join ',') --strip-debug --no-header-files --no-man-pages --compress=2 --output $image
if ($LASTEXITCODE -ne 0) { throw 'jlink failed' }

$check = Start-Process -FilePath (Join-Path $image 'bin\java.exe') -ArgumentList '-version' `
    -Wait -PassThru -NoNewWindow
if ($check.ExitCode -ne 0) { throw 'The trimmed runtime failed to start.' }

New-Item -ItemType Directory -Force -Path $outDir | Out-Null
if (Test-Path $zip) { Remove-Item $zip -Force }
$tar = Join-Path $env:WINDIR 'System32\tar.exe'
if (Test-Path $tar) {
    & $tar -a -c -f $zip -C $runtimeRoot 'jre-17'
    if ($LASTEXITCODE -ne 0) { throw 'tar failed for the runtime archive.' }
} else {
    Compress-Archive -Path $image -DestinationPath $zip -CompressionLevel Optimal
}

$size = (Get-Item $zip).Length
Write-Host ("Runtime archive: {0} ({1:N1} MB)" -f $zip, ($size / 1MB))
