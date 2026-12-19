param([string]$Key, [string]$Model = "seedream-5.5", [string]$Out = "")
$ErrorActionPreference = "Stop"
$dir = "E:\shpd-web\tools\pixfx\style_transfer"

$b1 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("$dir\gen\ref_box.png"))
$b2 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("$dir\char_skeleton_f0_16x.png"))

$prompt = "第一张图是一张 2 行 5 列的 Q 版像素角色图集，右下角有一格红色方框空位。请完全保持其余 9 个像素小人、纯深绿背景与整体 2x5 网格排版不变，去掉红色方框，在该空位中绘制第二张图里的角色。角色：一具瘦削的骷髅战士，白色头骨、深黑眼窝、露出牙齿的下颌、裸露肋骨、细长骨白四肢、破旧深灰破布斗篷，眼窝燃烧幽绿色魂火。风格严格统一为图中其余小人的复古 Q 版像素艺术：相同像素颗粒大小、深色 1 像素粗描边、相同头身比例、光影与低饱和配色质感、朝向一致。约 2.5 头身软萌大头比例、圆润轮廓。保持暗黑诡秘低饱和配色（骨白、深灰、墨绿），禁止明亮鲜艳色。纯深绿背景，角色正面站立居中。"

$bodyObj = @{
  model  = $Model
  prompt = $prompt
  image  = @("data:image/png;base64,$b1", "data:image/png;base64,$b2")
  n      = 1
}
$body = $bodyObj | ConvertTo-Json -Compress -Depth 5

try {
  $r = Invoke-RestMethod -Uri "https://www.xiaoguai123.com/v1/images/generations" -Method Post `
    -Headers @{ Authorization = "Bearer $Key"; "Content-Type" = "application/json" } `
    -Body $body -TimeoutSec 300
  if ($r.data -and $r.data[0].url) {
    Write-Output "OK url=$($r.data[0].url)"
    if ($Out) { Invoke-WebRequest -Uri $r.data[0].url -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out" }
  } elseif ($r.data -and $r.data[0].b64_json) {
    Write-Output "OK b64_len=$($r.data[0].b64_json.Length)"
    if ($Out) { [IO.File]::WriteAllBytes($Out, [Convert]::FromBase64String($r.data[0].b64_json)); Write-Output "saved $Out" }
  } else {
    Write-Output ("UNEXPECTED: " + (($r | ConvertTo-Json -Depth 4) -replace '\s+', ' ').Substring(0, [Math]::Min(700, (($r | ConvertTo-Json -Depth 4)).Length)))
  }
} catch {
  Write-Output "ERR: $($_.Exception.Message)"
  if ($_.ErrorDetails) { Write-Output $_.ErrorDetails.Message.Substring(0, [Math]::Min(700, $_.ErrorDetails.Message.Length)) }
}
