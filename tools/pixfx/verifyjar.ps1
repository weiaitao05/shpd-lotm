param([string]$Jar, [string]$SrcDir)
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead($Jar)
$names = @('snake','swarm','goo','thief','guard','dm100','necromancer','tengu')
foreach ($n in $names) {
    $entry = $zip.Entries | Where-Object { $_.FullName -eq "sprites/$n.png" }
    if ($null -eq $entry) { Write-Output "$n MISSING"; continue }
    $ms = New-Object System.IO.MemoryStream
    $s = $entry.Open()
    $s.CopyTo($ms)
    $s.Close()
    $ms.Position = 0
    $md5 = [System.Security.Cryptography.MD5]::Create()
    $h1 = [BitConverter]::ToString($md5.ComputeHash($ms)).Replace('-','')
    $ms.Dispose()
    $h2 = (Get-FileHash -Algorithm MD5 (Join-Path $SrcDir "$n.png")).Hash
    if ($h1 -eq $h2) { Write-Output "$n OK" } else { Write-Output "$n DIFF" }
}
$zip.Dispose()
