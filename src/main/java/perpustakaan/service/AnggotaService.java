package perpustakaan.service;

import java.util.List;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.model.Anggota;
import perpustakaan.model.Dosen;
import perpustakaan.model.Mahasiswa;

public class AnggotaService {

    private final AnggotaDao dao = new AnggotaDao();

    /** Pabrik objek: membuat Mahasiswa/Dosen dari input form. Setter melempar IllegalArgumentException. */
    public Anggota buat(int id, String jenis, String nama, String noHp, String kode, String afiliasi) {
        Anggota a;
        if ("MAHASISWA".equals(jenis)) {
            Mahasiswa m = new Mahasiswa();
            m.setNim(kode);
            m.setProdi(afiliasi);
            a = m;
        } else if ("DOSEN".equals(jenis)) {
            Dosen d = new Dosen();
            d.setNidn(kode);
            d.setUnit(afiliasi);
            a = d;
        } else {
            throw new IllegalArgumentException("Jenis anggota tidak valid.");
        }
        a.setId(id);
        a.setNama(nama);
        a.setNoHp(noHp);
        return a;
    }

    public void simpan(Anggota a) {
        cekDuplikat(a);
        dao.simpan(a);
    }

    public void ubah(Anggota a) {
        if (a.getId() <= 0) {
            throw new IllegalArgumentException("Pilih data anggota yang akan diubah.");
        }
        cekDuplikat(a);
        dao.ubah(a);
    }

    public void hapus(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih data anggota yang akan dihapus.");
        }
        dao.hapus(id);
    }

    public List<Anggota> cariSemua() {
        return dao.cariSemua();
    }

    public List<Anggota> cari(String keyword) {
        return dao.cari(keyword);
    }

    public List<Anggota> cari(String keyword, String jenis) {
        return dao.cari(keyword, jenis);
    }

    private void cekDuplikat(Anggota a) {
        if (dao.existsKode(a.getKode(), a.getId())) {
            throw new IllegalArgumentException("NIM/NIDN '" + a.getKode() + "' sudah terdaftar.");
        }
    }
}