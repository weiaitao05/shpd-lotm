# 80x80 亡者操纵者 Necromancer — 兜帽骨面 + 披肩垂袖 + 魂灯法杖
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=0B1214 V=101A1C D=1B322C M=2E5E50 N=437F6C L=58A88E H=8ACFB4 g=2E7A52 G=3FD68A E=D8FFE8 W=F2E9D2 B=D8CCB2 b=A89878 c=6E6248'

function Cut-Below([int]$lim){
  for($y=$lim;$y -lt 80;$y++){ for($x=0;$x -lt 80;$x++){ ${global:C}[$y*80+$x]='.' } }
}

# 左边界轮廓
$L = @(
  99,99,99,34,33,32,31,30,29,28,
  27,26,25,25,25,25,25,25,25,25,
  25,25,25,25,25,25,25,25,25,25,
  25,24,23,22,21,20,20,20,20,20,
  20,20,20,20,20,20,20,20,20,20,
  20,20,20,21,21,22,22,23,23,24,
  24,25,25,25,99,99,99,99,99,99,
  99,99,99,99,99,99,99,99,99,99
)

function Draw-Body([int[]]$prof) {
  for($y=0;$y -lt 80;$y++){
    $l = $prof[$y]
    if($l -ge 40){ continue }
    for($x=$l;$x -le (79-$l);$x++){ Px $x $y 'D' }
  }
}

function Shade-Rows([int[]]$prof,[int]$y0,[int]$y1){
  for($y=$y0;$y -le $y1;$y++){
    $l = $prof[$y]
    if($l -ge 40){ continue }
    $r = 79-$l
    for($x=$l;$x -le $r;$x++){
      if((GetPx $x $y) -ne 'D'){ continue }
      if($x -eq $l){ Px $x $y 'N' }
      elseif($x -le ($l+4)){ Px $x $y 'M' }
      elseif($x -ge ($r-4)){ Px $x $y 'V' }
    }
  }
}

function Draw-Cloak {
  Draw-Body $L
  Shade-Rows $L 3 45
  for($y=46;$y -lt 80;$y++){
    for($x=0;$x -lt 80;$x++){ if((GetPx $x $y) -eq 'M'){ Px $x $y 'D' } }
  }

  # 兜帽内腔
  Trapz 7 15 37 42 27 52 'V'
  Trapz 15 30 27 52 27 52 'V'
  Trapz 29 32 31 48 34 45 'V'

  # 帽褶
  Line 36 7 28 21 'D'
  Line 43 7 51 21 'D'
  Line 32 13 27 27 'D'
  Line 47 13 52 27 'D'

  # 领口
  Box 25 30 54 32 'V'

  # 披肩下缘
  Box 20 45 59 46 'V'
  Box 22 47 25 48 'V'
  Box 30 47 33 48 'V'
  Box 46 47 49 48 'V'
  Box 54 47 57 48 'V'
  Line 23 34 20 44 'N'

  # 胸骨扣
  Box 37 43 42 47 'V'
  Box 38 44 41 46 'c'
  Px 39 45 'E'; Px 40 45 'B'

  # 垂袖
  Box 26 46 27 54 'V'
  Box 52 46 53 54 'V'
  Box 20 54 27 55 'V'
  Box 52 54 59 55 'V'
  Line 21 47 21 53 'M'
  Line 58 47 58 53 'D'

  # 裙褶
  Box 30 47 31 61 'V'
  Box 48 47 49 61 'V'
  Box 39 48 40 58 'V'
  Box 44 49 45 57 'V'
  Box 27 48 28 61 'M'

  # 下摆破布
  Trapz 64 71 25 32 26 30 'D'
  Trapz 64 75 34 39 35 38 'D'
  Trapz 64 69 41 46 42 45 'D'
  Trapz 64 72 48 56 50 54 'D'
  Line 26 65 27 70 'M'
  Line 35 65 36 74 'M'
  Line 42 65 43 68 'M'
  Line 50 65 51 71 'M'
}

# 骨面（略小于亡灵，因为是活人巫师）
$cl = @(6,4,3,2,1,1,1,1,2,2,3,3,4,5,6,7,8)

