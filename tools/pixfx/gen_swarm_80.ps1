# 80x80 灰雾裂瞳 Swarm — 灰雾羽团 + 骨白裂面 + 单竖瞳绿光
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=0A0E14 V=1E2630 D=2E3A46 M=46525F N=5E6C7A L=7A8A99 H=9FB0BF B=DCD6C4 b=B8AE96 W=F2EDE0 G=4FE0A0 E=C8FFE0 g=1E7A5A'

# 羽团轮廓（每行左右边界，0 = 空行）
$L = @(
  99,99,99,99,99,99,99,99,99,99,
  34,31,28,26,24,23,22,21,20,19,
  18,18,17,17,16,16,16,16,16,16,
  16,16,16,16,16,16,16,16,16,17,
  18,18,19,20,21,22,23,24,25,26,
  27,28,29,30,31,32,33,34,35,99,
  99,99,99,99,99,99,99,99,99,99,
  99,99,99,99,99,99,99,99,99,99
)

function Draw-Body {
  for($y=0;$y -lt 80;$y++){
    $lw = $L[$y]
    if($lw -ge 40){ continue }
    $r = 79-$lw
    for($x=$lw;$x -le $r;$x++){ Px $x $y 'M' }
    # 明暗
    for($x=$lw;$x -le $r;$x++){
      if($x -le ($lw+2)){ Px $x $y 'L' }
      elseif($x -le ($lw+5)){ Px $x $y 'N' }
      elseif($x -ge ($r-3)){ Px $x $y 'V' }
      elseif($x -ge ($r-6)){ Px $x $y 'D' }
    }
  }
}

# 羽毛锯齿边
function Draw-Fringe([int]$ph){
  $seed = @(0,1,0,2,1,0,1,0,2,1,0,1,0,2,1,0,1,2,0,1,0,1,2,0,1,0,1,2,0,1)
  for($y=10;$y -le 58;$y++){
    $lw = $L[$y]
    if($lw -ge 40){ continue }
    $r = 79-$lw
    if(($y + $ph) % 2 -eq 0){
      Px ($lw-1) $y 'D'
      Px ($r+1) $y 'V'
    }
    if(($y + $ph) % 3 -eq 0){
      Px ($lw-2) $y 'D'
      Px ($r+2) $y 'V'
    }
  }
  # 顶部羽冠
  for($i=0;$i -lt 7;$i++){
    $x = 26 + $i*5
    $h = 6 + ($i % 3)*2
    Line $x 14 $x (13-$h) 'D'
    Px ($x-1) (12-$h) 'D'
    Px ($x+1) (13-$h) 'V'
  }
  # 羽团凸块（打破圆球感）
  Ell 21 24 7 5 'N'
  Ell 60 29 6 5 'D'
  Ell 18 43 6 5 'L'
  Ell 30 16 6 4 'N'
  # 底部羽尾
  for($i=0;$i -lt 6;$i++){
    $x = 24 + $i*6
    $h = 7 + ($i % 2)*3
    if(($i+$ph) % 2 -eq 0){ $h = $h - 2 }
    Line $x 56 $x (56+$h) 'V'
    Px ($x+1) (55+$h) 'V'
  }
}

# 骨白裂面
function Draw-Face([int]$cx,[int]$cy,[int]$rw,[int]$rh,[int]$glow,[int]$blink){
  Ell $cx $cy $rw $rh 'B'
  # 压暗
  for($y=$cy-$rh;$y -le $cy+$rh;$y++){
    for($x=$cx;$x -le $cx+$rw;$x++){
      if((GetPx $x $y) -eq 'B'){ Px $x $y 'b' }
    }
  }
  Ell ($cx-2) ($cy-1) ($rw-3) ($rh-2) 'B'
  Px ($cx-$rw+2) ($cy-$rh+2) 'W'
  Px ($cx-$rw+3) ($cy-$rh+3) 'W'
  # 裂口（竖直裂缝）
  Box ($cx-3) ($cy-2) ($cx+3) ($cy+2) 'K'
  if($blink -eq 0){
    Box ($cx-1) ($cy-2) ($cx+1) ($cy+2) 'g'
    Box $cx ($cy-2) $cx ($cy+2) 'G'
    if($glow -ge 1){ Px $cx ($cy-1) 'E'; Px $cx ($cy+1) 'E' }
    if($glow -ge 2){ Box $cx ($cy-2) $cx ($cy+2) 'E'; Px $cx $cy 'W' }
  } else {
    Box ($cx-2) ($cy) ($cx+2) ($cy) 'g'
    Px $cx $cy 'G'
  }
  # 面部裂纹
  Line ($cx-$rw+2) ($cy-$rh+1) ($cx-3) ($cy-3) 'c'
  Line ($cx+$rw-2) ($cy-$rh+2) ($cx+3) ($cy-2) 'c'
}

