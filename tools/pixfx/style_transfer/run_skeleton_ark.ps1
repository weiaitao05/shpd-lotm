$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$OutputEncoding = [Text.Encoding]::UTF8

$dir = "E:\shpd-web\tools\pixfx\style_transfer"
Set-Location $dir

$prompt = "第一张参考图是一张 2 行 5 列的 Q 版像素角色图集，右下角有一格红色方框空位。请保持其余 9 个像素小人、纯深绿背景与整体 2x5 网格排版完全不变，去掉红色方框，并在该空位中绘制第二张参考图里的角色。角色：一具瘦削的骷髅战士，白色头骨（深黑眼窝、露出牙齿的下颌）、裸露的肋骨胸廓、细长的骨白四肢、披挂破旧的深灰色破布斗篷，眼窝中燃烧幽绿色魂火。风格要求严格统一为图中其余小人的复古 Q 版像素艺术：相同的像素颗粒大小、深色 1 像素粗描边、相同的头身比例、光影着色与低饱和配色质感、朝向与其他角色一致；采用约 2.5 头身的软萌大头比例、圆润轮廓。保持暗黑诡秘的低饱和配色（骨白、深灰、墨绿），禁止明亮鲜艳或彩虹色。纯深绿背景，角色正面站立居中。"

$env:ARKCLI_NO_UPDATE_NOTIFIER = "1"
$env:ARKCLI_CALLER_TYPE = "ai_agent"
$env:ARKCLI_CALLER_NAME = "trae"
$env:ARKCLI_SKILL_NAME = "arkcli-gen"

arkcli +gen `
  --model doubao-seedream-5.0-pro `
  --modality image `
  --input "@$dir\gen\ref_box.png" `
  --input "@$dir\char_skeleton_f0_16x.png" `
  --inline-local `
  --size 2560x1440 `
  --output-format png `
  --save-to "$dir\gen\ark" `
  --format json `
  --open `
  $prompt
