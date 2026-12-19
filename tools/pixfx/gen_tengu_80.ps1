# 80x80 Tengu v2 — 骨白天狗假面（左伸长鼻 + 红目缝）+ 暗红宽袍 + 双刀 + 鸟爪
. 'E:\shpd-web\tools\pixfx\lib80.ps1'

$palette = 'K=140910 V=2A1018 D=4A1A20 M=6E2228 N=9E2F3A R=C23A44 r=7A1F26 B=DDD2B8 b=B8A98C W=F6EEDC E=FF5058 G=C9A227 g=7E5F12 S=8E8676 s=C8C2B2'

# ---------------- 刀 ----------------
function Draw-Blades([string]$mode){
  if($mode -eq 'atk'){
    # 交叉横劈
    Line 6 40 46 30 'S'; Line 6 41 46 31 's'
    Line 74 40 34 30 'S'; Line 74 41 34 31 's'
    Trapz 22 36 0 8 2 5 'S'
    Trapz 23 35 1 7 3 4 's'
    Trapz 22 36 72 80 75 78 'S'
    Trapz 23 35 73 79 76 77 's'
    Box 44 30 48 36 'g'; Box 44 30 48 30 'G'
    return
  }
  # 双刀外张上举
  Line 19 56 9 26 'S'
  Line 20 56 10 26 's'
  Line 18 56 8 26 'D'
  # 刀尖
  Box 7 23 11 26 'S'
  Px 8 22 's'; Px 9 22 's'
  Px 9 21 'S'
  Line 61 56 71 26 'S'
  Line 60 56 70 26 's'
  Line 62 56 72 26 'D'
  Box 69 23 73 26 'S'
  Px 71 22 's'; Px 72 22 's'
  Px 71 21 'S'
  # 拳头与护手
  Box 16 54 23 62 'V'
  Box 15 56 24 59 'g'
  Box 16 56 23 57 'G'
  Box 57 54 64 62 'V'
  Box 56 56 65 59 'g'
  Box 57 56 64 57 'G'
}

# ---------------- 袍 ----------------
$ROBE = @(11,11,11,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,25,25,25,25,25,24,23,22,21,20,19,18,17,17,16,16,16,16,16)

function Draw-Robe([int]$ph){
  $sk = 0
  if($ph -eq 1){ $sk = -1 }
  if($ph -eq 2){ $sk = 1 }

  for($i=0;$i -lt $ROBE.Count;$i++){
    $y = 36 + $i
    $l = $ROBE[$i] + $sk
    $r = 79 - $ROBE[$i] + $sk
    Box $l $y $r $y 'M'
    Px $l $y 'R'
    Px ($l+1) $y 'N'
    Px ($l+2) $y 'N'
    Px $r $y 'V'
    Px ($r-1) $y 'D'
    Px ($r-2) $y 'D'
  }
  # 肩
  Box (10+$sk) 36 (69+$sk) 39 'N'
  Box (10+$sk) 36 (69+$sk) 36 'R'
  Box (10+$sk) 39 (69+$sk) 39 'D'

  # 前襟 V 口
  Trapz 40 64 (38+$sk) (42+$sk) (35+$sk) (45+$sk) 'D'
  Line (37+$sk) 40 (34+$sk) 64 'V'
  Line (43+$sk) 40 (46+$sk) 64 'V'
  Trapz 41 50 (39+$sk) (41+$sk) (38+$sk) (42+$sk) 'V'

  # 袍褶
  for($y=46;$y -le 66;$y+=6){
    for($x=(20+$sk);$x -le (59+$sk);$x++){
      if((GetPx $x $y) -eq 'M'){ Px $x $y 'D' }
    }
  }
  Line (21+$sk) 42 (25+$sk) 58 'N'
  Line (58+$sk) 42 (54+$sk) 58 'D'

  # 袖缝（肩到袖口）
  Line (17+$sk) 40 (16+$sk) 62 'V'
  Line (62+$sk) 40 (63+$sk) 62 'V'
  Line (13+$sk) 41 (12+$sk) 62 'D'
  Line (66+$sk) 41 (67+$sk) 62 'D'
  # 袖口
  Box (11+$sk) 62 (20+$sk) 65 'V'
  Box (12+$sk) 62 (19+$sk) 62 'D'
  Box (59+$sk) 62 (68+$sk) 65 'V'
  Box (60+$sk) 62 (67+$sk) 62 'M'

  # 腰带（收腰）
  Box (25+$sk) 53 (54+$sk) 57 'V'
  Box (25+$sk) 53 (54+$sk) 53 'D'
  Box (26+$sk) 54 (53+$sk) 56 'g'
  Box (26+$sk) 54 (53+$sk) 54 'G'
  Box (36+$sk) 52 (44+$sk) 58 'g'
  Box (37+$sk) 52 (43+$sk) 58 'G'
  Box (38+$sk) 54 (42+$sk) 56 'g'
  Box (38+$sk) 52 (42+$sk) 52 'W'

  # 下摆破口
  Trapz 71 78 (17+$sk) (22+$sk) (18+$sk) (21+$sk) 'V'
  Trapz 71 78 (28+$sk) (33+$sk) (29+$sk) (32+$sk) 'V'
  Trapz 71 78 (45+$sk) (50+$sk) (46+$sk) (49+$sk) 'V'
  Trapz 71 78 (56+$sk) (61+$sk) (57+$sk) (60+$sk) 'V'
}

