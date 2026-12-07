package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Merepresentasikan satu nomor antrean pasien Poli Umum.
 *
 * <p>Kelas ini menyimpan data antrean dan menyediakan representasi kode serta
 * transisi status pelayanan. Akses data dilakukan melalui getter dan setter.</p>
 */
public class Antrean {

    /** Status antrean yang masih menunggu. */
    public static final String MENUNGGU = "MENUNGGU";
    /** Status antrean yang sudah dipanggil petugas. */
    public static final String DIPANGGIL = "DIPANGGIL";
    /** Status antrean yang sedang dilayani. */
    public static final String SEDANG_DILAYANI = "SEDANG_DILAYANI";
    /** Status antrean yang sudah selesai dilayani. */
    public static final String SELESAI = "SELESAI";

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String FORMAT_KODE_ANTREAN = "A-%03d";

    private int idAntrean;
    private int idPasien;
    private String namaPasien;
    private int nomorAntrean;
    private LocalDate tanggalAntrean;
    private String statusAntrean;
    private boolean hadir;
    private LocalDateTime waktuDaftar;

    /**
     * Membuat objek antrean.
     *
     * @param idAntrean ID antrean
     * @param idPasien ID pasien pemilik antrean
     * @param namaPasien nama pasien
     * @param nomorAntrean nomor urut antrean
     * @param tanggalAntrean tanggal pendaftaran
     * @param statusAntrean status awal/terkini antrean
     * @param hadir status konfirmasi kehadiran
     * @param waktuDaftar waktu pendaftaran
     * @throws IllegalArgumentException jika nomor antrean tidak positif atau status tidak dikenal
     * @throws NullPointerException jika tanggal atau nama tidak tersedia
     */
    public Antrean(int idAntrean, int idPasien, String namaPasien, int nomorAntrean,
            LocalDate tanggalAntrean, String statusAntrean, boolean hadir, LocalDateTime waktuDaftar) {
        if (nomorAntrean <= 0) {
            throw new IllegalArgumentException("Nomor antrean harus lebih dari 0.");
        }
        this.idAntrean = idAntrean;
        this.idPasien = idPasien;
        this.namaPasien = Objects.requireNonNull(namaPasien, "Nama pasien tidak boleh null.");
        this.nomorAntrean = nomorAntrean;
        this.tanggalAntrean = Objects.requireNonNull(tanggalAntrean, "Tanggal antrean tidak boleh null.");
        setStatusAntrean(statusAntrean);
        this.hadir = hadir;
        this.waktuDaftar = waktuDaftar;
    }

    /**
     * Menghasilkan kode antrean dengan tiga digit, misalnya A-007.
     *
     * @return kode antrean
     */
    public String getKodeAntrean() {
        return String.format(FORMAT_KODE_ANTREAN, nomorAntrean);
    }

    /**
     * Menghasilkan status berikutnya sesuai alur pelayanan.
     *
     * @return status berikutnya atau {@code null} jika antrean sudah selesai
     */
    public String getStatusBerikutnya() {
        switch (statusAntrean) {
            case MENUNGGU:
                return DIPANGGIL;
            case DIPANGGIL:
                return SEDANG_DILAYANI;
            case SEDANG_DILAYANI:
                return SELESAI;
            default:
                return null;
        }
    }

    /**
     * Menghasilkan status yang mudah dibaca pengguna.
     *
     * @return label status antrean
     */
    public String getStatusTampilan() {
        switch (statusAntrean) {
            case MENUNGGU:
                return "Menunggu";
            case DIPANGGIL:
                return "Dipanggil";
            case SEDANG_DILAYANI:
                return "Sedang Dilayani";
            case SELESAI:
                return "Selesai";
            default:
                throw new IllegalStateException("Status antrean tidak dikenal: " + statusAntrean);
        }
    }

    /**
     * Menghasilkan keterangan kehadiran.
     *
     * @return "Sudah Hadir" atau "Belum Hadir"
     */
    public String getKeteranganHadir() {
        return hadir ? "Sudah Hadir" : "Belum Hadir";
    }

