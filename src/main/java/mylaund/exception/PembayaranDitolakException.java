package mylaund.exception;

/** Dilempar saat keadaan pesanan tidak mengizinkan pembayaran. */
public class PembayaranDitolakException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    private final String idPesanan;

    public PembayaranDitolakException(String pesan, String idPesanan) {
        super(pesan);
        this.idPesanan = idPesanan;
    }

    public String getIdPesanan() {
        return idPesanan;
    }
}
