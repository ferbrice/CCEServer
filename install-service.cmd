@echo off
REM ============================================
REM Script para instalar CCEServer como servicio
REM ============================================

title Instalar CCEServer como servicio

echo =========================================
echo    Instalando CCEServer como servicio
echo =========================================
echo.

REM Verificar permisos de administrador
net session >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Se requieren privilegios de administrador
    echo.
    echo Ejecute este script como Administrador
    echo.
    pause
    exit /b 1
)

set "SERVICE_NAME=CCEServer"
set "SERVICE_DISPLAY=CCE Server Transferencias Interbancarias"
set "SERVICE_DESCRIPTION=Servidor de Transferencias Interbancarias con la CCE Peru"

REM Verificar si el servicio ya existe
sc query "%SERVICE_NAME%" >nul 