function Draw-Legs([int]$ph){
  $o = @(0,0,1,-1)
  for($i=0;$i -lt 4;$i++){
    $x = 26 + $i*8
    $d = $o[($i + $ph) % 4]
    Line $x 62 $x 72 'V'
    Line $x 72 ($x-3) 77 'V'
    Line $x 72 ($x+3) 77 'V'
    Px $x 62 'D'
    if($d -ne 0){ Px ($x+$d) 70 'D' }
  }
}

function Draw-Swarm([string]$pose){
  Reset-C
  $glow = 0; $ph = 0; $blink = 0; $die = 0

  switch($pose){
    'base2' { $ph = 1 }
    'blink' { $blink = 1; $ph = 2 }
    'atk'   { $glow = 2; $ph = 3 }
    'atk2'  { $glow = 1; $ph = 1 }
    'die1'  { $glow = 1; $ph = 2 }
    'die2'  { $die = 1 }
    'die3'  { $die = 2 }
    'die4'  { $die = 3 }
    'die5'  { $die = 4 }
  }

  Draw-Body
  Draw-Fringe $ph
  Draw-Legs $ph
  if($die -eq 0){
    Draw-Face 30 36 10 11 $glow $blink
    Draw-Face 53 33 9 10 $glow 0
    Px 22 24 'B'; Px 24 25 'B'; Px 62 52 'b'
  } else {
    # 崩散成雾团
    $n = $die
    Ell 40 50 (18-$n*2) (12-$n*1) 'D'
    Ell 34 44 (10-$n) 8 'M'
    Ell 52 56 (9-$n) 6 'M'
    if($n -le 1){
      Draw-Face 32 42 8 8 0 0
    }
    if($n -le 2){ Px 50 40 'K'; Px 50 41 'g' }
    for($i=0;$i -lt 6;$i++){
      $x = 18 + $i*9
      Px $x (30 + ($i%3)*8) 'V'
      Px ($x+2) (34 + ($i%2)*10) 'D'
    }
  }
  Outline
  return Pose-Lines
}

$poses = @(
  @{ Name='base';  Lines=(Draw-Swarm 'base') },
  @{ Name='base2'; Lines=(Draw-Swarm 'base2') },
  @{ Name='blink'; Lines=(Draw-Swarm 'blink') },
  @{ Name='atk';   Lines=(Draw-Swarm 'atk') },
  @{ Name='atk2';  Lines=(Draw-Swarm 'atk2') },
  @{ Name='die1';  Lines=(Draw-Swarm 'die1') },
  @{ Name='die2';  Lines=(Draw-Swarm 'die2') },
  @{ Name='die3';  Lines=(Draw-Swarm 'die3') },
  @{ Name='die4';  Lines=(Draw-Swarm 'die4') },
  @{ Name='die5';  Lines=(Draw-Swarm 'die5') }
)

$slots = @(
  'slot 0 base',
  'slot 1 base2',
  'slot 2 blink',
  'slot 3 base2',
  'slot 4 base',
  'slot 5 base2',
  'slot 6 atk',
  'slot 7 atk2',
  'slot 8 atk',
  'slot 9 atk2',
  'slot 10 die1',
  'slot 11 die2',
  'slot 12 die3',
  'slot 13 die4',
  'slot 14 die5',
  'slot 15 base'
)

Write-Art 'E:\shpd-web\tools\pixfx\swarm_80.txt' $palette $poses $slots
