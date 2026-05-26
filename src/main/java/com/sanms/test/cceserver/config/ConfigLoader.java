package com.sanms.test.cceserver.config;

import com.sanms.test.cceserver.server.InterbankServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Properties;

public class ConfigLoader {
    private static final Logger eventLogger = LoggerFactory.getLogger("EVENT_LOGGER");
    private static ConfigLoader instance;
    private Properties properties;
    private String configPath;
    private String basePath;
    private boolean isDevelopmentMode;
    
    private ConfigLoader() {
        properties = new Properties();
        this.basePath = getBasePathFromSystem();
        this.configPath = getConfigPathFromBase();
        this.isDevelopmentMode = isDevelopmentEnvironment();
        loadConfiguration();
    }
    
    private String getBasePathFromSystem() {
        try {
            String jarPath = InterbankServer.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()
                    .getPath();
            File jarFile = new File(jarPath);
            if (jarFile.isFile()) {
                return jarFile.getParent();
            } else {
                return new File(".").getCanonicalPath();
            }
        } catch (Exception e) {
            return System.getProperty("user.dir");
        }
    }
    
    private String getConfigPathFromBase() {
        File externalConfig = new File(basePath + File.separator + "config");
        File sourceConfig = new File(basePath + File.separator + "src/main/resources");
        
        if (externalConfig.exists() && new File(externalConfig, "application.properties").exists()) {
            return externalConfig.getAbsolutePath();
        } else if (sourceConfig.exists() && new File(sourceConfig, "application.properties").exists()) {
            return sourceConfig.getAbsolutePath();
        } else {
            return externalConfig.getAbsolutePath();
        }
    }
    
    private boolean isDevelopmentEnvironment() {
        String basePathLower = basePath.toLowerCase();
        return basePathLower.contains("target") || 
               basePathLower.contains("classes") ||
               new File(basePath + File.separator + ".vscode").exists() ||
               new File(basePath + File.separator + "pom.xml").exists();
    }
    
    private void loadConfiguration() {
        File configFile = new File(configPath + File.separator + "application.properties");
        
        if (!configFile.exists()) {
            if (isDevelopmentMode) {
                eventLogger.warn("Archivo de configuración no encontrado en: {}", configFile.getAbsolutePath());
                eventLogger.info("Buscando en classpath para desarrollo...");
                
                try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
                    if (input != null) {
                        properties.load(input);
                        eventLogger.info("Configuración cargada desde classpath");
                        return;
                    }
                } catch (IOException e) {
                    eventLogger.error("Error cargando configuración desde classpath", e);
                }
            }
            
            eventLogger.error("Archivo de configuración no encontrado: {}", configFile.getAbsolutePath());
            throw new RuntimeException("Configuration file not found: " + configFile.getAbsolutePath());
        }
        
