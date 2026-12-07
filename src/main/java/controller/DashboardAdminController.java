package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Antrean;
import model.Pengguna;
import service.AntreanService;

/**
 * Controller dashboard admin: ringkasan antrean, data antrean hari ini, dan riwayat pelayanan.
 */
public class DashboardAdminController {

    private static final double INTERVAL_PEMBARUAN_DETIK = 3.0;
    private static final String POLA_FORMAT_JAM = "HH:mm:ss";
    private static final String POLA_FORMAT_TANGGAL = "EEEE, dd MMMM yyyy";
    private static final String PESAN_TIDAK_ADA_ANTREAN_AKTIF = "Belum ada antrean yang dipanggil";

    // Komponen dari dashboard-admin.fxml
    @FXML private Label labelProfil;
    @FXML private Label labelTanggal;
    @FXML private Label labelTotal;
    @FXML private Label labelMenunggu;
    @FXML private Label labelDiproses;
    @FXML private Label labelSelesai;
    @FXML private Label labelNomorDipanggil;
    @FXML private Label labelNamaDipanggil;
    @FXML private Label labelTerakhirDiperbarui;
    @FXML private Button tombolLanjutkanStatus;
    @FXML private Button menuBeranda;
    @FXML private Button menuDataAntrean;
    @FXML private Button menuRiwayat;
    @FXML private StackPane areaKonten;
    @FXML private Node halamanBeranda;

    // Komponen dari data-antrean.fxml
    @FXML private TableView<Antrean> tabelAntrean;
    @FXML private Label labelPesanAksi;

    // Komponen dari riwayat-antrean.fxml
    @FXML private TableView<Antrean> tabelRiwayat;
    @FXML private Label labelJudulRiwayat;

    private final AntreanService antreanService = new AntreanService();
    private Parent halamanDataAntrean;
    private Parent halamanRiwayat;
    private Antrean antreanAktif; // antrean yang sedang dipanggil / dilayani
    private Timeline timelinePembaruan;

