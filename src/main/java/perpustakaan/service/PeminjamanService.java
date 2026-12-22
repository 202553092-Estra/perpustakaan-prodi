package perpustakaan.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.KoleksiDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Petugas;

/** Aturan bisnis transaksi: batas pinjam, ketersediaan stok, dan perhitungan denda. */
public class PeminjamanService {

    private final PeminjamanDao dao = new PeminjamanDao();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();

    public Peminjaman pinjam(int idAnggota, Petugas petugas, LocalDate tanggal, List<DetailPeminjaman> item) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas belum login.");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pinjam tidak boleh kosong.");
        }
        if (item == null || item.isEmpty()) {
            throw new IllegalArgumentException("Daftar koleksi yang dipinjam masih kosong.");
        }
        Anggota anggota = anggotaDao.cariById(idAnggota);
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota tidak ditemukan.");
        }

        // 1. Cek batas pinjam (polimorfis: Mahasiswa 2, Dosen 5)
        int unitBaru = 0;
        Set<Integer> idTercatat = new HashSet<>();
        for (DetailPeminjaman d : item) {
            if (!idTercatat.add(d.getKoleksi().getId())) {
                throw new IllegalArgumentException("Koleksi yang sama muncul lebih dari satu kali.");
            }
            unitBaru += d.getJumlah();
        }
        int unitAktif = dao.hitungUnitAktif(idAnggota);
        if (unitAktif + unitBaru > anggota.getBatasPinjam()) {
            throw new IllegalArgumentException(String.format(
                    "Batas pinjam terlampaui. %s maksimal %d unit; sedang dipinjam %d unit, "
                            + "permintaan baru %d unit.",
                    anggota.getJenis(), anggota.getBatasPinjam(), unitAktif, unitBaru));
        }

        // 2. Cek stok terbaru dari database, lalu susun header + detail (composition)
        Peminjaman p = new Peminjaman(0, dao.buatNomor(tanggal), tanggal, anggota, petugas,
                Peminjaman.STATUS_DIPINJAM);
        for (DetailPeminjaman d : item) {
            Koleksi k = koleksiDao.cariById(d.getKoleksi().getId());
            if (k == null) {
                throw new IllegalArgumentException("Koleksi tidak ditemukan.");
            }
            if (k.getStok() < d.getJumlah()) {
                throw new IllegalArgumentException(String.format(
                        "Stok '%s' tidak mencukupi (tersedia %d, diminta %d).",
                        k.getJudul(), k.getStok(), d.getJumlah()));
            }
            p.tambahDetail(k, d.getJumlah());
        }

        // 3. Simpan header + detail + kurangi stok dalam 1 transaksi JDBC
        dao.simpan(p);
        return p;
    }

    public Peminjaman kembalikan(String noPeminjaman, LocalDate tglKembali) {
        Peminjaman p = dao.cariByNomor(noPeminjaman);
        if (p == null) {
            throw new IllegalArgumentException("Nomor peminjaman tidak ditemukan.");
        }
        p.prosesPengembalian(tglKembali); // hitung denda polimorfis, validasi tanggal/status
        dao.kembalikan(p);                // update detail + tambah stok + status dalam 1 transaksi
        return p;
    }

    public Peminjaman cariByNomor(String noPeminjaman) {
        return dao.cariByNomor(noPeminjaman);
    }

    public List<Peminjaman> daftar(String status, LocalDate dari, LocalDate sampai) {
        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return dao.cariDaftar(status, dari, sampai);
    }
}