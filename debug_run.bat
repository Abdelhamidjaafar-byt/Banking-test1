@echo off
if not exist "out" mkdir out
echo Finding sources...
dir /s /b src\main\java\*.java > sources.txt
echo Compiling...
javac -d out @sources.txt
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed
    type sources.txt
    exit /b 1
)
echo Starting server...
java -cp out com.bank.BankServer
