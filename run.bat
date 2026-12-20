@echo off
cd /d "%~dp0"
call gradlew.bat jar || exit /b 1
java -jar "build\libs\dragon-smash-ball.jar"
