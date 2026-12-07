package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Membuka koneksi ke database MySQL "antreyuk".
 * Aplikasi admin dan pasien sama-sama memakai class ini (database yang sama).
 */
public class KoneksiDatabase {

    private KoneksiDatabase() {
        // Utility class; seluruh operasi koneksi bersifat static.
    }

    private static final String URL = System.getProperty(
            "antreyuk.db.url", "jdbc:mysql://localhost:3306/antreyuk");
    private static final String USER = System.getProperty("antreyuk.db.user", "root");
    private static final String PASSWORD = System.getProperty("antreyuk.db.password", "");

    /**
     * getKoneksi pada aplikasi AntreYuk.
     * @return hasil getKoneksi
     * @throws SQLException jika proses gagal
     */
    public static Connection getKoneksi() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database 'antreyuk'. "
                    + "Pastikan MySQL sudah berjalan dan database sudah diimpor.", e);
        }
    }
}
