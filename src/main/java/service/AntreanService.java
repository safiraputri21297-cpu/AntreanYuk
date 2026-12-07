package service;

import database.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Antrean;

/**
 * Mengelola seluruh proses antrean Poli Umum:
 * ambil antrean, konfirmasi kehadiran, panggil antrean, dan ubah status.
 */
public class AntreanService {

    /**
     * Membuat layanan pengelolaan antrean.
     */
    public AntreanService() {
        // Tidak menyimpan state; koneksi dibuka saat operasi database dipanggil.
    }

    private static final int NOMOR_ANTREAN_PERTAMA = 1;
    private static final int INDEKS_KOLOM_PERTAMA = 1;

    // Query dasar: data antrean digabung dengan nama pasien
    private static final String SELECT_ANTREAN = "SELECT a.*, p.nama FROM antrean a "
            + "JOIN pengguna p ON a.id_pasien = p.id_pengguna ";

    // ===================== PROSES PASIEN =====================

    /**
     * Mendaftarkan pasien ke antrean hari ini dengan nomor berikutnya.
     *
     * @param idPasien ID pasien
     * @return data antrean yang baru dibuat
     * @throws Exception jika pasien sudah terdaftar atau database gagal diakses
     */
    public Antrean ambilAntrean(int idPasien) throws Exception {
        if (idPasien <= 0) {
            throw new IllegalArgumentException("ID pasien tidak valid.");
        }
        if (getAntreanHariIni(idPasien) != null) {
            throw new Exception("Anda sudah mengambil nomor antrean hari ini.");
        }

        try (Connection koneksi = KoneksiDatabase.getKoneksi()) {
            int nomorBaru = NOMOR_ANTREAN_PERTAMA;
            String sqlNomor = "SELECT COALESCE(MAX(nomor_antrean), 0) + 1 FROM antrean WHERE tanggal_antrean = CURDATE()";
            try (PreparedStatement ps = koneksi.prepareStatement(sqlNomor);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nomorBaru = rs.getInt(INDEKS_KOLOM_PERTAMA);
                }
            }

            String sqlSimpan = "INSERT INTO antrean (id_pasien, nomor_antrean, tanggal_antrean, status_antrean) "
                    + "VALUES (?, ?, CURDATE(), ?)";
            try (PreparedStatement ps = koneksi.prepareStatement(sqlSimpan)) {
                ps.setInt(1, idPasien);
                ps.setInt(2, nomorBaru);
                ps.setString(3, Antrean.MENUNGGU);
                ps.executeUpdate();
            }
        }
        return getAntreanHariIni(idPasien);
    }

    /**
     * Mengambil antrean pasien untuk hari ini.
     *
     * @param idPasien ID pasien
     * @return antrean hari ini atau null jika belum mengambil
     * @throws Exception jika database gagal diakses
     */
    public Antrean getAntreanHariIni(int idPasien) throws Exception {
        List<Antrean> hasil = ambilDaftar(SELECT_ANTREAN
                + "WHERE a.id_pasien = ? AND a.tanggal_antrean = CURDATE()", idPasien);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /**
     * Menghitung jumlah pasien menunggu sebelum nomor antrean tertentu.
     *
     * @param antrean antrean milik pasien
     * @return jumlah antrean yang masih berada di depan pasien
     * @throws Exception jika database gagal diakses
     */
    public int hitungSisaAntrean(Antrean antrean) throws Exception {
        if (antrean == null) {
            throw new IllegalArgumentException("Antrean wajib dipilih.");
        }
        int jumlah = 0;
        for (Antrean a : getDaftarAntreanHariIni()) {
            if (a.getStatusAntrean().equals(Antrean.MENUNGGU) && a.getNomorAntrean() < antrean.getNomorAntrean()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * Mengambil seluruh riwayat antrean milik pasien.
     *
     * @param idPasien ID pasien
     * @return daftar riwayat antrean
     * @throws Exception jika database gagal diakses
     */
    public List<Antrean> getRiwayatPasien(int idPasien) throws Exception {
        return ambilDaftar(SELECT_ANTREAN + "WHERE a.id_pasien = ? "
                + "ORDER BY a.tanggal_antrean DESC, a.nomor_antrean DESC", idPasien);
    }

    // ===================== DATA UMUM =====================

    /**
     * Mengambil antrean yang sedang dipanggil atau sedang dilayani.
     *
     * @return antrean aktif atau null jika tidak ada
     * @throws Exception jika database gagal diakses
     */
    public Antrean getAntreanDipanggil() throws Exception {
        List<Antrean> hasil = ambilDaftar(SELECT_ANTREAN + "WHERE a.tanggal_antrean = CURDATE() "
                + "AND a.status_antrean IN (?, ?) ORDER BY a.nomor_antrean DESC LIMIT 1",
                Antrean.DIPANGGIL, Antrean.SEDANG_DILAYANI);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /**
     * Mengambil seluruh antrean yang terdaftar hari ini.
     *
     * @return daftar antrean hari ini
     * @throws Exception jika database gagal diakses
     */
    public List<Antrean> getDaftarAntreanHariIni() throws Exception {
        return ambilDaftar(SELECT_ANTREAN + "WHERE a.tanggal_antrean = CURDATE() ORDER BY a.nomor_antrean");
    }

    // ===================== PROSES ADMIN =====================

    /**
     * Mengambil riwayat pelayanan seluruh pasien.
     *
     * @return daftar riwayat pelayanan
     * @throws Exception jika database gagal diakses
     */
    public List<Antrean> getRiwayatPelayanan() throws Exception {
        return ambilDaftar(SELECT_ANTREAN + "ORDER BY a.tanggal_antrean DESC, a.nomor_antrean DESC");
    }

    /**
     * Mengonfirmasi bahwa pasien sudah datang ke klinik.
     *
     * @param antrean antrean yang akan dikonfirmasi
     * @throws Exception jika status tidak memungkinkan atau database gagal diakses
     */
    public void konfirmasiKehadiran(Antrean antrean) throws Exception {
        if (antrean == null) {
            throw new IllegalArgumentException("Antrean wajib dipilih.");
        }
        if (!antrean.getStatusAntrean().equals(Antrean.MENUNGGU)) {
            throw new Exception("Kehadiran hanya dapat dikonfirmasi untuk antrean berstatus Menunggu.");
        }
        if (antrean.isHadir()) {
            throw new Exception("Kehadiran " + antrean.getKodeAntrean() + " sudah dikonfirmasi.");
        }
        jalankanUpdate("UPDATE antrean SET hadir = TRUE WHERE id_antrean = ?", antrean.getIdAntrean());
        antrean.setHadir(true);
    }

    /**
     * Memanggil antrean tertentu setelah kehadiran dikonfirmasi.
     *
     * @param antrean antrean yang akan dipanggil
     * @throws Exception jika syarat pemanggilan tidak terpenuhi
     */
    public void panggilAntrean(Antrean antrean) throws Exception {
        if (antrean == null) {
            throw new IllegalArgumentException("Antrean wajib dipilih.");
        }
        if (!antrean.isHadir()) {
            throw new Exception("Konfirmasi kehadiran " + antrean.getKodeAntrean() + " terlebih dahulu.");
        }
        Antrean aktif = getAntreanDipanggil();
        if (aktif != null) {
            throw new Exception("Antrean " + aktif.getKodeAntrean() + " masih dalam proses. Selesaikan terlebih dahulu.");
        }
        ubahStatusAntrean(antrean, Antrean.DIPANGGIL);
    }

    /**
     * Memanggil pasien hadir dengan nomor terkecil yang masih menunggu.
     *
     * @return antrean yang berhasil dipanggil
     * @throws Exception jika tidak ada pasien hadir atau database gagal diakses
     */
    public Antrean panggilAntreanBerikutnya() throws Exception {
        for (Antrean a : getDaftarAntreanHariIni()) {
            if (a.getStatusAntrean().equals(Antrean.MENUNGGU) && a.isHadir()) {
                panggilAntrean(a);
                return a;
            }
        }
        throw new Exception("Tidak ada pasien hadir yang sedang menunggu.");
    }

    /**
     * Memajukan status antrean satu langkah sesuai alur pelayanan.
     *
     * @param antrean antrean yang akan diubah
     * @param statusBaru status tujuan
     * @throws Exception jika transisi tidak valid atau database gagal diakses
     */
    public void ubahStatusAntrean(Antrean antrean, String statusBaru) throws Exception {
        if (antrean == null) {
            throw new IllegalArgumentException("Antrean wajib dipilih.");
        }
        if (statusBaru == null || !statusBaru.equals(antrean.getStatusBerikutnya())) {
            throw new Exception("Status " + antrean.getKodeAntrean() + " (" + antrean.getStatusTampilan()
                    + ") tidak dapat diubah ke status tersebut.");
        }
        jalankanUpdate("UPDATE antrean SET status_antrean = ? WHERE id_antrean = ?", statusBaru, antrean.getIdAntrean());
        antrean.setStatusAntrean(statusBaru);
    }

    // ===================== METHOD BANTU (private) =====================

    /** Menjalankan query SELECT lalu mengubah setiap baris menjadi object Antrean. */
    private List<Antrean> ambilDaftar(String sql, Object... parameter) throws Exception {
        List<Antrean> daftar = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getKoneksi();
                PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + INDEKS_KOLOM_PERTAMA, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Antrean(
                            rs.getInt("id_antrean"),
                            rs.getInt("id_pasien"),
                            rs.getString("nama"),
                            rs.getInt("nomor_antrean"),
                            rs.getDate("tanggal_antrean").toLocalDate(),
                            rs.getString("status_antrean"),
                            rs.getBoolean("hadir"),
                            rs.getTimestamp("waktu_daftar").toLocalDateTime()));
                }
            }
        }
        return daftar;
    }

    /** Menjalankan query UPDATE dengan parameter. */
    private void jalankanUpdate(String sql, Object... parameter) throws Exception {
        try (Connection koneksi = KoneksiDatabase.getKoneksi();
                PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + INDEKS_KOLOM_PERTAMA, parameter[i]);
            }
            ps.executeUpdate();
        }
    }
}
