@echo off
setlocal
set "STUDIO=%LOCALAPPDATA%\DevFest-2026\android-studio\bin\studio64.exe"
if not exist "%STUDIO%" set "STUDIO=%ProgramFiles%\Android\Android Studio\bin\studio64.exe"
start "" "%STUDIO%" "%~dp0."
