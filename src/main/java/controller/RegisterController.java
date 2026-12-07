package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Pasien;
import model.Pengguna;
import service.AuthService;

/**
 * Controller halaman registrasi akun pasien.
 */
public class RegisterController {

    @FXML private TextField fieldNama;
    @FXML private TextField fieldUsername;
    @FXML private TextField fieldNoTelepon;
    @FXML private PasswordField fieldPassword;
    @FXML private PasswordField fieldKonfirmasi;
    @FXML private Label labelPesan;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleDaftar() {
        try {
            // Membuat object Pasien baru dari data form (id 0 karena belum tersimpan)
            Pasien pasien = new Pasien(0, fieldNama.getText().trim(), fieldUsername.getText().trim(),
                    fieldPassword.getText(), fieldNoTelepon.getText().trim());
            authService.registrasi(pasien, fieldKonfirmasi.getText());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registrasi Berhasil");
            alert.setHeaderText(null);
            alert.setContentText("Akun berhasil dibuat. Silakan login dengan username " + pasien.getUsername() + ".");
            alert.showAndWait();
            handleKeLogin();
        } catch (Exception e) {
            labelPesan.setText(e.getMessage());
            labelPesan.setVisible(true);
            labelPesan.setManaged(true);
        }
    }

    @FXML
    private void handleKeLogin() throws IOException {
        LoginController.tampilkan((Stage) fieldNama.getScene().getWindow(), Pengguna.ROLE_PASIEN);
    }
}
