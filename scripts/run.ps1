$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location "$scriptDir\.."

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Launching Student Management System (CampusCore)" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan

$exePath = "target\dist\StudentManagementSystem\StudentManagementSystem.exe"
if (Test-Path $exePath) {
    Write-Host "Launching standalone executable: $exePath" -ForegroundColor Green
    Start-Process $exePath
    exit 0
}

Write-Host "Launching via Maven JavaFX..." -ForegroundColor Yellow
mvn javafx:run
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Application failed to launch with exit code $LASTEXITCODE." -ForegroundColor Red
    exit $LASTEXITCODE
}
