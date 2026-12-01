package mylaund.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mylaund.exception.PembayaranTidakValidException;
import mylaund.exception.PerubahanPesananDitolakException;
import mylaund.model.Pembayaran;
import mylaund.model.Pesanan;
import mylaund.model.StatusPesanan;
import mylaund.support.Data;
import mylaund.support.RepositoryPalsu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tes integrasi: PesananService, PembayaranService, NotifikasiService, dan model bekerja bersama. */
class AlurPesananIntegrasiTest {
    private RepositoryPalsu.Pesanan_ pesananRepo;
    private RepositoryPalsu.Transaksi transaksiRepo;
    private RepositoryPalsu.Notifikasi_ notifikasiRepo;
    private PesananService pesananService;
    private PembayaranService pembayaranService;

    @BeforeEach
    void siapkan() {
        pesananRepo = new RepositoryPalsu.Pesanan_();
        transaksiRepo = new RepositoryPalsu.Transaksi();
        notifikasiRepo = new RepositoryPalsu.Notifikasi_();
        pesananService = new PesananService(pesananRepo, new RepositoryPalsu.Layanan(),
                new NotifikasiService(notifikasiRepo), transaksiRepo);
        pembayaranService = new PembayaranService(transaksiRepo);
    }

    @Test
    @DisplayName("IT-01 Alur lengkap: pesan, bayar, ubah status sampai SELESAI, 3 notifikasi")
    void alurLengkap() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.kiloan(), 3);
        pesananService.tambahItemPesanan(p, Data.satuan(), 2);
        assertEquals(45000.0, p.getTotalBiaya(), 0.001);

        Pembayaran bayar = pembayaranService.prosesPembayaran("PBY-1", p, 50000, "Tunai");
        assertEquals(5000.0, bayar.getKembalian(), 0.001);

        pesananService.perbaruiStatusPesanan(p, StatusPesanan.DIPROSES);
        pesananService.perbaruiStatusPesanan(p, StatusPesanan.SIAP_DIAMBIL);
        pesananService.perbaruiStatusPesanan(p, StatusPesanan.SELESAI);

        assertEquals(StatusPesanan.SELESAI, pesananRepo.cariById("PSN-1").getStatus());
        assertEquals(3, notifikasiRepo.cariByPelanggan("P01").size());
    }

    @Test
    @DisplayName("IT-02 SELESAI ditolak sebelum bayar, berhasil setelah bayar")
    void selesaiButuhPembayaran() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);
        pesananService.perbaruiStatusPesanan(p, StatusPesanan.SIAP_DIAMBIL);

        assertThrows(PerubahanPesananDitolakException.class,
                () -> pesananService.perbaruiStatusPesanan(p, StatusPesanan.SELESAI));

        pembayaranService.prosesPembayaran("PBY-1", p, 12000, "Tunai");
        pesananService.perbaruiStatusPesanan(p, StatusPesanan.SELESAI);
        assertEquals(StatusPesanan.SELESAI, p.getStatus());
    }

    @Test
    @DisplayName("IT-03 Pembayaran gagal tidak mengubah riwayat dan status pesanan")
    void pembayaranGagalTidakMengubahData() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);

        assertThrows(PembayaranTidakValidException.class,
                () -> pembayaranService.prosesPembayaran("PBY-1", p, 5000, "Tunai"));

        assertEquals(0, pembayaranService.lihatRiwayatTransaksi().size());
        assertEquals(StatusPesanan.DITERIMA, p.getStatus());
    }

    @Test
    @DisplayName("IT-04 Riwayat transaksi memuat pembayaran yang berhasil")
    void riwayatMemuatPembayaran() {
        Pesanan p = pesananService.buatPesanan("PSN-1", Data.pelanggan());
        pesananService.tambahItemPesanan(p, Data.satuan(), 1);
        pembayaranService.prosesPembayaran("PBY-1", p, 12000, "Tunai");
        assertTrue(pembayaranService.lihatRiwayatTransaksi().get(0)
                .getDeskripsiTransaksi().contains("PSN-1"));
    }
}
