@echo off
REM Windows batch script to trigger package-windows.ps1
echo ==========================================================
echo  Student Management System - Standalone Packaging
echo ==========================================================

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0package-windows.ps1"
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Packaging failed with exit code %ERRORLEVEL%.
    exit /b %ERRORLEVEL%
)

echo Packaging complete.
