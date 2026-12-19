param([string]$Key, [string]$Model = "nano-banana-3", [string]$Out = "", [string]$Raw = "")
$ErrorActionPreference = "Stop"
$dir = "E:\shpd-web\tools\pixfx\style_transfer"

$b1 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("$dir\gen\ref_box.png"))
$b2 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("$dir\char_skeleton_f0_16x.png"))

$prompt = "第一张图是一张 2 行 5 列的 Q 版像素角色图集，右下角有一格红色方框空位。请完全保持其余 9 个像素小人、纯深绿背景与整体 2x5 网格排版不变，去掉红色方框，在该空位中绘制第二张图里的角色。角色：一具瘦削的骷髅战士，白色头骨、深黑眼窝、露出牙齿的下颌、裸露肋骨、细长骨白四肢、破旧深灰破布斗篷，眼窝燃烧幽绿色魂火。风格严格统一为图中其余小人的复古 Q 版像素艺术：相同像素颗粒大小、深色 1 像素粗描边、相同头身比例、光影与低饱和配色质感、朝向一致。约 2.5 头身软萌大头比例、圆润轮廓。保持暗黑诡秘低饱和配色（骨白、深灰、墨绿），禁止明亮鲜艳色。纯深绿背景，角色正面站立居中。"

$payload = @{
  model    = $Model
  messages = @(
    @{
      role    = "user"
      content = @(
        @{ type = "text"; text = $prompt },
        @{ type = "image_url"; image_url = @{ url = "data:image/png;base64,$b1" } },
        @{ type = "image_url"; image_url = @{ url = "data:image/png;base64,$b2" } }
      )
    }
  )
  modalities = @("image", "text")
}
$body = $payload | ConvertTo-Json -Compress -Depth 10

try {
  $r = Invoke-RestMethod -Uri "https://www.xiaoguai123.com/v1/chat/completions" -Method Post `
    -Headers @{ Authorization = "Bearer $Key"; "Content-Type" = "application/json" } `
    -Body $body -TimeoutSec 300
  $json = $r | ConvertTo-Json -Depth 12
  if ($Raw) { [IO.File]::WriteAllText($Raw, $json, (New-Object System.Text.UTF8Encoding($false))) }
  Write-Output ("top_keys=" + (($r.PSObject.Properties.Name) -join ','))
  $msg = $r.choices[0].message
  if ($msg) {
    Write-Output ("msg_keys=" + (($msg.PSObject.Properties.Name) -join ','))
    $c = $msg.content
    if ($c -is [string]) {
      Write-Output "content_str_len=$($c.Length)"
      $m = [regex]::Match($c, 'https?://[^\s\)"'']+\.(png|jpg|jpeg|webp)')
      if (-not $m.Success) { $m = [regex]::Match($c, 'https?://[^\s\)"'']+') }
      if ($m.Success) { Write-Output "found_url=$($m.Value)"; if ($Out) { Invoke-WebRequest -Uri $m.Value -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out" } }
    } elseif ($c) {
      Write-Output ("content_parts=" + $c.Count)
      foreach ($part in $c) { if ($part.image_url -and $part.image_url.url) { Write-Output "part_url=$($part.image_url.url)"; if ($Out) { Invoke-WebRequest -Uri $part.image_url.url -OutFile $Out -TimeoutSec 180; Write-Output "saved $Out" } } }
    }
    if ($msg.images) { Write-Output "images_field=$($msg.images.Count)" }
  }
  if (-not $Out) { Write-Output ($json.Substring(0, [Math]::Min(800, $json.Length))) }
} catch {
  Write-Output "ERR: $($_.Exception.Message)"
  if ($_.ErrorDetails) { Write-Output $_.ErrorDetails.Message.Substring(0, [Math]::Min(700, $_.ErrorDetails.Message.Length)) }
}
