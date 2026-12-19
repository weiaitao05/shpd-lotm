# 80x80 机关傀儡 DM100 v4 — 方形黄铜机体 + 横向目镜双橙缝 + 铆接胸甲 + 胸口炉窗
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=140F08 V=2E1C0A D=55360F M=7E5214 N=A46D1C L=CE9438 H=E9BE66 W=F9E4B4 O=FF6A14 o=FFC24A S=3A342C s=5E5546 t=8C8270'

# ---------------- 腿 ----------------
function Draw-Legs([int]$ph){
  $lo = 0; $ro = 0
  if($ph -eq 1){ $lo = -3; $ro = 3 }
  if($ph -eq 2){ $lo = 3; $ro = -3 }

  # 左腿（大腿甲 + 膝箍 + 踝）
  Trapz 55 68 (27+$lo) (38+$lo) (28+$lo) (37+$lo) 'M'
  Box (27+$lo) 55 (28+$lo) 68 'N'
  Box (37+$lo) 56 (38+$lo) 68 'D'
  Box (27+$lo) 61 (38+$lo) 62 'S'
  Box (27+$lo) 62 (38+$lo) 62 'V'
  Box (28+$lo) 63 (29+$lo) 68 'N'
  # 左足
  Box (24+$lo) 68 (40+$lo) 74 'S'
  Box (24+$lo) 68 (40+$lo) 68 's'
  Box (24+$lo) 74 (40+$lo) 74 'V'
  Box (25+$lo) 75 (39+$lo) 76 'S'
  Px (28+$lo) 71 'V'; Px (35+$lo) 71 'V'

  # 右腿
  Trapz 55 68 (42+$ro) (53+$ro) (43+$ro) (52+$ro) 'M'
  Box (42+$ro) 55 (43+$ro) 68 'N'
  Box (52+$ro) 56 (53+$ro) 68 'D'
  Box (42+$ro) 61 (53+$ro) 62 'S'
  Box (42+$ro) 62 (53+$ro) 62 'V'
  # 右足
  Box (40+$ro) 68 (56+$ro) 74 'S'
  Box (40+$ro) 68 (56+$ro) 68 's'
  Box (40+$ro) 74 (56+$ro) 74 'V'
  Box (41+$ro) 75 (55+$ro) 76 'S'
  Px (44+$ro) 71 'V'; Px (51+$ro) 71 'V'
}

# ---------------- 躯干 ----------------
function Draw-Torso([int]$glow){
  # 胸甲主体
  Trapz 30 56 23 57 22 58 'M'
  for($y=30;$y -le 56;$y++){
    $t = ($y-30)/26.0
    $l = [int][Math]::Round(23 + (22-23)*$t)
    $r = [int][Math]::Round(57 + (58-57)*$t)
    Px $l $y 'N'
    Px ($l+1) $y 'N'
    Px ($l+2) $y 'L'
    Px $r $y 'V'
    Px ($r-1) $y 'D'
    Px ($r-2) $y 'D'
    Px ($r-3) $y 'D'
  }
  # 上胸板（受光横板）
  Box 22 30 58 33 'L'
  Box 22 30 58 30 'H'
  Box 22 33 58 33 'V'
  foreach($x in @(25,31,49,55)){ Px $x 32 'V' }
  # 胸甲接缝
  Box 22 44 58 45 'D'
  Box 23 45 57 45 'V'
  # 腰箍
  Box 22 53 58 56 'S'
  Box 22 53 58 53 's'
  Box 22 56 58 56 'V'
  Px 26 55 't'; Px 40 55 't'; Px 54 55 't'

  # 炉窗（胸中央）
  Box 30 36 50 49 'S'
  Box 30 36 50 36 's'
  Box 30 49 50 49 'V'
  Box 31 37 49 48 'K'
  if($glow -ge 1){
    Box 33 39 47 46 'O'
    Box 34 40 46 45 'o'
  } else {
    Box 33 39 47 46 'D'
    Box 34 40 46 45 'M'
  }
  # 格栅
  Box 37 39 37 46 'K'
  Box 43 39 43 46 'K'
  Box 33 43 47 43 'K'
  if($glow -ge 2){ Px 35 41 'W'; Px 40 45 'W'; Px 45 41 'W' }
  # 炉窗铆钉
  Px 31 38 't'; Px 49 38 't'; Px 31 47 't'; Px 49 47 't'

  # 侧胸雕纹（诡秘符文刻线）
  Line 25 39 28 43 'V'
  Line 25 41 29 41 'V'
  Line 55 39 52 43 'V'
  Line 55 41 51 41 'V'
}

