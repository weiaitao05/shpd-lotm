param([string]$Sheet, [int]$Y = 600)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$w = $src.Width
$prev = $null
for ($x = 0; $x -lt $w; $x++) {
    $c = $src.GetPixel($x, $Y)
    $k = "$($c.R),$($c.G),$($c.B)"
    if ($k -ne $prev) { Write-Output ("x=$x $k"); $prev = $k }
}
$src.Dispose()
