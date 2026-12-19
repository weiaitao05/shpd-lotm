param([switch]$Install)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$T = 'E:\shpd-web\tools\pixfx'
$FR = Join-Path $T 'frames'
$OUT = 'E:\shpd-web\core\src\main\assets\sprites\skeleton.png'
$blank = Join-Path $FR 'sk_blank.png'

$bm = New-Object System.Drawing.Bitmap 512, 32
$bm.Save($blank, [System.Drawing.Imaging.ImageFormat]::Png)
$bm.Dispose()

& (Join-Path $T 'MobArt2x.exe') $blank 24 30 (Join-Path $T 'puppet.txt') | Out-Null
& (Join-Path $T 'Down2x.exe') $blank 24 30 21 1 (Join-Path $FR 'sk_1x_chk.png') | Out-Null
& (Join-Path $T 'Zoom.exe') (Join-Path $FR 'sk_1x_chk.png') 12 15 20 (Join-Path $FR 'skA.png') '0,1,3,4,5,6,7' | Out-Null
& (Join-Path $T 'Zoom.exe') (Join-Path $FR 'sk_1x_chk.png') 12 15 20 (Join-Path $FR 'skB.png') '8,9,10,12,13,14' | Out-Null

if ($Install) {
    Copy-Item $blank $OUT -Force
    Write-Output ('installed ' + $OUT)
}
Write-Output 'done'
