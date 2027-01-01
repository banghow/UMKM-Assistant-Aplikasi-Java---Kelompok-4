package com.kelompok4.umkm.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola koneksi JDBC ke database MySQL umkm_assistant_pbo.
 * Konfigurasi dibaca dari db.properties agar mudah disesuaikan tanpa mengubah kode.
 */
public class KoneksiDatabase {

    private static String url;
    private static String user;
    private static String password;
    private static String driver;
    private static boolean initialized = false;

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        Properties props = new Properties();
        try (InputStream is = KoneksiDatabase.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca db.properties: " + e.getMessage(), e);
        }

        url = System.getProperty("umkm.db.url",
                props.getProperty("db.url", "jdbc:mysql://127.0.0.1:3306/umkm_assistant_pbo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"));
        user = System.getProperty("umkm.db.user", props.getProperty("db.user", "root"));
        password = System.getProperty("umkm.db.password", props.getProperty("db.password", ""));
        driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC MySQL tidak ditemukan: " + driver, e);
        }
        initialized = true;
    }

    /**
     * Mengubah konfigurasi koneksi secara dinamis (misal untuk pengujian).
     */
    public static synchronized void configure(String customUrl, String customUser, String customPassword) {
        init();
        url = customUrl;
        user = customUser;
        password = customPassword;
    }

    /**
     * Membuka koneksi baru ke database MySQL.
     */
    public static Connection getConnection() throws SQLException {
        init();
        return DriverManager.getConnection(url, user, password);
    }
}
