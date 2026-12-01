package mylaund.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mylaund.support.Data;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LayananLaundryTest {

    @Test
    @DisplayName("TC-01 Kiloan: berat di bawah minimum dihitung sebagai berat minimum")
    void kiloanDibawahMinimumDihitungMinimum() {
        assertEquals(14000.0, Data.kiloan().hitungHarga(0.3), 0.001);
    }

    @Test
    @DisplayName("TC-02 Kiloan: berat tepat di batas minimum")
    void kiloanTepatMinimum() {
        assertEquals(14000.0, Data.kiloan().hitungHarga(2.0), 0.001);
    }

    @Test
    @DisplayName("TC-03 Kiloan: berat di atas minimum dihitung apa adanya")
    void kiloanDiatasMinimum() {
        assertEquals(17500.0, Data.kiloan().hitungHarga(2.5), 0.001);
    }

    @Test
    @DisplayName("TC-04 Satuan: harga = tarif x jumlah")
    void satuanHargaSesuaiJumlah() {
        assertEquals(36000.0, Data.satuan().hitungHarga(3), 0.001);
    }

    @Test
    @DisplayName("TC-05 Express: harga = tarif x jumlah + biaya tambahan")
    void expressTermasukBiayaTambahan() {
        assertEquals(25000.0, Data.express().hitungHarga(2), 0.001);
    }

    @Test
    @DisplayName("TC-06 Layanan: tarif 0 ditolak")
    void tarifNolDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new LayananSatuan("X", "Uji", "uji", 0, 1, "Kemeja"));
    }

    @Test
    @DisplayName("TC-07 Layanan: durasi 0 hari ditolak")
    void durasiNolDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> new LayananSatuan("X", "Uji", "uji", 1000, 0, "Kemeja"));
    }
}
