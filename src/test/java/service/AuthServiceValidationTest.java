package service;

import model.Pasien;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Menguji validasi AuthService yang tidak memerlukan koneksi database.
 */
class AuthServiceValidationTest {

    private final AuthService authService = new AuthService();

    @Test
    void loginMenolakUsernameKosong() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(" ", "password123", "PASIEN"));
    }

    @Test
    void loginMenolakPasswordNull() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("budi", null, "PASIEN"));
    }

    @Test
    void loginMenolakRoleTidakDikenal() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("budi", "password123", "DOKTER"));
    }

    @Test
    void registrasiMenolakNamaKosong() {
        Pasien pasien = new Pasien(0, " ", "pasienbaru", "password123", "081234567890");
        assertThrows(IllegalArgumentException.class,
                () -> authService.registrasi(pasien, "password123"));
    }

    @Test
    void registrasiMenolakNomorTeleponTidakValid() {
        Pasien pasien = new Pasien(0, "Pasien Baru", "pasienbaru", "password123", "08ABC");
        assertThrows(IllegalArgumentException.class,
                () -> authService.registrasi(pasien, "password123"));
    }

    @Test
    void registrasiMenolakKonfirmasiPasswordBerbeda() {
        Pasien pasien = new Pasien(0, "Pasien Baru", "pasienbaru", "password123", "081234567890");
        assertThrows(IllegalArgumentException.class,
                () -> authService.registrasi(pasien, "password456"));
    }
}
