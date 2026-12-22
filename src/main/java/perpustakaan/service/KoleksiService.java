package perpustakaan.service;

import perpustakaan.dao.KoleksiDao;
import perpustakaan.model.Buku;
import perpustakaan.model.Koleksi;
import perpustakaan.model.Skripsi;

import java.util.List;

public class KoleksiService {

    private final KoleksiDao dao = new KoleksiDao();

    public Koleksi buat(int id, String jenis, String kode, String judul, int stok) {
        Koleksi k;
        if ("BUKU".equals(jenis)) {
            k = new Buku();
        } else if ("SKRIPSI".equals(jenis)) {
            k = new Skripsi();
        } else {
            throw new IllegalArgumentException("Jenis koleksi tidak valid.");
        }
        k.setId(id);
        k.setKode(kode);
        k.setJudul(judul);
        k.setStok(stok);
        return k;
    }

    public void simpan(Koleksi k) {
        cekDuplikat(k);
        dao.simpan(k);
    }

    public void ubah(Koleksi k) {
        if (k.getId() <= 0) {
            throw new IllegalArgumentException("Pilih data koleksi yang akan diubah.");
        }
        cekDuplikat(k);
        dao.ubah(k);
    }

    public void hapus(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih data koleksi yang akan dihapus.");
        }
        dao.hapus(id);
    }

    public List<Koleksi> cariSemua() {
        return dao.cariSemua();
    }

    public List<Koleksi> cari(String keyword) {
        return dao.cari(keyword);
    }

    public List<Koleksi> cari(String keyword, String jenis) {
        return dao.cari(keyword, jenis);
    }

    private void cekDuplikat(Koleksi k) {
        if (dao.existsKode(k.getKode(), k.getId())) {
            throw new IllegalArgumentException("Kode koleksi '" + k.getKode() + "' sudah terdaftar.");
        }
    }
}