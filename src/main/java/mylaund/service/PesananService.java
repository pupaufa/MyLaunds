/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mylaund.service;

import java.time.LocalDateTime;
import java.util.List;
import mylaund.exception.PerubahanPesananDitolakException;
import mylaund.exception.PesananTidakDitemukanException;
import mylaund.model.LayananLaundry;
import mylaund.model.Pelanggan;
import mylaund.model.Pesanan;
import mylaund.model.StatusPesanan;
import mylaund.repository.LayananRepository;
import mylaund.repository.PesananRepository;
import mylaund.repository.TransaksiRepository;

public class PesananService {
    private PesananRepository pesananRepo;
    private LayananRepository layananRepo;
    private NotifikasiService notifikasiService;
    private TransaksiRepository transaksiRepo;

    public PesananService(PesananRepository pesananRepo, LayananRepository layananRepo,
            NotifikasiService notifikasiService, TransaksiRepository transaksiRepo) {
        this.transaksiRepo = transaksiRepo;
        this.pesananRepo = pesananRepo;
        this.layananRepo = layananRepo;
        this.notifikasiService = notifikasiService;
    }

    public Pesanan buatPesanan(String idPesanan, Pelanggan pelanggan) {
        Pesanan pesanan = new Pesanan(idPesanan, pelanggan, LocalDateTime.now());
        pesananRepo.simpan(pesanan);
        return pesanan;
    }

    public void tambahItemPesanan(Pesanan pesanan, LayananLaundry layanan, double jumlah) {
        if (transaksiRepo.sudahLunas(pesanan.getIdPesanan())) {
            throw new PerubahanPesananDitolakException("Pesanan " + pesanan.getIdPesanan()
                    + " sudah dibayar, item tidak boleh ditambah.",
                    pesanan.getIdPesanan(), pesanan.getStatus());
        }
        pesanan.tambahDetail(layanan, jumlah);
        pesananRepo.simpan(pesanan); // detail, total, dan estimasi ikut tersimpan
    }

    public void perbaruiStatusPesanan(Pesanan pesanan, StatusPesanan statusBaru) {
        // Status dibaca ulang dari database, karena objek di layar bisa sudah usang.
        Pesanan tersimpan = pesananRepo.cariById(pesanan.getIdPesanan());
        if (tersimpan == null) {
            throw new PesananTidakDitemukanException("Pesanan " + pesanan.getIdPesanan() + " tidak ditemukan.",
                    pesanan.getIdPesanan());
        }
        pastikanBolehUbahStatus(tersimpan, statusBaru);
        pesananRepo.perbaruiStatus(pesanan.getIdPesanan(), statusBaru);
        pesanan.ubahStatus(statusBaru); // objek di layar mengikuti data yang sudah tersimpan
        notifikasiService.kirimNotifikasiStatus(pesanan);
    }

    private void pastikanBolehUbahStatus(Pesanan pesanan, StatusPesanan statusBaru) {
        String id = pesanan.getIdPesanan();
        StatusPesanan sekarang = pesanan.getStatus();
        if (pesanan.getDaftarDetail().isEmpty()) {
            throw new PerubahanPesananDitolakException("Pesanan " + id
                    + " belum memiliki item layanan, status tidak boleh diubah.", id, sekarang);
        }
        if (statusBaru.ordinal() <= sekarang.ordinal()) {
            throw new PerubahanPesananDitolakException("Status pesanan tidak boleh mundur atau tetap sama. Status saat ini: "
                    + sekarang + ".", id, sekarang);
        }
        if (statusBaru == StatusPesanan.SELESAI && !transaksiRepo.sudahLunas(id)) {
            throw new PerubahanPesananDitolakException("Pesanan " + id
                    + " belum dibayar. Pelanggan harus membayar di kasir sebelum mengambil cucian.", id, sekarang);
        }
    }

    public List<LayananLaundry> lihatDaftarLayanan() {
        return layananRepo.ambilSemua();
    }

    public List<Pesanan> lihatPesananPelanggan(String idPelanggan) {
        return pesananRepo.cariByPelanggan(idPelanggan);
    }

    public List<Pesanan> lihatSemuaPesanan() {
        return pesananRepo.ambilSemua();
    }
}