function Draw-Skull {
  for($r=0;$r -lt 17;$r++){
    $y = 14 + $r
    $l = $cl[$r]
    for($c=$l;$c -le (19-$l);$c++){ Px (30+$c) $y 'B' }
  }
  for($r=5;$r -le 11;$r++){
    $y = 14 + $r
    for($c=(19-$cl[$r]-5);$c -le (19-$cl[$r]);$c++){ if((GetPx (30+$c) $y) -eq 'B'){ Px (30+$c) $y 'b' } }
  }
  for($r=7;$r -le 10;$r++){
    $y = 14 + $r
    for($c=(19-$cl[$r]-1);$c -le (19-$cl[$r]);$c++){ if((GetPx (30+$c) $y) -eq 'b'){ Px (30+$c) $y 'c' } }
  }
  for($r=1;$r -le 3;$r++){
    $y = 14 + $r
    for($c=$cl[$r];$c -le ($cl[$r]+3);$c++){ Px (30+$c) $y 'W' }
  }
  Px 31 18 'W'; Px 32 18 'W'

  # 眼窝（斜三角）
  Px 35 19 'V'; Px 36 19 'V'; Px 37 19 'V'
  Px 34 20 'V'; Px 35 20 'V'; Px 36 20 'V'
  Px 34 21 'V'; Px 35 21 'V'
  Px 43 19 'V'; Px 44 19 'V'
  Px 44 20 'V'; Px 45 20 'V'; Px 43 20 'V'
  Px 44 21 'V'; Px 45 21 'V'
  # 眉骨
  Box 33 17 38 17 'W'
  Box 42 17 47 17 'W'
  # 鼻腔
  Px 39 22 'V'; Px 40 22 'V'; Px 41 22 'V'
  Px 38 23 'c'; Px 42 23 'c'
  # 口
  Box 35 25 44 26 'V'
  Px 37 25 'B'; Px 41 25 'B'
  Box 34 25 34 26 'B'; Box 45 25 45 26 'b'
  # 下颌
  Box 36 27 43 27 'c'
}

function Draw-Eyes([int]$glow){
  Px 34 20 'G'; Px 35 20 'G'
  Px 44 20 'G'; Px 45 20 'G'
  if($glow -ge 1){ Px 34 20 'E'; Px 45 20 'E' }
  if($glow -ge 2){ Px 35 20 'E'; Px 44 20 'E' }
}

# 法杖 + 魂灯
function Draw-Staff([int]$glow){
  # 杖身
  Box 66 26 68 78 'c'
  Box 66 26 66 78 'b'
  Box 68 26 68 78 'K'
  # 杖头弯钩
  Line 67 26 67 20 'B'
  Line 67 20 63 16 'B'
  Line 66 20 63 17 'b'
  # 魂灯（笼）
  Box 55 21 65 35 'V'
  Box 56 22 64 34 'K'
  # 灯焰
  Trapz 26 34 61 63 58 66 'G'
  Trapz 28 33 61 63 60 64 'E'
  Px 62 29 'W'
  if($glow -ge 1){ Box 59 27 63 32 'G'; Trapz 27 33 60 64 61 63 'E' }
  if($glow -ge 2){ Box 58 25 64 31 'G'; Box 59 26 63 30 'E'; Px 61 27 'W' }
  # 笼栅（四根）
  Box 57 22 57 34 'V'
  Box 60 22 60 34 'V'
  Box 63 22 63 34 'V'
  Box 55 31 65 31 'V'
  Box 55 21 65 21 'K'
  # 提梁
  Line 60 21 66 17 'b'
  Box 64 16 68 18 'b'
}

function Draw-Necro([string]$pose){
  Reset-C
  $glow = 0; $die = 0; $lift = 0

  switch($pose){
    'cast'   { $glow = 2 }
    'runA'   { $lift = 1 }
    'die1'   { $glow = 1 }
    'die2'   { $die = 1 }
    'die3'   { $die = 2 }
  }

  Draw-Cloak
  Draw-Staff $glow
  Draw-Skull
  Draw-Eyes $glow
  Outline
  if($die -eq 1){ Cut-Below 58 }
  if($die -eq 2){ Cut-Below 48 }
  if($lift -eq 1){
    $rows = Pose-Lines
    $new = New-Object System.Collections.ArrayList
    for($y=0;$y -lt 80;$y++){
      $sy = $y + 1
      if($sy -ge 80){ [void]$new.Add(('.' * 80)) } else { [void]$new.Add($rows[$sy]) }
    }
    return ,$new
  }
  return Pose-Lines
}

$poses = @(
  @{ Name='base';  Lines=(Draw-Necro 'base') },
  @{ Name='base2'; Lines=(Draw-Necro 'base2') },
  @{ Name='cast';  Lines=(Draw-Necro 'cast') },
  @{ Name='runA';  Lines=(Draw-Necro 'runA') },
  @{ Name='die1';  Lines=(Draw-Necro 'die1') },
  @{ Name='die2';  Lines=(Draw-Necro 'die2') },
  @{ Name='die3';  Lines=(Draw-Necro 'die3') }
)

$slots = @(
  'slot 0 base',
  'slot 1 base2',
  'slot 2 runA',
  'slot 3 base',
  'slot 4 base',
  'slot 5 cast',
  'slot 6 cast',
  'slot 7 cast',
  'slot 8 cast',
  'slot 9 die1',
  'slot 10 die2',
  'slot 11 die3',
  'slot 12 die3',
  'slot 13 base',
  'slot 14 base2',
  'slot 15 base'
)

Write-Art 'E:\shpd-web\tools\pixfx\necro_80.txt' $palette $poses $slots
