@echo off
cd /d "%~dp0"
call gradlew.bat check jar
exit /b %errorlevel%
