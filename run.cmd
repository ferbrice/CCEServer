@echo off
chcp 65001 >nul
title CCEServer - Servidor

echo =========================================
echo    CCEServer - Servidor
echo =========================================
echo.

call java-config.cmd
if %errorlevel% neq 0 (
    echo [ERROR] Configuracion de Java fallida
    pause
    exit /b 1
)

if not exist "CCEServer.jar" (
    echo [ERROR] No existe CCEServer.jar
    echo Ejecute build.cmd primero
    pause
    exit /b 1
)

REM Leer configuración
for /f "usebackq tokens=1,* delims==" %%a in (`type "config\application.properties" ^| findstr /i "^server.port"`) do set "SERVER_PORT=%%b"
set "SERVER_PORT=%SERVER_PORT: =%"
if "%SERVER_PORT%"=="" set "SERVER_PORT=8443"

for /f "usebackq tokens=1,* delims==" %%a in (`type "config\application.properties" ^| findstr /i "^server.endpoint"`) do set "SERVER_ENDPOINT=%%b"
set "SERVER_ENDPOINT=%SERVER_ENDPOINT: =%"
if "%SERVER_ENDPOINT%"=="" set "SERVER_ENDPOINT=/api/interbank"

if not exist "logs" mkdir logs

echo.
echo =========================================
echo    Iniciando Servidor
echo =========================================
echo.
echo Puerto: %SERVER_PORT%
echo Endpoint: %SERVER_ENDPOINT%
echo URL: https://localhost:%SERVER_PORT%%SERVER_ENDPOINT%
echo.
echo Presione Ctrl+C para detener
echo =========================================
echo.

"%JAVA_EXE%" %JAVA_OPTS% -jar CCEServer.jar

pause