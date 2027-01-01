package com.kelompok4.umkm.akun;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utilitas keamanan kata sandi menggunakan SHA-256 dan salt acak 32 karakter heksadesimal.
 */
public class PasswordHasher {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordHasher() {
    }

    /**
     * Menghasilkan salt acak sepanjang 32 karakter heksadesimal (16 byte).
     */
    public static String buatSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return toHex(bytes);
    }

    /**
     * Menghitung hash SHA-256 dari gabungan salt dan sandi asli (64 karakter heksadesimal).
     */
    public static String hash(String salt, String sandi) {
        if (salt == null || sandi == null) {
            throw new IllegalArgumentException("Salt dan kata sandi tidak boleh null.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String gabungan = salt + sandi;
            byte[] encoded = digest.digest(gabungan.getBytes(StandardCharsets.UTF_8));
            return toHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    /**
     * Membandingkan sandi masukan dengan hash tersimpan menggunakan perbandingan konstan-waktu.
     */
    public static boolean cocok(String salt, String sandi, String hashTersimpan) {
        if (salt == null || sandi == null || hashTersimpan == null) {
            return false;
        }
        String hasil = hash(salt, sandi);
        return MessageDigest.isEqual(
                hasil.getBytes(StandardCharsets.UTF_8),
                hashTersimpan.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String toHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int val = bytes[i] & 0xFF;
            out[i * 2] = HEX[val >>> 4];
            out[i * 2 + 1] = HEX[val & 0x0F];
        }
        return new String(out);
    }
}
