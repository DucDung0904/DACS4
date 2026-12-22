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

title PulseOJ - Master Node
echo ==============================================================================
echo                 PulseOJ - Master Node (Teacher Console)
echo ==============================================================================
echo Starting Master Server ^& UI on port 1099 (RMI) / 8888, 8889 (UDP)...
echo.
"%MVN_CMD%" -pl frontend exec:java -Dexec.mainClass="com.vku.pulseoj.frontend.MasterAppLauncher"
pause

