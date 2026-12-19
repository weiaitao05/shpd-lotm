param(
    [int]$Zoom = 8
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$T  = 'E:\shpd-web\tools\pixfx'
$FR = Join-Path $T 'frames'

$mobs = @(
    @{ name='bat';      fw=30; fh=30; cols=8;  idle=@(2,1);                                   run=@(1,2);             attack=@(2,3,4,1); die=@(5,6,7) },
    @{ name='slime';    fw=28; fh=24; cols=9;  idle=@(0,1,1,0);                               run=@(2,8,8,2);         attack=@(1,4,5,6); die=@(2,6,7) },
    @{ name='gnoll';    fw=24; fh=30; cols=21; idle=@(0,0,0,1,0,0,1,1);                       run=@(4,5);             attack=@(2,3,0);   die=@(8,9,10) },
    @{ name='skeleton'; fw=24; fh=30; cols=21; idle=@(0,0,0,0,0,0,0,0,0,0,0,0,0,1,2,3);       run=@(4,5,5,6,7);       attack=@(9,10,8);  die=@(12,13,14) },
    @{ name='crab';     fw=32; fh=32; cols=16; idle=@(0,1,0,2);                               run=@(3,4,5,6,7);       attack=@(8,9,10);  die=@(11,12,13,14) }
)

foreach ($m in $mobs) {
    $sheet = [System.Drawing.Bitmap]::FromFile((Join-Path $FR ('new_' + $m.name + '.png')))
    $groups = @(
        @{ bg=[System.Drawing.Color]::FromArgb(255,32,36,44); slots=$m.idle },
        @{ bg=[System.Drawing.Color]::FromArgb(255,26,34,30); slots=$m.run },
        @{ bg=[System.Drawing.Color]::FromArgb(255,40,30,34); slots=$m.attack },
        @{ bg=[System.Drawing.Color]::FromArgb(255,20,20,24); slots=$m.die }
    )
    $gap = [int]($m.fw / 2)
    $total = 0
    foreach ($g in $groups) { $total += $g.slots.Count * $m.fw + $gap }

    $W = $total * $Zoom
    $H = $m.fh * $Zoom
    $out = New-Object System.Drawing.Bitmap $W, $H
    $gr = [System.Drawing.Graphics]::FromImage($out)
    $gr.Clear([System.Drawing.Color]::FromArgb(255,18,18,22))
    $gr.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $gr.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half

    $x = 0
    foreach ($g in $groups) {
        $panel = New-Object System.Drawing.Bitmap ($g.slots.Count * $m.fw), $m.fh
        $pg = [System.Drawing.Graphics]::FromImage($panel)
        $pg.Clear($g.bg)
        $px = 0
        foreach ($s in $g.slots) {
            $sx = ($s % $m.cols) * $m.fw
            $sy = [math]::Floor($s / $m.cols) * $m.fh
            $pg.DrawImage($sheet, (New-Object System.Drawing.Rectangle $px, 0, $m.fw, $m.fh), (New-Object System.Drawing.Rectangle $sx, $sy, $m.fw, $m.fh), [System.Drawing.GraphicsUnit]::Pixel)
            $px += $m.fw
        }
        $pg.Dispose()
        $gr.DrawImage($panel, ($x * $Zoom), 0, ($panel.Width * $Zoom), ($panel.Height * $Zoom))
        $x += $panel.Width + $gap
        $panel.Dispose()
    }
    $gr.Dispose()
    $p = Join-Path $FR ('prev_' + $m.name + '.png')
    $out.Save($p, [System.Drawing.Imaging.ImageFormat]::Png)
    $out.Dispose()
    $sheet.Dispose()
    Write-Output ("preview " + $p)
}
