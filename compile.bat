@echo off
setlocal
if not exist bin mkdir bin
javac -d bin -cp "lib\*;bin" src\model\*.java src\repository\*.java src\database\*.java src\controller\*.java src\view\*.java
if errorlevel 1 (
    echo Compilation failed. Check the errors above.
    exit /b 1
)
echo Compilation successful.
exit /b 0
