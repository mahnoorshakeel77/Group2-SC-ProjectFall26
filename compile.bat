@echo off
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
javac -encoding UTF-8 -d bin -cp "lib\mysql-connector-j-26.10.0.jar" -sourcepath src src\hmteams\Main.java
if errorlevel 1 (
    echo Compilation failed. Check the errors above.
) else (
    echo Compilation successful. Now run run.bat
)
pause
