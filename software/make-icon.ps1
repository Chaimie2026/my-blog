param(
    [string]$OutDir = (Join-Path $PSScriptRoot 'build'),
    [string]$SourceImage = (Join-Path $PSScriptRoot 'assets\chaimie.png')
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$purple = [System.Drawing.Color]::FromArgb(0x7C, 0x5C, 0xFF)
$accent = [System.Drawing.Color]::FromArgb(0x2E, 0xE6, 0xC5)
$dark = [System.Drawing.Color]::FromArgb(0x0B, 0x0D, 0x12)
$white = [System.Drawing.Color]::FromArgb(230, 255, 255, 255)

$source = $null
if (Test-Path $SourceImage) {
    $source = [System.Drawing.Image]::FromFile((Resolve-Path $SourceImage))
    Write-Host "Using icon source: $SourceImage"
} else {
    Write-Warning "Icon source not found: $SourceImage (drawing fallback mark)"
}

function Draw-FallbackMark([System.Drawing.Graphics]$graphics, [int]$size) {
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $inset = [Math]::Max(1.0, $size * 0.035)
    $radius = $size * 0.27
    $diameter = $radius * 2
    $width = $size - $inset * 2
    $height = $size - $inset * 2
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $path.AddArc($inset, $inset, $diameter, $diameter, 180, 90)
    $path.AddArc($inset + $width - $diameter, $inset, $diameter, $diameter, 270, 90)
    $path.AddArc($inset + $width - $diameter, $inset + $height - $diameter, $diameter, $diameter, 0, 90)
    $path.AddArc($inset, $inset + $height - $diameter, $diameter, $diameter, 90, 90)
    $path.CloseFigure()

    $start = New-Object System.Drawing.Point(0, 0)
    $end = New-Object System.Drawing.Point($size, $size)
    $brush = New-Object System.Drawing.Drawing2D.LinearGradientBrush($start, $end, $purple, $accent)
    $graphics.FillPath($brush, $path)

    $ring = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(48, 255, 255, 255), [Math]::Max(1.0, $size / 40.0))
    $graphics.DrawPath($ring, $path)

    $fontSize = [Math]::Max(7.0, $size * 0.56)
    $font = New-Object System.Drawing.Font('Georgia', $fontSize, [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
    $format = New-Object System.Drawing.StringFormat
    $format.Alignment = [System.Drawing.StringAlignment]::Center
    $format.LineAlignment = [System.Drawing.StringAlignment]::Center
    $textRect = [System.Drawing.RectangleF]::new([float]0, [float](-$size * 0.04), [float]$size, [float]$size)
    $textBrush = New-Object System.Drawing.SolidBrush($dark)
    $graphics.DrawString('C', $font, $textBrush, $textRect, $format)

    $dotSize = [Math]::Max(1.5, $size * 0.10)
    $dotBrush = New-Object System.Drawing.SolidBrush($white)
    $graphics.FillEllipse($dotBrush, $size * 0.70, $size * 0.17, $dotSize, $dotSize)

    $brush.Dispose()
    $ring.Dispose()
    $font.Dispose()
    $format.Dispose()
    $textBrush.Dispose()
    $dotBrush.Dispose()
    $path.Dispose()
}

function New-BrandBitmap([int]$size) {
    $bitmap = New-Object System.Drawing.Bitmap($size, $size)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit

    if ($script:source -ne $null) {
        $graphics.DrawImage($script:source, 0, 0, $size, $size)
    } else {
        Draw-FallbackMark $graphics $size
    }

    $graphics.Dispose()
    return $bitmap
}

$pngPath = Join-Path $OutDir 'icon.png'
$preview = New-BrandBitmap 256
$preview.Save($pngPath, [System.Drawing.Imaging.ImageFormat]::Png)
$preview.Dispose()

$sizes = @(16, 24, 32, 48, 64, 128, 256)
$images = @()
foreach ($size in $sizes) {
    $bitmap = New-BrandBitmap $size
    $stream = New-Object System.IO.MemoryStream
    $bitmap.Save($stream, [System.Drawing.Imaging.ImageFormat]::Png)
    $bitmap.Dispose()
    $images += [PSCustomObject]@{ Size = $size; Bytes = $stream.ToArray() }
    $stream.Dispose()
}

$icoPath = Join-Path $OutDir 'icon.ico'
$file = [System.IO.File]::Create($icoPath)
$writer = New-Object System.IO.BinaryWriter($file)
$writer.Write([UInt16]0)
$writer.Write([UInt16]1)
$writer.Write([UInt16]$images.Count)
$offset = 6 + 16 * $images.Count
foreach ($image in $images) {
    $dimension = if ($image.Size -ge 256) { 0 } else { $image.Size }
    $writer.Write([Byte]$dimension)
    $writer.Write([Byte]$dimension)
    $writer.Write([Byte]0)
    $writer.Write([Byte]0)
    $writer.Write([UInt16]1)
    $writer.Write([UInt16]32)
    $writer.Write([UInt32]$image.Bytes.Length)
    $writer.Write([UInt32]$offset)
    $offset += $image.Bytes.Length
}
foreach ($image in $images) {
    $writer.Write($image.Bytes)
}
$writer.Flush()
$writer.Dispose()
$file.Dispose()

if ($source -ne $null) { $source.Dispose() }

Write-Host "Icons written to $OutDir"
