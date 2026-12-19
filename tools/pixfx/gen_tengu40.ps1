Add-Type -AssemblyName System.Drawing
. 'E:\shpd-web\tools\pixfx\lib40.ps1'

$global:DY = 0
function Y([int]$v){ return ($v + $global:DY) }

function Draw-Blade([int]$hx,[int]$hy,[int]$tx,[int]$ty){
  $cols = @(-1,'V'), @(0,'S'), @(1,'H'), @(2,'M')
  foreach($c in $cols){ Line ($hx+$c[0]) $hy ($tx+$c[0]) $ty $c[1] }
  $gx = [int]($hx + ($tx-$hx)*0.26)
  $gy = [int]($hy + ($ty-$hy)*0.26)
  Box ($gx-1) $gy ($gx+1) $gy 'G'
  Line $hx $hy ([int]($hx + ($hx-$tx)*0.24)) ([int]($hy + ($hy-$ty)*0.24)) 'V'
  Line ($hx+1) $hy ([int]($hx+1 + ($hx-$tx)*0.24)) ([int]($hy + ($hy-$ty)*0.24)) 'S'
  Line ($hx+2) $hy ([int]($hx+2 + ($hx-$tx)*0.24)) ([int]($hy + ($hy-$ty)*0.24)) 'D'
}

function Draw-Tengu([string]$legs,[int]$dy){
  $global:DY = $dy

  # ---------- 冠羽 ----------
  Trapz (Y 1) (Y 5) 19 20 17 22 'D'
  Px 18 (Y 0) 'M'; Px 21 (Y 0) 'M'
  Trapz (Y 2) (Y 6) 16 17 14 16 'M'
  Trapz (Y 2) (Y 6) 22 23 24 26 'M'

  # ---------- 兜帽 ----------
  Trapz (Y 4) (Y 8) 18 21 13 26 'D'
  Trapz (Y 9) (Y 15) 13 26 12 27 'D'
  Box 12 (Y 9) 12 (Y 15) 'M'
  Box 27 (Y 9) 27 (Y 15) 'V'
  Line 18 (Y 5) 13 (Y 8) 'M'

  # ---------- 骨面具 ----------
  Box 15 (Y 7) 24 (Y 7) 'B'
  Box 14 (Y 8) 25 (Y 8) 'B'
  Box 14 (Y 9) 25 (Y 14) 'B'
  Box 15 (Y 15) 24 (Y 15) 'b'
  Box 23 (Y 8) 25 (Y 14) 'b'
  # 黑眼带
  Box 14 (Y 9) 25 (Y 11) 'K'
  # 亮红双眼
  Box 15 (Y 9) 17 (Y 10) 'r'
  Box 22 (Y 9) 24 (Y 10) 'r'
  Px 16 (Y 9) 'E'; Px 23 (Y 9) 'E'
  # 鼻梁
  Box 19 (Y 9) 20 (Y 12) 'b'
  # 长喙（尖楔+下钩）
  Trapx 4 16 (Y 13) (Y 13) (Y 10) (Y 15) 'B'
  Line 6 (Y 13) 14 (Y 13) 'K'
  Trapx 6 14 (Y 14) (Y 15) (Y 13) (Y 15) 'b'
  Px 4 (Y 14) 'B'
  Px 5 (Y 14) 'b'
  Px 4 (Y 12) 'H'

  # ---------- 脖子 ----------
  Box 17 (Y 15) 22 (Y 16) 'V'

  # ---------- 躯干 ----------
  Trapz (Y 17) (Y 20) 12 27 11 28 'M'
  Trapz (Y 21) (Y 26) 11 28 14 25 'M'
  Box 11 (Y 18) 12 (Y 24) 'D'
  Box 27 (Y 18) 28 (Y 24) 'V'
  Ell 19.5 (Y 21) 2.4 2 'G'

  # ---------- 宽袖 + 骨手 ----------
  Trapz (Y 17) (Y 23) 12 15 8 12 'R'
  Trapz (Y 17) (Y 23) 24 27 28 32 'R'
  Box 8 (Y 23) 12 (Y 23) 'D'
  Box 28 (Y 23) 32 (Y 23) 'D'
  Box 8 (Y 24) 11 (Y 26) 'B'
  Box 29 (Y 24) 32 (Y 26) 'B'
  Px 9 (Y 25) 'K'; Px 11 (Y 25) 'K'
  Px 29 (Y 25) 'K'; Px 31 (Y 25) 'K'
  Box 8 (Y 27) 11 (Y 27) 'b'
  Box 29 (Y 27) 32 (Y 27) 'b'

  # ---------- 腰带 ----------
  Box 14 (Y 27) 25 (Y 28) 'G'
  Box 14 (Y 27) 25 (Y 27) 'g'

  # ---------- 长袍 ----------
  Trapz (Y 29) (Y 34) 14 25 9 30 'M'
  Box 9 (Y 29) 13 (Y 33) 'D'
  Box 26 (Y 29) 30 (Y 33) 'V'
  foreach($fx in 16,20,24){ Line $fx (Y 30) ($fx-1) (Y 33) 'D' }
  foreach($jx in 9,13,17,21,25,29){ Box $jx (Y 35) ($jx+1) (Y 35) 'D' }

  # ---------- 腿脚（骨爪） ----------
  if($legs -eq 'idle'){
    Box 15 (Y 35) 17 (Y 37) 'V'
    Box 22 (Y 35) 24 (Y 37) 'V'
    Box 13 (Y 38) 18 (Y 39) 'B'
    Box 21 (Y 38) 26 (Y 39) 'B'
    Box 13 (Y 38) 18 (Y 38) 'b'
    Px 14 (Y 39) 'K'; Px 16 (Y 39) 'K'; Px 22 (Y 39) 'K'; Px 24 (Y 39) 'K'
  } elseif($legs -eq 'runA'){
    Box 12 (Y 34) 15 (Y 37) 'V'
    Box 23 (Y 36) 26 (Y 38) 'V'
    Box 10 (Y 38) 16 (Y 39) 'B'
    Box 21 (Y 39) 27 (Y 39) 'B'
    Px 12 (Y 39) 'K'; Px 14 (Y 39) 'K'
  } else {
    Box 15 (Y 36) 17 (Y 38) 'V'
    Box 21 (Y 34) 25 (Y 37) 'V'
    Box 13 (Y 39) 19 (Y 39) 'B'
    Box 23 (Y 38) 28 (Y 39) 'B'
    Px 25 (Y 39) 'K'; Px 27 (Y 39) 'K'
  }
}

