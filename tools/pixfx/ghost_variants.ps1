Add-Type -AssemblyName System.Drawing
. 'E:\shpd-web\tools\pixfx\lib40.ps1'

$global:DY = 0
function Y([int]$v){ return ($v + $global:DY) }

# palette
$palStr = 'K=101A1C V=16282C D=22443E M=3A7A68 L=58A88E H=8ACFB4 B=D8CCB2 b=A89878 G=6CF5A8 g=2E7A52 E=D8FFE8'
$pal = @{}
foreach($tok in $palStr -split ' '){ $kv=$tok -split '='; $pal[$kv[0]]=$kv[1] }

# translucent pass: black outline -> dark green g
function TPass {
  for($i=0;$i -lt 1600;$i++){ if(${global:C}[$i] -eq 'K'){ ${global:C}[$i]='g' } }
}

# face: hollow eyes + mouth on bright head
function Face {
  Box 15 10 17 13 'V'
  Box 22 10 24 13 'V'
  Px 16 11 'E'; Px 23 11 'E'
  Box 18 15 21 17 'V'
}

# ---- Variant 1: 经典床单幽灵 ----
function Draw-V1 {
  Reset-C
  Ell 20 12 7.2 6.8 'g'
  Ell 20 11.5 5.6 5.2 'G'
  Ell 20 10.5 3.8 3.4 'E'
  # body flaring to wavy 3-scallop hem
  for($x=11;$x -le 29;$x++){
    $d=[Math]::Abs($x-20)
    $bump = [int][Math]::Round(2.5*[Math]::Cos(($x-11)*0.62))
    $bot = 29 + $bump
    if($d -lt 3){ $bot += 2 }
    Box $x 16 $x $bot 'g'
  }
  for($x=14;$x -le 26;$x++){
    $d=[Math]::Abs($x-20)
    $bump = [int][Math]::Round(2.5*[Math]::Cos(($x-11)*0.62))
    $bot = 29 + $bump
    if($d -lt 3){ $bot += 2 }
    Box $x 17 $x ($bot-1) 'G'
  }
  Box 18 18 22 20 'E'
  Face
  # a few wisp pixels below center (tail), not legs
  Px 19 34 'g'; Px 20 35 'g'; Px 19 36 'G'
  Outline; TPass
  return Pose-Lines
}

# ---- Variant 2: 兜帽幽魂 ----
function Draw-V2 {
  Reset-C
  # dark hood arch (M/D) framing glowing face
  Trapz 4 14 13 27 10 30 'M'     # hood outer
  Trapz 5 14 14 26 11 29 'D'
  # hood peak
  Trapz 2 6 17 23 13 27 'M'
  Box 19 2 21 5 'M'
  # glowing face inside hood
  Box 15 9 25 16 'g'
  Box 16 9 24 15 'G'
  Box 18 10 22 13 'E'
  # hollow eyes
  Box 16 11 18 13 'V'; Box 22 11 24 13 'V'
  Px 17 12 'E'; Px 23 12 'E'
  Box 19 15 21 16 'V'
  # body robe, dark merging to green wispy tail
  Trapz 16 30 11 29 13 27 'M'
  Trapz 17 29 13 27 14 26 'D'
  Trapz 22 34 13 27 17 23 'g'
  Trapz 23 33 14 26 17 23 'G'
  Px 19 36 'g'; Px 20 37 'g'; Px 18 35 'G'
  # integrated soul-fire wisp rising along right edge (not a detached blob)
  Line 29 12 30 8 'G'; Px 30 7 'E'; Px 29 6 'g'
  Line 11 14 10 10 'G'; Px 10 9 'g'
  Outline; TPass
  return Pose-Lines
}

# ---- Variant 3: 魂焰灵体 (whole body is a tall flame) ----
function Draw-V3 {
  Reset-C
  # tall flame teardrop body, narrow, tapering to wisp at bottom
  for($x=12;$x -le 28;$x++){
    $d=[Math]::Abs($x-20)
    # half-width profile: wide at y~14, narrow top and bottom
    # compute top and bottom for this column
    $top = 6 + [int][Math]::Round($d*0.7)
    $bot = 32 - [int][Math]::Round($d*0.9)
    if($top -lt 6){$top=6}
    Box $x $top $x $bot 'g'
  }
  # bright inner
  for($x=15;$x -le 25;$x++){
    $d=[Math]::Abs($x-20)
    $top = 8 + [int][Math]::Round($d*0.7)
    $bot = 30 - [int][Math]::Round($d*0.9)
    Box $x $top $x $bot 'G'
  }
  # white core upper
  for($x=18;$x -le 22;$x++){
    Box $x 10 $x 16 'E'
  }
  # flame flickers on edges (irregular)
  Px 12 12 'g'; Px 28 14 'g'; Px 13 20 'g'; Px 27 22 'g'
  Px 14 28 'g'; Px 26 27 'g'
  # face in upper bright core
  Box 17 11 18 13 'V'; Box 22 11 23 13 'V'
  Px 17 12 'E'; Px 22 12 'E'
  Box 19 15 21 16 'V'
  # wisp tail
  Px 19 34 'g'; Px 20 35 'G'; Px 19 36 'g'; Px 21 33 'g'
  Outline; TPass
  return Pose-Lines
}

