$ErrorActionPreference = 'Stop'
. "E:\shpd-web\tools\pixfx\lib80.ps1"

# ===== 软萌 Q 版骷髅 v5（2.2 头身，破布围巾，粗描边） =====
$pal = 'K=1A1A22 W=F2EBD8 w=D6CBAE s=FFFAF0 d=3A3A48 D=545468 g=2FA85A G=6BE889'

Reset-C

# --- 1. 披风（最外层，两片） ---
Trapz 33 58 26 29 22 26 'd'
Trapz 33 58 51 54 54 58 'd'
for ($y = 33; $y -le 58; $y++) {
  for ($x = 18; $x -le 62; $x++) {
    if ((GetPx $x $y) -eq 'd') { if ($x -le 26) { Px $x $y 'D' } }
  }
}
Px 22 58 '.'; Px 25 57 '.'; Px 58 58 '.'; Px 55 57 '.'

# --- 2. 颈 ---
Box 37 29 43 33 'w'

# --- 3. 破布围巾（窄领圈 + 两侧垂布） ---
Box 32 34 48 35 'd'
Box 33 35 47 36 'd'
Px 31 36 'd'; Px 31 37 'd'; Px 32 38 'd'
Px 49 36 'd'; Px 49 37 'd'; Px 48 38 'd'
Box 32 34 34 35 'D'
Box 33 35 35 35 'D'

# --- 4. 躯干（窄，短） ---
Trapz 36 52 34 46 36 44 'W'

# --- 5. 骨盆 ---
Box 34 52 46 55 'w'

# --- 6. 手臂（4px 宽，和躯干留缝） ---
Line 30 36 29 48 'W'; Line 31 36 30 48 'W'; Line 32 36 31 48 'W'
Box 29 48 32 51 'W'
Line 50 36 51 48 'w'; Line 49 36 50 48 'w'; Line 48 36 49 48 'w'
Box 48 48 51 51 'w'

# --- 7. 腿（短）+ 脚 ---
Box 35 55 38 64 'W'
Box 42 55 45 64 'w'
Box 33 64 38 66 'W'
Box 42 64 47 66 'w'

# --- 8. 头骨 ---
Ell 40 20 13 10.5 'W'
Trapz 25 30 33 47 36 44 'W'

# --- 9. 光影 ---
for ($y = 9; $y -le 32; $y++) {
  for ($x = 24; $x -le 56; $x++) {
    if ((GetPx $x $y) -eq 'W') {
      if ($x -ge 47) { Px $x $y 'w' }
      elseif ($x -le 32) { Px $x $y 's' }
    }
  }
}
for ($y = 36; $y -le 54; $y++) {
  for ($x = 30; $x -le 50; $x++) {
    if ((GetPx $x $y) -eq 'W') {
      if ($x -ge 44) { Px $x $y 'w' }
      elseif ($x -le 36) { Px $x $y 's' }
    }
  }
}

# --- 10. 眼窝 ---
Ell 34 20 3.5 4 'K'
Ell 46 20 3.5 4 'K'
Box 33 22 35 23 'g'
Px 34 22 'G'
Box 45 22 47 23 'g'
Px 46 22 'G'

# --- 11. 鼻 + 牙 ---
Px 40 25 'K'
Box 39 26 41 26 'K'
Box 36 28 44 28 'K'
Px 37 29 'K'; Px 40 29 'K'; Px 43 29 'K'

# --- 12. 描边 ---
Outline

$poses = @(
  [pscustomobject]@{ Name = 'idle0'; Lines = (Pose-Lines) }
)
$slots = @('slot 0 idle0')
Write-Art 'E:\shpd-web\tools\pixfx\skeleton_q_80.txt' $pal $poses $slots