# ---------------- 肩甲 ----------------
function Draw-Shoulder([string]$side){
  if($side -eq 'L'){
    Box 13 29 25 37 'L'
    Box 13 29 25 29 'H'
    Box 13 37 25 37 'V'
    Box 13 29 13 37 'H'
    Box 24 30 25 36 'D'
    Px 17 32 'V'; Px 22 32 'V'; Px 17 35 'V'; Px 22 35 'V'
  } else {
    Box 55 29 67 37 'M'
    Box 55 29 67 29 'H'
    Box 55 37 67 37 'V'
    Box 66 30 67 37 'D'
    Box 55 30 55 37 'D'
    Px 59 32 'V'; Px 64 32 'V'; Px 59 35 'V'; Px 64 35 'V'
  }
}

# ---------------- 手臂 ----------------
function Draw-Arms([string]$mode){
  # 左臂
  Box 11 36 22 50 'M'
  Box 11 36 12 50 'L'
  Box 21 37 22 50 'D'
  Box 11 43 22 44 'V'
  Box 10 50 22 58 'S'
  Box 10 50 22 50 's'
  Box 10 58 22 58 'V'
  Box 9 58 23 63 'S'
  Box 9 58 23 58 's'
  Box 9 63 23 63 'V'
  Box 9 64 10 65 'S'; Box 12 64 13 65 'S'; Box 15 64 16 65 'S'; Box 19 64 20 65 'S'

  if($mode -eq 'up'){
    # 右臂高举，掌心喷火
    Box 57 36 68 48 'M'
    Box 67 37 68 48 'D'
    Box 57 44 68 45 'V'
    Box 57 22 68 37 'S'
    Box 57 22 68 22 's'
    Box 67 23 68 37 'V'
    Box 56 15 69 23 'S'
    Box 56 15 69 15 's'
    Px 60 17 'K'; Px 65 17 'K'
    Px 62 11 'O'; Px 66 10 'o'; Px 60 12 'o'
    Px 63 8 'O'
  } else {
    # 右臂垂下
    Box 57 36 68 50 'M'
    Box 67 37 68 50 'D'
    Box 57 43 68 44 'V'
    Box 57 50 69 58 'S'
    Box 57 50 69 50 's'
    Box 57 58 69 58 'V'
    Box 56 58 70 63 'S'
    Box 56 58 70 58 's'
    Box 56 63 70 63 'V'
    Box 56 64 57 65 'S'; Box 59 64 60 65 'S'; Box 62 64 63 65 'S'; Box 66 64 67 65 'S'
  }
}

# ---------------- 头 ----------------
function Draw-Head([int]$glow,[int]$crack){
  # 颈
  Box 33 26 47 32 'S'
  Box 33 26 33 32 's'
  Box 47 26 47 32 'V'
  Box 32 28 48 29 'V'

  # 头盔（圆角方）
  $prof = @(29,27,26,25,25,25,25,25,25,25,25,25,25,25,25,25,25,25,26,27)
  for($r=0;$r -lt 20;$r++){
    $y = 7 + $r
    $l = $prof[$r]
    Box $l $y (79-$l) $y 'M'
  }
  # 受光与压暗
  for($r=0;$r -lt 20;$r++){
    $y = 7 + $r
    $l = $prof[$r]
    $rr = 79-$l
    Px $l $y 'N'; Px ($l+1) $y 'N'; Px ($l+2) $y 'L'
    Px $rr $y 'V'; Px ($rr-1) $y 'D'; Px ($rr-2) $y 'D'
  }
  Box 27 7 52 7 'H'
  Box 26 8 53 8 'H'
  # 顶脊
  Box 38 5 42 6 'L'
  # 铆钉
  Px 29 10 'V'; Px 51 10 'V'; Px 27 14 'V'; Px 53 14 'V'

  # 侧耳旋钮
  Ell 21 19 3 4 'S'
  Ell 21 19 2 3 's'
  Px 20 18 't'
  Ell 59 19 3 4 'S'
  Ell 59 19 2 3 's'
  Px 59 18 'V'

  # 目镜带
  Box 26 15 54 21 'K'
  Box 26 15 54 15 'V'
  Box 26 21 54 21 'V'
  # 眼缝
  if($glow -eq 0){
    Box 30 17 37 19 'O'
    Box 43 17 50 19 'O'
    Box 32 18 35 18 'o'
    Box 45 18 48 18 'o'
  } elseif($glow -eq 1){
    Box 30 17 37 19 'o'
    Box 43 17 50 19 'o'
    Box 31 18 36 18 'W'
    Box 44 18 49 18 'W'
  } else {
    Box 29 17 38 19 'o'
    Box 42 17 51 19 'o'
    Box 30 18 37 18 'W'
    Box 43 18 50 18 'W'
    Px 25 18 'O'; Px 55 18 'O'
  }
  # 目镜下颚槽
  Box 27 22 53 22 'D'
  Box 27 23 53 23 'V'
  for($x=30;$x -le 50;$x+=4){ Box $x 24 $x 25 'V' }

  if($crack -ge 1){
    Line 30 9 33 16 'K'
    Line 50 11 47 18 'K'
  }
  if($crack -ge 2){
    Line 43 8 45 15 'K'
    Line 24 20 27 26 'K'
    Line 56 21 53 27 'K'
  }
}

