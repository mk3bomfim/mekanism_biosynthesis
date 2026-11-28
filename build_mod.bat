@echo off
setlocal
set "JAVA_HOME=C:\Users\amadeus\AppData\Roaming\PrismLauncher\java\java-runtime-delta"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [1/2] Running datagen...
call gradlew.bat runData --no-daemon
if errorlevel 1 exit /b %errorlevel%

echo [2/2] Building mod jar...
call gradlew.bat build --no-daemon
if errorlevel 1 exit /b %errorlevel%

for %%f in (build\libs\mekanism_biosynthesis-*.jar) do echo Build complete: %%f
endlocal
