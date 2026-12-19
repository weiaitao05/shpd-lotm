param(
    [string]$Sheet = 'E:\shpd-web\tools\pixfx\frames\puppet_set.jpg',
    [switch]$PreviewOnly
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$T = 'E:\shpd-web\tools\pixfx'
$FR = Join-Path $T 'frames'
$OUT = 'E:\shpd-web\core\src\main\assets\sprites\skeleton.png'
$PAL = 'K=101014,C=323642,N=4A5464,S=F8F0DE,M=E3D3B4,W=D8A45C'
$FW = 12
$FH = 15

# slot / crop box 310x432, bottom aligned to subject bbox bottom
$frames = @(
    @{ slot = 0;  x = 63;   y = 231;  nm = 'idle' },
    @{ slot = 1;  x = 68;   y = 1280; nm = 'stand' },
    @{ slot = 2;  x = 395;  y = 231;  nm = 'raise' },
    @{ slot = 3;  x = 1084; y = 235;  nm = 'hunch' },
    @{ slot = 4;  x = 69;   y = 925;  nm = 'walkA' },
    @{ slot = 5;  x = 398;  y = 921;  nm = 'walkB' },
    @{ slot = 6;  x = 740;  y = 914;  nm = 'walkC' },
    @{ slot = 7;  x = 1072; y = 914;  nm = 'walkD' },
    @{ slot = 8;  x = 395;  y = 231;  nm = 'raise2' },
    @{ slot = 9;  x = 400;  y = 1280; nm = 'armsup' },
    @{ slot = 10; x = 1084; y = 235;  nm = 'hunch2' },
    @{ slot = 12; x = 395;  y = 2040; nm = 'collapsed' },
    @{ slot = 13; x = 737;  y = 2051; nm = 'pieces' },
    @{ slot = 14; x = 53;   y = 2054; nm = 'curled' }
)

function Get-BodyWidth([string]$path) {
    $b = [System.Drawing.Bitmap]::FromFile($path)
    $x0 = 9999
    $x1 = -1
    for ($y = 0; $y -lt $b.Height; $y++) {
        for ($x = 0; $x -lt $b.Width; $x++) {
            if ($b.GetPixel($x, $y).A -gt 8) {
                if ($x -lt $x0) { $x0 = $x }
                if ($x -gt $x1) { $x1 = $x }
            }
        }
    }
    $b.Dispose()
    if ($x1 -lt 0) { return 0 }
    return ($x1 - $x0 + 1)
}

$sheetPath = Join-Path $FR 'sk_blank.png'
$bm = New-Object System.Drawing.Bitmap 512, 32
$bm.Save($sheetPath, [System.Drawing.Imaging.ImageFormat]::Png)
$bm.Dispose()

$putArgs = @()
foreach ($f in $frames) {
    $tmp = Join-Path $FR ('sk_t' + $f.slot + '.png')
    $prev = Join-Path $FR ('sk_t' + $f.slot + '_prev.png')
    & (Join-Path $T 'TraceSprite.exe') $Sheet $tmp $f.x $f.y 310 432 $FW $FH $PAL $prev 16 55 | Out-Null
    $bw = Get-BodyWidth $tmp
    $sx = 100
    if ($bw -gt 0) { $sx = [Math]::Min(140, [int](1100.0 / $bw)) }
    $scaled = Join-Path $FR ('sk_s' + $f.slot + '.png')
    & (Join-Path $T 'Scale.exe') $tmp $scaled $FW $FH $sx 100 1 | Out-Null
    $up = Join-Path $FR ('sk_u' + $f.slot + '.png')
    & (Join-Path $T 'Up2x.exe') $scaled $up | Out-Null
    Write-Output ('slot {0} {1,-10} bodyW={2} sx={3}%' -f $f.slot, $f.nm, $bw, $sx)
    $putArgs += @([string]$f.slot, $up)
}
& (Join-Path $T 'SheetPut.exe') $sheetPath 24 30 @putArgs | Out-Null

if ($PreviewOnly) {
    & (Join-Path $T 'Down2x.exe') $sheetPath 24 30 21 1 (Join-Path $FR 'sk_1x_chk.png') | Out-Null
} else {
    Copy-Item $sheetPath $OUT -Force
    & (Join-Path $T 'Down2x.exe') $OUT 24 30 21 1 (Join-Path $FR 'sk_1x_chk.png') | Out-Null
    Write-Output ('installed ' + $OUT)
}
& (Join-Path $T 'Zoom.exe') (Join-Path $FR 'sk_1x_chk.png') 12 15 16 (Join-Path $FR 'sk_sheet_preview.png') ((0..14) -join ',') | Out-Null
Write-Output 'preview done'
