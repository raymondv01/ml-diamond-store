@echo off
rem Compile + jalankan (Windows). Butuh JDK 11+.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if %errorlevel%==0 java -cp out mlstore.Main file.txt
