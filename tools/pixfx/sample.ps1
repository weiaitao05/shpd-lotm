param([string]$Sheet, [string]$Pts = "220,470;200,500;260,430")
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$src = [System.Drawing.Bitmap]::FromFile($Sheet)
foreach ($p in $Pts.Split(';')) {
    $a = $p.Split(',')
    $c = $src.GetPixel([int]$a[0], [int]$a[1])
    Write-Output ("$p => $($c.R),$($c.G),$($c.B)")
}
$src.Dispose()
