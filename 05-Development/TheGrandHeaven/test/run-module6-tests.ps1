param(
    [string]$JavaHome = "C:\Program Files\Java\jdk-17",
    [string]$TomcatHome = "C:\tomcat"
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent

if (-not (Test-Path $JavaHome)) {
    if (Get-Command javac -ErrorAction SilentlyContinue) {
        $compiler = (Get-Command javac).Source
        $JavaHome = Split-Path (Split-Path $compiler -Parent) -Parent
    } else {
        throw "Java SDK not found at $JavaHome. Please specify -JavaHome"
    }
}

$outputDirectory = Join-Path ([System.IO.Path]::GetTempPath()) ('grandhaven-m6-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $outputDirectory | Out-Null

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
    Get-ChildItem (Join-Path $PSScriptRoot 'com/grandhaven/housekeeping') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName.Replace('\', '/') }
)

$sourcesFile = Join-Path $outputDirectory 'sources.txt'
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($sourcesFile, $sources, $utf8NoBom)

Write-Host "Compiling Module 6 source and test classes with JDK 17..." -ForegroundColor Cyan
& (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 -cp $classpath -d $outputDirectory "@$sourcesFile"
if ($LASTEXITCODE -ne 0) { 
    Remove-Item -Recurse -Force $outputDirectory -ErrorAction SilentlyContinue
    throw 'Java compilation failed.' 
}

$runtimeClasspath = $outputDirectory + [System.IO.Path]::PathSeparator + $classpath

try {
    Write-Host "Executing HousekeepingRegressionSuite..." -ForegroundColor Green
    & (Join-Path $JavaHome 'bin/java.exe') -cp $runtimeClasspath com.grandhaven.housekeeping.HousekeepingRegressionSuite
    if ($LASTEXITCODE -ne 0) { throw 'Module 6 regression suite failed.' }
} finally {
    Remove-Item -Recurse -Force $outputDirectory -ErrorAction SilentlyContinue
}
