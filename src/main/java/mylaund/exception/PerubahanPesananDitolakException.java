package mylaund.exception;

import mylaund.model.StatusPesanan;

/** Dilempar saat perubahan item atau status pesanan melanggar aturan. */
public class PerubahanPesananDitolakException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    private final String idPesanan;
    private final StatusPesanan statusSaatIni;

    public PerubahanPesananDitolakException(String pesan, String idPesanan, StatusPesanan statusSaatIni) {
        super(pesan);
        this.idPesanan = idPesanan;
        this.statusSaatIni = statusSaatIni;
    }

    public String getIdPesanan() {
        return idPesanan;
    }

    public StatusPesanan getStatusSaatIni() {
        return statusSaatIni;
    }
}
