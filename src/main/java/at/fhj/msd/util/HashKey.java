package at.fhj.msd.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashKey {

    /**
     * Generates a SHA-256 hash of the given key by hashing it twice.
     * <p>
     * First, the input string is converted to bytes and hashed using SHA-256.
     * The resulting byte array is then hashed again with SHA-256 to produce
     * the final hash. This double hashing adds an extra layer of uniqueness.
     * <p>
     * The final hash bytes are converted into a hexadecimal string representation,
     * where each byte is represented by two hex digits (with leading zeros if
     * needed).
     * <p>
     * If the SHA-256 algorithm is not available, the method prints an error,
     * prints the stack trace, and returns {@code null}.
     *
     * @param key the input string to be hashed
     * @return a hexadecimal string representing the double SHA-256 hash of the key,
     *         or {@code null} if the hashing algorithm is not available
     */
    public static String hashOfKey(String key) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] messageDigest = md.digest(key.getBytes());
            byte[] hashBytes = md.digest(messageDigest);

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error in setting hash algorithm");
            e.printStackTrace();
            return null;
        }

    }
}
