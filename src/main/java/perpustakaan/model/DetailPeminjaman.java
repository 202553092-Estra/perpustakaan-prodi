package perpustakaan.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Bagian dari Peminjaman (composition): tidak berdiri sendiri tanpa header. */
public class DetailPeminjaman {

    private int id;
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(int id, Koleksi koleksi, int jumlah, LocalDate tglKembali, int denda) {
        setId(id);
        setKoleksi(koleksi);
        setJumlah(jumlah);
        setTglKembali(tglKembali);
        setDenda(denda);
    }

    /** Constructor ringkas untuk detail baru (belum dikembalikan). */
    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        this(0, koleksi, jumlah, null, 0);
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

    public Koleksi getKoleksi() {
        return koleksi;
    }

    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh kosong.");
        }
        this.koleksi = koleksi;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public void setDenda(int denda) {
        if (denda < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif.");
        }
        this.denda = denda;
    }

    public boolean isSudahKembali() {
        return tglKembali != null;
    }

    /** Hari terlambat = selisih tanggal kembali terhadap jatuh tempo (minimal 0). */
    public int hitungHariTerlambat(LocalDate jatuhTempo) {
        if (tglKembali == null) {
            return 0;
        }
        long hari = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        return (int) Math.max(0, hari);
    }
}