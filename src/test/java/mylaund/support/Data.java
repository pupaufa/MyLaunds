package mylaund.support;

import mylaund.model.LayananExpress;
import mylaund.model.LayananKiloan;
import mylaund.model.LayananSatuan;
import mylaund.model.Pelanggan;

/** Data contoh, sama dengan data awal di DatabaseConnection. */
public final class Data {

    private Data() { }

    public static Pelanggan pelanggan() {
        return new Pelanggan("P01", "Wati", "wati", "HASH_1234", "0812", "Yogyakarta");
    }

    /** Rp7.000 per kg, minimal 2 kg, 3 hari. */
    public static LayananKiloan kiloan() {
        return new LayananKiloan("L01", "Cuci Setrika Kiloan", "per kg", 7000, 3, 2.0);
    }

    /** Rp12.000 per pcs, 2 hari. */
    public static LayananSatuan satuan() {
        return new LayananSatuan("L02", "Cuci Kemeja Kantor", "satuan", 12000, 2, "Kemeja");
    }

    /** Rp10.000 per kg ditambah Rp5.000, 1 hari. */
    public static LayananExpress express() {
        return new LayananExpress("L03", "Cuci Express 1 Hari", "kilat", 10000, 1, 5000);
    }
}
