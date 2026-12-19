param(
    [Parameter(Mandatory=$true)][int]$W,
    [Parameter(Mandatory=$true)][int]$H,
    [Parameter(Mandatory=$true)][int]$Fw,
    [Parameter(Mandatory=$true)][int]$Fh,
    [Parameter(Mandatory=$true)][string]$Art,
    [string]$Out = '',
    [int]$Zoom = 10,
    [string]$Frames = '0,1,2,3,4,5,6,7'
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$T = 'E:\shpd-web\tools\pixfx'
$FR = Join-Path $T 'frames'
$name = [System.IO.Path]::GetFileNameWithoutExtension($Art)
$blank = Join-Path $FR ($name + '_sheet.png')

$bm = New-Object System.Drawing.Bitmap $W, $H
$bm.Save($blank, [System.Drawing.Imaging.ImageFormat]::Png)
$bm.Dispose()

& (Join-Path $T 'MobArt2x.exe') $blank $Fw $Fh $Art | Out-Null

if ($Out -ne '') { Copy-Item $blank $Out -Force }

$fw1 = $Fw / 2
$fh1 = $Fh / 2
$cols = $W / $Fw
$rows = $H / $Fh
$onex = Join-Path $FR ($name + '_1x.png')
& (Join-Path $T 'Down2x.exe') $blank $Fw $Fh $cols $rows $onex | Out-Null
& (Join-Path $T 'Zoom.exe') $onex $fw1 $fh1 $Zoom (Join-Path $FR ($name + '_prev.png')) $Frames | Out-Null
Write-Output ('ok ' + $name + ' -> ' + $onex)
