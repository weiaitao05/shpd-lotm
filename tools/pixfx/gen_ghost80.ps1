# 80x80 亡灵（兜帽骷髅）v12 — 宽肩披肩 + 垂袖 + 骨扣，非锥形袍
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=0B1214 V=101A1C D=1B322C M=2E5E50 N=437F6C L=58A88E H=8ACFB4 g=2E7A52 G=3FD68A E=D8FFE8 W=F2E9D2 B=D8CCB2 b=A89878 c=6E6248'

function PxM([int]$x,[int]$y,[string]$ch){ Px $x $y $ch; Px (79-$x) $y $ch }
function BoxM([int]$x0,[int]$x1,[int]$y0,[int]$y1,[string]$ch){
  Box $x0 $y0 $x1 $y1 $ch
  Box (79-$x1) $y0 (79-$x0) $y1 $ch
}
function Cut-Below([int]$lim){
  for($y=$lim;$y -lt 80;$y++){ for($x=0;$x -lt 80;$x++){ ${global:C}[$y*80+$x]='.' } }
}

# 左边界轮廓（每行一个值，99 = 空行）
$L = @(
  99,99,36,35,34,33,32,31,30,29,
  28,27,26,26,25,25,25,25,25,25,
  25,25,25,25,25,25,25,25,25,25,
  25,24,22,20,18,17,17,17,17,17,
  17,17,17,17,17,17,17,17,17,17,
  17,17,17,18,18,19,20,21,22,23,
  23,24,24,24,99,99,99,99,99,99,
  99,99,99,99,99,99,99,99,99,99
)

function Draw-Body([int[]]$prof) {
  for($y=0;$y -lt 80;$y++){
    $l = $prof[$y]
    if($l -ge 40){ continue }
    for($x=$l;$x -le (79-$l);$x++){ Px $x $y 'D' }
  }
}

# 明暗：左缘 1px 亮边 / 左 5px 受光 / 右 5px 压暗
function Shade-Rows([int[]]$prof,[int]$y0,[int]$y1){
  for($y=$y0;$y -le $y1;$y++){
    $l = $prof[$y]
    if($l -ge 40){ continue }
    $r = 79-$l
    for($x=$l;$x -le $r;$x++){
      if((GetPx $x $y) -ne 'D'){ continue }
      if($x -eq $l){ Px $x $y 'N' }
      elseif($x -le ($l+5)){ Px $x $y 'M' }
      elseif($x -ge ($r-4)){ Px $x $y 'V' }
    }
  }
}

function Draw-Cloak {
  Draw-Body $L
  Shade-Rows $L 2 45
  # 下半身收掉受光带
  for($y=46;$y -lt 80;$y++){
    for($x=0;$x -lt 80;$x++){
      if((GetPx $x $y) -eq 'M'){ Px $x $y 'D' }
    }
  }

  # 兜帽内腔
  Trapz 6 14 37 42 27 52 'V'
  Trapz 14 29 27 52 27 52 'V'
  Trapz 28 31 31 48 34 45 'V'

  # 帽褶（从帽尖垂下的布褶）
  Line 36 6 28 20 'D'
  Line 43 6 51 20 'D'
  Line 32 12 27 26 'D'
  Line 47 12 52 26 'D'

  # 领口：帽底压在肩上的暗带
  Box 25 29 54 31 'V'

  # 披肩下缘：横向暗带 + 四个尖
  Box 17 44 62 45 'V'
  Box 19 46 22 47 'V'
  Box 28 46 31 47 'V'
  Box 48 46 51 47 'V'
  Box 57 46 60 47 'V'
  # 披肩受光边（沿左肩坡）
  Line 20 33 17 43 'N'

  # 披肩正中骨扣
  Box 36 42 43 46 'V'
  Box 37 43 42 45 'c'
  Px 38 44 'W'; Px 39 44 'E'; Px 40 44 'E'; Px 41 44 'E'
  Px 39 45 'b'; Px 40 45 'b'

  # 垂袖：披肩以下露出的两片 + 袖口
  Box 24 45 25 53 'V'
  Box 54 45 55 53 'V'
  Box 17 53 24 54 'V'
  Box 55 53 62 54 'V'
  Line 18 46 18 52 'M'
  Line 61 46 61 52 'D'

  # 裙褶（两像素宽）
  Box 28 46 29 60 'V'
  Box 50 46 51 60 'V'
  Box 38 47 39 57 'V'
  Box 44 48 45 56 'V'
  Box 25 47 26 60 'M'

  # 下摆四片宽破布
  Trapz 63 70 24 31 25 29 'D'
  Trapz 63 74 33 38 34 37 'D'
  Trapz 63 68 40 45 41 44 'D'
  Trapz 63 71 47 55 49 53 'D'
  # 破布的受光边
  Line 25 64 26 69 'M'
  Line 34 64 35 73 'M'
  Line 41 64 42 67 'M'
  Line 49 64 50 70 'M'
}

