param(
    [string]$Out,
    [int]$Zoom = 8,
    [string[]]$Files
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$imgList = @()
foreach ($f in $Files) {
    if (Test-Path $f) { $imgList += ,([System.Drawing.Image]::FromFile($f)) }
    else { Write-Output ('MISS ' + $f) }
}
if ($imgList.Count -eq 0) { Write-Output 'no files'; exit 1 }

$cw = 0; $ch = 0
foreach ($i in $imgList) { if ($i.Width -gt $cw) { $cw = $i.Width }; if ($i.Height -gt $ch) { $ch = $i.Height } }
$gap = 2
$W = ($cw * $Zoom + $gap * $Zoom) * $imgList.Count
$H = $ch * $Zoom

$bm = New-Object System.Drawing.Bitmap $W, $H
$g = [System.Drawing.Graphics]::FromImage($bm)
$g.Clear([System.Drawing.Color]::FromArgb(255, 40, 40, 48))
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half

for ($n = 0; $n -lt $imgList.Count; $n++) {
    $img = $imgList[$n]
    $x = $n * ($cw + $gap) * $Zoom
    $g.DrawImage($img, $x, 0, $img.Width * $Zoom, $img.Height * $Zoom)
    $img.Dispose()
}
$g.Dispose()
$bm.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$bm.Dispose()
Write-Output ("strip " + $Out + " " + $W + "x" + $H)
