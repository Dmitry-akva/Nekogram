$ErrorActionPreference = 'Stop'

$Root = (Get-Location).Path
$BuildGradle = Join-Path $Root 'TMessagesProj\build.gradle'
$JavaRoot = Join-Path $Root 'TMessagesProj\src\main\java'
$PushHelper = Join-Path $JavaRoot 'tw\nekomimi\nekogram\helpers\PushHelper.java'
$RegDateHelper = Join-Path $JavaRoot 'tw\nekomimi\nekogram\helpers\RegDateHelper.java'
$Dependency = "implementation 'org.lsposed.hiddenapibypass:hiddenapibypass:6.2'"
$Utf8NoBom = New-Object System.Text.UTF8Encoding($false)

if (-not (Test-Path -LiteralPath $BuildGradle -PathType Leaf)) {
    throw "TMessagesProj\build.gradle not found. Run this script from the Nekogram repository root. Current folder: $Root"
}
if (-not (Test-Path -LiteralPath $JavaRoot -PathType Container)) {
    throw "Java source folder not found: $JavaRoot"
}
if (-not (Test-Path -LiteralPath $PushHelper -PathType Leaf)) {
    throw "PushHelper.java not found at the expected path. The repository state differs from commit 761904e."
}
if (-not (Test-Path -LiteralPath $RegDateHelper -PathType Leaf)) {
    throw "RegDateHelper.java not found at the expected path. The repository state differs from commit 761904e."
}

# RegDateHelper uses a removed InlineBotHelper API. Delete it only when no other
# Java/Kotlin source refers to the class. Stop before editing anything otherwise.
$RegDateReferences = @(
    Get-ChildItem -LiteralPath $Root -Recurse -File -Include '*.java','*.kt' |
        Where-Object {
            $_.FullName -ne $RegDateHelper -and
            $_.FullName -notmatch '[\\/](\.git|\.gradle|build|out)[\\/]'
        } |
        Select-String -Pattern '\bRegDateHelper\b'
)
if ($RegDateReferences.Count -gt 0) {
    Write-Host 'RegDateHelper has references outside RegDateHelper.java. No files were changed.' -ForegroundColor Yellow
    $RegDateReferences | ForEach-Object {
        Write-Host ("{0}:{1}: {2}" -f $_.Path, $_.LineNumber, $_.Line.Trim())
    }
    throw 'Do not delete RegDateHelper.java yet. Send the reference lines for a compatible fix.'
}

# 1. Add the missing compile-time dependency to the TMessagesProj module.
$GradleText = [System.IO.File]::ReadAllText($BuildGradle)
if ($GradleText -notmatch [regex]::Escape($Dependency)) {
    $DependenciesPattern = '(?m)^dependencies\s*\{'
    if (-not [regex]::IsMatch($GradleText, $DependenciesPattern)) {
        throw 'Could not find the dependencies { block in TMessagesProj/build.gradle.'
    }
    $GradleText = [regex]::Replace(
        $GradleText,
        $DependenciesPattern,
        { param($Match) $Match.Value + "`r`n    " + $Dependency }
    )
    [System.IO.File]::WriteAllText($BuildGradle, $GradleText, $Utf8NoBom)
    Write-Host 'Added HiddenApiBypass 6.2 to TMessagesProj/build.gradle.'
} else {
    Write-Host 'HiddenApiBypass 6.2 dependency already exists.'
}

# 2. Remove the reference to a SharedConfig field that no longer exists.
$PushText = [System.IO.File]::ReadAllText($PushHelper)
$OldTimestampLine = '(?m)^[ \t]*SharedConfig\.lastUpdateCheckTime[ \t]*=[ \t]*System\.currentTimeMillis\(\);[ \t]*\r?\n'
if ([regex]::IsMatch($PushText, $OldTimestampLine)) {
    $PushText = [regex]::Replace($PushText, $OldTimestampLine, '')
    [System.IO.File]::WriteAllText($PushHelper, $PushText, $Utf8NoBom)
    Write-Host 'Removed obsolete SharedConfig.lastUpdateCheckTime assignment from PushHelper.java.'
} elseif ($PushText -match 'lastUpdateCheckTime') {
    throw 'PushHelper.java still contains lastUpdateCheckTime in an unexpected format. No automatic edit was made to that file.'
} else {
    Write-Host 'PushHelper.java no longer refers to lastUpdateCheckTime.'
}

# 3. RegDateHelper is not referenced by the remaining Java/Kotlin sources.
# UserInfoCell in this commit displays registration_month directly from PeerSettings.
Remove-Item -LiteralPath $RegDateHelper
Write-Host 'Removed unreferenced legacy RegDateHelper.java.'

Write-Host ''
Write-Host 'Compile fix applied. Review the three changes in GitHub Desktop:' -ForegroundColor Green
Write-Host '  - TMessagesProj/build.gradle (modified)'
Write-Host '  - TMessagesProj/.../PushHelper.java (modified)'
Write-Host '  - TMessagesProj/.../RegDateHelper.java (deleted)'
Write-Host 'Commit and push these changes, then run the Build workflow on main.'
