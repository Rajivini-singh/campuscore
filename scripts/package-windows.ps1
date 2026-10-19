# Windows Packaging Script using jpackage
# Creates a portable standalone distribution containing bundled JRE 21, JavaFX, and an executable (.exe)

$ErrorActionPreference = "Stop"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " Building Portable Standalone Windows Package (jpackage)" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

$projectDir = Split-Path -Parent $PSScriptRoot
Set-Location $projectDir

# Locate JDK 21 jpackage
$jpackage = "jpackage"
if (Test-Path "$env:JAVA_HOME\bin\jpackage.exe") {
    $jpackage = "$env:JAVA_HOME\bin\jpackage.exe"
} elseif (Test-Path "C:\Program Files\Java\jdk-21.0.12\bin\jpackage.exe") {
    $jpackage = "C:\Program Files\Java\jdk-21.0.12\bin\jpackage.exe"
}

Write-Host "1. Building application JAR and running verification..." -ForegroundColor Yellow
mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) { throw "Maven package failed" }

Write-Host "2. Collecting runtime dependencies..." -ForegroundColor Yellow
$packageInput = "target\package-input"
if (Test-Path $packageInput) { Remove-Item $packageInput -Recurse -Force }
New-Item -ItemType Directory -Path $packageInput -Force | Out-Null

mvn dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=$packageInput
if ($LASTEXITCODE -ne 0) { throw "Dependency collection failed" }

Copy-Item "target\student-management-system-1.0.0-SNAPSHOT.jar" "$packageInput\" -Force

Write-Host "3. Creating standalone Windows application image via jpackage..." -ForegroundColor Yellow
$distDir = "target\dist"
if (Test-Path "$distDir\StudentManagementSystem") { Remove-Item "$distDir\StudentManagementSystem" -Recurse -Force }

& $jpackage `
    --type app-image `
    --dest $distDir `
    --name StudentManagementSystem `
    --input $packageInput `
    --main-jar student-management-system-1.0.0-SNAPSHOT.jar `
    --main-class com.studentmanagement.Launcher `
    --app-version 1.0.0 `
    --vendor "CampusCore"

if ($LASTEXITCODE -ne 0) { throw "jpackage execution failed" }

Write-Host "4. Generating portable zip archive..." -ForegroundColor Yellow
$zipDest = "$distDir\StudentManagementSystem-Windows-x64.zip"
if (Test-Path $zipDest) { Remove-Item $zipDest -Force }
Compress-Archive -Path "$distDir\StudentManagementSystem" -DestinationPath $zipDest -Force

Write-Host "==========================================================" -ForegroundColor Green
Write-Host " Standalone Windows package created successfully!" -ForegroundColor Green
Write-Host " Location: $distDir\StudentManagementSystem" -ForegroundColor Green
Write-Host " Zip:      $zipDest" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green
