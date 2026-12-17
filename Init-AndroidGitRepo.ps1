[CmdletBinding()]
param([string]$RepoDir = ".", [string]$RemoteUrl = "")
Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
$root = (Resolve-Path -Path $RepoDir).Path
Set-Location -Path $root
$dirs = @("shared-data","android-app/app/src/main/assets","android-app/app/src/main/java/lk/sladc/drugorder/data/local","android-app/app/src/main/java/lk/sladc/drugorder/data/model","android-app/app/src/main/java/lk/sladc/drugorder/data/repository","android-app/app/src/main/java/lk/sladc/drugorder/ui/screens",".github/workflows")
foreach ($d in $dirs) { $p = Join-Path $root $d; if (-not (Test-Path $p)) { New-Item -ItemType Directory -Path $p -Force | Out-Null } }
$gi = ".gradle/`nbuild/`n**/build/`nlocal.properties`n.idea/`n*.iml`n*.tmp`n*.log"
[System.IO.File]::WriteAllText((Join-Path $root ".gitignore"), $gi, [System.Text.UTF8Encoding]::new($false))
if (-not (Test-Path (Join-Path $root ".git"))) { git init -b main }
if (-not [string]::IsNullOrWhiteSpace($RemoteUrl)) { git remote remove origin 2>$null; git remote add origin $RemoteUrl }
Write-Host "READY: $root" -ForegroundColor Green