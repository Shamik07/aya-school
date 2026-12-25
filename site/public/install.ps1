$ErrorActionPreference = "Stop"

# Installer for the pre-built Aya CLI binary on Windows (`aya.exe`).
# Usage:
#   irm https://aya.shamik.app/install.ps1 | iex
#   # or direct from GitHub:
#   irm https://raw.githubusercontent.com/Shamik07/aya-school/main/tools/aya-cli/install.ps1 | iex
# Optional env overrides:
#   $env:AYA_VERSION = "aya-cli-v0.2.0"
#   $env:AYA_INSTALL_DIR = "$env:LOCALAPPDATA\aya\bin"
#   $env:AYA_REPO = "Shamik07/aya-school"

$Repo = if ($env:AYA_REPO) { $env:AYA_REPO } else { "Shamik07/aya-school" }
$InstallDir = if ($env:AYA_INSTALL_DIR) { $env:AYA_INSTALL_DIR } else { Join-Path $env:LOCALAPPDATA "aya\bin" }
$Version = $env:AYA_VERSION

if (-not $Version) {
    $Releases = Invoke-RestMethod -Uri "https://api.github.com/repos/$Repo/releases?per_page=20"
    $Match = $Releases | Where-Object { $_.tag_name -like "aya-cli-v*" } | Select-Object -First 1
    if (-not $Match) {
        throw "Could not find an aya-cli-v* release in $Repo. Set `$env:AYA_VERSION explicitly."
    }
    $Version = $Match.tag_name
}

if ($Version -notlike "aya-cli-v*") {
    throw "AYA_VERSION must start with aya-cli-v (got: $Version)"
}

$ArchiveName = "aya-x86_64-pc-windows-msvc.zip"
$BaseUrl = "https://github.com/$Repo/releases/download/$Version"
$WorkDir = Join-Path ([System.IO.Path]::GetTempPath()) ("aya-install-" + [System.Guid]::NewGuid().ToString())
New-Item -ItemType Directory -Force -Path $WorkDir | Out-Null

try {
    $ArchivePath = Join-Path $WorkDir $ArchiveName
    $SumsPath = Join-Path $WorkDir "SHA256SUMS.txt"

    Write-Host "Installing aya ($Version) -> $InstallDir\aya.exe"
    Invoke-WebRequest -Uri "$BaseUrl/$ArchiveName" -OutFile $ArchivePath -UseBasicParsing
    Invoke-WebRequest -Uri "$BaseUrl/SHA256SUMS.txt" -OutFile $SumsPath -UseBasicParsing

    $Expected = $null
    foreach ($Line in Get-Content $SumsPath) {
        $Parts = $Line -split '\s+'
        if ($Parts.Count -ge 2 -and ($Parts[1] -eq $ArchiveName -or $Parts[1] -eq "*$ArchiveName")) {
            $Expected = $Parts[0].ToLowerInvariant()
            break
        }
    }
    if (-not $Expected) {
        throw "Missing checksum entry for $ArchiveName in SHA256SUMS.txt"
    }

    $Actual = (Get-FileHash -Path $ArchivePath -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($Actual -ne $Expected) {
        throw "SHA-256 mismatch for $ArchiveName (expected $Expected, got $Actual)"
    }

    $ExtractDir = Join-Path $WorkDir "out"
    Expand-Archive -Path $ArchivePath -DestinationPath $ExtractDir -Force
    New-Item -ItemType Directory -Force -Path $InstallDir | Out-Null
    Copy-Item -Path (Join-Path $ExtractDir "aya.exe") -Destination (Join-Path $InstallDir "aya.exe") -Force

    $Installed = & (Join-Path $InstallDir "aya.exe") --version
    Write-Host "Installed: $Installed"
    if (-not (($env:Path -split ';') -contains $InstallDir)) {
        Write-Host "note: add $InstallDir to your user PATH to run 'aya' from any terminal."
    }
} finally {
    Remove-Item -Recurse -Force $WorkDir -ErrorAction SilentlyContinue
}
