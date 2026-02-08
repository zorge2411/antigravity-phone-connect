@echo off
setlocal enabledelayedexpansion

:: Find roden af workflow-mappen (tre niveauer op fra .kilocode/skills/gsd-enable/)
set "WORKFLOW_ROOT=%~dp0..\..\.."
cd /d "%WORKFLOW_ROOT%"

echo [GSD] Initialiserer workflow i: %CD%

:: 1. Clone templaten midlertidigt
echo [GSD] Henter template...
git clone https://github.com/toonight/get-shit-done-for-antigravity.git gsd-temp-clone
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Kunne ikke forbinde til GitHub.
    exit /b 1
)

:: 2. Kopier de skjulte mapper til workflow-roden
set "folders=.agent .gemini .gsd"
for %%f in (%folders%) do (
    if exist "gsd-temp-clone\%%f" (
        echo [GSD] Installerer %%f...
        xcopy "gsd-temp-clone\%%f" "%%f\" /E /I /H /Y >nul
    )
)

:: 3. Oprydning
echo [GSD] Rydder op...
rd /s /q gsd-temp-clone

echo [SUCCESS] GSD er nu aktiv i denne mappe.
exit /b 0