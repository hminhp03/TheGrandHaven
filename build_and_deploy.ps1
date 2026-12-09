$ErrorActionPreference = 'Stop'
$projectRoot = Join-Path $PSScriptRoot '05-Development/TheGrandHeaven'
$JavaHome = "C:\Program Files\Java\jdk-17"
$TomcatHome = "C:\tomcat"

if (-not (Test-Path $JavaHome)) {
    if (Get-Command javac -ErrorAction SilentlyContinue) {
        $compiler = (Get-Command javac).Source
        $JavaHome = Split-Path (Split-Path $compiler -Parent) -Parent
    } else {
        throw "Java SDK not found at $JavaHome"
    }
}

$destClasses = Join-Path $projectRoot "build/web/WEB-INF/classes"
if (-not (Test-Path $destClasses)) {
    New-Item -ItemType Directory -Path $destClasses -Force | Out-Null
}

$classpathParts = @(
    (Join-Path $projectRoot 'web/WEB-INF/lib/*'),
    (Join-Path $projectRoot 'test/lib/*')
)
if (Test-Path $TomcatHome) {
    $classpathParts += (Join-Path $TomcatHome 'lib/*')
}
$classpath = $classpathParts -join [System.IO.Path]::PathSeparator

$sources = @(
    Get-ChildItem (Join-Path $projectRoot 'src/java') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName.Replace('\', '/') }
)

$sourcesFile = Join-Path $projectRoot "build/sources.txt"
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($sourcesFile, $sources, $utf8NoBom)

Write-Host "Compiling src/java to build/web/WEB-INF/classes..." -ForegroundColor Cyan
& (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 -cp $classpath -d $destClasses "@$sourcesFile"
if ($LASTEXITCODE -ne 0) { 
    throw 'Compilation to build/web/WEB-INF/classes failed'
}

Remove-Item $sourcesFile -Force -ErrorAction SilentlyContinue

Write-Host "Syncing web files to build/web..." -ForegroundColor Cyan
Copy-Item (Join-Path $projectRoot 'web/views/housekeeping/laundry-create.jsp') (Join-Path $projectRoot 'build/web/views/housekeeping/laundry-create.jsp') -Force

Write-Host "Build and deploy completed successfully!" -ForegroundColor Green

