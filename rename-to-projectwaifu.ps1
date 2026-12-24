# ==============================================================================
# Rename com.phoesai.projectwaifu -> com.phoesai.projectwaifu
# Run from the repository root (e.g. C:\path\to\mika_reference)
# ==============================================================================
param(
    [string]$OldPkg = "com.phoesai.projectwaifu",
    [string]$NewPkg = "com.phoesai.projectwaifu",
    [switch]$DryRun
)

$ErrorActionPreference = "Stop"

# Ensure we are in a git repository
if (-not (Test-Path ".git")) {
    Write-Error "Run this script from the repository root folder containing .git"
    exit 1
}

$OldPath = $OldPkg -replace '\.', [System.IO.Path]::DirectorySeparatorChar
$NewPath = $NewPkg -replace '\.', [System.IO.Path]::DirectorySeparatorChar
$OldSlash = $OldPkg -replace '\.', '/'
$NewSlash = $NewPkg -replace '\.', '/'

Write-Host "=== Project Waifu Package Rename ===" -ForegroundColor Cyan
Write-Host "Old package : $OldPkg ($OldSlash)"
Write-Host "New package : $NewPkg ($NewSlash)"
if ($DryRun) { Write-Host "MODE        : DRY RUN (no changes will be written)" -ForegroundColor Yellow }

# 1. File extensions to update text contents inside
$Extensions = @(
    ".kt", ".java", ".kts", ".gradle", ".xml", ".json",
    ".pro", ".properties", ".toml", ".md", ".sh", ".proto", ".txt"
)

$ExcludedDirs = @("\.git\", "\.gradle\", "\build\", "\.idea\")

$Files = Get-ChildItem -Recurse -File | Where-Object {
    $full = $_.FullName
    $skip = $false
    foreach ($ex in $ExcludedDirs) {
        if ($full -like "*$ex*") { $skip = $true; break }
    }
    (-not $skip) -and ($Extensions -contains $_.Extension.ToLower())
}

$Utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$ModifiedCount = 0

foreach ($file in $Files) {
    $content = [System.IO.File]::ReadAllText($file.FullName, $Utf8NoBom)
    if ($content -match [regex]::Escape($OldPkg) -or $content -match [regex]::Escape($OldSlash)) {
        $updated = $content.Replace($OldPkg, $NewPkg).Replace($OldSlash, $NewSlash)
        if ($updated -ne $content) {
            $ModifiedCount++
            Write-Host "  [TEXT] $($file.FullName.Substring((Get-Location).Path.Length + 1))" -ForegroundColor Green
            if (-not $DryRun) {
                [System.IO.File]::WriteAllText($file.FullName, $updated, $Utf8NoBom)
            }
        }
    }
}

# 2. Move source directories matching com\phoesai\mika -> com\phoesai\projectwaifu
$SrcRoots = Get-ChildItem -Recurse -Directory | Where-Object {
    $_.FullName -like "*$OldPath" -and $_.FullName -notlike "*\.git\*" -and $_.FullName -notlike "*\build\*"
} | Sort-Object { $_.FullName.Length } -Descending

$MovedCount = 0

foreach ($dir in $SrcRoots) {
    $targetDir = $dir.FullName.Replace($OldPath, $NewPath)
    $relOld = $dir.FullName.Substring((Get-Location).Path.Length + 1)
    $relNew = $targetDir.Substring((Get-Location).Path.Length + 1)

    Write-Host "  [MOVE] $relOld -> $relNew" -ForegroundColor Magenta
    $MovedCount++

    if (-not $DryRun) {
        $parent = Split-Path -Parent $targetDir
        if (-not (Test-Path $parent)) {
            New-Item -ItemType Directory -Path $parent -Force | Out-Null
        }
        Move-Item -Path $dir.FullName -Destination $targetDir -Force

        # Clean up empty old parent directories (e.g. phoesai)
        $oldParent = Split-Path -Parent $dir.FullName
        while ($oldParent -and (Test-Path $oldParent)) {
            $items = Get-ChildItem -Path $oldParent -Force
            if ($items.Count -eq 0) {
                Remove-Item -Path $oldParent -Force
                $oldParent = Split-Path -Parent $oldParent
            } else {
                break
            }
        }
    }
}

Write-Host ""
Write-Host "Summary:" -ForegroundColor Cyan
Write-Host "  Text files updated : $ModifiedCount"
Write-Host "  Directories moved  : $MovedCount"

if (-not $DryRun) {
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "  1. Review changes: git status"
    Write-Host "  2. Run tests/build: .\gradlew test"
    Write-Host "  3. Commit & push to a branch for GitHub Actions CI verification."
}