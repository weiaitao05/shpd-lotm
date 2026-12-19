param([string]$Art, [int]$W)
$lines = [System.IO.File]::ReadAllLines($Art)
$pose = ''
$n = 0
$bad = 0
foreach ($l in $lines) {
    $t = $l.TrimEnd()
    if ($t -match '^pose ') { $pose = $t.Substring(5).Trim(); $n = 0; continue }
    if ($t -match '^end') { if ($n -ne 15 -and $n -ne $W) { Write-Output ("ROWS " + $pose + " = " + $n); $bad++ }; $pose = ''; continue }
    if ($pose -ne '') {
        $n++
        if ($t.Length -ne $W) { Write-Output ("WIDTH pose=" + $pose + " row=" + $n + " len=" + $t.Length + " [" + $t + "]"); $bad++ }
    }
}
Write-Output ("done bad=" + $bad)
