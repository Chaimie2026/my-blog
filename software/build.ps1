param(
    [switch]$Installer
)

$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$src = Join-Path $root 'src'
$classes = Join-Path $root 'build\classes'
$build = Join-Path $root 'build'
$jar = Join-Path $build 'ChaimieDesktop.jar'
$package = Join-Path $build 'package'

$versionFile = Join-Path $root 'VERSION'
if (-not (Test-Path $versionFile)) { throw 'VERSION file is missing.' }
$version = (Get-Content -Raw $versionFile).Trim()
if ($version -notmatch '^\d+\.\d+\.\d+$') { throw "VERSION must look like 1.2.3, got: $version" }
Write-Host "Version: $version"

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) {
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

$jdk = Find-Jdk
$javac = Join-Path $jdk 'bin\javac.exe'
$jarTool = Join-Path $jdk 'bin\jar.exe'
Write-Host "Using JDK: $jdk"

New-Item -ItemType Directory -Force -Path $classes | Out-Null
Get-ChildItem $classes -Recurse -File -ErrorAction SilentlyContinue | Remove-Item -Force

& (Join-Path $root 'make-icon.ps1') -OutDir $build

$sources = Get-ChildItem (Join-Path $src 'com\chaimie\desktop') -Filter '*.java' |
    ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

Copy-Item (Join-Path $src 'resources\*') -Destination $classes -Recurse -Force
Copy-Item (Join-Path $build 'icon.png') -Destination (Join-Path $classes 'icon.png') -Force
Copy-Item $versionFile -Destination (Join-Path $classes 'version.txt') -Force

& $jarTool --create --file $jar --main-class com.chaimie.desktop.ChaimieDesktopApp -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
Write-Host "Built $jar"

if (Test-Path $package) { Remove-Item $package -Recurse -Force }
New-Item -ItemType Directory -Force -Path $package | Out-Null
Copy-Item $jar $package
Copy-Item (Join-Path $root 'INSTALL.txt') $package
Copy-Item (Join-Path $build 'icon.ico') $package

$csc = Join-Path $env:WINDIR 'Microsoft.NET\Framework64\v4.0.30319\csc.exe'
if (Test-Path $csc) {
    $assemblyVersion = if (($version -split '\.').Count -ge 4) { $version } else { "$version.0" }
    $launcherVersion = @"
using System.Reflection;

[assembly: AssemblyTitle("Chaimie Launcher")]
[assembly: AssemblyProduct("Chaimie Launcher")]
[assembly: AssemblyVersion("$assemblyVersion")]
[assembly: AssemblyFileVersion("$assemblyVersion")]

namespace ChaimieLauncher
{
    internal static class BuildInfo
    {
        public const string Version = "$version";
    }
}
"@
    [System.IO.File]::WriteAllText((Join-Path $build 'LauncherVersion.cs'), $launcherVersion,
        (New-Object System.Text.UTF8Encoding($false)))
    & $csc /nologo /target:winexe /platform:anycpu /optimize+ `
        "/win32icon:$(Join-Path $build 'icon.ico')" `
        "/out:$(Join-Path $package 'ChaimieLauncher.exe')" `
        /r:System.Windows.Forms.dll /r:System.Drawing.dll `
        /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll `
        (Join-Path $root 'launcher\ChaimieLauncher.cs') `
        (Join-Path $build 'LauncherVersion.cs')
    if ($LASTEXITCODE -ne 0) { throw 'launcher compile failed' }
    Write-Host "Built launcher"
} else {
    Write-Warning 'csc.exe not found; launcher was not compiled.'
}

if ($Installer) {
    $infoSource = Join-Path $root 'installer\JAVA-REQUIREMENT.txt'
    $infoTarget = Join-Path $package 'JAVA-REQUIREMENT.txt'
    $text = Get-Content -Raw -Encoding UTF8 $infoSource
    [System.IO.File]::WriteAllText($infoTarget, $text, (New-Object System.Text.UTF8Encoding($true)))

    $common = Join-Path $root 'installer\SetupCommon.cs'
    & $csc /nologo /target:winexe /platform:anycpu /optimize+ `
        "/win32icon:$(Join-Path $build 'icon.ico')" `
        "/out:$(Join-Path $package 'Uninstall.exe')" `
        /r:System.Windows.Forms.dll /r:System.Drawing.dll /r:System.Core.dll /r:Microsoft.CSharp.dll `
        /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll `
        $common (Join-Path $root 'installer\ChaimieUninstall.cs') `
        (Join-Path $build 'LauncherVersion.cs')
    if ($LASTEXITCODE -ne 0) { throw 'uninstaller compile failed' }
    Write-Host 'Built uninstaller'

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $payload = Join-Path $build 'payload.zip'
    if (Test-Path $payload) { Remove-Item $payload -Force }
    [System.IO.Compression.ZipFile]::CreateFromDirectory($package, $payload)

    $setupDir = Join-Path $build 'installer'
    New-Item -ItemType Directory -Force -Path $setupDir | Out-Null
    Get-ChildItem $setupDir -File | Remove-Item -Force
    $setup = Join-Path $setupDir "ChaimieDesktop-Setup-$version.exe"
    & $csc /nologo /target:winexe /platform:anycpu /optimize+ `
        "/win32icon:$(Join-Path $build 'icon.ico')" `
        "/out:$setup" `
        "/resource:$payload,payload.zip" `
        /r:System.Windows.Forms.dll /r:System.Drawing.dll /r:System.Core.dll /r:Microsoft.CSharp.dll `
        /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll `
        $common (Join-Path $root 'installer\ChaimieSetup.cs') `
        (Join-Path $build 'LauncherVersion.cs')
    if ($LASTEXITCODE -ne 0) { throw 'installer compile failed' }
    Write-Host "Built $setup"
}

Write-Host 'Done.'