function Gen-Pose([string]$legs,[int]$dy,[string]$blades){
  Reset-C
  Draw-Tengu $legs $dy
  if($blades -eq 'up'){
    Draw-Blade 10 ($global:DY+25) 1 ($global:DY+8)
    Draw-Blade 31 ($global:DY+25) 39 ($global:DY+8)
  } elseif($blades -eq 'mix'){
    Draw-Blade 10 ($global:DY+25) 3 ($global:DY+12)
    Draw-Blade 31 ($global:DY+25) 38 ($global:DY+13)
  } elseif($blades -eq 'fwd'){
    Draw-Blade 10 ($global:DY+25) 1 ($global:DY+31)
    Draw-Blade 31 ($global:DY+25) 39 ($global:DY+19)
  }
  Outline
  return Pose-Lines
}

function Gen-Die3 {
  Reset-C
  Ell 18 31 6 3.6 'B'
  Box 22 29 23 33 'b'
  Box 16 30 17 31 'K'; Box 20 30 21 31 'K'
  Trapz 34 38 10 26 7 29 'M'
  Box 7 37 12 38 'D'; Box 22 37 29 38 'D'
  Box 1 33 8 33 'S'
  Box 2 33 8 33 'H'
  Outline
  return Pose-Lines
}

$pal = 'K=1A0F14 V=2A121A D=4A1A20 M=9E2F3A R=D2475A r=F24050 E=FFD8D0 B=D8CCB2 b=B8A98C S=A8B2BA H=F2EEE6 G=C9A227'

$poses = New-Object System.Collections.ArrayList
[void]$poses.Add([pscustomobject]@{ Name='idle';   Lines=(Gen-Pose 'idle' 0 'up') })
[void]$poses.Add([pscustomobject]@{ Name='runA';   Lines=(Gen-Pose 'runA' -1 'mix') })
[void]$poses.Add([pscustomobject]@{ Name='runB';   Lines=(Gen-Pose 'runB' -1 'up') })
[void]$poses.Add([pscustomobject]@{ Name='attack1';Lines=(Gen-Pose 'idle' 0 'fwd') })
[void]$poses.Add([pscustomobject]@{ Name='attack2';Lines=(Gen-Pose 'runA' -2 'fwd') })
[void]$poses.Add([pscustomobject]@{ Name='die1';   Lines=(Gen-Pose 'idle' 4 'mix') })
[void]$poses.Add([pscustomobject]@{ Name='die2';   Lines=(Gen-Pose 'idle' 10 'mix') })
[void]$poses.Add([pscustomobject]@{ Name='die3';   Lines=(Gen-Die3) })

$slots = @(
 'slot 0 idle','slot 1 idle:dy=1','slot 2 runA','slot 3 runB','slot 4 runA:dx=1','slot 5 runB:dx=-1',
 'slot 6 attack1','slot 7 attack2','slot 8 die1','slot 9 die2','slot 10 die3',
 'slot 11 idle','slot 12 idle','slot 13 idle','slot 14 idle','slot 15 idle'
)

Write-Art 'E:\shpd-web\tools\pixfx\tengu_40.txt' $pal $poses $slots
