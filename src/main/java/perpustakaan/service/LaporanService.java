package perpustakaan.service;

import perpustakaan.dao.LaporanDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.RekapAnggota;
import perpustakaan.util.Validasi;

import java.time.LocalDate;
import java.util.List;

public class LaporanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1: data bukti peminjaman (header + detail) berdasarkan nomor. */
    public Peminjaman buktiPeminjaman(String noPeminjaman) {
        String no = Validasi.wajibIsi(noPeminjaman, "Nomor peminjaman");
        Peminjaman p = peminjamanDao.cariByNomor(no);
        if (p == null) {
            throw new IllegalArgumentException("Nomor peminjaman '" + no + "' tidak ditemukan.");
        }
        return p;
    }

    /** L2: rekap per anggota pada rentang tanggal. */
    public List<RekapAnggota> rekap(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi.");
        }
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return laporanDao.rekapPeriode(dari, sampai);
    }
}