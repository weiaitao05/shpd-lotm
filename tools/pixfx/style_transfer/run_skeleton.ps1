$env:Path = "$env:USERPROFILE\.libtv;" + $env:Path
Set-Location "E:\shpd-web\tools\pixfx\style_transfer"

$charDesc = "一具瘦削的骷髅战士：白色头骨（眼窝深黑、下颌露出牙齿）、裸露的肋骨胸廓、细长的骨白色四肢、披挂破旧的深灰色破布斗篷，眼窝中燃着幽绿色的魂火"
$extra = "保持暗黑诡秘的低饱和配色：骨白、深灰、墨绿，禁止使用明亮鲜艳或彩虹色；采用约2.5头身的软萌大头比例、圆润轮廓、统一深色1像素粗描边；纯深绿背景，角色正面站立居中，与图集内其余小人朝向一致；完整保留骷髅的核心识别特征（头骨、肋骨、幽绿眼焰）"

& "E:\shpd-web\tools\pixfx\sprite-style-transfer\scripts\generate.ps1" `
  -Stage slot -Mode box `
  -Char "E:\shpd-web\tools\pixfx\style_transfer\char_skeleton_f0_16x.png" `
  -SheetRef "E:\shpd-web\tools\pixfx\style_transfer\gen\ref_box.png" `
  -Name skeleton_v1 -Rows 2 -Cols 5 -ExistingCount 9 `
  -Ratio 16:9 -Resolution 2K -LibQuality medium -Count 1 `
  -CharDesc $charDesc -ExtraRules $extra `
  -OutDir "E:\shpd-web\tools\pixfx\style_transfer\gen"
