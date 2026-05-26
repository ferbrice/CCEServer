@echo off
title Configurar Java

echo =========================================
echo    Configurar ruta de Java
echo =========================================
echo.
echo Ingrese la ruta completa de su JDK
echo Ejemplo: C:\Program Files\Java\jdk-17.0.9
echo.

set /p "JAVA_PATH=C:\Program Files\Java\jdk-1.8"

if not exist "%JAVA_PATH%\bin\java.exe" (
    echo [ERROR] No se encuentra java.exe en la ruta especificada
    pause
    exit /b 1
)

echo.
echo Actualizando java-config.cmd...

(
echo @echo off
echo REM ============================================
echo REM Configuración de Java para CCEServer
echo REM ============================================
echo set "JAVA_HOME_CUSTOM=%JAVA_PATH%"
echo.
echo REM ============================================
echo set "JAVA_EXE="
echo.
echo if defined JAVA_HOME_CUSTOM (
echo     if exist "%%JAVA_HOME_CUSTOM%%\bin\java.exe" (
echo         set "JAVA_EXE=%%JAVA_HOME_CUSTOM%%\bin\java.exe"
echo         set "JAVAC_EXE=%%JAVA_HOME_CUSTOM%%\bin\javac.exe"
echo         echo [OK] Usando Java: %%JAVA_HOME_CUSTOM%%
echo     ) else (
echo         echo [ERROR] No se encuentra Java en: %%JAVA_HOME_CUSTOM%%
echo         exit /b 1
echo     )
echo )
echo.
echo if not defined JAVA_EXE (
echo     where java ^>nul 2^>nul
echo     if %%errorlevel%% equ 0 (
echo         for /f "delims=" %%%%i in ('where java') do set "JAVA_EXE=%%%%i"
echo         echo [OK] Usando Java del PATH: %%JAVA_EXE%%
echo     ) else (
echo         echo [ERROR] No se encontró Java en el sistema
echo         exit /b 1
echo     )
echo )
echo.
echo echo Version Java:
echo "%%JAVA_EXE%%" -version 2^>^&1
echo.
echo set "JAVA_OPTS=-Xms256m -Xmx512m -Dfile.encoding=UTF-8"
echo.
echo exit /b 0
) > java-config.cmd

echo.
echo [OK] Configuracion actualizada
echo.
echo Ejecute run.cmd para iniciar el servidor
echo.

pause