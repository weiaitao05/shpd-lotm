Add-Type -AssemblyName System.Drawing
. 'E:\shpd-web\tools\pixfx\lib40.ps1'

$global:DY = 0
function Y([int]$v){ return ($v + $global:DY) }

function Draw-Crown([int]$yBand){
  Box 14 $yBand 25 $yBand 'G'
  Box 13 ($yBand+1) 26 ($yBand+1) 'g'
  foreach($sx in @(15,23)){
    Box $sx ($yBand-5) ($sx+1) ($yBand-1) 'G'
    Box ($sx+1) ($yBand-5) ($sx+1) ($yBand-1) 'g'
    Px $sx ($yBand-6) 'H'
  }
  Box 19 ($yBand-6) 20 ($yBand-1) 'G'
  Box 20 ($yBand-6) 20 ($yBand-1) 'g'
  Px 19 ($yBand-7) 'H'
}

function Draw-Spear([string]$mode){
  if($mode -ne 'up'){ return }
  # 叶形枪尖
  Box 35 (Y 0) 36 (Y 0) 'H'
  Box 34 (Y 1) 37 (Y 1) 'L'
  Box 34 (Y 2) 37 (Y 2) 'L'
  Box 33 (Y 3) 38 (Y 3) 'L'
  Box 33 (Y 4) 38 (Y 4) 'L'
  Box 34 (Y 5) 37 (Y 5) 'L'
  Box 35 (Y 6) 36 (Y 6) 'M'
  Box 33 (Y 3) 33 (Y 4) 'H'
  Box 34 (Y 1) 34 (Y 5) 'H'
  Box 38 (Y 3) 38 (Y 4) 'D'
  Box 37 (Y 1) 37 (Y 5) 'D'
  Box 34 (Y 7) 37 (Y 7) 'G'
  Box 35 (Y 8) 36 (Y 8) 'g'
  Box 35 (Y 9) 36 (Y 39) 'D'
  Box 35 (Y 9) 35 (Y 39) 'M'
}

function Draw-Guard([string]$legs,[int]$dy){
  $global:DY = $dy

  Draw-Crown (Y 8)

  # ---------- 桶盔 ----------
  Box 15 (Y 9) 24 (Y 9) 'M'
  Box 15 (Y 9) 17 (Y 9) 'L'
  Trapz (Y 10) (Y 14) 14 25 13 26 'M'
  Box 13 (Y 12) 13 (Y 14) 'D'
  Box 26 (Y 10) 26 (Y 14) 'D'
  # 面甲
  Box 14 (Y 11) 25 (Y 11) 'K'
  Box 14 (Y 12) 25 (Y 13) 'S'
  Box 15 (Y 12) 18 (Y 12) 'E'
  Box 21 (Y 12) 24 (Y 12) 'E'
  Px 19 (Y 12) 'K'; Px 20 (Y 12) 'K'
  # 呼吸孔
  Px 16 (Y 13) 'K'; Px 18 (Y 13) 'K'; Px 21 (Y 13) 'K'; Px 23 (Y 13) 'K'
  # 下颌
  Box 14 (Y 14) 25 (Y 14) 'D'
  Box 15 (Y 15) 24 (Y 15) 'D'

  # ---------- 护喉 ----------
  Box 17 (Y 16) 22 (Y 16) 'S'
  Box 15 (Y 17) 24 (Y 17) 'G'
  Box 16 (Y 17) 23 (Y 17) 'g'

  # ---------- 躯干 ----------
  Trapz (Y 18) (Y 28) 12 27 15 24 'M'
  Box 12 (Y 18) 12 (Y 26) 'L'
  Box 27 (Y 18) 27 (Y 26) 'D'
  Box 19 (Y 19) 20 (Y 28) 'D'
  # 金胸印
  Ell 19.5 (Y 23) 3.2 2.6 'G'
  Box 17 (Y 23) 22 (Y 23) 'g'
  Px 19 (Y 22) 'g'; Px 20 (Y 24) 'g'

  # ---------- 肩甲 ----------
  Trapz (Y 17) (Y 21) 12 16 5 16 'M'
  Trapz (Y 22) (Y 23) 5 16 8 16 'M'
  Trapz (Y 17) (Y 21) 23 27 23 34 'M'
  Trapz (Y 22) (Y 23) 23 34 23 31 'M'
  Box 5 (Y 17) 12 (Y 17) 'L'
  Box 8 (Y 18) 12 (Y 18) 'L'
  Box 27 (Y 17) 34 (Y 17) 'L'
  Box 27 (Y 18) 31 (Y 18) 'L'
  Box 5 (Y 23) 15 (Y 23) 'D'
  Box 24 (Y 23) 34 (Y 23) 'D'
  Box 8 (Y 24) 14 (Y 24) 'D'
  Box 25 (Y 24) 31 (Y 24) 'D'

  # ---------- 手臂 ----------
  Box 6 (Y 22) 10 (Y 28) 'M'
  Box 6 (Y 22) 6 (Y 28) 'L'
  Box 10 (Y 22) 10 (Y 28) 'D'
  Box 5 (Y 29) 11 (Y 30) 'D'
  Box 29 (Y 22) 33 (Y 25) 'M'
  Box 33 (Y 22) 33 (Y 25) 'D'

  # ---------- 腰带 / 战裙 ----------
  Box 13 (Y 29) 26 (Y 29) 'B'
  Box 12 (Y 30) 27 (Y 30) 'B'
  Trapz (Y 31) (Y 35) 12 27 8 31 'R'
  foreach($sx in 13,18,23,28){
    for($yy=(Y 31);$yy -le (Y 34);$yy++){ if((GetPx $sx $yy) -eq 'R'){ Px $sx $yy 'r' } }
  }
  Box 8 (Y 35) 31 (Y 35) 'G'

  # ---------- 腿 / 靴 ----------
  if($legs -eq 'idle'){
    Box 14 (Y 36) 18 (Y 37) 'M'
    Box 21 (Y 36) 25 (Y 37) 'M'
    Box 14 (Y 36) 14 (Y 37) 'L'
    Box 21 (Y 36) 21 (Y 37) 'L'
    Box 13 (Y 38) 19 (Y 39) 'D'
    Box 20 (Y 38) 26 (Y 39) 'D'
    Box 13 (Y 38) 19 (Y 38) 'B'
    Box 20 (Y 38) 26 (Y 38) 'B'
  } elseif($legs -eq 'runA'){
    Box 12 (Y 35) 17 (Y 36) 'M'
    Box 22 (Y 36) 26 (Y 37) 'M'
    Box 10 (Y 36) 18 (Y 39) 'D'
    Box 21 (Y 38) 27 (Y 39) 'D'
  } else {
    Box 14 (Y 36) 18 (Y 37) 'M'
    Box 20 (Y 35) 26 (Y 36) 'M'
    Box 13 (Y 38) 19 (Y 39) 'D'
    Box 19 (Y 37) 27 (Y 38) 'D'
  }
}

