param(
    [string]$JavaHome,
    [switch]$SqlServer
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
if (-not $JavaHome) {
    $compiler = (Get-Command javac -ErrorAction Stop).Source
    $JavaHome = Split-Path (Split-Path $compiler -Parent) -Parent
}
$outputDirectory = Join-Path ([System.IO.Path]::GetTempPath()) ('grandhaven-m5-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $outputDirectory | Out-Null
$classpath = Join-Path $projectRoot 'web/WEB-INF/lib/*'
$sources = @(Get-ChildItem (Join-Path $projectRoot 'src/java'), $PSScriptRoot -Recurse -Filter '*.java' | ForEach-Object FullName)
& (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 -cp $classpath -d $outputDirectory @sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
$runtimeClasspath = $outputDirectory + [System.IO.Path]::PathSeparator + $classpath
$environmentNames = @('VNPAY_TMN_CODE','VNPAY_HASH_SECRET','VNPAY_RETURN_URL','VNPAY_PAYMENT_URL','GH_PUBLIC_BASE_URL','GH_LOYALTY_POINTS_PER_STAY')
$previousEnvironment = @{}
foreach ($name in $environmentNames) { $previousEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
try {
    $env:VNPAY_TMN_CODE = 'TEST1234'
    $env:VNPAY_HASH_SECRET = 'module5-regression-only-not-a-real-key'
    $env:VNPAY_RETURN_URL = 'https://example.test/payments/vnpay/return'
    $env:VNPAY_PAYMENT_URL = 'https://example.test/payment'
    $env:GH_PUBLIC_BASE_URL = ''
    $env:GH_LOYALTY_POINTS_PER_STAY = '10'
    & (Join-Path $JavaHome 'bin/java.exe') -cp $runtimeClasspath com.grandhaven.checkout.CheckoutRegressionTest (Join-Path $outputDirectory 'report.xlsx')
    if ($LASTEXITCODE -ne 0) { throw 'Module 5 regression suite failed.' }
    if ($SqlServer) {
        & (Join-Path $JavaHome 'bin/java.exe') -cp $runtimeClasspath com.grandhaven.checkout.SqlServerReadCheck
        if ($LASTEXITCODE -ne 0) { throw 'SQL report verification failed.' }
        & (Join-Path $JavaHome 'bin/java.exe') -cp $runtimeClasspath com.grandhaven.checkout.SqlServerCheckoutTest
        if ($LASTEXITCODE -ne 0) { throw 'SQL transaction verification failed.' }
    }
    Write-Output "Workbook for inspection: $outputDirectory/report.xlsx"
} finally {
    foreach ($name in $environmentNames) { [Environment]::SetEnvironmentVariable($name, $previousEnvironment[$name], 'Process') }
}
