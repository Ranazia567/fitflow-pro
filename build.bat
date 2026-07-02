@echo off
:: ============================================================
::  Student Management System — Windows Build & Run Script
::  Prerequisites: JDK 11+, sqlite-jdbc-3.39.3.0.jar in lib\
:: ============================================================

setlocal

set "SRC_DIR=src"
set "OUT_DIR=out"
set "LIB_DIR=lib"
set "MAIN_CLASS=com.sms.Main"
set "JAR_NAME=SMS.jar"

:: ── Check JDK ────────────────────────────────────────────────────────────────
where javac >nul 2>&1 || (
    echo [ERROR] javac not found. Install JDK 11+ and add it to PATH.
    pause & exit /b 1
)

:: ── Check JDBC driver ────────────────────────────────────────────────────────
if not exist "%LIB_DIR%\sqlite-jdbc-3.39.3.0.jar" (
    echo [WARN] %LIB_DIR%\sqlite-jdbc-3.39.3.0.jar not found.
    echo        Download from: https://github.com/xerial/sqlite-jdbc
    echo        Place it in the lib\ folder, then run this script again.
    pause & exit /b 1
)

:: ── Compile ───────────────────────────────────────────────────────────────────
echo [1/3] Compiling sources...
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

javac -cp "%LIB_DIR%\sqlite-jdbc-3.39.3.0.jar" ^
      -d "%OUT_DIR%" ^
      -sourcepath "%SRC_DIR%" ^
      "%SRC_DIR%\com\sms\Main.java"

if errorlevel 1 (
    echo [ERROR] Compilation failed. See errors above.
    pause & exit /b 1
)

echo [2/3] Compilation successful!

:: ── Create manifest ───────────────────────────────────────────────────────────
echo Main-Class: %MAIN_CLASS%> "%OUT_DIR%\MANIFEST.MF"
echo Class-Path: ../lib/sqlite-jdbc-3.39.3.0.jar>> "%OUT_DIR%\MANIFEST.MF"

:: ── Package JAR ───────────────────────────────────────────────────────────────
echo [3/3] Creating %JAR_NAME%...
jar cfm "%JAR_NAME%" "%OUT_DIR%\MANIFEST.MF" -C "%OUT_DIR%" .

echo.
echo ============================================================
echo  Build complete! To run:
echo    java -cp "%JAR_NAME%;%LIB_DIR%\sqlite-jdbc-3.39.3.0.jar" %MAIN_CLASS%
echo  Or double-click run.bat
echo ============================================================
echo.

pause
