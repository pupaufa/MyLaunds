package mylaund.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import mylaund.exception.PerubahanPesananDitolakException;
import mylaund.model.Pesanan;
import mylaund.model.StatusPesanan;
import mylaund.support.Data;
import mylaund.support.RepositoryPalsu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PesananServiceTest {
    private RepositoryPalsu.Pesanan_ pesananRepo;
    private RepositoryPalsu.Transaksi transaksiRepo;
    private RepositoryPalsu.Notifikasi_ notifikasiRepo;
    private PesananService service;
    private Pesanan pesanan;

    @BeforeEach
    void siapkan() {
        pesananRepo = new RepositoryPalsu.Pesanan_();
        transaksiRepo = new RepositoryPalsu.Transaksi();
        notifikasiRepo = new RepositoryPalsu.Notifikasi_();
        service = new PesananService(pesananRepo, new RepositoryPalsu.Layanan(),
                new NotifikasiService(notifikasiRepo), transaksiRepo);
        pesanan = service.buatPesanan("PSN-1", Data.pelanggan());
        service.tambahItemPesanan(pesanan, Data.satuan(), 1);
    }

    @Test
    @DisplayName("TC-26 Status: maju satu tahap berhasil")
    void statusMajuBerhasil() {
        service.perbaruiStatusPesanan(pesanan, StatusPesanan.DIPROSES);
        assertEquals(StatusPesanan.DIPROSES, pesananRepo.cariById("PSN-1").getStatus());
    }

    @Test
    @DisplayName("TC-27 Status: sama dengan status sekarang ditolak (nilai batas)")
    void statusSamaDitolak() {
        assertThrows(PerubahanPesananDitolakException.class,
                () -> service.perbaruiStatusPesanan(pesanan, StatusPesanan.DITERIMA));
    }

    @Test
    @DisplayName("TC-28 Status: mundur ditolak")
    void statusMundurDitolak() {
        service.perbaruiStatusPesanan(pesanan, StatusPesanan.SIAP_DIAMBIL);
        assertThrows(PerubahanPesananDitolakException.class,
                () -> service.perbaruiStatusPesanan(pesanan, StatusPesanan.DIPROSES));
    }

    @Test
    @DisplayName("TC-29 Status: SELESAI ditolak bila belum dibayar")
    void selesaiTanpaBayarDitolak() {
        assertThrows(PerubahanPesananDitolakException.class,
                () -> service.perbaruiStatusPesanan(pesanan, StatusPesanan.SELESAI));
        assertEquals(StatusPesanan.DITERIMA, pesananRepo.cariById("PSN-1").getStatus());
    }

    @Test
    @DisplayName("TC-30 Status: perubahan berhasil mengirim satu notifikasi ke pelanggan")
    void perubahanStatusMengirimNotifikasi() {
        service.perbaruiStatusPesanan(pesanan, StatusPesanan.DIPROSES);
        assertEquals(1, notifikasiRepo.cariByPelanggan("P01").size());
    }

    @Test
    @DisplayName("TC-31 Status: pesanan yang tidak tersimpan ditolak")
    void pesananTidakDitemukan() {
        Pesanan asing = new Pesanan("PSN-X", Data.pelanggan(), LocalDateTime.now());
        assertThrows(IllegalArgumentException.class,
                () -> service.perbaruiStatusPesanan(asing, StatusPesanan.DIPROSES));
    }
}
