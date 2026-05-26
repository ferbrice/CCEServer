package com.sanms.test.cceserver.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sanms.test.cceserver.config.ConfigLoader;
import com.sanms.test.cceserver.server.SignatureValidator;
import com.sanms.test.cceserver.utils.Base64UrlCodec;

import javax.net.ssl.*;
import java.io.*;
import java.net.URL;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

public class TestClient {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Cliente de Pruebas CCEServer");
        System.out.println("=========================================");

        try {
            ConfigLoader config = ConfigLoader.getInstance();

            int port = config.getServerPort();
            String endpoint = config.getServerEndpoint();
            String targetUrl = "https://localhost:" + port + endpoint;
            boolean signatureEnabled = config.isSignatureValidationEnabled();
            boolean mtlsEnabled = config.isMtlsEnabled();

            System.out.println("Servidor objetivo: " + targetUrl);
            System.out.println("Validación de firmas: " + (signatureEnabled ? "HABILITADA" : "DESHABILITADA"));
            System.out.println("mTLS habilitado: " + (mtlsEnabled ? "SÍ" : "NO"));
            System.out.println();

            // Crear validador de firmas (usa las llaves PEM)
            SignatureValidator signatureValidator = new SignatureValidator();

            // Configurar SSL para mTLS
            SSLContext sslContext = createSSLContext(config, mtlsEnabled);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);

            System.out.println("=========================================");
            System.out.println("   Ejecutando Pruebas");
            System.out.println("=========================================");

            testFlow(targetUrl, signatureValidator, signatureEnabled, "Echo Test", getEchoTestPayload());
            testFlow(targetUrl, signatureValidator, signatureEnabled, "Sign On", getSignOnPayload());
            testFlow(targetUrl, signatureValidator, signatureEnabled, "Consulta de Cuenta", getAccountQueryPayload());
            testFlow(targetUrl, signatureValidator, signatureEnabled, "Transferencia", getTransferPayload());

