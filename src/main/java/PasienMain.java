import controller.LoginController;
import javafx.application.Application;
import javafx.stage.Stage;
import model.Pengguna;

/**
 * Entry point aplikasi PASIEN.
 */
public class PasienMain extends Application {

    /**
     * start pada aplikasi AntreYuk.
     * @param stage nilai stage
     * @throws Exception jika proses gagal
     */
    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("AntreYuk - Pasien");
        LoginController.tampilkan(stage, Pengguna.ROLE_PASIEN);
        stage.show();
    }

    /**
     * main pada aplikasi AntreYuk.
     * @param args nilai args
     */
    public static void main(String[] args) {
        launch(args);
    }
}
