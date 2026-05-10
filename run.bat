@echo off
javac Main.java
if %errorlevel% neq 0 ( pause & exit /b 1 )
java Main
pause
