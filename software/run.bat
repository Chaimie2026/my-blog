@echo off
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Chaimie Launcher requires Java 17 or newer.
  echo The installer does not bundle a Java runtime.
  echo Opening the official Java download page...
  start "" "https://www.java.com/download/"
  pause
  exit /b 1
)
start "" javaw -jar ChaimieDesktop.jar
