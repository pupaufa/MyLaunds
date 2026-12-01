package mylaund.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import mylaund.support.Data;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PesananPembayaranTest {
    private static final LocalDateTime MASUK = LocalDateTime.of(2026, 12, 1, 9, 0);
    private Pesanan pesanan;

    @BeforeEach
    void siapkan() {
        pesanan = new Pesanan("PSN-1", Data.pelanggan(), MASUK);
    }

    @Test
    @DisplayName("TC-12 Pesanan baru: status DITERIMA dan total 0")
    void pesananBaruAwal() {
        assertEquals(StatusPesanan.DITERIMA, pesanan.getStatus());
        assertEquals(0.0, pesanan.getTotalBiaya(), 0.001);
    }

    @Test
    @DisplayName("TC-13 Pesanan: total = jumlah subtotal semua item")
    void totalMenjumlahSemuaItem() {
        pesanan.tambahDetail(Data.satuan(), 2);
        pesanan.tambahDetail(Data.kiloan(), 3);
        assertEquals(45000.0, pesanan.getTotalBiaya(), 0.001);
    }

    @Test
    @DisplayName("TC-14 Pesanan: estimasi mengikuti layanan paling lama")
    void estimasiMengikutiLayananTerlama() {
        pesanan.tambahDetail(Data.express(), 1);
        pesanan.tambahDetail(Data.kiloan(), 2);
        assertEquals(MASUK.plusDays(3), pesanan.getEstimasiSelesai());
    }

    @Test
    @DisplayName("TC-15 Pesanan: pelanggan null ditolak")
    void pelangganNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new Pesanan("X", null, MASUK));
    }

    @Test
    @DisplayName("TC-16 Pesanan: status null ditolak")
    void statusNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> pesanan.ubahStatus(null));
    }

    @Test
    @DisplayName("TC-17 Pembayaran: uang kurang 1 rupiah dari total belum lunas (nilai batas)")
    void bayarKurangSatuRupiah() {
        pesanan.tambahDetail(Data.satuan(), 1);
        Pembayaran p = new Pembayaran("PBY-1", pesanan, MASUK, 11999, "Tunai");
        assertFalse(p.catat());
        assertFalse(p.isLunas());
    }

    @Test
    @DisplayName("TC-18 Pembayaran: uang pas dengan total menjadi lunas, kembalian 0")
    void bayarPas() {
        pesanan.tambahDetail(Data.satuan(), 1);
        Pembayaran p = new Pembayaran("PBY-1", pesanan, MASUK, 12000, "Tunai");
        assertTrue(p.catat());
        assertEquals(0.0, p.getKembalian(), 0.001);
    }

    @Test
    @DisplayName("TC-19 Pembayaran: uang lebih menghasilkan kembalian")
    void bayarLebih() {
        pesanan.tambahDetail(Data.satuan(), 1);
        Pembayaran p = new Pembayaran("PBY-1", pesanan, MASUK, 20000, "Tunai");
        assertTrue(p.catat());
        assertEquals(8000.0, p.getKembalian(), 0.001);
    }
}
