package mylaund.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import mylaund.exception.PembayaranTidakValidException;
import mylaund.model.Pembayaran;
import mylaund.model.Pesanan;
import mylaund.support.Data;
import mylaund.support.RepositoryPalsu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PembayaranServiceTest {
    private RepositoryPalsu.Transaksi transaksiRepo;
    private PembayaranService service;
    private Pesanan pesanan;

    @BeforeEach
    void siapkan() {
        transaksiRepo = new RepositoryPalsu.Transaksi();
        service = new PembayaranService(transaksiRepo);
        pesanan = new Pesanan("PSN-1", Data.pelanggan(), LocalDateTime.of(2026, 12, 1, 9, 0));
        pesanan.tambahDetail(Data.satuan(), 2); // total 24.000
    }

    @Test
    @DisplayName("TC-20 Bayar: pesanan tanpa item ditolak")
    void pesananKosongDitolak() {
        Pesanan kosong = new Pesanan("PSN-2", Data.pelanggan(), LocalDateTime.now());
        assertThrows(IllegalStateException.class,
                () -> service.prosesPembayaran("PBY-1", kosong, 10000, "Tunai"));
    }

    @Test
    @DisplayName("TC-21 Bayar: nominal 0 ditolak (nilai batas)")
    void nominalNolDitolak() {
        assertThrows(PembayaranTidakValidException.class,
                () -> service.prosesPembayaran("PBY-1", pesanan, 0, "Tunai"));
    }

    @Test
    @DisplayName("TC-22 Bayar: nominal negatif ditolak")
    void nominalNegatifDitolak() {
        assertThrows(PembayaranTidakValidException.class,
                () -> service.prosesPembayaran("PBY-1", pesanan, -5000, "Tunai"));
    }

    @Test
    @DisplayName("TC-23 Bayar: nominal kurang dari total ditolak dan tidak tersimpan")
    void nominalKurangDitolak() {
        assertThrows(PembayaranTidakValidException.class,
                () -> service.prosesPembayaran("PBY-1", pesanan, 23999, "Tunai"));
        assertEquals(0, transaksiRepo.jumlahPembayaran());
    }

    @Test
    @DisplayName("TC-24 Bayar: nominal pas tersimpan dan lunas")
    void nominalPasTersimpan() {
        Pembayaran p = service.prosesPembayaran("PBY-1", pesanan, 24000, "Tunai");
        assertTrue(p.isLunas());
        assertTrue(service.sudahDibayar("PSN-1"));
    }

    @Test
    @DisplayName("TC-25 Bayar: pesanan yang sudah lunas tidak bisa dibayar lagi")
    void bayarDuaKaliDitolak() {
        service.prosesPembayaran("PBY-1", pesanan, 24000, "Tunai");
        assertThrows(IllegalStateException.class,
                () -> service.prosesPembayaran("PBY-2", pesanan, 24000, "Tunai"));
        assertEquals(1, transaksiRepo.jumlahPembayaran());
    }
}