    /**
     * Menghasilkan waktu pendaftaran dalam format jam dan menit.
     *
     * @return jam pendaftaran atau tanda strip jika belum tersedia
     */
    public String getJamDaftar() {
        return waktuDaftar == null ? "-" : waktuDaftar.format(FORMAT_JAM);
    }

    /**
     * Menghasilkan tanggal antrean dalam format dd-MM-yyyy.
     *
     * @return tanggal antrean
     */
    public String getTanggalTampilan() {
        return tanggalAntrean.format(FORMAT_TANGGAL);
    }

    /** Mengembalikan ID antrean.
     * @return ID antrean. */
    public int getIdAntrean() { return idAntrean; }

    /** Mengatur ID antrean.
     * @param idAntrean ID antrean. */
    public void setIdAntrean(int idAntrean) { this.idAntrean = idAntrean; }

    /** Mengembalikan ID pasien pemilik antrean.
     * @return ID pasien. */
    public int getIdPasien() { return idPasien; }

    /** Mengatur ID pasien pemilik antrean.
     * @param idPasien ID pasien. */
    public void setIdPasien(int idPasien) { this.idPasien = idPasien; }

    /** Mengembalikan nama pasien.
     * @return nama pasien. */
    public String getNamaPasien() { return namaPasien; }

    /** Mengatur nama pasien.
     * @param namaPasien nama pasien; tidak boleh null. */
    public void setNamaPasien(String namaPasien) {
        this.namaPasien = Objects.requireNonNull(namaPasien, "Nama pasien tidak boleh null.");
    }

    /** Mengembalikan nomor urut antrean.
     * @return nomor antrean. */
    public int getNomorAntrean() { return nomorAntrean; }

    /** Mengatur nomor urut antrean.
     * @param nomorAntrean nomor antrean yang harus lebih dari 0. */
    public void setNomorAntrean(int nomorAntrean) {
        if (nomorAntrean <= 0) {
            throw new IllegalArgumentException("Nomor antrean harus lebih dari 0.");
        }
        this.nomorAntrean = nomorAntrean;
    }

    /** Mengembalikan tanggal pendaftaran antrean.
     * @return tanggal antrean. */
    public LocalDate getTanggalAntrean() { return tanggalAntrean; }

    /** Mengatur tanggal pendaftaran antrean.
     * @param tanggalAntrean tanggal pendaftaran; tidak boleh null. */
    public void setTanggalAntrean(LocalDate tanggalAntrean) {
        this.tanggalAntrean = Objects.requireNonNull(tanggalAntrean, "Tanggal antrean tidak boleh null.");
    }

    /** Mengembalikan status antrean.
     * @return status antrean. */
    public String getStatusAntrean() { return statusAntrean; }

    /**
     * Mengubah status antrean ke salah satu status yang didukung.
     *
     * @param statusAntrean status baru
     * @throws IllegalArgumentException jika status tidak dikenal
     */
    public void setStatusAntrean(String statusAntrean) {
        if (!MENUNGGU.equals(statusAntrean) && !DIPANGGIL.equals(statusAntrean)
                && !SEDANG_DILAYANI.equals(statusAntrean) && !SELESAI.equals(statusAntrean)) {
            throw new IllegalArgumentException("Status antrean tidak valid.");
        }
        this.statusAntrean = statusAntrean;
    }

    /** Memeriksa status kehadiran pasien.
     * @return true jika pasien sudah dikonfirmasi hadir. */
    public boolean isHadir() { return hadir; }

    /** Mengatur status kehadiran pasien.
     * @param hadir status kehadiran pasien. */
    public void setHadir(boolean hadir) { this.hadir = hadir; }

    /** Mengembalikan waktu pendaftaran.
     * @return waktu pendaftaran. */
    public LocalDateTime getWaktuDaftar() { return waktuDaftar; }

    /** Mengatur waktu pendaftaran.
     * @param waktuDaftar waktu pendaftaran. */
    public void setWaktuDaftar(LocalDateTime waktuDaftar) { this.waktuDaftar = waktuDaftar; }
}
