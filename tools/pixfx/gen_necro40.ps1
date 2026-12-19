Add-Type -AssemblyName System.Drawing
. 'E:\shpd-web\tools\pixfx\lib40.ps1'

$global:DY = 0
function Y([int]$v){ return ($v + $global:DY) }

function Draw-Flame([int]$cx,[int]$top,[int]$bot,[int]$half,[string]$mode){
  Ell $cx (($top+$bot)/2) $half (($bot-$top)/2+0.5) 'g'
  Ell $cx (($top+$bot)/2) ($half-1.1) (($bot-$top)/2-0.6) 'G'
  if($mode -eq 'cast'){
    Ell $cx (($top+$bot)/2) ($half-2.1) (($bot-$top)/2-1.6) 'E'
  } else {
    Box ($cx-1) ($bot-3) ($cx+1) ($bot-1) 'E'
  }
#
  Line $cx $top ($cx-2) ($bot-1) 'G'
  Line $cx $top ($cx+2) ($bot-1) 'G'
}

function Draw-Staff([int]$x,[string]$mode){
  Box $x (Y 10) ($x+1) (Y 38) 'B'
  Box $x (Y 10) $x (Y 38) 'H'
  Box ($x+1) (Y 10) ($x+1) (Y 38) 'b'
#
  Box ($x-1) (Y 15) ($x+2) (Y 15) 'b'
  Box ($x-1) (Y 24) ($x+2) (Y 24) 'b'
  Box ($x-1) (Y 32) ($x+2) (Y 32) 'b'
#
  Ell ($x+0.5) (Y 10) 2.5 1.8 'B'
  Box ($x-1) (Y 10) ($x+2) (Y 10) 'b'
}

function Draw-Necro([string]$legs,[int]$dy,[string]$arms,[string]$mode){
  $global:DY = $dy

  Draw-Staff 5 $mode

#
  Trapz (Y 3) (Y 10) 17 22 12 27 'M'
  Trapz (Y 11) (Y 15) 12 27 12 27 'M'
#
  Line 17 (Y 4) 12 (Y 10) 'L'
  Line 22 (Y 4) 27 (Y 10) 'L'
  Line 12 (Y 10) 11 (Y 15) 'L'
  Line 27 (Y 10) 28 (Y 15) 'V'
#
  Box 14 (Y 9) 25 (Y 15) 'V'
  Box 14 (Y 9) 25 (Y 9) 'K'
#
  Box 16 (Y 11) 18 (Y 12) 'g'
  Box 21 (Y 11) 23 (Y 12) 'g'
  Box 17 (Y 11) 18 (Y 11) 'G'
  Box 22 (Y 11) 23 (Y 11) 'G'
  if($mode -eq 'cast'){
    Box 17 (Y 11) 18 (Y 12) 'E'
    Box 22 (Y 11) 23 (Y 12) 'E'
  }
#
  Box 14 (Y 15) 25 (Y 15) 'b'

#
  Trapz (Y 16) (Y 18) 13 26 10 29 'M'
  Trapz (Y 19) (Y 25) 10 29 11 28 'M'
  Box 10 (Y 19) 10 (Y 25) 'L'
  Box 29 (Y 19) 29 (Y 25) 'V'
#
  if($arms -eq 'down'){
    Box 9 (Y 24) 12 (Y 26) 'L'
    Box 27 (Y 24) 30 (Y 26) 'L'
    Box 9 (Y 26) 11 (Y 26) 'B'
    Box 28 (Y 26) 30 (Y 26) 'B'
#
    Trapz (Y 19) (Y 23) 10 12 7 9 'M'
    Ell 6.5 (Y 22) 2.4 2.2 'B'
    Px 6 (Y 21) 'b'; Px 7 (Y 21) 'b'
    Box 4 (Y 23) 8 (Y 23) 'b'
    Px 5 (Y 24) 'B'; Px 7 (Y 24) 'B'
  } else {
    Box 9 (Y 18) 12 (Y 22) 'L'
    Box 27 (Y 18) 30 (Y 22) 'L'
    Box 9 (Y 17) 11 (Y 18) 'B'
    Box 28 (Y 17) 30 (Y 18) 'B'
  }

#
  Trapz (Y 26) (Y 36) 12 27 9 30 'M'
  Box 9 (Y 26) 12 (Y 34) 'D'
  Box 27 (Y 26) 30 (Y 34) 'V'
#
  foreach($fx in 15,19,23){
    Line $fx (Y 27) ($fx-1) (Y 34) 'D'
  }
#
  foreach($jx in 9,13,17,21,25,29){ Box $jx (Y 37) ($jx+1) (Y 37) 'D' }
  foreach($jx in 11,15,19,23,27){ Box $jx (Y 37) ($jx+1) (Y 38) 'M' }

#
  if($legs -eq 'idle'){
    Box 14 (Y 38) 16 (Y 39) 'b'
    Box 22 (Y 38) 24 (Y 39) 'b'
  } elseif($legs -eq 'runA'){
    Box 12 (Y 37) 15 (Y 39) 'b'
    Box 23 (Y 38) 26 (Y 39) 'b'
  } else {
    Box 15 (Y 38) 18 (Y 39) 'b'
    Box 21 (Y 37) 24 (Y 39) 'b'
  }
}

