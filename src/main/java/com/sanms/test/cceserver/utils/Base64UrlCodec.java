package com.sanms.test.cceserver.utils;

import java.util.Base64;

public class Base64UrlCodec {
    
    public static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    
    public static byte[] decode(String str) {
        return Base64.getUrlDecoder().decode(str);
    }
    
    public static String encodeToString(String text) {
        return encode(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    
    public static String decodeToString(String encoded) {
        return new String(decode(encoded), java.nio.charset.StandardCharsets.UTF_8);
    }
}