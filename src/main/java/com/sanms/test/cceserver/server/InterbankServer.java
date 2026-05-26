package com.sanms.test.cceserver.server;

import com.sanms.test.cceserver.config.ConfigLoader;
import com.sanms.test.cceserver.utils.Base64UrlCodec;
import com.sun.net.httpserver.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.security.KeyStore;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class InterbankServer {
    private static final Logger eventLogger = LoggerFactory.getLogger("EVENT_LOGGER");
    private static final Logger messageLogger = LoggerFactory.getLogger("MESSAGE_LOGGER");
    private final ConfigLoader config;
    private final MessageProcessor processor;
    private final SignatureValidator signatureValidator;
    private HttpsServer server;

    public InterbankServer() {
        this.config = ConfigLoader.getInstance();
        this.processor = new MessageProcessor();
        this.signatureValidator = new SignatureValidator();

        if (config.isDevelopmentMode()) {
            eventLogger.info("MODO DESARROLLO ACTIVADO");
            eventLogger.info("Directorio Base: {}", config.getBasePath());
            eventLogger.info("Directorio Config: {}", config.getConfigPath());
        }
    }

    public void start() throws Exception {
        checkDirectoryStructure();
        
        // Crear SSLContext
        SSLContext sslContext = createSSLContext();
        
        // Crear HttpsServer con el SSLContext
        server = HttpsServer.create(new InetSocketAddress(config.getServerPort()), 0);
            server.setHttpsConfigurator(new HttpsConfigurator(sslContext) {
                @Override
                public void configure(HttpsParameters params) {
                    try {
                        SSLContext context = getSSLContext();
                        
                        // 1. Obtener los parámetros por defecto limpios del contexto SSL
                        SSLParameters sslParams = context.getDefaultSSLParameters();
                        
                        // 2. Leer la configuración de mTLS desde tu application.properties
                        String clientAuth = config.getProperty("server.ssl.client-auth", "none");
                        
                        switch (clientAuth.toLowerCase()) {
                            case "need":
                                sslParams.setNeedClientAuth(true);
                                sslParams.setWantClientAuth(false);
                                eventLogger.info("mTLS activo: Autenticación de cliente REQUERIDA (need).");
                                break;
                            case "want":
                                sslParams.setNeedClientAuth(false);
                                sslParams.setWantClientAuth(true);
                                eventLogger.info("mTLS activo: Autenticación de cliente OPCIONAL (want).");
                                break;
                            case "none":
                            default:
                                sslParams.setNeedClientAuth(false);
                                sslParams.setWantClientAuth(false);
                                eventLogger.info("mTLS activo: Autenticación de cliente DESHABILITADA (none).");
                                break;
                        }
                        
                        // 3. Forzar protocolos TLS seguros para ambiente financiero
                        sslParams.setProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
                        
                        // 4. FIJAR los parámetros modificados de vuelta en los HttpsParameters (CRUCIAL)
                        params.setSSLParameters(sslParams);
                        
                    } catch (Exception e) {
                        eventLogger.error("Error al configurar parámetros mTLS en el handshake", e);
                    }
                }
            }
        );
        
        // Usar endpoint configurable
        String endpoint = config.getServerEndpoint();
        server.createContext(endpoint, new InterbankHandler());
        
        server.setExecutor(null);
        server.start();
        
        eventLogger.info("========================================");
        eventLogger.info("CCEServer Iniciado Correctamente");
        eventLogger.info("========================================");
        eventLogger.info("Puerto: {}", config.getServerPort());
        eventLogger.info("Endpoint: {}", endpoint);
        eventLogger.info("URL completa: https://localhost:{}{}", config.getServerPort(), endpoint);
        eventLogger.info("Validación de Firmas: {}", config.isSignatureValidationEnabled() ? "Habilitada" : "Deshabilitada");
        eventLogger.info("Directorio Base: {}", config.getBasePath());
        eventLogger.info("Directorio Config: {}", config.getConfigPath());
        eventLogger.info("Keystore: {}", config.getKeystorePath());
        eventLogger.info("Truststore: {}", config.getTruststorePath());
        eventLogger.info("Log Eventos: {}", config.getLogEventPath());
        eventLogger.info("Log Mensajes: {}", config.getLogMessagePath());
        eventLogger.info("========================================");
    }

    private void checkDirectoryStructure() {
        try {
            String basePath = config.getBasePath();
            eventLogger.info("Verificando estructura de directorios en: {}", basePath);

            File configDir = new File(config.getConfigPath());
            if (!configDir.exists() && config.isDevelopmentMode()) {
                configDir.mkdirs();
                eventLogger.info("Directorio config creado: {}", configDir.getAbsolutePath());
            }

            File certsDir = new File(basePath + File.separator + "certs");
            if (!certsDir.exists() && config.isDevelopmentMode()) {
                certsDir.mkdirs();
                eventLogger.info("Directorio certs creado: {}", certsDir.getAbsolutePath());
            }

            File logsDir = new File(basePath + File.separator + "logs");
            if (!logsDir.exists()) {
                logsDir.mkdirs();
                eventLogger.info("Directorio logs creado: {}", logsDir.getAbsolutePath());
            }

        } catch (Exception e) {
            eventLogger.error("Error verificando estructura de directorios", e);
        }
    }

    private SSLContext createSSLContext() throws Exception {
        // Cargar Keystore (certificado del servidor)
        KeyStore keyStore = loadKeyStore(config.getKeystorePath(), config.getKeystorePassword());
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, config.getKeystorePassword().toCharArray());

        // Cargar Truststore (para validar clientes - solo usado si mTLS está
        // habilitado)
        KeyStore trustStore = loadKeyStore(config.getTruststorePath(), config.getTruststorePassword());
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        // Crear SSLContext con TLS 1.2
        SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
        sslContext.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);

        // Log información de certificados
        logCertificateInfo(keyStore, trustStore);

        return sslContext;
    }

    private KeyStore loadKeyStore(String path, String password) throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(path)) {
            ks.load(fis, password.toCharArray());
            eventLogger.info("KeyStore cargado desde: {}", path);
        } catch (FileNotFoundException e) {
            eventLogger.error("KeyStore no encontrado: {}", path);
            if (config.isDevelopmentMode()) {
                eventLogger.info("Ejecute generate-certs.cmd para generar certificados");
            }
            throw e;
        }
        return ks;
    }

    private void logCertificateInfo(KeyStore keyStore, KeyStore trustStore) throws Exception {
        // Información del certificado del servidor
        java.security.cert.Certificate serverCert = keyStore.getCertificate("server");
        if (serverCert instanceof java.security.cert.X509Certificate) {
            java.security.cert.X509Certificate x509 = (java.security.cert.X509Certificate) serverCert;
            eventLogger.info("=== Certificado del Servidor ===");
            eventLogger.info("  Subject: {}", x509.getSubjectDN().getName());
            eventLogger.info("  Issuer: {}", x509.getIssuerDN().getName());
            eventLogger.info("  Validez: {} hasta {}", x509.getNotBefore(), x509.getNotAfter());
        }

        // Información de CA Root en truststore
        java.security.cert.Certificate caCert = trustStore.getCertificate("ca-root");
        if (caCert instanceof java.security.cert.X509Certificate) {
            java.security.cert.X509Certificate x509 = (java.security.cert.X509Certificate) caCert;
            eventLogger.info("=== CA Root (Truststore) ===");
            eventLogger.info("  Subject: {}", x509.getSubjectDN().getName());
        }
    }

    private class InterbankHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestId = generateRequestId();

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed");
                return;
            }

            // Log información de la conexión (sin requerir autenticación forzosa)
            if (exchange instanceof HttpsExchange) {
                HttpsExchange httpsExchange = (HttpsExchange) exchange;
                SSLSession sslSession = httpsExchange.getSSLSession();
                eventLogger.debug("Conexión SSL - Protocolo: {}, Cifrado: {}",
                        sslSession.getProtocol(), sslSession.getCipherSuite());
            }

            try {
                StringBuilder requestBodyBuilder = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        requestBodyBuilder.append(line);
                    }
                }
                String requestBody = requestBodyBuilder.toString();

                messageLogger.info("MENSAJE ENTRANTE [{}]: {}", requestId, requestBody);

                com.google.gson.Gson gson = new com.google.gson.Gson();
                Map<String, String> envelope = gson.fromJson(requestBody, Map.class);

                String payload = envelope.get("payload");
                String protectedHeader = envelope.get("protected");
                String signature = envelope.get("signature");

                // Validación de firma (configurable)
                if (config.isSignatureValidationEnabled()) {
                    boolean isValid = signatureValidator.verifySignature(payload, protectedHeader, signature);

                    if (!isValid) {
                        eventLogger.error("Validacion de firma fallida para request {}", requestId);
                        sendErrorResponse(exchange, "99", "Firma invalida");
                        return;
                    }
                    eventLogger.info("Firma validada exitosamente para request {}", requestId);
                } else {
                    eventLogger.debug("Validacion de firmas deshabilitada para request {}", requestId);
                }

                String decodedPayload = Base64UrlCodec.decodeToString(payload);
                eventLogger.debug("Payload decodificado: {}", decodedPayload);

                String responsePayload = processor.processRequest(decodedPayload);

                String encodedResponsePayload = Base64UrlCodec.encodeToString(responsePayload);
                String responseProtected = signatureValidator.getProtectedHeader();
                String responseSignature = signatureValidator.generateSignature(encodedResponsePayload,
                        responseProtected);

                Map<String, String> responseEnvelope = new HashMap<>();
                responseEnvelope.put("payload", encodedResponsePayload);
                responseEnvelope.put("protected", responseProtected);
                responseEnvelope.put("signature", responseSignature);

                String responseJson = gson.toJson(responseEnvelope);
                messageLogger.info("MENSAJE SALIENTE [{}]: {}", requestId, responseJson);

                sendResponse(exchange, 200, responseJson);
            } catch (Exception e) {
                eventLogger.error("Error procesando request", e);
                sendErrorResponse(exchange, "98", "Error interno: " + e.getMessage());
            }
        }

        private void sendErrorResponse(HttpExchange exchange, String code, String message) throws IOException {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("errorCode", code);
            errorResponse.put("errorMessage", message);
            String json = new com.google.gson.Gson().toJson(errorResponse);
            sendResponse(exchange, 500, json);
        }

        private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, response.getBytes().length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }

        private String generateRequestId() {
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            eventLogger.info("CCEServer detenido");
        }
    }

    public static void main(String[] args) {
        InterbankServer server = new InterbankServer();

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (Exception e) {
            System.err.println("Fallo al iniciar el servidor: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}