function Gen-Pose([string]$legs,[int]$dy,[string]$arms,[string]$mode){
  Reset-C
  Draw-Necro $legs $dy $arms $mode
  if($mode -eq 'cast'){
    Draw-Flame 6 ($global:DY+0) ($global:DY+9) 4 'cast'
  } else {
    Draw-Flame 6 ($global:DY+2) ($global:DY+9) 3.2 'idle'
  }
  Outline
  return Pose-Lines
}

# small drifting soul-fire: pointed teardrop, bright core, thin tail
function MiniFlame([int]$cx,[int]$cy){
  Px $cx ($cy-3) 'G'
  Px ($cx-1) ($cy-2) 'g'; Px $cx ($cy-2) 'E'; Px ($cx+1) ($cy-2) 'g'
  Px ($cx-1) ($cy-1) 'g'; Px $cx ($cy-1) 'E'; Px ($cx+1) ($cy-1) 'g'
  Px ($cx-1) $cy 'g'; Px $cx $cy 'E'; Px ($cx+1) $cy 'g'
  Px $cx ($cy+1) 'g'
}

function Gen-Ghost([int]$v){
  Reset-C
# ===== hood (mid tone) behind the skull: pointed cowl + shadow side =====
  Trapz 2 7 19 21 17 23 'M'
  Trapz 7 17 17 23 12 28 'M'
  Trapz 8 17 22 28 21 28 'D'
  Line 17 7 12 17 'H'
  Px 20 1 'M'
# hood cavity (dark recess around the face)
  Trapz 7 16 16 24 15 25 'V'
# ===== dark shroud robe with shoulders and hanging sleeves =====
  Trapz 18 31 12 28 16 24 'D'
# left sleeve / right sleeve (thick, hanging)
  Trapz 19 28 9 12 10 13 'D'
  Trapz 19 28 27 30 26 29 'D'
# seams so the sleeves read separately from the torso
  Line 12 19 12 27 'V'
  Line 27 19 27 27 'V'
# ragged tapered hem
  Box 17 31 23 31 'D'
  Box 19 32 21 32 'D'
  Px 20 33 'D'
# ===== pale skull (brightest element) =====
  Ell 20 12 5.5 6 'B'
  Ell 22 13 3 4.5 'b'
# crack down the brow
  Line 18 7 19 8 'b'
# heavy brow shadow right above the sockets
  Line 16 9 18 10 'b'
  Line 24 9 22 10 'b'
# ===== glaring sockets: inner corners drop, outer corners squint =====
  Px 15 11 'b'; Px 25 11 'b'
  Box 16 11 18 11 'V'
  Box 16 12 18 12 'V'
  Px 17 13 'V'; Px 18 13 'V'
  Box 22 11 24 11 'V'
  Box 22 12 24 12 'V'
  Px 22 13 'V'; Px 23 13 'V'
# angry diagonal eye-slits: outer corner high, inner corner low (a scowl)
  Px 16 11 'E'; Px 17 12 'E'
  Px 24 11 'E'; Px 23 12 'E'
  Px 16 12 'G'; Px 24 12 'G'
  if($v -eq 1){ Px 17 13 'g'; Px 23 13 'g' }
# ===== sharp nose cavity =====
  Px 20 14 'V'
  Px 19 15 'V'; Px 21 15 'V'
  Px 20 16 'V'
  Px 18 15 'b'; Px 22 15 'b'
# ===== snarling maw: teeth inside a black mouth cavity =====
  Box 16 17 24 18 'V'
  Px 17 18 'B'; Px 19 18 'B'; Px 21 18 'B'; Px 23 18 'B'
  Px 17 17 'b'; Px 23 17 'b'
# ===== single soul-fire wisp trailing below the hem =====
  Px 20 34 'G'
  Px 19 35 'g'; Px 20 35 'E'; Px 21 35 'g'
  Px 20 (36+$v) 'G'
  Outline
# ===== drifting embers (after outline -> pure sparks) =====
  if($v -eq 0){
    Px 5 18 'G'; Px 34 11 'G'
  } elseif($v -eq 1){
    Px 6 13 'G'; Px 33 16 'G'
  } else {
    Px 4 22 'G'; Px 35 13 'G'
  }
  return Pose-Lines
}

