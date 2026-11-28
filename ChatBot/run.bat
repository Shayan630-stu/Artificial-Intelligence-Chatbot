@echo off
setlocal
if not exist out mkdir out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
  echo.
  echo Compilation failed. Make sure the JDK is installed ^(javac --version^).
  pause
  exit /b 1
)
java -cp out Main