# ============ 手绘骨面：22 列（x29..50）x 19 行（y11..29） ============
$cl = @(7,5,4,3,2,1,1,1,1,1,2,2,3,3,4,5,7,8,9)

function Draw-Skull {
  for($r=0;$r -lt 19;$r++){
    $y = 11 + $r
    $l = $cl[$r]
    for($c=$l;$c -le (21-$l);$c++){ Px (29+$c) $y 'B' }
  }
  # 背光面
  for($r=5;$r -le 12;$r++){
    $y = 11 + $r
    for($c=(21-$cl[$r]-6);$c -le (21-$cl[$r]);$c++){ if((GetPx (29+$c) $y) -eq 'B'){ Px (29+$c) $y 'b' } }
  }
  for($r=7;$r -le 11;$r++){
    $y = 11 + $r
    for($c=(21-$cl[$r]-2);$c -le (21-$cl[$r]);$c++){ if((GetPx (29+$c) $y) -eq 'b'){ Px (29+$c) $y 'c' } }
  }
  # 受光面
  for($r=1;$r -le 3;$r++){
    $y = 11 + $r
    for($c=$cl[$r];$c -le ($cl[$r]+4);$c++){ Px (29+$c) $y 'W' }
  }
  for($r=4;$r -le 5;$r++){
    $y = 11 + $r
    Px (29+$cl[$r]) $y 'W'; Px (29+$cl[$r]+1) $y 'W'
  }

  # 眼窝：外高内低的斜洞
  BoxM 34 36 16 16 'V'
  BoxM 33 36 17 17 'V'
  BoxM 32 36 18 18 'V'
  BoxM 33 35 19 19 'V'
  # 眼窝下缘骨脊
  BoxM 31 36 20 20 'b'
  # 眉骨亮脊
  BoxM 31 36 15 15 'W'
  PxM 30 16 'W'

  # 鼻腔
  Box 39 20 40 22 'V'
  Box 38 22 41 22 'c'
  PxM 38 20 'c'
  # 颊窝
  PxM 31 21 'c'; PxM 32 22 'c'

  # 口腔
  Box 35 24 44 25 'V'
  Box 37 24 37 25 'B'
  Box 40 24 40 25 'B'
  Box 42 24 42 25 'b'
  Box 35 24 35 26 'B'
  Box 44 24 44 26 'b'
  # 下颌
  Box 36 26 43 26 'c'
  Box 37 27 42 27 'b'
}

# ============ 魂焰 ============
function Draw-Flames([int]$v) {
  BoxM 34 35 18 18 'G'
  PxM 34 17 'G'; PxM 35 17 'g'
  if($v -ge 1){ PxM 34 18 'E' }
  if($v -ge 2){ PxM 35 17 'E' }

  # 尾尖魂火
  Px 37 74 'G'; Px 38 74 'E'
  Px 37 75 'g'

  if($v -eq 0){
    Px 12 22 'G'; Px 67 16 'G'; Px 10 52 'g'; Px 70 44 'G'
    Px 18 8 'g'; Px 61 56 'G'
  } elseif($v -eq 1){
    Px 11 30 'G'; Px 68 24 'G'; Px 9 46 'G'; Px 71 52 'g'
    Px 24 6 'G'; Px 57 62 'G'
  } else {
    Px 10 18 'g'; Px 69 30 'G'; Px 12 58 'g'; Px 68 38 'G'
    Px 30 5 'G'; Px 49 64 'g'
  }
}

function Draw-Ghost([int]$v,[int]$die){
  Reset-C
  Draw-Cloak
  Draw-Skull
  Draw-Flames $v
  Outline
  if($die -eq 1){ Cut-Below 62 }
  if($die -eq 2){ Cut-Below 52 }
  if($die -eq 3){ Cut-Below 44 }
  return Pose-Lines
}

$poses = @(
  @{ Name='ghost';  Lines=(Draw-Ghost 0 0) },
  @{ Name='ghostB'; Lines=(Draw-Ghost 1 0) },
  @{ Name='ghostC'; Lines=(Draw-Ghost 2 0) },
  @{ Name='cast';   Lines=(Draw-Ghost 2 0) },
  @{ Name='die1';   Lines=(Draw-Ghost 0 1) },
  @{ Name='die2';   Lines=(Draw-Ghost 1 2) },
  @{ Name='die3';   Lines=(Draw-Ghost 2 3) }
)

$slots = @(
  'slot 0 ghost',
  'slot 1 ghost',
  'slot 2 ghost',
  'slot 3 ghostB',
  'slot 4 ghostC',
  'slot 5 ghost',
  'slot 6 cast',
  'slot 7 cast',
  'slot 8 cast',
  'slot 9 die1',
  'slot 10 die2',
  'slot 11 die3',
  'slot 12 die3',
  'slot 13 ghost',
  'slot 14 ghostB',
  'slot 15 ghostC'
)

Write-Art 'E:\shpd-web\tools\pixfx\ghost_80.txt' $palette $poses $slots