# ---------------- 鸟爪 ----------------
function Draw-Feet([int]$ph){
  $lo = 0; $ro = 0
  if($ph -eq 1){ $lo = -2; $ro = 2 }
  if($ph -eq 2){ $lo = 2; $ro = -2 }
  Box (32+$lo) 76 (35+$lo) 79 'g'
  Box (32+$lo) 76 (32+$lo) 79 'G'
  Line (33+$lo) 79 (30+$lo) 80 'g'
  Line (34+$lo) 79 (38+$lo) 80 'g'
  Box (45+$ro) 76 (48+$ro) 79 'g'
  Box (45+$ro) 76 (45+$ro) 79 'G'
  Line (46+$ro) 79 (43+$ro) 80 'g'
  Line (47+$ro) 79 (51+$ro) 80 'g'
}

# ---------------- 假面 ----------------
function Draw-Mask([int]$glow){
  # 面型
  $prof = @(38,35,33,31,30,30,30,30,30,30,30,30,30,30,30,31,32,34,37)
  for($r=0;$r -lt 19;$r++){
    $y = 10 + $r
    $l = $prof[$r]
    Box $l $y (79-$l) $y 'B'
  }
  for($r=0;$r -lt 19;$r++){
    $y = 10 + $r
    $l = $prof[$r]
    $rr = 79-$l
    Px $l $y 'W'; Px ($l+1) $y 'W'
    Px $rr $y 'b'; Px ($rr-1) $y 'b'
  }
  Box 31 10 48 10 'W'
  Box 31 11 48 11 'W'

  # 长鼻（向左横伸）
  Trapz 16 25 26 30 12 18 'B'
  Trapz 22 25 26 30 13 18 'b'
  Line 26 16 13 21 'W'
  Line 26 17 14 22 'W'
  Px 12 21 'K'; Px 13 21 'K'
  Box 11 20 13 22 'b'

  # 眼窝
  Box 33 15 39 20 'K'
  Box 45 15 51 20 'K'
  if($glow -eq 0){
    Box 34 16 38 19 'E'
    Box 46 16 50 19 'E'
    Px 35 17 'K'; Px 47 17 'K'
  } else {
    Box 33 15 39 20 'E'
    Box 45 15 51 20 'E'
    Box 34 16 38 19 'W'
    Box 46 16 50 19 'W'
  }
  Box 32 14 40 14 'W'
  Box 44 14 52 14 'W'

  # 口
  Box 36 24 46 26 'K'
  Box 37 25 38 26 'B'
  Box 44 25 45 26 'B'
  Px 36 27 'b'; Px 46 27 'b'
  # 颊
  Line 32 21 35 24 'b'
  Line 50 21 47 24 'b'
  # 下颌
  Box 34 27 47 28 'b'
  Box 35 27 46 27 'B'
}

