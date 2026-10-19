@echo off
setlocal
cd /d "%~dp0"

echo ==============================================
echo Pushing CampusCore to GitHub
echo Destination: https://github.com/Rajivini-singh/campuscore.git
echo ==============================================
echo.

git push -u origin main
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [NOTE] If this is your first time pushing to GitHub:
    echo 1. Ensure you created the repository 'campuscore' at: https://github.com/new
    echo 2. If a browser window opened, click 'Sign in with browser' to authorize Git.
    echo.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo ==============================================
echo [SUCCESS] Successfully pushed all files to GitHub!
echo Repository: https://github.com/Rajivini-singh/campuscore
echo ==============================================
echo.
pause
