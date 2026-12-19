param([string]$Img, [int]$Fw, [int]$Fh, [int]$Cols, [int]$Rows, [int]$Frame)
Add-Type -AssemblyName System.Drawing
$b = New-Object System.Drawing.Bitmap ((Resolve-Path $Img).Path)
$ox = ($Frame % $Cols) * $Fw
$oy = [math]::Floor($Frame / $Cols) * $Fh
$map = @{}
$chars = '0123456789abcdefghijklmnopqrstuvwxyz'
$idx = 0
$grid = @()
for ($y = 0; $y -lt $Fh; $y++) {
    $row = ''
    for ($x = 0; $x -lt $Fw; $x++) {
        $c = $b.GetPixel($ox + $x, $oy + $y)
        if ($c.A -lt 8) { $row += '.'; continue }
        $k = ('{0:X2}{1:X2}{2:X2}' -f $c.R, $c.G, $c.B)
        if (-not $map.ContainsKey($k)) { $map[$k] = $chars[$idx]; $idx++ }
        $row += $map[$k]
    }
    $grid += $row
}
foreach ($kv in $map.GetEnumerator() | Sort-Object Value) { Write-Output ($kv.Value + '=' + $kv.Key) }
Write-Output '---'
$grid | ForEach-Object { Write-Output $_ }
$b.Dispose()
