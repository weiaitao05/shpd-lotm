param([string]$Key, [string]$Model = "nano-banana-3", [string]$Out = "", [string]$FieldName = "image")
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http
$dir = "E:\shpd-web\tools\pixfx\style_transfer"

$prompt = "第一张图是一张 2 行 5 列的 Q 版像素角色图集，右下角有一格红色方框空位。请完全保持其余 9 个像素小人、纯深绿背景与整体 2x5 网格排版不变，去掉红色方框，在该空位中绘制第二张图里的角色。角色：一具瘦削的骷髅战士，白色头骨、深黑眼窝、露出牙齿的下颌、裸露肋骨、细长骨白四肢、破旧深灰破布斗篷，眼窝燃烧幽绿色魂火。风格严格统一为图中其余小人的复古 Q 版像素艺术：相同像素颗粒大小、深色 1 像素粗描边、相同头身比例、光影与低饱和配色质感、朝向一致。约 2.5 头身软萌大头比例、圆润轮廓。保持暗黑诡秘低饱和配色（骨白、深灰、墨绿），禁止明亮鲜艳色。纯深绿背景，角色正面站立居中。"

$client = New-Object System.Net.Http.HttpClient
$client.Timeout = [TimeSpan]::FromSeconds(300)
$client.DefaultRequestHeaders.Authorization = New-Object System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", $Key)

$content = New-Object System.Net.Http.MultipartFormDataContent
$content.Add((New-Object System.Net.Http.StringContent($Model)), "model")
$content.Add((New-Object System.Net.Http.StringContent($prompt)), "prompt")
$content.Add((New-Object System.Net.Http.StringContent("1")), "n")

foreach ($pair in @(@("$dir\gen\ref_box.png", "ref.png"), @("$dir\char_skeleton_f0_16x.png", "char.png"))) {
  $bytes = [IO.File]::ReadAllBytes($pair[0])
  $part = [System.Net.Http.ByteArrayContent]::new([byte[]]$bytes)
  $part.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("image/png")
  $content.Add($part, $FieldName, $pair[1])
}

try {
  $resp = $client.PostAsync("https://www.xiaoguai123.com/v1/images/edits", $content).Result
  $text = $resp.Content.ReadAsStringAsync().Result
  Write-Output "HTTP $([int]$resp.StatusCode)"
  if ([int]$resp.StatusCode -eq 200) {
    $j = $text | ConvertFrom-Json
    if ($j.data -and $j.data[0].url) { Write-Output "OK url=$($j.data[0].url)"; if ($Out) { Invoke-WebRequest -Uri $j.data[0].url -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out" } }
    elseif ($j.data -and $j.data[0].b64_json) { Write-Output "OK b64=$($j.data[0].b64_json.Length)"; if ($Out) { [IO.File]::WriteAllBytes($Out, [Convert]::FromBase64String($j.data[0].b64_json)); Write-Output "saved $Out" } }
    else { Write-Output ($text.Substring(0, [Math]::Min(700, $text.Length))) }
  } else {
    Write-Output ($text.Substring(0, [Math]::Min(700, $text.Length)))
  }
} catch {
  Write-Output "ERR: $($_.Exception.Message)"
  if ($_.Exception.InnerException) { Write-Output "INNER: $($_.Exception.InnerException.Message)" }
}
