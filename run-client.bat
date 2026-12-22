@echo off
setlocal
cd /d "%~dp0"

REM Find Maven executable
set "MVN_CMD=mvn"
where mvn >nul 2>nul
if %ERRORLEVEL% neq 0 (
    if exist "C:\Users\ducdu\.m2\wrapper\dists\apache-maven-3.9.16-bin\4200fbc6\apache-maven-3.9.16\bin\mvn.cmd" (
        set "MVN_CMD=C:\Users\ducdu\.m2\wrapper\dists\apache-maven-3.9.16-bin\4200fbc6\apache-maven-3.9.16\bin\mvn.cmd"
    )
)

title PulseOJ - Contestant Client
echo ==============================================================================
echo                 PulseOJ - Contestant Client
echo ==============================================================================
echo Starting Contestant Client workspace and auto-discovering Master...
echo (Default mock account: student01 / password123)
echo.
"%MVN_CMD%" -pl frontend exec:java -Dexec.mainClass="com.vku.pulseoj.frontend.ClientAppLauncher"
pause

