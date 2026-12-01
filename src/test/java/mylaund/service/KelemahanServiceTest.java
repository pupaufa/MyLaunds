package mylaund.service;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import mylaund.model.Pesanan;
import mylaund.model.StatusPesanan;
import mylaund.support.Data;
import mylaund.support.RepositoryPalsu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tes ini menulis perilaku yang BENAR. Pada kode v3 keempatnya GAGAL.
 * Pindahkan ke src/test/java/mylaund/service/ hanya di cabang fix/...,
 * lalu perbaiki kodenya sampai lulus.
 */
class KelemahanServiceTest {
    private RepositoryPalsu.Pesanan_ pesananRepo;
    private RepositoryPalsu.Transaksi transaksiRepo;
    private PesananService pesananService;
    private PembayaranService pembayaranService;

    @BeforeEach
    void siapkan() {
        pesananRepo = new RepositoryPalsu.Pesanan_();
        transaksiRepo = new RepositoryPalsu.Transaksi();
        pesananService = new PesananService(pesananRepo, new RepositoryPalsu.Layanan(),
                new NotifikasiService(new RepositoryPalsu.Notifikasi_()), transaksiRepo);
        pembayaranService = new PembayaranService(transaksiRepo);
    }

    @Test
    @DisplayName("BUG-S1 Bayar: nominal Infinity harus ditolak")
    void nominalInfinityHarusDitolak() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);
        assertThrows(IllegalArgumentException.class,
                () -> pembayaranService.prosesPembayaran("PBY-1", p, Double.POSITIVE_INFINITY, "Tunai"));
    }

    @Test
    @DisplayName("BUG-S2 Bayar: nominal NaN harus ditolak")
    void nominalNaNHarusDitolak() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);
        assertThrows(IllegalArgumentException.class,
                () -> pembayaranService.prosesPembayaran("PBY-1", p, Double.NaN, "Tunai"));
    }

    @Test
    @DisplayName("BUG-S3 Status: pesanan tanpa item tidak boleh jadi SIAP_DIAMBIL")
    void pesananKosongTidakBolehSiapDiambil() {
        Pesanan kosong = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        assertThrows(IllegalStateException.class,
                () -> pesananService.perbaruiStatusPesanan(kosong, StatusPesanan.SIAP_DIAMBIL));
    }

    @Test
    @DisplayName("BUG-S4 Item: tidak boleh ditambah setelah pesanan lunas")
    void itemTidakBolehDitambahSetelahLunas() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);
        pembayaranService.prosesPembayaran("PBY-1", p, 12000, "Tunai");
        assertThrows(IllegalStateException.class,
                () -> pesananService.tambahItemPesanan(p, Data.satuan(), 1));
    }
}
