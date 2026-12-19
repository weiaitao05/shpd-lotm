param(
    [Parameter(Mandatory=$true)][string]$Sheet,
    [Parameter(Mandatory=$true)][string]$OutFile,
    [int]$Index = 163
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$sx = ($Index % 16) * 16
$sy = [int]([math]::Floor($Index / 16)) * 16
$rect = [System.Drawing.Rectangle]::new($sx, $sy, 16, 16)
$crop = $src.Clone($rect, $src.PixelFormat)

$angles = @(0, 90, 180, 270)
$zoom = 8
$box = 24 * $zoom
$pad = 10
$w = ($box + $pad) * $angles.Count
$h = $box + 30

[System.Drawing.Bitmap]$bmp = [System.Drawing.Bitmap]::new($w, $h)
[System.Drawing.Graphics]$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.Clear([System.Drawing.Color]::FromArgb(255, 18, 18, 22))
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor

$font = [System.Drawing.Font]::new('Consolas', 12)
$brush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::White)

for ($i = 0; $i -lt $angles.Count; $i++) {
    $a = $angles[$i]
    $cx = $i * ($box + $pad) + $box / 2
    $cy = $box / 2 + 5

    $state = $g.Save()
    $g.TranslateTransform($cx, $cy)
    $g.RotateTransform($a)
    $g.DrawImage($crop, -12 * $zoom / 2, -12 * $zoom / 2, 16 * $zoom, 16 * $zoom)
    $g.Restore($state)

    $label = switch ($a) { 0 { 'up' } 90 { 'right' } 180 { 'down' } 270 { 'left' } }
    $g.DrawString($label, $font, $brush, $i * ($box + $pad) + 5, $box + 5)
}

$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose(); $crop.Dispose(); $src.Dispose(); $font.Dispose(); $brush.Dispose()
Write-Output 'done'
