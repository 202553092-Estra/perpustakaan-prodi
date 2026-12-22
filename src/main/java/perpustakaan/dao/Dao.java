package perpustakaan.dao;

import java.util.List;

/** Kontrak CRUD generik yang dipakai ulang oleh AnggotaDao dan KoleksiDao. */
public interface Dao<T> {

    void simpan(T objek);

    void ubah(T objek);

    void hapus(int id);

    List<T> cariSemua();
}