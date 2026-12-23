@echo off
cd /d "%~dp0"
java -cp "bin;lib\mysql-connector-j-26.10.0.jar" hmteams.Main
pause
