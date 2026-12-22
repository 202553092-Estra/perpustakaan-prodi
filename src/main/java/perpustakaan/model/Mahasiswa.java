package perpustakaan.model;

import perpustakaan.util.Validasi;

public class Mahasiswa extends Anggota {

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = Validasi.wajibIsi(nim, "NIM");
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = Validasi.wajibIsi(prodi, "Prodi");
    }

    @Override
    public int getBatasPinjam() {
        return 2;
    }

    @Override
    public int getLamaPinjam() {
        return 3;
    }

    @Override
    public String getJenis() {
        return "MAHASISWA";
    }

    @Override
    public String getKode() {
        return nim;
    }

    @Override
    public String getAfiliasi() {
        return prodi;
    }
}