    /** Dipanggil oleh LoginController setelah login berhasil. */
    public void setPengguna(Pengguna pengguna) throws IOException {
        labelProfil.setText(pengguna.tampilkanProfil()); // polymorphism: memanggil versi milik Admin
        labelTanggal.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern(POLA_FORMAT_TANGGAL, Locale.forLanguageTag("id-ID"))));

        halamanDataAntrean = muatHalaman("/fxml/data-antrean.fxml");
        halamanRiwayat = muatHalaman("/fxml/riwayat-antrean.fxml");
        labelJudulRiwayat.setText("Riwayat Pelayanan");

        tampilkanHalaman(halamanBeranda, menuBeranda);
        perbaruiData();

        // Pembaruan data otomatis setiap 3 detik
        timelinePembaruan = new Timeline(new KeyFrame(Duration.seconds(INTERVAL_PEMBARUAN_DETIK), e -> perbaruiData()));
        timelinePembaruan.setCycleCount(Animation.INDEFINITE);
        timelinePembaruan.play();
    }

    /** Memuat FXML halaman dengan controller ini sebagai controller-nya. */
    private Parent muatHalaman(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        loader.setController(this);
        return loader.load();
    }

    private void perbaruiData() {
        try {
            List<Antrean> daftarAntrean = antreanService.getDaftarAntreanHariIni();
            perbaruiStatistik(daftarAntrean);
            perbaruiAntreanAktif();
            perbaruiTabelAntrean(daftarAntrean);
            perbaruiTabelRiwayat();
            perbaruiWaktuPembaruan();
        } catch (Exception e) {
            labelTerakhirDiperbarui.setText("Gagal memuat data: " + e.getMessage());
        }
    }

    private void perbaruiStatistik(List<Antrean> daftarAntrean) {
        int jumlahMenunggu = 0;
        int jumlahDiproses = 0;
        int jumlahSelesai = 0;

        for (Antrean antrean : daftarAntrean) {
            if (Antrean.MENUNGGU.equals(antrean.getStatusAntrean())) {
                jumlahMenunggu++;
            } else if (Antrean.SELESAI.equals(antrean.getStatusAntrean())) {
                jumlahSelesai++;
            } else {
                jumlahDiproses++;
            }
        }

        labelTotal.setText(String.valueOf(daftarAntrean.size()));
        labelMenunggu.setText(String.valueOf(jumlahMenunggu));
        labelDiproses.setText(String.valueOf(jumlahDiproses));
        labelSelesai.setText(String.valueOf(jumlahSelesai));
    }

    private void perbaruiAntreanAktif() throws Exception {
        antreanAktif = antreanService.getAntreanDipanggil();
        if (antreanAktif == null) {
            tampilkanTidakAdaAntreanAktif();
            return;
        }

        labelNomorDipanggil.setText(antreanAktif.getKodeAntrean());
        labelNamaDipanggil.setText(antreanAktif.getNamaPasien()
                + "  |  " + antreanAktif.getStatusTampilan());
        boolean sedangDipanggil = Antrean.DIPANGGIL.equals(antreanAktif.getStatusAntrean());
        tombolLanjutkanStatus.setText(sedangDipanggil ? "Mulai Layani" : "Selesaikan Pelayanan");
        tombolLanjutkanStatus.setDisable(false);
    }

    private void tampilkanTidakAdaAntreanAktif() {
        labelNomorDipanggil.setText("-");
        labelNamaDipanggil.setText(PESAN_TIDAK_ADA_ANTREAN_AKTIF);
        tombolLanjutkanStatus.setText("Mulai Layani");
        tombolLanjutkanStatus.setDisable(true);
    }

    private void perbaruiTabelAntrean(List<Antrean> daftarAntrean) {
        Antrean antreanTerpilih = tabelAntrean.getSelectionModel().getSelectedItem();
        tabelAntrean.getItems().setAll(daftarAntrean);
        if (antreanTerpilih == null) {
            return;
        }

        for (Antrean antrean : tabelAntrean.getItems()) {
            if (antrean.getIdAntrean() == antreanTerpilih.getIdAntrean()) {
                tabelAntrean.getSelectionModel().select(antrean);
                break;
            }
        }
    }

    private void perbaruiTabelRiwayat() throws Exception {
        tabelRiwayat.getItems().setAll(antreanService.getRiwayatPelayanan());
    }

    private void perbaruiWaktuPembaruan() {
        labelTerakhirDiperbarui.setText("Diperbarui otomatis - "
                + LocalTime.now().format(DateTimeFormatter.ofPattern(POLA_FORMAT_JAM)));
    }

    // ===================== AKSI ADMIN =====================

    @FXML
    private void handlePanggilBerikutnya() {
        try {
            Antrean antrean = antreanService.panggilAntreanBerikutnya();
            selesaiAksi("Antrean " + antrean.getKodeAntrean() + " (" + antrean.getNamaPasien() + ") dipanggil.");
        } catch (Exception e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    /** Tombol di beranda: memajukan status antrean aktif (Dipanggil > Sedang Dilayani > Selesai). */
    @FXML
    private void handleLanjutkanStatus() {
        try {
            if (antreanAktif == null) {
                throw new IllegalStateException("Belum ada antrean aktif yang dapat dilanjutkan.");
            }
            antreanService.ubahStatusAntrean(antreanAktif, antreanAktif.getStatusBerikutnya());
            selesaiAksi("Status " + antreanAktif.getKodeAntrean() + " menjadi " + antreanAktif.getStatusTampilan() + ".");
        } catch (Exception e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    @FXML
    private void handleKonfirmasiHadir() {
        try {
            Antrean antrean = getAntreanTerpilih();
            antreanService.konfirmasiKehadiran(antrean);
            selesaiAksi("Kehadiran " + antrean.getKodeAntrean() + " dikonfirmasi.");
        } catch (Exception e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    @FXML
    private void handlePanggil() {
        try {
            Antrean antrean = getAntreanTerpilih();
            antreanService.panggilAntrean(antrean);
            selesaiAksi("Antrean " + antrean.getKodeAntrean() + " dipanggil.");
        } catch (Exception e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    @FXML
    private void handleMulaiLayani() {
        ubahStatusTerpilih(Antrean.SEDANG_DILAYANI);
    }

    @FXML
    private void handleSelesai() {
        ubahStatusTerpilih(Antrean.SELESAI);
    }

    private void ubahStatusTerpilih(String statusBaru) {
        try {
            Antrean antrean = getAntreanTerpilih();
            antreanService.ubahStatusAntrean(antrean, statusBaru);
            selesaiAksi("Status " + antrean.getKodeAntrean() + " menjadi " + antrean.getStatusTampilan() + ".");
        } catch (Exception e) {
            tampilkanPeringatan(e.getMessage());
        }
    }

    private Antrean getAntreanTerpilih() throws Exception {
        Antrean antrean = tabelAntrean.getSelectionModel().getSelectedItem();
        if (antrean == null) {
            throw new Exception("Pilih antrean pada tabel terlebih dahulu.");
        }
        return antrean;
    }

    private void selesaiAksi(String pesan) {
        labelPesanAksi.setText(pesan);
        perbaruiData();
    }

    private void tampilkanPeringatan(String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING, pesan);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // ===================== NAVIGASI =====================

    @FXML
    private void handleMenuBeranda() {
        tampilkanHalaman(halamanBeranda, menuBeranda);
    }

    @FXML
    private void handleMenuDataAntrean() {
        tampilkanHalaman(halamanDataAntrean, menuDataAntrean);
    }

    @FXML
    private void handleMenuRiwayat() {
        tampilkanHalaman(halamanRiwayat, menuRiwayat);
    }

    private void tampilkanHalaman(Node halaman, Button menuAktif) {
        areaKonten.getChildren().setAll(halaman);
        menuBeranda.getStyleClass().remove("menu-aktif");
        menuDataAntrean.getStyleClass().remove("menu-aktif");
        menuRiwayat.getStyleClass().remove("menu-aktif");
        menuAktif.getStyleClass().add("menu-aktif");
    }

    @FXML
    private void handleLogout() throws IOException {
        timelinePembaruan.stop();
        LoginController.tampilkan((Stage) areaKonten.getScene().getWindow(), Pengguna.ROLE_ADMIN);
    }
}
