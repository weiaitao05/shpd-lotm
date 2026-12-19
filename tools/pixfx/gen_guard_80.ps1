# 80x80 腐化卫兵 Guard v3 — 三尖金冠 + 红目镜 + 层叠护肩 + 日轮胸徽 + 红裙甲 + 长枪
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=0E1218 V=1E2836 D=2E3C4E M=43566C N=5C7288 L=7C93A8 H=A6BACB W=CFDFE9 G=D9A32B g=8A6418 y=F2C96B Y=FFF3CC E=FF5F4C e=9E2B22 R=8E2B24 r=5E1A16 S=3A4250 s=5A6372'

# ---------------- 头盔 ----------------
function Draw-Head([int]$glow,[int]$crack){
  # 冠冕三尖
  foreach($cx in @(31,40,49)){
    Box ($cx-3) 10 ($cx+3) 14 'g'
    Box ($cx-2) 5 ($cx+2) 10 'G'
    Box ($cx-1) 3 ($cx+1) 6 'y'
    Px $cx 2 'Y'
    Px ($cx-2) 11 'G'; Px ($cx+2) 11 'G'
  }
  Box 27 12 53 15 'G'
  Box 27 12 53 12 'y'
  Box 27 15 53 15 'g'
  Px 29 14 'g'; Px 40 13 'g'; Px 51 14 'g'

  # 盔体
  $prof = @(33,30,28,26,25,25,25,25,25,25,25,25,25,25,25,25,25,26,28,30,33)
  for($r=0;$r -lt 21;$r++){
    $y = 16 + $r
    $l = $prof[$r]
    Box $l $y (79-$l) $y 'M'
    Px $l $y 'N'; Px ($l+1) $y 'N'; Px ($l+2) $y 'L'
    Px (79-$l) $y 'V'; Px (78-$l) $y 'D'; Px (77-$l) $y 'D'
  }
  Box 25 16 54 16 'L'
  Box 25 17 54 17 'H'
  Px 28 19 'V'; Px 51 19 'V'

  # 面甲暗腔 + 红目缝
  Box 27 21 52 30 'K'
  Box 27 21 52 21 'V'
  Box 27 30 52 30 'V'
  if($glow -eq 0){
    Box 30 23 37 26 'E'
    Box 42 23 49 26 'E'
    Px 32 25 'e'; Px 44 25 'e'
  } else {
    Box 29 22 38 27 'E'
    Box 41 22 50 27 'E'
    Box 31 23 36 26 'W'
    Box 43 23 48 26 'W'
    Px 26 24 'E'; Px 53 24 'E'
  }
  Box 28 28 51 28 'V'
  Box 28 29 51 29 'D'

  # 护颈 + 口部格栅
  Box 29 33 51 38 'D'
  Box 29 33 51 33 'M'
  Box 29 38 51 38 'V'
  for($x=32;$x -le 48;$x+=4){ Box $x 34 $x 37 'K' }
  Box 30 36 50 36 'V'
  Px 31 34 's'; Px 49 34 's'

  if($crack -ge 1){
    Line 33 19 36 25 'K'
    Line 47 20 44 27 'K'
  }
  if($crack -ge 2){
    Line 40 18 41 23 'K'
    Line 28 26 31 32 'K'
  }
}

# ---------------- 护肩 ----------------
function Draw-Shoulder([string]$side){
  if($side -eq 'L'){
    Ell 19 43 10 8 'M'
    Ell 19 42 9 6 'N'
    Ell 17 40 5 3 'L'
    Box 8 47 31 48 'V'
    Box 9 46 30 47 'D'
    Px 12 42 'V'; Px 19 45 'V'; Px 25 42 'V'
    # 层叠甲片
    Trapz 48 57 11 26 13 25 'D'
    Box 11 48 26 48 'M'
    Box 11 57 26 57 'V'
    Box 11 52 26 52 'V'
    Px 15 50 's'; Px 22 50 's'; Px 15 55 's'; Px 22 55 's'
  } else {
    Ell 61 43 10 8 'M'
    Ell 61 42 9 6 'N'
    Ell 59 40 5 3 'L'
    Box 48 47 71 48 'V'
    Box 49 46 70 47 'D'
    Px 55 42 'V'; Px 61 45 'V'; Px 67 42 'V'
    Trapz 48 57 53 68 54 66 'D'
    Box 53 48 68 48 'M'
    Box 53 57 68 57 'V'
    Box 53 52 68 52 'V'
    Px 57 50 's'; Px 64 50 's'; Px 57 55 's'; Px 64 55 's'
  }
}

