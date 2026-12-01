package mylaund.exception;

/** Dilempar saat pesanan yang dicari tidak ada. */
public class PesananTidakDitemukanException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final String idPesanan;

    public PesananTidakDitemukanException(String pesan, String idPesanan) {
        super(pesan);
        this.idPesanan = idPesanan;
    }

    public String getIdPesanan() {
        return idPesanan;
    }
}
