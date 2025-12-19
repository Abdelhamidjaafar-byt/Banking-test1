@echo off
if not exist "out" mkdir out

echo Compiling...
javac -d out src/main/java/com/bank/*.java src/main/java/com/bank/service/*.java src/test/java/com/bank/*.java src/test/java/com/bank/service/*.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed. Please ensure javac is in your PATH.
    echo Default Java PATH might not be set in current shell. Try restarting terminal.
    exit /b %ERRORLEVEL%
)

echo.
echo Running Unit Tests...
java -cp out com.bank.AccountTest

echo.
echo Running Acceptance Test...
java -cp out com.bank.AcceptanceTest

echo.
echo Running Demo App (Manual Test)...
java -cp out com.bank.App
