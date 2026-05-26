@echo off
title Generando Paquete

echo =========================================
echo    Generando Paquete CCEServer
echo =========================================
echo.

if not exist "CCEServer.jar" (
    echo [ERROR] Ejecute build.cmd primero
    pause
    exit /b 1
)

set "VERSION=1.0.0"
set "PACKAGE_NAME=CCEServer_%VERSION%"
set "DIST_DIR=dist"

if exist "%DIST_DIR%" rmdir /s /q "%DIST_DIR%"
mkdir "%DIST_DIR%"

echo Creando estructura...
mkdir "%DIST_DIR%\%PACKAGE_NAME%" 2>nul
mkdir "%DIST_DIR%\%PACKAGE_NAME%\config" 2>nul
mkdir "%DIST_DIR%\%PACKAGE_NAME%\certs" 2>nul
mkdir "%DIST_DIR%\%PACKAGE_NAME%\logs" 2>nul

echo Copiando archivos...
copy "CCEServer.jar" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "CCEClient.jar" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "java-config.cmd" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "run.cmd" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "run-client.cmd" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "build.cmd" "%DIST_DIR%\%PACKAGE_NAME%\" >nul
copy "generate-certs.cmd" "%DIST_DIR%\%PACKAGE_NAME%\" >nul

echo Copiando configuraciones...
copy "config\application.properties" "%DIST_DIR%\%PACKAGE_NAME%\config\" >nul
copy "config\logback.xml" "%DIST_DIR%\%PACKAGE_NAME%\config\" >nul

echo Creando README...
(
echo =========================================
echo CCEServer - Servidor CCE Peru
echo =========================================
echo.
echo ARCHIVOS:
echo   - CCEServer.jar  (Servidor)
echo   - CCEClient.jar  (Cliente de pruebas)
echo.
echo INICIAR SERVIDOR:
echo   run.cmd
echo.
echo INICIAR CLIENTE:
echo   run-client.cmd
echo.
echo CONFIGURACION:
echo   Editar config\application.properties
echo.
echo =========================================
) > "%DIST_DIR%\%PACKAGE_NAME%\README.txt"

echo Creando ZIP...
cd "%DIST_DIR%"
powershell -Command "Compress-Archive -Path '%PACKAGE_NAME%\*' -DestinationPath '%PACKAGE_NAME%.zip' -Force"
cd ..

echo.
echo =========================================
echo    Paquete generado!
echo =========================================
echo.
echo Archivo: %DIST_DIR%\%PACKAGE_NAME%.zip
echo Contenido:
echo   - CCEServer.jar (Servidor)
echo   - CCEClient.jar (Cliente)
echo   - scripts y configuraciones
echo.

pause