package mylaund.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mylaund.model.ITransaksi;
import mylaund.model.LayananLaundry;
import mylaund.model.Notifikasi;
import mylaund.model.Pembayaran;
import mylaund.model.Pesanan;
import mylaund.model.StatusPesanan;
import mylaund.repository.LayananRepository;
import mylaund.repository.NotifikasiRepository;
import mylaund.repository.PesananRepository;
import mylaund.repository.TransaksiRepository;

/** Repository di memori. Dipakai agar tes service tidak butuh database. */
public final class RepositoryPalsu {

    private RepositoryPalsu() { }

    public static class Pesanan_ implements PesananRepository {
        private final Map<String, Pesanan> data = new LinkedHashMap<>();

        @Override
        public void simpan(Pesanan pesanan) {
            data.put(pesanan.getIdPesanan(), pesanan);
        }

        @Override
        public Pesanan cariById(String idPesanan) {
            return data.get(idPesanan);
        }

        @Override
        public List<Pesanan> cariByPelanggan(String idPelanggan) {
            List<Pesanan> hasil = new ArrayList<>();
            for (Pesanan p : data.values()) {
                if (p.getPelanggan().getIdPengguna().equals(idPelanggan)) {
                    hasil.add(p);
                }
            }
            return hasil;
        }

        @Override
        public List<Pesanan> ambilSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public void perbaruiStatus(String idPesanan, StatusPesanan statusBaru) {
            Pesanan p = data.get(idPesanan);
            if (p == null) {
                throw new IllegalArgumentException("Pesanan " + idPesanan + " tidak ditemukan.");
            }
            p.ubahStatus(statusBaru);
        }
    }

    public static class Transaksi implements TransaksiRepository {
        private final List<Pembayaran> data = new ArrayList<>();

        @Override
        public void simpanPembayaran(Pembayaran pembayaran) {
            data.add(pembayaran);
        }

        @Override
        public List<ITransaksi> ambilSemuaRiwayat() {
            return new ArrayList<>(data);
        }

        @Override
        public Pembayaran cariPembayaranLunas(String idPesanan) {
            for (Pembayaran p : data) {
                if (p.getPesanan().getIdPesanan().equals(idPesanan) && p.isLunas()) {
                    return p;
                }
            }
            return null;
        }

        @Override
        public boolean sudahLunas(String idPesanan) {
            return cariPembayaranLunas(idPesanan) != null;
        }

        public int jumlahPembayaran() {
            return data.size();
        }
    }

    public static class Notifikasi_ implements NotifikasiRepository {
        private final List<Notifikasi> data = new ArrayList<>();

        @Override
        public void simpan(Notifikasi notifikasi) {
            data.add(notifikasi);
        }

        @Override
        public List<Notifikasi> cariByPelanggan(String idPelanggan) {
            List<Notifikasi> hasil = new ArrayList<>();
            for (Notifikasi n : data) {
                if (n.getPenerima().getIdPengguna().equals(idPelanggan)) {
                    hasil.add(n);
                }
            }
            return hasil;
        }
    }

    public static class Layanan implements LayananRepository {
        private final Map<String, LayananLaundry> data = new LinkedHashMap<>();

        @Override
        public void simpan(LayananLaundry layanan) {
            data.put(layanan.getIdLayanan(), layanan);
        }

        @Override
        public LayananLaundry cariById(String idLayanan) {
            return data.get(idLayanan);
        }

        @Override
        public List<LayananLaundry> ambilSemua() {
            return new ArrayList<>(data.values());
        }
    }
}
