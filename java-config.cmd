@echo off
REM ============================================
REM Configuración de Java para CCEServer
REM ============================================
REM SOLO EDITAR LA SIGUIENTE LÍNEA CON SU RUTA DE JAVA
REM ============================================

REM set "JAVA_HOME_CUSTOM=C:\Program Files\Java\jdk-1.8"
REM set "JAVA_HOME_CUSTOM=C:\Program Files\Amazon Corretto\jdk11.0.29_7"
set "JAVA_HOME_CUSTOM=C:\Program Files\Java\jdk-1.8"

REM ============================================
REM NO EDITAR DEBAJO DE ESTA LÍNEA
REM ============================================

set "JAVA_EXE="

if defined JAVA_HOME_CUSTOM (
    if exist "%JAVA_HOME_CUSTOM%\bin\java.exe" (
        set "JAVA_EXE=%JAVA_HOME_CUSTOM%\bin\java.exe"
        set "JAVAC_EXE=%JAVA_HOME_CUSTOM%\bin\javac.exe"
        echo [OK] Usando Java: %JAVA_HOME_CUSTOM%
    ) else (
        echo [ERROR] No se encuentra Java en: %JAVA_HOME_CUSTOM%
        exit /b 1
    )
)

if not defined JAVA_EXE (
    where java >nul 2>nul
    if %errorlevel% equ 0 (
        for /f "delims=" %%i in ('where java') do set "JAVA_EXE=%%i"
        echo [OK] Usando Java del PATH: %JAVA_EXE%
    ) else (
        echo [ERROR] No se encontró Java en el sistema
        exit /b 1
    )
)

echo Version Java:
"%JAVA_EXE%" -version 2>&1

set "JAVA_OPTS=-Xms256m -Xmx512m -Dfile.encoding=UTF-8"

exit /b 0