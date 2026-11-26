@echo off
setlocal
set "JAVA_HOME=C:\Users\amadeus\AppData\Roaming\PrismLauncher\java\java-runtime-delta"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [1/3] Generating textures...
python scripts\generate_textures.py
if errorlevel 1 exit /b %errorlevel%

echo [2/3] Running datagen...
call gradlew.bat runData --no-daemon
if errorlevel 1 exit /b %errorlevel%

echo [3/3] Building mod jar...
call gradlew.bat build --no-daemon
if errorlevel 1 exit /b %errorlevel%

echo Build complete: build\libs\mekanism_biosynthesis-1.21.1-1.0.0.jar
endlocal
