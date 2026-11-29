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
    & $csc /nologo /target:winexe /platform:anycpu /optimize+ `
        "/win32icon:$(Join-Path $build 'icon.ico')" `
        "/out:$(Join-Path $package 'ChaimieLauncher.exe')" `
        /r:System.Windows.Forms.dll /r:System.Drawing.dll `
        (Join-Path $root 'launcher\ChaimieLauncher.cs')
    if ($LASTEXITCODE -ne 0) { throw 'launcher compile failed' }
    Write-Host "Built launcher"
} else {
    Write-Warning 'csc.exe not found; launcher was not compiled.'
}

if ($Installer) {
    $iscc = $env:INNO_SETUP
    if (-not $iscc) { $iscc = Join-Path $env:TEMP 'innosetup\ISCC.exe' }
    if (-not (Test-Path $iscc)) { $iscc = 'C:\Program Files (x86)\Inno Setup 6\ISCC.exe' }
    if (-not (Test-Path $iscc)) {
        throw 'Inno Setup ISCC.exe not found. Install Inno Setup or set INNO_SETUP.'
    }
    $infoSource = Join-Path $root 'installer\JAVA-REQUIREMENT.txt'
    $infoTarget = Join-Path $package 'JAVA-REQUIREMENT.txt'
    $text = Get-Content -Raw -Encoding UTF8 $infoSource
    [System.IO.File]::WriteAllText($infoTarget, $text, (New-Object System.Text.UTF8Encoding($true)))
    & $iscc (Join-Path $root 'installer\ChaimieDesktop.iss')
    if ($LASTEXITCODE -ne 0) { throw 'Inno Setup failed' }
}

Write-Host 'Done.'
