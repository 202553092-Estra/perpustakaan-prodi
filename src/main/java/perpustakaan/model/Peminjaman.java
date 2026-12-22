package perpustakaan.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import perpustakaan.util.Validasi;

/**
 * Header transaksi.
 * - Aggregation ke Anggota, association dengan Petugas.
 * - Composition dengan DetailPeminjaman (detail dibuat dan dimiliki oleh Peminjaman).
 */
public class Peminjaman {

    public static final String STATUS_DIPINJAM = "DIPINJAM";
    public static final String STATUS_KEMBALI = "KEMBALI";

    private int id;
    private String noPeminjaman;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private String status = STATUS_DIPINJAM;
    private final List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(int id, String noPeminjaman, LocalDate tanggal,
                      Anggota anggota, Petugas petugas, String status) {
        setId(id);
        setNoPeminjaman(noPeminjaman);
        setTanggal(tanggal);
        setAnggota(anggota);
        setPetugas(petugas);
        setStatus(status);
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

    public String getNoPeminjaman() {
        return noPeminjaman;
    }

    public void setNoPeminjaman(String noPeminjaman) {
        this.noPeminjaman = Validasi.wajibIsi(noPeminjaman, "Nomor peminjaman");
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal peminjaman tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota tidak boleh kosong.");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong.");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!STATUS_DIPINJAM.equals(status) && !STATUS_KEMBALI.equals(status)) {
            throw new IllegalArgumentException("Status peminjaman tidak valid.");
        }
        this.status = status;
    }

    public List<DetailPeminjaman> getDetails() {
        return Collections.unmodifiableList(details);
    }

    /** Overloading 1: tambah detail baru dari koleksi dan jumlah. */
    public void tambahDetail(Koleksi koleksi, int jumlah) {
        details.add(new DetailPeminjaman(koleksi, jumlah));
    }

    /** Overloading 2: tambah detail yang sudah jadi (dipakai saat memuat dari database). */
    public void tambahDetail(DetailPeminjaman detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong.");
        }
        details.add(detail);
    }

    /** Jatuh tempo ditentukan polimorfis oleh jenis anggota. */
    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    private int dendaDetail(DetailPeminjaman d) {
        Koleksi k = d.getKoleksi(); // upcasting: Buku/Skripsi diperlakukan sebagai Koleksi
        return k.hitungDenda(d.hitungHariTerlambat(getJatuhTempo()), d.getJumlah()); // dynamic binding
    }

    /** Total denda: loop detail, tanpa instanceof dan tanpa if jenis koleksi. */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += dendaDetail(d);
        }
        return total;
    }

    /** Mengembalikan seluruh detail pada tanggal tertentu dan menghitung denda tiap detail. */
    public void prosesPengembalian(LocalDate tglKembali) {
        if (STATUS_KEMBALI.equals(status)) {
            throw new IllegalArgumentException("Peminjaman " + noPeminjaman + " sudah dikembalikan.");
        }
        if (tglKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong.");
        }
        if (tglKembali.isBefore(tanggal)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        }
        for (DetailPeminjaman d : details) {
            d.setTglKembali(tglKembali);
            d.setDenda(dendaDetail(d));
        }
        status = STATUS_KEMBALI;
    }
}