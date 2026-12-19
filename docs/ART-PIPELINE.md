# 像素美术管线与成果索引

> 最后更新：2026-12-19

本仓库包含《诡秘之主》改皮的全部美术源、生成脚本与定稿预览图。

> 出图 API 的服务商、base_url、模型、鉴权、请求/响应示例、脚本清单与计费坑，见 **[API.md](./API.md)**。密钥需向项目负责人索取，通过 `XG_API_KEY` 环境变量注入。

## 1. 当前管线

```
AI 生成（小怪 API / nano-banana-3，图生图，ref = 上一批定稿图）
   ↓  xg_gen.ps1 / xg_poll.ps1
原始出图（2720×1530）
   ↓  quantize_palette.ps1 -Colors 125   ← 只压过渡色，不缩放、不改分辨率
定稿图集（125 色调色板）
   ↓  crop_cell.ps1 裁出单只
单只参考图
   ↓  batch_idle.ps1（一次调用出 4 帧）
待机 4 帧动画
   ↓  80px ASCII 网格（tools/pixfx/*.txt）
   ↓  build_mob.ps1
游戏图集（2560×160，16 帧 × 160px）
   ↓
core/src/main/assets/sprites/*.png
```

## 2. 风格锁定（不可违反）

| 项 | 固定值 |
|---|---|
| 头身比 | 约 2 头身，头高占全身 45%±5%，头宽≈头高 |
| 色块 | 大块平涂，每角色 4~6 色、明暗 2~3 阶 |
| 描边 | 深色 1 像素粗 |
| 配色 | 骨白 `#F2EBD8`、深灰 `#3A3A48`、墨绿 `#2E5E50`、暗红 `#7A2A2A`、黄铜 `#B08A3E` |
| 光源 | 全图只允许 1~2 处发光，且不同角色光源形态必须区分（圆眼/横缝/方形符文/无眼/竖瞳…） |
| 禁止 | 抗锯齿、渐变、柔光、抖动、文字、网格线、红框、灰雾覆盖全图、整体压暗 |
| 动画 | 只改原图已有部位（光明明暗、布片摆动、呼吸起伏），**禁止新增原图不存在的火/光/粒子** |
| 量化 | 必须用 `quantize_palette.ps1`（中位切分取原图主色），**禁止三通道独立取整**（会色相偏移，像损坏图片） |

## 3. 已装进游戏的 80px 图集

`core/src/main/assets/sprites/` 下，2560×160（16 帧 × 160px）：

| 文件 | 角色 |
|---|---|
| `dm100.png` | 机关傀儡 DM100 |
| `guard.png` | 腐化卫兵 |
| `tengu.png` | 鸦形使魔（原 Tengu） |
| `necromancer.png` | 亡者操纵者 |
| `swarm.png` | 灰雾裂瞳 |
| `spectral_necromancer.png` | 灵体（亡灵） |

职业侧：`warrior / mage / rogue / huntress / duelist / cleric` 及其 `_path` 变体均为 80px 版。

Java 侧对应改动：`TextureFilm(texture, 80*ART_RES, 80*ART_RES)` + `scale.set(1f/(ART_RES*2f))`。

## 4. 已出形象（预览在 `art/preview/`）

### 4.1 五批怪物（共 30 只）

| 批次 | 定稿文件 | 内容 |
|---|---|---|
| 第一批（机甲系） | `第一批-调色板125.png` | 1 机关傀儡 · 2 腐化卫兵 · 3 鸦形使魔 · 4 亡者操纵者 · 5 灰雾裂瞳 · 6 缝合尸傀 |
| 第二批（原著生物） | `第二批-v5-调色板125.png` | 1 原初水母 · 2 狼人 · 3 远古鲎 · 4 无定形原质 · 5 灰雾造物 · 6 巫王 |
| 第三批 | `第三批-六怪v4-调色板125.png` | 1 犬绅士 · 2 蛛裙夫人 · 3 怀表石卫 · 4 断旗骑士 · 5 瓷面名伶 · 6 缠带蛇 |
| 第四批 | `第四批-六怪-调色板125.png` | 1 报纸信使 · 2 苦行僧 · 3 蒸汽元素 · 4 哭泣新娘 · 5 鹅毛术士 · 6 蜂巢人偶 |
| 第五批 | `第五批-六怪-调色板125.png` | 1 天平审判官 · 2 钥匙看守 · 3 蜡烛人 · 4 镜中人 · 5 唱片魔 · 6 铁肺病人 |

### 4.2 六职业角色

定稿：`六角色-神秘诡异版.png`

1 灰雾行者（破条长风衣 + 捧旋转灰雾）· 2 血月贵妇（哥特高领长裙 + 枯黑玫瑰）· 3 星象学者（星图斗篷 + 黄铜天文仪）· 4 骸骨祭司（无面骨面具 + 骨串 + 颅骨骨杖）· 5 镜中少女（层叠白裙 + 环绕碎镜）· 6 鸦羽绅士（鸦羽披肩 + 鸟喙高领 + 银尖手杖）

## 5. 待机 4 帧进度

| 批次 | 状态 | 文件命名 |
|---|---|---|
| 第一批 | 6/6 完成 | `第一批-量化125色-格N-待机4帧.png`（格1 为 `动作试验-机关傀儡-待机4帧带火苗.png`） |
| 第二批 | 6/6 完成 | `第二批-v5-调色板125-格N-待机4帧.png` |
| 第三批 | 6/6 完成 | `第三批-六怪v4-调色板125-格N-待机4帧.png` |
| 第四批 | **3/6** | 格1-3 完成；**格4 已生成但量化中断，格5-6 未生成** |
| 第五批 | **0/6** | 未开始 |

## 6. 已知问题

1. **`E:\shpd-web` 原仓库对象库损坏**：`git cat-file` 查不到对象 `46c76f4`，`git archive` 导出即为损坏 tar。本仓库是从工作区按 `git ls-files` 清单重建的**单提交快照**，不含旧提交历史。
2. **AI 出图中间产物未入库**：`tools/pixfx/style_transfer/gen/` 被 `.gitignore` 排除（体积大、可重生成）。预览定稿已单独放入 `art/preview/`。
3. **第四批格4 量化待重跑**：源图 `anim_第四批-六怪-调色板125_3.png` 已生成，量化脚本因进程异常中断。
4. **多数怪物仍是旧 40px 图集**：只有上表 6 只怪物完成 80px 替换，`rat / gnoll / brute / monk` 等仍为旧版。
5. **出图额度**：500 次套餐已用约 50 次。

## 7. 复现步骤

```powershell
# 1. 生成一批形象（ref 指向上一批定稿图）
.\tools\pixfx\style_transfer\xg_gen.ps1 -Key $env:XG_API_KEY -PromptFile .\prompt.txt -Refs .\art\preview\第一批-调色板125.png -Out .\gen\batch6.png

# 2. 若返回 202 异步，轮询取图
.\tools\pixfx\style_transfer\xg_poll.ps1 -Key $env:XG_API_KEY -TaskId <task_id> -Out .\gen\batch6.png

# 3. 125 色量化
.\tools\pixfx\style_transfer\quantize_palette.ps1 -InPath .\gen\batch6.png -OutPath .\art\preview\第六批.png -Colors 125

# 4. 批量待机 4 帧
.\tools\pixfx\style_transfer\batch_idle.ps1 -Sheet .\art\preview\第六批.png -Key $env:XG_API_KEY -Indices @(0,1,2,3,4,5)
```
