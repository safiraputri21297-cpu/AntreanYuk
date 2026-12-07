package service;

import database.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.Admin;
import model.Pasien;
import model.Pengguna;

/**
 * Mengelola proses autentikasi: login dan registrasi pasien.
 */
public class AuthService {

    /**
     * Membuat layanan autentikasi dan registrasi.
     */
    public AuthService() {
        // Service tidak menyimpan state antar pemanggilan.
    }

    private static final int MIN_USERNAME_LENGTH = 4;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String POLA_TELEPON = "[0-9]{10,15}";

    /**
     * Memverifikasi kredensial dan mengembalikan objek sesuai role akun.
     *
     * @param username username akun
     * @param password password akun
     * @param role role aplikasi yang sedang dibuka
     * @return objek Admin atau Pasien yang berhasil masuk
     * @throws Exception jika kredensial salah atau database gagal diakses
     */
    public Pengguna login(String username, String password, String role) throws Exception {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        }
        if (!Pengguna.ROLE_ADMIN.equals(role) && !Pengguna.ROLE_PASIEN.equals(role)) {
            throw new IllegalArgumentException("Role aplikasi tidak valid.");
        }

        String sql = "SELECT * FROM pengguna WHERE username = ?";
        try (Connection koneksi = KoneksiDatabase.getKoneksi();
                PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new Exception("Username atau password salah.");
                }

                // Membuat object sesuai role yang tersimpan di database
                Pengguna pengguna;
                if (Pengguna.ROLE_ADMIN.equals(rs.getString("role"))) {
                    pengguna = new Admin(rs.getInt("id_pengguna"), rs.getString("nama"),
                            rs.getString("username"), rs.getString("password"));
                } else {
                    pengguna = new Pasien(rs.getInt("id_pengguna"), rs.getString("nama"),
                            rs.getString("username"), rs.getString("password"), rs.getString("no_telepon"));
                }

                if (!pengguna.cocokkanPassword(password)) {
                    throw new Exception("Username atau password salah.");
                }
                if (!pengguna.getRole().equals(role)) {
                    String namaAplikasi = Pengguna.ROLE_ADMIN.equals(role) ? "Admin" : "Pasien";
                    throw new Exception("Akun ini tidak dapat digunakan di aplikasi " + namaAplikasi + ".");
                }
                return pengguna;
            }
        }
    }

    /**
     * Mendaftarkan akun pasien baru setelah memvalidasi seluruh data.
     *
     * @param pasien data pasien yang akan disimpan
     * @param konfirmasiPassword password yang diketik ulang
     * @throws Exception jika validasi gagal, username sudah dipakai, atau database gagal diakses
     */
    public void registrasi(Pasien pasien, String konfirmasiPassword) throws Exception {
        if (pasien == null) {
            throw new IllegalArgumentException("Data pasien wajib tersedia.");
        }
        if (isBlank(pasien.getNama()) || isBlank(pasien.getUsername())
                || isBlank(pasien.getNoTelepon()) || isBlank(pasien.getPassword())) {
            throw new IllegalArgumentException("Semua data wajib diisi.");
        }
        String username = pasien.getUsername().trim();
        if (username.length() < MIN_USERNAME_LENGTH || username.contains(" ")) {
            throw new IllegalArgumentException("Username minimal 4 karakter dan tidak boleh mengandung spasi.");
        }
        if (!pasien.getNoTelepon().trim().matches(POLA_TELEPON)) {
            throw new IllegalArgumentException("Nomor telepon harus berupa angka (10-15 digit).");
        }
        if (pasien.getPassword().length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
        if (konfirmasiPassword == null || !pasien.getPassword().equals(konfirmasiPassword)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama.");
        }

        try (Connection koneksi = KoneksiDatabase.getKoneksi()) {
            // Cek apakah username sudah dipakai
            try (PreparedStatement ps = koneksi.prepareStatement("SELECT id_pengguna FROM pengguna WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new Exception("Username sudah digunakan, silakan pilih username lain.");
                    }
                }
            }

            String sql = "INSERT INTO pengguna (nama, username, password, no_telepon, role) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setString(1, pasien.getNama().trim());
                ps.setString(2, username);
                ps.setString(3, pasien.getPassword());
                ps.setString(4, pasien.getNoTelepon());
                ps.setString(5, pasien.getRole());
                ps.executeUpdate();
            }
        }
    }
    /**
     * Memeriksa apakah teks null, kosong, atau hanya berisi spasi.
     *
     * @param value teks yang diperiksa
     * @return true jika teks kosong
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
