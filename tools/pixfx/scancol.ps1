param([string]$Sheet, [int]$X = 100, [int]$Step = 1)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$h = $src.Height
$prev = $null
for ($y = 0; $y -lt $h; $y += $Step) {
    $c = $src.GetPixel($X, $y)
    $k = if ($c.R -ge 232) { 'BRIGHT' } else { 'dark' }
    if ($k -ne $prev) { Write-Output ("y=$y $k $($c.R),$($c.G),$($c.B)"); $prev = $k }
}
$src.Dispose()
