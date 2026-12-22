package perpustakaan.model;

import perpustakaan.util.Validasi;

/** Superclass abstract untuk aktor peminjam. */
public abstract class Anggota {

    private int id;
    private String nama;
    private String noHp;

    protected Anggota() {
    }

    protected Anggota(int id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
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

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajibIsi(nama, "Nama");
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        String v = Validasi.wajibIsi(noHp, "No HP");
        if (!v.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa 8-15 digit angka.");
        }
        this.noHp = v;
    }

    /** Aturan bisnis: dibedakan oleh subclass (polimorfisme). */
    public abstract int getBatasPinjam();

    public abstract int getLamaPinjam();

    public abstract String getJenis();

    /** NIM (mahasiswa) atau NIDN (dosen). */
    public abstract String getKode();

    /** Prodi (mahasiswa) atau unit (dosen). */
    public abstract String getAfiliasi();

    @Override
    public String toString() {
        return nama + " (" + getKode() + ")";
    }
}