/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mylaund.service;

import java.time.LocalDateTime;
import java.util.List;
import mylaund.exception.PembayaranDitolakException;
import mylaund.exception.PembayaranTidakValidException;
import mylaund.model.ITransaksi;
import mylaund.model.Pembayaran;
import mylaund.model.Pesanan;
import mylaund.repository.TransaksiRepository;

public class PembayaranService {
    private TransaksiRepository transaksiRepo;

    public PembayaranService(TransaksiRepository transaksiRepo) {
        this.transaksiRepo = transaksiRepo;
    }

    public Pembayaran prosesPembayaran(String idPembayaran, Pesanan pesanan, double jumlahBayar, String metode) {
        pastikanBolehDibayar(pesanan);
        pastikanNominalValid(pesanan, jumlahBayar);
        Pembayaran pembayaran = new Pembayaran(idPembayaran, pesanan, LocalDateTime.now(), jumlahBayar, metode);
        if (!pembayaran.catat()) {
            throw new PembayaranTidakValidException("Jumlah pembayaran kurang dari total biaya pesanan.",
                    pesanan.getIdPesanan(), jumlahBayar, pesanan.getTotalBiaya());
        }
        transaksiRepo.simpanPembayaran(pembayaran);
        return pembayaran;
    }

    private void pastikanBolehDibayar(Pesanan pesanan) {
        String id = pesanan.getIdPesanan();
        if (pesanan.getDaftarDetail().isEmpty()) {
            throw new PembayaranDitolakException("Pesanan " + id + " belum memiliki item layanan.", id);
        }
        if (sudahDibayar(id)) {
            throw new PembayaranDitolakException("Pesanan " + id + " sudah dibayar.", id);
        }
    }

    private void pastikanNominalValid(Pesanan pesanan, double jumlahBayar) {
        if (Double.isNaN(jumlahBayar) || Double.isInfinite(jumlahBayar) || jumlahBayar <= 0) {
            throw new PembayaranTidakValidException("Jumlah pembayaran harus berupa angka hingga dan lebih dari 0.",
                    pesanan.getIdPesanan(), jumlahBayar, pesanan.getTotalBiaya());
        }
    }

    public boolean sudahDibayar(String idPesanan) {
        return transaksiRepo.sudahLunas(idPesanan);
    }

    /** Pembayaran lunas milik pesanan, atau null bila belum dibayar. */
    public Pembayaran cariPembayaran(String idPesanan) {
        return transaksiRepo.cariPembayaranLunas(idPesanan);
    }

    public List<ITransaksi> lihatRiwayatTransaksi() {
        return transaksiRepo.ambilSemuaRiwayat();
    }
}