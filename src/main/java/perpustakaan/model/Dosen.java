package perpustakaan.model;

import perpustakaan.util.Validasi;

public class Dosen extends Anggota {

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = Validasi.wajibIsi(nidn, "NIDN");
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = Validasi.wajibIsi(unit, "Unit");
    }

    @Override
    public int getBatasPinjam() {
        return 5;
    }

    @Override
    public int getLamaPinjam() {
        return 7;
    }

    @Override
    public String getJenis() {
        return "DOSEN";
    }

    @Override
    public String getKode() {
        return nidn;
    }

    @Override
    public String getAfiliasi() {
        return unit;
    }
}