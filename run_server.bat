@echo off
if not exist "out" mkdir out

echo Compiling Server...
javac -d out @sources.txt
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed.
    exit /b %ERRORLEVEL%
)

echo Starting Server...
java -cp out com.bank.BankServer
