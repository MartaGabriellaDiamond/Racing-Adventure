package com.racingadventure.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Penyedia koneksi MySQL. Konfigurasi dapat diatur melalui environment variable. */
// Atribusi AI: dibantu AI untuk menyusun struktur kelas dan validasi sesuai kebutuhan proyek PBO II.
public final class DatabaseConnection {
    private DatabaseConnection() { }
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("RACING_DB_URL", "jdbc:mysql://localhost:3306/racing_adventure?serverTimezone=Asia/Jakarta");
        String user = System.getenv().getOrDefault("RACING_DB_USER", "root");
        String password = System.getenv().getOrDefault("RACING_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }
}
