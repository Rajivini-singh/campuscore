# Build script for Student Management System (PowerShell)
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Building Student Management System" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan

mvn clean test
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Build or tests failed with exit code $LASTEXITCODE." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "[SUCCESS] Build and tests completed successfully." -ForegroundColor Green
