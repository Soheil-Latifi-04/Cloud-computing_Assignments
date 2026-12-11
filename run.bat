@echo off
REM Compile and run any part of the assignment without Maven (Windows).
REM Usage: run.bat ^<MainClass^> [args...]
REM   e.g. run.bat Exe2
REM        run.bat Part1 time
REM        run.bat Part1 space
REM        run.bat Part1 personal
REM        run.bat Part2
REM        run.bat Part3
REM        run.bat Part4
REM
REM To capture a log (PowerShell):  .\run.bat Part1 time | Tee-Object logs\part1_time.log
REM
REM Requirements: Java 17+ JDK (javac + java on PATH).
REM Note: keep the project in a folder path WITHOUT spaces.

cd /d "%~dp0"

if not exist bin mkdir bin
if not exist logs mkdir logs
if not exist results mkdir results

set CP=lib\cloudsim-3.0.3.jar;lib\commons-math3-3.5.jar;bin

REM list all sources (quoted paths, safe with spaces)
if exist bin\sources.txt del bin\sources.txt
for /r src\main\java %%f in (*.java) do @echo "%%f" >> bin\sources.txt

javac -encoding UTF-8 -d bin -cp "%CP%" @bin\sources.txt
if errorlevel 1 (
    echo COMPILE FAILED
    exit /b 1
)

echo >>> Running org.cloudbus.cloudsim.examples.%1 %2 %3 %4 %5
java -cp "%CP%" org.cloudbus.cloudsim.examples.%1 %2 %3 %4 %5 %6 %7 %8 %9
