package controller;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Antrean;
import model.Pengguna;
import service.AntreanService;

/**
 * Controller dashboard pasien: ambil antrean, pantau antrean, dan riwayat antrean.
 */
public class DashboardPasienController {

    private static final double INTERVAL_PEMBARUAN_DETIK = 3.0;
    private static final String POLA_FORMAT_JAM = "HH:mm:ss";
    private static final String[] KELAS_STATUS = {
        "status-menunggu", "status-dipanggil", "status-sedang_dilayani", "status-selesai"
    };

    // Komponen dari dashboard-pasien.fxml
    @FXML private Label labelProfil;
    @FXML private Label labelSapaan;
    @FXML private Label labelNomorDipanggil;
    @FXML private Label labelNomorSaya;
    @FXML private Label labelStatusSaya;
    @FXML private Label labelSisaAntrean;
    @FXML private Label labelInfo;
    @FXML private Label labelTerakhirDiperbarui;
    @FXML private Button tombolAmbilAntrean;
    @FXML private Button menuBeranda;
    @FXML private Button menuRiwayat;
    @FXML private StackPane areaKonten;
    @FXML private Node halamanBeranda;

    // Komponen dari riwayat-antrean.fxml
    @FXML private TableView<Antrean> tabelRiwayat;
    @FXML private TableColumn<Antrean, String> kolomNamaRiwayat;

    private final AntreanService antreanService = new AntreanService();
    private Pengguna pengguna;
    private Parent halamanRiwayat;
    private Timeline timelinePembaruan;

    /** Dipanggil oleh LoginController setelah login berhasil. */
    public void setPengguna(Pengguna pengguna) throws IOException {
        this.pengguna = pengguna;
        labelProfil.setText(pengguna.tampilkanProfil()); // polymorphism: memanggil versi milik Pasien
        labelSapaan.setText("Halo, " + pengguna.getNama() + "!");

        // Halaman riwayat memakai controller ini juga
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/riwayat-antrean.fxml"));
        loader.setController(this);
        halamanRiwayat = loader.load();
        kolomNamaRiwayat.setVisible(false); // pasien hanya melihat antreannya sendiri

        tampilkanHalaman(halamanBeranda, menuBeranda);
        perbaruiData();

        // Pembaruan data otomatis setiap 3 detik (pemantauan antrean)
        timelinePembaruan = new Timeline(new KeyFrame(Duration.seconds(INTERVAL_PEMBARUAN_DETIK), e -> perbaruiData()));
        timelinePembaruan.setCycleCount(Animation.INDEFINITE);
        timelinePembaruan.play();
    }

    private void perbaruiData() {
        try {
            perbaruiNomorYangDipanggil();
            perbaruiAntreanMilikPasien();
            perbaruiRiwayatPasien();
            perbaruiWaktuPembaruan();
        } catch (Exception e) {
            labelTerakhirDiperbarui.setText("Gagal memuat data: " + e.getMessage());
        }
    }

    private void perbaruiNomorYangDipanggil() throws Exception {
        Antrean antreanDipanggil = antreanService.getAntreanDipanggil();
        labelNomorDipanggil.setText(
                antreanDipanggil == null ? "-" : antreanDipanggil.getKodeAntrean());
    }

    private void perbaruiAntreanMilikPasien() throws Exception {
        Antrean antreanSaya = antreanService.getAntreanHariIni(pengguna.getIdPengguna());
        labelStatusSaya.getStyleClass().removeAll(KELAS_STATUS);

        if (antreanSaya == null) {
            tampilkanBelumMengambilAntrean();
            return;
        }

        labelNomorSaya.setText(antreanSaya.getKodeAntrean());
        labelStatusSaya.setText(antreanSaya.getStatusTampilan());
        labelStatusSaya.getStyleClass().add(
                "status-" + antreanSaya.getStatusAntrean().toLowerCase());
        labelSisaAntrean.setText(
                String.valueOf(antreanService.hitungSisaAntrean(antreanSaya)));
        labelInfo.setText(buatPesanStatus(antreanSaya));
        tombolAmbilAntrean.setDisable(true);
    }

    private void tampilkanBelumMengambilAntrean() {
        labelNomorSaya.setText("-");
        labelStatusSaya.setText("Belum Ambil Antrean");
        labelSisaAntrean.setText("-");
        labelInfo.setText("Anda belum mengambil nomor antrean hari ini. "
                + "Tekan tombol di bawah untuk mengambil nomor antrean Poli Umum.");
        tombolAmbilAntrean.setDisable(false);
    }

    private void perbaruiRiwayatPasien() throws Exception {
        tabelRiwayat.getItems().setAll(
                antreanService.getRiwayatPasien(pengguna.getIdPengguna()));
    }

    private void perbaruiWaktuPembaruan() {
        labelTerakhirDiperbarui.setText("Diperbarui otomatis - "
                + LocalTime.now().format(DateTimeFormatter.ofPattern(POLA_FORMAT_JAM)));
    }

    private String buatPesanStatus(Antrean antrean) {
        switch (antrean.getStatusAntrean()) {
            case Antrean.MENUNGGU:
                return antrean.isHadir()
                        ? "Kehadiran Anda sudah dikonfirmasi. Mohon menunggu hingga nomor Anda dipanggil."
                        : "Silakan datang ke klinik dan lapor ke petugas untuk konfirmasi kehadiran.";
            case Antrean.DIPANGGIL:
                return "Nomor Anda sedang dipanggil! Silakan menuju ruang Poli Umum.";
            case Antrean.SEDANG_DILAYANI:
                return "Anda sedang dilayani di Poli Umum.";
            default:
                return "Pelayanan Anda hari ini telah selesai. Terima kasih dan semoga lekas sembuh.";
        }
    }

    @FXML
    private void handleAmbilAntrean() {
        try {
            Antrean antrean = antreanService.ambilAntrean(pengguna.getIdPengguna());
            perbaruiData();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Berhasil");
            alert.setHeaderText("Nomor antrean Anda: " + antrean.getKodeAntrean());
            alert.setContentText("Silakan datang ke klinik dan lapor ke petugas untuk konfirmasi kehadiran.");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.WARNING, e.getMessage());
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    @FXML
    private void handleMenuBeranda() {
        tampilkanHalaman(halamanBeranda, menuBeranda);
    }

    @FXML
    private void handleMenuRiwayat() {
        tampilkanHalaman(halamanRiwayat, menuRiwayat);
    }

    private void tampilkanHalaman(Node halaman, Button menuAktif) {
        areaKonten.getChildren().setAll(halaman);
        menuBeranda.getStyleClass().remove("menu-aktif");
        menuRiwayat.getStyleClass().remove("menu-aktif");
        menuAktif.getStyleClass().add("menu-aktif");
    }

    @FXML
    private void handleLogout() throws IOException {
        timelinePembaruan.stop();
        LoginController.tampilkan((Stage) areaKonten.getScene().getWindow(), Pengguna.ROLE_PASIEN);
    }
}