        try (FileInputStream input = new FileInputStream(configFile)) {
            properties.load(input);
            eventLogger.info("Configuración cargada desde: {}", configFile.getAbsolutePath());
            if (isDevelopmentMode) {
                eventLogger.info("MODO DESARROLLO DETECTADO - Usando configuración editable");
            }
        } catch (IOException e) {
            throw new RuntimeException("Error cargando configuración", e);
        }
    }
    
    public static ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }
    
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    public String getConfigPath() {
        return configPath;
    }
    
    public String getBasePath() {
        return basePath;
    }
    
    public boolean isDevelopmentMode() {
        return isDevelopmentMode;
    }
    
    // ============================================
    // Configuración del Servidor
    // ============================================
    
    public int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "8443"));
    }
    
    public String getServerEndpoint() {
        String endpoint = properties.getProperty("server.endpoint", "/api/interbank");
        if (!endpoint.startsWith("/")) {
            endpoint = "/" + endpoint;
        }
        return endpoint;
    }
    
    // ============================================
    // Configuración SSL/TLS para el Servidor
    // ============================================
    
    public String getKeystorePath() {
        String relativePath = properties.getProperty("server.keystore.path", "certs/server-keystore.jks");
        File keystoreFile = new File(basePath + File.separator + relativePath);
        
        if (!keystoreFile.exists() && isDevelopmentMode) {
            File devKeystore = new File(basePath + File.separator + "src/main/resources/" + relativePath);
            if (devKeystore.exists()) {
                return devKeystore.getAbsolutePath();
            }
        }
        
        return keystoreFile.getAbsolutePath();
    }
    
    public String getKeystorePassword() {
        return properties.getProperty("server.keystore.password", "changeit");
    }
    
    public String getTruststorePath() {
        String relativePath = properties.getProperty("server.truststore.path", "certs/server-truststore.jks");
        File truststoreFile = new File(basePath + File.separator + relativePath);
        
        if (!truststoreFile.exists() && isDevelopmentMode) {
            File devTruststore = new File(basePath + File.separator + "src/main/resources/" + relativePath);
            if (devTruststore.exists()) {
                return devTruststore.getAbsolutePath();
            }
        }
        
        return truststoreFile.getAbsolutePath();
    }
    
    public String getTruststorePassword() {
        return properties.getProperty("server.truststore.password", "changeit");
    }
    
    public boolean isClientAuthRequired() {
        return Boolean.parseBoolean(properties.getProperty("server.ssl.client-auth", "need"));
    }
    
    public String getSSLProtocol() {
        return properties.getProperty("server.ssl.protocol", "TLSv1.2");
    }
    
    // ============================================
    // Configuración de Firmas
    // ============================================
    
    public boolean isSignatureValidationEnabled() {
        return Boolean.parseBoolean(properties.getProperty("signature.validation.enabled", "true"));
    }
    
    public String getPrivateKeyPath() {
        String relativePath = properties.getProperty("signature.private-key.path", "certs/keys/private-key.pem");
        File privateKeyFile = new File(basePath + File.separator + relativePath);
        
        if (!privateKeyFile.exists() && isDevelopmentMode) {
            File devPrivateKey = new File(basePath + File.separator + "src/main/resources/" + relativePath);
            if (devPrivateKey.exists()) {
                return devPrivateKey.getAbsolutePath();
            }
        }
        
        return privateKeyFile.getAbsolutePath();
    }
    
    public String getPublicKeyPath() {
        String relativePath = properties.getProperty("signature.public-key.path", "certs/keys/public-key.pem");
        File publicKeyFile = new File(basePath + File.separator + relativePath);
        
        if (!publicKeyFile.exists() && isDevelopmentMode) {
            File devPublicKey = new File(basePath + File.separator + "src/main/resources/" + relativePath);
            if (devPublicKey.exists()) {
                return devPublicKey.getAbsolutePath();
            }
        }
        
        return publicKeyFile.getAbsolutePath();
    }
    
    public String getSignatureKeyAlias() {
        return properties.getProperty("signature.key.alias", "server");
    }
    
    public String getSignatureClientAlias() {
        return properties.getProperty("signature.client.alias", "server");
    }
    
    public String getSignatureKeyPassword() {
        return properties.getProperty("signature.key.password", getKeystorePassword());
    }
    
    // ============================================
    // Datos por Defecto para Respuestas
    // ============================================
    
    public String getParticipantCode() {
        return properties.getProperty("participant.code", "0809");
    }
    
    public String getCreditorCCI() {
        return properties.getProperty("response.creditor.cci", "00299887766554433221");
    }
    
    public String getCreditorName() {
        return properties.getProperty("response.creditor.name", "JAVIER MILEI GARCIA");
    }
    
    // ============================================
    // Configuración de Logs
    // ============================================
    
    public String getLogEventPath() {
        String path = properties.getProperty("log.event.path", "logs/events.log");
        if (isDevelopmentMode) {
            return basePath + File.separator + path;
        }
        return path;
    }
    
    public String getLogMessagePath() {
        String path = properties.getProperty("log.message.path", "logs/messages.log");
        if (isDevelopmentMode) {
            return basePath + File.separator + path;
        }
        return path;
    }
    
    // ============================================
    // Configuración del Cliente (para mTLS)
    // ============================================
    
    public boolean isMtlsEnabled() {
        return Boolean.parseBoolean(properties.getProperty("mtls.enabled", "true"));
    }
    
    public String getClientKeystorePath() {
        String relativePath = properties.getProperty("client.keystore.path", "certs/client-keystore.jks");
        File keystoreFile = new File(basePath + File.separator + relativePath);
        return keystoreFile.getAbsolutePath();
    }
    
    public String getClientKeystorePassword() {
        return properties.getProperty("client.keystore.password", "changeit");
    }
    
    public String getClientTruststorePath() {
        String relativePath = properties.getProperty("client.truststore.path", "certs/client-truststore.jks");
        File truststoreFile = new File(basePath + File.separator + relativePath);
        return truststoreFile.getAbsolutePath();
    }
    
    public String getClientTruststorePassword() {
        return properties.getProperty("client.truststore.password", "changeit");
    }
    
    public String getClientCertPath() {
        String relativePath = properties.getProperty("client.cert.path", "certs/client/client.crt");
        File certFile = new File(basePath + File.separator + relativePath);
        return certFile.getAbsolutePath();
    }
    
    public String getClientKeyPath() {
        String relativePath = properties.getProperty("client.key.path", "certs/client/client.key");
        File keyFile = new File(basePath + File.separator + relativePath);
        return keyFile.getAbsolutePath();
    }
    
    public String getCaCertPath() {
        String relativePath = properties.getProperty("ca.cert.path", "certs/ca/ca-root.crt");
        File caFile = new File(basePath + File.separator + relativePath);
        return caFile.getAbsolutePath();
    }
    
    // ============================================
    // Método para recargar configuración
    // ============================================
    
    public void reloadConfiguration() {
        properties.clear();
        loadConfiguration();
        eventLogger.info("Configuración recargada");
    }
}
