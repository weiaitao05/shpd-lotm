param([Parameter(Mandatory)][string]$InPath, [int]$Cols = 3, [int]$Rows = 2, [int]$Tol = 34)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$bmp = [System.Drawing.Image]::FromFile($InPath)
$w = $bmp.Width; $h = $bmp.Height
$rect = New-Object System.Drawing.Rectangle 0, 0, $w, $h
$d = $bmp.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadOnly, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$stride = $d.Stride
$buf = New-Object byte[] ($stride * $h)
[System.Runtime.InteropServices.Marshal]::Copy($d.Scan0, $buf, 0, $buf.Length)
$bmp.UnlockBits($d); $bmp.Dispose()

$bgB = [int]$buf[0]; $bgG = [int]$buf[1]; $bgR = [int]$buf[2]

$cw = [int]($w / $Cols); $ch = [int]($h / $Rows)
for ($ry = 0; $ry -lt $Rows; $ry++) {
  for ($rx = 0; $rx -lt $Cols; $rx++) {
    $x0 = $rx * $cw; $y0 = $ry * $ch
    $minX = 99999; $maxX = -1; $minY = 99999; $maxY = -1
    for ($y = $y0; $y -lt $y0 + $ch; $y++) {
      $row = $y * $stride
      for ($x = $x0; $x -lt $x0 + $cw; $x++) {
        $i = $row + $x * 4
        if ([int]$buf[$i + 3] -lt 8) { continue }
        $db = [Math]::Abs([int]$buf[$i] - $bgB)
        $dg = [Math]::Abs([int]$buf[$i + 1] - $bgG)
        $dr = [Math]::Abs([int]$buf[$i + 2] - $bgR)
        if (($db + $dg + $dr) -le $Tol) { continue }
        if ($x -lt $minX) { $minX = $x }; if ($x -gt $maxX) { $maxX = $x }
        if ($y -lt $minY) { $minY = $y }; if ($y -gt $maxY) { $maxY = $y }
      }
    }
    if ($maxX -lt 0) { Write-Output "cell[$ry,$rx] empty"; continue }
    $bw = $maxX - $minX + 1; $bh = $maxY - $minY + 1
    # 顶部 22% 区域的最大行宽，近似头宽
    $headTop = $minY; $headBot = $minY + [int]($bh * 0.22)
    $maxRowW = 0
    for ($y = $headTop; $y -le $headBot; $y++) {
      $rowMin = 99999; $rowMax = -1
      $row = $y * $stride
      for ($x = $minX; $x -le $maxX; $x++) {
        $i = $row + $x * 4
        if ([int]$buf[$i + 3] -lt 8) { continue }
        $db = [Math]::Abs([int]$buf[$i] - $bgB)
        $dg = [Math]::Abs([int]$buf[$i + 1] - $bgG)
        $dr = [Math]::Abs([int]$buf[$i + 2] - $bgR)
        if (($db + $dg + $dr) -le $Tol) { continue }
        if ($x -lt $rowMin) { $rowMin = $x }; if ($x -gt $rowMax) { $rowMax = $x }
      }
      if ($rowMax -ge 0) { $rw = $rowMax - $rowMin + 1; if ($rw -gt $maxRowW) { $maxRowW = $rw } }
    }
    $ratio = if ($maxRowW -gt 0) { [Math]::Round($bh / $maxRowW, 2) } else { 0 }
    $headPct = if ($bh -gt 0) { [Math]::Round(100.0 * $maxRowW / $bh, 1) } else { 0 }
    Write-Output ("cell[{0},{1}] bbox={2}x{3} headW={4} height/headW={5} headW/height={6}%" -f $ry, $rx, $bw, $bh, $maxRowW, $ratio, $headPct)
  }
}
