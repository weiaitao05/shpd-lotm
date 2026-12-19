param([string]$Key, [string]$TaskId, [string]$Out, [int]$MaxSec = 240)
$ErrorActionPreference = "Stop"
$deadline = (Get-Date).AddSeconds($MaxSec)
$last = ""
while ((Get-Date) -lt $deadline) {
  try {
    $r = Invoke-RestMethod -Uri "https://www.xiaoguai123.com/v1/tasks/$TaskId" -Headers @{ Authorization = "Bearer $Key" } -TimeoutSec 60
    $st = $r.status
    if ($st -ne $last) { Write-Output "[$((Get-Date).ToString('HH:mm:ss'))] status=$st progress=$($r.progress)"; $last = $st }
    if ($st -eq "succeeded" -or $st -eq "completed") {
      $u = $r.data[0].url
      if (-not $u -and $r.data[0].b64_json) {
        [IO.File]::WriteAllBytes($Out, [Convert]::FromBase64String($r.data[0].b64_json)); Write-Output "saved(b64) $Out"; exit 0
      }
      if ($u) { Invoke-WebRequest -Uri $u -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out"; exit 0 }
      Write-Output ("NO_URL: " + (($r | ConvertTo-Json -Depth 5 -Compress)).Substring(0, [Math]::Min(600, ($r | ConvertTo-Json -Depth 5 -Compress).Length))); exit 1
    }
    if ($st -eq "failed" -or $st -eq "cancelled") {
      Write-Output ("TASK_$st : " + (($r | ConvertTo-Json -Depth 5 -Compress)).Substring(0, [Math]::Min(600, ($r | ConvertTo-Json -Depth 5 -Compress).Length))); exit 1
    }
  } catch { Write-Output "poll_err: $($_.Exception.Message)" }
  Start-Sleep -Seconds 6
}
Write-Output "TIMEOUT last=$last"
