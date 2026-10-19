$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location "$scriptDir\.."

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "CampusCore - Student Management System Launcher" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan

mvn javafx:run -Djavafx.mainClass=com.studentmanagement.launcher.ProjectLauncher
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Project Launcher failed to start with exit code $LASTEXITCODE." -ForegroundColor Red
    exit $LASTEXITCODE
}
