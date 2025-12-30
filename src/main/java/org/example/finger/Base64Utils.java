package org.example.finger;
import java.util.Base64;

/**
 * Utility class for Base64 encoding and decoding.
 */
public class Base64Utils {
    /**
     * Encodes a byte array to a Base64 string.
     *
     * @param bytes the byte array to encode
     * @return the Base64-encoded string
     * @throws IllegalArgumentException if bytes is null
     */
    public static String encodeBase64String(byte[] bytes){
        if (bytes == null) {
            throw new IllegalArgumentException("Byte array cannot be null");
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static byte[] decodeBase64String(String base64String){
        if(base64String==null||base64String.isBlank()) return new byte[]{};
        return Base64.getDecoder().decode(base64String);
    }
}
