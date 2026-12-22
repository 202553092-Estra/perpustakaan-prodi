package perpustakaan.model;

import perpustakaan.util.Validasi;

/** Superclass abstract untuk objek yang dipinjam. */
public abstract class Koleksi {

    private int id;
    private String kode;
    private String judul;
    private int stok;

    protected Koleksi() {
    }

    protected Koleksi(int id, String kode, String judul, int stok) {
        setId(id);
        setKode(kode);
        setJudul(judul);
        setStok(stok);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID tidak valid.");
        }
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = Validasi.wajibIsi(kode, "Kode");
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = Validasi.wajibIsi(judul, "Judul");
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /** Aturan denda dibedakan oleh subclass (polimorfisme). */
    public abstract int hitungDenda(int hariTerlambat, int jumlah);

    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " - " + judul + " [stok: " + stok + "]";
    }
}
