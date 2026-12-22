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

title PulseOJ - Judge Worker
echo ==============================================================================
echo                 PulseOJ - Judge Worker Node
echo ==============================================================================
echo Starting Worker Node and auto-discovering Master via UDP...
echo.
"%MVN_CMD%" -pl frontend exec:java -Dexec.mainClass="com.vku.pulseoj.frontend.WorkerAppLauncher"
pause

