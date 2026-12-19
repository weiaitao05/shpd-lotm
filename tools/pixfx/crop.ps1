param(
    [Parameter(Mandatory=$true)][string]$Sheet,
    [Parameter(Mandatory=$true)][string]$OutFile,
    [Parameter(Mandatory=$true)][string]$Indices,
    [int]$Zoom = 8,
    [int]$PerRow = 9
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$cells = @($Indices.Split(',') | ForEach-Object { [int]$_.Trim() })
$cols = [Math]::Min($PerRow, $cells.Count)
$rows = [int][Math]::Ceiling($cells.Count / $PerRow)
$cw = 16 * $Zoom
$ch = 16 * $Zoom
$outW = $cw * $cols
$outH = $ch * $rows

[System.Drawing.Bitmap]$bmp = [System.Drawing.Bitmap]::new($outW, $outH)
[System.Drawing.Graphics]$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half

[System.Drawing.SolidBrush]$bg = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(255, 18, 18, 22))
$g.FillRectangle($bg, 0, 0, $outW, $outH)

[System.Drawing.Pen]$pen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 90, 90, 110), 1)

for ($i = 0; $i -lt $cells.Count; $i++) {
    [int]$idx = $cells[$i]
    [int]$sx = ($idx % 16) * 16
    [int]$sy = [int]([math]::Floor($idx / 16)) * 16
    [System.Drawing.Rectangle]$rect = [System.Drawing.Rectangle]::new($sx, $sy, 16, 16)
    [System.Drawing.Bitmap]$crop = $src.Clone($rect, $src.PixelFormat)
    [int]$cx = ($i % $PerRow) * $cw
    [int]$cy = [int]([math]::Floor($i / $PerRow)) * $ch
    $g.DrawImage($crop, $cx, $cy, $cw, $ch)
    $crop.Dispose()
    $g.DrawRectangle($pen, $cx, $cy, $cw - 1, $ch - 1)
}

$bmp.Save($OutFile, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose(); $pen.Dispose(); $bg.Dispose(); $src.Dispose()
Write-Output 'done'