# ---- Variant 4: 当前概念修版 (去掉脱离的火团，火焰融入身体边缘) ----
function Draw-V4 {
  Reset-C
  Ell 20 12 6.8 6.3 'g'
  Ell 20 11.5 5.5 5.0 'G'
  Ell 20 10.5 3.6 3.1 'E'
  for($x=10;$x -le 29;$x++){
    $w=[int][Math]::Round(2.0*[Math]::Sin(($x-9)*0.55))
    $d=[Math]::Abs($x-19.5); $tail=0
    if($d -lt 2.6){ $tail=[int][Math]::Round(3.0*(1.0-$d/2.6)) }
    Box $x 16 $x (30+$w+$tail) 'g'
  }
  for($x=13;$x -le 26;$x++){
    $w=[int][Math]::Round(2.0*[Math]::Sin(($x-9)*0.55))
    $d=[Math]::Abs($x-19.5); $tail=0
    if($d -lt 2.6){ $tail=[int][Math]::Round(3.0*(1.0-$d/2.6)) }
    Box $x 17 $x (29+$w+$tail) 'G'
  }
  Box 17 18 22 20 'E'
  Face
  # soul fire integrated: wisps rising from shoulders, licking at hem — attached to body, never detached blobs
  Line 11 17 9 12 'g'; Px 9 11 'G'; Px 8 12 'g'
  Line 29 17 31 12 'g'; Px 31 11 'G'; Px 32 12 'g'
  Px 10 30 'g'; Px 11 31 'G'; Px 29 30 'g'; Px 28 31 'G'
  Px 19 35 'g'; Px 20 36 'g'
  Outline; TPass
  return Pose-Lines
}

# render a 40x40 ASCII pose onto bitmap with brush cache
function Render-Pose($lines,$scale,$bmp,$g,$brushes,$ox,$oy){
  for($y=0;$y -lt 40;$y++){
    $row=$lines[$y]
    for($x=0;$x -lt 40;$x++){
      $ch=[string]$row[$x]
      if($ch -eq '.'){continue}
      if($brushes.ContainsKey($ch)){
        $g.FillRectangle($brushes[$ch], $ox+$x*$scale, $oy+$y*$scale, $scale, $scale)
      }
    }
  }
}

$variants = @(
  @{Name='1 - Classic sheet ghost'; Lines=(Draw-V1)},
  @{Name='2 - Hooded wraith';      Lines=(Draw-V2)},
  @{Name='3 - Soul-flame spirit';  Lines=(Draw-V3)},
  @{Name='4 - Refined (fire fused)'; Lines=(Draw-V4)}
)

$scale=8
$cell=40*$scale
$pad=24
$labelH=28
$cols=2; $rows=2
$W=$cols*($cell+$pad)+$pad
$H=$rows*($cell+$pad+$labelH)+$pad

$bmp=New-Object System.Drawing.Bitmap $W,$H
$g=[System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode='None'
$g.InterpolationMode='NearestNeighbor'
$g.Clear([System.Drawing.Color]::FromArgb(255,10,16,18))

$brushes=@{}
foreach($k in $pal.Keys){
  $hex=$pal[$k]
  $c=[System.Drawing.Color]::FromArgb(255,[Convert]::ToInt32($hex.Substring(0,2),16),[Convert]::ToInt32($hex.Substring(2,2),16),[Convert]::ToInt32($hex.Substring(4,2),16))
  $brushes[$k]=New-Object System.Drawing.SolidBrush $c
}
$font=New-Object System.Drawing.Font('Microsoft YaHei',14)
$tb=New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255,220,240,230))

$idx=0
for($r=0;$r -lt $rows;$r++){
  for($c=0;$c -lt $cols;$c++){
    $v=$variants[$idx]
    $ox=$pad+$c*($cell+$pad)
    $oy=$pad+$r*($cell+$pad+$labelH)
    # panel border
    $pen=New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(255,40,60,55)),1
    $g.DrawRectangle($pen,$ox-2,$oy-2,$cell+4,$cell+4)
    Render-Pose $v.Lines $scale $bmp $g $brushes $ox $oy
    $g.DrawString($v.Name,$font,$tb,$ox,$oy+$cell+4)
    $idx++
  }
}
$g.Dispose()
$bmp.Save('E:\shpd-web\tools\pixfx\ghost_variants.png',[System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()

# ---- small in-game scale strip (3x), 1 row ----
$s=3; $sc=40*$s; $sp=16; $lh=22
$sW=4*($sc+$sp)+$sp; $sH=$sc+$sp+$lh+$sp
$bmp2=New-Object System.Drawing.Bitmap $sW,$sH
$g2=[System.Drawing.Graphics]::FromImage($bmp2)
$g2.SmoothingMode='None'; $g2.InterpolationMode='NearestNeighbor'
$g2.Clear([System.Drawing.Color]::FromArgb(255,10,16,18))
$font2=New-Object System.Drawing.Font('Arial',11)
for($i=0;$i -lt 4;$i++){
  $ox=$sp+$i*($sc+$sp); $oy=$sp
  Render-Pose $variants[$i].Lines $s $bmp2 $g2 $brushes $ox $oy
  $g2.DrawString([string]($i+1),$font2,$tb,$ox,$oy+$sc+2)
}
$g2.Dispose()
$bmp2.Save('E:\shpd-web\tools\pixfx\ghost_variants_small.png',[System.Drawing.Imaging.ImageFormat]::Png)
$bmp2.Dispose()

foreach($b in $brushes.Values){$b.Dispose()}
$tb.Dispose(); $font.Dispose(); $font2.Dispose()
Write-Output 'rendered ghost_variants.png + ghost_variants_small.png'