function Gen-Die3 {
  Reset-C
  Ell 18 32 7 3.6 'M'
  Box 18 30 24 34 'V'
  Ell 11 33 2.6 2 'B'
  Box 13 34 23 34 'b'
  Box 9 36 25 37 'D'
  Outline
  return Pose-Lines
}

$pal = 'K=101A1C V=16282C D=22443E M=3A7A68 L=58A88E H=8ACFB4 B=D8CCB2 b=A89878 G=6CF5A8 g=2E7A52 E=D8FFE8'

$poses = New-Object System.Collections.ArrayList
[void]$poses.Add([pscustomobject]@{ Name='base';  Lines=(Gen-Pose 'idle' 0 'down' 'idle') })
[void]$poses.Add([pscustomobject]@{ Name='base2'; Lines=(Gen-Pose 'runA' 0 'down' 'idle') })
[void]$poses.Add([pscustomobject]@{ Name='cast';  Lines=(Gen-Pose 'idle' 0 'up' 'cast') })
[void]$poses.Add([pscustomobject]@{ Name='runA';  Lines=(Gen-Pose 'runA' -1 'down' 'idle') })
[void]$poses.Add([pscustomobject]@{ Name='die1';  Lines=(Gen-Pose 'idle' 4 'down' 'idle') })
[void]$poses.Add([pscustomobject]@{ Name='die2';  Lines=(Gen-Pose 'idle' 10 'down' 'idle') })
[void]$poses.Add([pscustomobject]@{ Name='die3';  Lines=(Gen-Die3) })
[void]$poses.Add([pscustomobject]@{ Name='ghost';  Lines=(Gen-Ghost 0) })
[void]$poses.Add([pscustomobject]@{ Name='ghostB'; Lines=(Gen-Ghost 1) })
[void]$poses.Add([pscustomobject]@{ Name='ghostC'; Lines=(Gen-Ghost 2) })

$slots = @(
 'slot 0 base','slot 1 base2','slot 2 runA','slot 3 base:dy=1','slot 4 base:dx=1','slot 5 base2:dx=-1',
 'slot 6 cast','slot 7 cast:dy=1','slot 8 cast:dx=1','slot 9 die1','slot 10 die2','slot 11 die3','slot 12 die3:dy=1',
 'slot 13 base','slot 14 base','slot 15 base',
 'slot 16 ghost','slot 17 ghost:dy=1','slot 18 ghost:dy=-1','slot 19 ghost:dx=1','slot 20 ghost:dx=-1',
 'slot 21 ghostB','slot 22 ghostB:dy=1','slot 23 ghostB:dx=1','slot 24 ghostC',
 'slot 25 die1','slot 26 die2','slot 27 die3','slot 28 die3:dy=1',
 'slot 29 ghostB','slot 30 ghostC','slot 31 ghost'
)

Write-Art 'E:\shpd-web\tools\pixfx\necro_40.txt' $pal $poses $slots
