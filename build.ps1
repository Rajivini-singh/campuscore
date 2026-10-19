$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location "$scriptDir"

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Building Student Management System (CampusCore)" -ForegroundColor Cyan
Write-Host "Running Clean Compilation & Unit Test Suite" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan

mvn clean test
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Build or test execution failed with exit code $LASTEXITCODE." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host "[SUCCESS] Build and all 68+ tests passed cleanly!" -ForegroundColor Green
Write-Host "==============================================" -ForegroundColor Green
Write-Host ""
