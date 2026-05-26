@echo off
title Generando Certificados CCEServer

echo =========================================
echo    Generando Certificados CCEServer
echo    Servidor y Cliente para mTLS
echo =========================================
echo.

call java-config.cmd
if %errorlevel% neq 0 (
    echo [ERROR] Configuracion de Java fallida
    pause
    exit /b 1
)

if defined JAVA_HOME_CUSTOM (
    set "KEYTOOL=%JAVA_HOME_CUSTOM%\bin\keytool.exe"
    set "OPENSSL=openssl"
) else (
    set "KEYTOOL=keytool"
)

echo [INFO] Usando keytool: %KEYTOOL%
echo.

REM Verificar OpenSSL
where openssl >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] OpenSSL no encontrado
    echo Por favor instale OpenSSL desde: https://slproweb.com/products/Win32OpenSSL.html
    pause
    exit /b 1
)

REM Crear estructura de directorios
echo [INFO] Creando estructura de directorios...
if not exist "certs" mkdir certs
if not exist "certs\ca" mkdir certs\ca
if not exist "certs\server" mkdir certs\server
if not exist "certs\client" mkdir certs\client
if not exist "certs\keys" mkdir certs\keys
echo.

cd certs

REM ============================================
REM 1. Generar CA Root
REM ============================================
echo ==========================================
echo PASO 1: Generando CA Root
echo ==========================================
echo.

echo [1.1] Generando llave privada CA Root...
openssl genrsa -out ca/ca-root.key 2048
echo [OK] Llave CA Root generada

echo [1.2] Generando certificado CA Root (valido por 10 años)...
openssl req -new -x509 -days 3650 -key ca/ca-root.key -out ca/ca-root.crt -subj "/CN=CCE Root CA/C=PE/ST=Lima/L=Lima/O=CCE Peru/OU=Certification Authority" -sha256
echo [OK] Certificado CA Root generado

echo [1.3] Verificando CA Root...
openssl x509 -in ca/ca-root.crt -text -noout | findstr "Subject:"
echo.

REM ============================================
REM 2. Generar CA Intermedia
REM ============================================
echo ==========================================
echo PASO 2: Generando CA Intermedia
echo ==========================================
echo.

echo [2.1] Generando llave privada CA Intermedia...
openssl genrsa -out ca/ca-intermediate.key 2048
echo [OK] Llave CA Intermedia generada

echo [2.2] Generando CSR para CA Intermedia...
openssl req -new -key ca/ca-intermediate.key -out ca/ca-intermediate.csr -subj "/CN=CCE Intermediate CA/C=PE/ST=Lima/L=Lima/O=CCE Peru/OU=Intermediate Certification Authority" -sha256
echo [OK] CSR CA Intermedia generado

echo [2.3] Generando archivo de configuración para extensión...
(
echo [ v3_ca ]
echo basicConstraints = critical, CA:TRUE, pathlen:0
echo keyUsage = critical, digitalSignature, keyCertSign, cRLSign
echo subjectKeyIdentifier = hash
echo authorityKeyIdentifier = keyid:always,issuer
) > ca/v3_ca.ext

echo [2.4] Firmando CA Intermedia con CA Root...
openssl x509 -req -days 1825 -in ca/ca-intermediate.csr -CA ca/ca-root.crt -CAkey ca/ca-root.key -CAcreateserial -out ca/ca-intermediate.crt -extfile ca/v3_ca.ext -extensions v3_ca -sha256
echo [OK] Certificado CA Intermedia generado y firmado

echo [2.5] Verificando CA Intermedia...
openssl verify -CAfile ca/ca-root.crt ca/ca-intermediate.crt
echo.

REM ============================================
REM 3. Generar Certificado del Servidor
REM ============================================
echo ==========================================
echo PASO 3: Generando Certificado del Servidor
echo ==========================================
echo.

echo [3.1] Generando llave privada del servidor...
openssl genrsa -out server/server.key 2048
echo [OK] Llave del servidor generada

