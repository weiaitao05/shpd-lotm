Add-Type -AssemblyName System.Drawing
. 'E:\shpd-web\tools\pixfx\lib40.ps1'

$global:DY = 0
function Y([int]$v){ return ($v + $global:DY) }

#
function Draw-Mist([int]$dy,[int]$grow){
  $global:DY = $dy
  Ell 19.5 (Y 21) (14+$grow) 9.5 'M'
  Ell 13 (Y 14) 6.5 5 'M'
  Ell 26 (Y 15) 6.5 5 'M'
  Ell 19.5 (Y 11) 7.5 4.5 'M'
  Ell 8  (Y 24) 5 4.5 'M'
  Ell 31 (Y 24) 5 4.5 'M'
#
  Ell 15 (Y 11) 5.5 3 'L'
  Ell 25 (Y 12) 5 3 'L'
#
  Ell 19.5 (Y 27) 13 6 'D'
#
  Line 8 (Y 6) 12 (Y 12) 'L'
  Line 19 (Y 3) 19 (Y 9) 'L'
  Line 27 (Y 4) 25 (Y 11) 'L'
}

function Draw-Face([string]$eye){
#
  Ell 19.5 (Y 18) 7 6 'B'
  Box 19.5 -1 0 0 'B'
#
  Line 14 (Y 14) 17 (Y 17) 'b'
  Line 25 (Y 13) 23 (Y 17) 'b'
  Line 22 (Y 21) 26 (Y 25) 'b'
  Line 15 (Y 22) 13 (Y 26) 'b'
#
  Box 17 (Y 14) 21 (Y 24) 'K'
  if($eye -eq 'open'){
    Box 18 (Y 15) 19 (Y 22) 'G'
    Box 18 (Y 15) 19 (Y 16) 'E'
    Box 20 (Y 15) 20 (Y 22) 'g'
  } elseif($eye -eq 'blink'){
    Box 18 (Y 19) 19 (Y 19) 'G'
    Box 17 (Y 18) 21 (Y 20) 'K'
  } else {
    Box 18 (Y 15) 20 (Y 23) 'E'
    Box 17 (Y 14) 21 (Y 13) 'K'
  }
#
  Box 16 (Y 26) 23 (Y 26) 'K'
  Px 18 (Y 26) 'B'; Px 21 (Y 26) 'B'
}

function Draw-Tentacles([int]$dy){
  $global:DY = $dy
#
  Line 11 (Y 30) 9 (Y 36) 'D'
  Line 12 (Y 30) 10 (Y 37) 'M'
  Line 10 (Y 36) 7 (Y 37) 'M'
  Line 19 (Y 31) 19 (Y 38) 'D'
  Line 20 (Y 31) 20 (Y 38) 'M'
  Line 20 (Y 38) 22 (Y 39) 'M'
  Line 28 (Y 30) 30 (Y 36) 'D'
  Line 27 (Y 30) 29 (Y 37) 'M'
  Line 30 (Y 36) 33 (Y 37) 'M'
}

function Gen-Base([string]$eye,[string]$tear,[int]$grow){
  Reset-C
  Draw-Mist 0 $grow
  Draw-Face $eye
  Draw-Tentacles 0
  if($tear -ne ''){
    if($tear -eq 'a'){
      Line 12 (Y 6) 17 (Y 13) 'H'
      Line 27 (Y 8) 23 (Y 14) 'H'
    } elseif($tear -eq 'b'){
      Line 10 (Y 4) 16 (Y 12) 'H'
      Line 29 (Y 5) 24 (Y 13) 'H'
      Line 14 (Y 30) 20 (Y 22) 'H'
    } else {
      Line 9 (Y 3) 15 (Y 12) 'H'
      Line 30 (Y 4) 24 (Y 13) 'H'
      Line 13 (Y 31) 21 (Y 22) 'H'
      Line 26 (Y 30) 20 (Y 23) 'H'
    }
  }
  Outline
  return Pose-Lines
}

function Gen-Shards {
  Reset-C
#
  Line 10 8 14 13 'B'
  Line 24 6 21 11 'B'
  Line 6 20 9 24 'B'
  Line 32 19 29 23 'B'
  Line 16 30 18 34 'B'
  Line 24 30 22 34 'B'
  Box 19 2 20 6 'K'
  Box 19 8 20 9 'G'
  Box 18 12 21 12 'K'
  Outline
  return Pose-Lines
}

function Gen-Blank {
  Reset-C
  return Pose-Lines
}

$pal = 'K=0E1216 D=2A323C M=46525F L=6C7C8C H=9FB0BF B=DCD6C4 S=8A8272 G=7FF0B0 E=D8FFF0'

$poses = New-Object System.Collections.ArrayList
[void]$poses.Add([pscustomobject]@{ Name='base';   Lines=(Gen-Base 'open'  ''  0) })
[void]$poses.Add([pscustomobject]@{ Name='blink';  Lines=(Gen-Base 'blink' ''  0) })
[void]$poses.Add([pscustomobject]@{ Name='attack'; Lines=(Gen-Base 'wide'  ''  2) })
[void]$poses.Add([pscustomobject]@{ Name='tear1';  Lines=(Gen-Base 'open'  'a' 1) })
[void]$poses.Add([pscustomobject]@{ Name='tear2';  Lines=(Gen-Base 'open'  'b' 2) })
[void]$poses.Add([pscustomobject]@{ Name='tear3';  Lines=(Gen-Base 'wide'  'c' 3) })
[void]$poses.Add([pscustomobject]@{ Name='shards';  Lines=(Gen-Shards) })
[void]$poses.Add([pscustomobject]@{ Name='blank';   Lines=(Gen-Blank) })

$slots = @(
 'slot 0 base','slot 1 base:dy=-1','slot 2 blink','slot 3 base:dy=1','slot 4 base:dx=1','slot 5 blink:dy=-1',
 'slot 6 attack','slot 7 attack:dy=-1','slot 8 attack:dx=1','slot 9 base','slot 10 tear1','slot 11 tear2',
 'slot 12 tear3','slot 13 shards','slot 14 blank','slot 15 base'
)

Write-Art 'E:\shpd-web\tools\pixfx\swarm_40.txt' $pal $poses $slots

