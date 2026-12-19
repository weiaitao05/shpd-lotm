param(
  [Parameter(Mandatory)][string]$InPath,
  [Parameter(Mandatory)][string]$OutPath,
  [int]$Colors = 125
)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$bmp = [System.Drawing.Image]::FromFile($InPath)
$w = $bmp.Width; $h = $bmp.Height
$rect = New-Object System.Drawing.Rectangle 0, 0, $w, $h
$d = $bmp.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadOnly, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$stride = $d.Stride
$buf = New-Object byte[] ($stride * $h)
[System.Runtime.InteropServices.Marshal]::Copy($d.Scan0, $buf, 0, $buf.Length)
$bmp.UnlockBits($d)
$bmp.Dispose()

# ---- 1) 统计主色（每通道 5 位，使用真实均值，不偏色）----
$buckets = @{}
for ($y = 0; $y -lt $h; $y++) {
  $row = $y * $stride
  for ($x = 0; $x -lt $w; $x++) {
    $i = $row + $x * 4
    if ([int]$buf[$i + 3] -lt 8) { continue }
    $bb = [int]$buf[$i]; $gg = [int]$buf[$i + 1]; $rr = [int]$buf[$i + 2]
    $key = (($rr -shr 3) -shl 10) -bor (($gg -shr 3) -shl 5) -bor ($bb -shr 3)
    $v = $buckets[$key]
    if ($null -eq $v) { $buckets[$key] = @(1, $rr, $gg, $bb) }
    else { $v[0]++; $v[1] += $rr; $v[2] += $gg; $v[3] += $bb }
  }
}

$tops = $buckets.GetEnumerator() | Sort-Object { $_.Value[0] } -Descending | Select-Object -First $Colors
$palR = New-Object 'System.Collections.Generic.List[int]'
$palG = New-Object 'System.Collections.Generic.List[int]'
$palB = New-Object 'System.Collections.Generic.List[int]'
foreach ($e in $tops) {
  $v = $e.Value; $n = $v[0]
  $palR.Add([int][Math]::Round($v[1] / $n))
  $palG.Add([int][Math]::Round($v[2] / $n))
  $palB.Add([int][Math]::Round($v[3] / $n))
}
$pc = $palR.Count

# ---- 2) 预计算 4bit/通道 LUT：每个格子映射到最近的调色板颜色 ----
$lut = New-Object int[] 4096
for ($ri = 0; $ri -lt 16; $ri++) {
  for ($gi = 0; $gi -lt 16; $gi++) {
    for ($bi = 0; $bi -lt 16; $bi++) {
      $r = $ri * 16 + 8; $g = $gi * 16 + 8; $b = $bi * 16 + 8
      $best = 0; $bestd = [double]::MaxValue
      for ($p = 0; $p -lt $pc; $p++) {
        $dr = $r - $palR[$p]; $dg = $g - $palG[$p]; $db = $b - $palB[$p]
        $dist = [double]$dr * $dr + [double]$dg * $dg + [double]$db * $db
        if ($dist -lt $bestd) { $bestd = $dist; $best = $p }
      }
      $lut[($ri -shl 8) -bor ($gi -shl 4) -bor $bi] = $best
    }
  }
}

# ---- 3) 全图映射（分辨率完全不变）----
$out = New-Object System.Drawing.Bitmap $w, $h, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$od = $out.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::WriteOnly, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$ostride = $od.Stride
$obuf = New-Object byte[] ($ostride * $h)
for ($y = 0; $y -lt $h; $y++) {
  $row = $y * $stride; $orow = $y * $ostride
  for ($x = 0; $x -lt $w; $x++) {
    $i = $row + $x * 4; $oi = $orow + $x * 4
    $a = [int]$buf[$i + 3]
    if ($a -lt 8) { $obuf[$oi] = 0; $obuf[$oi + 1] = 0; $obuf[$oi + 2] = 0; $obuf[$oi + 3] = 0; continue }
    $r = [int]$buf[$i + 2]; $g = [int]$buf[$i + 1]; $b = [int]$buf[$i]
    $li = $lut[(($r -shr 4) -shl 8) -bor (($g -shr 4) -shl 4) -bor ($b -shr 4)]
    $obuf[$oi] = [byte]$palB[$li]
    $obuf[$oi + 1] = [byte]$palG[$li]
    $obuf[$oi + 2] = [byte]$palR[$li]
    $obuf[$oi + 3] = [byte]$a
  }
}
[System.Runtime.InteropServices.Marshal]::Copy($obuf, 0, $od.Scan0, $obuf.Length)
$out.UnlockBits($od)
$out.Save($OutPath, [System.Drawing.Imaging.ImageFormat]::Png)
$out.Dispose()
Write-Output "palette=$pc colors, size=${w}x${h} (unchanged) -> $OutPath"
