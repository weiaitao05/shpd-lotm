param(
    [int]$W, [int]$H, [int]$Fw, [int]$Fh,
    [string]$Out,
    [string[]]$Pairs
)
Add-Type -AssemblyName System.Drawing
$bm = New-Object System.Drawing.Bitmap $W, $H
$g = [System.Drawing.Graphics]::FromImage($bm)
$g.Clear([System.Drawing.Color]::Transparent)
$g.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
$cols = [int]($W / $Fw)
foreach ($p in $Pairs) {
    $kv = $p.Split('=')
    $slot = [int]$kv[0]
    $file = $kv[1]
    if (-not (Test-Path $file)) { Write-Output ('MISS ' + $file); continue }
    $img = [System.Drawing.Image]::FromFile($file)
    $x = ($slot % $cols) * $Fw
    $y = [math]::Floor($slot / $cols) * $Fh
    $g.DrawImage($img, $x, $y, $Fw, $Fh)
    $img.Dispose()
}
$g.Dispose()
$bm.Save($Out, [System.Drawing.Imaging.ImageFormat]::Png)
$bm.Dispose()
Write-Output ('composed ' + $Out)
