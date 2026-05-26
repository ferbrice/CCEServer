@echo off
chcp 65001 >nul
title CCEClient - Cliente de Pruebas

echo =========================================
echo    CCEClient - Cliente de Pruebas
echo =========================================
echo.

call java-config.cmd
if %errorlevel% neq 0 (
    echo [ERROR] Configuracion de Java fallida
    pause
    exit /b 1
)

if not exist "CCEClient.jar" (
    echo [ERROR] No existe CCEClient.jar
    echo Ejecute build.cmd primero
    pause
    exit /b 1
)

REM Leer configuración del servidor
for /f "usebackq tokens=1,* delims==" %%a in (`type "config\application.properties" ^| findstr /i "^server.port"`) do set "SERVER_PORT=%%b"
set "SERVER_PORT=%SERVER_PORT: =%"
if "%SERVER_PORT%"=="" set "SERVER_PORT=8443"

for /f "usebackq tokens=1,* delims==" %%a in (`type "config\application.properties" ^| findstr /i "^server.endpoint"`) do set "SERVER_ENDPOINT=%%b"
set "SERVER_ENDPOINT=%SERVER_ENDPOINT: =%"
if "%SERVER_ENDPOINT%"=="" set "SERVER_ENDPOINT=/api/interbank"

echo.
echo =========================================
echo    Iniciando Cliente
echo =========================================
echo.
echo Servidor: https://localhost:%SERVER_PORT%%SERVER_ENDPOINT%
echo.
echo Ejecutando pruebas...
echo =========================================
echo.

"%JAVA_EXE%" %JAVA_OPTS% -jar CCEClient.jar

echo.
echo =========================================
echo    Pruebas completadas
echo =========================================

pause