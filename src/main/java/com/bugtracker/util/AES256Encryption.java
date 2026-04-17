package com.bugtracker.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class AES256Encryption {
    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;
    
    // Fixed key for consistent encryption/decryption
    // NOTE: In production, use a secure key management system
    private static final String FIXED_KEY = "MySecure256BitKeyForBugTrackerSystem12345"; // 44 chars, truncated to 32 bytes

    public static String encrypt(String plainText) throws Exception {
        SecretKey secretKey = generateKeyFromString(FIXED_KEY);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedData = cipher.doFinal(plainText.getBytes());
        return Base64.getEncoder().encodeToString(encryptedData);
    }

    public static String decrypt(String encryptedText) throws Exception {
        SecretKey secretKey = generateKeyFromString(FIXED_KEY);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedData = Base64.getDecoder().decode(encryptedText);
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData);
    }

    private static SecretKey generateKeyFromString(String keyString) {
        // Take only first 32 bytes for AES-256
        byte[] decodedKey = new byte[32];
        byte[] keyBytes = keyString.getBytes();
        System.arraycopy(keyBytes, 0, decodedKey, 0, Math.min(keyBytes.length, 32));
        
        // If key is shorter than 32 bytes, pad with zeros
        if (keyBytes.length < 32) {
            for (int i = keyBytes.length; i < 32; i++) {
                decodedKey[i] = 0;
            }
        }
        
        return new SecretKeySpec(decodedKey, 0, 32, ALGORITHM);
    }

    public static void main(String[] args) throws Exception {
        // Test encryption/decryption
        String password = "testPassword123";
        String encrypted = encrypt(password);
        String decrypted = decrypt(encrypted);
        
        System.out.println("Original: " + password);
        System.out.println("Encrypted: " + encrypted);
        System.out.println("Decrypted: " + decrypted);
    }
}
