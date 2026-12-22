package perpustakaan.model;

public class Buku extends Koleksi {

    public static final int DENDA_PER_HARI = 2000;

    public Buku() {
        super();
    }

    public Buku(int id, String kode, String judul, int stok) {
        super(id, kode, judul, stok);
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        return Math.max(0, hariTerlambat) * Math.max(0, jumlah) * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "BUKU";
    }
}