function Draw-Fist([int]$fx,[int]$fy){
  Trapz ($fy-4) ($fy-2) 30 32 31 33 'M'
  Ell $fx $fy 3 2.5 'M'
  Px ($fx-2) ($fy-1) 'L'; Px ($fx-1) ($fy-1) 'L'; Px ($fx-2) $fy 'L'
  Box ($fx-3) ($fy+2) ($fx+2) ($fy+2) 'D'
}

function Gen-Idle {
  Reset-C
  Draw-Guard 'idle' 0
  Draw-Spear 'up'
  Box 35 24 36 24 'K'
  Box 35 29 36 29 'K'
  Draw-Fist 35 26
  Outline
  return Pose-Lines
}

function Gen-Run([string]$legs) {
  Reset-C
  Draw-Guard $legs -1
  Draw-Spear 'up'
  Box 35 23 36 23 'K'
  Box 35 28 36 28 'K'
  Draw-Fist 35 25
  Outline
  return Pose-Lines
}

function Gen-Attack {
  Reset-C
  Draw-Guard 'idle' 0
  # 平刺：枪杆横置腰间，枪尖朝右
  Box 24 26 33 27 'D'
  Box 24 26 33 26 'M'
  Box 32 25 33 28 'G'
  Box 34 25 37 28 'L'
  Box 38 26 39 27 'L'
  Box 35 24 36 29 'L'
  Box 34 25 36 25 'H'
  Box 35 24 36 24 'H'
  Box 39 26 39 27 'H'
  Box 34 28 36 28 'D'
  Box 37 28 37 28 'D'
  Draw-Fist 30 26
  Outline
  return Pose-Lines
}

function Gen-Die1 {
  Reset-C
  Draw-Guard 'idle' 4
  Draw-Spear 'up'
  Outline
  return Pose-Lines
}

function Gen-Die2 {
  Reset-C
  Draw-Guard 'idle' 9
  Box 3 (Y 37) 31 (Y 37) 'L'
  Box 3 (Y 38) 31 (Y 38) 'M'
  Ell 34 (Y 37) 3 2.4 'L'
  Outline
  return Pose-Lines
}

function Gen-Die3 {
  Reset-C
  Ell 19 31 8.5 4.2 'M'
  Box 15 30 17 32 'G'
  Box 22 30 24 32 'G'
  Trapz 34 37 12 26 8 30 'R'
  foreach($sx in 12,17,22,27){ for($yy=34;$yy -le 36;$yy++){ if((GetPx $sx $yy) -eq 'R'){ Px $sx $yy 'r' } } }
  Box 8 38 30 38 'D'
  Px 16 31 'E'; Px 23 31 'E'
  Box 1 35 10 35 'M'
  Ell 12 35 2.2 1.8 'L'
  Outline
  return Pose-Lines
}

$pal = 'K=161A20 D=39485A M=5F7383 L=94A9B8 H=D2E0EA G=D9A32B g=8A6418 R=BF3A32 r=8A231D E=FF5F4C S=2A3038 B=6B4326'

$poses = New-Object System.Collections.ArrayList
foreach($p in @(
  @{N='idle';  F={Gen-Idle}},
  @{N='runA';  F={Gen-Run 'runA'}},
  @{N='runB';  F={Gen-Run 'runB'}},
  @{N='attack2';F={Gen-Attack}},
  @{N='die1';  F={Gen-Die1}},
  @{N='die2';  F={Gen-Die2}},
  @{N='die3';  F={Gen-Die3}}
)){
  $lines = & $p.F
  [void]$poses.Add([pscustomobject]@{ Name=$p.N; Lines=$lines })
}

$slots = @(
 'slot 0 idle','slot 1 idle:dy=1','slot 2 runA','slot 3 runB','slot 4 runA:dy=1','slot 5 runB:dy=1',
 'slot 6 runA:dx=1','slot 7 runB:dx=-1','slot 8 idle','slot 9 attack2','slot 10 attack2:dx=-1',
 'slot 11 die1','slot 12 die2','slot 13 die3','slot 14 die3:dy=1','slot 15 idle'
)

Write-Art 'E:\shpd-web\tools\pixfx\guard_40.txt' $pal $poses $slots

