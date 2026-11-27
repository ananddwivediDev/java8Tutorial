@echo off
REM Compile and run the Java Interview Tutorial as a Java module (needs JDK 17+ on PATH).
REM Usage:  run.bat              -> interactive menu
REM         run.bat java8        -> run one topic
REM         run.bat StreamBasics -> run one class
REM         run.bat all          -> run everything

setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed. Make sure JDK 17 or newer is installed: java -version
    exit /b 1
)
del sources.txt
java --module-path out --module com.interview/com.interview.Main %*
endlocal
