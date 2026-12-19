param(
    [switch]$Install
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$T  = 'E:\shpd-web\tools\pixfx'
$FR = Join-Path $T 'frames'
$SP = 'E:\shpd-web\core\src\main\assets\sprites'

# atlas params: width height frameW frameH  slot=frameFile map
$jobs = @(
    @{ name='bat';      w=256; h=32;  fw=30; fh=30; map=@{0='bat0';1='bat1';2='bat2';3='bat3';4='bat4';5='bat5';6='bat6';7='bat7'} },
    @{ name='slime';    w=256; h=64;  fw=28; fh=24; map=@{0='s0';1='s1';2='s2';4='s4';5='s5';6='s6';7='s7';8='s3'} },
    @{ name='gnoll';    w=512; h=128; fw=24; fh=30; map=@{0='f0';1='f1';2='f2';3='f3';4='f4';5='f5';6='f6';7='f7';8='f8';9='f9';10='f10'} },
    @{ name='skeleton'; w=512; h=32;  fw=24; fh=30; map=@{0='p0';1='p3';2='p2';3='p12';4='p4';5='p5';6='p6';7='p7';8='p9';9='p10';10='p11';12='p13';13='p14';14='p15'} },
    @{ name='crab';     w=512; h=128; fw=32; fh=32; map=@{0='c0';1='c1';2='c2';3='c3';4='c4';5='c5';6='c6';7='c7';8='c8';9='c8';10='c10';11='c11';12='c12';13='c13';14='c14'} }
)

foreach ($j in $jobs) {
    $bm = New-Object System.Drawing.Bitmap $j.w, $j.h
    $g  = [System.Drawing.Graphics]::FromImage($bm)
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $cols = [int]($j.w / $j.fw)

    foreach ($slot in ($j.map.Keys | Sort-Object)) {
        $f = Join-Path $FR ($j.map[$slot] + '.png')
        if (-not (Test-Path $f)) { Write-Output ("MISS " + $f); continue }
        $img = [System.Drawing.Image]::FromFile($f)
        $x = ($slot % $cols) * $j.fw
        $y = [math]::Floor($slot / $cols) * $j.fh
        $g.DrawImage($img, $x, $y, $j.fw, $j.fh)
        $img.Dispose()
    }
    $g.Dispose()

    # crab slot 9 was traced from a near-white source blob; mute it to bone tone
    if ($j.name -eq 'crab') {
        for ($y = 0; $y -lt $bm.Height; $y++) {
            for ($x = 0; $x -lt $bm.Width; $x++) {
                $c = $bm.GetPixel($x, $y)
                if ($c.A -gt 0 -and $c.R -gt 205 -and $c.G -gt 205 -and $c.B -gt 205) {
                    $bm.SetPixel($x, $y, [System.Drawing.Color]::FromArgb(255, 168, 156, 132))
                }
            }
        }
    }

    $out = Join-Path $FR ('new_' + $j.name + '.png')
    $bm.Save($out, [System.Drawing.Imaging.ImageFormat]::Png)
    $bm.Dispose()
    Write-Output ("composed " + $out)

    if ($Install) {
        Copy-Item $out (Join-Path $SP ($j.name + '.png')) -Force
        Write-Output ("installed " + $j.name)
    }
}
