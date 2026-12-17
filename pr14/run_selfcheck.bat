@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\main\java\ru\edu\pr11\*.java
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr11.SelfCheck %*
