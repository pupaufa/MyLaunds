package mylaund.exception;

/** Dilempar saat nominal pembayaran tidak boleh diterima. */
public class PembayaranTidakValidException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final String idPesanan;
    private final double jumlahBayar;
    private final double totalTagihan;

    public PembayaranTidakValidException(String pesan, String idPesanan, double jumlahBayar, double totalTagihan) {
        super(pesan);
        this.idPesanan = idPesanan;
        this.jumlahBayar = jumlahBayar;
        this.totalTagihan = totalTagihan;
    }

    public String getIdPesanan() {
        return idPesanan;
    }

    public double getJumlahBayar() {
        return jumlahBayar;
    }

    public double getTotalTagihan() {
        return totalTagihan;
    }
}
