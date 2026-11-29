$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$src = Join-Path $root 'src'
$classes = Join-Path $root 'build\classes'
$output = Join-Path $root 'build\ChaimieDesktop.jar'

if ($env:JAVA_HOME) {
    $javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
    $jar = Join-Path $env:JAVA_HOME 'bin\jar.exe'
} else {
    $javac = (Get-Command javac).Source
    $jar = (Get-Command jar).Source
}

New-Item -ItemType Directory -Force -Path $classes | Out-Null
Get-ChildItem $classes -Recurse -File | Remove-Item -Force

$sources = Get-ChildItem (Join-Path $src 'com\chaimie\desktop') -Filter '*.java' |
    ForEach-Object { $_.FullName }

& $javac -encoding UTF-8 -d $classes $sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

& $jar --create --file $output --main-class com.chaimie.desktop.ChaimieDesktopApp -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }

Write-Host "Built $output"
