@echo off
title Cliente de Pruebas CCEServer

echo =========================================
echo    Ejecutando Cliente de Pruebas CCEServer
echo =========================================
echo.

call java-config.cmd
if %errorlevel% neq 0 (
    echo [ERROR] Configuracion de Java fallida
    pause
    exit /b 1
)

if not exist "CCEServer.jar" (
    echo [ERROR] No existe CCEServer.jar. Ejecute build.cmd primero.
    pause
    exit /b 1
)

echo.
echo Iniciando cliente...
"%JAVA_EXE%" %JAVA_OPTS% -cp CCEServer.jar com.sanms.test.cceserver.client.TestClient

echo.
pause
