package perpustakaan.model;

public class Skripsi extends Koleksi {

    public static final int DENDA_PER_HARI = 5000;

    public Skripsi() {
        super();
    }

    public Skripsi(int id, String kode, String judul, int stok) {
        super(id, kode, judul, stok);
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        return Math.max(0, hariTerlambat) * Math.max(0, jumlah) * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "SKRIPSI";
    }
}