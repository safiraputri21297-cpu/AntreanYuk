package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.Pengguna;
import service.AuthService;

/**
 * Controller halaman login (dipakai oleh aplikasi admin dan pasien).
 */
public class LoginController {

    private static final double LEBAR_JENDELA_AWAL = 1100.0;
    private static final double TINGGI_JENDELA_AWAL = 700.0;
    private static final double LEBAR_JENDELA_MINIMUM = 960.0;
    private static final double TINGGI_JENDELA_MINIMUM = 640.0;

    @FXML private Label labelJudulRole;
    @FXML private Label labelPesan;
    @FXML private TextField fieldUsername;
    @FXML private PasswordField fieldPassword;
    @FXML private HBox boxRegister;

    private final AuthService authService = new AuthService();
    private String role;

    /**
     * Menampilkan halaman login untuk role aplikasi yang dipilih.
     *
     * @param stage jendela aplikasi
     * @param role role aplikasi (ADMIN atau PASIEN)
     * @throws IOException jika file FXML tidak dapat dimuat
     */
    public static void tampilkan(Stage stage, String role) throws IOException {
        FXMLLoader loader = new FXMLLoader(LoginController.class.getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.setRole(role);
        gantiTampilan(stage, root);
    }

    /**
     * Mengganti tampilan pada jendela aplikasi.
     *
     * @param stage jendela aplikasi
     * @param root halaman JavaFX yang akan ditampilkan
     */
    public static void gantiTampilan(Stage stage, Parent root) {
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root, LEBAR_JENDELA_AWAL, TINGGI_JENDELA_AWAL));
            stage.setMinWidth(LEBAR_JENDELA_MINIMUM);
            stage.setMinHeight(TINGGI_JENDELA_MINIMUM);
        } else {
            stage.getScene().setRoot(root);
        }
    }

    private void setRole(String role) {
        this.role = role;
        boolean admin = Pengguna.ROLE_ADMIN.equals(role);
        labelJudulRole.setText(admin ? "Masuk sebagai Petugas Klinik" : "Masuk sebagai Pasien");
        // Registrasi hanya tersedia untuk pasien
        boxRegister.setVisible(!admin);
        boxRegister.setManaged(!admin);
    }

    @FXML
    private void handleLogin() {
        try {
            Pengguna pengguna = authService.login(fieldUsername.getText(), fieldPassword.getText(), role);
            Stage stage = (Stage) fieldUsername.getScene().getWindow();

            if (Pengguna.ROLE_ADMIN.equals(pengguna.getRole())) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard-admin.fxml"));
                Parent root = loader.load();
                DashboardAdminController controller = loader.getController();
                controller.setPengguna(pengguna);
                gantiTampilan(stage, root);
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard-pasien.fxml"));
                Parent root = loader.load();
                DashboardPasienController controller = loader.getController();
                controller.setPengguna(pengguna);
                gantiTampilan(stage, root);
            }
        } catch (Exception e) {
            labelPesan.setText(e.getMessage());
            labelPesan.setVisible(true);
            labelPesan.setManaged(true);
        }
    }

    @FXML
    private void handleKeRegister() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/register.fxml"));
        gantiTampilan((Stage) fieldUsername.getScene().getWindow(), root);
    }
}
