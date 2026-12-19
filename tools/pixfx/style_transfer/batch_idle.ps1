param(
  [Parameter(Mandatory)][string]$Sheet,
  [Parameter(Mandatory)][string]$Key,
  [int[]]$Indices = @(1, 2),
  [int]$Cols = 3,
  [int]$Rows = 2,
  [string]$OutDir = 'E:\ai类工具\地牢\发布\预览\Q版风格'
)
$ErrorActionPreference = "Stop"
$base = 'E:\shpd-web\tools\pixfx\style_transfer'
$prompt = Join-Path $base 'prompt_anim_idle.txt'

$sheetName = [IO.Path]::GetFileNameWithoutExtension($Sheet)
foreach ($idx in $Indices) {
  $col = $idx % $Cols
  $row = [int][Math]::Floor($idx / $Cols)
  $refImg = Join-Path $base ("anim_ref_{0}_{1}.png" -f $sheetName, $idx)
  $genImg = Join-Path $base ("gen\anim_{0}_{1}.png" -f $sheetName, $idx)
  $outImg = Join-Path $OutDir ("{0}-格{1}-待机4帧.png" -f $sheetName, ($idx + 1))

  Write-Output "=== [$idx] crop col=$col row=$row ==="
  & (Join-Path $base 'crop_cell.ps1') -InPath $Sheet -OutPath $refImg -Col $col -Row $row -Cols $Cols -Rows $Rows

  Write-Output "=== [$idx] generate ==="
  $genLog = & (Join-Path $base 'xg_gen.ps1') -Key $Key -PromptFile $prompt -Refs $refImg -Out $genImg 2>&1 | Out-String
  Write-Output $genLog.Trim()
  if (-not (Test-Path $genImg)) {
    $m = [regex]::Match($genLog, '"task_id"\s*:\s*"([^"]+)"')
    if (-not $m.Success) { throw "generate failed for index $idx" }
    Write-Output "=== [$idx] async task, polling ==="
    & (Join-Path $base 'xg_poll.ps1') -Key $Key -TaskId $m.Groups[1].Value -Out $genImg
  }

  Write-Output "=== [$idx] quantize ==="
  & (Join-Path $base 'quantize_palette.ps1') -InPath $genImg -OutPath $outImg -Colors 125
  Write-Output "DONE [$idx] -> $outImg"
}