# ---------------- 躯干 ----------------
function Draw-Torso([int]$glow){
  Trapz 38 58 25 55 24 56 'M'
  for($y=38;$y -le 58;$y++){
    $t = ($y-38)/20.0
    $l = [int][Math]::Round(25 + (24-25)*$t)
    $r = [int][Math]::Round(55 + (56-55)*$t)
    Px $l $y 'L'
    Px ($l+1) $y 'N'
    Px ($l+2) $y 'N'
    Px $r $y 'V'
    Px ($r-1) $y 'D'
    Px ($r-2) $y 'D'
  }
  Box 24 38 56 41 'L'
  Box 24 38 56 38 'H'
  Box 24 41 56 41 'V'
  Px 28 40 'V'; Px 52 40 'V'
  Box 24 44 56 45 'V'

  # 日轮胸徽
  foreach($a in 0..11){
    $ang = $a*[Math]::PI/6
    Px ([int][Math]::Round(40 + 9.5*[Math]::Cos($ang))) ([int][Math]::Round(49 + 9.5*[Math]::Sin($ang))) 'G'
    Px ([int][Math]::Round(40 + 7.0*[Math]::Cos($ang+0.26))) ([int][Math]::Round(49 + 7.0*[Math]::Sin($ang+0.26))) 'g'
  }
  Ell 40 49 6 6 'g'
  Ell 40 49 5 5 'G'
  Ell 40 49 3 3 'g'
  Px 39 48 'y'; Px 40 48 'y'; Px 41 49 'y'
  Px 38 47 'Y'

  # 腰箍
  Box 23 56 57 60 'S'
  Box 23 56 57 56 's'
  Box 23 60 57 60 'V'
  Px 27 58 't'; Px 40 58 't'; Px 53 58 't'
}

# ---------------- 裙甲 ----------------
function Draw-Skirt {
  Box 23 60 57 62 'g'
  Box 23 60 57 60 'G'
  Box 23 62 57 62 'r'
  $px = @(24,28,32,36,40,44,48,52)
  for($i=0;$i -lt 8;$i++){
    $x0 = $px[$i]; $x1 = $px[$i]+3
    $yb = 73 - (($i*3) % 4) * 2
    Trapz 63 $yb $x0 $x1 $x0 $x1 'R'
    Box $x0 63 $x0 $yb 'r'
    Box $x1 63 $x1 $yb 'r'
    Px ($x0+1) ($yb-1) 'g'
    Px ($x0+2) ($yb-1) 'G'
  }
  # 足
  Box 26 72 39 77 'S'
  Box 41 72 54 77 'S'
  Box 26 72 39 72 's'
  Box 41 72 54 72 's'
  Box 26 77 39 77 'K'
  Box 41 77 54 77 'K'
  Box 26 74 39 74 'V'
  Box 41 74 54 74 'V'
}

# ---------------- 手臂 ----------------
function Draw-Arms([string]$mode){
  # 左臂：上臂 + 收窄前臂 + 铁手
  Trapz 45 58 13 20 14 20 'D'
  Box 13 45 13 58 'N'
  Box 19 46 20 58 'V'
  Trapz 58 66 14 21 15 20 'S'
  Box 14 58 14 66 's'
  Box 20 59 20 66 'V'
  Box 13 66 22 71 'S'
  Box 13 66 22 66 's'
  Box 13 71 22 71 'V'
  Px 15 68 'K'; Px 18 68 'K'; Px 21 68 'K'

  if($mode -eq 'thrust'){
    Box 58 46 63 56 'D'
    Box 59 46 60 56 'N'
    Box 63 42 70 54 'D'
    Box 63 42 70 42 'M'
    Box 64 48 69 55 'S'
    Box 63 55 71 60 'S'
    Box 63 60 71 60 'V'
  } else {
    Trapz 45 60 59 66 60 65 'D'
    Box 65 45 66 60 'V'
    Trapz 60 66 60 67 61 66 'S'
    Box 60 60 60 66 's'
    Box 58 66 67 71 'S'
    Box 58 66 67 66 's'
    Box 58 71 67 71 'V'
    Px 60 68 'K'; Px 63 68 'K'; Px 66 68 'K'
  }
}

function Draw-Spear([string]$mode){
  if($mode -eq 'thrust'){
    Box 2 44 79 47 'S'
    Box 2 44 79 44 's'
    Box 2 47 79 47 'K'
    Trapz 38 53 14 20 2 24 'W'
    Trapz 39 52 16 19 5 21 'H'
    Trapz 41 50 17 18 8 20 'L'
    Box 20 40 25 51 'g'
    Box 20 44 25 45 'G'
    return
  }
  Box 70 10 71 78 'S'
  Box 70 10 70 78 's'
  Box 71 10 71 78 'K'
  Trapz 2 20 67 74 66 75 'W'
  Trapz 3 19 68 73 67 74 'H'
  Trapz 5 17 69 72 68 73 'L'
  Box 69 20 72 23 'g'
  Box 69 20 72 20 'G'
  Px 70 4 'W'; Px 70 7 'W'
  Line 70 23 65 30 'e'
  Line 71 23 76 30 'e'
  Px 67 27 'R'; Px 74 27 'R'
}

