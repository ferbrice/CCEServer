@echo off
title Compilando CCEServer y CCEClient

echo =========================================
echo    Compilando CCEServer y CCEClient
echo =========================================
echo.

call java-config.cmd
if %errorlevel% neq 0 (
    echo [ERROR] Configuracion de Java fallida
    pause
    exit /b 1
)

where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Maven no encontrado
    pause
    exit /b 1
)

echo Limpiando...
call mvn clean

echo Compilando...
call mvn compile

echo Generando JARs...
call mvn package

REM Copiar JAR del servidor
if exist "target\CCEServer.jar" (
    copy /Y "target\CCEServer.jar" "CCEServer.jar" >nul
    echo [OK] CCEServer.jar generado
) else (
    echo [ERROR] No se genero CCEServer.jar
)

REM Copiar JAR del cliente
if exist "target\CCEClient.jar" (
    copy /Y "target\CCEClient.jar" "CCEClient.jar" >nul
    echo [OK] CCEClient.jar generado
) else (
    echo [ERROR] No se genero CCEClient.jar
)

REM Mostrar tamaños
echo.
echo Tamaño de los archivos:
if exist "CCEServer.jar" for %%A in ("CCEServer.jar") do echo   CCEServer.jar: %%~zA bytes
if exist "CCEClient.jar" for %%A in ("CCEClient.jar") do echo   CCEClient.jar: %%~zA bytes

REM Crear directorios
if not exist "config" mkdir config
if not exist "certs" mkdir certs
if not exist "logs" mkdir logs

echo.
echo =========================================
echo    Compilacion exitosa!
echo =========================================
echo.
echo Archivos generados:
echo   - CCEServer.jar
echo   - CCEClient.jar
echo.
echo Para ejecutar el servidor: run.cmd
echo Para ejecutar el cliente: run-client.cmd
echo.

pause