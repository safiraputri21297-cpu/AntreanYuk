package model;

/**
 * Pasien adalah subclass dari Pengguna (inheritance).
 */
public class Pasien extends Pengguna {

    private String noTelepon;

    /**
     * Membuat objek pasien.
     *
     * @param idPengguna ID pengguna
     * @param nama nama pasien
     * @param username username pasien
     * @param password password pasien
     * @param noTelepon nomor telepon pasien
     */
    public Pasien(int idPengguna, String nama, String username, String password, String noTelepon) {
        super(idPengguna, nama, username, password);
        this.noTelepon = noTelepon;
    }

    /**
     * getRole pada aplikasi AntreYuk.
     * @return hasil getRole
     */
    @Override
    public String getRole() {
        return ROLE_PASIEN;
    }

    /**
     * tampilkanProfil pada aplikasi AntreYuk.
     * @return hasil tampilkanProfil
     */
    @Override
    public String tampilkanProfil() {
        return getNama() + "\n"
                + "Pasien Poli Umum\n"
                + "No. Telp: " + noTelepon;
    }

    /**
     * getNoTelepon pada aplikasi AntreYuk.
     * @return hasil getNoTelepon
     */
    public String getNoTelepon() {
        return noTelepon;
    }

    /**
     * setNoTelepon pada aplikasi AntreYuk.
     * @param noTelepon nilai noTelepon
     */
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
}
