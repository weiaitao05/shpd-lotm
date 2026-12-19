param(
  [Parameter(Mandatory)][string]$In,
  [Parameter(Mandatory)][string]$Out,
  [int]$CellH = 80,      # 目标每格高度（像素块数）
  [int]$Rows = 2,
  [int]$Scale = 6,       # 放大倍数
  [int]$Colors = 48      # 量化色数，0=不量化
)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$src = [System.Drawing.Bitmap]::new($In)
$tw = [int][Math]::Round($src.Width * ($CellH * $Rows) / $src.Height)
$th = $CellH * $Rows

# 1) 高质量缩小到目标像素网格
$small = New-Object System.Drawing.Bitmap($tw, $th, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = [System.Drawing.Graphics]::FromImage($small)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
$g.DrawImage($src, (New-Object System.Drawing.Rectangle 0, 0, $tw, $th))
$g.Dispose()
$src.Dispose()

# 2) 可选：调色板量化（减少颜色数，进一步去渐变）
if ($Colors -gt 0) {
  $levels = [Math]::Max(2, [int][Math]::Round([Math]::Pow($Colors, 1.0 / 3.0)))
  $step = [int][Math]::Ceiling(256 / $levels)
  for ($y = 0; $y -lt $th; $y++) {
    for ($x = 0; $x -lt $tw; $x++) {
      $c = $small.GetPixel($x, $y)
      if ($c.A -lt 8) { $small.SetPixel($x, $y, [System.Drawing.Color]::FromArgb(0, 0, 0, 0)); continue }
      $r = [Math]::Min(255, [int]([Math]::Round($c.R / $step) * $step))
      $gg = [Math]::Min(255, [int]([Math]::Round($c.G / $step) * $step))
      $b = [Math]::Min(255, [int]([Math]::Round($c.B / $step) * $step))
      $small.SetPixel($x, $y, [System.Drawing.Color]::FromArgb($c.A, $r, $gg, $b))
    }
  }
}

# 3) 最近邻放大（保留硬边）
$ow = $tw * $Scale; $oh = $th * $Scale
$big = New-Object System.Drawing.Bitmap($ow, $oh, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g2 = [System.Drawing.Graphics]::FromImage($big)
$g2.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g2.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$g2.DrawImage($small, 0, 0, $ow, $oh)
$g2.Dispose()

$small.Save(([IO.Path]::ChangeExtension($Out, ".1x.png")), [System.Drawing.Imaging.ImageFormat]::Png)
$big.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$small.Dispose(); $big.Dispose()
Write-Output "grid=${tw}x${th} -> ${ow}x${oh}  saved $Out"
