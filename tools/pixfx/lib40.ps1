# 40x40 像素绘制库（ASCII art 生成器）— 1D 数组实现
$global:C = $null

function Reset-C {
  $c = New-Object 'string[]' 1600
  for($i=0;$i -lt 1600;$i++){ $c[$i]='.' }
  $global:C = $c
}

function Px([int]$x,[int]$y,[string]$ch){
  if($x -lt 0 -or $y -lt 0 -or $x -ge 40 -or $y -ge 40){return}
  ${global:C}[$y*40+$x] = $ch
}

function GetPx([int]$x,[int]$y){
  if($x -lt 0 -or $y -lt 0 -or $x -ge 40 -or $y -ge 40){return '.'}
  return ${global:C}[$y*40+$x]
}

function Box([int]$x0,[int]$y0,[int]$x1,[int]$y1,[string]$ch){
  for($y=$y0;$y -le $y1;$y++){ for($x=$x0;$x -le $x1;$x++){ Px $x $y $ch } }
}

function Trapz([int]$y0,[int]$y1,[double]$xl0,[double]$xr0,[double]$xl1,[double]$xr1,[string]$ch){
  $n = [Math]::Max(1,($y1-$y0))
  for($y=$y0;$y -le $y1;$y++){
    $t = ($y-$y0)/$n
    $l = [int][Math]::Round($xl0 + ($xl1-$xl0)*$t)
    $r = [int][Math]::Round($xr0 + ($xr1-$xr0)*$t)
    Box $l $y $r $y $ch
  }
}

function Ell([double]$cx,[double]$cy,[double]$rx,[double]$ry,[string]$ch){
  $x0=[int][Math]::Floor($cx-$rx); $x1=[int][Math]::Ceiling($cx+$rx)
  $y0=[int][Math]::Floor($cy-$ry); $y1=[int][Math]::Ceiling($cy+$ry)
  for($y=$y0;$y -le $y1;$y++){
    for($x=$x0;$x -le $x1;$x++){
      $dx=($x-$cx)/$rx; $dy=($y-$cy)/$ry
      if(($dx*$dx+$dy*$dy) -le 1.03){ Px $x $y $ch }
    }
  }
}

# horizontal trapezoid: interpolate y-range along x
function Trapx([int]$x0,[int]$x1,[double]$yt0,[double]$yb0,[double]$yt1,[double]$yb1,[string]$ch){
  $n = [Math]::Max(1,($x1-$x0))
  for($x=$x0;$x -le $x1;$x++){
    $t = ($x-$x0)/$n
    $yt = [int][Math]::Round($yt0 + ($yt1-$yt0)*$t)
    $yb = [int][Math]::Round($yb0 + ($yb1-$yb0)*$t)
    Box $x $yt $x $yb $ch
  }
}

function Line([int]$x0,[int]$y0,[int]$x1,[int]$y1,[string]$ch){
  $dx=[Math]::Abs($x1-$x0); $dy=[Math]::Abs($y1-$y0)
  $sx=1; if($x0 -gt $x1){$sx=-1}
  $sy=1; if($y0 -gt $y1){$sy=-1}
  $err=$dx-$dy; $x=$x0; $y=$y0
  while($true){
    Px $x $y $ch
    if($x -eq $x1 -and $y -eq $y1){break}
    $e2=2*$err
    if($e2 -gt -$dy){ $err-=$dy; $x+=$sx }
    if($e2 -lt $dx){ $err+=$dx; $y+=$sy }
  }
}

function ThickLine([int]$x0,[int]$y0,[int]$x1,[int]$y1,[string]$ch,[int]$r){
  Line $x0 $y0 $x1 $y1 $ch
  if($r -ge 1){
    Line ($x0+1) $y0 ($x1+1) $y1 $ch
    Line $x0 ($y0+1) $x1 ($y1+1) $ch
  }
}

# 扇形（以 cx,cy 为圆心向上）
function Fan([double]$cx,[double]$cy,[double]$rad,[int]$yTop,[int]$yBot,[string]$ch){
  for($y=$yTop;$y -le $yBot;$y++){
    for($x=0;$x -lt 40;$x++){
      $dx=$x-$cx; $dy=$y-$cy
      if(($dx*$dx+$dy*$dy) -le ($rad*$rad)){ Px $x $y $ch }
    }
  }
}

function Outline {
  $add = New-Object System.Collections.ArrayList
  for($y=0;$y -lt 40;$y++){
    for($x=0;$x -lt 40;$x++){
      if((GetPx $x $y) -ne '.'){continue}
      $hit=$false
      for($dyy=-1;$dyy -le 1;$dyy++){
        for($dxx=-1;$dxx -le 1;$dxx++){
          if($dxx -eq 0 -and $dyy -eq 0){continue}
          $v = GetPx ($x+$dxx) ($y+$dyy)
          if($v -ne '.' -and $v -ne 'K'){ $hit=$true; break }
        }
        if($hit){break}
      }
      if($hit){ [void]$add.Add(($y*40+$x)) }
    }
  }
  foreach($i in $add){ ${global:C}[$i]='K' }
}

function Pose-Lines {
  $rows = New-Object System.Collections.ArrayList
  for($y=0;$y -lt 40;$y++){
    $sb = New-Object System.Text.StringBuilder
    for($x=0;$x -lt 40;$x++){ [void]$sb.Append((GetPx $x $y)) }
    [void]$rows.Add($sb.ToString())
  }
  return ,$rows
}

function Write-Art([string]$path,[string]$palette,$poses,[string[]]$slots){
  $out = New-Object System.Collections.ArrayList
  [void]$out.Add('palette ' + $palette)
  foreach($p in $poses){
    [void]$out.Add('')
    [void]$out.Add('pose ' + $p.Name)
    foreach($l in $p.Lines){ [void]$out.Add($l) }
    [void]$out.Add('end')
  }
  [void]$out.Add('')
  foreach($s in $slots){ [void]$out.Add($s) }
  [System.IO.File]::WriteAllLines($path, $out.ToArray(), (New-Object System.Text.UTF8Encoding($false)))
  Write-Output ('wrote ' + $path + ' poses=' + $poses.Count)
}
