@echo off
setlocal
cd /d "%~dp0"

REM Configure JDK 21 and Maven paths if not already in system PATH
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-21.0.12" set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.12"
)
if exist "C:\tools\apache-maven-3.9.6\bin" set "PATH=C:\tools\apache-maven-3.9.6\bin;%PATH%"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ==============================================
echo Building Student Management System (CampusCore)
echo Running Clean Compilation & Unit Test Suite
echo ==============================================

call mvn clean test
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Build or test execution failed with exit code %ERRORLEVEL%.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo ==============================================
echo [SUCCESS] Build and all 68+ tests passed cleanly!
echo ==============================================
echo.
pause
