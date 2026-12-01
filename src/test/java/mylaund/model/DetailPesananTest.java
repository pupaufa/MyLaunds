package mylaund.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mylaund.support.Data;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DetailPesananTest {

    @Test
    @DisplayName("TC-08 Detail: jumlah 0 ditolak (nilai batas)")
    void jumlahNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailPesanan(Data.satuan(), 0));
    }

    @Test
    @DisplayName("TC-09 Detail: jumlah negatif ditolak")
    void jumlahNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailPesanan(Data.satuan(), -1));
    }

    @Test
    @DisplayName("TC-10 Detail: jumlah terkecil yang valid diterima")
    void jumlahTerkecilDiterima() {
        DetailPesanan d = new DetailPesanan(Data.satuan(), 1);
        assertEquals(12000.0, d.getSubtotal(), 0.001);
    }

    @Test
    @DisplayName("TC-11 Detail: layanan null ditolak")
    void layananNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new DetailPesanan(null, 1));
    }
}
