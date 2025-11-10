package com.example.backend.config;

import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Date;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class JwtUtil {
    private final String SECRET_KEY = "mySuperSecretKeyForJWTGenerationInRealProjectUseEnvironmentVariable12345";
    private final long EXPIRATION_TIME = 1000L * 60 * 60 * 24 * 365;
    public String generateToken(String username) {
        try {
            // Header
            String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
            String encodedHeader = base64UrlEncode(header.getBytes(StandardCharsets.UTF_8));

            // Payload
            long currentTime = System.currentTimeMillis();
            String payload = String.format(
                    "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
                    username, currentTime, currentTime + EXPIRATION_TIME
            );
            String encodedPayload = base64UrlEncode(payload.getBytes(StandardCharsets.UTF_8));

            // Signature
            String data = encodedHeader + "." + encodedPayload;
            String signature = generateSignature(data);

            return data + "." + signature;

        } catch (Exception e) {
            throw new RuntimeException("Error generating token", e);
        }
    }

    public String extractUsername(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;

            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);

            // Simple JSON parsing to extract username
            int subIndex = payloadJson.indexOf("\"sub\":\"");
            if (subIndex == -1) return null;

            int start = subIndex + 7;
            int end = payloadJson.indexOf("\"", start);
            if (end == -1) return null;

            return payloadJson.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            // Verify signature
            String data = parts[0] + "." + parts[1];
            String signature = generateSignature(data);
            if (!signature.equals(parts[2])) {
                return false;
            }

            // Verify expiration
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            int expIndex = payloadJson.indexOf("\"exp\":");
            if (expIndex == -1) return false;

            int start = expIndex + 6;
            int end = payloadJson.indexOf(",", start);
            if (end == -1) end = payloadJson.indexOf("}", start);
            if (end == -1) return false;

            String expStr = payloadJson.substring(start, end).trim();
            long expTime = Long.parseLong(expStr);

            return expTime > System.currentTimeMillis();

        } catch (Exception e) {
            return false;
        }
    }

    private String generateSignature(String data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest((data + SECRET_KEY).getBytes(StandardCharsets.UTF_8));
        return base64UrlEncode(hash);
    }

    private String base64UrlEncode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }
}