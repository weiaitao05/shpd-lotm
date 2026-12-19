param(
  [Parameter(Mandatory)][string]$InPath,
  [Parameter(Mandatory)][string]$OutPath,
  [int]$Col = 0,
  [int]$Row = 0,
  [int]$Cols = 3,
  [int]$Rows = 2
)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Image]::FromFile($InPath)
$cw = [int]($src.Width / $Cols); $ch = [int]($src.Height / $Rows)
$x = $Col * $cw; $y = $Row * $ch
$dst = New-Object System.Drawing.Bitmap $cw, $ch, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($dst)
$g.DrawImage($src, (New-Object System.Drawing.Rectangle 0, 0, $cw, $ch), (New-Object System.Drawing.Rectangle $x, $y, $cw, $ch), [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose(); $src.Dispose()
$dst.Save($OutPath, [System.Drawing.Imaging.ImageFormat]::Png)
$dst.Dispose()
Write-Output "cropped ${cw}x${ch} at col=$Col row=$Row -> $OutPath"
