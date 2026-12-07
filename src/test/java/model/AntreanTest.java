package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian unit untuk aturan status dan representasi data antrean.
 */
class AntreanTest {

    private Antrean buatAntrean(String status) {
        return new Antrean(1, 2, "Budi Santoso", 7, LocalDate.now(),
                status, true, LocalDateTime.now());
    }

    @Test
    void kodeAntreanMenggunakanTigaDigit() {
        Antrean antrean = buatAntrean(Antrean.MENUNGGU);
        assertEquals("A-007", antrean.getKodeAntrean());
    }

    @Test
    void statusBergerakSesuaiUrutanPelayanan() {
        Antrean antrean = buatAntrean(Antrean.MENUNGGU);

        assertEquals(Antrean.DIPANGGIL, antrean.getStatusBerikutnya());
        antrean.setStatusAntrean(Antrean.DIPANGGIL);
        assertEquals(Antrean.SEDANG_DILAYANI, antrean.getStatusBerikutnya());
        antrean.setStatusAntrean(Antrean.SEDANG_DILAYANI);
        assertEquals(Antrean.SELESAI, antrean.getStatusBerikutnya());
        antrean.setStatusAntrean(Antrean.SELESAI);
        assertNull(antrean.getStatusBerikutnya());
    }

    @Test
    void statusTidakDikenalDitolak() {
        Antrean antrean = buatAntrean(Antrean.MENUNGGU);
        assertThrows(IllegalArgumentException.class,
                () -> antrean.setStatusAntrean("TIDAK_VALID"));
    }

    @Test
    void nomorAntreanHarusPositif() {
        assertThrows(IllegalArgumentException.class, () ->
                new Antrean(1, 2, "Budi", 0, LocalDate.now(),
                        Antrean.MENUNGGU, false, LocalDateTime.now()));
    }

    @Test
    void statusSelesaiMemilikiLabelYangBenar() {
        assertEquals("Selesai", buatAntrean(Antrean.SELESAI).getStatusTampilan());
    }
}
