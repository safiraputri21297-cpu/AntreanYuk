package model;

/**
 * Superclass untuk semua pengguna aplikasi AntreYuk.
 *
 * Materi PBO:
 * - Abstraction   : class ini abstract dan memiliki method abstract.
 * - Encapsulation : semua atribut private, diakses lewat getter/setter.
 * - Inheritance   : diwarisi oleh class Pasien dan Admin.
 */
public abstract class Pengguna {

    /** Role untuk akun petugas klinik. */
    public static final String ROLE_ADMIN = "ADMIN";
    /** Role untuk akun pasien. */
    public static final String ROLE_PASIEN = "PASIEN";

    private int idPengguna;
    private String nama;
    private String username;
    private String password;

    /**
     * Membuat pengguna dengan identitas akun.
     *
     * @param idPengguna ID pengguna
     * @param nama nama lengkap
     * @param username nama akun
     * @param password password akun
     */
    public Pengguna(int idPengguna, String nama, String username, String password) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    /**
     * Mengecek apakah password yang dimasukkan sama dengan password akun.
     *
     * @param passwordInput password yang dimasukkan pengguna
     * @return true jika password cocok
     */
    public boolean cocokkanPassword(String passwordInput) {
        return password != null && password.equals(passwordInput);
    }

    /**
     * Mengembalikan role khusus dari subclass.
     *
     * @return role pengguna
     */
    public abstract String getRole();

    /**
     * Menghasilkan informasi profil sesuai jenis pengguna.
     *
     * @return teks profil pengguna
     */
    public abstract String tampilkanProfil();

    /**
     * getIdPengguna pada aplikasi AntreYuk.
     * @return hasil getIdPengguna
     */
    public int getIdPengguna() {
        return idPengguna;
    }

    /**
     * setIdPengguna pada aplikasi AntreYuk.
     * @param idPengguna nilai idPengguna
     */
    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    /**
     * getNama pada aplikasi AntreYuk.
     * @return hasil getNama
     */
    public String getNama() {
        return nama;
    }

    /**
     * setNama pada aplikasi AntreYuk.
     * @param nama nilai nama
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * getUsername pada aplikasi AntreYuk.
     * @return hasil getUsername
     */
    public String getUsername() {
        return username;
    }

    /**
     * setUsername pada aplikasi AntreYuk.
     * @param username nilai username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * getPassword pada aplikasi AntreYuk.
     * @return hasil getPassword
     */
    public String getPassword() {
        return password;
    }

    /**
     * setPassword pada aplikasi AntreYuk.
     * @param password nilai password
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