# ---------------- 残骸 ----------------
function Draw-Wreck([int]$lvl){
  if($lvl -eq 1){
    Draw-Skirt
    Trapz 50 62 26 54 24 56 'M'
    Box 24 50 56 53 'L'
    Box 31 56 49 58 'K'
    Ell 40 36 17 14 'M'
    for($r=0;$r -lt 11;$r++){ $y=24+$r; $l=25+[int]([Math]::Abs($r-5)*0.6); Box $l $y (79-$l) $y 'M'; Px $l $y 'N'; Px (79-$l) $y 'V' }
    Box 30 33 49 39 'K'
    Box 32 34 37 37 'e'
    Box 42 34 47 37 'e'
    Line 26 26 29 33 'K'
    return
  }
  $cx = 46; $cy = [int](64 - ($lvl-2)*3)
  for($r=0;$r -lt 11;$r++){
    $y = $cy-7+$r
    $w = 11 - [int]([Math]::Abs($r-4)*0.8)
    Box ($cx-$w) $y ($cx+$w) $y 'M'
    Px ($cx-$w) $y 'N'; Px ($cx+$w) $y 'V'
  }
  Box ($cx-7) ($cy-2) ($cx+6) ($cy+2) 'K'
  Box ($cx-5) ($cy-1) ($cx+4) ($cy+1) 'e'
  Box 8 71 42 72 'S'
  Ell 22 73 11 5 'S'
  Ell 20 72 6 3 's'
  Ell 60 75 11 4 'S'
  Ell 58 74 6 3 's'
  Ell 14 66 4 4 'G'; Px 14 66 'g'
  Ell 68 67 3 3 'S'; Px 68 67 'K'
}

function Draw-Guard([string]$pose){
  Reset-C
  $glow = 0; $sp = 'idle'; $dy = 0; $die = 0; $crack = 0; $arm = 'down'

  switch($pose){
    'idle2' { $dy = 1 }
    'runA'  { $dy = -1 }
    'runB'  { $dy = 1 }
    'atk1'  { $arm = 'thrust'; $sp = 'thrust'; $glow = 1 }
    'atk2'  { $arm = 'thrust'; $sp = 'thrust'; $glow = 1; $dy = -1 }
    'atk3'  { $arm = 'thrust'; $sp = 'thrust'; $glow = 2; $dy = -2 }
    'die1'  { $glow = 1; $crack = 1 }
    'die2'  { $glow = 0; $crack = 2; $dy = 2 }
    'die3'  { $die = 1 }
    'die4'  { $die = 2 }
  }

  if($die -eq 0){
    Draw-Skirt
    Draw-Torso $glow
    Draw-Shoulder 'L'
    Draw-Shoulder 'R'
    Draw-Arms $arm
    Draw-Spear $sp
    Draw-Head $glow $crack
    Outline
  } else {
    Draw-Wreck $die
    Outline
  }
  if($dy -ne 0){
    $rows = Pose-Lines
    $new = New-Object System.Collections.ArrayList
    for($y=0;$y -lt 80;$y++){
      $sy = $y - $dy
      if($sy -lt 0 -or $sy -ge 80){ [void]$new.Add(('.' * 80)) } else { [void]$new.Add($rows[$sy]) }
    }
    return ,$new
  }
  return Pose-Lines
}

$poses = @(
  @{ Name='idle';  Lines=(Draw-Guard 'idle') },
  @{ Name='idle2'; Lines=(Draw-Guard 'idle2') },
  @{ Name='runA';  Lines=(Draw-Guard 'runA') },
  @{ Name='runB';  Lines=(Draw-Guard 'runB') },
  @{ Name='atk1';  Lines=(Draw-Guard 'atk1') },
  @{ Name='atk2';  Lines=(Draw-Guard 'atk2') },
  @{ Name='atk3';  Lines=(Draw-Guard 'atk3') },
  @{ Name='die1';  Lines=(Draw-Guard 'die1') },
  @{ Name='die2';  Lines=(Draw-Guard 'die2') },
  @{ Name='die3';  Lines=(Draw-Guard 'die3') },
  @{ Name='die4';  Lines=(Draw-Guard 'die4') }
)

$slots = @(
  'slot 0 idle',
  'slot 1 idle2',
  'slot 2 runA',
  'slot 3 runB',
  'slot 4 runA:dx=1',
  'slot 5 runB:dx=-1',
  'slot 6 runA',
  'slot 7 runB',
  'slot 8 atk1',
  'slot 9 atk2',
  'slot 10 atk3',
  'slot 11 die1',
  'slot 12 die2',
  'slot 13 die3',
  'slot 14 die4',
  'slot 15 idle'
)

Write-Art 'E:\shpd-web\tools\pixfx\guard_80.txt' $palette $poses $slots