# ---------------- 残骸 ----------------
function Draw-Wreck([int]$lvl){
  if($lvl -eq 1){
    # 单膝跪地：机体压低
    Box 24 62 40 66 'S'
    Box 40 62 56 66 'S'
    Box 25 66 56 71 'S'
    Trapz 46 62 24 56 23 57 'M'
    Box 23 46 57 49 'L'
    Box 23 46 57 46 'H'
    Box 33 53 47 56 'K'
    Ell 40 34 17 13 'M'
    for($r=0;$r -lt 14;$r++){ $y=21+$r; $l=[int](23+[Math]::Abs($r-7)*0.9); Box $l $y (79-$l) $y 'M'; Px $l $y 'N'; Px (79-$l) $y 'V' }
    Box 30 32 50 38 'K'
    Box 33 34 38 36 'D'
    Box 42 34 47 36 'D'
    Line 28 23 31 30 'K'
    Line 52 25 49 31 'K'
    return
  }
  # 掉落的头盔 + 碎铜堆
  $cx = 46; $cy = [int](64 - ($lvl-2)*3)
  $prof = @(30,27,25,24,24,24,24,24,25,27,30)
  for($r=0;$r -lt 11;$r++){
    $y = $cy - 7 + $r
    $l = $cx - 12 + ($prof[$r]-24)
    $rr = $cx + 12 - ($prof[$r]-24)
    Box $l $y $rr $y 'M'
    Px $l $y 'N'; Px $rr $y 'V'
  }
  Box ($cx-8) ($cy-2) ($cx+6) ($cy+3) 'K'
  Box ($cx-5) ($cy-1) ($cx+3) ($cy+1) 'D'
  Line ($cx+8) ($cy-7) ($cx+11) ($cy-1) 'K'
  # 碎铜堆
  Ell 23 72 14 6 'S'
  Ell 21 71 8 3 's'
  Ell 20 68 5 3 'S'
  Ell 60 74 12 5 'S'
  Ell 58 73 7 3 's'
  Box 14 75 68 76 'S'
  # 散落齿轮
  Ell 13 67 4 4 'S'; Px 13 67 'K'
  Ell 69 68 3 3 'S'; Px 69 68 'K'
  if($lvl -eq 2){ Px 32 60 'O'; Px 35 57 'o'; Px 30 58 'D' }
}

function Draw-DM([string]$pose){
  Reset-C
  $glow = 0; $legs = 0; $arm = 'down'; $crack = 0; $die = 0

  switch($pose){
    'attack' { $glow = 2; $arm = 'up' }
    'zap'    { $glow = 2; $legs = 1 }
    'runA'   { $legs = 1 }
    'runB'   { $legs = 2 }
    'die1'   { $glow = 2; $crack = 1 }
    'die2'   { $glow = 0; $crack = 2 }
    'die3'   { $die = 1 }
    'die4'   { $die = 2 }
    'die5'   { $die = 3 }
  }

  if($die -eq 0){
    Draw-Legs $legs
    Draw-Torso $glow
    Draw-Shoulder 'L'
    Draw-Shoulder 'R'
    Draw-Arms $arm
    Draw-Head $glow $crack
    Outline
  } else {
    Draw-Wreck $die
    Outline
  }
  return Pose-Lines
}

$poses = @(
  @{ Name='idle';   Lines=(Draw-DM 'idle') },
  @{ Name='idle2';  Lines=(Draw-DM 'idle2') },
  @{ Name='attack'; Lines=(Draw-DM 'attack') },
  @{ Name='zap';    Lines=(Draw-DM 'zap') },
  @{ Name='runA';   Lines=(Draw-DM 'runA') },
  @{ Name='runB';   Lines=(Draw-DM 'runB') },
  @{ Name='die1';   Lines=(Draw-DM 'die1') },
  @{ Name='die2';   Lines=(Draw-DM 'die2') },
  @{ Name='die3';   Lines=(Draw-DM 'die3') },
  @{ Name='die4';   Lines=(Draw-DM 'die4') },
  @{ Name='die5';   Lines=(Draw-DM 'die5') }
)

$slots = @(
  'slot 0 idle',
  'slot 1 idle2',
  'slot 2 attack',
  'slot 3 attack',
  'slot 4 attack',
  'slot 5 zap',
  'slot 6 runA',
  'slot 7 runB',
  'slot 8 runA',
  'slot 9 runB',
  'slot 10 die1',
  'slot 11 die2',
  'slot 12 die3',
  'slot 13 die4',
  'slot 14 die5',
  'slot 15 die5'
)

Write-Art 'E:\shpd-web\tools\pixfx\dm100_80.txt' $palette $poses $slots
