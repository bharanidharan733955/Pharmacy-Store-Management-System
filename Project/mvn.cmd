@echo off
where mvn >nul 2>&1
if %ERRORLEVEL% equ 0 (
    call mvn %*
) else if exist "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" (
    call "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" %*
) else (
    echo [ERROR] Maven not found in PATH or IntelliJ installation.
    exit /b 1
)
