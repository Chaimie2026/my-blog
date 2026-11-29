@echo off
cd /d "%~dp0"
java -jar ChaimieDesktop.jar
if errorlevel 1 pause
