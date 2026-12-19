# 出图 API 接入说明

> 本文档只写调用方式，**不含任何真实密钥**。密钥请通过环境变量注入。

## 1. 服务概览

| 项 | 值 |
|---|---|
| 服务商 | 小怪 API（`xiaoguai123.com`），OpenAI 风格兼容网关 |
| Base URL | `https://www.xiaoguai123.com/v1` |
| 主力模型 | `nano-banana-3`（图生图） |
| 备选模型 | `seedream-5.5`、`gpt-image-2.6` |
| 鉴权 | HTTP Header `Authorization: Bearer <XG_API_KEY>` |
| 环境变量 | `XG_API_KEY`（形如 `sk-xg-...`）、`XG_BASE_URL`、`XG_MODEL` |
| 计费 | 按次，套餐 500 次系列共享。同步 1 次；部分异步任务返回 `requested_units: 3`，**实际扣 3 次** |
| 当前状态 | **已跑通**。同步 200 与异步 202→轮询两条链路均验证出图 |

## 2. 图生图（同步）

```
POST {BASE_URL}/images/edits
Content-Type: multipart/form-data
Authorization: Bearer <XG_API_KEY>

model=nano-banana-3
prompt=<提示词>
image=@ref.png
n=1
```

成功（HTTP 200）：

```json
{ "data": [ { "url": "https://www.xiaoguai123.com/media/xxxx.png" } ] }
```

## 3. 异步任务

若返回 HTTP 202：

```json
{
  "task_id": "fb0393b7-3425-471b-bec4-144ba60bea26",
  "status": "processing",
  "usage": { "unit": "次", "requested_units": 3, "reserved_units": 3 }
}
```

轮询：

```
GET {BASE_URL}/images/async/{task_id}
Authorization: Bearer <XG_API_KEY>
```

`status` 为 `completed` 后从返回的 `url` 下载。**不要重复提交同一任务**，会重复计费。

## 4. 脚本（本仓库 `tools/pixfx/style_transfer/`）

| 脚本 | 用途 |
|---|---|
| `xg_gen.ps1` | 主生成入口：`-Key -PromptFile -Refs -Out` |
| `xg_poll.ps1` | 轮询异步任务：`-Key -TaskId -Out` |
| `xg_edits.ps1` | `/images/edits` 直连封装 |
| `xg_img2img.ps1` | 图生图备选通道 |
| `xg_chat_img.ps1` | 走 chat 接口出图的备选通道 |
| `crop_cell.ps1` | 从图集裁出单只，作为下一次生成的 ref |
| `quantize_palette.ps1` | 125 色中位切分调色板量化（定稿必经） |
| `pixel_hardness.ps1` | 像素质感验收（纯色块占比 / 过渡色比例） |
| `measure_ratio.ps1` | 头身比验收 |
| `batch_idle.ps1` | 批量生成「待机 4 帧」，含异步自动轮询 |

## 5. 产物路径

| 类型 | 路径 | 是否入库 |
|---|---|---|
| API 原始出图 | `tools/pixfx/style_transfer/gen/*.png` | 否（`.gitignore`，可重生成） |
| 裁切参考图 | `tools/pixfx/style_transfer/anim_ref_*.png` | 否 |
| 定稿预览（125 色量化） | `art/preview/*.png` | **是** |
| 80px 图集源文本 | `tools/pixfx/*.txt` | **是** |
| 游戏内图集 | `core/src/main/assets/sprites/*.png` | **是** |

## 6. 使用约定

1. **省额度**：只用 AI 做「形象定调」，动画帧一律程序化或批量模板；每批一次调用出 6 只，不做逐帧调。
2. **ref 必须是上一版定稿**（125 色量化后的图），否则风格会漂。
3. **异步优先轮询，不要重发**。
4. 生成后**必须**跑 `quantize_palette.ps1 -Colors 125`，禁止三通道独立取整（会色相偏移，像损坏图片）。
5. 提示词里必须写死：2 头身、大块平涂、1px 粗描边、光源唯一、**禁止新增原图不存在的火/光/粒子**。

## 7. 密钥获取

向项目负责人索取 `sk-xg-...` 密钥，自行设置：

```powershell
$env:XG_API_KEY = 'sk-xg-你的密钥'
```

**不要把密钥写进任何文件或提交到仓库。**
