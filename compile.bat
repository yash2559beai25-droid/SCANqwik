@echo off
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "src;lib\*" -d bin src\exceptions\*.java src\model\*.java src\db\*.java src\dao\*.java src\store\*.java src\utility\*.java src\thread\*.java src\service\*.java src\main\*.java
if errorlevel 1 exit /b 1
echo Compile OK. Run with run.bat
