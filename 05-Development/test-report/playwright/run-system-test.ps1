# Chay system test The Grand Haven bang Playwright roi sinh bao cao HTML.
#   cd 05-Development\test-report\playwright
#   powershell -ExecutionPolicy Bypass -File .\run-system-test.ps1
# Mat khau chi duoc nhap tai day (khong hien tren man hinh, khong ghi ra file).
param(
  [string]$BaseUrl = 'http://localhost:8080/TheGrandHaven',
  [switch]$AllowWrites
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# 1) Can Node.js 18+ (kem npm)
if (-not (Get-Command npm -ErrorAction SilentlyContinue) -or -not (Get-Command node -ErrorAction SilentlyContinue)) {
  Write-Host 'Chua thay Node.js/npm tren may nay.' -ForegroundColor Red
  Write-Host 'Cai Node.js LTS tai https://nodejs.org (chon ban "LTS", bam Next den het), DONG PowerShell va mo lai, roi chay lai lenh nay.' -ForegroundColor Yellow
  exit 1
}
Write-Host ('Node ' + (node -v) + ', npm ' + (npm -v)) -ForegroundColor DarkGray

function Read-Secret([string]$prompt) {
  $s = Read-Host -Prompt $prompt -AsSecureString
  $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s)
  try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }
}

Write-Host "Ung dung phai dang chay tai $BaseUrl" -ForegroundColor Cyan
$common = Read-Secret 'Mat khau chung cua tai khoan demo (Enter = Staff@123)'
if ($common) { $env:GH_TEST_PASSWORD = $common } else { $env:GH_TEST_PASSWORD = 'Staff@123' }
$g = Read-Secret 'Mat khau cua lily@guest.com (Enter = nhu mat khau chung)'
if ($g) { $env:GH_PW_GUEST = $g }
$a = Read-Secret 'Mat khau cua admin@staff.com (Enter = nhu mat khau chung)'
if ($a) { $env:GH_PW_ADMIN = $a }
# Tai khoan khach RIENG cho test ho so suc khoe (PROF-FLOW-03 xoa toan bo du lieu suc khoe cua tai khoan nay). Enter = bo qua.
$he = Read-Host -Prompt 'Email tai khoan test ho so suc khoe (Enter = bo qua PROF-FLOW-03)'
if ($he) { $env:GH_HEALTH_EMAIL = $he; $env:GH_HEALTH_PASSWORD = Read-Secret 'Mat khau cua tai khoan do' } else { Remove-Item Env:GH_HEALTH_EMAIL -ErrorAction SilentlyContinue; Remove-Item Env:GH_HEALTH_PASSWORD -ErrorAction SilentlyContinue }
$env:GH_BASE_URL = $BaseUrl
if ($AllowWrites) { $env:GH_ALLOW_WRITES = '1' } else { Remove-Item Env:GH_ALLOW_WRITES -ErrorAction SilentlyContinue }

# 2) Cai thu vien (lan dau). Uu tien dung Microsoft Edge / Chrome da cai san, khong tai Chromium (de bi treo)
if (-not (Test-Path node_modules)) { npm install }
$edge = @("$env:ProgramFiles (x86)\Microsoft\Edge\Application\msedge.exe", "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe")
$chrome = @("$env:ProgramFiles\Google\Chrome\Application\chrome.exe", "$env:ProgramFiles (x86)\Google\Chrome\Application\chrome.exe", "$env:LocalAppData\Google\Chrome\Application\chrome.exe")
if ($env:GH_CHANNEL) { Write-Host ('Dung trinh duyet: ' + $env:GH_CHANNEL) }
elseif ($edge | Where-Object { Test-Path $_ }) { $env:GH_CHANNEL = 'msedge'; Write-Host 'Dung Microsoft Edge da cai san.' -ForegroundColor DarkGray }
elseif ($chrome | Where-Object { Test-Path $_ }) { $env:GH_CHANNEL = 'chrome'; Write-Host 'Dung Google Chrome da cai san.' -ForegroundColor DarkGray }
else { Write-Host 'Khong thay Edge/Chrome, tai Chromium cua Playwright...' -ForegroundColor Yellow; npx playwright install chromium }

# 3) Chay test, roi sinh bao cao HTML
npx playwright test -c playwright.system.config.js
node apply-manual-results.js
node build-html-report.js
Write-Host 'Xong. Ket qua: results\results.json, ..\system-test-playwright-report.html, playwright-report\index.html' -ForegroundColor Green
exit 0
