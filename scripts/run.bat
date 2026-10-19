@echo off
setlocal
cd /d "%~dp0.."

REM Configure JDK 21 and Maven paths if not already in system PATH
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-21.0.12" set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
)
if exist "C:\tools\apache-maven-3.9.6\bin" set "PATH=C:\tools\apache-maven-3.9.6\bin;%PATH%"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ==============================================
echo Launching Student Management System (CampusCore)
echo ==============================================

if exist "target\dist\StudentManagementSystem\StudentManagementSystem.exe" (
    echo Launching standalone executable...
    start "" "target\dist\StudentManagementSystem\StudentManagementSystem.exe"
    exit /b 0
)

echo Standalone executable not found, launching via Maven JavaFX plugin...
call mvn javafx:run
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Application failed to launch.
    pause
    exit /b %ERRORLEVEL%
)