echo [3.2] Generando CSR para el servidor...
openssl req -new -key server/server.key -out server/server.csr -subj "/CN=localhost/C=PE/ST=Lima/L=Lima/O=CCE Peru/OU=Server" -sha256
echo [OK] CSR del servidor generado

echo [3.3] Generando archivo de configuración para extensiones de servidor...
(
echo subjectAltName = DNS:localhost,DNS:*.local,DNS:cceserver.local,IP:127.0.0.1
echo keyUsage = digitalSignature, keyEncipherment
echo extendedKeyUsage = serverAuth, clientAuth
) > server/server.ext

echo [3.4] Firmando certificado del servidor con CA Intermedia...
openssl x509 -req -days 365 -in server/server.csr -CA ca/ca-intermediate.crt -CAkey ca/ca-intermediate.key -CAcreateserial -out server/server.crt -extfile server/server.ext -sha256
echo [OK] Certificado del servidor generado y firmado

echo [3.5] Creando cadena completa del servidor...
type server\server.crt > server\server-chain.crt
type ca\ca-intermediate.crt >> server\server-chain.crt
type ca\ca-root.crt >> server\server-chain.crt
echo [OK] Cadena completa creada: server-chain.crt

echo [3.6] Verificando cadena del servidor...
openssl verify -CAfile ca/ca-root.crt -untrusted ca/ca-intermediate.crt server/server.crt
echo.

REM ============================================
REM 4. Generar Certificado del Cliente
REM ============================================
echo ==========================================
echo PASO 4: Generando Certificado del Cliente
echo ==========================================
echo.

echo [4.1] Generando llave privada del cliente...
openssl genrsa -out client/client.key 2048
echo [OK] Llave del cliente generada

echo [4.2] Generando CSR para el cliente...
openssl req -new -key client/client.key -out client/client.csr -subj "/CN=client/C=PE/ST=Lima/L=Lima/O=CCE Peru/OU=Client" -sha256
echo [OK] CSR del cliente generado

echo [4.3] Generando archivo de configuración para extensiones del cliente...
(
echo extendedKeyUsage = clientAuth
echo keyUsage = digitalSignature
) > client/client.ext

echo [4.4] Firmando certificado del cliente con CA Intermedia...
openssl x509 -req -days 365 -in client/client.csr -CA ca/ca-intermediate.crt -CAkey ca/ca-intermediate.key -CAcreateserial -out client/client.crt -extfile client/client.ext -sha256
echo [OK] Certificado del cliente generado y firmado

echo [4.5] Verificando certificado del cliente...
openssl verify -CAfile ca/ca-root.crt -untrusted ca/ca-intermediate.crt client/client.crt
echo.

REM ============================================
REM 5. Generar Keystore y Truststore para el Servidor
REM ============================================
echo ==========================================
echo PASO 5: Generando Keystore y Truststore para el Servidor
echo ==========================================
echo.

echo [5.1] Generando PKCS12 para el servidor (formato compatible con Java 8)...
openssl pkcs12 -export -in server/server.crt -inkey server/server.key -certfile ca/ca-intermediate.crt -out server/server.p12 -password pass:changeit -name server -keypbe PBE-SHA1-3DES -certpbe PBE-SHA1-3DES -macalg sha1
echo [OK] PKCS12 generado

echo [5.2] Importando PKCS12 a JKS del servidor...
"%KEYTOOL%" -importkeystore -srckeystore server/server.p12 -srcstoretype PKCS12 -srcstorepass changeit -destkeystore server-keystore.jks -deststorepass changeit -destkeypass changeit -alias server -destalias server -noprompt
echo [OK] Keystore JKS del servidor generado

echo [5.3] Creando Truststore del servidor...
"%KEYTOOL%" -importcert -alias ca-root -file ca/ca-root.crt -keystore server-truststore.jks -storepass changeit -noprompt
"%KEYTOOL%" -importcert -alias ca-intermediate -file ca/ca-intermediate.crt -keystore server-truststore.jks -storepass changeit -noprompt
echo [OK] Truststore JKS del servidor generado

REM ============================================
REM 6. Generar Keystore y Truststore para el Cliente
REM ============================================
echo ==========================================
echo PASO 6: Generando Keystore y Truststore para el Cliente
echo ==========================================
echo.

