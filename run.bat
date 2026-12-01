@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out -sourcepath src src\app\Main.java || pause
java -cp out app.Main
