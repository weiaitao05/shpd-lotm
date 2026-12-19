$files = @('snake_new.txt','swarm_new.txt','goo_new.txt')
foreach ($f in $files) {
    $lines = Get-Content -LiteralPath $f
    $out = New-Object System.Collections.Generic.List[string]
    $inPose = $false
    foreach ($l in $lines) {
        if ($l -match '^pose ') {
            if ($inPose) { $out.Add('end') }
            $inPose = $true
            $out.Add($l)
        } elseif ($l -match '^end$') {
            continue
        } elseif ($l -match '^slot ') {
            if ($inPose) { $out.Add('end'); $inPose = $false }
            $out.Add($l)
        } else {
            $out.Add($l)
        }
    }
    if ($inPose) { $out.Add('end') }
    Set-Content -LiteralPath $f -Value $out -Encoding UTF8
    Write-Output "fixed $f"
}