echo [6.1] Generando PKCS12 para el cliente...
openssl pkcs12 -export -in client/client.crt -inkey client/client.key -certfile ca/ca-intermediate.crt -out client/client.p12 -password pass:changeit -name client -keypbe PBE-SHA1-3DES -certpbe PBE-SHA1-3DES -macalg sha1
echo [OK] PKCS12 del cliente generado

echo [6.2] Importando PKCS12 a JKS del cliente...
"%KEYTOOL%" -importkeystore -srckeystore client/client.p12 -srcstoretype PKCS12 -srcstorepass changeit -destkeystore client-keystore.jks -deststorepass changeit -destkeypass changeit -alias client -destalias client -noprompt
echo [OK] Keystore JKS del cliente generado

echo [6.3] Creando Truststore del cliente...
"%KEYTOOL%" -importcert -alias ca-root -file ca/ca-root.crt -keystore client-truststore.jks -storepass changeit -noprompt
"%KEYTOOL%" -importcert -alias ca-intermediate -file ca/ca-intermediate.crt -keystore client-truststore.jks -storepass changeit -noprompt
echo [OK] Truststore JKS del cliente generado

REM ============================================
REM 7. Generar llaves PEM para firmas
REM ============================================
echo ==========================================
echo PASO 7: Generando llaves PEM para firmas
echo ==========================================
echo.

echo [7.1] Copiando llave privada del servidor para firmas...
copy server\server.key keys\private-key.pem >nul
echo [OK] Llave privada copiada a keys/private-key.pem

echo [7.2] Exportando llave pública del servidor...
openssl x509 -in server/server.crt -pubkey -noout > keys/public-key.pem
echo [OK] Llave pública copiada a keys/public-key.pem

echo [7.3] Copiando certificado del cliente para pruebas...
copy client\client.crt keys\client-cert.pem >nul
copy client\client.key keys\client-key.pem >nul
echo [OK] Certificado cliente copiado para pruebas

cd ..

echo.
echo =========================================
echo    CERTIFICADOS GENERADOS EXITOSAMENTE!
echo =========================================
echo.
echo Estructura de certificados:
echo.
echo   certs/ca/
echo     ├── ca-root.crt
echo     ├── ca-root.key
echo     ├── ca-intermediate.crt
echo     └── ca-intermediate.key
echo.
echo   certs/server/
echo     ├── server.crt
echo     ├── server.key
echo     ├── server-chain.crt
echo     └── server.p12
echo.
echo   certs/client/
echo     ├── client.crt
echo     ├── client.key
echo     └── client.p12
echo.
echo   certs/keys/
echo     ├── private-key.pem   (para firmas)
echo     ├── public-key.pem    (para firmas)
echo     ├── client-cert.pem   (para pruebas cliente)
echo     └── client-key.pem    (para pruebas cliente)
echo.
echo   certs/
echo     ├── server-keystore.jks     (Servidor)
echo     ├── server-truststore.jks   (Servidor)
echo     ├── client-keystore.jks     (Cliente)
echo     └── client-truststore.jks   (Cliente)
echo.
echo =========================================
echo    CONFIGURACIÓN PARA application.properties
echo =========================================
echo.
echo # Servidor
echo server.keystore.path=certs/server-keystore.jks
echo server.keystore.password=changeit
echo server.truststore.path=certs/server-truststore.jks
echo server.truststore.password=changeit
echo server.ssl.client-auth=need
echo.
echo # Cliente
echo client.keystore.path=certs/client-keystore.jks
echo client.keystore.password=changeit
echo client.truststore.path=certs/client-truststore.jks
echo client.truststore.password=changeit
echo.
echo # Firmas
echo signature.private-key.path=certs/keys/private-key.pem
echo signature.public-key.path=certs/keys/public-key.pem
echo.
echo =========================================
echo    PRUEBAS
echo =========================================
echo.
echo Probar servidor:
echo   run.cmd
echo.
echo Probar cliente:
echo   run-client.cmd
echo.

pause