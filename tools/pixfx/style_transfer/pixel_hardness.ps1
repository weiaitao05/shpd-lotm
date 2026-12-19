param([string[]]$Files, [int]$Step = 2)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

foreach ($f in $Files) {
  $bmp = [System.Drawing.Bitmap]::new($f)
  $w = $bmp.Width; $h = $bmp.Height
  $colors = New-Object 'System.Collections.Generic.HashSet[int]'
  $bins = @{ same = 0; tiny = 0; small = 0; mid = 0; hard = 0 }
  $tot = 0
  $stepX = $Step; $stepY = $Step
  for ($y = 0; $y -lt $h - $stepY; $y += $stepY) {
    for ($x = 0; $x -lt $w - $stepX; $x += $stepX) {
      $c1 = $bmp.GetPixel($x, $y); $c2 = $bmp.GetPixel($x + 1, $y)
      [void]$colors.Add(($c1.R -shl 16) -bor ($c1.G -shl 8) -bor $c1.B)
      $d = [Math]::Abs($c1.R - $c2.R) + [Math]::Abs($c1.G - $c2.G) + [Math]::Abs($c1.B - $c2.B)
      $tot++
      if ($d -eq 0) { $bins.same++ }
      elseif ($d -le 9) { $bins.tiny++ }
      elseif ($d -le 24) { $bins.small++ }
      elseif ($d -le 60) { $bins.mid++ }
      else { $bins.hard++ }
    }
  }
  $pctSame = [Math]::Round(100.0 * $bins.same / $tot, 1)
  $pctTiny = [Math]::Round(100.0 * $bins.tiny / $tot, 1)
  $pctSmall = [Math]::Round(100.0 * $bins.small / $tot, 1)
  $pctMid = [Math]::Round(100.0 * $bins.mid / $tot, 1)
  $pctHard = [Math]::Round(100.0 * $bins.hard / $tot, 1)
  Write-Output "=== $([IO.Path]::GetFileName($f)) ($w x $h) ==="
  Write-Output "  unique_colors(sampled)=$($colors.Count)  variables=$tot"
  Write-Output "  identical=$pctSame%  tiny(1-9)=$pctTiny%  small(10-24)=$pctSmall%  mid(25-60)=$pctMid%  hard(>60)=$pctHard%"
  $bmp.Dispose()
}
