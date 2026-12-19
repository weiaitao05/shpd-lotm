param([string]$Sheet, [int]$Y = 693, [int]$Thr = 232)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$w = $src.Width
$prev = $null
for ($x = 0; $x -lt $w; $x++) {
    $c = $src.GetPixel($x, $Y)
    $k = if ($c.R -ge $Thr) { 'B' } else { 'd' }
    if ($k -ne $prev) { Write-Output ("x=$x $k $($c.R),$($c.G),$($c.B)"); $prev = $k }
}
$src.Dispose()
