@echo off
setlocal
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\ru\edu\pr03\*.java || exit /b 1
java -cp out ru.edu.pr03.SelfCheck %*