function Draw-Hair {
  Trapz 3 12 36 46 33 49 'V'
  Line 38 4 36 12 'D'
  Line 41 2 41 11 'D'
  Line 45 4 47 12 'D'
  Line 34 6 32 13 'r'
  Line 49 6 51 13 'r'
  Px 41 1 'r'
  Px 37 3 'r'; Px 45 3 'r'
  Line 31 12 29 24 'V'
  Line 51 12 53 24 'V'
}

function Draw-Tengu([string]$pose){
  Reset-C
  $ph = 0; $glow = 0; $die = 0; $mode = 'idle'; $dy = 0

  switch($pose){
    'idle2' { $dy = 1 }
    'runA'  { $ph = 1 }
    'runB'  { $ph = 2 }
    'atk'   { $mode = 'atk'; $glow = 1 }
    'die1'  { $glow = 1; $dy = 2 }
    'die2'  { $die = 1 }
    'die3'  { $die = 2 }
  }

  if($die -eq 0){
    Draw-Robe $ph
    Draw-Feet $ph
    Draw-Blades $mode
    Draw-Hair
    Draw-Mask $glow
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

function Draw-Wreck([int]$lvl){
  if($lvl -eq 1){
    # 跪伏
    Trapz 50 78 22 58 24 56 'M'
    Box 22 50 58 52 'N'
    Trapz 56 80 38 44 30 50 'V'
    Box 24 60 56 62 'g'
    $prof = @(34,32,31,30,30,30,30,30,31,33)
    for($r=0;$r -lt 10;$r++){ $y=40+$r; $l=$prof[$r]; Box $l $y (79-$l) $y 'B'; Px $l $y 'W'; Px (79-$l) $y 'b' }
    Box 32 44 48 50 'K'
    Box 34 45 46 49 'E'
    Line 28 18 40 18 'B'
    Line 28 19 38 19 'b'
    return
  }
  # 残袍 + 落面
  Trapz 66 78 24 56 22 58 'V'
  Box 22 66 58 68 'D'
  Trapz 72 80 30 40 26 44 'V'
  $cx = 54; $cy = 64
  for($r=0;$r -lt 9;$r++){
    $y = $cy-5+$r
    $w = 9 - [int]([Math]::Abs($r-3)*0.7)
    Box ($cx-$w) $y ($cx+$w) $y 'B'
    Px ($cx-$w) $y 'W'; Px ($cx+$w) $y 'b'
  }
  Box ($cx-6) ($cy-2) ($cx+5) ($cy+1) 'K'
  Box ($cx-4) ($cy-1) ($cx+3) ($cy) 'b'
  Line 14 72 30 74 'S'
  Line 16 74 32 76 'D'
}

$poses = @(
  @{ Name='idle';  Lines=(Draw-Tengu 'idle') },
  @{ Name='idle2'; Lines=(Draw-Tengu 'idle2') },
  @{ Name='runA';  Lines=(Draw-Tengu 'runA') },
  @{ Name='runB';  Lines=(Draw-Tengu 'runB') },
  @{ Name='atk';   Lines=(Draw-Tengu 'atk') },
  @{ Name='die1';  Lines=(Draw-Tengu 'die1') },
  @{ Name='die2';  Lines=(Draw-Tengu 'die2') },
  @{ Name='die3';  Lines=(Draw-Tengu 'die3') }
)

$slots = @(
  'slot 0 idle',
  'slot 1 idle2',
  'slot 2 runA',
  'slot 3 runB',
  'slot 4 runA:dx=1',
  'slot 5 runB:dx=-1',
  'slot 6 atk',
  'slot 7 atk',
  'slot 8 die1',
  'slot 9 die2',
  'slot 10 die3',
  'slot 11 idle',
  'slot 12 idle2',
  'slot 13 runA',
  'slot 14 runB',
  'slot 15 idle'
)

Write-Art 'E:\shpd-web\tools\pixfx\tengu_80.txt' $palette $poses $slots
