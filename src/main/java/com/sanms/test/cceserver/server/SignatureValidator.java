package com.sanms.test.cceserver.server;

import com.sanms.test.cceserver.config.ConfigLoader;
import com.sanms.test.cceserver.utils.Base64UrlCodec;
import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class SignatureValidator {
    private static final Logger eventLogger = LoggerFactory.getLogger("EVENT_LOGGER");
    private PrivateKey privateKey;
    private PublicKey publicKey;
    private boolean validationEnabled;
    
    public SignatureValidator() {
        this.validationEnabled = ConfigLoader.getInstance().isSignatureValidationEnabled();
        if (validationEnabled) {
            loadKeys();
        }
    }
    
    private void loadKeys() {
        try {
            ConfigLoader config = ConfigLoader.getInstance();
            
            // 1. Intentar cargar llave privada
            String privateKeyPath = config.getPrivateKeyPath();
            File privateKeyFile = new File(privateKeyPath);
            if (privateKeyFile.exists()) {
                this.privateKey = loadPrivateKey(privateKeyPath);
                eventLogger.info("Llave privada cargada desde PEM: {}", privateKeyPath);
            } else {
                eventLogger.info("Archivo PEM de llave privada no encontrado en: {}. Intentando cargar desde Keystore...", privateKeyPath);
                try {
                    this.privateKey = loadPrivateKeyFromKeystore();
                    eventLogger.info("Llave privada cargada exitosamente desde Keystore: {}", config.getKeystorePath());
                } catch (Exception ke) {
                    eventLogger.warn("No se pudo cargar la llave privada desde Keystore: {}", ke.getMessage());
                }
            }
            
            // 2. Intentar cargar llave pública
            String publicKeyPath = config.getPublicKeyPath();
            File publicKeyFile = new File(publicKeyPath);
            if (publicKeyFile.exists()) {
                this.publicKey = loadPublicKey(publicKeyPath);
                eventLogger.info("Llave publica cargada desde PEM: {}", publicKeyPath);
            } else {
                eventLogger.info("Archivo PEM de llave publica no encontrado en: {}. Intentando cargar desde Truststore...", publicKeyPath);
                try {
                    this.publicKey = loadPublicKeyFromTruststore();
                    eventLogger.info("Llave publica cargada exitosamente desde Truststore: {}", config.getTruststorePath());
                } catch (Exception te) {
                    eventLogger.warn("No se pudo cargar la llave publica desde Truststore: {}", te.getMessage());
                }
            }
            
            if (validationEnabled && (this.privateKey == null || this.publicKey == null)) {
                throw new RuntimeException("Validación de firmas habilitada pero faltan llaves (Private: " 
                    + (this.privateKey != null ? "OK" : "FALTA") + ", Public: " 
                    + (this.publicKey != null ? "OK" : "FALTA") + ")");
            }
        } catch (Exception e) {
            eventLogger.error("Error cargando llaves para validacion de firmas", e);
            if (validationEnabled) {
                throw new RuntimeException("Error cargando llaves", e);
            }
        }
    }
    
    private KeyStore loadKeyStore(String path, String password) throws Exception {
        KeyStore ks;
        if (path.endsWith(".p12") || path.endsWith(".pfx")) {
            ks = KeyStore.getInstance("PKCS12");
        } else {
            try {
                ks = KeyStore.getInstance("JKS");
            } catch (Exception e) {
                ks = KeyStore.getInstance("PKCS12");
            }
        }
        try (FileInputStream fis = new FileInputStream(path)) {
            ks.load(fis, password.toCharArray());
        }
        return ks;
    }

    private PrivateKey loadPrivateKeyFromKeystore() throws Exception {
        ConfigLoader config = ConfigLoader.getInstance();
        String keystorePath = config.getKeystorePath();
        String keystorePassword = config.getKeystorePassword();
        String keyAlias = config.getProperty("signature.key.alias", "server");
        String keyPassword = config.getProperty("signature.key.password", keystorePassword);
        
        KeyStore ks = loadKeyStore(keystorePath, keystorePassword);
        PrivateKey key = (PrivateKey) ks.getKey(keyAlias, keyPassword.toCharArray());
        if (key == null) {
            throw new RuntimeException("No se encontró la llave privada para el alias de firma: " + keyAlias);
        }
        return key;
    }
    
    private PublicKey loadPublicKeyFromTruststore() throws Exception {
        ConfigLoader config = ConfigLoader.getInstance();
        String truststorePath = config.getTruststorePath();
        String truststorePassword = config.getTruststorePassword();
        String clientAlias = config.getProperty("signature.client.alias", "server");
        
        KeyStore ts = loadKeyStore(truststorePath, truststorePassword);
        java.security.cert.Certificate cert = ts.getCertificate(clientAlias);
        if (cert == null) {
            throw new RuntimeException("No se encontró el certificado para el alias de verificación: " + clientAlias);
        }
        return cert.getPublicKey();
    }
    
    private PrivateKey loadPrivateKey(String path) throws Exception {
        try (FileInputStream inputStream = new FileInputStream(path);
             PemReader pemReader = new PemReader(new InputStreamReader(inputStream))) {
            PemObject pemObject = pemReader.readPemObject();
            byte[] content = pemObject.getContent();
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(content);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePrivate(spec);
        }
    }
    
    private PublicKey loadPublicKey(String path) throws Exception {
        try (FileInputStream inputStream = new FileInputStream(path);
             PemReader pemReader = new PemReader(new InputStreamReader(inputStream))) {
            PemObject pemObject = pemReader.readPemObject();
            byte[] content = pemObject.getContent();
            X509EncodedKeySpec spec = new X509EncodedKeySpec(content);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePublic(spec);
        }
    }
    
    public boolean verifySignature(String payload, String protectedHeader, String signature) {
        if (!validationEnabled) {
            eventLogger.warn("Validacion de firmas deshabilitada");
            return true;
        }
        
        if (publicKey == null) {
            eventLogger.error("Llave publica no disponible para verificar firma");
            return false;
        }
        
        try {
            String dataToVerify = protectedHeader + "." + payload;
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(publicKey);
            sig.update(dataToVerify.getBytes(StandardCharsets.UTF_8));
            return sig.verify(Base64UrlCodec.decode(signature));
        } catch (Exception e) {
            eventLogger.error("Verificacion de firma fallida", e);
            return false;
        }
    }
    
    public String generateSignature(String payload, String protectedHeader) {
        try {
            if (privateKey == null) {
                eventLogger.error("Llave privada no disponible para generar firma");
                return "dummy_signature_for_testing";
            }
            
            String dataToSign = protectedHeader + "." + payload;
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initSign(privateKey);
            sig.update(dataToSign.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = sig.sign();
            return Base64UrlCodec.encode(signatureBytes);
        } catch (Exception e) {
            eventLogger.error("Generacion de firma fallida", e);
            throw new RuntimeException("Error generando firma", e);
        }
    }
    
    public String getProtectedHeader() {
        return "eyJhbGciOiJSUzI1NiIsIng1dCI6IlVXWTBRSW9NcTEyUXhjbFcxcjJYSi1Idy1SRSJ9";
    }
}