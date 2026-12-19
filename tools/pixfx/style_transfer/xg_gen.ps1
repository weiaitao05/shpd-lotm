param([string]$Key, [string]$Model = "nano-banana-3", [string]$PromptFile, [string]$Refs = "", [string]$Out = "")
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http

$prompt = [IO.File]::ReadAllText($PromptFile, [Text.Encoding]::UTF8)
$client = New-Object System.Net.Http.HttpClient
$client.Timeout = [TimeSpan]::FromSeconds(300)
$client.DefaultRequestHeaders.Authorization = New-Object System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", $Key)

$content = New-Object System.Net.Http.MultipartFormDataContent
$content.Add((New-Object System.Net.Http.StringContent($Model)), "model")
$content.Add((New-Object System.Net.Http.StringContent($prompt)), "prompt")
$content.Add((New-Object System.Net.Http.StringContent("1")), "n")

$refList = @()
if ($Refs) { $refList = $Refs -split ',' | Where-Object { $_.Trim() -ne '' } }
$i = 0
foreach ($rp in $refList) {
  $i++
  $bytes = [IO.File]::ReadAllBytes($rp.Trim())
  $part = [System.Net.Http.ByteArrayContent]::new([byte[]]$bytes)
  $part.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("image/png")
  $content.Add($part, "image", ("ref$i.png"))
}

$url = if ($refList.Count -gt 0) { "https://www.xiaoguai123.com/v1/images/edits" } else { "https://www.xiaoguai123.com/v1/images/generations" }
Write-Output "POST $url refs=$($refList.Count)"

try {
  $resp = $client.PostAsync($url, $content).Result
  $text = $resp.Content.ReadAsStringAsync().Result
  Write-Output "HTTP $([int]$resp.StatusCode)"
  if ([int]$resp.StatusCode -eq 200) {
    $j = $text | ConvertFrom-Json
    if ($j.data -and $j.data[0].url) { Write-Output "OK url=$($j.data[0].url)"; if ($Out) { Invoke-WebRequest -Uri $j.data[0].url -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out" } }
    elseif ($j.data -and $j.data[0].b64_json) { if ($Out) { [IO.File]::WriteAllBytes($Out, [Convert]::FromBase64String($j.data[0].b64_json)); Write-Output "saved $Out" } }
    else { Write-Output ($text.Substring(0, [Math]::Min(700, $text.Length))) }
  } else {
    Write-Output ($text.Substring(0, [Math]::Min(700, $text.Length)))
  }
} catch {
  Write-Output "ERR: $($_.Exception.Message)"
}
