param([Parameter(Mandatory=$true)][string]$Sheet, [int]$Thr = 225)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Bitmap]::FromFile($Sheet)
$w = $src.Width; $h = $src.Height
Write-Output "size ${w}x${h}"

$colHit = New-Object 'int[]' $w
$rowHit = New-Object 'int[]' $h
for ($y = 0; $y -lt $h; $y++) {
    for ($x = 0; $x -lt $w; $x++) {
        $c = $src.GetPixel($x, $y)
        if ($c.R -ge $Thr) { $colHit[$x]++; $rowHit[$y]++ }
    }
}
function Bands([int[]]$hit, [int]$total) {
    $out = @(); $s = -1; $p = -2
    for ($i = 0; $i -lt $hit.Length; $i++) {
        if ($hit[$i] -gt ($total * 0.5)) {
            if ($s -lt 0) { $s = $i }
            $p = $i
        } else {
            if ($s -ge 0) { $out += ,@($s, $p); $s = -1 }
        }
    }
    if ($s -ge 0) { $out += ,@($s, $p) }
    return $out
}
$cb = Bands $colHit $h
$rb = Bands $rowHit $w
Write-Output ("colBands: " + (($cb | ForEach-Object { "$($_[0])-$($_[1])" }) -join ' | '))
Write-Output ("rowBands: " + (($rb | ForEach-Object { "$($_[0])-$($_[1])" }) -join ' | '))
$src.Dispose()
