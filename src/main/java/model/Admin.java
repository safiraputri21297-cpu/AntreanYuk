package model;

/**
 * Admin (petugas klinik) adalah subclass dari Pengguna (inheritance).
 */
public class Admin extends Pengguna {

    private String jabatan;

    /**
     * Membuat objek admin/petugas klinik.
     *
     * @param idPengguna ID pengguna
     * @param nama nama petugas
     * @param username username petugas
     * @param password password petugas
     */
    public Admin(int idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password);
        this.jabatan = "Petugas Klinik";
    }

    /**
     * getRole pada aplikasi AntreYuk.
     * @return hasil getRole
     */
    @Override
    public String getRole() {
        return ROLE_ADMIN;
    }

    /**
     * tampilkanProfil pada aplikasi AntreYuk.
     * @return hasil tampilkanProfil
     */
    @Override
    public String tampilkanProfil() {
        return getNama() + "\n"
                + jabatan + " - Poli Umum\n"
                + "Username: " + getUsername();
    }

    /**
     * getJabatan pada aplikasi AntreYuk.
     * @return hasil getJabatan
     */
    public String getJabatan() {
        return jabatan;
    }

    /**
     * setJabatan pada aplikasi AntreYuk.
     * @param jabatan nilai jabatan
     */
    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }
}