            System.out.println("\n=========================================");
            System.out.println("   Pruebas Completadas");
            System.out.println("=========================================");
        } catch (Exception e) {
            System.err.println("\n[ERROR] Fallo en la ejecución: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static SSLContext createSSLContext(ConfigLoader config, boolean mtlsEnabled) throws Exception {
        // 1. Crear TrustStore con la CA Root
        String caCertPath = config.getCaCertPath();
        File caCertFile = new File(caCertPath);
        
        if (!caCertFile.exists()) {
            System.err.println("CA Cert no encontrado: " + caCertPath);
            System.err.println("Ejecute generate-certs.cmd primero");
            return SSLContext.getDefault();
        }
        
        // Cargar el certificado CA
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate caCert;
        try (FileInputStream fis = new FileInputStream(caCertFile)) {
            caCert = (X509Certificate) cf.generateCertificate(fis);
        }
        
        // CORRECCIÓN CRÍTICA: Inicializar el TrustStore PKCS12 en memoria de forma segura para la JDK
        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        trustStore.load(null, new char[0]); // Se usa un array vacío en vez de null para evitar IOException
        trustStore.setCertificateEntry("ca-root", caCert);
        
        // Agregar CA Intermedia si existe
        String caIntermediatePath = "certs/ca/ca-intermediate.crt";
        File caIntermediateFile = new File(caIntermediatePath);
        if (caIntermediateFile.exists()) {
            try (FileInputStream fis = new FileInputStream(caIntermediateFile)) {
                X509Certificate caIntermediate = (X509Certificate) cf.generateCertificate(fis);
                trustStore.setCertificateEntry("ca-intermediate", caIntermediate);
                System.out.println("CA Intermedia agregada al truststore de pruebas");
            }
        }
        
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);
        
        // 2. Crear KeyStore con el certificado del cliente (si mTLS está habilitado)
        KeyManager[] keyManagers = null;
        
        if (mtlsEnabled) {
            String clientKeystorePath = config.getClientKeystorePath();
            File clientKeystoreFile = new File(clientKeystorePath);
            
            if (clientKeystoreFile.exists()) {
                System.out.println("Usando keystore del cliente: " + clientKeystorePath);
                
                // Cargar almacén del cliente en formato PKCS12 (.p12)
                KeyStore clientKeyStore = KeyStore.getInstance("PKCS12");
                try (FileInputStream fis = new FileInputStream(clientKeystoreFile)) {
                    clientKeyStore.load(fis, config.getClientKeystorePassword().toCharArray());
                }
                
                KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
                kmf.init(clientKeyStore, config.getClientKeystorePassword().toCharArray());
                keyManagers = kmf.getKeyManagers();
                
                System.out.println("KeyManager del cliente configurado para mTLS (PKCS12)");
            } else {
                System.err.println("Keystore del cliente no encontrado: " + clientKeystorePath);
                System.err.println("Ejecute generate-certs.cmd para generarlo");
            }
        } else {
            System.out.println("mTLS deshabilitado - no se envía certificado de cliente");
        }
        
        // 3. Crear SSLContext negociando dinámicamente la versión más alta (soportando TLSv1.2 y TLSv1.3)
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagers, tmf.getTrustManagers(), null);
        
        System.out.println("TrustStore creado exitosamente con CAs desde: " + caCertPath);
        
        return sslContext;
    }
    
    private static void testFlow(String targetUrl, SignatureValidator signatureValidator, boolean signatureEnabled,
            String name, String payloadJson) throws Exception {
        System.out.println("\n-----------------------------------------");
        System.out.println(" Probando Flujo: " + name);
        System.out.println("-----------------------------------------");

        // Codificar payload
        String encodedPayload = Base64UrlCodec.encodeToString(payloadJson);
        String protectedHeader = signatureValidator.getProtectedHeader();
        String signature;

        if (signatureEnabled) {
            // Generar firma real usando las llaves PEM
            signature = signatureValidator.generateSignature(encodedPayload, protectedHeader);
            System.out.println("Firma generada correctamente (longitud: " + signature.length() + " chars)");
        } else {
            // Usar firma dummy
            signature = "dummy_signature_for_testing";
            System.out.println("Usando firma dummy (validación deshabilitada)");
        }

        Map<String, String> requestEnvelope = new HashMap<>();
        requestEnvelope.put("payload", encodedPayload);
        requestEnvelope.put("protected", protectedHeader);
        requestEnvelope.put("signature", signature);

        String requestBody = gson.toJson(requestEnvelope);
        System.out.println("Enviando Request...");

        URL url = new URL(targetUrl);
        HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.getBytes("UTF-8"));
            os.flush();
        }

        int status = conn.getResponseCode();
        System.out.println("HTTP Status: " + status);

        InputStream is = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder responseBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                responseBuilder.append(line);
            }
        }

        String responseBody = responseBuilder.toString();
        System.out.println("Respuesta: " + responseBody);

        if (status == 200) {
            // Verificar firma de la respuesta
            try {
                @SuppressWarnings("unchecked")
                Map<String, String> responseEnvelope = gson.fromJson(responseBody, Map.class);
                String respPayload = responseEnvelope.get("payload");
                String respProtected = responseEnvelope.get("protected");
                String respSignature = responseEnvelope.get("signature");

                if (respPayload != null && signatureEnabled) {
                    boolean signatureValid = signatureValidator.verifySignature(respPayload, respProtected,
                            respSignature);
                    System.out.println("Firma de respuesta válida: " + (signatureValid ? "SÍ" : "NO"));

                    String decodedPayload = Base64UrlCodec.decodeToString(respPayload);
                    System.out.println("Payload decodificado: " + decodedPayload);
                }
            } catch (Exception e) {
                System.out.println("Error verificando firma de respuesta: " + e.getMessage());
            }
            System.out.println("[OK] Prueba exitosa");
        } else {
            System.err.println("[FAIL] Error HTTP: " + status);
        }
        conn.disconnect();
    }

    private static String getEchoTestPayload() {
        return "{\"ET1\":{\"participantCode\":\"0809\",\"creationDate\":\"20260524\",\"creationTime\":\"120000\",\"trace\":\"000001\"}}";
    }

    private static String getSignOnPayload() {
        return "{\"SignOn1\":{\"participantCode\":\"0809\",\"creationDate\":\"20260524\",\"creationTime\":\"120001\",\"trace\":\"000002\"}}";
    }

    private static String getAccountQueryPayload() {
        return "{\"AV1\":{\"debtorParticipantCode\":\"0809\",\"creditorParticipantCode\":\"0002\",\"creationDate\":\"20260524\",\"creationTime\":\"120002\",\"terminalId\":\"TERM01\",\"retrievalReferenteNumber\":\"123456789\",\"trace\":\"000003\",\"debtorName\":\"JAVIER MILEI GARCIA\",\"debtorId\":\"12345678\",\"debtorIdCode\":\"2\",\"debtorAddressLine\":\"desconocido@gmail.com\",\"debtorMobileNumber\":\"998877665\",\"transactionType\":\"320\",\"channel\":\"52\",\"creditorMobileNumber\":\"998877665\",\"creditorCCI\":\"00299999999999999999\",\"debtorTypeOfPerson\":\"N\",\"currency\":\"604\"}}";
    }

    private static String getTransferPayload() {
        return "{\"CT1\":{\"debtorParticipantCode\":\"0809\",\"creditorParticipantCode\":\"0002\",\"creationDate\":\"20260524\",\"creationTime\":\"120003\",\"messageTypeId\":\"0200\",\"terminalId\":\"QATERM\",\"retrievalReferenteNumber\":\"051008877005\",\"trace\":\"002003\",\"channel\":\"52\",\"amount\":100,\"currency\":\"604\",\"referenceTransactionId\":\"2026051701120908098152976080\",\"transactionType\":\"320\",\"feeAmount\":0,\"feeCode\":\"0102\",\"applicationCriteria\":\"O\",\"debtorTypeOfPerson\":\"N\",\"debtorName\":\"CARLOS ALONSO RAMOS CASTRO\",\"debtorIdCode\":\"2\",\"debtorId\":\"70074300\",\"debtorCCI\":\"80905323210000901224\",\"creditorName\":\"CARLOS ALONSO RAMOS CASTRO \",\"creditorMobileNumber\":\"974820303\",\"creditorCCI\":\"00299887766554433221\",\"sameCustomerFlag\":\"M\",\"purposeCode\":\"OTHR\"}}";
    }
}