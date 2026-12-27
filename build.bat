@echo off
setlocal EnableExtensions DisableDelayedExpansion
title Relicbound - Build
cd /d "%~dp0"

set "REQUIRED_JAVA=21"
set "MOD_ID=relicbound"
set "VERSION_FILE=%TEMP%\relicbound_java_%RANDOM%%RANDOM%.txt"
set "RESULT=1"

echo ============================================
echo   Relicbound - Build
echo ============================================
echo.

rem --- 1. Find Java the same way gradlew.bat does -------------------------
if not defined JAVA_HOME goto java_from_path
set "JAVA_EXE=%JAVA_HOME:"=%\bin\java.exe"
if not exist "%JAVA_EXE%" goto bad_java_home
goto check_java

:java_from_path
set "JAVA_EXE=java.exe"
java.exe -version >nul 2>&1
if errorlevel 1 goto no_java

rem --- 2. Check its version -----------------------------------------------
:check_java
"%JAVA_EXE%" -version > "%VERSION_FILE%" 2>&1
if errorlevel 1 goto unreadable_java

set "JAVA_VERSION="
for /f "tokens=3" %%V in ('findstr /c:" version " "%VERSION_FILE%"') do if not defined JAVA_VERSION set "JAVA_VERSION=%%~V"
if not defined JAVA_VERSION goto unreadable_java

set "JAVA_MAJOR="
for /f "tokens=1 delims=.-+_" %%M in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%M"
echo Java found: %JAVA_VERSION%
if not "%JAVA_MAJOR%"=="%REQUIRED_JAVA%" goto wrong_java

rem --- 3. Build -----------------------------------------------------------
if not exist "gradlew.bat" goto no_wrapper
if not exist "gradle\wrapper\gradle-wrapper.jar" goto no_wrapper
if exist "build\libs\%MOD_ID%-*.jar" del /q "build\libs\%MOD_ID%-*.jar" >nul 2>&1

echo.
echo Building. The first build downloads Minecraft and Forge and can take
echo several minutes. Later builds are much faster.
echo.
call gradlew.bat build --console=plain
if errorlevel 1 goto build_failed

rem --- 4. Show the finished JAR -------------------------------------------
set "JAR_FILE="
for /f "delims=" %%J in ('dir /b /a-d "build\libs\%MOD_ID%-*.jar" 2^>nul') do set "JAR_FILE=%CD%\build\libs\%%J"
if not defined JAR_FILE goto no_jar
set "RESULT=0"
goto finish

rem --- Errors -------------------------------------------------------------
:bad_java_home
echo ERROR: JAVA_HOME points to a folder that has no Java in it:
echo   "%JAVA_HOME:"=%"
echo Correct it or remove it, then open a new window and try again.
goto java_help

:no_java
echo ERROR: Java is not installed, or Windows cannot find it.
goto java_help

:unreadable_java
echo ERROR: The Java version could not be read.
if exist "%VERSION_FILE%" type "%VERSION_FILE%"
goto java_help

:wrong_java
echo ERROR: Minecraft 1.21.11 mods need Java %REQUIRED_JAVA%, but this is Java %JAVA_MAJOR%.
goto java_help

:java_help
echo.
echo Install a Java %REQUIRED_JAVA% JDK, for example from:
echo   https://adoptium.net/temurin/releases/?version=%REQUIRED_JAVA%
echo Turn on "Set JAVA_HOME variable" in the installer, then run this file again.
goto finish

:no_wrapper
echo ERROR: The Gradle wrapper files are missing. Download the project again.
goto finish

:build_failed
echo.
echo ERROR: Gradle reported a problem. The cause is in the text above, after
echo "error:" for code problems or "What went wrong:" for everything else.
goto finish

:no_jar
echo ERROR: Gradle finished, but there is no JAR in build\libs.
goto finish

:finish
if exist "%VERSION_FILE%" del /q "%VERSION_FILE%" >nul 2>&1
echo.
echo ============================================
if "%RESULT%"=="0" echo   BUILD SUCCEEDED
if not "%RESULT%"=="0" echo   BUILD FAILED
echo ============================================
if "%RESULT%"=="0" echo Your mod is here:
if "%RESULT%"=="0" echo   "%JAR_FILE%"
echo.
pause
exit /b %RESULT%
